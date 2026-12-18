package com.drobosoft.DReader.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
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

    providerToDelete?.let { provider ->
        DeleteCustomAiProviderDialog(
            provider = provider,
            onConfirmDelete = {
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
            },
            onDismiss = { providerToDelete = null }
        )
    }

    val providerOptions = buildList {
        add("google" to "Google Translate")
        add("deepl" to "DeepL (Oneshot)")
        add("deepl_custom" to "DeepL (Server / DeepLX)")
        add("custom" to "Custom AI")
        if (showDebugProvider) add("debug_fake" to "Debug Fake")
    }
    val selectedProviderLabel = providerOptions
        .firstOrNull { it.first.equals(settings.translationProvider, ignoreCase = true) }
        ?.second ?: "Google Translate"

    val explanationModeOptions = listOf(
        "hybrid" to "Hybrid (Wiktionary + AI)",
        "ai_only" to "AI Only",
        "wiktionary_only" to "Wiktionary Only"
    )
    val selectedExplanationModeLabel = explanationModeOptions
        .firstOrNull { it.first == settings.wordExplanationMode }
        ?.second ?: "Hybrid (Wiktionary + AI)"

    SettingsScreenFrame(
        SettingsSection.Translation,
        onBack,
        onNavigateSection,
        listState = listState,
        availableSections = availableSections
    ) {
        item {
            SettingsPanelIntro(
                title = "Translation & Dictionary",
                description = "Configure paragraph translation, DeepL/DeepLX, Word Explanation, and AI fallback."
            )
        }

        item {
            SettingsBoxedList(
                title = "Paragraph Translation",
                onReset = if (isPdf) null else ({
                    val defaults = UserSettings()
                    viewModel.updateSettings {
                        it.copy(
                            showTranslations = defaults.showTranslations,
                            manualTranslation = defaults.manualTranslation,
                            keepTranslationParagraphsTogether = defaults.keepTranslationParagraphsTogether,
                            translationProvider = defaults.translationProvider,
                            fallbackToGoogleTranslate = defaults.fallbackToGoogleTranslate,
                            longParagraphThreshold = defaults.longParagraphThreshold,
                            translationFontSize = defaults.translationFontSize
                        )
                    }
                })
            ) {
                if (isPdf) {
                    Text(
                        text = "Paragraph translation is not available for PDF documents.",
                        fontSize = 13.sp,
                        fontStyle = FontStyle.Italic,
                        color = Color.DarkGray,
                        modifier = Modifier.padding(14.dp)
                    )
                } else {
                    SettingsSwitchRow(
                        title = "Automatic Translation",
                        subtitle = "Translate visible paragraphs automatically",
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
                    SettingsRowDivider()
                    SettingsSwitchRow(
                        title = "Manual Translation (Swipe)",
                        subtitle = "Translate individual paragraphs on demand",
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
                    SettingsRowDivider()
                    SettingsSwitchRow(
                        title = "Keep Paragraph & Translation Together",
                        subtitle = "Avoid splitting original and translation across pages",
                        checked = settings.keepTranslationParagraphsTogether,
                        onCheckedChange = { enabled ->
                            viewModel.updateSettings { it.copy(keepTranslationParagraphsTogether = enabled) }
                        }
                    )
                }

                SettingsRowDivider()
                SettingsComboRow(
                    title = "Primary Provider",
                    subtitle = if (settings.translationProvider.equals("custom", true) && settings.orderedCustomAiProviders.isNotEmpty()) {
                        "Chain: " + settings.orderedCustomAiProviders.joinToString(" → ") { it.name }
                    } else null,
                    selectedLabel = selectedProviderLabel,
                    options = providerOptions,
                    onOptionSelected = { selected ->
                        viewModel.updateSettings { it.copy(translationProvider = selected) }
                    }
                )

                if (settings.translationProvider.equals("deepl_custom", true)) {
                    SettingsRowDivider()
                    TextFieldSetting(
                        label = "DeepL / DeepLX Server URL",
                        value = settings.deepLServerUrl,
                        onValueChange = { url -> viewModel.updateSettings { it.copy(deepLServerUrl = url) } }
                    )
                    SettingsRowDivider()
                    TextFieldSetting(
                        label = "DeepL API Key (optional)",
                        value = settings.deepLApiKey,
                        isPassword = true,
                        onValueChange = { key -> viewModel.updateSettings { it.copy(deepLApiKey = key) } }
                    )
                }

                if (!settings.translationProvider.equals("google", true)) {
                    SettingsRowDivider()
                    SettingsSwitchRow(
                        title = "Fallback to Google Translate",
                        subtitle = "Use Google Translate if primary provider fails",
                        checked = settings.fallbackToGoogleTranslate,
                        onCheckedChange = { enabled ->
                            viewModel.updateSettings { it.copy(fallbackToGoogleTranslate = enabled) }
                        }
                    )
                }

                SettingsRowDivider()
                SettingsComboRow(
                    title = "Translation Font",
                    selectedLabel = settings.translationFontFamily,
                    options = listOf("Sans-Serif Font", "Serif Font", "Monospace Font").map { it to it },
                    onOptionSelected = { font -> viewModel.updateSettings { it.copy(translationFontFamily = font) } }
                )
                SettingsRowDivider()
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
                SettingsRowDivider()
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

        item {
            SettingsBoxedList(
                title = "Word Explanation",
                onReset = {
                    val defaults = UserSettings()
                    viewModel.updateSettings {
                        it.copy(
                            termExplanationProviderId = defaults.termExplanationProviderId,
                            wordExplanationMode = defaults.wordExplanationMode
                        )
                    }
                }
            ) {
                SettingsComboRow(
                    title = "Explanation Mode",
                    selectedLabel = selectedExplanationModeLabel,
                    options = explanationModeOptions,
                    onOptionSelected = { mode ->
                        viewModel.updateSettings { it.copy(wordExplanationMode = mode) }
                    }
                )
                if (settings.wordExplanationMode != "wiktionary_only") {
                    SettingsRowDivider()
                    val aiOptions = buildList {
                        add("" to "Follow Primary AI")
                        settings.customAiProviders.forEach { add(it.id to it.name) }
                    }
                    val selectedAiLabel = when (val id = settings.termExplanationProviderId) {
                        null, "", "none" -> settings.activeCustomAiProvider?.name ?: "Follow Primary AI"
                        else -> settings.customAiProviders.find { it.id == id }?.name ?: "Follow Primary AI"
                    }
                    SettingsComboRow(
                        title = "Primary AI Profile",
                        subtitle = "Falls back through AI Priority Order on error",
                        selectedLabel = selectedAiLabel,
                        options = aiOptions,
                        onOptionSelected = { id ->
                            viewModel.updateSettings {
                                it.copy(termExplanationProviderId = id.ifBlank { null })
                            }
                        }
                    )
                }
            }
            SettingsTips("Hybrid mode shows Wiktionary immediately for 1–2 words and enriches it with AI context.")
        }

        item {
            SettingsBoxedList(
                title = "Languages",
                onReset = {
                    val defaults = UserSettings()
                    viewModel.updateSettings {
                        it.copy(sourceLanguage = defaults.sourceLanguage, targetLanguage = defaults.targetLanguage)
                    }
                }
            ) {
                TextFieldSetting("Source Language", settings.sourceLanguage) { value ->
                    viewModel.updateSettings { it.copy(sourceLanguage = value) }
                }
                SettingsRowDivider()
                TextFieldSetting("Target Language", settings.targetLanguage) { value ->
                    viewModel.updateSettings { it.copy(targetLanguage = value) }
                }
                SettingsRowDivider()
                SettingsSwitchRow(
                    title = "Auto-Detect Source Language",
                    checked = settings.sourceLanguage.equals("auto", true),
                    onCheckedChange = { enabled ->
                        viewModel.updateSettings { it.copy(sourceLanguage = if (enabled) "auto" else "en") }
                    }
                )
            }
        }

        item {
            CustomAiProvidersSection(
                settings = settings,
                editingProviderId = editingProviderId,
                onSelectEditingProvider = { id -> editingProviderIdState = id },
                onRequestDelete = { provider -> providerToDelete = provider },
                viewModel = viewModel
            )
        }

        if (showDebugProvider && onOpenDiagnostics != null) {
            item { Spacer(Modifier.height(14.dp)) }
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
