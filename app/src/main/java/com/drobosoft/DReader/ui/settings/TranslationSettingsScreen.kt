package com.drobosoft.DReader.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.drobosoft.DReader.data.CustomAiProvider
import com.drobosoft.DReader.data.UserSettings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TranslationSettingsScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit,
    showDebugProvider: Boolean = false,
    onOpenDiagnostics: (() -> Unit)? = null,
    onNavigateSection: (SettingsSection) -> Unit = {},
    listState: LazyListState? = null,
    isPdf: Boolean = false,
    availableSections: List<SettingsSection> = SettingsSection.EpubSections
) {
    val settings by viewModel.settings.collectAsState()
    var providerToDelete by remember { mutableStateOf<CustomAiProvider?>(null) }
    var editingProviderIdState by remember { mutableStateOf<String?>(null) }

    val editingProviderId = editingProviderIdState ?: settings.customAiProviders.firstOrNull()?.id

    // Delete Confirmation Dialog
    providerToDelete?.let { provider ->
        AlertDialog(
            onDismissRequest = { providerToDelete = null },
            confirmButton = {
                TextButton(
                    onClick = {
                        val newList = settings.customAiProviders.filter { it.id != provider.id }
                        val newOrder = settings.orderedCustomAiProviders.map { it.id }.filterNot { it == provider.id }
                        editingProviderIdState = newOrder.firstOrNull()
                        viewModel.updateSettings { s ->
                            s.copy(
                                customAiProviders = newList,
                                translationProviderOrder = newOrder,
                                activeCustomAiProviderId = if (s.activeCustomAiProviderId == provider.id) newOrder.firstOrNull() else s.activeCustomAiProviderId,
                                termExplanationProviderId = if (s.termExplanationProviderId == provider.id) newList.firstOrNull()?.id else s.termExplanationProviderId
                            )
                        }
                        providerToDelete = null
                    }
                ) {
                    Text("DELETE", color = Color.Black, fontWeight = FontWeight.Black)
                }
            },
            dismissButton = {
                TextButton(onClick = { providerToDelete = null }) {
                    Text("CANCEL", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            },
            title = { Text("Delete Provider?", color = Color.Black, fontWeight = FontWeight.Black) },
            text = { Text("Are you sure you want to delete '${provider.name}'?", color = Color.Black) },
            containerColor = Color.White,
            shape = RoundedCornerShape(12.dp),
            tonalElevation = 0.dp
        )
    }
    
    SettingsScreenFrame(
        SettingsSection.Translation,
        onBack,
        onNavigateSection,
        listState = listState,
        availableSections = availableSections
    ) {
                    item { SettingHeader("PARAGRAPH TRANSLATION", onReset = if (isPdf) null else ({
                        val defaults = UserSettings()
                        viewModel.updateSettings { it.copy(showTranslations = defaults.showTranslations, manualTranslation = defaults.manualTranslation, keepTranslationParagraphsTogether = defaults.keepTranslationParagraphsTogether, translationProvider = defaults.translationProvider, longParagraphThreshold = defaults.longParagraphThreshold, translationFontSize = defaults.translationFontSize) }
                    })) }
                    item {
                        SettingsGroupContainer {
                            Column {
                                if (isPdf) {
                                    Text(
                                        text = "Paragraph translation is not available for PDF documents.",
                                        fontSize = 13.sp,
                                        fontStyle = FontStyle.Italic,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.Black,
                                        modifier = Modifier.padding(16.dp)
                                    )
                                } else {
                                    SwitchSetting(
                                        label = "Automatic Translation",
                                        checked = settings.showTranslations,
                                        onCheckedChange = { enabled ->
                                            viewModel.updateSettings { 
                                                it.copy(
                                                    showTranslations = enabled,
                                                    manualTranslation = if (enabled) false else it.manualTranslation
                                                ) 
                                            }
                                        }
                                    )
                                    HorizontalDivider(color = Color.Black, thickness = 0.5.dp)
                                    SwitchSetting(
                                        label = "Manual Translation (Swipe)",
                                        checked = settings.manualTranslation,
                                        onCheckedChange = { enabled ->
                                            viewModel.updateSettings { 
                                                it.copy(
                                                    manualTranslation = enabled,
                                                    showTranslations = if (enabled) false else it.showTranslations
                                                ) 
                                            }
                                        }
                                    )
                                    HorizontalDivider(color = Color.Black, thickness = 0.5.dp)
                                    SwitchSetting(
                                        label = "Keep paragraph and translation together",
                                        checked = settings.keepTranslationParagraphsTogether,
                                        onCheckedChange = { enabled ->
                                            viewModel.updateSettings {
                                                it.copy(keepTranslationParagraphsTogether = enabled)
                                            }
                                        }
                                    )
                                }
                                HorizontalDivider(color = Color.Black, thickness = 0.5.dp)
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = "Translation Provider:",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.Black,
                                            modifier = Modifier.weight(0.45f)
                                        )
                                        Box(modifier = Modifier.weight(0.55f)) {
                                            ProviderSetting(
                                                provider = settings.translationProvider,
                                                onProviderChange = { selected -> viewModel.updateSettings { it.copy(translationProvider = selected) } },
                                                showDebugProvider = showDebugProvider
                                            )
                                        }
                                    }

                                    if (settings.translationProvider.equals("deepl", true)) {
                                        Spacer(Modifier.height(8.dp))
                                        TextFieldSetting(
                                            label = "DeepL / DeepLX Server (empty = default)",
                                            value = settings.deepLServerUrl,
                                            onValueChange = { url -> viewModel.updateSettings { it.copy(deepLServerUrl = url) } },
                                        )
                                        HorizontalDivider(color = Color.Black, thickness = 0.5.dp)
                                        TextFieldSetting(
                                            label = "DeepL API Key (optional)",
                                            value = settings.deepLApiKey,
                                            onValueChange = { key -> viewModel.updateSettings { it.copy(deepLApiKey = key) } },
                                        )
                                    }
                                    if (!settings.translationProvider.equals("google", true)) {
                                        HorizontalDivider(color = Color.Black, thickness = 0.5.dp)
                                        SwitchSetting("Fallback to Google Translate", settings.fallbackToGoogleTranslate) { enabled ->
                                            viewModel.updateSettings { it.copy(fallbackToGoogleTranslate = enabled) }
                                        }
                                    }

                                    if (settings.translationProvider.equals("custom", true)) {
                                        Spacer(Modifier.height(8.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = "Custom AI Profile:",
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.Black,
                                                modifier = Modifier.weight(0.45f)
                                            )
                                            Box(modifier = Modifier.weight(0.55f)) {
                                                var expanded by remember { mutableStateOf(false) }
                                                val activeProvider = settings.activeCustomAiProvider
                                                val displayName = activeProvider?.name ?: "Select Profile"

                                                OutlinedButton(
                                                    onClick = { expanded = true },
                                                    modifier = Modifier.fillMaxWidth(),
                                                    border = BorderStroke(1.5.dp, Color.Black),
                                                    shape = RoundedCornerShape(8.dp),
                                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                                ) {
                                                    Text(
                                                        text = displayName.uppercase(),
                                                        color = Color.Black,
                                                        fontWeight = FontWeight.Black,
                                                        fontSize = 13.sp,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }

                                                DropdownMenu(
                                                    expanded = expanded,
                                                    onDismissRequest = { expanded = false },
                                                    modifier = Modifier.background(Color.White).border(1.5.dp, Color.Black)
                                                ) {
                                                    settings.customAiProviders.forEach { provider ->
                                                        DropdownMenuItem(
                                                            text = { Text(provider.name.uppercase(), color = Color.Black, fontWeight = FontWeight.Bold) },
                                                            onClick = {
                                                                viewModel.updateSettings {
                                                                    val order = (listOf(provider.id) + it.orderedCustomAiProviders.map { item -> item.id }).distinct()
                                                                    it.copy(activeCustomAiProviderId = provider.id, translationProviderOrder = order)
                                                                }
                                                                expanded = false
                                                            }
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                                HorizontalDivider(color = Color.Black, thickness = 0.5.dp)
                                DropdownMenuSettingItem(
                                    label = "Translation Font",
                                    value = settings.translationFontFamily,
                                    options = listOf("Sans-Serif Font", "Serif Font", "Monospace Font"),
                                    onOptionSelected = { font -> viewModel.updateSettings { it.copy(translationFontFamily = font) } }
                                )
                                HorizontalDivider(color = Color.Black, thickness = 0.5.dp)
                                IntSliderWithDefaultTick(
                                    label = "Translation Font Size",
                                    value = settings.translationFontSize,
                                    valueRange = 10f..36f,
                                    onValueChange = { size -> viewModel.updateSettingsFromSlider { it.copy(translationFontSize = size) } },
                                    displayValue = "${settings.translationFontSize} px",
                                    defaultValue = 16,
                                    step = 1,
                                    defaultDisplayValue = "16 px"
                                )
                                HorizontalDivider(color = Color.Black, thickness = 1.dp)
                                Column(modifier = Modifier.padding(16.dp)) {
                                    SliderSetting(
                                        label = "Long Paragraph Split Threshold",
                                        value = settings.longParagraphThreshold.toFloat(),
                                        valueRange = 30f..80f,
                                        onValueChange = { v -> viewModel.updateSettingsFromSlider { it.copy(longParagraphThreshold = v.toInt()) } },
                                        displayValue = "${settings.longParagraphThreshold} words",
                                        defaultValue = 50f,
                                        steps = 9,
                                        stepSize = 5f,
                                        defaultDisplayValue = "50 words"
                                    )
                                }
                            }
                        }
                    }

                    item { SettingHeader("WORD EXPLANATION", onReset = {
                        val defaults = com.drobosoft.DReader.data.UserSettings()
                        viewModel.updateSettings { it.copy(termExplanationProviderId = defaults.termExplanationProviderId, wordExplanationMode = defaults.wordExplanationMode) }
                    }) }
                    item {
                        SettingsGroupContainer {
                            ModeSelectorSetting(
                                label = "Explanation Mode",
                                options = listOf("Hybrid", "AI Only", "Wiktionary Only"),
                                selectedOption = when (settings.wordExplanationMode) {
                                    "ai_only" -> "AI Only"
                                    "wiktionary_only" -> "Wiktionary Only"
                                    else -> "Hybrid"
                                },
                                onOptionSelected = { mode ->
                                    val value = when (mode) {
                                        "AI Only" -> "ai_only"
                                        "Wiktionary Only" -> "wiktionary_only"
                                        else -> "hybrid"
                                    }
                                    viewModel.updateSettings { it.copy(wordExplanationMode = value) }
                                }
                            )
                            if (settings.wordExplanationMode != "wiktionary_only") {
                                HorizontalDivider(color = Color.Black, thickness = 0.5.dp)
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text("AI Provider:", modifier = Modifier.weight(0.4f), fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                        Box(modifier = Modifier.weight(0.6f)) {
                                            var expanded by remember { mutableStateOf(false) }
                                            val selectedId = settings.termExplanationProviderId
                                            
                                            val displayName = when {
                                                selectedId == "none" -> "NONE (Wiktionary)"
                                                selectedId == null -> settings.activeCustomAiProvider?.name ?: "DEFAULT AI"
                                                else -> settings.customAiProviders.find { it.id == selectedId }?.name ?: "UNKNOWN"
                                            }
                                            
                                            OutlinedButton(
                                                onClick = { expanded = true },
                                                modifier = Modifier.fillMaxWidth(),
                                                border = BorderStroke(1.5.dp, Color.Black),
                                                shape = RoundedCornerShape(8.dp),
                                                contentPadding = PaddingValues(horizontal = 8.dp)
                                            ) {
                                                Text(
                                                    text = displayName.uppercase(), 
                                                    color = Color.Black,
                                                    fontWeight = FontWeight.Black,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            
                                            DropdownMenu(
                                                expanded = expanded,
                                                onDismissRequest = { expanded = false },
                                                modifier = Modifier.background(Color.White).border(1.5.dp, Color.Black)
                                            ) {
                                                DropdownMenuItem(
                                                    text = { Text("NONE (Wiktionary only)", color = Color.Black, fontWeight = FontWeight.Bold) },
                                                    onClick = {
                                                        viewModel.updateSettings { it.copy(termExplanationProviderId = "none") }
                                                        expanded = false
                                                    }
                                                )
                                                HorizontalDivider(color = Color.Black, thickness = 1.dp)
                                                settings.customAiProviders.forEach { provider ->
                                                    DropdownMenuItem(
                                                        text = { Text(provider.name.uppercase(), color = Color.Black, fontWeight = FontWeight.Bold) },
                                                        onClick = {
                                                            viewModel.updateSettings { it.copy(termExplanationProviderId = provider.id) }
                                                            expanded = false
                                                        }
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item { SettingHeader("LANGUAGES", onReset = {
                        val defaults = com.drobosoft.DReader.data.UserSettings()
                        viewModel.updateSettings { it.copy(sourceLanguage = defaults.sourceLanguage, targetLanguage = defaults.targetLanguage) }
                    }) }
                    item {
                        SettingsGroupContainer {
                            Column(modifier = Modifier.padding(16.dp)) {
                                TextFieldSetting("Source Language", settings.sourceLanguage) { value ->
                                    viewModel.updateSettings { it.copy(sourceLanguage = value) }
                                }
                                HorizontalDivider(color = Color.Black, thickness = 0.5.dp)
                                TextFieldSetting("Target Language", settings.targetLanguage) { value ->
                                    viewModel.updateSettings { it.copy(targetLanguage = value) }
                                }
                            }
                            HorizontalDivider(color = Color.Black, thickness = 0.5.dp)
                            SwitchSetting("Auto-detect source", settings.sourceLanguage.equals("auto", true)) { enabled ->
                                viewModel.updateSettings { it.copy(sourceLanguage = if (enabled) "auto" else "en") }
                            }
                        }
                    }

                    item { SettingHeader("CUSTOM AI PROVIDERS", onReset = {
                        val defaults = com.drobosoft.DReader.data.CustomAiProvider()
                        viewModel.updateSettings { state ->
                            state.copy(
                                temperature = 0.2f,
                                customAiProviders = state.customAiProviders.map { profile ->
                                    if (profile.id == editingProviderId) profile.copy(url = defaults.url, model = defaults.model) else profile
                                }
                            )
                        }
                    }) }
                    item {
                        SettingsGroupContainer {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Translation Fallback Order", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                settings.orderedCustomAiProviders.forEachIndexed { index, provider ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth().height(48.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("${index + 1}. ${provider.name}", modifier = Modifier.weight(1f), color = Color.Black, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(if (index == 0) "PRIMARY" else "BACKUP", color = Color.DarkGray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        IconButton(
                                            enabled = index > 0,
                                            onClick = {
                                                val order = settings.orderedCustomAiProviders.map { it.id }.toMutableList()
                                                val moved = order.removeAt(index)
                                                order.add(index - 1, moved)
                                                viewModel.updateSettings { it.copy(translationProviderOrder = order, activeCustomAiProviderId = order.firstOrNull()) }
                                            }
                                        ) {
                                            Icon(Icons.Default.KeyboardArrowUp, "Move ${provider.name} earlier", tint = Color.Black)
                                        }
                                        IconButton(
                                            enabled = index < settings.orderedCustomAiProviders.lastIndex,
                                            onClick = {
                                                val order = settings.orderedCustomAiProviders.map { it.id }.toMutableList()
                                                val moved = order.removeAt(index)
                                                order.add(index + 1, moved)
                                                viewModel.updateSettings { it.copy(translationProviderOrder = order, activeCustomAiProviderId = order.firstOrNull()) }
                                            }
                                        ) {
                                            Icon(Icons.Default.KeyboardArrowDown, "Move ${provider.name} later", tint = Color.Black)
                                        }
                                    }
                                }
                                HorizontalDivider(color = Color.Black, thickness = 0.5.dp, modifier = Modifier.padding(vertical = 8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text("Configure Profile:", modifier = Modifier.weight(0.4f), fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                    Box(modifier = Modifier.weight(0.6f)) {
                                        var expanded by remember { mutableStateOf(false) }
                                        val editingProvider = settings.customAiProviders.find { it.id == editingProviderId } ?: settings.customAiProviders.firstOrNull()
                                        val displayName = editingProvider?.name ?: "Select Profile"

                                        OutlinedButton(
                                            onClick = { expanded = true },
                                            modifier = Modifier.fillMaxWidth(),
                                            border = BorderStroke(1.5.dp, Color.Black),
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text(displayName.uppercase(), color = Color.Black, fontWeight = FontWeight.Black, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }

                                        DropdownMenu(
                                            expanded = expanded,
                                            onDismissRequest = { expanded = false },
                                            modifier = Modifier.background(Color.White).border(1.5.dp, Color.Black)
                                        ) {
                                            settings.customAiProviders.forEach { provider ->
                                                DropdownMenuItem(
                                                    text = { Text(provider.name.uppercase(), color = Color.Black, fontWeight = FontWeight.Bold) },
                                                    onClick = {
                                                        editingProviderIdState = provider.id
                                                        expanded = false
                                                    }
                                                )
                                            }
                                        }
                                    }

                                    if (settings.customAiProviders.size < 3) {
                                        IconButton(
                                            onClick = {
                                                val newProvider = CustomAiProvider(name = "Provider ${settings.customAiProviders.size + 1}")
                                                editingProviderIdState = newProvider.id
                                                viewModel.updateSettings {
                                                    it.copy(
                                                        customAiProviders = it.customAiProviders + newProvider
                                                    )
                                                }
                                            },
                                            modifier = Modifier.border(1.5.dp, Color.Black, RoundedCornerShape(8.dp))
                                        ) {
                                            Icon(Icons.Default.Add, "Add Provider", tint = Color.Black)
                                        }
                                    }
                                }

                                val editingProvider = settings.customAiProviders.find { it.id == editingProviderId } ?: settings.customAiProviders.firstOrNull()
                                if (editingProvider != null) {
                                    HorizontalDivider(color = Color.Black, thickness = 0.5.dp, modifier = Modifier.padding(vertical = 12.dp))

                                    TextFieldSetting("Provider Name", editingProvider.name) { name ->
                                        viewModel.updateSettings { s ->
                                            s.copy(customAiProviders = s.customAiProviders.map {
                                                if (it.id == editingProvider.id) it.copy(name = name) else it
                                            })
                                        }
                                    }
                                    HorizontalDivider(color = Color.Black, thickness = 0.5.dp)
                                    TextFieldSetting("API URL", editingProvider.url) { url ->
                                        viewModel.updateSettings { s ->
                                            s.copy(customAiProviders = s.customAiProviders.map {
                                                if (it.id == editingProvider.id) it.copy(url = url) else it
                                            })
                                        }
                                    }
                                    HorizontalDivider(color = Color.Black, thickness = 0.5.dp)
                                    TextFieldSetting("Model Name", editingProvider.model) { model ->
                                        viewModel.updateSettings { s ->
                                            s.copy(customAiProviders = s.customAiProviders.map {
                                                if (it.id == editingProvider.id) it.copy(model = model) else it
                                            })
                                        }
                                    }
                                    HorizontalDivider(color = Color.Black, thickness = 0.5.dp)
                                    TextFieldSetting("API Key", editingProvider.apiKey, isPassword = true) { key ->
                                        viewModel.updateSettings { s ->
                                            s.copy(customAiProviders = s.customAiProviders.map {
                                                if (it.id == editingProvider.id) it.copy(apiKey = key) else it
                                            })
                                        }
                                    }

                                    HorizontalDivider(color = Color.Black, thickness = 0.5.dp, modifier = Modifier.padding(vertical = 12.dp))

                                    SliderSetting(
                                        label = "Temperature",
                                        value = settings.temperature,
                                        valueRange = 0f..1f,
                                        onValueChange = { v -> viewModel.updateSettingsFromSlider { it.copy(temperature = v) } },
                                        displayValue = "%.1f".format(settings.temperature),
                                        defaultValue = 0.2f,
                                        steps = 9,
                                        stepSize = 0.1f,
                                        defaultDisplayValue = "0.2"
                                    )

                                    if (settings.customAiProviders.size > 1) {
                                        Spacer(Modifier.height(8.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.End
                                        ) {
                                            TextButton(
                                                onClick = { providerToDelete = editingProvider },
                                                colors = ButtonDefaults.textButtonColors(contentColor = Color.Black)
                                            ) {
                                                Icon(Icons.Default.Delete, null, tint = Color.Black)
                                                Spacer(Modifier.width(4.dp))
                                                Text("DELETE PROVIDER", fontWeight = FontWeight.Black)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (showDebugProvider && onOpenDiagnostics != null) {
                        item { Spacer(Modifier.height(16.dp)) }
                        item {
                            OutlinedButton(
                                onClick = onOpenDiagnostics, 
                                modifier = Modifier.fillMaxWidth(),
                                border = BorderStroke(1.5.dp, Color.Black),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("TRANSLATION DIAGNOSTICS", color = Color.Black, fontWeight = FontWeight.Black)
                            }
                        }
                    }

                    item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}
