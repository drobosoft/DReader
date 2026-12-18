package com.drobosoft.DReader.ui.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.drobosoft.DReader.data.UserSettings
import com.drobosoft.DReader.ui.utils.CustomFontManager

internal fun LazyListScope.fontSettingsSection(
    settings: UserSettings,
    viewModel: SettingsViewModel
) {
    item {
        val context = LocalContext.current
        var customFonts by remember { mutableStateOf(CustomFontManager.listCustomFonts(context)) }
        var importError by remember { mutableStateOf<String?>(null) }

        val fontPickerLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.OpenDocument()
        ) { uri ->
            if (uri != null) {
                CustomFontManager.importFont(context, uri)
                    .onSuccess { imported ->
                        customFonts = CustomFontManager.listCustomFonts(context)
                        importError = null
                        viewModel.updateSettings { it.copy(fontFamily = imported.displayName) }
                    }
                    .onFailure { error ->
                        importError = error.message ?: "Failed to import font."
                    }
            }
        }

        val defaultFontOptions = buildList {
            add("Original Book Font" to "Original Book Font")
            add("Sans-Serif Font" to "Sans-Serif Font")
            add("Serif Font" to "Serif Font")
            add("Monospace Font" to "Monospace Font")
            customFonts.forEach { entry ->
                add(entry.displayName to "${entry.displayName} (Custom)")
            }
        }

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
            SettingsComboRow(
                title = "Default Font",
                selectedLabel = settings.fontFamily,
                options = defaultFontOptions,
                onOptionSelected = { font -> viewModel.updateSettings { it.copy(fontFamily = font) } }
            )
            SettingsRowDivider()
            SettingsSwitchRow(
                title = "Override Book Font",
                subtitle = "Force selected font even if EPUB specifies its own",
                checked = settings.overrideBookFont,
                onCheckedChange = { enabled -> viewModel.updateSettings { it.copy(overrideBookFont = enabled) } }
            )
            SettingsRowDivider()
            SettingsComboRow(
                title = "Translation Font",
                selectedLabel = settings.translationFontFamily,
                options = listOf(
                    "Sans-Serif Font" to "Sans-Serif Font",
                    "Serif Font" to "Serif Font",
                    "Monospace Font" to "Monospace Font"
                ),
                onOptionSelected = { font -> viewModel.updateSettings { it.copy(translationFontFamily = font) } }
            )
        }

        SettingsBoxedList(title = "Custom Fonts") {
            SettingsActionRow(
                title = "Import .ttf / .otf Font",
                subtitle = "Add a local font file for reading",
                leadingIcon = Icons.Default.Add,
                onClick = {
                    importError = null
                    fontPickerLauncher.launch(
                        arrayOf(
                            "font/ttf",
                            "font/otf",
                            "application/x-font-ttf",
                            "application/x-font-opentype",
                            "application/octet-stream"
                        )
                    )
                }
            )
            customFonts.forEach { entry ->
                SettingsRowDivider()
                val isSelected = settings.fontFamily.equals(entry.displayName, ignoreCase = true)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .clickable {
                            viewModel.updateSettings { it.copy(fontFamily = entry.displayName) }
                        }
                        .padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = entry.displayName,
                            fontSize = 14.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = Color.Black,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isSelected) "Active · ${entry.fileName}" else entry.fileName,
                            fontSize = 12.sp,
                            color = Color.DarkGray,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = {
                            if (CustomFontManager.deleteFont(context, entry.fileName)) {
                                customFonts = CustomFontManager.listCustomFonts(context)
                                if (isSelected) {
                                    viewModel.updateSettings { it.copy(fontFamily = "Original Book Font") }
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete ${entry.displayName}",
                            tint = Color.Black,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        if (!importError.isNullOrBlank()) {
            SettingsTips(importError.orEmpty())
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
    }
}
