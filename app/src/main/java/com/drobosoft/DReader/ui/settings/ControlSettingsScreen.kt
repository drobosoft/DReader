package com.drobosoft.DReader.ui.settings

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.drobosoft.DReader.data.UserSettings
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
    val currentRefreshMode = if (settings.refreshMode.equals("QUALITY", true)) "QUALITY" else "FAST"

    SettingsScreenFrame(
        SettingsSection.Controls,
        onBack,
        onNavigateSection,
        listState = listState,
        availableSections = availableSections
    ) {
        item {
            SettingsPanelIntro(
                title = "Controls & E-Ink",
                description = "Configure hardware page-turn keys, tap zones, long-press, and E-Ink refresh."
            )
        }
        item {
            SettingsBoxedList(
                title = "Hardware Buttons",
                onReset = {
                    val defaults = UserSettings()
                    viewModel.updateSettings {
                        it.copy(
                            useHwButtons = defaults.useHwButtons,
                            reverseHwButtons = defaults.reverseHwButtons
                        )
                    }
                }
            ) {
                SettingsSwitchRow(
                    title = "Use Hardware Buttons",
                    subtitle = "Turn pages with volume or page-turn keys",
                    checked = settings.useHwButtons,
                    onCheckedChange = { value -> viewModel.updateSettings { it.copy(useHwButtons = value) } }
                )
                SettingsRowDivider()
                SettingsSwitchRow(
                    title = "Reverse Button Direction",
                    subtitle = "Swap next and previous page actions",
                    checked = settings.reverseHwButtons,
                    enabled = settings.useHwButtons,
                    onCheckedChange = { value -> viewModel.updateSettings { it.copy(reverseHwButtons = value) } }
                )
            }
        }
        item {
            SettingsBoxedList(
                title = "Edge Tap Zones",
                onReset = {
                    val defaults = UserSettings()
                    viewModel.updateSettings {
                        it.copy(
                            useEdgeZones = defaults.useEdgeZones,
                            oneHandedTapMode = defaults.oneHandedTapMode,
                            edgeZoneWidth = defaults.edgeZoneWidth
                        )
                    }
                }
            ) {
                SettingsSwitchRow(
                    title = "Enable Edge Zones",
                    subtitle = "Tap left or right screen edges to turn pages",
                    checked = settings.useEdgeZones,
                    onCheckedChange = { value -> viewModel.updateSettings { it.copy(useEdgeZones = value) } }
                )
                SettingsRowDivider()
                SettingsSwitchRow(
                    title = "One-Handed Tap Mode",
                    subtitle = "Both left and right edges advance to the next page",
                    checked = settings.oneHandedTapMode,
                    enabled = settings.useEdgeZones,
                    onCheckedChange = { value -> viewModel.updateSettings { it.copy(oneHandedTapMode = value) } }
                )
                SettingsRowDivider()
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
        item {
            SettingsBoxedList(
                title = "Long Press",
                onReset = {
                    val defaults = UserSettings()
                    viewModel.updateSettings { it.copy(longPressDuration = defaults.longPressDuration) }
                }
            ) {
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
            SettingsTips("Long-pressing a word selects it and triggers Word Explanation.")
        }
        item {
            SettingsBoxedList(
                title = "E-Ink Refresh",
                onReset = {
                    val defaults = UserSettings()
                    viewModel.updateSettings {
                        it.copy(
                            refreshMode = defaults.refreshMode,
                            fullRefreshInterval = defaults.fullRefreshInterval
                        )
                    }
                }
            ) {
                SettingsComboRow(
                    title = "Page Refresh Mode",
                    subtitle = "FAST for quick turns, QUALITY for sharper text",
                    selectedLabel = currentRefreshMode,
                    options = listOf("FAST" to "FAST", "QUALITY" to "QUALITY"),
                    onOptionSelected = { mode -> viewModel.updateSettings { it.copy(refreshMode = mode) } }
                )
                SettingsRowDivider()
                IntSliderWithDefaultTick(
                    label = "Full Refresh Interval",
                    value = settings.fullRefreshInterval,
                    valueRange = 1f..50f,
                    onValueChange = { value -> viewModel.updateSettingsFromSlider { it.copy(fullRefreshInterval = value) } },
                    displayValue = "${settings.fullRefreshInterval} pages",
                    defaultValue = 5,
                    step = 1,
                    defaultDisplayValue = "5 pages"
                )
            }
            SettingsTips("BOOX refresh integration is enabled automatically on supported Onyx devices.")
        }
    }
}
