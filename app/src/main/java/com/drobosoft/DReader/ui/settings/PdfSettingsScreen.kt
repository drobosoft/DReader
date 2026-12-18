package com.drobosoft.DReader.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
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
        item {
            SettingsPanelIntro(
                title = "PDF Layout",
                description = "Trim page margins and adjust rotation for this document or globally."
            )
        }
        item {
            SettingsBoxedList(title = "This Book · Crop & Margins") {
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
        item {
            SettingsBoxedList(title = "This Book · Page Rotation") {
                SettingsComboRow(
                    title = "Rotation Angle",
                    selectedLabel = "${currentSettings.rotationDegrees}°",
                    options = listOf("0" to "0°", "90" to "90°", "180" to "180°", "270" to "270°"),
                    onOptionSelected = { selected ->
                        val degrees = selected.toIntOrNull() ?: 0
                        onSettingsChanged(currentSettings.copy(rotationDegrees = degrees))
                    }
                )
            }
        }
        item {
            SettingsBoxedList(title = "Global PDF Defaults") {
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
            Spacer(modifier = Modifier.height(14.dp))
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
    SettingsSwitchRow(
        title = "Auto-Crop Margins",
        subtitle = "Automatically trim surrounding white space",
        checked = autoCrop,
        onCheckedChange = onAutoCropChange
    )
    SettingsRowDivider()
    CropSlider("Top Margin Crop", top, onTopChange)
    SettingsRowDivider()
    CropSlider("Bottom Margin Crop", bottom, onBottomChange)
    SettingsRowDivider()
    CropSlider("Left Margin Crop", left, onLeftChange)
    SettingsRowDivider()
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
