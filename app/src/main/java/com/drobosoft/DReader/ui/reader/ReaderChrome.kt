package com.drobosoft.DReader.ui.reader

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListState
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.view.View
import com.drobosoft.DReader.ui.utils.rememberBatteryStatus
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*
import java.util.Locale
import androidx.lifecycle.Lifecycle
import com.drobosoft.DReader.data.UserSettings

@Composable
fun ReaderBottomBar(
    settings: UserSettings,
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
    if (!settings.showStatusBar ||
        (!settings.statusBarShowClock &&
            !settings.statusBarShowBattery &&
            !settings.statusBarShowChapter &&
            !settings.statusBarShowPageProgress &&
            !settings.statusBarShowPercentage)
    ) return

    val batteryStatus = if (settings.statusBarShowBattery) rememberBatteryStatus() else null
    var currentTime by remember { mutableStateOf(
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
    ) }

    if (settings.statusBarShowClock) {
        LaunchedEffect(Unit) {
            while (true) {
                val now = System.currentTimeMillis()
                val nextMinute = now + (60_000L - (now % 60_000L))
                delay((nextMinute - now).coerceAtLeast(1L))
                currentTime = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
            }
        }
    }
    val hasChapter = settings.statusBarShowChapter && chapterTitle.isNotBlank()
    val hasRightContent = settings.statusBarShowPageProgress || settings.statusBarShowPercentage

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
            if (settings.statusBarShowClock) {
                Text(currentTime, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = Color.Black)
            }
            if (settings.statusBarShowClock && settings.statusBarShowBattery) {
                Spacer(modifier = Modifier.width(6.dp))
            }
            if (settings.statusBarShowBattery) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy((-1).dp)
                    ) {
                        if (batteryStatus?.isCharging == true) {
                            Icon(
                                imageVector = Icons.Default.Bolt,
                                contentDescription = "Charging",
                                tint = Color.Black,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        BatteryIcon(level = batteryStatus?.level ?: 0, modifier = Modifier.size(18.dp, 10.dp))
                    }
                    Text(
                        text = "${batteryStatus?.level ?: 0}%",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.Black
                    )
                }
            }
            if (hasChapter) {
                Text(
                    text = if (totalChapters > 1 && totalPages > 1) "$chapterTitle ($currentPage/$totalPages)" else chapterTitle,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                    textAlign = TextAlign.Center
                )
            } else if (hasRightContent) {
                Spacer(modifier = Modifier.weight(1f))
            }
            if (settings.statusBarShowPageProgress) {
                Text(
                    text = "Page $estimatedCurrentBookPage/$estimatedTotalBookPages",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            if (settings.statusBarShowPageProgress && settings.statusBarShowPercentage) {
                Spacer(modifier = Modifier.width(6.dp))
                Text("|", fontSize = 11.sp, fontWeight = FontWeight.Medium)
                Spacer(modifier = Modifier.width(6.dp))
            } else if (settings.statusBarShowPercentage && hasChapter) {
                Spacer(modifier = Modifier.width(8.dp))
            }
            if (settings.statusBarShowPercentage) {
                Text("$progressPercent%", fontSize = 11.sp, fontWeight = FontWeight.Medium)
            }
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
    onOpenTOC: () -> Unit,
    onOpenAppearanceSettings: () -> Unit,
    isAutoTranslation: Boolean,
    isManualTranslation: Boolean,
    isPdf: Boolean = false,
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
    Box(
        modifier = modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClose
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(Color.White)
                .drawWithContent {
                    drawContent()
                    drawLine(
                        color = Color.Black,
                        start = Offset(0f, 0f),
                        end = Offset(size.width, 0f),
                        strokeWidth = 1.dp.toPx()
                    )
                }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        ) {
            CompactReaderProgressBar(
                currentNavigationPosition = currentNavigationPosition,
                totalNavigationPositions = totalNavigationPositions,
                navigationUnit = navigationUnit,
                progress = progress,
                onPreviousPosition = onPreviousPosition,
                onNextPosition = onNextPosition,
                onSeekFraction = onSeekFraction,
                isPositionPending = isPositionPending,
                canGoBack = canGoBack,
                onGoBack = onGoBack
            )
            HorizontalDivider(color = Color.Black, thickness = 0.5.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ReaderMenuIcon(Icons.AutoMirrored.Default.List, "Table of contents") { onClose(); onOpenTOC() }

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
