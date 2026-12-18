package com.drobosoft.DReader.ui.reader

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.util.Log
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.drobosoft.DReader.data.UserSettings
import com.drobosoft.DReader.reader.epub.ChapterPageInfo
import com.drobosoft.DReader.reader.epub.EpubBook
import com.drobosoft.DReader.reader.epub.EpubEngine
import com.drobosoft.DReader.reader.epub.EpubTarget
import com.drobosoft.DReader.reader.epub.RenderedChapter
import com.drobosoft.DReader.reader.epub.VirtualEpubHost
import com.drobosoft.DReader.reader.epub.VirtualReaderCssPath
import com.drobosoft.DReader.reader.epub.VirtualSelectionJsPath
import com.drobosoft.DReader.ui.utils.EInkManager
import com.drobosoft.DReader.ui.utils.readerLifecycleDebug
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch
import org.json.JSONTokener
import org.jsoup.Jsoup
import java.io.ByteArrayInputStream
import java.nio.charset.StandardCharsets
import kotlin.math.abs

@SuppressLint("SetJavaScriptEnabled")
@Composable
internal fun EpubWebView(
    chapter: RenderedChapter,
    userSettings: UserSettings,
    initialScrollFraction: Float,
    initialParagraphIndex: Int? = null,
    initialParagraphPageOffset: Int = 0,
    initialParagraphProgress: Float? = null,
    positionRequestId: Long = 0L,
    modifier: Modifier = Modifier,
    book: EpubBook? = null,
    requestPage: Int? = null,
    pageRequestId: Long = 0L,
    keepTranslationParagraphsTogether: Boolean = true,
    useEdgeZones: Boolean = true,
    edgeZoneWidth: Float = 0.15f,
    longPressDuration: Long = 500L,
    onPageInfoChanged: (ChapterPageInfo, Boolean, Long?) -> Unit,
    onReadingAnchorChanged: (Int, Int, Int, Float?) -> Unit = { _, _, _, _ -> },
    onReaderTap: () -> Unit,
    onSwipePrevious: () -> Unit,
    onSwipeNext: () -> Unit,
    onChapterSelected: (Int) -> Unit = {},
    onTargetSelected: (EpubTarget) -> Unit = {},
    onOpenImageViewer: (String) -> Unit = {},
    onShowFootnote: (String, String) -> Unit = { _, _ -> },
    onVisibleParagraphsScan: (VisibleParagraphScan, WebView, String) -> Unit = { _, _, _ -> },
    onTextSelected: (String) -> Unit = {},
    onRetryTranslation: (String) -> Unit = {},
    manualTranslation: Boolean = false,
    onManualTranslateParagraph: (String, String, WebView) -> Unit = { _, _, _ -> },
    clearTranslationsSignal: SharedFlow<Unit>? = null,
    rescanSignal: SharedFlow<Unit>? = null,
    resetParagraphSignal: SharedFlow<String>? = null,
) {
    val latestOnPageInfoChanged by rememberUpdatedState(onPageInfoChanged)
    val latestOnReadingAnchorChanged by rememberUpdatedState(onReadingAnchorChanged)
    val latestOnReaderTap by rememberUpdatedState(onReaderTap)
    val latestOnSwipePrevious by rememberUpdatedState(onSwipePrevious)
    val latestOnSwipeNext by rememberUpdatedState(onSwipeNext)
    val latestOnChapterSelected by rememberUpdatedState(onChapterSelected)
    val latestOnTargetSelected by rememberUpdatedState(onTargetSelected)
    val latestOnVisibleParagraphsScan by rememberUpdatedState(onVisibleParagraphsScan)
    val latestOnOpenImageViewer by rememberUpdatedState(onOpenImageViewer)
    val latestOnShowFootnote by rememberUpdatedState(onShowFootnote)
    val latestBook by rememberUpdatedState(book)
    val latestUserSettings by rememberUpdatedState(userSettings)
    val latestOnTextSelected by rememberUpdatedState(onTextSelected)
    val latestOnRetryTranslation by rememberUpdatedState(onRetryTranslation)
    val latestManualTranslation by rememberUpdatedState(manualTranslation)
    val latestOnManualTranslateParagraph by rememberUpdatedState(onManualTranslateParagraph)
    val latestUseEdgeZones by rememberUpdatedState(useEdgeZones)
    val latestEdgeZoneWidth by rememberUpdatedState(edgeZoneWidth)
    val latestLongPressDuration by rememberUpdatedState(longPressDuration)

    val latestInitialScrollFraction by rememberUpdatedState(initialScrollFraction)
    val latestInitialParagraphIndex by rememberUpdatedState(initialParagraphIndex)
    val latestInitialParagraphPageOffset by rememberUpdatedState(initialParagraphPageOffset)
    val latestInitialParagraphProgress by rememberUpdatedState(initialParagraphProgress)
    val latestPositionRequestId by rememberUpdatedState(positionRequestId)
    val latestChapter by rememberUpdatedState(chapter)
    val latestRequestPage by rememberUpdatedState(requestPage)
    val latestPageRequestId by rememberUpdatedState(pageRequestId)
    val latestKeepTranslationParagraphsTogether by rememberUpdatedState(keepTranslationParagraphsTogether)
    val lifecycleOwner = LocalLifecycleOwner.current
    val context = LocalContext.current

    val chapterSignature = "${chapter.chapterIndex}:${chapter.segmentIndex}:${chapter.baseUrl}#${chapter.html.hashCode()}"
    val latestChapterSignature by rememberUpdatedState(chapterSignature)
    val readerCss = remember(userSettings, chapter.fixedLayout, context) {
        EpubEngine.buildReaderCss(userSettings, chapter.fixedLayout, context)
    }

    val initialRestoreCompleted = remember { mutableStateOf(false) }
    val webViewState = remember { mutableStateOf<WebView?>(null) }
    val lastHandledPageRequestId = remember { mutableStateOf<Long?>(null) }
    val lastHandledPositionRequestId = remember { mutableStateOf<Long?>(null) }
    val appearanceUpdateGeneration = remember(chapterSignature) { mutableIntStateOf(0) }

    fun scanVisibleParagraphs(webView: WebView) {
        webView.evaluateJavascript("(function() { if(window.dreaderSelection && window.dreaderSelection.getVisibleParagraphs) { return window.dreaderSelection.getVisibleParagraphs(); } else { return 'no-bridge'; } })()") { rawScan ->
            if (rawScan == null || rawScan == "\"no-bridge\"" || rawScan == "no-bridge" || rawScan == "null" || rawScan == "undefined") return@evaluateJavascript
            val scan = TranslationBridgeContract.parseVisibleParagraphs(rawScan) ?: return@evaluateJavascript
            webView.evaluateJavascript(TranslationBridgeContract.documentEpochScript()) { rawEpoch ->
                val epoch = TranslationBridgeContract.parseDocumentEpoch(rawEpoch ?: "") ?: ""
                latestOnVisibleParagraphsScan(scan, webView, epoch)
            }
        }
    }

    fun updatePageInfo(
        webView: WebView,
        persistAnchor: Boolean = true,
        fromReflow: Boolean = false,
        completedPageRequestId: Long? = null,
        onSnapshot: ((ReaderSnapshot) -> Unit)? = null,
    ) {
        if (webView.width == 0) return
        val snapshotChapterSignature = webView.tag as? String ?: return
        val snapshotPositionRequestId = latestPositionRequestId
        val snapshotRequestedPage = latestRequestPage
        val snapshotPageRequestId = latestPageRequestId
        webView.evaluateJavascript(TranslationBridgeContract.readerSnapshotScript()) { result ->
            if (webView.tag != snapshotChapterSignature || latestChapterSignature != snapshotChapterSignature) return@evaluateJavascript
            if (completedPageRequestId == null && latestPageRequestId != snapshotPageRequestId) {
                return@evaluateJavascript
            }
            if (!fromReflow && latestPositionRequestId != snapshotPositionRequestId) {
                return@evaluateJavascript
            }
            if (!fromReflow && completedPageRequestId == null &&
                (latestRequestPage != snapshotRequestedPage || latestPageRequestId != snapshotPageRequestId)
            ) {
                return@evaluateJavascript
            }
            val snapshot = result?.let(TranslationBridgeContract::parseReaderSnapshot) ?: return@evaluateJavascript
            readerLifecycleDebug { "WV Info: ${snapshot.pageInfo.currentPage}/${snapshot.pageInfo.totalPages} reflow=$fromReflow" }
            latestOnPageInfoChanged(snapshot.pageInfo, fromReflow, completedPageRequestId)
            if (persistAnchor) {
                snapshot.readingAnchor?.let { anchor ->
                    latestOnReadingAnchorChanged(
                        latestChapter.segmentIndex,
                        anchor.paragraphIndex,
                        anchor.pageOffset,
                        anchor.paragraphProgress,
                    )
                }
            }
            onSnapshot?.invoke(snapshot)
        }
    }

    DisposableEffect(lifecycleOwner) {
        var paused = false
        var pauseSnapshotGeneration = 0
        var pausedChapterSignature: String? = null
        var pausedSnapshot: ReaderSnapshot? = null
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) {
                paused = true
                val generation = ++pauseSnapshotGeneration
                webViewState.value?.let { webView ->
                    pausedChapterSignature = webView.tag as? String
                    updatePageInfo(webView) { snapshot ->
                        if (paused && generation == pauseSnapshotGeneration) {
                            pausedSnapshot = snapshot
                        }
                    }
                }
            } else if (event == Lifecycle.Event.ON_RESUME) {
                paused = false
                webViewState.value?.let { webView ->
                    val snapshot = pausedSnapshot
                    if (snapshot != null && webView.tag == pausedChapterSignature &&
                        webView.tag == latestChapterSignature
                    ) {
                        val anchor = snapshot.readingAnchor
                        if (anchor != null) {
                            val progress = anchor.paragraphProgress?.toString() ?: "null"
                            webView.evaluateJavascript(
                                "window.dreaderSelection && window.dreaderSelection.restoreReadingAnchor(${anchor.paragraphIndex}, ${anchor.pageOffset}, $progress)",
                            ) {
                                updatePageInfo(webView, persistAnchor = false)
                            }
                        } else {
                            val fraction = if (snapshot.pageInfo.totalPages <= 1) 0f else {
                                (snapshot.pageInfo.currentPage - 1).toFloat() /
                                    (snapshot.pageInfo.totalPages - 1).toFloat()
                            }
                            restoreWebViewPagingScroll(webView, fraction) {
                                updatePageInfo(webView, persistAnchor = false)
                            }
                        }
                    } else {
                        updatePageInfo(webView, persistAnchor = false)
                    }
                    pausedSnapshot = null
                    pausedChapterSignature = null
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(
        readerCss,
        keepTranslationParagraphsTogether,
        initialRestoreCompleted.value,
        webViewState.value,
        requestPage,
        pageRequestId,
    ) {
        val webView = webViewState.value
        if (!initialRestoreCompleted.value || webView == null || requestPage != null) return@LaunchedEffect
        val snapshotChapterSignature = webView.tag as? String ?: return@LaunchedEffect
        val snapshotPageRequestId = latestPageRequestId
        val generation = ++appearanceUpdateGeneration.intValue

        webView.evaluateJavascript(TranslationBridgeContract.readerSnapshotScript()) { rawSnapshot ->
            if (generation != appearanceUpdateGeneration.intValue ||
                webView.tag != snapshotChapterSignature ||
                latestChapterSignature != snapshotChapterSignature ||
                latestPageRequestId != snapshotPageRequestId
            ) {
                return@evaluateJavascript
            }
            val snapshot = rawSnapshot?.let(TranslationBridgeContract::parseReaderSnapshot)
            val script = TranslationBridgeContract.updateReaderAppearanceScript(
                css = readerCss,
                snapshot = snapshot,
                keepTranslationTogether = keepTranslationParagraphsTogether,
            )
            webView.evaluateJavascript(script) { result ->
                if (generation != appearanceUpdateGeneration.intValue ||
                    webView.tag != snapshotChapterSignature ||
                    latestChapterSignature != snapshotChapterSignature
                ) {
                    return@evaluateJavascript
                }
                if (result?.trim() != "true") {
                    Log.w("EpubWebView", "Reader appearance update did not complete.")
                    return@evaluateJavascript
                }
                updatePageInfo(webView, persistAnchor = false, fromReflow = true)
            }
        }
    }

    fun executeRequestedPage(webView: WebView) {
        val page = latestRequestPage ?: return
        val requestId = latestPageRequestId
        if (requestId == lastHandledPageRequestId.value) return
        lastHandledPageRequestId.value = requestId

        webView.post {
            if (latestRequestPage != page || latestPageRequestId != requestId) return@post
            readerLifecycleDebug { "WV EXEC PAGE REQUEST: page=$page requestId=$requestId" }
            webView.evaluateJavascript("if(typeof dreaderGoToPage === 'function') dreaderGoToPage($page);") {
                updatePageInfo(webView, completedPageRequestId = requestId)
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            webViewState.value?.let { wv ->
                try {
                    wv.stopLoading()
                    wv.loadUrl("about:blank")
                    wv.clearHistory()
                    wv.removeAllViews()
                    wv.destroy()
                } catch (_: Exception) {}
            }
        }
    }

    LaunchedEffect(clearTranslationsSignal, rescanSignal, resetParagraphSignal) {
        launch {
            clearTranslationsSignal?.collect {
                webViewState.value?.let { webView ->
                    webView.evaluateJavascript(TranslationBridgeContract.clearTranslationsScript()) {
                        updatePageInfo(webView, fromReflow = true)
                    }
                }
            }
        }
        launch {
            resetParagraphSignal?.collect { domId ->
                webViewState.value?.evaluateJavascript(TranslationBridgeContract.resetParagraphStatusScript(domId), null)
            }
        }
        launch {
            rescanSignal?.collect {
                webViewState.value?.let {
                    scanVisibleParagraphs(it)
                }
            }
        }
    }

    fun scrollToAnchor(webView: WebView, anchor: String) {
        if (anchor.isBlank()) return
        webView.evaluateJavascript(TranslationBridgeContract.scrollToAnchorScript(anchor)) {
            updatePageInfo(webView)
            scanVisibleParagraphs(webView)
        }
    }

    fun isLikelyFootnoteAnchor(anchor: String): Boolean {
        val lower = anchor.lowercase()
        return lower.contains("fn") ||
            lower.contains("note") ||
            lower.contains("footnote") ||
            lower.contains("endnote") ||
            lower.contains("ref") ||
            lower.contains("ann") ||
            lower.matches(Regex("n\\d+"))
    }

    fun tryExtractAndShowFootnote(view: WebView, targetArchivePath: String?, anchor: String): Boolean {
        val currentArchivePath = latestChapter.archivePath
        val isSameFile = targetArchivePath == null || targetArchivePath.equals(currentArchivePath, ignoreCase = true)
        if (isSameFile) {
            val escaped = anchor.replace("\\", "\\\\").replace("'", "\\'")
            val js = """
                (function() {
                    var el = document.getElementById('$escaped') || document.querySelector('[name="$escaped"]');
                    return el ? (el.innerText || el.textContent || '') : null;
                })();
            """.trimIndent()
            view.evaluateJavascript(js) { rawText ->
                if (rawText != null && rawText != "null" && rawText != "\"\"" && rawText.length > 2) {
                    val cleanText = runCatching {
                        val tok = JSONTokener(rawText).nextValue()
                        if (tok is String) tok else rawText
                    }.getOrDefault(rawText).toString().trim()
                    if (cleanText.isNotBlank() && cleanText.length <= 2000) {
                        latestOnShowFootnote("Footnote", cleanText)
                    }
                }
            }
            return true
        }

        val archive = latestBook?.archive ?: return false
        val archivePath = targetArchivePath ?: return false
        val html = runCatching { archive.readEntryText(archivePath) }.getOrNull() ?: return false
        val doc = Jsoup.parse(html)
        val el = doc.getElementById(anchor)
            ?: doc.select("[name=$anchor]").first()
            ?: doc.select("#$anchor").first()
            ?: doc.select("[id*=$anchor]").first()
        val text = el?.text()?.trim().orEmpty()
        if (text.isNotBlank() && text.length <= 2000) {
            latestOnShowFootnote("Footnote", text)
            return true
        }
        return false
    }

    fun handleLinkClick(view: WebView, url: String): Boolean {
        if (url.isBlank() || url.startsWith("javascript:", ignoreCase = true)) return true
        readerLifecycleDebug { "LINK CLICKED: $url" }

        val uri = runCatching { Uri.parse(url) }.getOrNull() ?: return true
        val isVirtualEpubUrl = uri.scheme.equals("https", ignoreCase = true) &&
            uri.host.equals(VirtualEpubHost, ignoreCase = true)
        if (!isVirtualEpubUrl && uri.scheme?.lowercase() in setOf("http", "https", "mailto", "tel")) {
            runCatching {
                view.context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            }
            return true
        }

        val rawPath = uri.encodedPath?.removePrefix("/").orEmpty()
        val decodedPath = Uri.decode(rawPath)
        val anchor = uri.fragment?.ifBlank { null }

        val currentArchivePath = latestChapter.archivePath
        val resolvedTarget = if (decodedPath.isBlank()) {
            EpubTarget(currentArchivePath, anchor)
        } else {
            runCatching {
                latestBook?.archive?.resolveTarget(
                    currentArchivePath,
                    "/$decodedPath" + (anchor?.let { "#$it" } ?: ""),
                )
            }.getOrNull()
                ?: EpubTarget(decodedPath, anchor)
        }

        if (!anchor.isNullOrBlank() && isLikelyFootnoteAnchor(anchor)) {
            val isFootnote = tryExtractAndShowFootnote(view, resolvedTarget.entryPath, anchor)
            if (isFootnote) return true
        }

        if (resolvedTarget.entryPath != null &&
            resolvedTarget.entryPath.equals(currentArchivePath, ignoreCase = true) &&
            latestChapter.startFragment == null && latestChapter.endFragment == null
        ) {
            if (!anchor.isNullOrBlank()) scrollToAnchor(view, anchor)
            return true
        }

        latestOnTargetSelected(resolvedTarget)
        return true
    }

    val density = LocalDensity.current.density

    val webViewBgColor = remember(userSettings.readingTheme) {
        when (if (EInkManager.isEInkDevice()) "light" else userSettings.readingTheme.lowercase()) {
            "sepia" -> AndroidColor.parseColor("#F4ECD8")
            "dark" -> AndroidColor.parseColor("#121212")
            else -> AndroidColor.WHITE
        }
    }

    AndroidView(
        factory = { context ->
            val selectionJsBytes = context.assets.open(VirtualSelectionJsPath.removePrefix("__dreader_")).use { it.readBytes() }
            WebView(context).apply {
                webViewState.value = this
                setBackgroundColor(webViewBgColor)

                addJavascriptInterface(object {
                    @JavascriptInterface
                    fun retryTranslation(domId: String) {
                        post { latestOnRetryTranslation(domId) }
                    }

                    @JavascriptInterface
                    fun openImageViewer(imageUrl: String) {
                        post { latestOnOpenImageViewer(imageUrl) }
                    }

                    @JavascriptInterface
                    fun onPaginationUpdated() {
                        post {
                            if (initialRestoreCompleted.value) {
                                updatePageInfo(this@apply, persistAnchor = false, fromReflow = true)
                            }
                        }
                    }

                    @JavascriptInterface
                    fun onInitialLayoutReady(snapshotJson: String) {
                        post {
                            if (tag != latestChapterSignature) return@post
                            val snapshot = TranslationBridgeContract.parseReaderSnapshot(snapshotJson)
                            evaluateJavascript(
                                TranslationBridgeContract.setChapterIdentityScript(
                                    "${latestChapter.title}#${latestChapter.chapterIndex}:${latestChapter.segmentIndex}",
                                ),
                                null,
                            )
                            evaluateJavascript(
                                "window.dreaderSelection && window.dreaderSelection.setKeepTranslationTogether($latestKeepTranslationParagraphsTogether, false)",
                            ) {
                                if (snapshot != null) {
                                    latestOnPageInfoChanged(
                                        snapshot.pageInfo,
                                        false,
                                        latestPageRequestId.takeIf { latestRequestPage != null },
                                    )
                                    snapshot.readingAnchor?.let { anchor ->
                                        latestOnReadingAnchorChanged(
                                            latestChapter.segmentIndex,
                                            anchor.paragraphIndex,
                                            anchor.pageOffset,
                                            anchor.paragraphProgress,
                                        )
                                    }
                                } else {
                                    updatePageInfo(this@apply)
                                }
                                initialRestoreCompleted.value = true
                                visibility = View.VISIBLE
                            }
                        }
                    }
                }, "AndroidBridge")

                settings.javaScriptEnabled = true
                settings.domStorageEnabled = false
                settings.allowFileAccess = false
                settings.allowContentAccess = false
                settings.textZoom = 100
                settings.loadWithOverviewMode = latestChapter.fixedLayout
                settings.useWideViewPort = latestChapter.fixedLayout
                settings.setSupportZoom(false)

                isVerticalScrollBarEnabled = false
                isHorizontalScrollBarEnabled = false
                visibility = View.INVISIBLE

                webViewClient = object : WebViewClient() {
                    override fun shouldInterceptRequest(
                        view: WebView?,
                        request: WebResourceRequest,
                    ): WebResourceResponse? {
                        val url = request.url ?: return emptyResponse(404)
                        if (!url.host.equals(VirtualEpubHost, ignoreCase = true)) {
                            return emptyResponse(403)
                        }
                        val rawPath = url.encodedPath?.removePrefix("/") ?: return emptyResponse(404)
                        val decodedPath = Uri.decode(rawPath)

                        return when (decodedPath) {
                            VirtualReaderCssPath -> {
                                val css = EpubEngine.buildReaderCss(latestUserSettings, latestChapter.fixedLayout, context)
                                WebResourceResponse(
                                    "text/css",
                                    "UTF-8",
                                    200,
                                    "OK",
                                    mapOf("Cache-Control" to "no-store"),
                                    ByteArrayInputStream(css.toByteArray(StandardCharsets.UTF_8)),
                                )
                            }
                            VirtualSelectionJsPath -> {
                                WebResourceResponse(
                                    "application/javascript",
                                    "UTF-8",
                                    200,
                                    "OK",
                                    mapOf("Cache-Control" to "no-store"),
                                    ByteArrayInputStream(selectionJsBytes),
                                )
                            }
                            else -> {
                                val cur = latestChapter
                                if (decodedPath.equals(cur.archivePath, ignoreCase = false)) {
                                    return WebResourceResponse(
                                        "text/html",
                                        "UTF-8",
                                        200,
                                        "OK",
                                        mapOf("Cache-Control" to "no-store"),
                                        ByteArrayInputStream(cur.html.toByteArray(StandardCharsets.UTF_8)),
                                    )
                                }
                                val asset = latestBook?.archive?.readAssetOrNull(decodedPath) ?: return emptyResponse(404)
                                WebResourceResponse(
                                    asset.mediaType,
                                    null,
                                    200,
                                    "OK",
                                    mapOf("Cache-Control" to "no-store"),
                                    ByteArrayInputStream(asset.bytes),
                                )
                            }
                        }
                    }

                    override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                        return handleLinkClick(view, request.url?.toString().orEmpty())
                    }

                    override fun onPageFinished(view: WebView, url: String?) {
                        val sig = view.tag as? String ?: return
                        // Safety fallback if load callback did not fire on malformed document
                        view.postDelayed({
                            if (view.tag == sig && latestChapterSignature == sig && !initialRestoreCompleted.value) {
                                initialRestoreCompleted.value = true
                                view.visibility = View.VISIBLE
                                updatePageInfo(view)
                                scanVisibleParagraphs(view)
                            }
                        }, 1500)
                    }
                }

                setOnTouchListener(object : View.OnTouchListener {
                    private var startX = 0f
                    private var startY = 0f
                    private var startTime = 0L
                    private var isLongPressActive = false
                    private var isImageLongPress = false
                    private var longPressTriggered = false
                    private var isPressDown = false
                    private var isDragCancelledLongPress = false
                    private var pressId = 0
                    private val longPressSlop = 12 * density
                    private val tapSlop = (ViewConfiguration.get(context).scaledTouchSlop.toFloat()).coerceAtLeast(24 * density)
                    private val longPressTimeout: Long
                        get() = latestLongPressDuration.coerceAtLeast(500L)
                    private var lastSelection = ""

                    private val longPressRunnable = Runnable {
                        if (!isDragCancelledLongPress && isPressDown) {
                            longPressTriggered = true
                            val activePressId = pressId
                            performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                            val cssX = startX / density
                            val cssY = startY / density
                            evaluateJavascript("window.dreaderSelection && window.dreaderSelection.getImageAtPoint ? window.dreaderSelection.getImageAtPoint($cssX, $cssY) : null") { rawResult ->
                                if (activePressId != pressId || isDragCancelledLongPress) return@evaluateJavascript
                                val imageUrl = TranslationBridgeContract.parseImageAtPointResult(rawResult ?: "")
                                if (imageUrl != null) {
                                    isImageLongPress = true
                                    latestOnOpenImageViewer(imageUrl)
                                } else if (isPressDown) {
                                    isLongPressActive = true
                                    evaluateSelection(startX, startY, true)
                                }
                            }
                        }
                    }

                    private fun evaluateSelection(x: Float, y: Float, isInitial: Boolean) {
                        val cssX = x / density
                        val cssY = y / density
                        val method = if (isInitial) "selectWordAt" else "expandSelectionTo"
                        evaluateJavascript("if(window.dreaderSelection) window.dreaderSelection.$method($cssX, $cssY);") { result ->
                            lastSelection = result ?: ""
                        }
                    }

                    override fun onTouch(v: View, event: MotionEvent): Boolean {
                        when (event.action) {
                            MotionEvent.ACTION_DOWN -> {
                                startX = event.x
                                startY = event.y
                                startTime = System.currentTimeMillis()
                                isLongPressActive = false
                                isImageLongPress = false
                                longPressTriggered = false
                                isPressDown = true
                                isDragCancelledLongPress = false
                                pressId++
                                lastSelection = ""
                                v.postDelayed(longPressRunnable, longPressTimeout)
                                return true
                            }
                            MotionEvent.ACTION_MOVE -> {
                                val dx = abs(event.x - startX)
                                val dy = abs(event.y - startY)
                                if (!isLongPressActive && (dx > longPressSlop || dy > longPressSlop)) {
                                    isDragCancelledLongPress = true
                                    v.removeCallbacks(longPressRunnable)
                                }
                                if (isLongPressActive) {
                                    evaluateSelection(event.x, event.y, false)
                                }
                                return true
                            }
                            MotionEvent.ACTION_CANCEL -> {
                                v.removeCallbacks(longPressRunnable)
                                isLongPressActive = false
                                isPressDown = false
                                longPressTriggered = false
                                isDragCancelledLongPress = true
                                pressId++
                                return true
                            }
                            MotionEvent.ACTION_UP -> {
                                v.removeCallbacks(longPressRunnable)
                                val duration = System.currentTimeMillis() - startTime
                                val upX = event.x
                                val upY = event.y
                                val deltaX = abs(upX - startX)
                                val deltaY = abs(upY - startY)
                                val viewWidth = v.width
                                isPressDown = false

                                if (isImageLongPress) {
                                    isImageLongPress = false
                                    isLongPressActive = false
                                } else if (isLongPressActive) {
                                    if (lastSelection.isNotBlank() && lastSelection != "null") {
                                        latestOnTextSelected(lastSelection)
                                    }
                                    evaluateJavascript("if(window.dreaderSelection) window.dreaderSelection.clearSelection();", null)
                                    isLongPressActive = false
                                } else if (longPressTriggered || duration >= longPressTimeout) {
                                    // Waiting for long-press hit test callback
                                } else if (deltaX <= tapSlop && deltaY <= tapSlop && duration < longPressTimeout) {
                                    val cssX = startX / density
                                    val cssY = startY / density
                                    evaluateJavascript(TranslationBridgeContract.isInteractiveAtPointScript(cssX, cssY)) { result ->
                                        val cleanResult = result?.trim()?.removeSurrounding("\"")
                                        if (cleanResult == "true") {
                                            v.performClick()
                                            evaluateJavascript("document.elementFromPoint($cssX, $cssY)?.click();", null)
                                        } else {
                                            val edge = if (latestUseEdgeZones) viewWidth * latestEdgeZoneWidth else 0f
                                            if (edge > 0 && upX < edge) {
                                                latestOnSwipePrevious()
                                            } else if (edge > 0 && upX > viewWidth - edge) {
                                                latestOnSwipeNext()
                                            } else {
                                                latestOnReaderTap()
                                            }
                                        }
                                    }
                                } else if ((deltaX > tapSlop || deltaY > tapSlop) && latestManualTranslation) {
                                    val cssX = startX / density
                                    val cssY = startY / density
                                    evaluateJavascript(TranslationBridgeContract.getParagraphAtPointScript(cssX, cssY)) { rawResult ->
                                        val res = TranslationBridgeContract.parseParagraphAtPointResult(rawResult ?: "")
                                        if (res != null) {
                                            latestOnManualTranslateParagraph(res.domId, res.text, this@apply)
                                        }
                                    }
                                }
                                return true
                            }
                        }
                        return false
                    }
                })

                tag = chapterSignature
                lastHandledPageRequestId.value = latestPageRequestId
                lastHandledPositionRequestId.value = latestPositionRequestId
                loadUrl(chapter.baseUrl)
            }
        },
        update = { webView ->
            webViewState.value = webView
            webView.setBackgroundColor(webViewBgColor)
            if (webView.tag != chapterSignature) {
                webView.tag = chapterSignature
                initialRestoreCompleted.value = false
                lastHandledPageRequestId.value = latestPageRequestId
                lastHandledPositionRequestId.value = latestPositionRequestId
                webView.visibility = View.INVISIBLE
                webView.settings.useWideViewPort = chapter.fixedLayout
                webView.settings.loadWithOverviewMode = chapter.fixedLayout
                webView.loadUrl(chapter.baseUrl)
            } else if (positionRequestId != lastHandledPositionRequestId.value &&
                initialRestoreCompleted.value
            ) {
                lastHandledPositionRequestId.value = positionRequestId
                webView.visibility = View.INVISIBLE
                val paragraphIndex = initialParagraphIndex
                if (paragraphIndex != null) {
                    val paragraphProgress = initialParagraphProgress?.toString() ?: "null"
                    webView.evaluateJavascript(
                        "window.dreaderSelection && window.dreaderSelection.restoreReadingAnchor($paragraphIndex, ${initialParagraphPageOffset.coerceAtLeast(0)}, $paragraphProgress)",
                    ) {
                        webView.visibility = View.VISIBLE
                        updatePageInfo(webView)
                        scanVisibleParagraphs(webView)
                    }
                } else {
                    restoreWebViewPagingScroll(webView, initialScrollFraction) {
                        webView.visibility = View.VISIBLE
                        updatePageInfo(webView)
                        scanVisibleParagraphs(webView)
                    }
                }
            } else if (requestPage != null && pageRequestId != lastHandledPageRequestId.value &&
                initialRestoreCompleted.value
            ) {
                executeRequestedPage(webView)
            }
        },
        modifier = modifier.fillMaxSize(),
    )
}

private fun emptyResponse(code: Int): WebResourceResponse =
    WebResourceResponse("text/plain", "UTF-8", code, "Error", emptyMap(), ByteArrayInputStream(ByteArray(0)))
