package com.drobosoft.DReader.ui.settings

import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.drobosoft.DReader.data.UserSettings

internal fun LazyListScope.fontSettingsSection(
    settings: UserSettings,
    viewModel: SettingsViewModel
) {
    item {
        SettingHeader("FONT FAMILY", onReset = {
            val defaults = UserSettings()
            viewModel.updateSettings {
                it.copy(
                    fontFamily = defaults.fontFamily,
                    translationFontFamily = defaults.translationFontFamily,
                    serifFont = defaults.serifFont,
                    sansSerifFont = defaults.sansSerifFont,
                    monospaceFont = defaults.monospaceFont
                )
            }
        })
    }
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

    item {
        SettingHeader("FONT FACE", onReset = {
            val defaults = UserSettings()
            viewModel.updateSettings {
                it.copy(
                    serifFont = defaults.serifFont,
                    sansSerifFont = defaults.sansSerifFont,
                    monospaceFont = defaults.monospaceFont
                )
            }
        })
    }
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
}
