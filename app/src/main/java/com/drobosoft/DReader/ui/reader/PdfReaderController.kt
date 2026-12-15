package com.drobosoft.DReader.ui.reader

import android.net.Uri
import android.util.Log
import com.drobosoft.DReader.data.OnyxMetadataSync
import com.drobosoft.DReader.data.ReaderRepository
import com.drobosoft.DReader.data.UserPreferencesRepository
import com.drobosoft.DReader.data.UserSettings
import com.drobosoft.DReader.reader.pdf.PdfBook
import com.drobosoft.DReader.reader.pdf.PdfEngine
import com.drobosoft.DReader.reader.pdf.PdfSettings
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.File

internal class PdfReaderController(
    private val scope: CoroutineScope,
    private val readerRepository: ReaderRepository,
    private val userPrefs: UserPreferencesRepository,
    private val onyxMetadataSync: OnyxMetadataSync,
    private val currentState: () -> ReaderState,
    private val updateState: (ReaderState) -> Unit,
    private val isActiveSession: (openGeneration: Long, uriString: String) -> Boolean,
    private val onBookmarksLoaded: (List<Bookmark>) -> Unit,
) {
    private data class PdfRenderKey(
        val uri: String,
        val pageIndex: Int,
        val width: Int,
        val height: Int,
        val settings: PdfSettings,
    )

    @Volatile private var currentPdfEngine: PdfEngine? = null
    private var pdfRenderJob: Job? = null
    private var pdfSettingsUpdateJob: Job? = null
    @Volatile private var pdfRenderGeneration = 0L
    private var pdfTargetWidth = 1000
    private var pdfTargetHeight = 1400
    private var lastPdfRenderKey: PdfRenderKey? = null

    fun resetAndDetach(): Pair<PdfEngine?, Job?> {
        val previousEngine = currentPdfEngine
        val previousRenderJob = pdfRenderJob
        previousRenderJob?.cancel()
        pdfRenderJob = null
        pdfSettingsUpdateJob?.cancel()
        currentPdfEngine = null
        pdfRenderGeneration++
        lastPdfRenderKey = null
        pdfTargetWidth = 1000
        pdfTargetHeight = 1400
        return previousEngine to previousRenderJob
    }

    fun openPdfBook(
        uri: Uri,
        uriString: String,
        openGeneration: Long,
        globalSettings: UserSettings,
        previousEngine: PdfEngine?,
        previousRenderJob: Job?,
    ) {
        scope.launch(Dispatchers.IO) {
            var openedEngine: PdfEngine? = null
            try {
                previousRenderJob?.join()
                previousEngine?.close()
                if (!isActiveSession(openGeneration, uriString)) return@launch

                val engine = PdfEngine.open(readerRepository.context, uri)
                openedEngine = engine
                if (!isActiveSession(openGeneration, uriString)) return@launch

                val pdfOutline = engine.readOutline()
                val (storagePath, fileName) =
                    readerRepository.resolveBookPathAndFileName(null, uriString)
                val savedTitle = userPrefs.getBookTitleOverride(uriString).first()
                if (!isActiveSession(openGeneration, uriString)) return@launch

                val pdfBook = PdfBook(uriString, savedTitle ?: fileName, engine.pageCount)
                val savedPdfSettings = userPrefs.getPdfSettings(uriString).first()
                if (!isActiveSession(openGeneration, uriString)) return@launch

                val pdfSettings = savedPdfSettings ?: PdfSettings(
                    autoCrop = globalSettings.pdfAutoCrop,
                    manualCropTopPct = globalSettings.pdfCropTopPct,
                    manualCropBottomPct = globalSettings.pdfCropBottomPct,
                    manualCropLeftPct = globalSettings.pdfCropLeftPct,
                    manualCropRightPct = globalSettings.pdfCropRightPct,
                )

                val persistentUriString =
                    if (uriString.startsWith("content://") &&
                        storagePath.isNotBlank() &&
                        File(storagePath).isFile
                    ) Uri.fromFile(File(storagePath)).toString() else uriString
                if (!isActiveSession(openGeneration, uriString)) return@launch

                userPrefs.saveLastBookUri(persistentUriString)
                val savedPos = userPrefs.getReadingPosition(uriString).first()
                if (!isActiveSession(openGeneration, uriString)) return@launch

                val savedPage =
                    (savedPos?.chapterIndex ?: userPrefs.getLastChapter(uriString).first() ?: 0) + 1
                val currentPage = savedPage.coerceIn(1, engine.pageCount)
                val savedBookmarks = userPrefs.getBookmarks(uriString).first()?.let { json ->
                    val array = JSONArray(json)
                    List(array.length()) { index ->
                        Bookmark.fromJSON(array.getJSONObject(index))
                    }
                }.orEmpty()

                val accepted = withContext(Dispatchers.Main.immediate) {
                    if (!isActiveSession(openGeneration, uriString)) false
                    else {
                        currentPdfEngine = engine
                        onBookmarksLoaded(savedBookmarks)
                        updateState(
                            ReaderState.PdfSuccess(
                                pdfBook = pdfBook,
                                currentPage = currentPage,
                                totalPages = engine.pageCount,
                                pdfSettings = pdfSettings,
                                outline = pdfOutline,
                                currentBitmap = null,
                            )
                        )
                        true
                    }
                }
                if (!accepted) return@launch
                openedEngine = null

                if (!isActiveSession(openGeneration, uriString)) return@launch
                onyxMetadataSync.sync(
                    bookPath = storagePath.ifBlank { uriString },
                    currentPage = currentPage,
                    totalPages = engine.pageCount,
                    fileName = fileName,
                    bookTitle = pdfBook.title,
                )
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                if (isActiveSession(openGeneration, uriString)) {
                    Log.e("ReaderLifecycle", "Failed to open PDF: ${e.message}", e)
                    withContext(Dispatchers.Main.immediate) {
                        if (isActiveSession(openGeneration, uriString)) {
                            updateState(ReaderState.Error("Failed to open PDF: ${e.message}"))
                        }
                    }
                }
            } finally {
                openedEngine?.close()
            }
        }
    }

    fun renderPdfPage(width: Int, height: Int) {
        val state = currentState() as? ReaderState.PdfSuccess ?: return
        if (width <= 0 || height <= 0) return
        pdfTargetWidth = width
        pdfTargetHeight = height
        if (pdfSettingsUpdateJob?.isActive == true) return
        val key = PdfRenderKey(
            state.pdfBook.uriString,
            state.currentPage - 1,
            width,
            height,
            state.pdfSettings,
        )
        if (lastPdfRenderKey == key && (state.currentBitmap != null || state.isRendering)) return
        requestPdfRender(state.currentPage, width, height, state.pdfSettings)
    }

    fun onPdfPageSelected(pageIndex: Int) {
        val state = currentState() as? ReaderState.PdfSuccess ?: return
        val targetPage = pageIndex.coerceIn(1, state.totalPages)
        if (targetPage == state.currentPage && state.currentBitmap != null) return
        requestPdfRender(
            targetPage,
            pdfTargetWidth,
            pdfTargetHeight,
            state.pdfSettings,
        )
    }

    fun updatePdfSettings(update: (PdfSettings) -> PdfSettings) {
        val state = currentState() as? ReaderState.PdfSuccess ?: return
        val newSettings = update(state.pdfSettings)
        if (newSettings == state.pdfSettings) return
        updateState(state.copy(pdfSettings = newSettings, isRendering = true, renderError = null))
        pdfSettingsUpdateJob?.cancel()
        pdfSettingsUpdateJob = scope.launch {
            delay(250)
            val current = currentState() as? ReaderState.PdfSuccess ?: return@launch
            if (current.pdfBook.uriString != state.pdfBook.uriString ||
                current.pdfSettings != newSettings
            ) return@launch
            userPrefs.savePdfSettings(current.pdfBook.uriString, newSettings)
            requestPdfRender(
                current.currentPage,
                pdfTargetWidth,
                pdfTargetHeight,
                newSettings,
            )
        }
    }

    fun resetPdfSettingsToGlobal(global: UserSettings) {
        if (currentState() !is ReaderState.PdfSuccess) return
        val defaultSettings = PdfSettings(
            autoCrop = global.pdfAutoCrop,
            manualCropTopPct = global.pdfCropTopPct,
            manualCropBottomPct = global.pdfCropBottomPct,
            manualCropLeftPct = global.pdfCropLeftPct,
            manualCropRightPct = global.pdfCropRightPct,
        )
        updatePdfSettings { defaultSettings }
    }

    private fun requestPdfRender(
        targetPage: Int,
        width: Int,
        height: Int,
        pdfSettings: PdfSettings,
    ) {
        val current = currentState() as? ReaderState.PdfSuccess ?: return
        val engine = currentPdfEngine ?: return
        val safePage = targetPage.coerceIn(1, current.totalPages)
        val key = PdfRenderKey(
            current.pdfBook.uriString,
            safePage - 1,
            width,
            height,
            pdfSettings,
        )
        if (lastPdfRenderKey == key &&
            (current.currentBitmap != null || current.isRendering)
        ) return

        val renderId = ++pdfRenderGeneration
        pdfRenderJob?.cancel()
        lastPdfRenderKey = key
        updateState(
            current.copy(
                currentPage = safePage,
                pdfSettings = pdfSettings,
                currentBitmap = if (safePage == current.currentPage) current.currentBitmap else null,
                internalLinks =
                    if (safePage == current.currentPage && current.currentBitmap != null) {
                        current.internalLinks
                    } else emptyList(),
                isRendering = true,
                renderError = null,
            )
        )

        pdfRenderJob = scope.launch(Dispatchers.IO) {
            val renderedPage =
                engine.renderPage(safePage - 1, width, height, pdfSettings)
            val bitmap = renderedPage?.bitmap
            var bitmapTransferredToState = false
            try {
                val activePdfState = withContext(Dispatchers.Main.immediate) {
                    val activeState =
                        currentState() as? ReaderState.PdfSuccess ?: return@withContext null
                    if (renderId != pdfRenderGeneration ||
                        currentPdfEngine !== engine ||
                        activeState.pdfBook.uriString != key.uri
                    ) return@withContext null

                    if (bitmap == null) {
                        updateState(
                            activeState.copy(
                                isRendering = false,
                                renderError = "Failed to render PDF page $safePage",
                            )
                        )
                    } else {
                        updateState(
                            activeState.copy(
                                currentPage = safePage,
                                currentBitmap = bitmap,
                                internalLinks = renderedPage.internalLinks,
                                isRendering = false,
                                renderError = null,
                            )
                        )
                        bitmapTransferredToState = true
                    }
                    activeState
                }
                if (activePdfState == null || bitmap == null) return@launch
                userPrefs.saveReadingPosition(key.uri, safePage - 1, 0)

                if (renderId != pdfRenderGeneration) return@launch
                val (storagePath, fileName) =
                    readerRepository.resolveBookPathAndFileName(null, key.uri)
                if (renderId != pdfRenderGeneration) return@launch
                onyxMetadataSync.sync(
                    bookPath = storagePath.ifBlank { key.uri },
                    currentPage = safePage,
                    totalPages = activePdfState.totalPages,
                    fileName = fileName,
                    bookTitle = activePdfState.pdfBook.title,
                )
            } finally {
                if (!bitmapTransferredToState) bitmap?.recycle()
            }
        }
    }

    fun close() {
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
}
