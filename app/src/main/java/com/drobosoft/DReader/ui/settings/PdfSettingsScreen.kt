package com.drobosoft.DReader.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.drobosoft.DReader.data.UserSettings
import com.drobosoft.DReader.reader.pdf.PdfSettings

@Composable
fun PdfSettingsScreen(
    currentSettings: PdfSettings,
    globalSettings: UserSettings,
    onSettingsChanged: (PdfSettings) -> Unit,
    onGlobalSettingsChanged: ((UserSettings) -> UserSettings) -> Unit,
    onResetToGlobal: () -> Unit,
    onBack: () -> Unit,
    onSectionSelected: (SettingsSection) -> Unit,
    listState: LazyListState? = null,
    availableSections: List<SettingsSection> = SettingsSection.PdfSections
) {
    SettingsScreenFrame(
        section = SettingsSection.Pdf,
        onBack = onBack,
        onSectionSelected = onSectionSelected,
        listState = listState,
        availableSections = availableSections
    ) {
        item { SettingHeader("THIS BOOK · CROP & MARGINS") }
        item {
            SettingsGroupContainer {
                PdfCropSettings(
                    autoCrop = currentSettings.autoCrop,
                    top = currentSettings.manualCropTopPct,
                    bottom = currentSettings.manualCropBottomPct,
                    left = currentSettings.manualCropLeftPct,
                    right = currentSettings.manualCropRightPct,
                    onAutoCropChange = { onSettingsChanged(currentSettings.copy(autoCrop = it)) },
                    onTopChange = { onSettingsChanged(currentSettings.copy(manualCropTopPct = it)) },
                    onBottomChange = { onSettingsChanged(currentSettings.copy(manualCropBottomPct = it)) },
                    onLeftChange = { onSettingsChanged(currentSettings.copy(manualCropLeftPct = it)) },
                    onRightChange = { onSettingsChanged(currentSettings.copy(manualCropRightPct = it)) }
                )
            }
        }

        item { SettingHeader("THIS BOOK · PAGE ROTATION") }
        item {
            SettingsGroupContainer {
                DropdownMenuSettingItem(
                    label = "Rotation Angle",
                    value = "${currentSettings.rotationDegrees}°",
                    options = listOf("0°", "90°", "180°", "270°"),
                    onOptionSelected = { selected ->
                        val degrees = selected.removeSuffix("°").toIntOrNull() ?: 0
                        onSettingsChanged(currentSettings.copy(rotationDegrees = degrees))
                    }
                )
            }
        }

        item { SettingHeader("GLOBAL PDF DEFAULTS") }
        item {
            SettingsGroupContainer {
                PdfCropSettings(
                    autoCrop = globalSettings.pdfAutoCrop,
                    top = globalSettings.pdfCropTopPct,
                    bottom = globalSettings.pdfCropBottomPct,
                    left = globalSettings.pdfCropLeftPct,
                    right = globalSettings.pdfCropRightPct,
                    onAutoCropChange = { enabled ->
                        onGlobalSettingsChanged { it.copy(pdfAutoCrop = enabled) }
                    },
                    onTopChange = { value ->
                        onGlobalSettingsChanged { it.copy(pdfCropTopPct = value) }
                    },
                    onBottomChange = { value ->
                        onGlobalSettingsChanged { it.copy(pdfCropBottomPct = value) }
                    },
                    onLeftChange = { value ->
                        onGlobalSettingsChanged { it.copy(pdfCropLeftPct = value) }
                    },
                    onRightChange = { value ->
                        onGlobalSettingsChanged { it.copy(pdfCropRightPct = value) }
                    }
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedButton(
                onClick = onResetToGlobal,
                modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(1.5.dp, Color.Black),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Black)
            ) {
                Text("RESET THIS BOOK TO GLOBAL DEFAULTS", fontWeight = FontWeight.Black, fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun PdfCropSettings(
    autoCrop: Boolean,
    top: Float,
    bottom: Float,
    left: Float,
    right: Float,
    onAutoCropChange: (Boolean) -> Unit,
    onTopChange: (Float) -> Unit,
    onBottomChange: (Float) -> Unit,
    onLeftChange: (Float) -> Unit,
    onRightChange: (Float) -> Unit
) {
    SwitchSetting(
        label = "Auto-Crop Margins",
        checked = autoCrop,
        onCheckedChange = onAutoCropChange
    )
    HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f), thickness = 0.5.dp)

    CropSlider("Top Margin Crop", top, onTopChange)
    HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f), thickness = 0.5.dp)
    CropSlider("Bottom Margin Crop", bottom, onBottomChange)
    HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f), thickness = 0.5.dp)
    CropSlider("Left Margin Crop", left, onLeftChange)
    HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f), thickness = 0.5.dp)
    CropSlider("Right Margin Crop", right, onRightChange)
}

@Composable
private fun CropSlider(label: String, value: Float, onValueChange: (Float) -> Unit) {
    IntSliderWithDefaultTick(
        label = label,
        value = (value * 100).toInt(),
        valueRange = -20f..20f,
        onValueChange = { onValueChange(it / 100f) },
        displayValue = "${(value * 100).toInt()}%",
        defaultValue = 0
    )
}
