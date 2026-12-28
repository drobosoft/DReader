package com.drobosoft.DReader.ui.reader

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.view.View
import com.drobosoft.DReader.ui.settings.EInkSliderThumb
import java.util.*
import kotlin.math.roundToInt
import androidx.lifecycle.Lifecycle

enum class ReaderPositionUnit {
    Chapter,
    Page
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CompactReaderProgressBar(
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

    val previewChapter = remember(sliderValue, progress.chapterMarkers) {
        if (progress.chapterMarkers.isEmpty()) currentNavigationPosition
        else progress.chapterMarkers.indexOfLast { it <= sliderValue }.coerceAtLeast(0) + 1
    }
    val previewPage = remember(sliderValue, progress.estimatedTotalBookPages) {
        if (progress.estimatedTotalBookPages <= 1) 1
        else (sliderValue.toDouble() * (progress.estimatedTotalBookPages - 1)).roundToInt() + 1
    }
    val percent = (sliderValue * 100f).roundToInt().coerceIn(0, 100)
    val positionText = when (navigationUnit) {
        ReaderPositionUnit.Chapter ->
            "Ch $previewChapter/$totalNavigationPositions · Pg ≈$previewPage/${progress.estimatedTotalBookPages} · $percent%"
        ReaderPositionUnit.Page ->
            "Page $previewPage/${progress.estimatedTotalBookPages} · $percent%"
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = positionText,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                modifier = Modifier.align(Alignment.Center)
            )
            if (canGoBack) {
                IconButton(
                    onClick = onGoBack,
                    modifier = Modifier.align(Alignment.CenterEnd).size(30.dp)
                ) {
                    Icon(
                        Icons.Default.History,
                        contentDescription = "Return to previous position",
                        tint = Color.Black,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().height(38.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (totalNavigationPositions > 1) {
                IconButton(
                    onClick = onPreviousPosition,
                    enabled = currentNavigationPosition > 1,
                    modifier = Modifier.size(38.dp)
                ) {
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Previous ${navigationUnit.name.lowercase()}",
                        tint = if (currentNavigationPosition > 1) Color.Black else Color.Gray,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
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
                modifier = Modifier.weight(1f),
                thumb = {
                    Box(
                        modifier = Modifier
                            .size(width = 14.dp, height = 24.dp)
                            .background(Color.White, RoundedCornerShape(2.dp))
                            .border(1.5.dp, Color.Black, RoundedCornerShape(2.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(Modifier.fillMaxHeight(0.55f).width(2.dp).background(Color.Black))
                    }
                },
                track = { sliderState ->
                    Canvas(Modifier.fillMaxWidth().height(28.dp)) {
                        val centerY = size.height / 2f
                        val fraction = sliderState.value.coerceIn(0f, 1f)
                        drawLine(Color.Black, Offset(0f, centerY), Offset(size.width, centerY), 1.5.dp.toPx())
                        if (fraction > 0f) {
                            drawLine(Color.Black, Offset(0f, centerY), Offset(size.width * fraction, centerY), 5.dp.toPx())
                        }
                        progress.chapterMarkers.forEach { markerPos ->
                            val x = markerPos.coerceIn(0f, 1f) * size.width
                            drawLine(
                                color = Color.Black,
                                start = Offset(x, centerY - 5.dp.toPx()),
                                end = Offset(x, centerY + 5.dp.toPx()),
                                strokeWidth = 1.5.dp.toPx()
                            )
                        }
                    }
                }
            )
            if (totalNavigationPositions > 1) {
                IconButton(
                    onClick = onNextPosition,
                    enabled = currentNavigationPosition < totalNavigationPositions,
                    modifier = Modifier.size(38.dp)
                ) {
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = "Next ${navigationUnit.name.lowercase()}",
                        tint = if (currentNavigationPosition < totalNavigationPositions) Color.Black else Color.Gray,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ReaderPagePicker(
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
                            drawLine(
                                color = Color.Black,
                                start = Offset(x, centerY - 5.dp.toPx()),
                                end = Offset(x, centerY + 5.dp.toPx()),
                                strokeWidth = 1.5.dp.toPx()
                            )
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
