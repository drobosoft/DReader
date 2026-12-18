package com.drobosoft.DReader.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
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
        if (!isEInk) {
            item {
                SettingHeader("READING THEME", onReset = {
                    val defaults = UserSettings()
                    viewModel.updateSettings { it.copy(readingTheme = defaults.readingTheme) }
                })
            }
            item {
                SettingsGroupContainer {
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
            SettingHeader("FONT SIZE & WEIGHT", onReset = {
                        val defaults = UserSettings()
                        viewModel.updateSettings { it.copy(fontSize = defaults.fontSize, minFontSize = defaults.minFontSize, fontWeight = defaults.fontWeight) }
                    }) }
                    item {
                        SettingsGroupContainer {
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
                            HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f), thickness = 0.5.dp)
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

                    item { SettingHeader("FONT FAMILY", onReset = {
                        val defaults = UserSettings()
                        viewModel.updateSettings { it.copy(fontFamily = defaults.fontFamily, translationFontFamily = defaults.translationFontFamily, serifFont = defaults.serifFont, sansSerifFont = defaults.sansSerifFont, monospaceFont = defaults.monospaceFont) }
                    }) }
                    item {
                        SettingsGroupContainer {
                            DropdownMenuSettingItem(
                                label = "Default Font",
                                value = settings.fontFamily,
                                options = listOf("Original Book Font", "Sans-Serif Font", "Serif Font", "Monospace Font"),
                                onOptionSelected = { font -> viewModel.updateSettings { it.copy(fontFamily = font) } }
                            )
                            HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f), thickness = 0.5.dp)
                            DropdownMenuSettingItem(
                                label = "Translation Font",
                                value = settings.translationFontFamily,
                                options = listOf("Sans-Serif Font", "Serif Font", "Monospace Font"),
                                onOptionSelected = { font -> viewModel.updateSettings { it.copy(translationFontFamily = font) } }
                            )
                        }
                    }

                    item { SettingHeader("FONT FACE", onReset = {
                        val defaults = UserSettings()
                        viewModel.updateSettings { it.copy(serifFont = defaults.serifFont, sansSerifFont = defaults.sansSerifFont, monospaceFont = defaults.monospaceFont) }
                    }) }
                    item {
                        SettingsGroupContainer {
                            DropdownMenuSettingItem(
                                label = "Serif Font",
                                value = settings.serifFont,
                                options = listOf("Bitter", "Georgia", "Merriweather", "Times New Roman", "Lora"),
                                onOptionSelected = { font -> viewModel.updateSettings { it.copy(serifFont = font) } }
                            )
                            HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f), thickness = 0.5.dp)
                            DropdownMenuSettingItem(
                                label = "Sans-Serif Font",
                                value = settings.sansSerifFont,
                                options = listOf("Roboto", "Open Sans", "Arial", "Helvetica", "Lato"),
                                onOptionSelected = { font -> viewModel.updateSettings { it.copy(sansSerifFont = font) } }
                            )
                            HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f), thickness = 0.5.dp)
                            DropdownMenuSettingItem(
                                label = "Monospace Font",
                                value = settings.monospaceFont,
                                options = listOf("Consolas", "Courier New", "Fira Code", "Monaco"),
                                onOptionSelected = { font -> viewModel.updateSettings { it.copy(monospaceFont = font) } }
                            )
                        }
                    }

                    item { SettingHeader("PAGE MARGINS", onReset = {
                        val defaults = UserSettings()
                        viewModel.updateSettings { it.copy(margin = defaults.margin, leftMargin = defaults.leftMargin, rightMargin = defaults.rightMargin, topMargin = defaults.topMargin, bottomMargin = defaults.bottomMargin) }
                    }) }
                    item {
                        SettingsGroupContainer {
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
                            HorizontalDivider(color = Color.Black, thickness = 1.dp)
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
                            HorizontalDivider(color = Color.Black, thickness = 1.dp)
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
                            HorizontalDivider(color = Color.Black, thickness = 1.dp)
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

                    item { SettingHeader("TEXT FLOW", onReset = {
                        val defaults = UserSettings()
                        viewModel.updateSettings { it.copy(lineSpacing = defaults.lineSpacing, paragraphIndent = defaults.paragraphIndent, customParagraphIndent = defaults.customParagraphIndent, textAlignment = defaults.textAlignment, hyphenation = defaults.hyphenation) }
                    }) }
                    item {
                        SettingsGroupContainer {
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
                            HorizontalDivider(color = Color.Black, thickness = 1.dp)
                            SwitchSetting(
                                label = "Custom First-Line Indent",
                                checked = settings.customParagraphIndent,
                                onCheckedChange = { enabled -> viewModel.updateSettings { it.copy(customParagraphIndent = enabled) } }
                            )
                            if (settings.customParagraphIndent) {
                                HorizontalDivider(color = Color.Black, thickness = 1.dp)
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
                            HorizontalDivider(color = Color.Black, thickness = 1.dp)
                            DropdownMenuSettingItem(
                                label = "Justification",
                                value = when (settings.textAlignment) { "justify" -> "Justified"; "left" -> "Left"; else -> "Book default" },
                                options = listOf("Book default", "Justified", "Left"),
                                onOptionSelected = { alignment -> viewModel.updateSettings { it.copy(textAlignment = when (alignment) { "Justified" -> "justify"; "Left" -> "left"; else -> "book" }) } }
                            )
                            HorizontalDivider(color = Color.Black, thickness = 1.dp)
                            DropdownMenuSettingItem(
                                label = "Hyphenation",
                                value = when (settings.hyphenation) { "auto" -> "Automatic"; "none" -> "Off"; else -> "Book default" },
                                options = listOf("Book default", "Automatic", "Off"),
                                onOptionSelected = { mode -> viewModel.updateSettings { it.copy(hyphenation = when (mode) { "Automatic" -> "auto"; "Off" -> "none"; else -> "book" }) } }
                            )
                        }
                    }
    }
}
