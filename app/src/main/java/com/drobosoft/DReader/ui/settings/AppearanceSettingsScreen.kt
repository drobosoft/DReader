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
fun AppearanceSettingsScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit,
    onNavigateSection: (SettingsSection) -> Unit = {},
    listState: LazyListState? = null,
    availableSections: List<SettingsSection> = SettingsSection.EpubSections
) {
    val settings by viewModel.settings.collectAsState()
    val isEInk = remember { EInkManager.isEInkDevice() }

    SettingsScreenFrame(
        SettingsSection.Appearance,
        onBack,
        onNavigateSection,
        listState = listState,
        availableSections = availableSections
    ) {
        item {
            SettingsPanelIntro(
                title = "Type & Layout",
                description = "Customize fonts, spacing, margins, paragraph flow, and reading status bar."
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
                title = "Font Size & Weight",
                onReset = {
                    val defaults = UserSettings()
                    viewModel.updateSettings {
                        it.copy(
                            fontSize = defaults.fontSize,
                            minFontSize = defaults.minFontSize,
                            fontWeight = defaults.fontWeight
                        )
                    }
                }
            ) {
                IntSliderWithDefaultTick(
                    label = "Default Font Size",
                    value = settings.fontSize,
                    valueRange = 12f..48f,
                    onValueChange = { v -> viewModel.updateSettingsFromSlider { it.copy(fontSize = v) } },
                    displayValue = "${settings.fontSize} px",
                    defaultValue = 18,
                    step = 1,
                    defaultDisplayValue = "18 px"
                )
                SettingsRowDivider()
                IntSliderWithDefaultTick(
                    label = "Minimum Font Size",
                    value = settings.minFontSize,
                    valueRange = 8f..24f,
                    onValueChange = { v -> viewModel.updateSettingsFromSlider { it.copy(minFontSize = v) } },
                    displayValue = "${settings.minFontSize} px",
                    defaultValue = 8,
                    step = 1,
                    defaultDisplayValue = "8 px"
                )
                SettingsRowDivider()
                IntSliderWithDefaultTick(
                    label = "Font Weight",
                    value = settings.fontWeight,
                    valueRange = 100f..900f,
                    onValueChange = { v -> viewModel.updateSettingsFromSlider { it.copy(fontWeight = v) } },
                    displayValue = settings.fontWeight.toString(),
                    defaultValue = 400,
                    step = 100,
                    defaultDisplayValue = "400"
                )
            }
        }

        fontSettingsSection(settings, viewModel)

        item {
            SettingsBoxedList(
                title = "Page Margins",
                onReset = {
                    val defaults = UserSettings()
                    viewModel.updateSettings {
                        it.copy(
                            margin = defaults.margin,
                            leftMargin = defaults.leftMargin,
                            rightMargin = defaults.rightMargin,
                            topMargin = defaults.topMargin,
                            bottomMargin = defaults.bottomMargin
                        )
                    }
                }
            ) {
                IntSliderWithDefaultTick(
                    label = "Left Margin",
                    value = settings.leftMargin,
                    valueRange = 0f..100f,
                    onValueChange = { v -> viewModel.updateSettingsFromSlider { it.copy(leftMargin = v) } },
                    displayValue = "${settings.leftMargin} px",
                    defaultValue = 16,
                    step = 2,
                    defaultDisplayValue = "16 px"
                )
                SettingsRowDivider()
                IntSliderWithDefaultTick(
                    label = "Right Margin",
                    value = settings.rightMargin,
                    valueRange = 0f..100f,
                    onValueChange = { v -> viewModel.updateSettingsFromSlider { it.copy(rightMargin = v) } },
                    displayValue = "${settings.rightMargin} px",
                    defaultValue = 16,
                    step = 2,
                    defaultDisplayValue = "16 px"
                )
                SettingsRowDivider()
                IntSliderWithDefaultTick(
                    label = "Top Margin",
                    value = settings.topMargin,
                    valueRange = 0f..100f,
                    onValueChange = { v -> viewModel.updateSettingsFromSlider { it.copy(topMargin = v) } },
                    displayValue = "${settings.topMargin} px",
                    defaultValue = 0,
                    step = 2,
                    defaultDisplayValue = "0 px"
                )
                SettingsRowDivider()
                IntSliderWithDefaultTick(
                    label = "Bottom Margin",
                    value = settings.bottomMargin,
                    valueRange = 0f..100f,
                    onValueChange = { v -> viewModel.updateSettingsFromSlider { it.copy(bottomMargin = v) } },
                    displayValue = "${settings.bottomMargin} px",
                    defaultValue = 0,
                    step = 2,
                    defaultDisplayValue = "0 px"
                )
            }
        }

        item {
            SettingsBoxedList(
                title = "Text Flow",
                onReset = {
                    val defaults = UserSettings()
                    viewModel.updateSettings {
                        it.copy(
                            lineSpacing = defaults.lineSpacing,
                            paragraphSpacing = defaults.paragraphSpacing,
                            paragraphIndent = defaults.paragraphIndent,
                            customParagraphIndent = defaults.customParagraphIndent,
                            textAlignment = defaults.textAlignment,
                            hyphenation = defaults.hyphenation
                        )
                    }
                }
            ) {
                SliderWithDefaultTick(
                    label = "Line Spacing",
                    value = settings.lineSpacing,
                    onValueChange = { v -> viewModel.updateSettingsFromSlider { it.copy(lineSpacing = v) } },
                    valueRange = 0.8f..3.0f,
                    displayValue = "%.1f".format(settings.lineSpacing),
                    defaultValue = 1.2f,
                    steps = 21,
                    stepSize = 0.1f,
                    defaultDisplayValue = "1.2"
                )
                SettingsRowDivider()
                IntSliderWithDefaultTick(
                    label = "Paragraph Spacing",
                    value = settings.paragraphSpacing,
                    valueRange = 0f..24f,
                    onValueChange = { v -> viewModel.updateSettingsFromSlider { it.copy(paragraphSpacing = v) } },
                    displayValue = "${settings.paragraphSpacing} px",
                    defaultValue = 8,
                    step = 2,
                    defaultDisplayValue = "8 px"
                )
                SettingsRowDivider()
                SettingsSwitchRow(
                    title = "Custom First-Line Indent",
                    subtitle = "Override the book's paragraph indentation",
                    checked = settings.customParagraphIndent,
                    onCheckedChange = { enabled -> viewModel.updateSettings { it.copy(customParagraphIndent = enabled) } }
                )
                if (settings.customParagraphIndent) {
                    SettingsRowDivider()
                    IntSliderWithDefaultTick(
                        label = "Paragraph Indent",
                        value = settings.paragraphIndent,
                        valueRange = 0f..48f,
                        onValueChange = { value -> viewModel.updateSettingsFromSlider { it.copy(paragraphIndent = value) } },
                        displayValue = "${settings.paragraphIndent} px",
                        defaultValue = 24,
                        step = 2,
                        defaultDisplayValue = "24 px"
                    )
                }
                SettingsRowDivider()
                SettingsComboRow(
                    title = "Justification",
                    selectedLabel = when (settings.textAlignment) {
                        "justify" -> "Justified"
                        "left" -> "Left"
                        else -> "Book default"
                    },
                    options = listOf(
                        "book" to "Book default",
                        "justify" to "Justified",
                        "left" to "Left"
                    ),
                    onOptionSelected = { alignment ->
                        viewModel.updateSettings { it.copy(textAlignment = alignment) }
                    }
                )
                SettingsRowDivider()
                SettingsComboRow(
                    title = "Hyphenation",
                    selectedLabel = when (settings.hyphenation) {
                        "auto" -> "Automatic"
                        "none" -> "Off"
                        else -> "Book default"
                    },
                    options = listOf(
                        "book" to "Book default",
                        "auto" to "Automatic",
                        "none" to "Off"
                    ),
                    onOptionSelected = { mode ->
                        viewModel.updateSettings { it.copy(hyphenation = mode) }
                    }
                )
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
    }
}
