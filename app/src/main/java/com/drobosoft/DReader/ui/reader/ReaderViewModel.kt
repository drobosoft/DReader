package com.drobosoft.DReader.ui.reader

import android.net.Uri
import android.provider.OpenableColumns
import android.util.Log
import android.view.View
import android.webkit.WebView
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.drobosoft.DReader.data.ReaderRepository
import com.drobosoft.DReader.data.BookTranslationSettings
import com.drobosoft.DReader.data.UserPreferencesRepository
import com.drobosoft.DReader.data.UserSettings
import com.drobosoft.DReader.data.resolveBookTranslationSettings
import com.drobosoft.DReader.data.OnyxMetadataSync
import com.drobosoft.DReader.data.OnyxPagePosition
import com.drobosoft.DReader.data.api.OpenAiCompatibleClient
import com.drobosoft.DReader.data.api.formatCleanErrorMessage
import com.drobosoft.DReader.data.db.TranslationDatabase
import android.content.Context
import android.graphics.Bitmap
import com.drobosoft.DReader.reader.pdf.PdfBook
import com.drobosoft.DReader.reader.pdf.PdfEngine
import com.drobosoft.DReader.reader.pdf.PdfInternalLink
import com.drobosoft.DReader.reader.pdf.PdfOutlineEntry
import com.drobosoft.DReader.reader.pdf.PdfSettings
import com.drobosoft.DReader.reader.epub.ChapterPageInfo
import com.drobosoft.DReader.reader.epub.EpubBook
import com.drobosoft.DReader.reader.epub.EpubEngine
import com.drobosoft.DReader.reader.epub.EpubTarget
import com.drobosoft.DReader.reader.epub.RenderedChapter
import com.drobosoft.DReader.ui.utils.EInkManager
import com.drobosoft.DReader.ui.utils.RefreshMode
import com.drobosoft.DReader.ui.utils.readerLifecycleDebug
import com.drobosoft.DReader.ui.settings.SettingsSection
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.jsoup.Jsoup
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import com.drobosoft.DReader.data.api.CronetManager
import com.drobosoft.DReader.data.api.CustomAiTranslationProvider
import com.drobosoft.DReader.data.api.DeepLOneshotProvider
import com.drobosoft.DReader.data.api.GoogleTranslateProvider
import com.drobosoft.DReader.data.api.LemmaResolver
import com.drobosoft.DReader.data.api.MockTranslateProvider
import com.drobosoft.DReader.data.api.TranslationProvider
import com.drobosoft.DReader.data.api.WiktionaryProvider
import com.drobosoft.DReader.data.api.ProviderFailure
import com.drobosoft.DReader.data.api.TranslationFailure
import com.drobosoft.DReader.data.api.retryRateLimitedWithFallback
import com.drobosoft.DReader.data.api.retryInvalidAiResponseOnce
import com.drobosoft.DReader.data.api.TranslationTextCleaner
import com.drobosoft.DReader.data.db.CachedTranslation
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Mutex
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.util.Collections
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.roundToInt

private const val MAX_READING_HISTORY_SIZE = 50

data class BookProgress(
    val currentChapterPage: Int,
    val totalChapterPages: Int,
    val totalProgression: Double,
    val chapterMarkers: List<Float>,
    val chapterWeights: List<Double>,
    val estimatedCurrentBookPage: Int,
    val estimatedTotalBookPages: Int
)

private data class ReadingHistoryEntry(
    val chapterIndex: Int,
    val scrollFraction: Float,
    val paragraphIndex: Int? = null,
    val paragraphPageOffset: Int = 0,
    val paragraphProgress: Float? = null,
    val pdfPage: Int? = null,
    val segmentIndex: Int = 0,
)

internal fun failedTranslationIdsForRetry(clickedDomId: String, failedDomIds: Set<String>): List<String> =
    if (clickedDomId in failedDomIds) failedDomIds.toList() else listOf(clickedDomId)

sealed class ReaderState {
    object Idle : ReaderState()
    object Loading : ReaderState()
    data class Success(
        val book: EpubBook,
        val currentChapterIndex: Int,
        val currentSegmentIndex: Int = 0,
        val currentChapter: RenderedChapter,
        val initialScrollFraction: Float,
        val pageInfo: ChapterPageInfo = ChapterPageInfo(1, 1),
        val requestPage: Int? = null,
        val pageRequestId: Long = 0L,
        val initialParagraphIndex: Int? = null,
        val initialParagraphPageOffset: Int = 0,
        val initialParagraphProgress: Float? = null,
        val positionRequestId: Long = 0L,
        val bookProgress: BookProgress =
            BookProgress(
                currentChapterPage = 1,
                totalChapterPages = 1,
                totalProgression = 0.0,
                chapterMarkers = emptyList(),
                chapterWeights = emptyList(),
                estimatedCurrentBookPage = 1,
                estimatedTotalBookPages = 1
            ),
        val isPaginationStable: Boolean = false
    ) : ReaderState()
    data class PdfSuccess(
        val pdfBook: PdfBook,
        val currentPage: Int,
        val totalPages: Int,
        val pdfSettings: PdfSettings,
        val currentBitmap: Bitmap? = null,
        val outline: List<PdfOutlineEntry> = emptyList(),
        val internalLinks: List<PdfInternalLink> = emptyList(),
        val isRendering: Boolean = false,
        val renderError: String? = null,
    ) : ReaderState()
    data class Error(val message: String) : ReaderState()
}

@OptIn(FlowPreview::class)
class ReaderViewModel(
    private val readerRepository: ReaderRepository,
    private val userPrefs: UserPreferencesRepository,
    private val database: TranslationDatabase,
    private val aiClient: OpenAiCompatibleClient,
    private val eInkManager: EInkManager
) : ViewModel() {

    private val onyxMetadataSync = OnyxMetadataSync(readerRepository.context)
    private val lemmaResolverLazy = lazy { LemmaResolver(readerRepository.context) }
    private val lemmaResolver get() = lemmaResolverLazy.value

    private val _state = MutableStateFlow<ReaderState>(ReaderState.Idle)
    val state: StateFlow<ReaderState> = _state.asStateFlow()
    private val _canGoBackToPreviousPosition = MutableStateFlow(false)
    val canGoBackToPreviousPosition: StateFlow<Boolean> = _canGoBackToPreviousPosition.asStateFlow()
    private val readingHistory = ArrayDeque<ReadingHistoryEntry>()

    val settings: StateFlow<UserSettings> = userPrefs.userSettings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserSettings()
        )

    val translationDiagnostics = MutableStateFlow(TranslationDiagnostics())
    val rescanRequest = MutableSharedFlow<Unit>()
    val clearTranslationsRequest = MutableSharedFlow<Unit>()
    val resetParagraphRequest = MutableSharedFlow<String>()
    
    private val inFlightDomIds = Collections.synchronizedSet(mutableSetOf<String>())
    private val failedTranslationDomIds = Collections.synchronizedSet(mutableSetOf<String>())
    private val aiRequestMutex = Mutex()
    private var lastAiRequestStartedAtMs = 0L
    private var currentEpoch: String? = null
    private var lastChapterLoadTime: Long = 0
    @Volatile private var bookOpenGeneration = 0L
    private var chapterLoadGeneration = 0L
    private val chapterPageCounts = mutableMapOf<Int, Int>()
    private var pendingScrollFraction: Float? = null
    private var estimatedCharsPerPage: Double? = null
    private var pendingPageRequest: Int? = null
    private var nextPageRequestId = 0L
    private var pendingPageRequestId: Long? = null
    private var currentReadingAnchorIndex: Int? = null
    private var currentReadingAnchorPageOffset: Int = 0
    private var currentReadingAnchorProgress: Float? = null
    @Volatile private var bookSearchGeneration = 0L
    private var bookSearchJob: Job? = null

    private val _termExplanation = MutableStateFlow<TermExplanation?>(null)
    val termExplanation: StateFlow<TermExplanation?> = _termExplanation.asStateFlow()

    private val _isExplainingTerm = MutableStateFlow(false)
    val isExplainingTerm: StateFlow<Boolean> = _isExplainingTerm.asStateFlow()

    private val _explanationError = MutableStateFlow<String?>(null)
    val explanationError: StateFlow<String?> = _explanationError.asStateFlow()

    private val _selectedText = MutableStateFlow("")
    val selectedText: StateFlow<String> = _selectedText.asStateFlow()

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
                inFlightDomIds.clear()
                failedTranslationDomIds.clear()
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
                        it.fontFamily, it.serifFont, it.sansSerifFont, it.monospaceFont, it.bwTheme
                    )
                }
                .distinctUntilChanged()
                .drop(1)
                .debounce(400)
                .collectLatest { 
                    val s = _state.value as? ReaderState.Success ?: return@collectLatest
                    estimatedCharsPerPage = null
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
        if (info.totalPages <= 1) return 0f
        return (info.currentPage - 1).toFloat() / (info.totalPages - 1).toFloat().coerceAtLeast(1f)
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

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow<List<BookSearchResult>>(emptyList())
    val searchResults: StateFlow<List<BookSearchResult>> = _searchResults.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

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

    @Volatile private var currentPdfEngine: PdfEngine? = null
    private var pdfRenderJob: Job? = null
    private var pdfSettingsUpdateJob: Job? = null
    @Volatile private var pdfRenderGeneration = 0L
    private var pdfTargetWidth = 1000
    private var pdfTargetHeight = 1400
    private var lastPdfRenderKey: PdfRenderKey? = null

    private data class PdfRenderKey(
        val uri: String,
        val pageIndex: Int,
        val width: Int,
        val height: Int,
        val settings: PdfSettings
    )

    override fun onCleared() {
        if (lemmaResolverLazy.isInitialized()) {
            lemmaResolverLazy.value.close()
        }
        currentBook?.archive?.close()
        super.onCleared()
        val engine = currentPdfEngine
        currentPdfEngine = null
        val activeRender = pdfRenderJob
        activeRender?.cancel()
        pdfSettingsUpdateJob?.cancel()
        if (activeRender?.isActive == true) {
            activeRender.invokeOnCompletion { engine?.close() }
        } else {
            engine?.close()
        }
    }

    private fun isPdfUri(context: Context, uri: Uri): Boolean {
        val uriStr = uri.toString().lowercase()
        if (uriStr.endsWith(".pdf") || uriStr.contains(".pdf?")) return true
        val mime = try { context.contentResolver.getType(uri) } catch (_: Exception) { null }
        return mime != null && mime.equals("application/pdf", ignoreCase = true)
    }

    private fun openPdfBook(
        uri: Uri,
        uriString: String,
        openGeneration: Long,
        previousEngine: PdfEngine?,
        previousRenderJob: Job?
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            var openedEngine: PdfEngine? = null
            try {
                previousRenderJob?.join()
                previousEngine?.close()
                if (openGeneration != bookOpenGeneration || currentBookUri != uriString) return@launch
                val engine = PdfEngine.open(readerRepository.context, uri)
                openedEngine = engine
                if (openGeneration != bookOpenGeneration || currentBookUri != uriString) {
                    return@launch
                }
                val pdfOutline = engine.readOutline()

                val (storagePath, fileName) = getRealBookPathAndFileName(null, uriString)
                val savedTitle = userPrefs.getBookTitleOverride(uriString).first()
                if (openGeneration != bookOpenGeneration || currentBookUri != uriString) return@launch
                val pdfBook = PdfBook(uriString, savedTitle ?: fileName, engine.pageCount)

                val globalSettings = settings.value
                val savedPdfSettings = userPrefs.getPdfSettings(uriString).first()
                if (openGeneration != bookOpenGeneration || currentBookUri != uriString) return@launch
                val pdfSettings = savedPdfSettings ?: PdfSettings(
                    autoCrop = globalSettings.pdfAutoCrop,
                    manualCropTopPct = globalSettings.pdfCropTopPct,
                    manualCropBottomPct = globalSettings.pdfCropBottomPct,
                    manualCropLeftPct = globalSettings.pdfCropLeftPct,
                    manualCropRightPct = globalSettings.pdfCropRightPct
                )

                val persistentUriString = if (uriString.startsWith("content://") && storagePath.isNotBlank() && File(storagePath).isFile) {
                    Uri.fromFile(File(storagePath)).toString()
                } else {
                    uriString
                }
                if (openGeneration != bookOpenGeneration || currentBookUri != uriString) return@launch
                userPrefs.saveLastBookUri(persistentUriString)

                val savedPos = userPrefs.getReadingPosition(uriString).first()
                if (openGeneration != bookOpenGeneration || currentBookUri != uriString) return@launch
                val savedPage = (savedPos?.chapterIndex ?: userPrefs.getLastChapter(uriString).first() ?: 0) + 1
                val currentPage = savedPage.coerceIn(1, engine.pageCount)
                val savedBookmarks = userPrefs.getBookmarks(uriString).first()?.let { json ->
                    val array = JSONArray(json)
                    List(array.length()) { index -> Bookmark.fromJSON(array.getJSONObject(index)) }
                }.orEmpty()

                val accepted = withContext(Dispatchers.Main.immediate) {
                    if (openGeneration != bookOpenGeneration || currentBookUri != uriString) {
                        false
                    } else {
                        currentPdfEngine = engine
                        _bookmarks.value = savedBookmarks
                        _state.value = ReaderState.PdfSuccess(
                            pdfBook = pdfBook,
                            currentPage = currentPage,
                            totalPages = engine.pageCount,
                            pdfSettings = pdfSettings,
                            outline = pdfOutline,
                            currentBitmap = null
                        )
                        true
                    }
                }
                if (!accepted) {
                    return@launch
                }
                openedEngine = null

                if (openGeneration != bookOpenGeneration || currentBookUri != uriString) return@launch
                onyxMetadataSync.sync(
                    bookPath = storagePath.ifBlank { uriString },
                    currentPage = currentPage,
                    totalPages = engine.pageCount,
                    fileName = fileName,
                    bookTitle = fileName
                )
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                if (openGeneration == bookOpenGeneration && currentBookUri == uriString) {
                    Log.e("ReaderLifecycle", "Failed to open PDF: ${e.message}", e)
                    withContext(Dispatchers.Main.immediate) {
                        if (openGeneration == bookOpenGeneration && currentBookUri == uriString) {
                            _state.value = ReaderState.Error("Failed to open PDF: ${e.message}")
                        }
                    }
                }
            } finally {
                openedEngine?.close()
            }
        }
    }

    fun renderPdfPage(width: Int, height: Int) {
        val s = _state.value as? ReaderState.PdfSuccess ?: return
        if (width <= 0 || height <= 0) return
        pdfTargetWidth = width
        pdfTargetHeight = height
        if (pdfSettingsUpdateJob?.isActive == true) return
        val key = PdfRenderKey(s.pdfBook.uriString, s.currentPage - 1, width, height, s.pdfSettings)
        if (lastPdfRenderKey == key && (s.currentBitmap != null || s.isRendering)) return
        requestPdfRender(s.currentPage, width, height, s.pdfSettings)
    }

    fun onPdfPageSelected(pageIndex: Int) {
        val s = _state.value as? ReaderState.PdfSuccess ?: return
        val targetPage = pageIndex.coerceIn(1, s.totalPages)
        if (targetPage == s.currentPage && s.currentBitmap != null) return
        requestPdfRender(targetPage, pdfTargetWidth, pdfTargetHeight, s.pdfSettings)
    }

    fun onSeekPdfPageSelected(pageIndex: Int) {
        val s = _state.value as? ReaderState.PdfSuccess ?: return
        val targetPage = pageIndex.coerceIn(1, s.totalPages)
        if (targetPage == s.currentPage) return
        addCurrentPositionToHistory()
        onPdfPageSelected(targetPage)
    }

    fun updatePdfSettings(update: (PdfSettings) -> PdfSettings) {
        val s = _state.value as? ReaderState.PdfSuccess ?: return
        val newSettings = update(s.pdfSettings)
        if (newSettings == s.pdfSettings) return
        _state.value = s.copy(pdfSettings = newSettings, isRendering = true, renderError = null)
        pdfSettingsUpdateJob?.cancel()
        pdfSettingsUpdateJob = viewModelScope.launch {
            delay(250)
            val current = _state.value as? ReaderState.PdfSuccess ?: return@launch
            if (current.pdfBook.uriString != s.pdfBook.uriString || current.pdfSettings != newSettings) return@launch
            userPrefs.savePdfSettings(current.pdfBook.uriString, newSettings)
            requestPdfRender(current.currentPage, pdfTargetWidth, pdfTargetHeight, newSettings)
        }
    }

    private fun requestPdfRender(
        targetPage: Int,
        width: Int,
        height: Int,
        pdfSettings: PdfSettings
    ) {
        val current = _state.value as? ReaderState.PdfSuccess ?: return
        val engine = currentPdfEngine ?: return
        val safePage = targetPage.coerceIn(1, current.totalPages)
        val key = PdfRenderKey(current.pdfBook.uriString, safePage - 1, width, height, pdfSettings)
        if (lastPdfRenderKey == key && (current.currentBitmap != null || current.isRendering)) return

        val renderId = ++pdfRenderGeneration
        pdfRenderJob?.cancel()
        lastPdfRenderKey = key
        _state.value = current.copy(
            currentPage = safePage,
            pdfSettings = pdfSettings,
            currentBitmap = if (safePage == current.currentPage) current.currentBitmap else null,
            internalLinks = if (safePage == current.currentPage && current.currentBitmap != null) {
                current.internalLinks
            } else {
                emptyList()
            },
            isRendering = true,
            renderError = null
        )

        pdfRenderJob = viewModelScope.launch(Dispatchers.IO) {
            val renderedPage = engine.renderPage(safePage - 1, width, height, pdfSettings)
            val bitmap = renderedPage?.bitmap
            var bitmapTransferredToState = false
            try {
                val acceptedTotalPages = withContext(Dispatchers.Main.immediate) {
                    val activeState = _state.value as? ReaderState.PdfSuccess
                        ?: return@withContext null
                    if (renderId != pdfRenderGeneration ||
                        currentPdfEngine !== engine ||
                        activeState.pdfBook.uriString != key.uri
                    ) return@withContext null

                    if (bitmap == null) {
                        _state.value = activeState.copy(
                            isRendering = false,
                            renderError = "Failed to render PDF page $safePage"
                        )
                    } else {
                        _state.value = activeState.copy(
                            currentPage = safePage,
                            currentBitmap = bitmap,
                            internalLinks = renderedPage.internalLinks,
                            isRendering = false,
                            renderError = null
                        )
                        bitmapTransferredToState = true
                    }
                    activeState.totalPages
                }
                if (acceptedTotalPages == null || bitmap == null) return@launch
                userPrefs.saveReadingPosition(key.uri, safePage - 1, 0)

                if (renderId != pdfRenderGeneration || currentBookUri != key.uri) return@launch
                val (storagePath, fileName) = getRealBookPathAndFileName(null, key.uri)
                if (renderId != pdfRenderGeneration || currentBookUri != key.uri) return@launch
                onyxMetadataSync.sync(
                    bookPath = storagePath.ifBlank { key.uri },
                    currentPage = safePage,
                    totalPages = acceptedTotalPages,
                    fileName = fileName,
                    bookTitle = fileName
                )
            } finally {
                if (!bitmapTransferredToState) bitmap?.recycle()
            }
        }
    }

    fun resetPdfSettingsToGlobal() {
        val s = _state.value as? ReaderState.PdfSuccess ?: return
        val global = settings.value
        val defaultSettings = PdfSettings(
            autoCrop = global.pdfAutoCrop,
            manualCropTopPct = global.pdfCropTopPct,
            manualCropBottomPct = global.pdfCropBottomPct,
            manualCropLeftPct = global.pdfCropLeftPct,
            manualCropRightPct = global.pdfCropRightPct
        )
        updatePdfSettings { defaultSettings }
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
        _termExplanation.value = null
        _isExplainingTerm.value = false
        _explanationError.value = null
        _selection.value = null
        _fullscreenImageUri.value = null
        _searchQuery.value = ""
        _searchResults.value = emptyList()
        _bookmarks.value = emptyList()
        readingHistory.clear()
        _canGoBackToPreviousPosition.value = false
        _settingsSection.value = null
        val openGeneration = ++bookOpenGeneration
        chapterLoadGeneration++
        val previousPdfEngine = currentPdfEngine
        val previousPdfRenderJob = pdfRenderJob
        previousPdfRenderJob?.cancel()
        pdfRenderJob = null
        pdfSettingsUpdateJob?.cancel()
        currentPdfEngine = null
        pdfRenderGeneration++
        lastPdfRenderKey = null
        pdfTargetWidth = 1000
        pdfTargetHeight = 1400
        val uriString = uri.toString()
        currentBookUri = uriString
        currentBook?.archive?.close()
        currentBook = null
        estimatedCharsPerPage = null
        chapterPageCounts.clear()
        currentPageInfo = ChapterPageInfo(1, 1)
        pendingPageRequest = null
        pendingPageRequestId = null
        pendingScrollFraction = null
        currentChapterIndex = 0
        currentSegmentIndex = 0
        currentReadingAnchorIndex = null
        currentReadingAnchorPageOffset = 0
        currentReadingAnchorProgress = null

        if (isPdfUri(readerRepository.context, uri)) {
            openPdfBook(uri, uriString, openGeneration, previousPdfEngine, previousPdfRenderJob)
            return
        }
        currentBookUri = uriString
        estimatedCharsPerPage = null
        viewModelScope.launch {
            if (openGeneration != bookOpenGeneration || currentBookUri != uriString) return@launch
            _state.value = ReaderState.Loading
            try {
                previousPdfRenderJob?.join()
                previousPdfEngine?.close()
                if (openGeneration != bookOpenGeneration || currentBookUri != uriString) return@launch
                val parsedBook = EpubEngine.parse(readerRepository.context, uri, uri.lastPathSegment ?: "Unknown")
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
                    val (storagePath, _) = getRealBookPathAndFileName(book, uriString)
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

    private fun normalizeLanguageCode(lang: String): String {
        val clean = lang.trim().lowercase()
        return when {
            clean.startsWith("cs") || clean.startsWith("cz") || clean.contains("czech") || clean.contains("čeština") || clean == "ces" -> "cs"
            clean.startsWith("sk") || clean.contains("slovak") || clean.contains("slovenčina") || clean == "slk" -> "sk"
            clean.startsWith("en") || clean.contains("english") || clean == "eng" -> "en"
            clean.startsWith("de") || clean.contains("german") || clean.contains("deutsch") || clean == "ger" -> "de"
            clean.startsWith("es") || clean.contains("spanish") || clean.contains("español") || clean == "spa" -> "es"
            clean.startsWith("fr") || clean.contains("french") || clean.contains("français") || clean == "fra" -> "fr"
            clean.startsWith("it") || clean.contains("italian") || clean.contains("italiano") || clean == "ita" -> "it"
            clean.startsWith("pl") || clean.contains("polish") || clean.contains("polski") || clean == "pol" -> "pl"
            clean.startsWith("ru") || clean.contains("russian") || clean.contains("русский") || clean == "rus" -> "ru"
            clean.length >= 2 -> clean.take(2)
            else -> clean
        }
    }

    private fun isSameLanguage(bookLanguage: String, targetLanguage: String): Boolean {
        if (bookLanguage.isBlank() || targetLanguage.isBlank()) return false
        val code1 = normalizeLanguageCode(bookLanguage)
        val code2 = normalizeLanguageCode(targetLanguage)
        return code1 == code2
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
    ): BookProgress {
        val chapters = book.chapters

        if (chapters.isEmpty()) {
            return BookProgress(
                currentChapterPage = 1,
                totalChapterPages = 1,
                totalProgression = 0.0,
                chapterMarkers = emptyList(),
                chapterWeights = emptyList(),
                estimatedCurrentBookPage = 1,
                estimatedTotalBookPages = 1
            )
        }

        /*
         * Global book position is based only on text length.
         *
         * This is intentionally independent of chapter pagination.
         * The current chapter still uses the exact WebView page information.
         */
        val weights = chapters.map { chapter ->
            chapter.charCount.toDouble().coerceAtLeast(1.0)
        }

        val totalWeight = weights.sum().coerceAtLeast(1.0)
        val totalCharacters = totalWeight
        val charsPerPage = estimatedCharsPerPage ?: 1500.0

        val estimatedTotalBookPages =
            ceil(totalCharacters / charsPerPage)
                .toInt()
                .coerceAtLeast(1)

        /*
         * Exact local progress inside the currently rendered chapter.
         */
        val chapterObj = chapters[chapterIndex]
        val chapterProgression = if (chapterObj.segments.size > 1) {
            val segWeights = chapterObj.segments.map { it.charCount.toDouble().coerceAtLeast(1.0) }
            val segTotal = segWeights.sum().coerceAtLeast(1.0)
            val segBefore = segWeights.take(segmentIndex.coerceIn(0, segWeights.size)).sum()
            val curSegWeight = segWeights.getOrElse(segmentIndex) { 1.0 }
            val segProg = if (info.totalPages > 1) {
                (info.currentPage - 1).toDouble() / (info.totalPages - 1).toDouble()
            } else {
                0.0
            }
            ((segBefore + curSegWeight * segProg) / segTotal).coerceIn(0.0, 1.0)
        } else if (info.totalPages > 1) {
            (info.currentPage - 1).toDouble() / (info.totalPages - 1).toDouble()
        } else {
            0.0
        }

        /*
         * Position of the current chapter in the logical book text.
         */
        val weightBefore = weights
            .take(chapterIndex)
            .sum()

        /*
         * Combine:
         *   - logical text position of previous chapters
         *   - exact local page position of current chapter
         *
         * This gives us a stable global progress without knowing
         * the page counts of any other chapters.
         */
        val chapterWeight = weights[chapterIndex]

        val currentLogicalCharacters = weightBefore + chapterWeight * chapterProgression

        val totalProgression = (currentLogicalCharacters / totalWeight).coerceIn(0.0, 1.0)

        val safeCurrentBookPage = estimatedBookPageFromProgress(totalProgression, estimatedTotalBookPages)

        /*
         * Chapter markers are also based on logical text position.
         */
        var cumulativeWeight = 0.0

        val markers = weights.map { weight ->
            val position = (cumulativeWeight / totalWeight).toFloat()
            cumulativeWeight += weight
            position.coerceIn(0f, 1f)
        }

        readerLifecycleDebug { "BOOK_PAGE_ESTIMATE: charsPerPage=$charsPerPage totalCharacters=$totalCharacters estimatedTotalPages=$estimatedTotalBookPages" }
        readerLifecycleDebug { "BOOK_PAGE_POSITION: chapter=$chapterIndex chapterProgress=$chapterProgression globalCharacters=$currentLogicalCharacters estimatedPage=$safeCurrentBookPage/$estimatedTotalBookPages" }

        return BookProgress(
            currentChapterPage = info.currentPage,
            totalChapterPages = info.totalPages,
            totalProgression = totalProgression,
            chapterMarkers = markers,
            chapterWeights = weights,
            estimatedCurrentBookPage = safeCurrentBookPage,
            estimatedTotalBookPages = estimatedTotalBookPages
        )
    }

    private fun estimatedBookPageFromProgress(
        progress: Double,
        totalPages: Int
    ): Int {
        if (totalPages <= 1) return 1

        return (
            progress.coerceIn(0.0, 1.0) *
                (totalPages - 1)
            ).roundToInt() + 1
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
            if (pendingPageRequestId != null) return
            if (currentPageInfo != info) {
                if (segmentIndex == 0) chapterPageCounts[chapterIndex] = info.totalPages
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
            if (segmentIndex == 0) chapterPageCounts[chapterIndex] = info.totalPages
            if (estimatedCharsPerPage == null && info.totalPages > 1 && activeCharCount >= 3000) {
                estimatedCharsPerPage = (activeCharCount.toDouble() / info.totalPages.toDouble()).coerceIn(800.0, 3000.0)
            }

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
                val (storagePath, fileName) = getRealBookPathAndFileName(book, bookUri)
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
        val bookUri = currentBookUri ?: return
        viewModelScope.launch {
            userPrefs.saveReadingPosition(bookUri, chapterIndex, paragraphIndex, safePageOffset, safeProgress, segmentIndex)
        }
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

    fun onScrollProgressChanged(progress: Float) {
        val bookUri = currentBookUri ?: return
        viewModelScope.launch { userPrefs.saveLastScroll(bookUri, progress) }
    }

    fun onSeekPage(page: Int) {
        val s = _state.value as? ReaderState.Success ?: return
        val targetPage = page.coerceIn(1, currentPageInfo.totalPages.coerceAtLeast(1))
        pendingPageRequest = targetPage
        val requestId = ++nextPageRequestId
        pendingPageRequestId = requestId
        _state.value = s.copy(requestPage = targetPage, pageRequestId = requestId)
    }

    fun onSeekFraction(fraction: Float) {
        val s = _state.value as? ReaderState.Success ?: return
        val book = s.book

        val safeFraction = fraction.coerceIn(0f, 1f)
        if (kotlin.math.abs(s.bookProgress.totalProgression.toFloat() - safeFraction) < 0.0001f) return
        addCurrentPositionToHistory()

        readerLifecycleDebug { "SEEK_LOGICAL: fraction=$safeFraction" }

        /*
         * The whole book is treated as one continuous logical text.
         * No chapter page counts are used here.
         */
        val weights = book.chapters.map { chapter ->
            chapter.charCount.toDouble().coerceAtLeast(1.0)
        }

        val totalWeight = weights.sum().coerceAtLeast(1.0)
        val targetPosition = safeFraction.toDouble() * totalWeight

        var cumulativeWeight = 0.0

        for (i in book.chapters.indices) {
            val chapterWeight = weights[i]

            val chapterEnd = cumulativeWeight + chapterWeight

            if (targetPosition <= chapterEnd || i == book.chapters.lastIndex) {

                val fractionInChapter =
                    if (chapterWeight > 0.0) {
                        (
                            (targetPosition - cumulativeWeight) /
                                    chapterWeight
                            ).coerceIn(0.0, 1.0)
                    } else {
                        0.0
                    }

                readerLifecycleDebug {
                    "SEEK_LOGICAL_TARGET: " +
                            "chapter=$i " +
                            "chapterFraction=$fractionInChapter"
                }

                val segments = book.chapters[i].segments
                var targetSegmentIndex = 0
                var targetSegmentFraction = fractionInChapter
                if (segments.isNotEmpty()) {
                    val segmentWeights = segments.map { it.charCount.toDouble().coerceAtLeast(1.0) }
                    val segmentTotal = segmentWeights.sum().coerceAtLeast(1.0)
                    val segmentPosition = fractionInChapter * segmentTotal
                    var segmentStart = 0.0
                    for (segmentIndex in segments.indices) {
                        val segmentEnd = segmentStart + segmentWeights[segmentIndex]
                        if (segmentPosition <= segmentEnd || segmentIndex == segments.lastIndex) {
                            targetSegmentIndex = segmentIndex
                            targetSegmentFraction = ((segmentPosition - segmentStart) / segmentWeights[segmentIndex])
                                .coerceIn(0.0, 1.0)
                            break
                        }
                        segmentStart = segmentEnd
                    }
                }

                viewModelScope.launch {
                    loadChapter(
                        index = i,
                        segmentIndex = targetSegmentIndex,
                        scrollFraction = targetSegmentFraction.toFloat(),
                    )
                }

                return
            }

            cumulativeWeight = chapterEnd
        }
    }

    fun requestRefresh(view: View, mode: RefreshMode) {
        if (settings.value.booxOptimization) eInkManager.requestRefresh(view, mode)
    }

    private suspend fun getRealBookPathAndFileName(book: EpubBook?, uriString: String): Pair<String, String> =
        withContext(Dispatchers.IO) {
            val archivePath = book?.archiveFile?.absolutePath

            if (uriString.startsWith("file://")) {
                val path = Uri.parse(uriString).path.orEmpty()
                return@withContext Pair(path, path.substringAfterLast('/'))
            }

            if (uriString.startsWith("content://")) {
                val uri = try { Uri.parse(uriString) } catch (_: Exception) { null }
                if (uri != null) {
                    try {
                        readerRepository.context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                            if (cursor.moveToFirst()) {
                                val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME).takeIf { it != -1 }
                                val dataIdx = cursor.getColumnIndex("_data").takeIf { it != -1 }
                                val name = if (nameIdx != null) cursor.getString(nameIdx) else null
                                val data = if (dataIdx != null) cursor.getString(dataIdx) else null
                                if (!data.isNullOrBlank() && File(data).isFile) {
                                    return@withContext Pair(data, name ?: data.substringAfterLast('/'))
                                }
                                if (!name.isNullOrBlank()) {
                                    val candidate = File("/storage/emulated/0/Books/$name")
                                    if (candidate.isFile) {
                                        return@withContext Pair(candidate.absolutePath, name)
                                    }
                                }
                            }
                        }
                    } catch (_: Throwable) {}

                    val uriPath = uri.path.orEmpty()
                    val fileName = uriPath.substringAfterLast('/').ifBlank { uri.lastPathSegment.orEmpty() }

                    val relPath = when {
                        uriPath.contains("/external_files/") -> uriPath.substringAfter("/external_files/")
                        uriPath.contains("/external/") -> uriPath.substringAfter("/external/")
                        else -> uriPath.trimStart('/')
                    }
                    val candidate1 = File("/storage/emulated/0", relPath)
                    if (candidate1.isFile) {
                        return@withContext Pair(candidate1.absolutePath, fileName.ifBlank { candidate1.name })
                    }

                    if (fileName.isNotBlank()) {
                        val searchDirs = listOf(
                            "/storage/emulated/0/Books",
                            "/storage/emulated/0/Download",
                            "/storage/emulated/0/Documents",
                            "/storage/emulated/0"
                        )
                        for (dir in searchDirs) {
                            val candidate = File(dir, fileName)
                            if (candidate.isFile) {
                                return@withContext Pair(candidate.absolutePath, fileName)
                            }
                        }
                    }
                }
            }

            if (!archivePath.isNullOrBlank() && !archivePath.contains("/cache/")) {
                return@withContext Pair(archivePath, archivePath.substringAfterLast('/'))
            }

            val fallbackPath = archivePath ?: uriString
            val fileName = book?.title?.let { "$it.epub" } ?: fallbackPath.substringAfterLast('/')
            Pair(fallbackPath, fileName)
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
        _searchQuery.value = query
        bookSearchGeneration++
        val generation = bookSearchGeneration
        bookSearchJob?.cancel()

        if (query.length < 2) {
            _searchResults.value = emptyList()
            _isSearching.value = false
            return
        }

        val book = currentBook ?: return
        bookSearchJob = viewModelScope.launch(Dispatchers.Default) {
            try {
                delay(250)
                ensureActive()
                _isSearching.value = true

                val results = mutableListOf<BookSearchResult>()
                val totalWeight = book.chapters
                    .sumOf { it.charCount.toDouble().coerceAtLeast(1.0) }
                    .coerceAtLeast(1.0)
                var cumulativeWeight = 0.0

                for ((index, chapter) in book.chapters.withIndex()) {
                    ensureActive()
                    val segmentTexts = try {
                        EpubEngine.readChapterSegmentTexts(book, index)
                    } catch (e: CancellationException) {
                        throw e
                    } catch (_: Exception) {
                        emptyList()
                    }
                    val segmentWeights = segmentTexts.indices.map { segmentIndex ->
                        chapter.segments.getOrNull(segmentIndex)?.charCount?.toDouble()?.coerceAtLeast(1.0)
                            ?: chapter.charCount.toDouble().coerceAtLeast(1.0)
                    }
                    val chapterWeight = chapter.charCount.toDouble().coerceAtLeast(1.0)
                    val segmentTotal = segmentWeights.sum().coerceAtLeast(1.0)
                    var weightBeforeSegment = 0.0

                    for ((segmentIndex, plainText) in segmentTexts.withIndex()) {
                        var startIndex = 0
                        while (true) {
                            ensureActive()
                            val foundIndex = plainText.indexOf(query, startIndex, ignoreCase = true)
                            if (foundIndex == -1) break

                            val contextStart = (foundIndex - 40).coerceAtLeast(0)
                            val contextEnd = (foundIndex + query.length + 40).coerceAtMost(plainText.length)
                            val context = plainText.substring(contextStart, contextEnd)
                            val segmentFraction = (foundIndex.toDouble() / plainText.length.toDouble()).coerceIn(0.0, 1.0)
                            val chapterFraction = ((weightBeforeSegment + segmentWeights[segmentIndex] * segmentFraction) /
                                segmentTotal).coerceIn(0.0, 1.0)
                            val globalProgression = (cumulativeWeight + chapterWeight * chapterFraction) / totalWeight

                            val totalPages = (_state.value as? ReaderState.Success)?.bookProgress?.estimatedTotalBookPages ?: 1
                            val estimatedPage = estimatedBookPageFromProgress(globalProgression, totalPages)
                            results.add(
                                BookSearchResult(
                                    chapterIndex = index,
                                    segmentIndex = segmentIndex,
                                    chapterTitle = chapter.title,
                                    context = context,
                                    queryMatch = plainText.substring(foundIndex, foundIndex + query.length),
                                    scrollFraction = segmentFraction.toFloat(),
                                    estimatedPage = estimatedPage,
                                )
                            )
                            startIndex = foundIndex + 1
                            if (results.size >= 100) break
                        }
                        weightBeforeSegment += segmentWeights[segmentIndex]
                        if (results.size >= 100) break
                    }
                    cumulativeWeight += chapterWeight
                    if (results.size >= 100) break
                }
                if (generation == bookSearchGeneration) _searchResults.value = results
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (generation == bookSearchGeneration) Log.e("ReaderSearch", "Search failed", e)
            } finally {
                if (generation == bookSearchGeneration) _isSearching.value = false
            }
        }
    }

    private fun cancelBookSearch() {
        bookSearchGeneration++
        bookSearchJob?.cancel()
        bookSearchJob = null
        _isSearching.value = false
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
                        val updatedBookmarks = _bookmarks.value + Bookmark(
                            chapterIndex = currentState.currentChapterIndex,
                            segmentIndex = currentState.currentSegmentIndex,
                            chapterTitle = currentState.currentChapter.title,
                            scrollFraction = currentFraction,
                            estimatedPage = currentState.bookProgress.estimatedCurrentBookPage,
                            snippet = snippet,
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
        if (plainText.isBlank()) return ""

        val cleanText = plainText.replace("\\s+".toRegex(), " ").trim()
        if (cleanText.length <= targetLength) return cleanText

        val rawStart = (cleanText.length * progressFraction.toDouble()).toInt().coerceIn(0, cleanText.length - 1)
        var start = rawStart

        var foundSentenceStart = -1
        for (i in (start downTo (start - 200).coerceAtLeast(0))) {
            if (i == 0) {
                foundSentenceStart = 0
                break
            }
            if (i >= 2 && (cleanText[i - 2] == '.' || cleanText[i - 2] == '!' || cleanText[i - 2] == '?') && cleanText[i - 1].isWhitespace()) {
                if (cleanText[i].isUpperCase() || cleanText[i].isLetter()) {
                    foundSentenceStart = i
                    break
                }
            }
        }

        if (foundSentenceStart != -1) {
            start = foundSentenceStart
        } else {
            for (i in (start until (start + 100).coerceAtMost(cleanText.length - 1))) {
                if (i >= 2 && (cleanText[i - 2] == '.' || cleanText[i - 2] == '!' || cleanText[i - 2] == '?') && cleanText[i - 1].isWhitespace()) {
                    if (cleanText[i].isUpperCase() || cleanText[i].isLetter()) {
                        start = i
                        foundSentenceStart = i
                        break
                    }
                }
            }
        }

        if (start > 0 && !cleanText[start - 1].isWhitespace() && foundSentenceStart == -1) {
            while (start < cleanText.length && !cleanText[start].isWhitespace()) {
                start++
            }
            while (start < cleanText.length && cleanText[start].isWhitespace()) {
                start++
            }
        }

        if (start >= cleanText.length) {
            start = (cleanText.length - targetLength).coerceAtLeast(0)
        }

        var end = (start + targetLength).coerceAtMost(cleanText.length)

        if (end < cleanText.length && !cleanText[end].isWhitespace()) {
            val lastSpace = cleanText.lastIndexOf(' ', end)
            if (lastSpace > start) {
                end = lastSpace
            }
        }

        val snippet = cleanText.substring(start, end).trim(' ', ',', '.', ';', ':', '-', '—', '“', '”', '\"', '\'')
        if (snippet.isBlank()) return ""

        val prefix = if (start > 0 && foundSentenceStart == -1) "…" else ""
        val suffix = if (end < cleanText.length) "…" else ""
        return "$prefix$snippet$suffix"
    }

    fun getEstimatedPageForBookmark(bookmark: Bookmark): Int {
        val s = _state.value as? ReaderState.Success ?: return bookmark.estimatedPage
        val weights = s.bookProgress.chapterWeights
        if (weights.isEmpty() || weights.size <= bookmark.chapterIndex) return bookmark.estimatedPage

        val totalWeight = weights.sum().coerceAtLeast(1.0)
        val totalPages = s.bookProgress.estimatedTotalBookPages
        val weightBefore = weights.take(bookmark.chapterIndex).sum()
        val chapterWeight = weights[bookmark.chapterIndex]
        val chapter = s.book.chapters.getOrNull(bookmark.chapterIndex)
        val chapterProgression = if (chapter != null && chapter.segments.size > 1) {
            val segmentWeights = chapter.segments.map { it.charCount.toDouble().coerceAtLeast(1.0) }
            val segmentTotal = segmentWeights.sum().coerceAtLeast(1.0)
            val segmentIndex = bookmark.segmentIndex.coerceIn(0, segmentWeights.lastIndex)
            val segmentBefore = segmentWeights.take(segmentIndex).sum()
            val segmentFraction = bookmark.scrollFraction.toDouble().coerceIn(0.0, 1.0)
            ((segmentBefore + segmentWeights[segmentIndex] * segmentFraction) / segmentTotal).coerceIn(0.0, 1.0)
        } else {
            bookmark.scrollFraction.toDouble().coerceIn(0.0, 1.0)
        }

        val currentLogicalCharacters = weightBefore + chapterWeight * chapterProgression
        val totalProgression = (currentLogicalCharacters / totalWeight).coerceIn(0.0, 1.0)

        return estimatedBookPageFromProgress(totalProgression, totalPages)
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
        val previous = readingHistory.removeLastOrNull() ?: return
        _canGoBackToPreviousPosition.value = readingHistory.isNotEmpty()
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
        if (readingHistory.lastOrNull() == entry) return
        if (readingHistory.size == MAX_READING_HISTORY_SIZE) readingHistory.removeFirst()
        readingHistory.addLast(entry)
        _canGoBackToPreviousPosition.value = true
    }

    fun updateSelection(text: String, locator: Any?, isDragging: Boolean) {
        _selection.value = ReaderSelection(text = text, isDragging = isDragging)
    }

    fun clearSelection() { _selection.value = null }

    fun retryTranslation(domId: String) {
        viewModelScope.launch {
            failedTranslationIdsForRetry(domId, failedTranslationDomIds.toSet()).forEach { failedDomId ->
                inFlightDomIds.remove(failedDomId)
                failedTranslationDomIds.remove(failedDomId)
                resetParagraphRequest.emit(failedDomId)
            }
            rescanRequest.emit(Unit)
        }
    }

    private var termExplanationJob: Job? = null

    fun closeTermExplanation() {
        termExplanationJob?.cancel()
        termExplanationJob = null
        _termExplanation.value = null
        _isExplainingTerm.value = false
        _explanationError.value = null
        _selectedText.value = ""
    }

    private fun unescapeJsResult(s: String): String {
        return if (s.startsWith("\"") && s.endsWith("\"") && s.length >= 2) {
            s.substring(1, s.length - 1)
                .replace("\\\"", "\"")
                .replace("\\\\", "\\")
                .replace("\\n", "\n")
                .replace("\\r", "\r")
                .replace("\\t", "\t")
        } else s
    }

    fun explainTerm(rawInput: String) {
        val input = unescapeJsResult(rawInput)
        if (input.isBlank()) return
        var termStr: String
        var contextText: String
        try {
            val json = JSONObject(input)
            termStr = json.optString("term", "")
            contextText = json.optString("context", "")
        } catch (e: Exception) {
            termStr = input
            contextText = ""
        }
        if (termStr.isBlank()) return
        _selectedText.value = termStr
        
        val currentSettings = settings.value
        val activeProvider = currentSettings.termExplanationProvider
        val isWiktionaryPrimary = currentSettings.termExplanationProviderId == "none" || (activeProvider == null && currentSettings.useWiktionaryFallback)
        
        termExplanationJob?.cancel()
        termExplanationJob = viewModelScope.launch {
            var attempts = 0
            val maxAttempts = 3
            var lastError: Exception? = null

            if (!isWiktionaryPrimary && activeProvider != null && activeProvider.apiKey.isNotBlank()) {
                while (attempts < maxAttempts) {
                    _isExplainingTerm.value = true
                    _termExplanation.value = null
                    _explanationError.value = if (attempts > 0) "Retrying ($attempts/$maxAttempts)..." else null
                    
                    try {
                        val bookLanguage = currentBook?.language?.ifBlank { null } ?: currentSettings.sourceLanguage
                        val targetLanguage = currentSettings.targetLanguage
                        if (contextText.isBlank()) {
                            contextText = _state.value.let { if (it is ReaderState.Success) it.currentChapter.title else "" }
                        }
                        
                        val jsonResult = withAiRequestLock {
                            awaitAiRequestSlot()
                            aiClient.updateUrl(activeProvider.url)
                            aiClient.explainTerm(
                                apiKey = activeProvider.apiKey, term = termStr, context = contextText,
                                sourceLanguage = bookLanguage, targetLanguage = targetLanguage,
                                model = activeProvider.model, temperature = currentSettings.temperature,
                                reasoningEffort = currentSettings.reasoningEffort
                            )
                        }
                        
                        val explanation = TermExplanation.fromJson(termStr, jsonResult)
                        if (explanation != null) {
                            withContext(Dispatchers.Main.immediate) {
                                _termExplanation.value = explanation
                                _explanationError.value = null
                                _isExplainingTerm.value = false
                            }
                            return@launch
                        }

                        throw Exception("No valid JSON explanation from AI provider")
                        
                    } catch (e: Exception) {
                        lastError = e
                        attempts++
                        
                        if (e is CancellationException) throw e
                        
                        val isRateLimit = e.message?.contains("429") == true || e is TranslationFailure.RateLimit
                        if (isRateLimit && attempts < maxAttempts) {
                            withContext(Dispatchers.Main.immediate) {
                                _explanationError.value = "Rate limited. Waiting to retry..."
                            }
                            delay(2000L * attempts)
                            continue
                        } else if (attempts < maxAttempts) {
                            withContext(Dispatchers.Main.immediate) {
                                _explanationError.value = "Error occurred. Retrying..."
                            }
                            delay(1000L)
                            continue
                        }
                        break
                    }
                }
            }
            
            // Try Wiktionary if configured as primary or as fallback after AI attempt
            if (isWiktionaryPrimary || currentSettings.useWiktionaryFallback) {
                _isExplainingTerm.value = true
                _termExplanation.value = null
                _explanationError.value = null

                try {
                    val wiktionary = WiktionaryProvider(lemmaResolver = lemmaResolver)
                    val sourceLanguage = currentBook?.language?.ifBlank { null } ?: currentSettings.sourceLanguage
                    val entry = wiktionary.lookupEntry(termStr, sourceLanguage, currentSettings.targetLanguage)
                    if (entry != null && !entry.isEmpty()) {
                        withContext(Dispatchers.Main.immediate) {
                            _termExplanation.value = TermExplanation(
                                term = entry.term,
                                translation = "",
                                lemma = entry.lemma.orEmpty(),
                                grammar = entry.partOfSpeech.orEmpty(),
                                explanation = entry.definitions.mapIndexed { i, d -> "${i + 1}. $d" }.joinToString("\n"),
                                alternatives = emptyList(),
                                examples = entry.examples.map { TermExample(it, "") },
                                ipa = entry.ipa,
                                etymology = entry.etymology,
                                inflectionTables = entry.inflectionTables,
                                synonyms = entry.synonyms,
                                antonyms = entry.antonyms,
                                audioUrl = entry.audioUrl
                            )
                            _explanationError.value = null
                            _isExplainingTerm.value = false
                        }
                        return@launch
                    } else {
                        lastError = Exception("No Wiktionary definition found for '$termStr'")
                    }
                } catch (e: Exception) {
                    if (e is CancellationException) throw e
                    lastError = e
                }
            }

            withContext(Dispatchers.Main.immediate) {
                Log.e("ReaderDebug", "explainTerm failed after $attempts attempts", lastError)
                _explanationError.value = "Failed to explain '$termStr': ${lastError?.localizedMessage ?: "No provider available or lookup failed"}"
                _isExplainingTerm.value = false
            }
        }
    }

    data class ReaderSelection(val text: String, val isDragging: Boolean = false)
    
    fun onVisibleParagraphsScan(scan: Any, webView: WebView, epoch: String) {
        if (scan !is VisibleParagraphScan) return
        if (epoch != currentEpoch) {
            currentEpoch = epoch
            inFlightDomIds.clear()
            failedTranslationDomIds.clear()
        }
        val currentSettings = settings.value
        if (!currentSettings.isLoaded) return
        if (!isTranslationEnabled()) {
            webView.post {
                webView.evaluateJavascript(TranslationBridgeContract.clearTranslationsScript(), null)
            }
            return
        }
        if (isManualTranslationEnabled()) return
        if (scan.paragraphs.isEmpty()) return
        val provider = getTranslationProvider(currentSettings)
        val cacheIdentity = TranslationCacheKey.settingsIdentity(currentSettings)
        val dao = database.translationDao()
        val batchSize = if (currentSettings.translationProvider.lowercase() == "custom") 5 else 20
        val paragraphsToProcess = scan.paragraphs.filter { paragraph ->
            if (paragraph.status == "translated" || paragraph.status == "pending" || paragraph.status == "error" || paragraph.text.isBlank()) return@filter false
            inFlightDomIds.add(paragraph.domId)
        }
        if (paragraphsToProcess.isEmpty()) return
        viewModelScope.launch {
            val batchToTranslate = mutableListOf<VisibleParagraph>()
            try {
                paragraphsToProcess.forEach { paragraph ->
                    val hash = TranslationCacheKey.create(paragraph.text, currentSettings)
                    val cached = dao.getTranslation(hash)
                    if (cached != null) {
                        if (cacheIdentity != TranslationCacheKey.settingsIdentity(settings.value)) return@launch
                        val cleanCached = TranslationTextCleaner.clean(cached.translation)
                        val chunkResult = TranslationChunker.chunk(paragraph.text, cleanCached, longParagraphThreshold = currentSettings.longParagraphThreshold)
                        webView.post { webView.evaluateJavascript(TranslationBridgeContract.targetTranslationInjectionScript(paragraph.domId, epoch, cleanCached, chunkResult)) { inFlightDomIds.remove(paragraph.domId) } }
                    } else {
                        batchToTranslate.add(paragraph)
                    }
                }
                if (batchToTranslate.isEmpty()) return@launch
                webView.post { batchToTranslate.forEach { webView.evaluateJavascript(TranslationBridgeContract.setPendingTranslationScript(it.domId), null) } }
                batchToTranslate.chunked(batchSize).forEach { batch ->
                    try {
                        val texts = batch.map { it.text }
                        val results = if (currentSettings.translationProvider.equals("custom", true) && currentSettings.orderedCustomAiProviders.isNotEmpty()) {
                            translateCustomBatchWithFallback(texts, currentSettings)
                        } else {
                            provider.translateBatch(texts = texts, sourceLanguage = currentSettings.sourceLanguage, targetLanguage = currentSettings.targetLanguage, reasoningEffort = currentSettings.reasoningEffort)
                        }
                        if (cacheIdentity != TranslationCacheKey.settingsIdentity(settings.value)) {
                            batch.forEach { inFlightDomIds.remove(it.domId) }
                            return@launch
                        }
                        batch.zip(results).forEach { (paragraph, rawTranslated) ->
                            failedTranslationDomIds.remove(paragraph.domId)
                            val cleanTranslated = TranslationTextCleaner.clean(rawTranslated)
                            val hash = TranslationCacheKey.create(paragraph.text, currentSettings)
                            dao.insertTranslation(CachedTranslation(hash, cleanTranslated))
                            val chunkResult = TranslationChunker.chunk(paragraph.text, cleanTranslated, longParagraphThreshold = currentSettings.longParagraphThreshold)
                            webView.post { webView.evaluateJavascript(TranslationBridgeContract.targetTranslationInjectionScript(paragraph.domId, epoch, cleanTranslated, chunkResult)) { inFlightDomIds.remove(paragraph.domId) } }
                        }
                    } catch (e: Exception) {
                        if (e is CancellationException) { batch.forEach { inFlightDomIds.remove(it.domId) }; throw e }
                        if (cacheIdentity != TranslationCacheKey.settingsIdentity(settings.value)) {
                            batch.forEach { inFlightDomIds.remove(it.domId) }
                            return@launch
                        }
                        failedTranslationDomIds.addAll(batch.map { it.domId })
                        
                        val isRateLimit = e is ProviderFailure.RateLimit ||
                                         e is TranslationFailure.RateLimit ||
                                         e is ProviderFailure.Server && e.code == 503 ||
                                         e is TranslationFailure.Server && e.code == 503
                        
                        val retryAfterSeconds = when (e) {
                            is TranslationFailure.RateLimit -> e.retryAfter?.toIntOrNull() ?: 30
                            is ProviderFailure.RateLimit -> e.retryAfter?.toIntOrNull() ?: 30
                            is ProviderFailure.Server -> if (e.code == 503) 30 else 0
                            is TranslationFailure.Server -> if (e.code == 503) 30 else 0
                            else -> 0
                        }
                        
                        val rawMessage = when (e) {
                            is ProviderFailure.Configuration -> "Config: ${e.message}"
                            is ProviderFailure.Authentication -> "Auth failed (${e.code})"
                            is ProviderFailure.Server -> "Server error (${e.code})"
                            is ProviderFailure.Connection -> "Network/Timeout"
                            is ProviderFailure.Empty -> "Empty response"
                            is ProviderFailure.RateLimit -> "Rate limited"
                            is TranslationFailure.Configuration -> e.detailedMessage
                            is TranslationFailure.Authentication -> e.detailedMessage
                            is TranslationFailure.Server -> e.detailedMessage
                            is TranslationFailure.Connection -> e.detailedMessage
                            is TranslationFailure.RateLimit -> "Rate limited"
                            is TranslationFailure.Invalid -> e.detailedMessage
                            is TranslationFailure.Empty -> e.detailedMessage
                            else -> e.localizedMessage ?: "Unknown error"
                        }
                        
                        val errorMessage = formatCleanErrorMessage(rawMessage)
                        
                        webView.post { 
                            batch.forEach { paragraph -> 
                                webView.evaluateJavascript(TranslationBridgeContract.targetTranslationErrorInjectionScript(paragraph.domId, errorMessage, retryAfterSeconds)) { 
                                    inFlightDomIds.remove(paragraph.domId) 
                                } 
                            } 
                        }

                        if (isRateLimit && retryAfterSeconds > 0) {
                            viewModelScope.launch {
                                delay(retryAfterSeconds * 1000L)
                                // Reset status of failed paragraphs so they are picked up again
                                batch.forEach {
                                    failedTranslationDomIds.remove(it.domId)
                                    resetParagraphRequest.emit(it.domId)
                                }
                                delay(100) // Small buffer
                                rescanRequest.emit(Unit)
                            }
                        }
                    }
                }
            } finally {
                batchToTranslate.forEach { inFlightDomIds.remove(it.domId) }
            }
        }
    }

    fun onManualTranslateParagraph(domId: String, text: String, webView: WebView) {
        if (!isTranslationEnabled() || text.isBlank()) return
        if (!inFlightDomIds.add(domId)) return

        val currentSettings = settings.value
        val cacheIdentity = TranslationCacheKey.settingsIdentity(currentSettings)
        val epoch = currentEpoch ?: System.currentTimeMillis().toString()
        val provider = getTranslationProvider(currentSettings)
        val dao = database.translationDao()

        viewModelScope.launch {
            var awaitingInjection = false
            try {
                val hash = TranslationCacheKey.create(text, currentSettings)
                val cached = dao.getTranslation(hash)
                if (cacheIdentity != TranslationCacheKey.settingsIdentity(settings.value)) return@launch
                if (cached != null) {
                    val cleanCached = TranslationTextCleaner.clean(cached.translation)
                    val chunkResult = TranslationChunker.chunk(
                        text,
                        cleanCached,
                        longParagraphThreshold = currentSettings.longParagraphThreshold,
                    )
                    awaitingInjection = webView.post {
                        webView.evaluateJavascript(
                            TranslationBridgeContract.targetTranslationInjectionScript(domId, epoch, cleanCached, chunkResult)
                        ) { inFlightDomIds.remove(domId) }
                    }
                    return@launch
                }

                webView.post {
                    webView.evaluateJavascript(TranslationBridgeContract.setPendingTranslationScript(domId), null)
                }
                val rawTranslated = if (currentSettings.translationProvider.equals("custom", true) && currentSettings.orderedCustomAiProviders.isNotEmpty()) {
                    translateCustomParagraphWithFallback(text, currentSettings)
                } else {
                    provider.translate(
                        text = text,
                        sourceLanguage = currentSettings.sourceLanguage,
                        targetLanguage = currentSettings.targetLanguage,
                    )
                }
                if (cacheIdentity != TranslationCacheKey.settingsIdentity(settings.value)) return@launch
                val cleanTranslated = TranslationTextCleaner.clean(rawTranslated)
                failedTranslationDomIds.remove(domId)
                dao.insertTranslation(CachedTranslation(hash, cleanTranslated))
                val chunkResult = TranslationChunker.chunk(
                    text,
                    cleanTranslated,
                    longParagraphThreshold = currentSettings.longParagraphThreshold,
                )
                awaitingInjection = webView.post {
                    webView.evaluateJavascript(
                        TranslationBridgeContract.targetTranslationInjectionScript(domId, epoch, cleanTranslated, chunkResult)
                    ) { inFlightDomIds.remove(domId) }
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                if (cacheIdentity != TranslationCacheKey.settingsIdentity(settings.value)) return@launch
                failedTranslationDomIds.add(domId)
                val rawMessage = e.localizedMessage ?: "Translation error"
                val errorMessage = formatCleanErrorMessage(rawMessage)
                awaitingInjection = webView.post {
                    webView.evaluateJavascript(
                        TranslationBridgeContract.targetTranslationErrorInjectionScript(domId, errorMessage, 0)
                    ) { inFlightDomIds.remove(domId) }
                }
            } finally {
                if (!awaitingInjection) inFlightDomIds.remove(domId)
            }
        }
    }

    private fun getTranslationProvider(settings: UserSettings): TranslationProvider {
        return when (settings.translationProvider.lowercase()) {
            "google" -> GoogleTranslateProvider()
            "deepl" -> DeepLOneshotProvider(
                client = CronetManager.getCallFactory(readerRepository.context)
            )
            "custom" -> {
                val active = settings.activeCustomAiProvider
                if (active != null) {
                    CustomAiTranslationProvider(aiClient, active.apiKey, active.model, settings.temperature, settings.reasoningEffort)
                } else GoogleTranslateProvider()
            }
            "wiktionary" -> WiktionaryProvider(lemmaResolver = lemmaResolver)
            "dummy", "debug_fake" -> MockTranslateProvider()
            else -> GoogleTranslateProvider()
        }
    }

    private suspend fun translateCustomBatchWithFallback(texts: List<String>, settings: UserSettings): List<String> =
        translateCustomWithFallback(settings) { provider ->
            provider.translateBatch(texts, settings.sourceLanguage, settings.targetLanguage, settings.reasoningEffort)
        }

    private suspend fun translateCustomParagraphWithFallback(text: String, settings: UserSettings): String =
        translateCustomWithFallback(settings) { provider ->
            provider.translate(text, settings.sourceLanguage, settings.targetLanguage)
        }

    private suspend fun <T> translateCustomWithFallback(
        settings: UserSettings,
        request: suspend (CustomAiTranslationProvider) -> T
    ): T = withAiRequestLock {
        val providers = settings.orderedCustomAiProviders
        retryRateLimitedWithFallback(providers.size) { providerIndex ->
            val profile = providers[providerIndex]
            awaitAiRequestSlot()
            aiClient.updateUrl(profile.url)
            val provider = CustomAiTranslationProvider(aiClient, profile.apiKey, profile.model, settings.temperature, settings.reasoningEffort)
            retryInvalidAiResponseOnce(
                beforeRetry = { awaitAiRequestSlot() }
            ) { request(provider) }
        }
    }

    private suspend fun <T> withAiRequestLock(action: suspend () -> T): T {
        aiRequestMutex.lock()
        try {
            return action()
        } finally {
            aiRequestMutex.unlock()
        }
    }

    private suspend fun awaitAiRequestSlot() {
        val minimumIntervalMs = 1000L
        val waitMs = minimumIntervalMs - (System.currentTimeMillis() - lastAiRequestStartedAtMs)
        if (waitMs > 0) delay(waitMs)
        lastAiRequestStartedAtMs = System.currentTimeMillis()
    }

}

data class FootnoteData(
    val title: String,
    val content: String
)

data class BookSearchResult(
    val chapterIndex: Int,
    val chapterTitle: String,
    val context: String,
    val queryMatch: String,
    val scrollFraction: Float,
    val estimatedPage: Int,
    val segmentIndex: Int = 0,
)

data class Bookmark(
    val chapterIndex: Int,
    val chapterTitle: String,
    val scrollFraction: Float,
    val estimatedPage: Int,
    val snippet: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val segmentIndex: Int = 0,
) {
    fun toJSON() = JSONObject().apply {
        put("chapterIndex", chapterIndex)
        put("segmentIndex", segmentIndex)
        put("chapterTitle", chapterTitle)
        put("scrollFraction", scrollFraction.toDouble())
        put("estimatedPage", estimatedPage)
        put("snippet", snippet)
        put("timestamp", timestamp)
    }
    companion object {
        fun fromJSON(json: JSONObject) = Bookmark(
            chapterIndex = json.getInt("chapterIndex"),
            segmentIndex = json.optInt("segmentIndex", 0).coerceAtLeast(0),
            chapterTitle = json.optString("chapterTitle", "Chapter"),
            scrollFraction = json.getDouble("scrollFraction").toFloat(),
            estimatedPage = json.getInt("estimatedPage"),
            snippet = json.optString("snippet", ""),
            timestamp = json.optLong("timestamp", 0)
        )
    }
}

data class TranslationResult(val domId: String, val translation: String, val failure: String? = null, val target: Any? = null)
data class PendingTranslation(val domId: String, val handle: Any)
