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
                description = "Global typography, margins, spacing, and text flow. Enabled overrides apply to all books."
            )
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
                            fontWeight = defaults.fontWeight,
                            fontContrast = defaults.fontContrast,
                            translationFontSize = defaults.translationFontSize
                        )
                    }
                }
            ) {
                IntSliderWithDefaultTick(
                    label = "Font Size",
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
                    label = "Min Size",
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
                    label = "Weight",
                    value = settings.fontWeight,
                    valueRange = 100f..900f,
                    onValueChange = { v -> viewModel.updateSettingsFromSlider { it.copy(fontWeight = v) } },
                    displayValue = settings.fontWeight.toString(),
                    defaultValue = 500,
                    step = 10,
                    defaultDisplayValue = "500"
                )
                if (isEInk) {
                    SettingsRowDivider()
                    IntSliderWithDefaultTick(
                        label = "Contrast",
                        value = settings.fontContrast,
                        valueRange = 0f..10f,
                        onValueChange = { v -> viewModel.updateSettingsFromSlider { it.copy(fontContrast = v) } },
                        displayValue = if (settings.fontContrast == 0) "Off" else "+${settings.fontContrast}",
                        defaultValue = 0,
                        step = 1,
                        defaultDisplayValue = "Off"
                    )
                }
                SettingsRowDivider()
                IntSliderWithDefaultTick(
                    label = "Translation",
                    value = settings.translationFontSize,
                    valueRange = 10f..36f,
                    onValueChange = { v -> viewModel.updateSettingsFromSlider { it.copy(translationFontSize = v) } },
                    displayValue = "${settings.translationFontSize} px",
                    defaultValue = 16,
                    step = 1,
                    defaultDisplayValue = "16 px"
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
                    label = "Top",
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
                    label = "Bottom",
                    value = settings.bottomMargin,
                    valueRange = 0f..100f,
                    onValueChange = { v -> viewModel.updateSettingsFromSlider { it.copy(bottomMargin = v) } },
                    displayValue = "${settings.bottomMargin} px",
                    defaultValue = 0,
                    step = 2,
                    defaultDisplayValue = "0 px"
                )
                SettingsRowDivider()
                IntSliderWithDefaultTick(
                    label = "Left",
                    value = settings.leftMargin,
                    valueRange = 0f..100f,
                    onValueChange = { v -> viewModel.updateSettingsFromSlider { it.copy(leftMargin = v) } },
                    displayValue = "${settings.leftMargin} px",
                    defaultValue = 0,
                    step = 2,
                    defaultDisplayValue = "0 px"
                )
                SettingsRowDivider()
                IntSliderWithDefaultTick(
                    label = "Right",
                    value = settings.rightMargin,
                    valueRange = 0f..100f,
                    onValueChange = { v -> viewModel.updateSettingsFromSlider { it.copy(rightMargin = v) } },
                    displayValue = "${settings.rightMargin} px",
                    defaultValue = 0,
                    step = 2,
                    defaultDisplayValue = "0 px"
                )
            }
            SettingsTips("Adds extra global padding around the page viewport. Set to 0 px to use only the book's own margins.")
        }

        item {
            SettingsBoxedList(
                title = "Spacing",
                onReset = {
                    val defaults = UserSettings()
                    viewModel.updateSettings {
                        it.copy(
                            customSpacing = defaults.customSpacing,
                            characterSpacing = defaults.characterSpacing,
                            wordSpacing = defaults.wordSpacing,
                            lineSpacing = defaults.lineSpacing,
                            paragraphSpacing = defaults.paragraphSpacing
                        )
                    }
                }
            ) {
                SettingsSwitchRow(
                    title = "Override Book Spacing",
                    subtitle = "Replace the book's character, word, line, and paragraph spacing",
                    checked = settings.customSpacing,
                    onCheckedChange = { enabled -> viewModel.updateSettings { it.copy(customSpacing = enabled) } }
                )
                if (settings.customSpacing) {
                    SettingsRowDivider()
                    IntSliderWithDefaultTick(
                        label = "Character",
                        value = settings.characterSpacing,
                        valueRange = -5f..20f,
                        onValueChange = { v -> viewModel.updateSettingsFromSlider { it.copy(characterSpacing = v) } },
                        displayValue = "${settings.characterSpacing} px",
                        defaultValue = 0,
                        step = 1,
                        defaultDisplayValue = "0 px"
                    )
                    SettingsRowDivider()
                    IntSliderWithDefaultTick(
                        label = "Word",
                        value = settings.wordSpacing,
                        valueRange = -5f..20f,
                        onValueChange = { v -> viewModel.updateSettingsFromSlider { it.copy(wordSpacing = v) } },
                        displayValue = "${settings.wordSpacing} px",
                        defaultValue = 0,
                        step = 1,
                        defaultDisplayValue = "0 px"
                    )
                    SettingsRowDivider()
                    SliderWithDefaultTick(
                        label = "Line",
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
                        label = "Paragraph",
                        value = settings.paragraphSpacing,
                        valueRange = 0f..24f,
                        onValueChange = { v -> viewModel.updateSettingsFromSlider { it.copy(paragraphSpacing = v) } },
                        displayValue = "${settings.paragraphSpacing} px",
                        defaultValue = 8,
                        step = 2,
                        defaultDisplayValue = "8 px"
                    )
                }
            }
        }

        item {
            SettingsBoxedList(
                title = "Text Flow",
                onReset = {
                    val defaults = UserSettings()
                    viewModel.updateSettings {
                        it.copy(
                            paragraphIndent = defaults.paragraphIndent,
                            customParagraphIndent = defaults.customParagraphIndent,
                            textAlignment = defaults.textAlignment,
                            hyphenation = defaults.hyphenation
                        )
                    }
                }
            ) {
                SettingsSwitchRow(
                    title = "Override First-Line Indent",
                    subtitle = "Replace the book's paragraph first-line indentation",
                    checked = settings.customParagraphIndent,
                    onCheckedChange = { enabled -> viewModel.updateSettings { it.copy(customParagraphIndent = enabled) } }
                )
                if (settings.customParagraphIndent) {
                    SettingsRowDivider()
                    IntSliderWithDefaultTick(
                        label = "Indent",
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
                    subtitle = "Book default preserves the publisher's text alignment",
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
                    subtitle = "Book default preserves the publisher's word hyphenation",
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
    }
}
