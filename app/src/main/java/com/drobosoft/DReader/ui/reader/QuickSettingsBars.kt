package com.drobosoft.DReader.ui.reader

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.drobosoft.DReader.ui.settings.IntSliderWithDefaultTick
import com.drobosoft.DReader.ui.settings.SettingsRowDivider
import com.drobosoft.DReader.ui.settings.SettingsSwitchRow

enum class QuickSettingsBarType {
    NONE,
    TYPE_LAYOUT,
    TRANSLATION,
}

@Composable
fun QuickTypeLayoutBar(
    fontSize: Int,
    minFontSize: Int,
    fontWeight: Int,
    onFontSizeChange: (Int) -> Unit,
    onMinFontSizeChange: (Int) -> Unit,
    onFontWeightChange: (Int) -> Unit,
    onMoreSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        QuickPanelHeader(
            title = "Type & Layout",
            onMoreSettings = onMoreSettings,
        )
        Box(modifier = Modifier.padding(vertical = 6.dp)) {
            IntSliderWithDefaultTick(
                label = "Font Size",
                value = fontSize,
                valueRange = 12f..48f,
                onValueChange = onFontSizeChange,
                displayValue = "$fontSize px",
                defaultValue = 18,
                step = 1,
            )
        }
        SettingsRowDivider()
        Box(modifier = Modifier.padding(vertical = 6.dp)) {
            IntSliderWithDefaultTick(
                label = "Min Size",
                value = minFontSize,
                valueRange = 8f..24f,
                onValueChange = onMinFontSizeChange,
                displayValue = "$minFontSize px",
                defaultValue = 8,
                step = 1,
            )
        }
        SettingsRowDivider()
        Box(modifier = Modifier.padding(vertical = 6.dp)) {
            IntSliderWithDefaultTick(
                label = "Weight",
                value = fontWeight,
                valueRange = 100f..900f,
                onValueChange = onFontWeightChange,
                displayValue = fontWeight.toString(),
                defaultValue = 500,
                step = 10,
            )
        }
    }
}

@Composable
fun QuickTranslationBar(
    showTranslations: Boolean,
    manualTranslation: Boolean,
    onToggleAutoTranslation: (Boolean) -> Unit,
    onToggleManualTranslation: (Boolean) -> Unit,
    onMoreSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        QuickPanelHeader(
            title = "Translation",
            onMoreSettings = onMoreSettings,
        )
        Box(modifier = Modifier.padding(vertical = 4.dp)) {
            SettingsSwitchRow(
                title = "Automatic Translation",
                subtitle = "Translate visible paragraphs automatically",
                checked = showTranslations,
                onCheckedChange = onToggleAutoTranslation,
            )
        }
        SettingsRowDivider()
        Box(modifier = Modifier.padding(vertical = 4.dp)) {
            SettingsSwitchRow(
                title = "Manual Translation (Swipe)",
                subtitle = "Translate individual paragraphs on demand",
                checked = manualTranslation,
                onCheckedChange = onToggleManualTranslation,
            )
        }
    }
}

@Composable
private fun QuickPanelHeader(
    title: String,
    onMoreSettings: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = title.uppercase(),
            fontSize = 11.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 0.8.sp,
            color = Color.Black,
        )
        Row(
            modifier = Modifier
                .clickable(onClick = onMoreSettings)
                .padding(vertical = 2.dp, horizontal = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "More Settings",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "More Settings",
                tint = Color.Black,
                modifier = Modifier.size(16.dp),
            )
        }
    }
    HorizontalDivider(color = Color.Black.copy(alpha = 0.25f), thickness = 0.5.dp)
}
