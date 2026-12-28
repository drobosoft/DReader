package com.drobosoft.DReader.ui.reader

import android.net.Uri
import android.util.Log
import android.view.View
import android.webkit.WebView
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.drobosoft.DReader.data.BookTranslationSettings
import com.drobosoft.DReader.data.OnyxMetadataSync
import com.drobosoft.DReader.data.ReaderRepository
import com.drobosoft.DReader.data.UserPreferencesRepository
import com.drobosoft.DReader.data.UserSettings
import com.drobosoft.DReader.data.api.OpenAiCompatibleClient
import com.drobosoft.DReader.data.db.TranslationDatabase
import com.drobosoft.DReader.reader.pdf.PdfSettings
import com.drobosoft.DReader.reader.epub.ChapterPageInfo
import com.drobosoft.DReader.reader.epub.EpubBook
import com.drobosoft.DReader.reader.epub.EpubEngine
import com.drobosoft.DReader.reader.epub.MobiToEpubConverter
import com.drobosoft.DReader.reader.epub.EpubTarget
import com.drobosoft.DReader.reader.epub.RenderedChapter
import com.drobosoft.DReader.data.resolveBookTranslationSettings
import com.drobosoft.DReader.ui.utils.EInkManager
import com.drobosoft.DReader.ui.utils.RefreshMode
import com.drobosoft.DReader.ui.utils.readerLifecycleDebug
import com.drobosoft.DReader.ui.settings.SettingsSection
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import org.jsoup.Jsoup
import java.io.File
import java.io.IOException
import kotlin.math.abs
import kotlin.math.roundToInt

@OptIn(FlowPreview::class)
class ReaderViewModel(
    private val readerRepository: ReaderRepository,
    private val userPrefs: UserPreferencesRepository,
    private val database: TranslationDatabase,
    private val aiClient: OpenAiCompatibleClient,
    private val eInkManager: EInkManager
) : ViewModel() {

    private val onyxMetadataSync = OnyxMetadataSync(readerRepository.context)
    private val historyTracker = ReadingHistoryTracker()
    private val pdfController = PdfReaderController(
        scope = viewModelScope,
        readerRepository = readerRepository,
        userPrefs = userPrefs,
        onyxMetadataSync = onyxMetadataSync,
        currentState = { _state.value },
        updateState = { _state.value = it },
        isActiveSession = { openGeneration, uri ->
            openGeneration == bookOpenGeneration && currentBookUri == uri
        },
        onBookmarksLoaded = { _bookmarks.value = it },
    )
    private val _state = MutableStateFlow<ReaderState>(ReaderState.Idle)
    val state: StateFlow<ReaderState> = _state.asStateFlow()
    val canGoBackToPreviousPosition: StateFlow<Boolean> = historyTracker.canGoBack

    val settings: StateFlow<UserSettings> = userPrefs.userSettings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserSettings()
        )

    val rescanRequest = MutableSharedFlow<Unit>()
    val clearTranslationsRequest = MutableSharedFlow<Unit>()
    val resetParagraphRequest = MutableSharedFlow<String>()
    private var lastChapterLoadTime: Long = 0
    @Volatile private var bookOpenGeneration = 0L
    private var chapterLoadGeneration = 0L
    private val chapterPageCounts = mutableMapOf<Int, Int>()
    private var pendingScrollFraction: Float? = null
    private var ignoreNextReflowAnchorUpdate = false
    private var pendingPageRequest: Int? = null
    private var nextPageRequestId = 0L
    private var pendingPageRequestId: Long? = null
    private var currentReadingAnchorIndex: Int? = null
    private var currentReadingAnchorPageOffset: Int = 0
    private var currentReadingAnchorProgress: Float? = null
    private var positionSaveJob: Job? = null

    private val translationCoordinator = ReaderTranslationCoordinator(
        context = readerRepository.context,
        scope = viewModelScope,
        database = database,
        aiClient = aiClient,
        currentSettings = { settings.value },
        currentBookLanguage = { currentBook?.language },
        currentChapterTitle = {
            (_state.value as? ReaderState.Success)?.currentChapter?.title.orEmpty()
        },
        rescanRequest = rescanRequest,
        clearTranslationsRequest = clearTranslationsRequest,
        resetParagraphRequest = resetParagraphRequest,
    )

    val translationDiagnostics: StateFlow<TranslationDiagnostics> =
        translationCoordinator.translationDiagnostics
    val termExplanation: StateFlow<TermExplanation?> =
        translationCoordinator.termExplanation
    val isExplainingTerm: StateFlow<Boolean> =
        translationCoordinator.isExplainingTerm
    val explanationError: StateFlow<String?> =
        translationCoordinator.explanationError
    val selectedText: StateFlow<String> =
        translationCoordinator.selectedText
    val canGoBackInTermExplanation: StateFlow<Boolean> =
        translationCoordinator.canGoBackInTermExplanation

    fun toggleTranslations() {
        updateSettings {
            val enabled = !it.showTranslations
            it.copy(
                showTranslations = enabled,
                manualTranslation = if (enabled) false else it.manualTranslation
            )
        }
    }

    fun isTranslationEnabled(): Boolean = settings.value.showTranslations || settings.value.manualTranslation
    fun isAutoTranslationEnabled(): Boolean = settings.value.showTranslations
    fun isManualTranslationEnabled(): Boolean = settings.value.manualTranslation

    init {
        viewModelScope.launch {
            clearTranslationsRequest.collect {
                translationCoordinator.clearTrackedParagraphs()
            }
        }
        
        viewModelScope.launch {
            settings
                .filter { it.isLoaded }
                .map { TranslationCacheKey.settingsIdentity(it) }
                .distinctUntilChanged()
                .drop(1)
                .collect {
                    clearTranslationsRequest.emit(Unit)
                    rescanRequest.emit(Unit)
                }
        }

        viewModelScope.launch {
            settings
                .map { it.showTranslations }
                .distinctUntilChanged()
                .collect { enabled ->
                    if (!enabled) clearTranslationsRequest.emit(Unit) else rescanRequest.emit(Unit)
                }
        }
        
        viewModelScope.launch {
            settings
                .map { 
                    listOf(
                        it.fontSize, it.minFontSize, it.fontWeight, it.lineSpacing,
                        it.margin, it.leftMargin, it.rightMargin, it.topMargin, it.bottomMargin,
                        it.paragraphIndent, it.customParagraphIndent, it.textAlignment, it.hyphenation,
                        it.translationFontSize,
                        it.fontFamily, it.serifFont, it.sansSerifFont, it.monospaceFont, it.bwTheme, it.readingTheme
                    )
                }
                .distinctUntilChanged()
                .drop(1)
                .debounce(400)
                .collectLatest { 
                    val s = _state.value as? ReaderState.Success ?: return@collectLatest
                    chapterPageCounts.clear()
                    loadChapter(
                        index = s.currentChapterIndex,
                        segmentIndex = s.currentSegmentIndex,
                        initialParagraphIndex = currentReadingAnchorIndex,
                        initialParagraphPageOffset = currentReadingAnchorPageOffset,
                        initialParagraphProgress = currentReadingAnchorProgress
                    )
                }
        }
    }

    fun progressToFraction(info: ChapterPageInfo): Float {
        return BookProgressCalculator.progressToFraction(info)
    }

    private val _isMenuOpen = MutableStateFlow(false)
    val isMenuOpen: StateFlow<Boolean> = _isMenuOpen.asStateFlow()

    private val _isPagePickerOpen = MutableStateFlow(false)
    val isPagePickerOpen: StateFlow<Boolean> = _isPagePickerOpen.asStateFlow()

    private val _isTOCVisible = MutableStateFlow(false)
    val isTOCVisible: StateFlow<Boolean> = _isTOCVisible.asStateFlow()

    private val _settingsSection = MutableStateFlow<SettingsSection?>(null)
    val settingsSection: StateFlow<SettingsSection?> = _settingsSection.asStateFlow()
    
    fun openSettingsSection(section: SettingsSection) {
        val availableSections = if (_state.value is ReaderState.PdfSuccess) {
            SettingsSection.PdfSections
        } else {
            SettingsSection.EpubSections
        }
        if (section in availableSections) _settingsSection.value = section
    }
    fun closeSettings() { _settingsSection.value = null }
    fun openFullAppearance() = openSettingsSection(SettingsSection.Appearance)
    fun closeFullAppearance() = closeSettings()
    fun openTranslationSettings() = openSettingsSection(SettingsSection.Translation)
    fun closeTranslationSettings() = closeSettings()

    private val searchEngine = EpubSearchEngine(viewModelScope)
    val searchQuery: StateFlow<String> = searchEngine.searchQuery
    val searchResults: StateFlow<List<BookSearchResult>> = searchEngine.searchResults
    val isSearching: StateFlow<Boolean> = searchEngine.isSearching

    private val _activeFootnote = MutableStateFlow<FootnoteData?>(null)
    val activeFootnote: StateFlow<FootnoteData?> = _activeFootnote.asStateFlow()

    fun showFootnote(title: String, content: String) {
        _activeFootnote.value = FootnoteData(title, content)
    }

    fun closeFootnote() {
        _activeFootnote.value = null
    }

    private val _bookmarks = MutableStateFlow<List<Bookmark>>(emptyList())
    val bookmarks: StateFlow<List<Bookmark>> = _bookmarks.asStateFlow()

    private val _selection = MutableStateFlow<ReaderSelection?>(null)
    val selection: StateFlow<ReaderSelection?> = _selection.asStateFlow()

    private val _fullscreenImageUri = MutableStateFlow<String?>(null)
    val fullscreenImageUri: StateFlow<String?> = _fullscreenImageUri.asStateFlow()

    fun openImageViewer(uriString: String) {
        _fullscreenImageUri.value = uriString
    }

    fun closeImageViewer() {
        _fullscreenImageUri.value = null
    }

    private var currentBook: EpubBook? = null
    @Volatile private var currentBookUri: String? = null
    private var currentChapterIndex: Int = 0
    private var currentSegmentIndex: Int = 0
    private var currentPageInfo = ChapterPageInfo(1, 1)

    override fun onCleared() {
        pdfController.close()
        translationCoordinator.close()
        currentBook?.archive?.close()
        super.onCleared()
    }

    fun renderPdfPage(width: Int, height: Int) {
        pdfController.renderPdfPage(width, height)
    }

    fun onPdfPageSelected(pageIndex: Int) {
        pdfController.onPdfPageSelected(pageIndex)
    }

    fun onSeekPdfPageSelected(pageIndex: Int) {
        val s = _state.value as? ReaderState.PdfSuccess ?: return
        val targetPage = pageIndex.coerceIn(1, s.totalPages)
        if (targetPage == s.currentPage) return
        addCurrentPositionToHistory()
        onPdfPageSelected(targetPage)
    }

    fun updatePdfSettings(update: (PdfSettings) -> PdfSettings) {
        pdfController.updatePdfSettings(update)
    }

    fun resetPdfSettingsToGlobal() {
        val global = settings.value
        pdfController.resetPdfSettingsToGlobal(global)
    }

    fun openPdfSettings() {
        if (_state.value is ReaderState.PdfSuccess) {
            openSettingsSection(SettingsSection.Pdf)
        }
    }

    fun closePdfSettings() {
        if (_settingsSection.value == SettingsSection.Pdf) closeSettings()
    }

    suspend fun renameCurrentBook(title: String): Result<Unit> {
        val normalizedTitle = title.trim()
        if (normalizedTitle.isEmpty()) {
            return Result.failure(IllegalArgumentException("Book title cannot be blank."))
        }
        val uri = currentBookUri
            ?: return Result.failure(IllegalStateException("No book is currently open."))
        when (_state.value) {
            is ReaderState.Success, is ReaderState.PdfSuccess -> Unit
            else -> return Result.failure(IllegalStateException("The current book is not ready to be renamed."))
        }

        try {
            userPrefs.saveBookTitleOverride(uri, normalizedTitle)
        } catch (e: IOException) {
            Log.e("ReaderViewModel", "Failed to save book title override", e)
            return Result.failure(e)
        }

        if (currentBookUri == uri) {
            when (val current = _state.value) {
                is ReaderState.Success -> {
                    val updatedBook = current.book.copy(title = normalizedTitle)
                        .also { it.archive = current.book.archive }
                    currentBook = updatedBook
                    _state.value = current.copy(book = updatedBook)
                }
                is ReaderState.PdfSuccess -> {
                    _state.value = current.copy(pdfBook = current.pdfBook.copy(title = normalizedTitle))
                }
                else -> Unit
            }
        }
        return Result.success(Unit)
    }

    fun openBook(uri: Uri) {
        cancelBookSearch()
        _state.value = ReaderState.Loading
        _isMenuOpen.value = false
        _isPagePickerOpen.value = false
        _isTOCVisible.value = false
        _activeFootnote.value = null
        translationCoordinator.closeTermExplanation()
        translationCoordinator.clearTrackedParagraphs()
        _selection.value = null
        _fullscreenImageUri.value = null
        searchEngine.clear()
        _bookmarks.value = emptyList()
        historyTracker.clear()
        _settingsSection.value = null
        val openGeneration = ++bookOpenGeneration
        chapterLoadGeneration++
        val (previousPdfEngine, previousPdfRenderJob) = pdfController.resetAndDetach()
        val uriString = uri.toString()
        currentBookUri = uriString
        currentBook?.archive?.close()
        currentBook = null
        chapterPageCounts.clear()
        ignoreNextReflowAnchorUpdate = false
        currentPageInfo = ChapterPageInfo(1, 1)
        pendingPageRequest = null
        pendingPageRequestId = null
        pendingScrollFraction = null
        currentChapterIndex = 0
        currentSegmentIndex = 0
        currentReadingAnchorIndex = null
        currentReadingAnchorPageOffset = 0
        currentReadingAnchorProgress = null

        if (readerRepository.isPdfUri(uri)) {
            pdfController.openPdfBook(
                uri,
                uriString,
                openGeneration,
                settings.value,
                previousPdfEngine,
                previousPdfRenderJob,
            )
            return
        }
        currentBookUri = uriString
        viewModelScope.launch {
            if (openGeneration != bookOpenGeneration || currentBookUri != uriString) return@launch
            _state.value = ReaderState.Loading
            try {
                previousPdfRenderJob?.join()
                previousPdfEngine?.close()
                if (openGeneration != bookOpenGeneration || currentBookUri != uriString) return@launch
                val (_, resolvedFileName) = readerRepository.resolveBookPathAndFileName(null, uriString)
                val fileName = resolvedFileName
                    .takeIf { it.isNotBlank() && it != uriString }
                    ?: uri.lastPathSegment
                    ?: "Unknown"
                val fallbackTitle = fileName
                val parseUri = if (
                    MobiToEpubConverter.isMobiName(fileName) ||
                    MobiToEpubConverter.isMobiName(uriString)
                ) {
                    val converted = MobiToEpubConverter.convertToEpub(
                        readerRepository.context,
                        uri,
                        fallbackTitle,
                    )
                    Uri.fromFile(converted)
                } else {
                    uri
                }
                val parsedBook = EpubEngine.parse(readerRepository.context, parseUri, fallbackTitle)
                if (openGeneration != bookOpenGeneration || currentBookUri != uriString) {
                    parsedBook.archive?.close()
                    return@launch
                }
                val savedTitle = userPrefs.getBookTitleOverride(uriString).first()
                if (openGeneration != bookOpenGeneration || currentBookUri != uriString) {
                    parsedBook.archive?.close()
                    return@launch
                }
                val book = savedTitle?.let { title ->
                    parsedBook.copy(title = title).also { it.archive = parsedBook.archive }
                } ?: parsedBook

                val savedTranslationSettings = userPrefs.getBookTranslationSettings(uriString).first()
                val bookTranslationSettings = resolveBookTranslationSettings(savedTranslationSettings)
                userPrefs.updateSettings {
                    it.copy(
                        showTranslations = bookTranslationSettings.showTranslations,
                        manualTranslation = bookTranslationSettings.manualTranslation
                    )
                }
                settings.first {
                    it.isLoaded &&
                            it.showTranslations == bookTranslationSettings.showTranslations &&
                            it.manualTranslation == bookTranslationSettings.manualTranslation
                }
                if (openGeneration != bookOpenGeneration || currentBookUri != uriString) return@launch
                userPrefs.saveBookTranslationSettings(uriString, bookTranslationSettings)

                currentBook = book
                userPrefs.saveLastBookUri(uriString)

                // If book language matches target language, disable translations by default
                val currentTargetLang = settings.value.targetLanguage
                if (isSameLanguage(book.language, currentTargetLang)) {
                    readerLifecycleDebug { "Book language matches target language (${book.language} == $currentTargetLang). Disabling translations." }
                    userPrefs.updateSettings { it.copy(showTranslations = false, manualTranslation = false) }
                    settings.first { it.isLoaded && !it.showTranslations && !it.manualTranslation }
                }

                // Load bookmarks
                userPrefs.getBookmarks(uriString).first()?.let { json ->
                    val arr = JSONArray(json)
                    _bookmarks.value = List(arr.length()) { i -> Bookmark.fromJSON(arr.getJSONObject(i)) }
                }

                val savedPosition = userPrefs.getReadingPosition(uriString).first()
                if (openGeneration != bookOpenGeneration || currentBookUri != uriString) return@launch
                val lastChapter = savedPosition?.chapterIndex ?: userPrefs.getLastChapter(uriString).first() ?: 0
                val lastSegment = savedPosition?.segmentIndex
                    ?: userPrefs.getLastSegmentIndex(uriString).first()
                    ?: 0
                val lastScroll = userPrefs.getLastScroll(uriString).first() ?: 0f
                loadChapter(
                    index = lastChapter,
                    segmentIndex = lastSegment,
                    scrollFraction = lastScroll,
                    initialParagraphIndex = savedPosition?.paragraphIndex,
                    initialParagraphPageOffset = savedPosition?.paragraphPageOffset ?: 0,
                    initialParagraphProgress = savedPosition?.paragraphProgress,
                )

                // One-time check and populate missing book metadata in BOOX database
                viewModelScope.launch(Dispatchers.IO) {
                    val (storagePath, _) = readerRepository.resolveBookPathAndFileName(book, uriString)
                    if (storagePath.isNotBlank()) {
                        onyxMetadataSync.ensureMetadataPopulated(
                            bookPath = storagePath,
                            title = book.title,
                            author = book.author,
                            publisher = book.publisher,
                            language = book.language,
                            isbn = book.identifier.orEmpty(),
                            description = book.description
                        )
                    }
                }
            } catch (e: Exception) {
                if (openGeneration == bookOpenGeneration && currentBookUri == uriString) {
                    _state.value = ReaderState.Error("Failed to open book: ${e.message}")
                }
            }
        }
    }

    private fun isSameLanguage(bookLanguage: String, targetLanguage: String): Boolean {
        return com.drobosoft.DReader.ui.reader.isSameLanguage(bookLanguage, targetLanguage)
    }

    private suspend fun loadChapter(
        index: Int,
        segmentIndex: Int = 0,
        scrollFraction: Float = 0f,
        scrollToLastPage: Boolean = false,
        targetFragment: String? = null,
        requestPage: Int? = null,
        initialParagraphIndex: Int? = null,
        initialParagraphPageOffset: Int = 0,
        initialParagraphProgress: Float? = null,
    ) {
        val book = currentBook ?: return
        val bookUri = currentBookUri ?: return
        val safeIndex = index.coerceIn(0, book.chapters.lastIndex)
        val chapterObj = book.chapters[safeIndex]
        val maxSeg = (chapterObj.segments.size - 1).coerceAtLeast(0)
        val safeSeg = segmentIndex.coerceIn(0, maxSeg)

        val isNewSegment = safeIndex != currentChapterIndex || safeSeg != currentSegmentIndex
        currentChapterIndex = safeIndex
        currentSegmentIndex = safeSeg
        ignoreNextReflowAnchorUpdate = false
        (_state.value as? ReaderState.Success)?.let { current ->
            _state.value = current.copy(isPaginationStable = false)
        }
        currentReadingAnchorIndex = initialParagraphIndex
        currentReadingAnchorPageOffset = if (initialParagraphIndex != null) initialParagraphPageOffset.coerceAtLeast(0) else 0
        currentReadingAnchorProgress = initialParagraphProgress?.takeIf { it.isFinite() }?.coerceIn(0f, 1f)
        val loadGeneration = ++chapterLoadGeneration

        lastChapterLoadTime = System.currentTimeMillis()

        val knownTotalPages = if (safeSeg == 0) chapterPageCounts[safeIndex] else null
        pendingPageRequest = null
        pendingPageRequestId = null

        if (requestPage != null) {
            pendingScrollFraction = null
            pendingPageRequest = requestPage
            pendingPageRequestId = ++nextPageRequestId
            if (isNewSegment) currentPageInfo = ChapterPageInfo(requestPage, knownTotalPages ?: requestPage)
        } else if (scrollToLastPage) {
            pendingScrollFraction = 1f
            currentPageInfo = ChapterPageInfo(knownTotalPages ?: 1, knownTotalPages ?: 1)
        } else if (scrollFraction > 0f) {
            pendingScrollFraction = scrollFraction.coerceIn(0f, 1f)
            val estimatedPage = knownTotalPages?.let { (scrollFraction.coerceIn(0f, 1f) * (it - 1)).roundToInt() + 1 } ?: 1
            currentPageInfo = ChapterPageInfo(estimatedPage, knownTotalPages ?: 1)
        } else {
            pendingScrollFraction = null
            currentPageInfo = ChapterPageInfo(1, knownTotalPages ?: 1)
        }
        val pageRequestId = pendingPageRequestId ?: 0L

        val initialNavJson = when {
            initialParagraphIndex != null -> JSONObject().apply {
                put("type", "anchor")
                put("paragraphIndex", initialParagraphIndex)
                put("pageOffset", currentReadingAnchorPageOffset)
                currentReadingAnchorProgress?.let { put("paragraphProgress", it.toDouble()) }
            }.toString()
            !targetFragment.isNullOrBlank() -> JSONObject().apply {
                put("type", "fragment")
                put("id", targetFragment)
            }.toString()
            scrollToLastPage -> JSONObject().put("type", "lastPage").toString()
            requestPage != null -> JSONObject().put("type", "page").put("page", requestPage).toString()
            scrollFraction > 0f -> JSONObject().put("type", "fraction")
                .put("fraction", scrollFraction.coerceIn(0f, 1f).toDouble()).toString()
            else -> JSONObject().put("type", "page").put("page", 1).toString()
        }

        try {
            val rendered = EpubEngine.renderSegmentForWeb(book, safeIndex, safeSeg, settings.value, initialNavJson)
            if (loadGeneration != chapterLoadGeneration || currentBookUri != bookUri) return
            _state.value = ReaderState.Success(
                book = book,
                currentChapterIndex = safeIndex,
                currentSegmentIndex = safeSeg,
                currentChapter = rendered,
                initialScrollFraction = scrollFraction,
                pageInfo = currentPageInfo,
                requestPage = requestPage,
                pageRequestId = pageRequestId,
                initialParagraphIndex = initialParagraphIndex,
                initialParagraphPageOffset = currentReadingAnchorPageOffset,
                initialParagraphProgress = currentReadingAnchorProgress,
                positionRequestId = loadGeneration,
                bookProgress = calculateBookProgress(book, safeIndex, safeSeg, currentPageInfo),
                isPaginationStable = false,
            )
            if (initialParagraphIndex != null) {
                userPrefs.saveReadingPosition(
                    bookUri, safeIndex, initialParagraphIndex, currentReadingAnchorPageOffset, currentReadingAnchorProgress, safeSeg
                )
            } else {
                userPrefs.saveLastChapter(bookUri, safeIndex, scrollFraction, safeSeg)
            }
        } catch (e: Exception) {
            if (e is CancellationException || e.message?.contains("scoped flow was cancelled") == true) throw e
            if (loadGeneration == chapterLoadGeneration && currentBookUri == bookUri) {
                _state.value = ReaderState.Error("Failed to render chapter: ${e.message}")
            }
        }
    }

    private fun calculateBookProgress(
        book: EpubBook,
        chapterIndex: Int,
        segmentIndex: Int,
        info: ChapterPageInfo
    ): BookProgress = BookProgressCalculator.calculateBookProgress(
        book = book,
        chapterIndex = chapterIndex,
        segmentIndex = segmentIndex,
        info = info,
        estimatedCharsPerPage = BookProgressCalculator.estimateCharsPerPageFromSettings(settings.value),
        measuredChapterPages = emptyMap(),
    )

    private fun recordMeasuredChapterPages(
        book: EpubBook,
        chapterIndex: Int,
        segmentIndex: Int,
        pages: Int,
    ) {
        val chapter = book.chapters.getOrNull(chapterIndex) ?: return
        if (segmentIndex != 0 || chapter.segments.size != 1 || pages <= 0) return

        chapterPageCounts[chapterIndex] = pages
    }

    private fun estimatedBookPageFromProgress(
        progress: Double,
        totalPages: Int
    ): Int {
        return BookProgressCalculator.estimatedBookPageFromProgress(progress, totalPages)
    }

    fun onPageInfoChanged(
        chapterIndex: Int,
        segmentIndex: Int,
        info: ChapterPageInfo,
        fromReflow: Boolean = false,
        completedPageRequestId: Long? = null,
    ) {
        val s = _state.value as? ReaderState.Success ?: return

        readerLifecycleDebug {
            "PAGE_INFO_IN: chapter=$chapterIndex segment=$segmentIndex " +
                    "info=${info.currentPage}/${info.totalPages} " +
                    "request=${s.requestPage} requestId=${s.pageRequestId} " +
                    "completedRequestId=$completedPageRequestId pendingFrac=$pendingScrollFraction " +
                    "pendingPageReq=$pendingPageRequest pendingPageReqId=$pendingPageRequestId " +
                    "stable=${s.isPaginationStable} reflow=$fromReflow"
        }

        if (chapterIndex != currentChapterIndex ||
            segmentIndex != currentSegmentIndex ||
            chapterIndex != s.currentChapterIndex ||
            segmentIndex != s.currentSegmentIndex
        ) {
            readerLifecycleDebug {
                "PAGE_INFO_IGNORED_STALE_SEGMENT: callback=$chapterIndex:$segmentIndex " +
                        "current=$currentChapterIndex:$currentSegmentIndex " +
                        "state=${s.currentChapterIndex}:${s.currentSegmentIndex}"
            }
            return
        }

        val activeCharCount = s.book.chapters.getOrNull(s.currentChapterIndex)
            ?.segments?.getOrNull(s.currentSegmentIndex)?.charCount
            ?: s.book.chapters.getOrNull(s.currentChapterIndex)?.charCount
            ?: 0
        if (info.totalPages <= 1 && activeCharCount > 10_000) return

        if (fromReflow) {
            ignoreNextReflowAnchorUpdate = true
            if (pendingPageRequestId != null) return
            if (currentPageInfo != info) {
                recordMeasuredChapterPages(s.book, chapterIndex, segmentIndex, info.totalPages)
                currentPageInfo = info
                val bookProgress = calculateBookProgress(s.book, s.currentChapterIndex, s.currentSegmentIndex, info)
                _state.value = s.copy(
                    pageInfo = info,
                    bookProgress = bookProgress,
                    isPaginationStable = true,
                )
                onScrollProgressChanged(if (info.totalPages > 1) progressToFraction(info) else 0f)
            }
            return
        }

        val activePageRequestId = pendingPageRequestId
        if (activePageRequestId != null && completedPageRequestId != activePageRequestId) {
            readerLifecycleDebug {
                "PAGE_INFO_IGNORED: completedRequestId=$completedPageRequestId, " +
                        "waitingForRequestId=$activePageRequestId"
            }
            return
        } else if (activePageRequestId == null && completedPageRequestId != null) {
            readerLifecycleDebug {
                "PAGE_INFO_IGNORED_STALE_REQUEST: completedRequestId=$completedPageRequestId"
            }
            return
        }

        if (activePageRequestId != null) {
            pendingPageRequest = null
            pendingPageRequestId = null
        }

        if (pendingScrollFraction != null && !s.isPaginationStable) {
            pendingScrollFraction = null
        }

        if (currentPageInfo != info || !s.isPaginationStable || s.requestPage != null) {
            recordMeasuredChapterPages(s.book, chapterIndex, segmentIndex, info.totalPages)

            currentPageInfo = info
            val book = s.book
            val bookProgress = calculateBookProgress(book, s.currentChapterIndex, s.currentSegmentIndex, info)
            _state.value = s.copy(
                pageInfo = info,
                requestPage = null,
                bookProgress = bookProgress,
                isPaginationStable = true,
            )

            onScrollProgressChanged(if (info.totalPages > 1) progressToFraction(info) else 0f)

            val bookUri = currentBookUri.orEmpty()
            val title = book.title
            viewModelScope.launch {
                rescanRequest.emit(Unit)
                val (storagePath, fileName) = readerRepository.resolveBookPathAndFileName(book, bookUri)
                onyxMetadataSync.sync(
                    bookPath = storagePath,
                    currentPage = bookProgress.estimatedCurrentBookPage,
                    totalPages = bookProgress.estimatedTotalBookPages,
                    fileName = fileName,
                    bookTitle = title
                )
            }
        }
    }

    fun onReadingAnchorChanged(
        chapterIndex: Int,
        segmentIndex: Int,
        paragraphIndex: Int,
        pageOffset: Int,
        paragraphProgress: Float?,
    ) {
        if (ignoreNextReflowAnchorUpdate && currentReadingAnchorIndex != null) {
            ignoreNextReflowAnchorUpdate = false
            return
        }
        if (paragraphIndex < 0 || chapterIndex != currentChapterIndex || segmentIndex != currentSegmentIndex) return
        val state = _state.value as? ReaderState.Success ?: return
        if (chapterIndex != state.currentChapterIndex || segmentIndex != state.currentSegmentIndex) return

        val safePageOffset = pageOffset.coerceAtLeast(0)
        val safeProgress = paragraphProgress?.takeIf { it.isFinite() }?.coerceIn(0f, 1f)
        if (currentReadingAnchorIndex == paragraphIndex &&
            currentReadingAnchorPageOffset == safePageOffset &&
            currentReadingAnchorProgress == safeProgress
        ) return
        currentReadingAnchorIndex = paragraphIndex
        currentReadingAnchorPageOffset = safePageOffset
        currentReadingAnchorProgress = safeProgress
        flushReadingPosition()
    }

    private fun isChapterTransitionSafe(s: ReaderState.Success): Boolean {
        val charCount = s.book.chapters.getOrNull(s.currentChapterIndex)?.charCount ?: 0
        val timeSinceLoad = System.currentTimeMillis() - lastChapterLoadTime
        if (timeSinceLoad < 1500 && s.pageInfo.totalPages <= 1 && charCount > 1000) {
            return false
        }
        return true
    }

    fun onNextPage() {
        ignoreNextReflowAnchorUpdate = false
        val pdfState = _state.value as? ReaderState.PdfSuccess
        if (pdfState != null) {
            if (pdfState.currentPage < pdfState.totalPages) {
                onPdfPageSelected(pdfState.currentPage + 1)
            }
            return
        }

        val s = _state.value as? ReaderState.Success ?: return
        if (!s.isPaginationStable) {
            readerLifecycleDebug { "PAGE_TURN_IGNORED: direction=next reason=pagination-not-stable" }
            return
        }

        val basePage = pendingPageRequest ?: currentPageInfo.currentPage
        if (basePage < currentPageInfo.totalPages) {
            val targetPage = basePage + 1
            pendingPageRequest = targetPage
            val requestId = ++nextPageRequestId
            pendingPageRequestId = requestId
            _state.value = s.copy(
                requestPage = targetPage,
                pageRequestId = requestId,
            )
        } else if (currentSegmentIndex + 1 < s.book.chapters[currentChapterIndex].segments.size) {
            viewModelScope.launch {
                loadChapter(currentChapterIndex, segmentIndex = currentSegmentIndex + 1)
            }
        } else if (currentChapterIndex < s.book.chapters.lastIndex) {
            if (isChapterTransitionSafe(s)) {
                viewModelScope.launch {
                    loadChapter(currentChapterIndex + 1, segmentIndex = 0)
                }
            }
        }
    }

    fun onPrevPage() {
        ignoreNextReflowAnchorUpdate = false
        val pdfState = _state.value as? ReaderState.PdfSuccess
        if (pdfState != null) {
            if (pdfState.currentPage > 1) {
                onPdfPageSelected(pdfState.currentPage - 1)
            }
            return
        }

        val s = _state.value as? ReaderState.Success ?: return
        if (!s.isPaginationStable) {
            readerLifecycleDebug { "PAGE_TURN_IGNORED: direction=previous reason=pagination-not-stable" }
            return
        }

        val basePage = pendingPageRequest ?: currentPageInfo.currentPage
        if (basePage > 1) {
            val targetPage = basePage - 1
            pendingPageRequest = targetPage
            val requestId = ++nextPageRequestId
            pendingPageRequestId = requestId
            _state.value = s.copy(
                requestPage = targetPage,
                pageRequestId = requestId,
            )
        } else if (currentSegmentIndex > 0) {
            viewModelScope.launch {
                loadChapter(currentChapterIndex, segmentIndex = currentSegmentIndex - 1, scrollToLastPage = true)
            }
        } else if (currentChapterIndex > 0) {
            if (isChapterTransitionSafe(s)) {
                viewModelScope.launch {
                    val prevLastSeg = (s.book.chapters[currentChapterIndex - 1].segments.size - 1).coerceAtLeast(0)
                    loadChapter(currentChapterIndex - 1, segmentIndex = prevLastSeg, scrollToLastPage = true)
                }
            }
        }
    }

    fun onNextChapter() {
        viewModelScope.launch {
            val book = currentBook ?: return@launch
            if (currentChapterIndex < book.chapters.lastIndex) {
                addCurrentPositionToHistory()
                loadChapter(currentChapterIndex + 1)
            }
        }
    }

    fun onPrevChapter() {
        viewModelScope.launch {
            if (currentChapterIndex > 0) {
                addCurrentPositionToHistory()
                loadChapter(currentChapterIndex - 1, segmentIndex = 0)
            }
        }
    }

    fun flushReadingPosition() {
        val bookUri = currentBookUri ?: return
        val state = _state.value as? ReaderState.Success ?: return
        val chapterIdx = state.currentChapterIndex
        val segmentIdx = state.currentSegmentIndex
        val scrollFraction = if (currentPageInfo.totalPages > 1) {
            progressToFraction(currentPageInfo)
        } else {
            0f
        }
        val anchorIdx = currentReadingAnchorIndex
        val anchorOffset = currentReadingAnchorPageOffset
        val anchorProgress = currentReadingAnchorProgress

        positionSaveJob?.cancel()
        positionSaveJob = viewModelScope.launch {
            if (anchorIdx != null) {
                userPrefs.saveReadingPosition(
                    bookUri,
                    chapterIdx,
                    anchorIdx,
                    anchorOffset,
                    anchorProgress,
                    segmentIdx,
                )
            }
            userPrefs.saveLastScroll(bookUri, scrollFraction)
        }
    }

    fun onScrollProgressChanged(progress: Float) {
        if (progress.isFinite()) flushReadingPosition()
    }

    fun onSeekPage(page: Int) {
        ignoreNextReflowAnchorUpdate = false
        val s = _state.value as? ReaderState.Success ?: return
        val targetPage = page.coerceIn(1, currentPageInfo.totalPages.coerceAtLeast(1))
        pendingPageRequest = targetPage
        val requestId = ++nextPageRequestId
        pendingPageRequestId = requestId
        _state.value = s.copy(requestPage = targetPage, pageRequestId = requestId)
    }

    fun onSeekFraction(fraction: Float) {
        val state = _state.value as? ReaderState.Success ?: return
        val safeFraction = fraction.coerceIn(0f, 1f)
        if (kotlin.math.abs(state.bookProgress.totalProgression.toFloat() - safeFraction) < 0.0001f) return
        addCurrentPositionToHistory()
        val target = BookProgressCalculator.resolveSeekTarget(state.book, safeFraction)
        viewModelScope.launch {
            loadChapter(
                index = target.chapterIndex,
                segmentIndex = target.segmentIndex,
                scrollFraction = target.scrollFraction,
            )
        }
    }

    fun requestRefresh(view: View, mode: RefreshMode) {
        if (settings.value.booxOptimization) eInkManager.requestRefresh(view, mode)
    }

    private var pageCountSinceFullRefresh = 0
    fun onPageTurned(view: View) {
        pageCountSinceFullRefresh++
        val interval = settings.value.fullRefreshInterval
        if (interval > 0 && pageCountSinceFullRefresh >= interval) {
            requestRefresh(view, RefreshMode.FULL)
            pageCountSinceFullRefresh = 0
        } else {
            val pageRefreshMode = if (settings.value.refreshMode.equals("QUALITY", ignoreCase = true)) {
                RefreshMode.QUALITY
            } else {
                RefreshMode.FAST
            }
            requestRefresh(view, pageRefreshMode)
        }
    }

    fun toggleMenu() { _isMenuOpen.value = !_isMenuOpen.value }
    fun closeMenu() { _isMenuOpen.value = false }
    fun openPagePicker() { _isPagePickerOpen.value = true }
    fun closePagePicker() { _isPagePickerOpen.value = false }
    fun openTOC() { _isTOCVisible.value = true }
    fun closeTOC() { _isTOCVisible.value = false }
    fun onSearchQueryChanged(query: String) {
        val totalPages = (_state.value as? ReaderState.Success)?.bookProgress?.estimatedTotalBookPages ?: 1
        searchEngine.onQueryChanged(query, currentBook, totalPages)
    }

    private fun cancelBookSearch() {
        searchEngine.cancel()
    }

    fun onSearchResultClicked(result: BookSearchResult) {
        viewModelScope.launch {
            val current = _state.value as? ReaderState.Success
            if (current?.currentChapterIndex != result.chapterIndex ||
                current.currentSegmentIndex != result.segmentIndex ||
                kotlin.math.abs(progressToFraction(current.pageInfo) - result.scrollFraction) >= 0.0001f
            ) {
                addCurrentPositionToHistory()
            }
            loadChapter(result.chapterIndex, segmentIndex = result.segmentIndex, scrollFraction = result.scrollFraction)
            closeTOC()
        }
    }

    fun toggleBookmark() {
        val bookUri = currentBookUri ?: return
        val currentPosition = when (val currentState = _state.value) {
            is ReaderState.Success -> {
                val currentFraction = progressToFraction(currentState.pageInfo)
                val existing = _bookmarks.value.find {
                    it.chapterIndex == currentState.currentChapterIndex &&
                        it.segmentIndex == currentState.currentSegmentIndex &&
                        abs(it.scrollFraction - currentFraction) < 0.01
                }
                val newList = if (existing != null) {
                    _bookmarks.value.filter { it != existing }
                } else {
                    viewModelScope.launch {
                        val plainText = try {
                            EpubEngine.readChapterSegmentTexts(
                                currentState.book,
                                currentState.currentChapterIndex,
                            ).getOrNull(currentState.currentSegmentIndex)
                        } catch (e: CancellationException) {
                            throw e
                        } catch (_: Exception) {
                            null
                        } ?: try {
                            Jsoup.parse(currentState.currentChapter.html).text()
                        } catch (_: Exception) {
                            ""
                        }
                        val snippet = extractCleanSnippet(plainText, currentFraction, targetLength = 180)
                        val anchorParagraphIndex = currentReadingAnchorIndex?.takeIf {
                            currentChapterIndex == currentState.currentChapterIndex &&
                                currentSegmentIndex == currentState.currentSegmentIndex
                        }
                        val updatedBookmarks = _bookmarks.value + Bookmark(
                            chapterIndex = currentState.currentChapterIndex,
                            segmentIndex = currentState.currentSegmentIndex,
                            chapterTitle = currentState.currentChapter.title,
                            scrollFraction = currentFraction,
                            estimatedPage = currentState.bookProgress.estimatedCurrentBookPage,
                            snippet = snippet,
                            paragraphIndex = anchorParagraphIndex,
                        )
                        _bookmarks.value = updatedBookmarks
                        saveBookmarks(bookUri, updatedBookmarks)
                    }
                    return
                }
                _bookmarks.value = newList
                saveBookmarks(bookUri, newList)
                return
            }
            is ReaderState.PdfSuccess -> currentState
            else -> return
        }
        val current = _bookmarks.value
        val pageIndex = currentPosition.currentPage - 1
        val exists = current.find { it.chapterIndex == pageIndex }
        val newList = if (exists != null) {
            current.filter { it != exists }
        } else {
            current + Bookmark(
                chapterIndex = pageIndex,
                chapterTitle = "Page ${currentPosition.currentPage}",
                scrollFraction = 0f,
                estimatedPage = currentPosition.currentPage
            )
        }
        _bookmarks.value = newList
        saveBookmarks(bookUri, newList)
    }

    fun onBookmarkClicked(bookmark: Bookmark) {
        viewModelScope.launch {
            when (val current = _state.value) {
                is ReaderState.Success -> {
                    if (current.currentChapterIndex != bookmark.chapterIndex ||
                        current.currentSegmentIndex != bookmark.segmentIndex ||
                        kotlin.math.abs(progressToFraction(current.pageInfo) - bookmark.scrollFraction) >= 0.0001f
                    ) {
                        addCurrentPositionToHistory()
                    }
                    loadChapter(
                        bookmark.chapterIndex,
                        segmentIndex = bookmark.segmentIndex,
                        scrollFraction = bookmark.scrollFraction,
                        initialParagraphIndex = bookmark.paragraphIndex,
                    )
                }
                is ReaderState.PdfSuccess -> {
                    val targetPage = (bookmark.chapterIndex + 1).coerceIn(1, current.totalPages)
                    if (current.currentPage != targetPage) addCurrentPositionToHistory()
                    onPdfPageSelected(targetPage)
                }
                else -> return@launch
            }
            closeTOC()
        }
    }

    private fun saveBookmarks(bookId: String, bookmarks: List<Bookmark>) {
        viewModelScope.launch {
            val array = JSONArray()
            bookmarks.forEach { array.put(it.toJSON()) }
            userPrefs.saveBookmarks(bookId, array.toString())
        }
    }

    fun extractCleanSnippet(plainText: String, progressFraction: Float, targetLength: Int = 180): String {
        return BookmarkSnippetExtractor.extractCleanSnippet(plainText, progressFraction, targetLength)
    }

    fun getEstimatedPageForBookmark(bookmark: Bookmark): Int {
        val state = _state.value as? ReaderState.Success
        return BookProgressCalculator.getEstimatedPageForBookmark(state, bookmark)
    }

    fun deleteBookmark(bookmark: Bookmark) {
        val bookUri = currentBookUri ?: return
        val newList = _bookmarks.value.filter { it != bookmark }
        _bookmarks.value = newList
        saveBookmarks(bookUri, newList)
    }

    fun updateSettings(update: (UserSettings) -> UserSettings) {
        val activeBookUri = currentBookUri.takeIf { _state.value is ReaderState.Success }
        viewModelScope.launch {
            userPrefs.updateSettings(update)
            if (activeBookUri != null && currentBookUri == activeBookUri) {
                val activeSettings = userPrefs.userSettings.first()
                userPrefs.saveBookTranslationSettings(
                    activeBookUri,
                    BookTranslationSettings(
                        showTranslations = activeSettings.showTranslations,
                        manualTranslation = activeSettings.manualTranslation
                    )
                )
            }
        }
    }

    fun onChapterSelected(index: Int) {
        viewModelScope.launch {
            if (index != currentChapterIndex || currentSegmentIndex != 0) addCurrentPositionToHistory()
            loadChapter(index, segmentIndex = 0)
            closeTOC()
        }
    }

    fun onTargetSelected(target: EpubTarget) {
        val book = currentBook ?: return
        val path = target.entryPath ?: return
        val fragment = target.fragment?.ifBlank { null }
        var targetChapter = -1
        var targetSegment = 0
        if (fragment != null) {
            targetChapter = book.chapters.indexOfFirst {
                it.archivePath.equals(path, ignoreCase = true) && it.fragment == fragment
            }
        }
        if (targetChapter < 0) {
            for (chapter in book.chapters) {
                val segment = chapter.segments.firstOrNull { it.archivePath.equals(path, ignoreCase = true) }
                if (segment != null) {
                    targetChapter = chapter.chapterIndex
                    targetSegment = segment.segmentIndex
                    break
                }
            }
        }
        if (targetChapter >= 0) {
            viewModelScope.launch {
                addCurrentPositionToHistory()
                loadChapter(targetChapter, segmentIndex = targetSegment, targetFragment = fragment)
                closeTOC()
            }
        }
    }

    fun goBackToPreviousPosition() {
        val previous = historyTracker.pop() ?: return
        if (previous.pdfPage != null) {
            onPdfPageSelected(previous.pdfPage)
            return
        }
        viewModelScope.launch {
            loadChapter(
                index = previous.chapterIndex,
                segmentIndex = previous.segmentIndex,
                scrollFraction = previous.scrollFraction,
                initialParagraphIndex = previous.paragraphIndex,
                initialParagraphPageOffset = previous.paragraphPageOffset,
                initialParagraphProgress = previous.paragraphProgress
            )
        }
    }

    private fun addCurrentPositionToHistory() {
        val entry = when (val current = _state.value) {
            is ReaderState.Success -> {
                if (!current.isPaginationStable) return
                ReadingHistoryEntry(
                    chapterIndex = current.currentChapterIndex,
                    segmentIndex = current.currentSegmentIndex,
                    scrollFraction = progressToFraction(current.pageInfo),
                    paragraphIndex = currentReadingAnchorIndex
                        ?.takeIf {
                            currentChapterIndex == current.currentChapterIndex &&
                                currentSegmentIndex == current.currentSegmentIndex
                        },
                    paragraphPageOffset = currentReadingAnchorPageOffset,
                    paragraphProgress = currentReadingAnchorProgress
                )
            }
            is ReaderState.PdfSuccess -> ReadingHistoryEntry(
                chapterIndex = 0,
                scrollFraction = if (current.totalPages <= 1) 0f else {
                    (current.currentPage - 1).toFloat() / (current.totalPages - 1).toFloat()
                },
                pdfPage = current.currentPage
            )
            else -> return
        }
        historyTracker.push(entry)
    }

    fun updateSelection(text: String, locator: Any?, isDragging: Boolean) {
        _selection.value = ReaderSelection(text = text, isDragging = isDragging)
    }

    fun clearSelection() { _selection.value = null }

    fun retryTranslation(domId: String) =
        translationCoordinator.retryTranslation(domId)

    fun closeTermExplanation() =
        translationCoordinator.closeTermExplanation()

    fun explainTerm(rawInput: String) =
        translationCoordinator.explainTerm(rawInput)

    fun lookupRelatedTerm(term: String) =
        translationCoordinator.lookupRelatedTerm(term)

    fun goBackInTermExplanation() =
        translationCoordinator.goBackInTermExplanation()

    fun retryTermExplanation() =
        translationCoordinator.retryTermExplanation()

    data class ReaderSelection(val text: String, val isDragging: Boolean = false)
    
    fun onVisibleParagraphsScan(
        scan: Any,
        webView: WebView,
        epoch: String,
    ) {
        if (scan is VisibleParagraphScan) {
            translationCoordinator.onVisibleParagraphsScan(scan, webView, epoch)
        }
    }

    fun onManualTranslateParagraph(
        domId: String,
        text: String,
        webView: WebView,
    ) = translationCoordinator.onManualTranslateParagraph(domId, text, webView)
}
