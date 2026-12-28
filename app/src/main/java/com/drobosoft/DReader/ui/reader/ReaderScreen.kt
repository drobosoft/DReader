package com.drobosoft.DReader.ui.reader

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.automirrored.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.net.Uri
import android.os.Handler
import android.view.View
import com.drobosoft.DReader.ui.settings.PdfSettingsScreen
import com.drobosoft.DReader.ui.utils.RefreshMode
import com.drobosoft.DReader.ui.settings.AppearanceSettingsScreen
import com.drobosoft.DReader.ui.settings.ControlSettingsScreen
import com.drobosoft.DReader.ui.settings.DisplaySettingsScreen
import com.drobosoft.DReader.ui.settings.TranslationSettingsScreen
import com.drobosoft.DReader.ui.settings.SettingsViewModel
import com.drobosoft.DReader.ui.settings.SettingsSection
import androidx.compose.runtime.withFrameNanos
import java.util.*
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
    @Suppress("UNUSED_PARAMETER")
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
    var activeQuickBar by remember { mutableStateOf(QuickSettingsBarType.NONE) }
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
            when (event) {
                Lifecycle.Event.ON_RESUME ->
                    viewModel.requestRefresh(view, RefreshMode.FAST)
                Lifecycle.Event.ON_STOP -> viewModel.flushReadingPosition()
                else -> Unit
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

    val context = LocalContext.current
    val activity = remember(context) {
        var ctx = context
        while (ctx is android.content.ContextWrapper) {
            if (ctx is android.app.Activity) return@remember ctx
            ctx = ctx.baseContext
        }
        null
    }

    LaunchedEffect(settings.keepScreenOn, settings.screenOrientation) {
        activity?.let { act ->
            if (settings.keepScreenOn) {
                act.window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            } else {
                act.window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            }
            act.requestedOrientation = when (settings.screenOrientation.lowercase()) {
                "portrait" -> android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                "landscape" -> android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                else -> android.content.pm.ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            }
        }
    }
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
        } else {
            activeQuickBar = QuickSettingsBarType.NONE
        }
    }

    BackHandler(enabled = isMenuOpen || isPagePickerOpen || isTOCVisible || settingsSection != null || activeFootnote != null || isTermExplanationOpen || activeQuickBar != QuickSettingsBarType.NONE) {
        if (activeFootnote != null) {
            viewModel.closeFootnote()
        } else if (isTermExplanationOpen) {
            viewModel.closeTermExplanation()
        } else if (activeQuickBar != QuickSettingsBarType.NONE) {
            activeQuickBar = QuickSettingsBarType.NONE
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

    val closeReaderMenu = {
        activeQuickBar = QuickSettingsBarType.NONE
        viewModel.closeMenu()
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
                            onSwipePrevious = {
                                if (settings.oneHandedTapMode) {
                                    viewModel.onNextPage()
                                } else {
                                    viewModel.onPrevPage()
                                }
                            },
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
                        settings = settings,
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
                            onSwipePrevious = {
                                if (settings.oneHandedTapMode) {
                                    viewModel.onNextPage()
                                } else {
                                    viewModel.onPrevPage()
                                }
                            },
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
                        settings = settings,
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
            when (val s = state) {
                is ReaderState.Success -> {
                    ReaderMenu(
                        onClose = closeReaderMenu,
                        onOpenTOC = { viewModel.openTOC() },
                        availableSettingsSections = SettingsSection.EpubSections,
                        onOpenSettingsSection = viewModel::openSettingsSection,
                        settings = settings,
                        showTranslations = settings.showTranslations,
                        manualTranslation = settings.manualTranslation,
                        activeQuickBar = activeQuickBar,
                        onActiveQuickBarChange = { activeQuickBar = it },
                        onUpdateSettings = viewModel::updateSettings,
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
                        onGoBack = viewModel::goBackToPreviousPosition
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
                    ReaderMenu(
                        onClose = closeReaderMenu,
                        onOpenTOC = { viewModel.openTOC() },
                        availableSettingsSections = SettingsSection.PdfSections,
                        onOpenSettingsSection = viewModel::openSettingsSection,
                        settings = settings,
                        showTranslations = settings.showTranslations,
                        manualTranslation = settings.manualTranslation,
                        activeQuickBar = activeQuickBar,
                        onActiveQuickBarChange = { activeQuickBar = it },
                        onUpdateSettings = viewModel::updateSettings,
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
                        onGoBack = viewModel::goBackToPreviousPosition
                    )
                }
                else -> {
                    val defaultProgress = BookProgress(1, 1, 0.0, emptyList(), emptyList(), 1, 1)
                    ReaderMenu(
                        onClose = closeReaderMenu,
                        onOpenTOC = { viewModel.openTOC() },
                        availableSettingsSections = SettingsSection.EpubSections,
                        onOpenSettingsSection = viewModel::openSettingsSection,
                        settings = settings,
                        showTranslations = settings.showTranslations,
                        manualTranslation = settings.manualTranslation,
                        activeQuickBar = activeQuickBar,
                        onActiveQuickBarChange = { activeQuickBar = it },
                        onUpdateSettings = viewModel::updateSettings,
                        currentNavigationPosition = 1,
                        totalNavigationPositions = 1,
                        navigationUnit = ReaderPositionUnit.Chapter,
                        progress = defaultProgress,
                        onPreviousPosition = {},
                        onNextPosition = {},
                        onSeekFraction = {},
                        isPositionPending = false,
                        canGoBack = false,
                        onGoBack = {}
                    )
                }
            }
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
        


        when (settingsSection) {
            SettingsSection.Appearance -> AppearanceSettingsScreen(
                viewModel = settingsViewModel,
                onBack = viewModel::closeSettings,
                onNavigateSection = viewModel::openSettingsSection,
                listState = settingsListState,
                availableSections = if (state is ReaderState.PdfSuccess) SettingsSection.PdfSections else SettingsSection.EpubSections
            )
            SettingsSection.Display -> DisplaySettingsScreen(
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

        val selectedText by viewModel.selectedText.collectAsState()
        val canGoBackInTermExplanation by viewModel.canGoBackInTermExplanation.collectAsState()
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
                canGoBack = canGoBackInTermExplanation,
                onGoBack = viewModel::goBackInTermExplanation,
                onLookupRelatedTerm = viewModel::lookupRelatedTerm,
                onRetry = viewModel::retryTermExplanation,
                onClose = { viewModel.closeTermExplanation() }
            )
        }

        val fullscreenImageUri by viewModel.fullscreenImageUri.collectAsState()
        fullscreenImageUri?.let { imageUrl ->
            val successState = state as? ReaderState.Success
            if (successState != null) {
                FullscreenImageViewer(
                    imageUrl = imageUrl,
                    baseUrl = successState.currentChapter.baseUrl,
                    onClose = { viewModel.closeImageViewer() },
                    book = successState.book,
                )
            }
        }

        activeFootnote?.let { footnote ->
            FootnotePopup(footnote = footnote, onClose = viewModel::closeFootnote)
        }
    }
}
