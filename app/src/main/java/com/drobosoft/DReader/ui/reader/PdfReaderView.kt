package com.drobosoft.DReader.ui.reader

import android.graphics.Bitmap
import android.graphics.Rect
import android.util.Log
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.drobosoft.DReader.reader.pdf.PdfInternalLink
import kotlinx.coroutines.delay
import org.json.JSONObject
import java.util.concurrent.atomic.AtomicLong

private data class PdfWord(
    val text: String,
    val box: Rect,
    val lineText: String
)

@Composable
internal fun PdfReaderView(
    bitmap: Bitmap?,
    internalLinks: List<PdfInternalLink> = emptyList(),
    onSizeMeasured: (width: Int, height: Int) -> Unit,
    onReaderTap: () -> Unit,
    onSwipePrevious: () -> Unit,
    onSwipeNext: () -> Unit,
    onInternalLink: (targetPageIndex: Int) -> Unit = {},
    onTextSelected: (String) -> Unit = {},
    useEdgeZones: Boolean = true,
    edgeZoneWidth: Float = 0.15f,
    modifier: Modifier = Modifier
) {
    var scale by remember { mutableFloatStateOf(1.0f) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }
    var containerSize by remember { mutableStateOf(IntSize.Zero) }

    var pageWords by remember { mutableStateOf<List<PdfWord>>(emptyList()) }
    var selectedWords by remember { mutableStateOf<List<PdfWord>>(emptyList()) }
    val recognizer = remember { TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS) }
    val ocrGeneration = remember { AtomicLong() }
    val latestOnInternalLink = rememberUpdatedState(onInternalLink)

    DisposableEffect(recognizer, ocrGeneration) {
        onDispose {
            ocrGeneration.incrementAndGet()
            recognizer.close()
        }
    }

    LaunchedEffect(bitmap, recognizer) {
        val generation = ocrGeneration.incrementAndGet()
        scale = 1.0f
        offsetX = 0f
        offsetY = 0f
        selectedWords = emptyList()
        pageWords = emptyList()

        if (bitmap != null && !bitmap.isRecycled) {
            try {
                delay(120)
                if (generation != ocrGeneration.get() || bitmap.isRecycled) return@LaunchedEffect
                val inputImage = InputImage.fromBitmap(bitmap, 0)
                recognizer.process(inputImage).addOnSuccessListener { textResult ->
                    if (generation != ocrGeneration.get()) return@addOnSuccessListener
                    val words = mutableListOf<PdfWord>()
                    for (block in textResult.textBlocks) {
                        for (line in block.lines) {
                            for (element in line.elements) {
                                element.boundingBox?.let { box ->
                                    words.add(PdfWord(element.text, box, line.text))
                                }
                            }
                        }
                    }
                    pageWords = words
                }.addOnFailureListener { failure ->
                    if (generation == ocrGeneration.get()) {
                        Log.w("PdfReaderView", "PDF text recognition failed", failure)
                    }
                }
            } catch (e: Exception) {
                if (generation == ocrGeneration.get()) {
                    Log.e("PdfReaderView", "OCR Caching failed", e)
                }
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .onSizeChanged { size ->
                if (size.width > 0 && size.height > 0) {
                    containerSize = size
                    onSizeMeasured(size.width, size.height)
                }
            }
            .pointerInput(Unit) {
                detectTransformGestures(
                    onGesture = { _, pan, zoom, _ ->
                        scale = (scale * zoom).coerceIn(1.0f, 4.0f)
                        if (scale == 1.0f) {
                            offsetX = 0f
                            offsetY = 0f
                        } else {
                            offsetX += pan.x
                            offsetY += pan.y
                        }
                    }
                )
            }
            .pointerInput(pageWords, containerSize, bitmap) {
                detectDragGestures(
                    onDragStart = { startOffset ->
                        if (bitmap == null || bitmap.isRecycled || pageWords.isEmpty()) return@detectDragGestures
                        val width = containerSize.width.toFloat().coerceAtLeast(1f)
                        val height = containerSize.height.toFloat().coerceAtLeast(1f)
                        val bmpW = bitmap.width.toFloat()
                        val bmpH = bitmap.height.toFloat()
                        val fitScale = minOf(width / bmpW, height / bmpH)
                        val leftMargin = (width - bmpW * fitScale) / 2f
                        val topMargin = (height - bmpH * fitScale) / 2f

                        val bitmapX = ((startOffset.x - leftMargin) / fitScale).toInt()
                        val bitmapY = ((startOffset.y - topMargin) / fitScale).toInt()

                        val hitWord = pageWords.find { it.box.contains(bitmapX, bitmapY) }
                        if (hitWord != null) {
                            selectedWords = listOf(hitWord)
                        }
                    },
                    onDrag = { change, _ ->
                        if (bitmap == null || bitmap.isRecycled || pageWords.isEmpty() || selectedWords.isEmpty()) return@detectDragGestures
                        val currentOffset = change.position
                        val width = containerSize.width.toFloat().coerceAtLeast(1f)
                        val height = containerSize.height.toFloat().coerceAtLeast(1f)
                        val bmpW = bitmap.width.toFloat()
                        val bmpH = bitmap.height.toFloat()
                        val fitScale = minOf(width / bmpW, height / bmpH)
                        val leftMargin = (width - bmpW * fitScale) / 2f
                        val topMargin = (height - bmpH * fitScale) / 2f

                        val bitmapX = ((currentOffset.x - leftMargin) / fitScale).toInt()
                        val bitmapY = ((currentOffset.y - topMargin) / fitScale).toInt()

                        val startWord = selectedWords.first()
                        val startIndex = pageWords.indexOf(startWord)
                        val currentIndex = pageWords.indexOfFirst { it.box.contains(bitmapX, bitmapY) }

                        if (startIndex != -1 && currentIndex != -1) {
                            val minIdx = minOf(startIndex, currentIndex)
                            val maxIdx = maxOf(startIndex, currentIndex)
                            selectedWords = pageWords.subList(minIdx, maxIdx + 1)
                        }
                    },
                    onDragEnd = {
                        if (selectedWords.isNotEmpty()) {
                            val phrase = selectedWords.joinToString(" ") { it.text }
                            val context = selectedWords.firstOrNull()?.lineText ?: phrase
                            val json = JSONObject().apply {
                                put("term", phrase)
                                put("context", context)
                            }
                            onTextSelected(json.toString())
                        }
                    }
                )
            }
            .pointerInput(useEdgeZones, edgeZoneWidth, scale, bitmap, containerSize, internalLinks) {
                detectTapGestures(
                    onTap = { tapOffset ->
                        if (scale > 1.0f) {
                            // If zoomed in, tap resets zoom
                            scale = 1.0f
                            offsetX = 0f
                            offsetY = 0f
                            return@detectTapGestures
                        }

                        if (bitmap != null && !bitmap.isRecycled && internalLinks.isNotEmpty()) {
                            val width = containerSize.width.toFloat().coerceAtLeast(1f)
                            val height = containerSize.height.toFloat().coerceAtLeast(1f)
                            val bmpW = bitmap.width.toFloat()
                            val bmpH = bitmap.height.toFloat()
                            val fitScale = minOf(width / bmpW, height / bmpH)
                            val leftMargin = (width - bmpW * fitScale) / 2f
                            val topMargin = (height - bmpH * fitScale) / 2f
                            val bitmapX = (tapOffset.x - leftMargin) / fitScale
                            val bitmapY = (tapOffset.y - topMargin) / fitScale
                            val link = internalLinks.firstOrNull { it.contains(bitmapX, bitmapY) }
                            if (link != null) {
                                latestOnInternalLink.value(link.targetPageIndex)
                                return@detectTapGestures
                            }
                        }

                        // Clear word selection if tapping outside
                        if (selectedWords.isNotEmpty()) {
                            selectedWords = emptyList()
                            return@detectTapGestures
                        }

                        val width = containerSize.width.toFloat().coerceAtLeast(1f)
                        val xFrac = tapOffset.x / width

                        if (useEdgeZones) {
                            when {
                                xFrac <= edgeZoneWidth -> onSwipePrevious()
                                xFrac >= (1.0f - edgeZoneWidth) -> onSwipeNext()
                                else -> onReaderTap()
                            }
                        } else {
                            onReaderTap()
                        }
                    },
                    onLongPress = { longPressOffset ->
                        if (bitmap == null || bitmap.isRecycled || pageWords.isEmpty()) return@detectTapGestures
                        val width = containerSize.width.toFloat().coerceAtLeast(1f)
                        val height = containerSize.height.toFloat().coerceAtLeast(1f)

                        val bmpW = bitmap.width.toFloat()
                        val bmpH = bitmap.height.toFloat()

                        val fitScale = minOf(width / bmpW, height / bmpH)
                        val fitW = bmpW * fitScale
                        val fitH = bmpH * fitScale

                        val leftMargin = (width - fitW) / 2f
                        val topMargin = (height - fitH) / 2f

                        val bitmapX = ((longPressOffset.x - leftMargin) / fitScale).toInt()
                        val bitmapY = ((longPressOffset.y - topMargin) / fitScale).toInt()

                        val hitWord = pageWords.find { it.box.contains(bitmapX, bitmapY) }
                        if (hitWord != null) {
                            selectedWords = listOf(hitWord)
                            val json = JSONObject().apply {
                                put("term", hitWord.text)
                                put("context", hitWord.lineText)
                            }
                            onTextSelected(json.toString())
                        }
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null && !bitmap.isRecycled) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "PDF Page",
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

            if (selectedWords.isNotEmpty() && containerSize.width > 0) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val width = containerSize.width.toFloat()
                    val height = containerSize.height.toFloat()
                    val bmpW = bitmap.width.toFloat()
                    val bmpH = bitmap.height.toFloat()
                    val fitScale = minOf(width / bmpW, height / bmpH)
                    val leftMargin = (width - bmpW * fitScale) / 2f
                    val topMargin = (height - bmpH * fitScale) / 2f

                    selectedWords.forEach { word ->
                        val rectLeft = leftMargin + word.box.left * fitScale
                        val rectTop = topMargin + word.box.top * fitScale
                        val rectRight = leftMargin + word.box.right * fitScale
                        val rectBottom = topMargin + word.box.bottom * fitScale

                        drawRect(
                            color = Color.Gray.copy(alpha = 0.35f),
                            topLeft = Offset(rectLeft, rectTop),
                            size = Size(rectRight - rectLeft, rectBottom - rectTop)
                        )
                        drawRect(
                            color = Color.Black,
                            topLeft = Offset(rectLeft, rectTop),
                            size = Size(rectRight - rectLeft, rectBottom - rectTop),
                            style = Stroke(width = 1.dp.toPx())
                        )
                    }
                }
            }
        } else {
            Box(
                modifier = Modifier.fillMaxSize().background(Color.White)
            )
        }
    }
}
