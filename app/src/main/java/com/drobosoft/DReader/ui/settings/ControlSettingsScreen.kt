package com.drobosoft.DReader.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ControlSettingsScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit,
    onNavigateSection: (SettingsSection) -> Unit = {},
    listState: LazyListState? = null,
    availableSections: List<SettingsSection> = SettingsSection.EpubSections
) {
    val settings by viewModel.settings.collectAsState()
    SettingsScreenFrame(
        SettingsSection.Controls,
        onBack,
        onNavigateSection,
        listState = listState,
        availableSections = availableSections
    ) {
        item { SettingHeader("HARDWARE BUTTONS", onReset = {
            val defaults = com.drobosoft.DReader.data.UserSettings()
            viewModel.updateSettings { it.copy(useHwButtons = defaults.useHwButtons, reverseHwButtons = defaults.reverseHwButtons) }
        }) }
        item {
            SettingsGroupContainer {
                SwitchSetting("Use Hardware Buttons", settings.useHwButtons) { value -> viewModel.updateSettings { it.copy(useHwButtons = value) } }
                HorizontalDivider(color = Color.Black, thickness = 1.dp)
                SwitchSetting("Reverse Button Direction", settings.reverseHwButtons) { value -> viewModel.updateSettings { it.copy(reverseHwButtons = value) } }
            }
        }
        item { SettingHeader("EDGE TAP ZONES", onReset = {
            val defaults = com.drobosoft.DReader.data.UserSettings()
            viewModel.updateSettings { it.copy(useEdgeZones = defaults.useEdgeZones, edgeZoneWidth = defaults.edgeZoneWidth) }
        }) }
        item {
            SettingsGroupContainer {
                SwitchSetting("Enable Edge Zones", settings.useEdgeZones) { value -> viewModel.updateSettings { it.copy(useEdgeZones = value) } }
                HorizontalDivider(color = Color.Black, thickness = 1.dp)
                SliderSetting(
                    label = "Edge Zone Width",
                    value = settings.edgeZoneWidth,
                    valueRange = 0.05f..0.4f,
                    onValueChange = { value -> viewModel.updateSettingsFromSlider { it.copy(edgeZoneWidth = value) } },
                    displayValue = "${(settings.edgeZoneWidth * 100).roundToInt()}%",
                    defaultValue = 0.15f,
                    steps = 6,
                    stepSize = 0.05f,
                    defaultDisplayValue = "15%"
                )
            }
        }
        item { SettingHeader("LONG PRESS", onReset = {
            val defaults = com.drobosoft.DReader.data.UserSettings()
            viewModel.updateSettings { it.copy(longPressDuration = defaults.longPressDuration) }
        }) }
        item {
            SettingsGroupContainer {
                IntSliderWithDefaultTick(
                    label = "Long-Press Delay",
                    value = settings.longPressDuration.toInt(),
                    valueRange = 500f..2000f,
                    onValueChange = { value -> viewModel.updateSettingsFromSlider { it.copy(longPressDuration = value.toLong()) } },
                    displayValue = "${settings.longPressDuration} ms",
                    defaultValue = 500,
                    step = 100,
                    defaultDisplayValue = "500 ms"
                )
            }
        }
    }
}
