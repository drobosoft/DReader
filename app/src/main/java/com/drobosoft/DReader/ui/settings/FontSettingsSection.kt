package com.drobosoft.DReader.ui.settings

import androidx.compose.foundation.lazy.LazyListScope
import com.drobosoft.DReader.data.UserSettings

internal fun LazyListScope.fontSettingsSection(
    settings: UserSettings,
    viewModel: SettingsViewModel
) {
    item {
        SettingsBoxedList(
            title = "Font Family",
            onReset = {
                val defaults = UserSettings()
                viewModel.updateSettings {
                    it.copy(
                        fontFamily = defaults.fontFamily,
                        overrideBookFont = defaults.overrideBookFont,
                        translationFontFamily = defaults.translationFontFamily,
                        serifFont = defaults.serifFont,
                        sansSerifFont = defaults.sansSerifFont,
                        monospaceFont = defaults.monospaceFont
                    )
                }
            }
        ) {
            SettingsSwitchRow(
                title = "Override Book Font",
                subtitle = "Use your selected font instead of the book's embedded font",
                checked = settings.overrideBookFont,
                onCheckedChange = { enabled -> viewModel.updateSettings { it.copy(overrideBookFont = enabled) } }
            )
            if (settings.overrideBookFont) {
                SettingsRowDivider()
                SettingsComboRow(
                    title = "Default Font",
                    subtitle = "Global font family applied to body text",
                    selectedLabel = settings.fontFamily,
                    options = listOf(
                        "Original Book Font" to "Original Book Font",
                        "Sans-Serif Font" to "Sans-Serif Font",
                        "Serif Font" to "Serif Font",
                        "Monospace Font" to "Monospace Font"
                    ),
                    onOptionSelected = { font -> viewModel.updateSettings { it.copy(fontFamily = font) } }
                )
            }
            SettingsRowDivider()
            SettingsComboRow(
                title = "Translation Font",
                subtitle = "Font family used for inline translations",
                selectedLabel = settings.translationFontFamily,
                options = listOf(
                    "Sans-Serif Font" to "Sans-Serif Font",
                    "Serif Font" to "Serif Font",
                    "Monospace Font" to "Monospace Font"
                ),
                onOptionSelected = { font -> viewModel.updateSettings { it.copy(translationFontFamily = font) } }
            )
        }
    }

    item {
        SettingsBoxedList(
            title = "Font Face",
            onReset = {
                val defaults = UserSettings()
                viewModel.updateSettings {
                    it.copy(
                        serifFont = defaults.serifFont,
                        sansSerifFont = defaults.sansSerifFont,
                        monospaceFont = defaults.monospaceFont
                    )
                }
            }
        ) {
            SettingsComboRow(
                title = "Serif Font",
                selectedLabel = settings.serifFont,
                options = listOf("Bitter", "Georgia", "Merriweather", "Times New Roman", "Lora").map { it to it },
                onOptionSelected = { font -> viewModel.updateSettings { it.copy(serifFont = font) } }
            )
            SettingsRowDivider()
            SettingsComboRow(
                title = "Sans-Serif Font",
                selectedLabel = settings.sansSerifFont,
                options = listOf("Roboto", "Open Sans", "Arial", "Helvetica", "Lato").map { it to it },
                onOptionSelected = { font -> viewModel.updateSettings { it.copy(sansSerifFont = font) } }
            )
            SettingsRowDivider()
            SettingsComboRow(
                title = "Monospace Font",
                selectedLabel = settings.monospaceFont,
                options = listOf("Consolas", "Courier New", "Fira Code", "Monaco").map { it to it },
                onOptionSelected = { font -> viewModel.updateSettings { it.copy(monospaceFont = font) } }
            )
        }
        SettingsTips("Applies globally when Override Book Font is enabled or when a book uses a generic font family.")
    }
}
