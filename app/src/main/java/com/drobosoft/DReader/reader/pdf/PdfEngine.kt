package com.drobosoft.DReader.reader.pdf

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Rect
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.Build
import android.os.ParcelFileDescriptor
import android.os.ext.SdkExtensions
import android.provider.DocumentsContract
import android.provider.OpenableColumns
import android.util.Log
import androidx.annotation.RequiresApi
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.Closeable
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.FileNotFoundException
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import kotlin.math.min

class PdfEngine private constructor(
    private val pfd: ParcelFileDescriptor,
    private val pdfRenderer: PdfRenderer,
    private val cachedFile: File
) : Closeable {

    private val mutex = Mutex()
    private val autoCropMargins = mutableMapOf<Int, PdfCropMargins>()
    private var pdfBoxLinkReader: PdfBoxInternalLinkReader? = null

    val pageCount: Int
        get() = pdfRenderer.pageCount

    suspend fun readOutline(): List<PdfOutlineEntry> = withContext(Dispatchers.IO) {
        mutex.withLock {
            try {
                val reader = pdfBoxLinkReader
                    ?: PdfBoxInternalLinkReader(cachedFile).also { pdfBoxLinkReader = it }
                reader.readOutline()
            } catch (failure: Exception) {
                Log.w("PdfEngine", "Could not read PDF outline", failure)
                emptyList()
            }
        }
    }

    suspend fun renderPage(
        pageIndex: Int,
        targetWidth: Int,
        targetHeight: Int,
        pdfSettings: PdfSettings
    ): PdfRenderedPage? = withContext(Dispatchers.IO) {
        if (pageIndex < 0 || pageIndex >= pageCount) return@withContext null
        if (targetWidth <= 0 || targetHeight <= 0) return@withContext null

        mutex.withLock {
            var page: PdfRenderer.Page? = null
            var renderedBitmap: Bitmap? = null
            try {
                page = pdfRenderer.openPage(pageIndex)
                val pdfPageWidth = page.width
                val pdfPageHeight = page.height

                val autoMargins = if (pdfSettings.autoCrop) {
                    autoCropMargins.getOrPut(pageIndex) {
                        calculateAutoCropMarginsInternal(page)
                    }
                } else {
                    PdfCropMargins()
                }
                val cropMargins = combinePdfCropMargins(
                    autoMargins,
                    PdfCropMargins(
                        topPct = pdfSettings.manualCropTopPct,
                        bottomPct = pdfSettings.manualCropBottomPct,
                        leftPct = pdfSettings.manualCropLeftPct,
                        rightPct = pdfSettings.manualCropRightPct
                    )
                )
                val internalLinks = if (supportsInternalGotoLinks()) {
                    getInternalLinksApi35(
                        page = page,
                        pageWidth = pdfPageWidth,
                        pageHeight = pdfPageHeight,
                        cropMargins = cropMargins,
                        rotationDegrees = pdfSettings.rotationDegrees,
                        targetWidth = targetWidth,
                        targetHeight = targetHeight
                    )
                } else {
                    getInternalLinksPdfBox(
                        pageIndex = pageIndex,
                        pageWidth = pdfPageWidth,
                        pageHeight = pdfPageHeight,
                        cropMargins = cropMargins,
                        rotationDegrees = pdfSettings.rotationDegrees,
                        targetWidth = targetWidth,
                        targetHeight = targetHeight
                    )
                }
                val safeTop = cropMargins.topPct
                val safeBottom = cropMargins.bottomPct
                val safeLeft = cropMargins.leftPct
                val safeRight = cropMargins.rightPct

                // Render full page to bitmap at target dimensions
                val outputBitmap = Bitmap.createBitmap(targetWidth, targetHeight, Bitmap.Config.ARGB_8888)
                renderedBitmap = outputBitmap
                outputBitmap.eraseColor(Color.WHITE)

                // Calculate crop rect in PDF coordinates
                val cropLeftPx = (pdfPageWidth * safeLeft).toInt()
                val cropTopPx = (pdfPageHeight * safeTop).toInt()
                val cropRightPx = (pdfPageWidth * (1f - safeRight)).toInt()
                val cropBottomPx = (pdfPageHeight * (1f - safeBottom)).toInt()

                val croppedWidth = (cropRightPx - cropLeftPx).coerceAtLeast(1)
                val croppedHeight = (cropBottomPx - cropTopPx).coerceAtLeast(1)

                val rotation = ((pdfSettings.rotationDegrees % 360) + 360) % 360
                val isQuarterTurn = rotation == 90 || rotation == 270
                val rotatedWidth = if (isQuarterTurn) croppedHeight else croppedWidth
                val rotatedHeight = if (isQuarterTurn) croppedWidth else croppedHeight
                val scale = min(
                    targetWidth.toFloat() / rotatedWidth,
                    targetHeight.toFloat() / rotatedHeight
                )
                val drawWidth = rotatedWidth * scale
                val drawHeight = rotatedHeight * scale
                val dx = (targetWidth - drawWidth) / 2f
                val dy = (targetHeight - drawHeight) / 2f

                fun destination(x: Float, y: Float): Pair<Float, Float> {
                    val localX = x - cropLeftPx
                    val localY = y - cropTopPx
                    val rotated = when (rotation) {
                        90 -> (croppedHeight - localY) to localX
                        180 -> (croppedWidth - localX) to (croppedHeight - localY)
                        270 -> localY to (croppedWidth - localX)
                        else -> localX to localY
                    }
                    return (dx + rotated.first * scale) to (dy + rotated.second * scale)
                }

                val corners = listOf(
                    cropLeftPx.toFloat() to cropTopPx.toFloat(),
                    cropRightPx.toFloat() to cropTopPx.toFloat(),
                    cropRightPx.toFloat() to cropBottomPx.toFloat(),
                    cropLeftPx.toFloat() to cropBottomPx.toFloat()
                )
                val sourcePoints = FloatArray(8)
                val destinationPoints = FloatArray(8)
                corners.forEachIndexed { index, point ->
                    sourcePoints[index * 2] = point.first
                    sourcePoints[index * 2 + 1] = point.second
                    val mapped = destination(point.first, point.second)
                    destinationPoints[index * 2] = mapped.first
                    destinationPoints[index * 2 + 1] = mapped.second
                }
                val transformMatrix = Matrix()
                check(transformMatrix.setPolyToPoly(sourcePoints, 0, destinationPoints, 0, 4)) {
                    "Could not create PDF page transform"
                }

                page.render(outputBitmap, null, transformMatrix, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                PdfRenderedPage(outputBitmap, internalLinks)
            } catch (e: Exception) {
                renderedBitmap?.recycle()
                Log.e("PdfEngine", "Error rendering PDF page $pageIndex", e)
                null
            } finally {
                try { page?.close() } catch (_: Exception) {}
            }
        }
    }

    @RequiresApi(35)
    private fun getInternalLinksApi35(
        page: PdfRenderer.Page,
        pageWidth: Int,
        pageHeight: Int,
        cropMargins: PdfCropMargins,
        rotationDegrees: Int,
        targetWidth: Int,
        targetHeight: Int
    ): List<PdfInternalLink> =
        try {
            page.getGotoLinks().flatMap { link ->
                val targetPageIndex = link.destination.pageNumber
                if (targetPageIndex !in 0 until pageCount) {
                    emptyList()
                } else {
                    link.bounds.mapNotNull { bounds ->
                        transformPdfLinkBounds(
                            bounds = PdfLinkBounds(bounds.left, bounds.top, bounds.right, bounds.bottom),
                            pageWidth = pageWidth,
                            pageHeight = pageHeight,
                            cropMargins = cropMargins,
                            rotationDegrees = rotationDegrees,
                            targetWidth = targetWidth,
                            targetHeight = targetHeight
                        )?.let { PdfInternalLink(it, targetPageIndex) }
                    }
                }
            }
        } catch (failure: Exception) {
            Log.w("PdfEngine", "Could not read internal links for page ${page.index}", failure)
            emptyList()
        }

    private fun supportsInternalGotoLinks(): Boolean =
        Build.VERSION.SDK_INT >= 35 ||
                (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                        SdkExtensions.getExtensionVersion(Build.VERSION_CODES.S) >= 13)

    private fun getInternalLinksPdfBox(
        pageIndex: Int,
        pageWidth: Int,
        pageHeight: Int,
        cropMargins: PdfCropMargins,
        rotationDegrees: Int,
        targetWidth: Int,
        targetHeight: Int
    ): List<PdfInternalLink> =
        try {
            val sourceLinks = pdfBoxLinkReader
                ?: PdfBoxInternalLinkReader(cachedFile).also { pdfBoxLinkReader = it }
            sourceLinks.readPageLinks(pageIndex, pageWidth, pageHeight).mapNotNull { link ->
                transformPdfLinkBounds(
                    bounds = link.bounds,
                    pageWidth = pageWidth,
                    pageHeight = pageHeight,
                    cropMargins = cropMargins,
                    rotationDegrees = rotationDegrees,
                    targetWidth = targetWidth,
                    targetHeight = targetHeight
                )?.let { link.copy(bounds = it) }
            }
        } catch (failure: Exception) {
            Log.w("PdfEngine", "Could not read internal PDF links for page $pageIndex", failure)
            emptyList()
        }

    private fun calculateAutoCropMarginsInternal(page: PdfRenderer.Page): PdfCropMargins {
        val width = (page.width / 4).coerceIn(100, 800)
        val height = (page.height / 4).coerceIn(100, 800)

        val sampleBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        sampleBitmap.eraseColor(Color.WHITE)

        try {
            page.render(sampleBitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)

            val pixels = IntArray(width * height)
            sampleBitmap.getPixels(pixels, 0, width, 0, 0, width, height)

            fun isWhitePixel(pixel: Int): Boolean {
                val r = (pixel shr 16) and 0xFF
                val g = (pixel shr 8) and 0xFF
                val b = pixel and 0xFF
                return r > 240 && g > 240 && b > 240
            }

            var top = 0
            var foundTopContent = false
            while (top < height / 2) {
                var rowIsWhite = true
                for (x in 0 until width step 2) {
                    if (!isWhitePixel(pixels[top * width + x])) {
                        rowIsWhite = false
                        break
                    }
                }
                if (!rowIsWhite) {
                    foundTopContent = true
                    break
                }
                top++
            }

            var bottom = height - 1
            var foundBottomContent = false
            while (bottom > height / 2) {
                var rowIsWhite = true
                for (x in 0 until width step 2) {
                    if (!isWhitePixel(pixels[bottom * width + x])) {
                        rowIsWhite = false
                        break
                    }
                }
                if (!rowIsWhite) {
                    foundBottomContent = true
                    break
                }
                bottom--
            }

            var left = 0
            var foundLeftContent = false
            while (left < width / 2) {
                var colIsWhite = true
                for (y in 0 until height step 2) {
                    if (!isWhitePixel(pixels[y * width + left])) {
                        colIsWhite = false
                        break
                    }
                }
                if (!colIsWhite) {
                    foundLeftContent = true
                    break
                }
                left++
            }

            var right = width - 1
            var foundRightContent = false
            while (right > width / 2) {
                var colIsWhite = true
                for (y in 0 until height step 2) {
                    if (!isWhitePixel(pixels[y * width + right])) {
                        colIsWhite = false
                        break
                    }
                }
                if (!colIsWhite) {
                    foundRightContent = true
                    break
                }
                right--
            }

            val topPct = if (foundTopContent) top.toFloat() / height.toFloat() else 0f
            val bottomPct = if (foundBottomContent) (height - 1 - bottom).toFloat() / height.toFloat() else 0f
            val leftPct = if (foundLeftContent) left.toFloat() / width.toFloat() else 0f
            val rightPct = if (foundRightContent) (width - 1 - right).toFloat() / width.toFloat() else 0f

            return PdfCropMargins(
                topPct = topPct,
                bottomPct = bottomPct,
                leftPct = leftPct,
                rightPct = rightPct
            )
        } catch (e: Exception) {
            Log.e("PdfEngine", "Error calculating auto crop margins", e)
            return PdfCropMargins()
        } finally {
            sampleBitmap.recycle()
        }
    }

    override fun close() {
        try { pdfBoxLinkReader?.close() } catch (e: Exception) {
            Log.w("PdfEngine", "Could not close PDF link reader", e)
        }
        pdfBoxLinkReader = null
        try { pdfRenderer.close() } catch (_: Exception) {}
        try { pfd.close() } catch (_: Exception) {}
    }

    companion object {
        suspend fun open(context: Context, uri: Uri): PdfEngine = withContext(Dispatchers.IO) {
            val cacheHash = MessageDigest.getInstance("SHA-256")
                .digest(uri.toString().toByteArray(StandardCharsets.UTF_8))
                .joinToString("") { "%02x".format(it) }
            val cacheDir = File(context.cacheDir, "dreader/pdf/$cacheHash")
            val cachedFile = File(cacheDir, "book.pdf")
            val metadataFile = File(cacheDir, "source.meta")
            PDFBoxResourceLoader.init(context.applicationContext)
            val sourceSignature = getSourceSignature(context, uri)
            val cachedSignature = if (metadataFile.isFile) metadataFile.readText() else null

            if (!cachedFile.isFile || cachedFile.length() == 0L ||
                (sourceSignature != null && cachedSignature != sourceSignature)
            ) {
                copyPdfToCache(context, uri, cacheDir, cachedFile, metadataFile, sourceSignature)
            }

            try {
                openCachedPdf(cachedFile)
            } catch (cachedFailure: Exception) {
                if (!cachedFile.delete()) {
                    cachedFailure.addSuppressed(IllegalStateException("Could not remove invalid PDF cache: $cachedFile"))
                    throw cachedFailure
                }
                metadataFile.delete()
                copyPdfToCache(context, uri, cacheDir, cachedFile, metadataFile, sourceSignature)
                try {
                    openCachedPdf(cachedFile)
                } catch (sourceFailure: Exception) {
                    sourceFailure.addSuppressed(cachedFailure)
                    throw sourceFailure
                }
            }
        }

        private fun openCachedPdf(file: File): PdfEngine {
            val pfd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
            try {
                val renderer = PdfRenderer(pfd)
                if (renderer.pageCount <= 0) {
                    renderer.close()
                    throw IllegalArgumentException("PDF has no pages: $file")
                }
                return PdfEngine(pfd, renderer, file)
            } catch (failure: Exception) {
                pfd.close()
                throw failure
            }
        }

        private fun copyPdfToCache(
            context: Context,
            uri: Uri,
            cacheDir: File,
            cachedFile: File,
            metadataFile: File,
            sourceSignature: String?
        ) {
            if (!cacheDir.isDirectory && !cacheDir.mkdirs()) {
                throw IllegalStateException("Could not create PDF cache directory: $cacheDir")
            }
            val temporaryFile = File(cacheDir, "book.pdf.tmp")
            temporaryFile.delete()

            var sourceError: Exception? = null
            val sourceStream = try {
                context.contentResolver.openInputStream(uri)
            } catch (failure: Exception) {
                sourceError = failure
                null
            }

            if (sourceStream != null) {
                sourceStream.use { input ->
                    FileOutputStream(temporaryFile).use { output -> input.copyTo(output) }
                }
            } else {
                val realPath = getRealPathFromUri(context, uri)
                if (realPath == null || !File(realPath).isFile) {
                    throw sourceError ?: FileNotFoundException("Cannot read PDF from $uri")
                }
                FileInputStream(File(realPath)).use { input ->
                    FileOutputStream(temporaryFile).use { output -> input.copyTo(output) }
                }
            }

            if (!temporaryFile.isFile || temporaryFile.length() == 0L) {
                temporaryFile.delete()
                throw IllegalArgumentException("PDF source is empty: $uri")
            }
            if (cachedFile.exists() && !cachedFile.delete()) {
                temporaryFile.delete()
                throw IllegalStateException("Could not replace PDF cache: $cachedFile")
            }
            if (!temporaryFile.renameTo(cachedFile)) {
                temporaryFile.delete()
                throw IllegalStateException("Could not finalize PDF cache: $cachedFile")
            }

            if (sourceSignature != null) {
                metadataFile.writeText(sourceSignature)
            } else {
                metadataFile.delete()
            }
        }

        private fun getSourceSignature(context: Context, uri: Uri): String? {
            if (uri.scheme == "file") {
                val file = uri.path?.let(::File)?.takeIf(File::isFile) ?: return null
                return "${file.length()}:${file.lastModified()}"
            }
            return try {
                context.contentResolver.query(
                    uri,
                    arrayOf(OpenableColumns.SIZE, DocumentsContract.Document.COLUMN_LAST_MODIFIED),
                    null,
                    null,
                    null
                )?.use { cursor ->
                    if (!cursor.moveToFirst()) return null
                    val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                    val modifiedIndex = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_LAST_MODIFIED)
                    val size = if (sizeIndex >= 0 && !cursor.isNull(sizeIndex)) cursor.getLong(sizeIndex) else null
                    val modified = if (modifiedIndex >= 0 && !cursor.isNull(modifiedIndex)) cursor.getLong(modifiedIndex) else null
                    if (size == null || modified == null) null else "$size:$modified"
                }
            } catch (failure: Exception) {
                Log.w("PdfEngine", "Could not read PDF source metadata for cache validation", failure)
                null
            }
        }

        private fun getRealPathFromUri(context: Context, uri: Uri): String? {
            if (uri.scheme == "file") return uri.path
            if (uri.scheme == "content") {
                try {
                    context.contentResolver.query(uri, arrayOf("_data"), null, null, null)?.use { cursor ->
                        if (cursor.moveToFirst()) {
                            val idx = cursor.getColumnIndex("_data")
                            if (idx != -1) {
                                val data = cursor.getString(idx)
                                if (!data.isNullOrBlank() && File(data).isFile) return data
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
                if (candidate1.isFile) return candidate1.absolutePath

                if (fileName.isNotBlank()) {
                    val searchDirs = listOf(
                        "/storage/emulated/0/Books",
                        "/storage/emulated/0/Download",
                        "/storage/emulated/0/Documents",
                        "/storage/emulated/0"
                    )
                    for (dir in searchDirs) {
                        val candidate = File(dir, fileName)
                        if (candidate.isFile) return candidate.absolutePath
                    }
                }
            }
            return null
        }
    }
}
