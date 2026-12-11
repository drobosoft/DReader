package com.drobosoft.DReader.ui.reader

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.automirrored.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.border
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import coil.request.ImageRequest
import android.net.Uri
import java.io.File
import android.webkit.WebView
import android.webkit.WebViewClient
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.os.Handler
import android.os.Looper
import android.view.View
import androidx.compose.ui.viewinterop.AndroidView
import com.drobosoft.DReader.data.UserSettings
import com.drobosoft.DReader.reader.epub.EpubBook
import com.drobosoft.DReader.reader.pdf.PdfBook
import com.drobosoft.DReader.reader.pdf.PdfOutlineEntry
import com.drobosoft.DReader.ui.settings.PdfSettingsScreen
import com.drobosoft.DReader.reader.epub.EpubChapter
import com.drobosoft.DReader.ui.utils.RefreshMode
import com.drobosoft.DReader.ui.utils.rememberBatteryStatus
import com.drobosoft.DReader.ui.settings.AppearanceSettingsScreen
import com.drobosoft.DReader.ui.settings.ControlSettingsScreen
import com.drobosoft.DReader.ui.settings.EInkSliderThumb
import com.drobosoft.DReader.ui.settings.EInkSettingsScreen
import com.drobosoft.DReader.ui.settings.TranslationSettingsScreen
import com.drobosoft.DReader.ui.settings.SettingsViewModel
import com.drobosoft.DReader.ui.settings.SettingsSection
import kotlinx.coroutines.delay
import androidx.compose.runtime.withFrameNanos
import org.json.JSONObject
import org.json.JSONTokener
import org.jsoup.Jsoup
import java.text.SimpleDateFormat
import java.util.*
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.launch
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

@Composable
fun ReaderScreen(
    viewModel: ReaderViewModel,
    settingsViewModel: SettingsViewModel,
    onPageKeyProvider: (((Boolean) -> Boolean) -> (() -> Unit)),
    onOpenBookPicker: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsState()
    val isMenuOpen by viewModel.isMenuOpen.collectAsState()
    val isPagePickerOpen by viewModel.isPagePickerOpen.collectAsState()
    val canGoBackToPreviousPosition by viewModel.canGoBackToPreviousPosition.collectAsState()
    val isTOCVisible by viewModel.isTOCVisible.collectAsState()
    val settingsSection by viewModel.settingsSection.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val settingsListState = remember(settingsSection) { LazyListState() }
    val tocListState = rememberLazyListState()
    val pageKeyScope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current
    val view = LocalView.current
    val latestSettingsSection = rememberUpdatedState(settingsSection)
    val latestSettingsListState = rememberUpdatedState(settingsListState)
    val latestIsTOCVisible = rememberUpdatedState(isTOCVisible)
    val latestIsPagePickerOpen = rememberUpdatedState(isPagePickerOpen)
    val latestIsMenuOpen = rememberUpdatedState(isMenuOpen)
    val latestViewModel = rememberUpdatedState(viewModel)
    val latestView = rememberUpdatedState(view)

    DisposableEffect(lifecycleOwner, view) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.requestRefresh(view, RefreshMode.FAST)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val termExplanation by viewModel.termExplanation.collectAsState()
    val isExplaining by viewModel.isExplainingTerm.collectAsState()
    val explanationError by viewModel.explanationError.collectAsState()
    val activeFootnote by viewModel.activeFootnote.collectAsState()

    val isTermExplanationOpen = termExplanation != null || isExplaining || explanationError != null
    val latestIsTermExplanationOpen = rememberUpdatedState(isTermExplanationOpen)
    val latestIsFootnoteOpen = rememberUpdatedState(activeFootnote != null)

    DisposableEffect(onPageKeyProvider) {
        val unregisterPageKeyHandler = onPageKeyProvider { isNext ->
            val activeListState = when {
                latestSettingsSection.value != null -> latestSettingsListState.value
                latestIsTOCVisible.value -> tocListState
                else -> null
            }
            if (activeListState != null) {
                val viewportHeight = activeListState.layoutInfo.viewportSize.height
                if (viewportHeight > 0) {
                    pageKeyScope.launch {
                        activeListState.scroll {
                            scrollBy((viewportHeight * 0.85f) * if (isNext) 1f else -1f)
                        }
                        latestViewModel.value.requestRefresh(latestView.value, RefreshMode.FAST)
                    }
                }
            } else if (latestIsPagePickerOpen.value || latestIsMenuOpen.value || latestIsTermExplanationOpen.value || latestIsFootnoteOpen.value) {
                return@onPageKeyProvider true
            } else if (isNext) {
                latestViewModel.value.onNextPage()
                latestViewModel.value.onPageTurned(latestView.value)
            } else {
                latestViewModel.value.onPrevPage()
                latestViewModel.value.onPageTurned(latestView.value)
            }
            true
        }
        onDispose {
            unregisterPageKeyHandler()
        }
    }

    LaunchedEffect(isMenuOpen) {
        if (isMenuOpen) {
            viewModel.requestRefresh(view, RefreshMode.FULL)
        }
    }

    BackHandler(enabled = isMenuOpen || isPagePickerOpen || isTOCVisible || settingsSection != null || activeFootnote != null || isTermExplanationOpen) {
        if (activeFootnote != null) {
            viewModel.closeFootnote()
        } else if (isTermExplanationOpen) {
            viewModel.closeTermExplanation()
        } else if (isMenuOpen) {
            viewModel.closeMenu()
        } else if (isPagePickerOpen) {
            viewModel.closePagePicker()
        } else if (isTOCVisible) {
            viewModel.closeTOC()
        } else if (settingsSection != null) {
            viewModel.closeSettings()
        }
    }

    Box(modifier = modifier.fillMaxSize().background(Color.White)) {
        when (val s = state) {
            is ReaderState.Loading -> {
                Text(
                    text = "LOADING...",
                    modifier = Modifier.align(Alignment.Center),
                    color = Color.Black,
                    fontWeight = FontWeight.Bold
                )
            }
            is ReaderState.Error -> {
                Text(
                    text = s.message,
                    modifier = Modifier.align(Alignment.Center),
                    color = Color.Black
                )
            }
            is ReaderState.Success -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.weight(1f)) {
                        EpubWebView(
                            chapter = s.currentChapter,
                            userSettings = settings,
                            initialScrollFraction = s.initialScrollFraction,
                            initialParagraphIndex = s.initialParagraphIndex,
                            initialParagraphPageOffset = s.initialParagraphPageOffset,
                            initialParagraphProgress = s.initialParagraphProgress,
                            positionRequestId = s.positionRequestId,
                            book = s.book,
                            requestPage = s.requestPage,
                            pageRequestId = s.pageRequestId,
                            keepTranslationParagraphsTogether = settings.keepTranslationParagraphsTogether,
                            useEdgeZones = settings.useEdgeZones,
                            edgeZoneWidth = settings.edgeZoneWidth,
                            longPressDuration = settings.longPressDuration,
                            onPageInfoChanged = { info, fromReflow, completedPageRequestId ->
                                viewModel.onPageInfoChanged(
                                    chapterIndex = s.currentChapterIndex,
                                    segmentIndex = s.currentSegmentIndex,
                                    info = info,
                                    fromReflow = fromReflow,
                                    completedPageRequestId = completedPageRequestId,
                                )
                            },
                            onReadingAnchorChanged = { segmentIndex, paragraphIndex, pageOffset, paragraphProgress ->
                                viewModel.onReadingAnchorChanged(
                                    s.currentChapterIndex,
                                    segmentIndex,
                                    paragraphIndex,
                                    pageOffset,
                                    paragraphProgress,
                                )
                            },
                            onReaderTap = { viewModel.toggleMenu() },
                            onSwipePrevious = { viewModel.onPrevPage() },
                            onSwipeNext = { viewModel.onNextPage() },
                            onChapterSelected = { viewModel.onChapterSelected(it) },
                            onTargetSelected = viewModel::onTargetSelected,
                            onVisibleParagraphsScan = { scan, webView, epoch ->
                                viewModel.onVisibleParagraphsScan(scan, webView, epoch) 
                            },
                            onTextSelected = { viewModel.explainTerm(it) },
                            onRetryTranslation = { viewModel.retryTranslation(it) },
                            manualTranslation = settings.manualTranslation,
                            onManualTranslateParagraph = { domId, text, webView ->
                                viewModel.onManualTranslateParagraph(domId, text, webView)
                            },
                            clearTranslationsSignal = viewModel.clearTranslationsRequest,
                            rescanSignal = viewModel.rescanRequest,
                            resetParagraphSignal = viewModel.resetParagraphRequest,
                            onOpenImageViewer = { viewModel.openImageViewer(it) },
                            onShowFootnote = { title, content -> viewModel.showFootnote(title, content) }
                        )
                    }
                    ReaderBottomBar(
                        bookTitle = s.book.title,
                        chapterTitle = s.currentChapter.title,
                        currentChapter = s.currentChapterIndex + 1,
                        totalChapters = s.book.chapters.size,
                        currentPage = s.bookProgress.currentChapterPage,
                        totalPages = s.bookProgress.totalChapterPages,
                        estimatedCurrentBookPage = s.bookProgress.estimatedCurrentBookPage,
                        estimatedTotalBookPages = s.bookProgress.estimatedTotalBookPages,
                        progressPercent = (s.bookProgress.totalProgression * 100.0)
                            .roundToInt()
                            .coerceIn(0, 100)
                    )
                }
            }
            is ReaderState.PdfSuccess -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.weight(1f)) {
                        PdfReaderView(
                            bitmap = s.currentBitmap,
                            internalLinks = s.internalLinks,
                            onSizeMeasured = { width, height ->
                                viewModel.renderPdfPage(width, height)
                            },
                            onReaderTap = { viewModel.toggleMenu() },
                            onSwipePrevious = { viewModel.onPrevPage() },
                            onSwipeNext = { viewModel.onNextPage() },
                            onInternalLink = { targetPageIndex ->
                                viewModel.onSeekPdfPageSelected(targetPageIndex + 1)
                            },
                            onTextSelected = { viewModel.explainTerm(it) },
                            useEdgeZones = settings.useEdgeZones,
                            edgeZoneWidth = settings.edgeZoneWidth
                        )
                        if (s.isRendering && s.currentBitmap == null) {
                            CircularProgressIndicator(
                                modifier = Modifier.align(Alignment.Center),
                                color = Color.Black
                            )
                        }
                        s.renderError?.let { renderError ->
                            Text(
                                text = renderError,
                                modifier = Modifier.align(Alignment.Center),
                                color = Color.Black,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    ReaderBottomBar(
                        bookTitle = s.pdfBook.title,
                        chapterTitle = s.pdfBook.title,
                        currentChapter = 1,
                        totalChapters = 1,
                        currentPage = s.currentPage,
                        totalPages = s.totalPages,
                        estimatedCurrentBookPage = s.currentPage,
                        estimatedTotalBookPages = s.totalPages,
                        progressPercent = ((s.currentPage.toDouble() / s.totalPages.toDouble().coerceAtLeast(1.0)) * 100.0)
                            .roundToInt()
                            .coerceIn(0, 100)
                    )
                }

            }
            else -> {
                Box(modifier = Modifier.fillMaxSize().background(Color.White))
            }
        }

        if (isMenuOpen) {
            val isPdf = state is ReaderState.PdfSuccess
            ReaderMenu(
                onClose = { viewModel.closeMenu() },
                onOpenTranslationSettings = { viewModel.openTranslationSettings() },
                onOpenPagePicker = { viewModel.openPagePicker() },
                onOpenTOC = { viewModel.openTOC() },
                onOpenAppearanceSettings = {
                    if (isPdf) {
                        viewModel.openPdfSettings()
                    } else {
                        viewModel.openFullAppearance()
                    }
                },
                isAutoTranslation = if (isPdf) false else settings.showTranslations,
                isManualTranslation = if (isPdf) false else settings.manualTranslation,
                isPdf = isPdf
            )
        }
        
        if (isTOCVisible && (state is ReaderState.Success || state is ReaderState.PdfSuccess)) {
            val bookmarks by viewModel.bookmarks.collectAsState()
            when (val tocState = state) {
                is ReaderState.Success -> {
                    val currentFrac = viewModel.progressToFraction(tocState.pageInfo)
                    val isBookmarked = bookmarks.any {
                        it.chapterIndex == tocState.currentChapterIndex &&
                            it.segmentIndex == tocState.currentSegmentIndex &&
                            abs(it.scrollFraction - currentFrac) < 0.01
                    }
                    ReaderTOC(
                        book = tocState.book,
                        chapters = tocState.book.chapters,
                        currentChapterIndex = tocState.currentChapterIndex,
                        progress = tocState.bookProgress,
                        bookmarks = bookmarks,
                        getEstimatedPage = { viewModel.getEstimatedPageForBookmark(it) },
                        isBookmarked = isBookmarked,
                        onToggleBookmark = viewModel::toggleBookmark,
                        onBookmarkClicked = viewModel::onBookmarkClicked,
                        onDeleteBookmark = viewModel::deleteBookmark,
                        searchQuery = viewModel.searchQuery.collectAsState().value,
                        searchResults = viewModel.searchResults.collectAsState().value,
                        isSearching = viewModel.isSearching.collectAsState().value,
                        onSearchQueryChanged = viewModel::onSearchQueryChanged,
                        onSearchResultClicked = viewModel::onSearchResultClicked,
                        onChapterSelected = viewModel::onChapterSelected,
                        onSaveBookTitle = viewModel::renameCurrentBook,
                        onClose = viewModel::closeTOC,
                        listState = tocListState
                    )
                }
                is ReaderState.PdfSuccess -> {
                    val isBookmarked = bookmarks.any { it.chapterIndex == tocState.currentPage - 1 }
                    val pdfProgress = BookProgress(
                        currentChapterPage = tocState.currentPage,
                        totalChapterPages = tocState.totalPages,
                        totalProgression = if (tocState.totalPages > 1) {
                            (tocState.currentPage - 1).toDouble() / (tocState.totalPages - 1)
                        } else 0.0,
                        chapterMarkers = emptyList(),
                        chapterWeights = emptyList(),
                        estimatedCurrentBookPage = tocState.currentPage,
                        estimatedTotalBookPages = tocState.totalPages
                    )
                    ReaderTOC(
                        pdfBook = tocState.pdfBook,
                        pdfOutlines = tocState.outline,
                        currentChapterIndex = tocState.currentPage - 1,
                        progress = pdfProgress,
                        bookmarks = bookmarks,
                        isBookmarked = isBookmarked,
                        onToggleBookmark = viewModel::toggleBookmark,
                        onBookmarkClicked = viewModel::onBookmarkClicked,
                        onDeleteBookmark = viewModel::deleteBookmark,
                        searchQuery = "",
                        searchResults = emptyList(),
                        isSearching = false,
                        onSearchQueryChanged = {},
                        onSearchResultClicked = {},
                        onChapterSelected = {},
                        onPdfPageSelected = {
                            viewModel.onSeekPdfPageSelected(it)
                            viewModel.closeTOC()
                        },
                        onSaveBookTitle = viewModel::renameCurrentBook,
                        onClose = viewModel::closeTOC,
                        listState = tocListState
                    )
                }
                else -> Unit
            }
        }
        
        if (isPagePickerOpen) {
            when (val s = state) {
                is ReaderState.Success -> {
                    ReaderPagePicker(
                        currentNavigationPosition = s.currentChapterIndex + 1,
                        totalNavigationPositions = s.book.chapters.size,
                        navigationUnit = ReaderPositionUnit.Chapter,
                        progress = s.bookProgress,
                        onPreviousPosition = { viewModel.onPrevChapter() },
                        onNextPosition = { viewModel.onNextChapter() },
                        onSeekFraction = { fraction ->
                            viewModel.onSeekFraction(fraction)
                            viewModel.onPageTurned(view)
                        },
                        isPositionPending = !s.isPaginationStable,
                        canGoBack = canGoBackToPreviousPosition,
                        onGoBack = viewModel::goBackToPreviousPosition,
                        onClose = { viewModel.closePagePicker() }
                    )
                }
                is ReaderState.PdfSuccess -> {
                    val pdfProgress = BookProgress(
                        currentChapterPage = s.currentPage,
                        totalChapterPages = s.totalPages,
                        totalProgression = if (s.totalPages > 1) (s.currentPage - 1).toDouble() / (s.totalPages - 1).toDouble() else 0.0,
                        chapterMarkers = emptyList(),
                        chapterWeights = emptyList(),
                        estimatedCurrentBookPage = s.currentPage,
                        estimatedTotalBookPages = s.totalPages
                    )
                    ReaderPagePicker(
                        currentNavigationPosition = s.currentPage,
                        totalNavigationPositions = s.totalPages,
                        navigationUnit = ReaderPositionUnit.Page,
                        progress = pdfProgress,
                        onPreviousPosition = { viewModel.onSeekPdfPageSelected(s.currentPage - 1) },
                        onNextPosition = { viewModel.onSeekPdfPageSelected(s.currentPage + 1) },
                        onSeekFraction = { fraction ->
                            val targetPage = if (s.totalPages > 1) (fraction * (s.totalPages - 1)).roundToInt() + 1 else 1
                            viewModel.onSeekPdfPageSelected(targetPage)
                            viewModel.onPageTurned(view)
                        },
                        isPositionPending = s.isRendering,
                        canGoBack = canGoBackToPreviousPosition,
                        onGoBack = viewModel::goBackToPreviousPosition,
                        onClose = { viewModel.closePagePicker() }
                    )
                }
                else -> Unit
            }
        }

        when (settingsSection) {
            SettingsSection.Appearance -> AppearanceSettingsScreen(
                viewModel = settingsViewModel,
                onBack = viewModel::closeSettings,
                onNavigateSection = viewModel::openSettingsSection,
                listState = settingsListState,
                availableSections = if (state is ReaderState.PdfSuccess) SettingsSection.PdfSections else SettingsSection.EpubSections
            )
            SettingsSection.Translation -> TranslationSettingsScreen(
                viewModel = settingsViewModel,
                onBack = viewModel::closeSettings,
                onNavigateSection = viewModel::openSettingsSection,
                listState = settingsListState,
                isPdf = state is ReaderState.PdfSuccess,
                availableSections = if (state is ReaderState.PdfSuccess) SettingsSection.PdfSections else SettingsSection.EpubSections
            )
            SettingsSection.Controls -> ControlSettingsScreen(
                viewModel = settingsViewModel,
                onBack = viewModel::closeSettings,
                onNavigateSection = viewModel::openSettingsSection,
                listState = settingsListState,
                availableSections = if (state is ReaderState.PdfSuccess) SettingsSection.PdfSections else SettingsSection.EpubSections
            )
            SettingsSection.EInk -> EInkSettingsScreen(
                viewModel = settingsViewModel,
                onBack = viewModel::closeSettings,
                onNavigateSection = viewModel::openSettingsSection,
                listState = settingsListState,
                availableSections = if (state is ReaderState.PdfSuccess) SettingsSection.PdfSections else SettingsSection.EpubSections
            )
            SettingsSection.Pdf -> (state as? ReaderState.PdfSuccess)?.let { pdfState ->
                PdfSettingsScreen(
                    currentSettings = pdfState.pdfSettings,
                    globalSettings = settings,
                    onSettingsChanged = { newSettings -> viewModel.updatePdfSettings { newSettings } },
                    onGlobalSettingsChanged = settingsViewModel::updateSettingsFromSlider,
                    onResetToGlobal = viewModel::resetPdfSettingsToGlobal,
                    onBack = viewModel::closeSettings,
                    onSectionSelected = viewModel::openSettingsSection,
                    listState = settingsListState,
                    availableSections = SettingsSection.PdfSections
                )
            }
            null -> Unit
        }

        val termExplanation by viewModel.termExplanation.collectAsState()
        val isExplaining by viewModel.isExplainingTerm.collectAsState()
        val explanationError by viewModel.explanationError.collectAsState()
        val selectedText by viewModel.selectedText.collectAsState()
        val speechLanguage = (state as? ReaderState.Success)?.book?.language

        LaunchedEffect(termExplanation, isExplaining, explanationError) {
            if (termExplanation != null || isExplaining || explanationError != null) {
                withFrameNanos { }
                val refreshMode = if (!isExplaining && (termExplanation != null || explanationError != null)) {
                    RefreshMode.QUALITY
                } else {
                    RefreshMode.FAST
                }
                viewModel.requestRefresh(view, refreshMode)
            }
        }

        if (termExplanation != null || isExplaining || explanationError != null) {
            TermExplanationPopup(
                explanation = termExplanation,
                isLoading = isExplaining,
                errorMessage = explanationError,
                selectedText = selectedText,
                speechLanguage = speechLanguage,
                onClose = { viewModel.closeTermExplanation() }
            )
        }

        val fullscreenImageUri by viewModel.fullscreenImageUri.collectAsState()
        if (fullscreenImageUri != null && state is ReaderState.Success) {
            val s = state as ReaderState.Success
            FullscreenImageViewer(
                imageUrl = fullscreenImageUri!!,
                baseUrl = s.currentChapter.baseUrl,
                onClose = { viewModel.closeImageViewer() },
                book = s.book,
            )
        }

        if (activeFootnote != null) {
            FootnotePopup(
                footnote = activeFootnote!!,
                onClose = { viewModel.closeFootnote() }
            )
        }
    }
}

@Composable
private fun SelectedTextSpeechButton(
    text: String,
    playback: SelectedTextSpeechPlayback
) {
    Column(horizontalAlignment = Alignment.End) {
        IconButton(
            enabled = text.isNotBlank() && playback.error == null,
            onClick = { playback.toggle(text) },
            modifier = Modifier.size(56.dp)
        ) {
            if (!playback.isReady && playback.error == null) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = Color.Black,
                    strokeWidth = 2.dp
                )
            } else {
                Icon(
                    imageVector = if (playback.isSpeaking) Icons.Default.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = if (playback.isSpeaking) "Stop speech" else "Speak selected text",
                    tint = Color.Black
                )
            }
        }
        if (playback.error != null) {
            Text(
                text = playback.error.orEmpty(),
                color = Color.Black,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun WiktionaryOrTtsSpeechButton(
    text: String,
    audioUrl: String?,
    playback: SelectedTextSpeechPlayback
) {
    var mediaPlayer by remember { mutableStateOf<android.media.MediaPlayer?>(null) }
    var isPlayingAudio by remember { mutableStateOf(false) }

    DisposableEffect(audioUrl) {
        onDispose {
            mediaPlayer?.release()
            mediaPlayer = null
            isPlayingAudio = false
        }
    }

    if (audioUrl.isNullOrBlank()) {
        SelectedTextSpeechButton(text = text, playback = playback)
        return
    }

    IconButton(
        onClick = {
            if (isPlayingAudio) {
                mediaPlayer?.stop()
                mediaPlayer?.release()
                mediaPlayer = null
                isPlayingAudio = false
            } else {
                try {
                    mediaPlayer?.release()
                    mediaPlayer = android.media.MediaPlayer().apply {
                        setDataSource(audioUrl)
                        setOnPreparedListener {
                            isPlayingAudio = true
                            start()
                        }
                        setOnCompletionListener {
                            isPlayingAudio = false
                            release()
                            mediaPlayer = null
                        }
                        setOnErrorListener { mp, _, _ ->
                            isPlayingAudio = false
                            mp.release()
                            mediaPlayer = null
                            playback.toggle(text) // fallback na TTS
                            true
                        }
                        prepareAsync()
                    }
                } catch (_: Exception) {
                    playback.toggle(text)
                }
            }
        },
        modifier = Modifier.size(56.dp)
    ) {
        Icon(
            imageVector = if (isPlayingAudio) Icons.Default.Stop else Icons.AutoMirrored.Filled.VolumeUp,
            contentDescription = if (isPlayingAudio) "Stop audio" else "Play pronunciation",
            tint = Color.Black
        )
    }
}

@Composable
private fun rememberSelectedTextSpeechPlayback(language: String?): SelectedTextSpeechPlayback {
    val context = LocalContext.current.applicationContext
    val playback = remember { SelectedTextSpeechPlayback() }

    DisposableEffect(context, language, playback) {
        val engine = playback.initialize(context, language)
        onDispose { playback.dispose(engine) }
    }

    return playback
}

private class SelectedTextSpeechPlayback {
    var isReady by mutableStateOf(false)
        private set
    var isSpeaking by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    private var engine: TextToSpeech? = null
    private var pendingText: String? = null
    private var finalUtteranceId: String? = null
    private var generation = 0L

    fun initialize(context: android.content.Context, language: String?): TextToSpeech {
        val activeGeneration = ++generation
        isReady = false
        isSpeaking = false
        error = null
        pendingText = null
        val handler = Handler(Looper.getMainLooper())
        lateinit var createdEngine: TextToSpeech
        createdEngine = TextToSpeech(context) { status ->
            handler.post {
                if (activeGeneration != generation || engine !== createdEngine) return@post
                if (status != TextToSpeech.SUCCESS) {
                    error = "Speech is unavailable"
                    return@post
                }

                val requestedLocale = speechLocaleForLanguage(language)
                if (requestedLocale != null) {
                    val languageStatus = createdEngine.setLanguage(requestedLocale)
                    if (languageStatus < TextToSpeech.LANG_AVAILABLE) {
                        error = "No voice available for ${requestedLocale.displayLanguage}"
                        return@post
                    }
                }

                createdEngine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) = Unit

                    override fun onDone(utteranceId: String?) {
                        handler.post {
                            if (activeGeneration == generation && utteranceId == finalUtteranceId) {
                                isSpeaking = false
                            }
                        }
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) = reportError(handler, activeGeneration)

                    override fun onError(utteranceId: String?, errorCode: Int) =
                        reportError(handler, activeGeneration)
                })
                isReady = true
                pendingText?.also {
                    pendingText = null
                    start(it)
                }
            }
        }
        engine = createdEngine
        return createdEngine
    }

    fun dispose(createdEngine: TextToSpeech) {
        generation++
        createdEngine.stop()
        createdEngine.shutdown()
        if (engine === createdEngine) engine = null
        isReady = false
        isSpeaking = false
        pendingText = null
    }

    fun toggle(text: String) {
        if (isSpeaking) {
            engine?.stop()
            isSpeaking = false
            pendingText = null
        } else if (isReady) {
            start(text)
        } else if (error == null) {
            pendingText = text
        }
    }

    private fun start(text: String) {
        val activeEngine = engine ?: return
        val chunks = splitTextForSpeech(text, TextToSpeech.getMaxSpeechInputLength())
        if (chunks.isEmpty()) return

        error = null
        activeEngine.stop()
        val utteranceIds = chunks.indices.map { "selected-text-${System.nanoTime()}-$it" }
        finalUtteranceId = utteranceIds.last()
        chunks.forEachIndexed { index, chunk ->
            val queueMode = if (index == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
            if (activeEngine.speak(chunk, queueMode, null, utteranceIds[index]) == TextToSpeech.ERROR) {
                activeEngine.stop()
                isSpeaking = false
                error = "Speech playback failed"
                return
            }
        }
        isSpeaking = true
    }

    private fun reportError(handler: Handler, activeGeneration: Long) {
        handler.post {
            if (activeGeneration == generation) {
                isSpeaking = false
                error = "Speech playback failed"
            }
        }
    }
}

internal fun speechLocaleForLanguage(language: String?): Locale? {
    val normalized = language?.trim().orEmpty()
    if (normalized.isBlank() || normalized.equals("auto", ignoreCase = true)) return null

    val languageCode = when (normalized.lowercase(Locale.ROOT)) {
        "czech", "čeština", "ces", "cz" -> "cs"
        "slovak", "slovenčina", "slovakian", "slk" -> "sk"
        "english", "eng" -> "en"
        "german", "deutsch", "ger" -> "de"
        "french", "français", "fre" -> "fr"
        "spanish", "español", "spa" -> "es"
        "italian", "italiano", "ita" -> "it"
        "polish", "polski", "pol" -> "pl"
        "russian", "русский", "rus" -> "ru"
        "japanese", "日本語", "jpn" -> "ja"
        "chinese", "中文", "chi", "zho" -> "zh"
        else -> normalized
    }
    val locale = Locale.forLanguageTag(languageCode)
    return locale.takeIf { it.language.length in 2..3 && it.language != "und" }
}

internal fun splitTextForSpeech(text: String, maxInputLength: Int): List<String> {
    val limit = maxInputLength.coerceAtLeast(1)
    val remainingText = text.trim()
    if (remainingText.isEmpty()) return emptyList()
    if (remainingText.length <= limit) return listOf(remainingText)

    val chunks = mutableListOf<String>()
    var start = 0
    while (start < remainingText.length) {
        var end = (start + limit).coerceAtMost(remainingText.length)
        if (end < remainingText.length) {
            val boundary = remainingText.lastIndexOf(' ', end - 1).takeIf { it >= start }
            if (boundary != null) end = boundary
        }
        if (end == start) end = (start + limit).coerceAtMost(remainingText.length)
        chunks += remainingText.substring(start, end).trim()
        start = end
        while (start < remainingText.length && remainingText[start].isWhitespace()) start++
    }
    return chunks.filter(String::isNotEmpty)
}

@Composable
fun FootnotePopup(
    footnote: FootnoteData,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClose
            )
            .background(Color.Black.copy(alpha = 0.5f))
    ) {
        Surface(
            modifier = Modifier
                .fillMaxHeight(0.5f)
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .clickable(enabled = false) {},
            color = Color.White,
            contentColor = Color.Black,
            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
            border = BorderStroke(2.dp, Color.Black),
            tonalElevation = 0.dp,
            shadowElevation = 0.dp
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = footnote.title.ifBlank { "FOOTNOTE" }.uppercase(),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.Black
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = Color.Black, thickness = 1.dp)

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.Start
                ) {
                    item {
                        Text(
                            text = footnote.content,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            lineHeight = 22.sp,
                            color = Color.Black
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FullscreenImageViewer(
    imageUrl: String,
    baseUrl: String,
    onClose: () -> Unit,
    book: EpubBook? = null,
) {
    var scale by remember { mutableStateOf(1f) }
    var offsetX by remember { mutableStateOf(0f) }
    var offsetY by remember { mutableStateOf(0f) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(Unit) {
                detectTransformGestures(
                    onGesture = { _, pan, zoom, _ ->
                        scale = (scale * zoom).coerceIn(1f, 5f)
                        if (scale == 1f) {
                            offsetX = 0f
                            offsetY = 0f
                        } else {
                            offsetX += pan.x
                            offsetY += pan.y
                        }
                    }
                )
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    onClose()
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        val context = LocalContext.current
        val localBytes = remember(imageUrl, book) {
            if (imageUrl.startsWith("https://epub.local/", ignoreCase = true)) {
                val path = Uri.parse(imageUrl).encodedPath?.removePrefix("/").orEmpty()
                val decoded = Uri.decode(path)
                book?.archive?.readAssetOrNull(decoded)?.bytes
            } else {
                null
            }
        }
        val resolvedModel: Any = localBytes ?: if (imageUrl.startsWith("http") || imageUrl.startsWith("file") || imageUrl.startsWith("content")) {
            imageUrl
        } else {
            baseUrl + imageUrl
        }

        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(resolvedModel)
                .crossfade(true)
                .build(),
            contentDescription = "Fullscreen Image",
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(
                    scaleX = scale,
                    scaleY = scale,
                    translationX = offsetX,
                    translationY = offsetY
                ),
            contentScale = ContentScale.Fit
        )
    }
}

@Composable
fun TermExplanationPopup(
    explanation: TermExplanation?,
    isLoading: Boolean,
    errorMessage: String? = null,
    selectedText: String = explanation?.term.orEmpty(),
    speechLanguage: String? = null,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val speechPlayback = rememberSelectedTextSpeechPlayback(speechLanguage)
    Box(
        modifier = modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClose
            )
            .background(Color.Black.copy(alpha = 0.5f))
    ) {
        Surface(
            modifier = Modifier
                .fillMaxHeight(0.5f) // Reduced to 50%
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .clickable(enabled = false) {},
            color = Color.White,
            contentColor = Color.Black,
            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
            border = BorderStroke(2.dp, Color.Black),
            tonalElevation = 0.dp,
            shadowElevation = 0.dp
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.Start
            ) {
                if (isLoading || errorMessage?.contains("Retrying") == true) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = if (errorMessage?.contains("Retrying") == true) errorMessage.uppercase() else "EXPLAINING...",
                                fontWeight = FontWeight.Black,
                                color = Color.Black,
                                fontSize = 16.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else if (errorMessage != null) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = Color.Black, modifier = Modifier.size(40.dp))
                            Text(
                                text = errorMessage.uppercase(), 
                                color = Color.Black, 
                                textAlign = TextAlign.Center, 
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp,
                                lineHeight = 18.sp
                            )
                            SelectedTextSpeechButton(
                                text = selectedText,
                                playback = speechPlayback
                            )
                        }
                    }
                } else if (explanation != null) {
                    val ipaText = explanation.ipa?.takeIf { it.isNotBlank() }
                        ?: explanation.pronunciationIpa.takeIf { it.isNotBlank() }
                    var showInflectionTables by remember(explanation.term) { mutableStateOf(false) }

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.Start
                    ) {
                        item {
                            // 1. Hlavička: slovo (+ šipka na lemma), typ slova, IPA a tlačítko výslovnosti
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    val titleText = if (explanation.lemma.isNotBlank() &&
                                        !explanation.lemma.equals(explanation.term, ignoreCase = true)
                                    ) {
                                        "${explanation.term} → ${explanation.lemma}"
                                    } else {
                                        explanation.term
                                    }
                                    Text(
                                        text = titleText,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color.Black
                                    )

                                    val metaLine = listOfNotNull(
                                        explanation.grammar.takeIf { it.isNotBlank() },
                                        ipaText
                                    ).joinToString("  •  ")
                                    if (metaLine.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = metaLine,
                                            fontSize = 13.sp,
                                            fontStyle = FontStyle.Italic,
                                            fontWeight = FontWeight.Medium,
                                            color = Color.Black
                                        )
                                    }
                                }
                                WiktionaryOrTtsSpeechButton(
                                    text = selectedText,
                                    audioUrl = explanation.audioUrl,
                                    playback = speechPlayback
                                )
                            }

                            // 2. Překlad (jen pro AI provider; u Wiktionary je prázdný)
                            if (explanation.translation.isNotBlank() &&
                                !explanation.translation.startsWith("Wiktionary", ignoreCase = true)
                            ) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = explanation.translation,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black
                                )
                            }

                            if (explanation.alternatives.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = explanation.alternatives.joinToString(", "),
                                    fontSize = 13.sp,
                                    fontStyle = FontStyle.Italic,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider(color = Color.Black, thickness = 1.dp)
                            Spacer(modifier = Modifier.height(10.dp))

                            // 3. Hlavní výklad / definice
                            if (explanation.explanation.isNotBlank()) {
                                Text(
                                    text = explanation.explanation,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    lineHeight = 20.sp,
                                    color = Color.Black
                                )
                            }

                            // 4. Rozbor slov (pro AI provider)
                            if (explanation.wordBreakdown.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "BREAKDOWN",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 12.sp,
                                    color = Color.Black
                                )
                                explanation.wordBreakdown.forEach { item ->
                                    Text(
                                        text = "${item.word} — ${item.translation}",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color.Black,
                                        modifier = Modifier.padding(start = 8.dp, top = 2.dp)
                                    )
                                }
                            }

                            // 5. Příklady
                            if (explanation.examples.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "EXAMPLES",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 12.sp,
                                    color = Color.Black
                                )
                                explanation.examples.forEach { example ->
                                    Column(modifier = Modifier.padding(top = 4.dp, start = 4.dp)) {
                                        if (example.original.isNotBlank()) {
                                            Text(
                                                text = example.original,
                                                fontSize = 14.sp,
                                                fontStyle = FontStyle.Italic,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.Black
                                            )
                                        }
                                        if (example.translated.isNotBlank()) {
                                            Text(
                                                text = example.translated,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = Color.Black
                                            )
                                        }
                                    }
                                }
                            }

                            // 6. Etymologie (přímo ve výkladu, mimo "Více detailů")
                            explanation.etymology?.takeIf { it.isNotBlank() }?.let { ety ->
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "ETYMOLOGY",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 12.sp,
                                    color = Color.Black
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = ety,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    lineHeight = 18.sp,
                                    color = Color.Black
                                )
                            }

                            if (explanation.synonyms.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Text("SYNONYMS", fontWeight = FontWeight.Black, fontSize = 12.sp, color = Color.Black)
                                Text(
                                    text = explanation.synonyms.joinToString(", "),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.Black
                                )
                            }
                            if (explanation.antonyms.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Text("ANTONYMS", fontWeight = FontWeight.Black, fontSize = 12.sp, color = Color.Black)
                                Text(
                                    text = explanation.antonyms.joinToString(", "),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.Black
                                )
                            }

                            // 7. Pouze tabulky skloňování / časování pod tlačítkem "Více detailů"
                            if (explanation.inflectionTables.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(12.dp))
                                OutlinedButton(
                                    onClick = { showInflectionTables = !showInflectionTables },
                                    border = BorderStroke(1.dp, Color.Black),
                                    shape = RoundedCornerShape(4.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = Color.White,
                                        contentColor = Color.Black
                                    ),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = if (showInflectionTables) "SKRÝT SKLOŇOVÁNÍ" else "VÍCE DETAILŮ (SKLOŇOVÁNÍ)",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color.Black
                                    )
                                }

                                if (showInflectionTables) {
                                    explanation.inflectionTables.forEach { table ->
                                        val colCount = table.maxOfOrNull { it.size } ?: 0
                                        val colWidths = List(colCount) { colIdx ->
                                            val maxLen = table.maxOfOrNull { row -> row.getOrNull(colIdx)?.length ?: 0 } ?: 1
                                            (maxLen * 7.5f + 16f).coerceIn(56f, 170f).dp
                                        }

                                        Spacer(modifier = Modifier.height(8.dp))
                                        Column(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                                            table.forEachIndexed { rowIdx, row ->
                                                Row(modifier = Modifier.height(IntrinsicSize.Min)) {
                                                    for (colIdx in 0 until colCount) {
                                                        val cell = row.getOrNull(colIdx).orEmpty()
                                                        Box(
                                                            modifier = Modifier
                                                                .width(colWidths[colIdx])
                                                                .fillMaxHeight()
                                                                .border(0.5.dp, Color.Black)
                                                                .padding(horizontal = 6.dp, vertical = 4.dp),
                                                            contentAlignment = Alignment.CenterStart
                                                        ) {
                                                            Text(
                                                                text = cell.ifBlank { "—" },
                                                                fontSize = 12.sp,
                                                                fontWeight = if (rowIdx == 0 || colIdx == 0) FontWeight.Bold else FontWeight.Normal,
                                                                color = Color.Black
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ReaderBottomBar(
    @Suppress("UNUSED_PARAMETER") bookTitle: String,
    chapterTitle: String,
    currentChapter: Int,
    totalChapters: Int,
    currentPage: Int,
    totalPages: Int,
    estimatedCurrentBookPage: Int,
    estimatedTotalBookPages: Int,
    progressPercent: Int
) {
    val batteryStatus = rememberBatteryStatus()
    var currentTime by remember { mutableStateOf(
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
    ) }

    LaunchedEffect(Unit) {
        while (true) {
            val now = System.currentTimeMillis()
            val nextMinute = now + (60_000L - (now % 60_000L))
            delay((nextMinute - now).coerceAtLeast(1L))
            currentTime = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        }
    }

    Surface(
        color = Color.White,
        contentColor = Color.Black,
        modifier = Modifier
            .fillMaxWidth()
            .height(26.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(currentTime, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = Color.Black)
            Spacer(modifier = Modifier.width(6.dp))

            // Battery status: Charging indicator + Icon + Percentage
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy((-1).dp)
                ) {
                    if (batteryStatus.isCharging) {
                        Icon(
                            imageVector = Icons.Default.Bolt,
                            contentDescription = "Charging",
                            tint = Color.Black,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    BatteryIcon(level = batteryStatus.level, modifier = Modifier.size(18.dp, 10.dp))
                }
                Text(
                    text = "${batteryStatus.level}%",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Black
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            val hasChapterInfo = totalChapters > 1 && totalPages > 1 && chapterTitle.isNotBlank()
            val middleText = if (hasChapterInfo) "$chapterTitle ($currentPage/$totalPages)" else if (chapterTitle.isNotBlank()) chapterTitle else ""
            Text(
                text = middleText,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Page $estimatedCurrentBookPage/$estimatedTotalBookPages | $progressPercent%", fontSize = 11.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun BatteryIcon(
    level: Int,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val strokeWidth = 1.dp.toPx()
        val capWidth = 2.dp.toPx()
        val capHeight = 6.dp.toPx()
        val cornerRadius = 1.dp.toPx()

        drawRoundRect(
            color = Color.Black,
            style = Stroke(width = strokeWidth),
            cornerRadius = CornerRadius(cornerRadius),
            size = Size(size.width - capWidth, size.height)
        )

        drawRect(
            color = Color.Black,
            topLeft = Offset(size.width - capWidth, (size.height - capHeight) / 2),
            size = Size(capWidth, capHeight)
        )

        val fillPadding = 1.5.dp.toPx()
        val maxFillWidth = size.width - capWidth - (fillPadding * 2)
        val fillWidth = maxFillWidth * (level.coerceIn(0, 100) / 100f)
        if (fillWidth > 0) {
            drawRect(
                color = Color.Black,
                topLeft = Offset(fillPadding, fillPadding),
                size = Size(fillWidth, size.height - (fillPadding * 2))
            )
        }
    }
}

@Composable
fun ReaderMenu(
    onClose: () -> Unit,
    onOpenTranslationSettings: () -> Unit,
    onOpenPagePicker: () -> Unit,
    onOpenTOC: () -> Unit,
    onOpenAppearanceSettings: () -> Unit,
    isAutoTranslation: Boolean,
    isManualTranslation: Boolean,
    isPdf: Boolean = false,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClose
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(bottom = 26.dp)
                .background(Color.White)
                .drawWithContent {
                    drawContent()
                    drawLine(
                        color = Color.Black,
                        start = Offset(0f, 0f),
                        end = Offset(size.width, 0f),
                        strokeWidth = 1.dp.toPx()
                    )
                    drawLine(
                        color = Color.Black,
                        start = Offset(0f, size.height),
                        end = Offset(size.width, size.height),
                        strokeWidth = 1.dp.toPx()
                    )
                }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
                .padding(horizontal = 8.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ReaderMenuIcon(Icons.AutoMirrored.Default.List, "Table of contents") { onClose(); onOpenTOC() }
            ReaderMenuIcon(Icons.Default.LinearScale, "Navigation") { onClose(); onOpenPagePicker() }
            
            // Custom "Aa" Icon for Appearance
            Box(
                modifier = Modifier
                    .sizeIn(minWidth = 44.dp, minHeight = 32.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { onClose(); onOpenAppearanceSettings() }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text("A", fontSize = 18.sp, fontWeight = FontWeight.Medium, color = Color.Black)
                    Text("a", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Color.Black, modifier = Modifier.padding(bottom = 1.dp))
                }
            }

            val translationBadge = when {
                isPdf -> null
                isAutoTranslation -> "A"
                isManualTranslation -> "M"
                else -> null
            }
            val isTranslationDisabled = isPdf || (!isAutoTranslation && !isManualTranslation)

            ReaderMenuIcon(
                icon = Icons.Default.Translate,
                description = "Translation",
                isCrossedOut = isTranslationDisabled,
                badgeText = translationBadge,
                iconSize = 21.dp
            ) { onClose(); onOpenTranslationSettings() }
        }
    }
}

@Composable
fun ReaderTOC(
    book: EpubBook? = null,
    chapters: List<EpubChapter> = emptyList(),
    pdfBook: PdfBook? = null,
    pdfOutlines: List<PdfOutlineEntry> = emptyList(),
    currentChapterIndex: Int,
    progress: BookProgress,
    bookmarks: List<Bookmark>,
    getEstimatedPage: (Bookmark) -> Int = { it.estimatedPage },
    isBookmarked: Boolean,
    onToggleBookmark: () -> Unit,
    onBookmarkClicked: (Bookmark) -> Unit,
    onDeleteBookmark: (Bookmark) -> Unit,
    searchQuery: String,
    searchResults: List<BookSearchResult>,
    isSearching: Boolean,
    onSearchQueryChanged: (String) -> Unit,
    onSearchResultClicked: (BookSearchResult) -> Unit,
    onChapterSelected: (Int) -> Unit,
    onPdfPageSelected: (Int) -> Unit = {},
    onSaveBookTitle: suspend (String) -> Result<Unit>,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    listState: LazyListState? = null
) {
    val isPdf = pdfBook != null
    val activeListState = listState ?: rememberLazyListState()
    var showingBookInfo by remember { mutableStateOf(false) }
    var showingSearch by remember { mutableStateOf(false) }
    var activeTab by remember { mutableIntStateOf(0) } // 0: TOC, 1: Bookmarks
    var bookmarkWithDeleteIcon by remember { mutableStateOf<Bookmark?>(null) }

    val namedChapters = remember(chapters) {
        chapters.mapIndexed { index, chapter -> index to chapter }
            .filter { it.second.hasExplicitTitle || it.first == 0 }
    }

    val highlightedOriginalIndex = remember(currentChapterIndex, namedChapters) {
        namedChapters.lastOrNull { it.first <= currentChapterIndex }?.first ?: 0
    }

    val highlightedPdfOutlineIndex = remember(currentChapterIndex, pdfOutlines) {
        pdfOutlines.indexOfLast { entry ->
            entry.targetPageIndex?.let { it <= currentChapterIndex } == true
        }.takeIf { it >= 0 }
            ?: pdfOutlines.indexOfFirst { it.targetPageIndex != null }.takeIf { it >= 0 }
            ?: pdfOutlines.indices.firstOrNull()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClose)
            .background(Color.Black.copy(alpha = 0.5f))
    ) {
        Surface(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(0.9f)
                .align(Alignment.CenterStart)
                .clickable(enabled = false) {},
            color = Color.White,
            contentColor = Color.Black,
            border = BorderStroke(1.dp, Color.Black)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (showingBookInfo || showingSearch) {
                        IconButton(onClick = { showingBookInfo = false; showingSearch = false }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.Black)
                        }
                        Text(
                            text = if (showingBookInfo) "BOOK DETAILS" else "SEARCH",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            color = Color.Black
                        )
                        IconButton(onClick = onClose) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.Black, modifier = Modifier.border(1.5.dp, Color.Black, CircleShape).padding(2.dp).size(16.dp))
                        }
                    } else {
                        val coverFile = book?.coverPath?.let { File(book.extractedRoot, it) }
                        if (coverFile?.exists() == true) {
                            AsyncImage(
                                model = coverFile,
                                contentDescription = null,
                                modifier = Modifier.size(40.dp, 60.dp).border(1.dp, Color.Black),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Box(
                                Modifier.size(40.dp, 60.dp).background(Color.LightGray).border(1.dp, Color.Black),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.PictureAsPdf, contentDescription = "PDF", tint = Color.Black)
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = (book?.title ?: pdfBook?.title.orEmpty()).uppercase(),
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                color = Color.Black
                            )
                            Text(
                                text = book?.author ?: "PDF DOCUMENT",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row {
                            if (!isPdf) {
                                IconButton(onClick = { showingSearch = true }) {
                                    Icon(Icons.Default.Search, contentDescription = "Search", tint = Color.Black)
                                }
                            }
                            IconButton(onClick = { showingBookInfo = true }) {
                                Icon(Icons.Default.Info, contentDescription = "Book Info", tint = Color.Black)
                            }
                        }
                    }
                }

                HorizontalDivider(color = Color.Black, thickness = 1.dp)

                Box(modifier = Modifier.weight(1f)) {
                    if (showingBookInfo) {
                        if (book != null) {
                            BookInfoContent(book, progress, activeListState, onSaveBookTitle)
                        } else {
                            pdfBook?.let { PdfInfoContent(it, activeListState, onSaveBookTitle) }
                        }
                    } else if (showingSearch) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = onSearchQueryChanged,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp),
                                placeholder = { Text("Search in book...") },
                                leadingIcon = { Icon(Icons.Default.Search, null, tint = Color.Black) },
                                trailingIcon = {
                                    if (isSearching) {
                                        CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp, color = Color.Black)
                                    } else if (searchQuery.isNotEmpty()) {
                                        IconButton(onClick = { onSearchQueryChanged("") }) {
                                            Icon(Icons.Default.Clear, null, tint = Color.Black)
                                        }
                                    }
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(8.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color.Black,
                                    unfocusedBorderColor = Color.Black,
                                    focusedTextColor = Color.Black,
                                    unfocusedTextColor = Color.Black,
                                    cursorColor = Color.Black
                                )
                            )
                            
                            if (searchResults.isEmpty() && searchQuery.length >= 2 && !isSearching) {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Text("No results found", fontWeight = FontWeight.Bold)
                                }
                            }

                            LazyColumn(state = activeListState, modifier = Modifier.fillMaxSize()) {
                                itemsIndexed(searchResults) { _, result ->
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onSearchResultClicked(result) }
                                            .padding(16.dp)
                                    ) {
                                        Text(
                                            text = result.chapterTitle.uppercase(),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Black,
                                            color = Color.Black
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        
                                        // Context with highlighting
                                        val context = result.context
                                        val match = result.queryMatch
                                        val matchIndex = context.indexOf(match, ignoreCase = true)
                                        
                                        Row(modifier = Modifier.fillMaxWidth()) {
                                            Text(
                                                text = buildAnnotatedString {
                                                    if (matchIndex != -1) {
                                                        append(context.substring(0, matchIndex))
                                                        withStyle(style = SpanStyle(fontWeight = FontWeight.Black, background = Color.Black, color = Color.White)) {
                                                            append(context.substring(matchIndex, matchIndex + match.length))
                                                        }
                                                        append(context.substring(matchIndex + match.length))
                                                    } else {
                                                        append(context)
                                                    }
                                                },
                                                fontSize = 14.sp,
                                                maxLines = 3,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f),
                                                color = Color.Black
                                            )
                                            
                                            Spacer(modifier = Modifier.width(8.dp))
                                            
                                            Text(
                                                text = "p. ${result.estimatedPage}",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.Black
                                            )
                                        }
                                    }
                                    HorizontalDivider(color = Color.Black, thickness = 0.5.dp)
                                }
                            }
                        }
                    } else if (activeTab == 0 && !isPdf) {
                        LazyColumn(state = activeListState, modifier = Modifier.fillMaxSize()) {
                            itemsIndexed(namedChapters) { _, (originalIndex, chapter) ->
                                val isCurrent = originalIndex == highlightedOriginalIndex
                                val startPage = if (progress.estimatedTotalBookPages > 1) {
                                    (progress.chapterMarkers.getOrNull(originalIndex) ?: 0f) * (progress.estimatedTotalBookPages - 1)
                                } else 0f
                                val displayPage = startPage.roundToInt() + 1

                                Column {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onChapterSelected(originalIndex) }
                                            .padding(
                                                start = (16 + chapter.depth.coerceAtMost(4) * 14).dp,
                                                end = 16.dp,
                                                top = 14.dp,
                                                bottom = 14.dp,
                                            ),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = chapter.title,
                                            modifier = Modifier.weight(1f),
                                            fontSize = 15.sp,
                                            fontWeight = if (isCurrent) FontWeight.Black else FontWeight.Bold,
                                            color = Color.Black
                                        )
                                        Text("$displayPage", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                    }

                                    if (isCurrent) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(Color.Black)
                                                .padding(horizontal = 16.dp, vertical = 14.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.AutoMirrored.Default.MenuBook, null, Modifier.size(18.dp), tint = Color.White)
                                            Spacer(Modifier.width(12.dp))
                                            Text("CURRENT POSITION", fontSize = 14.sp, fontWeight = FontWeight.Black, modifier = Modifier.weight(1f), color = Color.White)
                                            Text("${progress.estimatedCurrentBookPage}", fontSize = 14.sp, fontWeight = FontWeight.Black, color = Color.White)
                                        }
                                    }
                                    HorizontalDivider(color = Color.Black, thickness = 0.5.dp)
                                }
                            }
                        }
                    } else if (activeTab == 0 && isPdf && pdfOutlines.isNotEmpty()) {
                        LazyColumn(state = activeListState, modifier = Modifier.fillMaxSize()) {
                            itemsIndexed(pdfOutlines) { index, entry ->
                                val pageNumber = entry.targetPageIndex?.plus(1)
                                val isCurrent = index == highlightedPdfOutlineIndex
                                Column {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable(enabled = pageNumber != null) {
                                                pageNumber?.let { onPdfPageSelected(it) }
                                            }
                                            .padding(
                                                start = (16 + entry.level.coerceAtMost(5) * 16).dp,
                                                end = 16.dp,
                                                top = 14.dp,
                                                bottom = 14.dp
                                            ),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = entry.title,
                                            modifier = Modifier.weight(1f),
                                            fontSize = 15.sp,
                                            fontWeight = if (isCurrent) FontWeight.Black else FontWeight.Bold,
                                            color = Color.Black
                                        )
                                        pageNumber?.let {
                                            Text("$it", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                        }
                                    }
                                    if (isCurrent) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(Color.Black)
                                                .padding(horizontal = 16.dp, vertical = 14.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.AutoMirrored.Default.MenuBook, null, Modifier.size(18.dp), tint = Color.White)
                                            Spacer(Modifier.width(12.dp))
                                            Text("CURRENT POSITION", fontSize = 14.sp, fontWeight = FontWeight.Black, modifier = Modifier.weight(1f), color = Color.White)
                                            Text("${currentChapterIndex + 1}", fontSize = 14.sp, fontWeight = FontWeight.Black, color = Color.White)
                                        }
                                    }
                                    HorizontalDivider(color = Color.Black, thickness = 0.5.dp)
                                }
                            }
                        }
                    } else if (activeTab == 0) {
                        LazyColumn(state = activeListState, modifier = Modifier.fillMaxSize()) {
                            items(pdfBook?.totalPages?.coerceAtLeast(0) ?: 0) { pageIndex ->
                                val pageNumber = pageIndex + 1
                                val isCurrent = pageIndex == currentChapterIndex
                                Column {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onPdfPageSelected(pageNumber) }
                                            .padding(horizontal = 16.dp, vertical = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Page $pageNumber",
                                            modifier = Modifier.weight(1f),
                                            fontSize = 15.sp,
                                            fontWeight = if (isCurrent) FontWeight.Black else FontWeight.Bold,
                                            color = Color.Black
                                        )
                                        Text("$pageNumber", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                    }
                                    if (isCurrent) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(Color.Black)
                                                .padding(horizontal = 16.dp, vertical = 14.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.AutoMirrored.Default.MenuBook, null, Modifier.size(18.dp), tint = Color.White)
                                            Spacer(Modifier.width(12.dp))
                                            Text("CURRENT POSITION", fontSize = 14.sp, fontWeight = FontWeight.Black, modifier = Modifier.weight(1f), color = Color.White)
                                            Text("$pageNumber", fontSize = 14.sp, fontWeight = FontWeight.Black, color = Color.White)
                                        }
                                    }
                                    HorizontalDivider(color = Color.Black, thickness = 0.5.dp)
                                }
                            }
                        }
                    } else {
                        // Bookmarks Tab
                        if (bookmarks.isEmpty()) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text("NO BOOKMARKS YET", fontWeight = FontWeight.Black, color = Color.Black)
                            }
                        } else {
                            LazyColumn(state = activeListState, modifier = Modifier.fillMaxSize()) {
                                itemsIndexed(bookmarks) { _, bookmark ->
                                    val isShowingDelete = bookmarkWithDeleteIcon == bookmark
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .pointerInput(bookmark) {
                                                detectTapGestures(
                                                    onTap = { onBookmarkClicked(bookmark) },
                                                    onLongPress = { bookmarkWithDeleteIcon = bookmark }
                                                )
                                            }
                                            .padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = bookmark.chapterTitle.uppercase(),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Black,
                                                color = Color.Black,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (bookmark.snippet.isNotBlank()) {
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text(
                                                    text = "\"${bookmark.snippet}\"",
                                                    fontSize = 12.sp,
                                                    fontStyle = FontStyle.Italic,
                                                    fontWeight = FontWeight.Medium,
                                                    color = Color.Black,
                                                    maxLines = 3,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.width(12.dp))

                                        val dynamicPage = getEstimatedPage(bookmark)
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                text = "p. $dynamicPage",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Black,
                                                color = Color.Black
                                            )
                                            Text(
                                                text = "${(bookmark.scrollFraction * 100).roundToInt()}%",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.Black
                                            )
                                        }
                                        
                                        if (isShowingDelete) {
                                            Spacer(Modifier.width(16.dp))
                                            IconButton(
                                                onClick = { 
                                                    onDeleteBookmark(bookmark)
                                                    bookmarkWithDeleteIcon = null
                                                },
                                                modifier = Modifier.size(32.dp).border(1.dp, Color.Black, CircleShape)
                                            ) {
                                                Icon(Icons.Default.Delete, "Delete", tint = Color.Black, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                    HorizontalDivider(color = Color.Black, thickness = 0.5.dp)
                                }
                            }
                        }
                    }
                }

                // Bottom Tab Bar
                HorizontalDivider(color = Color.Black, thickness = 1.dp)
                Row(
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { activeTab = 0; showingBookInfo = false; showingSearch = false; bookmarkWithDeleteIcon = null },
                        modifier = Modifier.weight(2f).fillMaxHeight()
                            .drawWithContent {
                                drawContent()
                                if (activeTab == 0) {
                                    drawLine(Color.Black, Offset(0f, size.height), Offset(size.width, size.height), 4.dp.toPx())
                                }
                            }
                    ) {
                        Icon(Icons.AutoMirrored.Default.List, "Contents", tint = Color.Black)
                    }
                    IconButton(
                        onClick = { activeTab = 1; showingBookInfo = false; showingSearch = false; bookmarkWithDeleteIcon = null },
                        modifier = Modifier.weight(2f).fillMaxHeight()
                            .drawWithContent {
                                drawContent()
                                if (activeTab == 1) {
                                    drawLine(Color.Black, Offset(0f, size.height), Offset(size.width, size.height), 4.dp.toPx())
                                }
                            }
                    ) {
                        Icon(Icons.Default.Bookmark, "Bookmarks", tint = Color.Black)
                    }

                    // Vertical Divider
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .fillMaxHeight()
                            .padding(vertical = 12.dp)
                            .background(Color.Black.copy(alpha = 0.3f))
                    )

                    IconButton(
                        onClick = onToggleBookmark,
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Default.BookmarkAdd else Icons.Outlined.BookmarkAdd,
                            contentDescription = "Toggle Bookmark",
                            tint = Color.Black
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EditableBookTitle(
    title: String,
    onSaveTitle: suspend (String) -> Result<Unit>,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    var isEditing by remember { mutableStateOf(false) }
    var titleDraft by remember(title) { mutableStateOf(title) }
    var isSaving by remember { mutableStateOf(false) }
    var saveError by remember { mutableStateOf<String?>(null) }

    if (isEditing) {
        Column(modifier = modifier) {
            OutlinedTextField(
                value = titleDraft,
                onValueChange = {
                    titleDraft = it
                    saveError = null
                },
                modifier = Modifier.fillMaxWidth(),
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color.Black),
                label = { Text("Book title") },
                singleLine = true,
                enabled = !isSaving,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Black,
                    unfocusedBorderColor = Color.Black,
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black,
                    cursorColor = Color.Black,
                ),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(
                    onClick = {
                        titleDraft = title
                        saveError = null
                        isEditing = false
                    },
                    enabled = !isSaving,
                ) {
                    Text("CANCEL", color = Color.Black)
                }
                Button(
                    onClick = {
                        val normalizedTitle = titleDraft.trim()
                        isSaving = true
                        saveError = null
                        scope.launch {
                            val result = onSaveTitle(normalizedTitle)
                            result.onSuccess {
                                titleDraft = normalizedTitle
                                isEditing = false
                            }.onFailure { error ->
                                saveError = error.message ?: "Unable to save title."
                            }
                            isSaving = false
                        }
                    },
                    enabled = titleDraft.isNotBlank() && !isSaving,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Black,
                        contentColor = Color.White,
                    ),
                ) {
                    Text(if (isSaving) "SAVING..." else "SAVE")
                }
            }
            saveError?.let { error ->
                Text(
                    text = error,
                    color = Color.Black,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    } else {
        Row(
            modifier = modifier,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title.uppercase(),
                modifier = Modifier.weight(1f),
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
                lineHeight = 20.sp,
                color = Color.Black,
            )
            IconButton(
                onClick = {
                    titleDraft = title
                    saveError = null
                    isEditing = true
                },
                modifier = Modifier.size(36.dp),
            ) {
                Icon(Icons.Default.Edit, contentDescription = "Edit title", tint = Color.Black)
            }
        }
    }
}

@Composable
fun BookInfoContent(
    book: EpubBook,
    progress: BookProgress,
    listState: LazyListState? = null,
    onSaveBookTitle: suspend (String) -> Result<Unit>,
) {
    val activeListState = listState ?: rememberLazyListState()
    var isBooxyDialogOpen by remember { mutableStateOf(false) }
    LazyColumn(state = activeListState, modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                // Cover
                val coverFile = book.coverPath?.let { File(book.extractedRoot, it) }
                if (coverFile?.exists() == true) {
                    AsyncImage(
                        model = coverFile,
                        contentDescription = "Cover",
                        modifier = Modifier
                            .width(100.dp)
                            .height(150.dp)
                            .border(1.dp, Color.Black),
                        contentScale = ContentScale.FillBounds
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .width(100.dp)
                            .height(150.dp)
                            .background(Color.White)
                            .border(1.dp, Color.Black),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("NO COVER", fontSize = 10.sp, fontWeight = FontWeight.Black, color = Color.Black)
                    }

                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.Start
                ) {
                    EditableBookTitle(book.title, onSaveBookTitle, Modifier.fillMaxWidth())
                    Text(
                        text = book.author,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = { isBooxyDialogOpen = true },
                        border = BorderStroke(1.5.dp, Color.Black),
                        shape = RoundedCornerShape(4.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color.White,
                            contentColor = Color.Black,
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Text("CBDB / BOOXY", fontWeight = FontWeight.Black, fontSize = 12.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Metadata Section
            InfoSectionHeader("METADATA")
            
            Column(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                Row(Modifier.fillMaxWidth()) {
                    Box(Modifier.weight(1f)) { MetadataItem("PUBLISHER", book.publisher) }
                    Box(Modifier.weight(1f)) { MetadataItem("PUBLISHED", book.date) }
                }
                
                val lastModified = book.archiveFile?.lastModified() ?: 0L
                val df = SimpleDateFormat("MMMM d, yyyy", Locale.US)
                val updatedStr = if (lastModified > 0) df.format(Date(lastModified)) else "UNKNOWN"

                Row(Modifier.fillMaxWidth().padding(top = 12.dp)) {
                    Box(Modifier.weight(1f)) { MetadataItem("UPDATED", updatedStr) }
                    Box(Modifier.weight(1f)) { MetadataItem("ADDED", updatedStr) }
                }

                val languageName = try {
                    if (book.language.isNotBlank()) {
                        Locale(book.language).getDisplayLanguage(Locale.US).uppercase()
                    } else "UNKNOWN"
                } catch (e: Exception) {
                    book.language.uppercase()
                }

                Row(Modifier.fillMaxWidth().padding(top = 12.dp)) {
                    Box(Modifier.weight(1f)) { MetadataItem("LANGUAGE", languageName) }
                    Box(Modifier.weight(1f)) { MetadataItem("FORMAT", "EPUB") }
                }

                val fileSize = book.archiveFile?.length()?.let { 
                    if (it > 1024 * 1024) "${it / (1024 * 1024)} MB" 
                    else "${it / 1024} KB" 
                } ?: "UNKNOWN"

                Row(Modifier.fillMaxWidth().padding(top = 12.dp)) {
                    Box(Modifier.weight(1f)) { MetadataItem("FILE SIZE", fileSize) }
                    Box(Modifier.weight(1f)) { MetadataItem("PAGES", progress.estimatedTotalBookPages.toString()) }
                }

                Row(Modifier.fillMaxWidth().padding(top = 12.dp)) {
                    Box(Modifier.weight(1f)) { MetadataItem("IDENTIFIER", book.identifier ?: "UNKNOWN") }
                    Box(Modifier.weight(1f)) { MetadataItem("SUBJECTS", if (book.tags.isEmpty()) "UNKNOWN" else book.tags.take(3).joinToString(", ").uppercase()) }
                }

                if (book.tags.size > 3) {
                    Row(Modifier.fillMaxWidth().padding(top = 12.dp)) {
                        Box(Modifier.weight(1f)) { MetadataItem("TAGS", book.tags.drop(3).joinToString(", ").uppercase()) }
                    }
                } else if (book.tags.isEmpty()) {
                    Row(Modifier.fillMaxWidth().padding(top = 12.dp)) {
                         Box(Modifier.weight(1f)) { MetadataItem("TAGS", "UNKNOWN") }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (!book.series.isNullOrBlank()) {
                InfoSectionHeader("SERIES")
                Row(Modifier.fillMaxWidth().padding(top = 8.dp)) {
                    Box(Modifier.weight(1f)) { MetadataItem("SERIES", book.series.uppercase()) }
                    Box(Modifier.weight(1f)) { MetadataItem("INDEX", book.seriesIndex ?: "") }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }

            InfoSectionHeader("DESCRIPTION")
            Spacer(modifier = Modifier.height(8.dp))
            if (book.description.isNotBlank()) {
                val cleanDesc = Jsoup.parse(book.description).text()
                Text(
                    text = cleanDesc,
                    fontSize = 14.sp,
                    color = Color.Black,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Start,
                    lineHeight = 18.sp
                )
            } else {
                Text("NO DESCRIPTION AVAILABLE", fontSize = 13.sp, color = Color.Black, fontWeight = FontWeight.Bold)
            }
            
            Spacer(modifier = Modifier.height(48.dp))
        }
    }
    if (isBooxyDialogOpen) {
        BooxyBookActionsDialog(
            book = book,
            progress = progress,
            onDismiss = { isBooxyDialogOpen = false },
        )
    }
}

@Composable
private fun PdfInfoContent(
    book: PdfBook,
    listState: LazyListState,
    onSaveBookTitle: suspend (String) -> Result<Unit>,
) {
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.Top) {
                Box(
                    modifier = Modifier
                        .width(100.dp)
                        .height(150.dp)
                        .background(Color.White)
                        .border(1.dp, Color.Black),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.PictureAsPdf,
                        contentDescription = "PDF",
                        modifier = Modifier.size(48.dp),
                        tint = Color.Black
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    EditableBookTitle(book.title, onSaveBookTitle, Modifier.fillMaxWidth())
                    Text(
                        text = "PDF DOCUMENT",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            InfoSectionHeader("DOCUMENT")
            Column(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                Row(Modifier.fillMaxWidth()) {
                    Box(Modifier.weight(1f)) { MetadataItem("FORMAT", "PDF") }
                    Box(Modifier.weight(1f)) { MetadataItem("PAGES", book.totalPages.toString()) }
                }
            }
            Spacer(modifier = Modifier.height(48.dp))
        }
    }
}

@Composable
fun InfoSectionHeader(title: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            fontWeight = FontWeight.Black,
            fontSize = 14.sp,
            color = Color.Black
        )
        Icon(
            imageVector = Icons.Default.KeyboardArrowUp,
            contentDescription = null,
            tint = Color.Black,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
fun MetadataItem(label: String, value: String) {
    Column(modifier = Modifier.padding(vertical = 2.dp)) {
        Text(
            text = label,
            fontWeight = FontWeight.Black,
            fontSize = 12.sp,
            color = Color.Black
        )
        Text(
            text = value.ifBlank { "UNKNOWN" },
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = Color.Black,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private enum class ReaderPositionUnit {
    Chapter,
    Page
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReaderPagePicker(
    currentNavigationPosition: Int,
    totalNavigationPositions: Int,
    navigationUnit: ReaderPositionUnit,
    progress: BookProgress,
    onPreviousPosition: () -> Unit,
    onNextPosition: () -> Unit,
    onSeekFraction: (Float) -> Unit,
    isPositionPending: Boolean,
    canGoBack: Boolean,
    onGoBack: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var sliderValue by remember {
        mutableFloatStateOf(progress.totalProgression.toFloat())
    }
    var isDragging by remember { mutableStateOf(false) }
    var isWaitingForSeek by remember { mutableStateOf(false) }

    LaunchedEffect(progress.totalProgression, isDragging, isWaitingForSeek, isPositionPending) {
        if (!isDragging) {
            if (isWaitingForSeek) {
                if (!isPositionPending) {
                    isWaitingForSeek = false
                    sliderValue = progress.totalProgression.toFloat().coerceIn(0f, 1f)
                }
            } else {
                sliderValue = progress.totalProgression.toFloat().coerceIn(0f, 1f)
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClose
            )
            .background(Color.Black.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(bottom = 24.dp)
                .background(Color.White)
                .drawWithContent {
                    drawContent()
                    drawLine(color = Color.Black, start = Offset(0f, 0f), end = Offset(size.width, 0f), strokeWidth = 1.dp.toPx())
                }
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = {})
                .padding(vertical = 16.dp, horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("BOOK POSITION", fontWeight = FontWeight.Black, color = Color.Black)

            val previewChapter = remember(
                sliderValue,
                progress.chapterMarkers
            ) {
                if (progress.chapterMarkers.isEmpty()) {
                    currentNavigationPosition
                } else {
                    progress.chapterMarkers
                        .indexOfLast { it <= sliderValue }
                        .coerceAtLeast(0) + 1
                }
            }

            val previewPage = remember(sliderValue, progress.estimatedTotalBookPages) {
                if (progress.estimatedTotalBookPages <= 1) return@remember 1
                (sliderValue.toDouble() * (progress.estimatedTotalBookPages - 1)).roundToInt() + 1
            }

            val percent = (sliderValue * 100f)
                .roundToInt()
                .coerceIn(0, 100)

            val positionText = when (navigationUnit) {
                ReaderPositionUnit.Chapter ->
                    "Chapter $previewChapter/$totalNavigationPositions · Pg ≈$previewPage/${progress.estimatedTotalBookPages} · $percent %"
                ReaderPositionUnit.Page ->
                    "Page $previewPage/${progress.estimatedTotalBookPages} · $percent %"
            }

            Text(
                positionText,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(16.dp))
            Slider(
                value = sliderValue,
                onValueChange = {
                    isDragging = true
                    sliderValue = it.coerceIn(0f, 1f)
                },
                onValueChangeFinished = {
                    val target = sliderValue.coerceIn(0f, 1f)
                    isWaitingForSeek = true
                    onSeekFraction(target)
                    isDragging = false
                },
                valueRange = 0f..1f,
                thumb = { EInkSliderThumb() },
                track = { sliderState ->
                    Canvas(Modifier.fillMaxWidth().height(28.dp)) {
                        val centerY = size.height / 2f
                        val fraction = sliderState.value.coerceIn(0f, 1f)
                        drawLine(
                            color = Color.Black,
                            start = Offset(0f, centerY),
                            end = Offset(size.width, centerY),
                            strokeWidth = 1.dp.toPx()
                        )
                        if (fraction > 0f) {
                            drawLine(
                                color = Color.Black,
                                start = Offset(0f, centerY),
                                end = Offset(size.width * fraction, centerY),
                                strokeWidth = 5.dp.toPx()
                            )
                        }
                        progress.chapterMarkers.forEach { markerPos ->
                            val x = markerPos.coerceIn(0f, 1f) * size.width
                            drawLine(color = Color.White, start = Offset(x, centerY - 5.dp.toPx()), end = Offset(x, centerY + 5.dp.toPx()), strokeWidth = 2.dp.toPx())
                        }
                    }
                }
            )

            if (totalNavigationPositions > 1 || canGoBack) {
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    if (totalNavigationPositions > 1) {
                        IconButton(
                            onClick = onPreviousPosition,
                            enabled = currentNavigationPosition > 1,
                            modifier = Modifier.align(Alignment.CenterStart)
                        ) {
                            Icon(
                                Icons.AutoMirrored.Rounded.ArrowBack,
                                "Previous ${navigationUnit.name.lowercase()}",
                                tint = if (currentNavigationPosition > 1) Color.Black else Color.Gray
                            )
                        }
                    }
                    if (canGoBack) {
                        IconButton(onClick = onGoBack) {
                            Icon(
                                Icons.Default.History,
                                "Return to previous position",
                                tint = Color.Black
                            )
                        }
                    }
                    if (totalNavigationPositions > 1) {
                        IconButton(
                            onClick = onNextPosition,
                            enabled = currentNavigationPosition < totalNavigationPositions,
                            modifier = Modifier.align(Alignment.CenterEnd)
                        ) {
                            Icon(
                                Icons.AutoMirrored.Rounded.ArrowForward,
                                "Next ${navigationUnit.name.lowercase()}",
                                tint = if (currentNavigationPosition < totalNavigationPositions) Color.Black else Color.Gray
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReaderMenuIcon(
    icon: ImageVector,
    description: String,
    isCrossedOut: Boolean = false,
    badgeText: String? = null,
    iconSize: Dp = 24.dp,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .sizeIn(minWidth = 44.dp, minHeight = 32.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(imageVector = icon, contentDescription = description, tint = Color.Black, modifier = Modifier.size(iconSize))
            if (isCrossedOut) {
                Canvas(modifier = Modifier.size(iconSize)) {
                    drawLine(color = Color.Black, start = Offset(0f, 0f), end = Offset(size.width, size.height), strokeWidth = 2.dp.toPx())
                }
            }
            if (!badgeText.isNullOrEmpty() && !isCrossedOut) {
                Text(
                    text = badgeText,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 6.dp, y = (-2).dp)
                        .background(Color.Transparent)
                        .padding(horizontal = 1.dp)
                )
            }
        }
    }
}
