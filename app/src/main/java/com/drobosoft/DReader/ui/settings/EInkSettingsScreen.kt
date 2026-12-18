package com.drobosoft.DReader.ui.settings

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.drobosoft.DReader.data.UserSettings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EInkSettingsScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit,
    onNavigateSection: (SettingsSection) -> Unit = {},
    listState: LazyListState? = null,
    availableSections: List<SettingsSection> = SettingsSection.EpubSections
) {
    val settings by viewModel.settings.collectAsState()
    val currentMode = if (settings.refreshMode.equals("QUALITY", true)) "QUALITY" else "FAST"

    SettingsScreenFrame(
        SettingsSection.EInk,
        onBack,
        onNavigateSection,
        listState = listState,
        availableSections = availableSections
    ) {
        item {
            SettingsPanelIntro(
                title = "E-Ink Display",
                description = "Balance page-turn speed and ghosting reduction on E-Ink screens."
            )
        }
        item {
            SettingsBoxedList(
                title = "Refresh Behavior",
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
                    selectedLabel = currentMode,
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
