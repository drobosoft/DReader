package com.drobosoft.DReader.ui.reader

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

enum class QuickSettingsBarType {
    NONE,
    TYPE_LAYOUT,
    TRANSLATION,
}

@Composable
fun QuickTypeLayoutBar(
    fontSize: Int,
    onFontSizeChange: (Int) -> Unit,
    onMoreSettings: () -> Unit,
    onDismiss: () -> Unit,
) {
    QuickSettingsBarFrame(
        title = "Font Size",
        valueBadge = "$fontSize px",
        onMoreSettings = onMoreSettings,
        onDismiss = onDismiss,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = { onFontSizeChange((fontSize - 1).coerceAtLeast(12)) },
                enabled = fontSize > 12,
                modifier = Modifier.height(40.dp),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.5.dp, Color.Black),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.White,
                    contentColor = Color.Black,
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
            ) {
                Icon(Icons.Default.Remove, contentDescription = "Decrease font size", modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(2.dp))
                Text("A", fontSize = 13.sp, fontWeight = FontWeight.Black)
            }

            Slider(
                value = fontSize.toFloat().coerceIn(12f, 48f),
                onValueChange = { onFontSizeChange(it.roundToInt().coerceIn(12, 48)) },
                valueRange = 12f..48f,
                steps = 35,
                modifier = Modifier.weight(1f),
                colors = SliderDefaults.colors(
                    thumbColor = Color.Black,
                    activeTrackColor = Color.Black,
                    inactiveTrackColor = Color.LightGray,
                    activeTickColor = Color.Transparent,
                    inactiveTickColor = Color.Transparent,
                ),
            )

            OutlinedButton(
                onClick = { onFontSizeChange((fontSize + 1).coerceAtMost(48)) },
                enabled = fontSize < 48,
                modifier = Modifier.height(40.dp),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.5.dp, Color.Black),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.White,
                    contentColor = Color.Black,
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
            ) {
                Text("A", fontSize = 16.sp, fontWeight = FontWeight.Black)
                Spacer(Modifier.width(2.dp))
                Icon(Icons.Default.Add, contentDescription = "Increase font size", modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
fun QuickTranslationBar(
    showTranslations: Boolean,
    manualTranslation: Boolean,
    onSelectMode: (showTranslations: Boolean, manualTranslation: Boolean) -> Unit,
    onMoreSettings: () -> Unit,
    onDismiss: () -> Unit,
) {
    val activeMode = when {
        showTranslations -> "AUTO"
        manualTranslation -> "MANUAL"
        else -> "OFF"
    }

    QuickSettingsBarFrame(
        title = "Translation",
        valueBadge = activeMode,
        onMoreSettings = onMoreSettings,
        onDismiss = onDismiss,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf(
                Triple("OFF", false, false),
                Triple("MANUAL", false, true),
                Triple("AUTO", true, false),
            ).forEach { (label, autoEnabled, manualEnabled) ->
                val isSelected = activeMode == label
                OutlinedButton(
                    onClick = { onSelectMode(autoEnabled, manualEnabled) },
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.5.dp, Color.Black),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (isSelected) Color.Black else Color.White,
                        contentColor = if (isSelected) Color.White else Color.Black,
                    ),
                    contentPadding = PaddingValues(0.dp),
                ) {
                    Text(
                        text = label,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickSettingsBarFrame(
    title: String,
    valueBadge: String,
    onMoreSettings: () -> Unit,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.22f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            ),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                ),
            shape = RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp),
            color = Color.White,
            contentColor = Color.Black,
            border = BorderStroke(1.dp, Color.Black),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = title.uppercase(),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.Black,
                        )
                        Text(
                            text = valueBadge,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.DarkGray,
                        )
                    }
                    Row(
                        modifier = Modifier
                            .clickable(onClick = onMoreSettings)
                            .padding(vertical = 4.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "More Settings",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black,
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "More Settings",
                            tint = Color.Black,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
                content()
            }
        }
    }
}
