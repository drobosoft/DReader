package com.drobosoft.DReader.ui.settings

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import com.drobosoft.DReader.data.UserSettings
import com.drobosoft.DReader.ui.utils.EInkManager

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DisplaySettingsScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit,
    onNavigateSection: (SettingsSection) -> Unit = {},
    listState: LazyListState? = null,
    availableSections: List<SettingsSection> = SettingsSection.EpubSections
) {
    val settings by viewModel.settings.collectAsState()
    val isEInk = remember { EInkManager.isEInkDevice() }
    val orientationOptions = listOf(
        "auto" to "Auto",
        "portrait" to "Portrait",
        "landscape" to "Landscape"
    )
    val selectedOrientationLabel = orientationOptions
        .firstOrNull { it.first.equals(settings.screenOrientation, ignoreCase = true) }
        ?.second ?: "Auto"

    SettingsScreenFrame(
        SettingsSection.Display,
        onBack,
        onNavigateSection,
        listState = listState,
        availableSections = availableSections
    ) {
        item {
            SettingsPanelIntro(
                title = "Display & UI",
                description = "Configure reader theme, status bar indicators, screen wake lock, and orientation."
            )
        }
        if (!isEInk) {
            item {
                SettingsBoxedList(
                    title = "Reading Theme",
                    onReset = {
                        val defaults = UserSettings()
                        viewModel.updateSettings { it.copy(readingTheme = defaults.readingTheme) }
                    }
                ) {
                    ModeSelectorSetting(
                        label = "Color Mode",
                        options = listOf("Light", "Sepia", "Dark"),
                        selectedOption = settings.readingTheme,
                        onOptionSelected = { mode ->
                            viewModel.updateSettings { it.copy(readingTheme = mode.lowercase()) }
                        }
                    )
                }
            }
        }
        item {
            SettingsBoxedList(
                title = "Status Bar",
                onReset = {
                    val defaults = UserSettings()
                    viewModel.updateSettings {
                        it.copy(
                            showStatusBar = defaults.showStatusBar,
                            statusBarShowClock = defaults.statusBarShowClock,
                            statusBarShowBattery = defaults.statusBarShowBattery,
                            statusBarShowChapter = defaults.statusBarShowChapter,
                            statusBarShowPageProgress = defaults.statusBarShowPageProgress,
                            statusBarShowPercentage = defaults.statusBarShowPercentage
                        )
                    }
                }
            ) {
                SettingsSwitchRow(
                    title = "Show Status Bar",
                    subtitle = "Display reading progress bar at the edge of the page",
                    checked = settings.showStatusBar,
                    onCheckedChange = { enabled -> viewModel.updateSettings { it.copy(showStatusBar = enabled) } }
                )
                if (settings.showStatusBar) {
                    SettingsRowDivider()
                    SettingsSwitchRow(
                        title = "Clock",
                        checked = settings.statusBarShowClock,
                        onCheckedChange = { enabled -> viewModel.updateSettings { it.copy(statusBarShowClock = enabled) } }
                    )
                    SettingsRowDivider()
                    SettingsSwitchRow(
                        title = "Battery Level",
                        checked = settings.statusBarShowBattery,
                        onCheckedChange = { enabled -> viewModel.updateSettings { it.copy(statusBarShowBattery = enabled) } }
                    )
                    SettingsRowDivider()
                    SettingsSwitchRow(
                        title = "Chapter Title",
                        checked = settings.statusBarShowChapter,
                        onCheckedChange = { enabled -> viewModel.updateSettings { it.copy(statusBarShowChapter = enabled) } }
                    )
                    SettingsRowDivider()
                    SettingsSwitchRow(
                        title = "Page Numbers",
                        checked = settings.statusBarShowPageProgress,
                        onCheckedChange = { enabled -> viewModel.updateSettings { it.copy(statusBarShowPageProgress = enabled) } }
                    )
                    SettingsRowDivider()
                    SettingsSwitchRow(
                        title = "Reading Percentage",
                        checked = settings.statusBarShowPercentage,
                        onCheckedChange = { enabled -> viewModel.updateSettings { it.copy(statusBarShowPercentage = enabled) } }
                    )
                }
            }
        }
        item {
            SettingsBoxedList(
                title = "Screen & Power",
                onReset = {
                    val defaults = UserSettings()
                    viewModel.updateSettings {
                        it.copy(
                            keepScreenOn = defaults.keepScreenOn,
                            screenOrientation = defaults.screenOrientation
                        )
                    }
                }
            ) {
                SettingsSwitchRow(
                    title = "Keep Screen On",
                    subtitle = "Prevent display sleep while reading",
                    checked = settings.keepScreenOn,
                    onCheckedChange = { value -> viewModel.updateSettings { it.copy(keepScreenOn = value) } }
                )
                SettingsRowDivider()
                SettingsComboRow(
                    title = "Screen Orientation",
                    selectedLabel = selectedOrientationLabel,
                    options = orientationOptions,
                    onOptionSelected = { value -> viewModel.updateSettings { it.copy(screenOrientation = value) } }
                )
            }
        }
    }
}
