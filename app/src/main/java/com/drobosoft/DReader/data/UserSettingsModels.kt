package com.drobosoft.DReader.data

import org.json.JSONObject
import java.util.UUID

data class CustomAiProvider(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "Custom AI",
    val url: String = "https://api.groq.com/openai/v1/",
    val model: String = "openai/gpt-oss-120b",
    val apiKey: String = ""
) {
    fun toJSON(includeApiKey: Boolean = false): JSONObject = JSONObject().apply {
        put("id", id)
        put("name", name)
        put("url", url)
        put("model", model)
        if (includeApiKey) put("apiKey", apiKey)
    }

    companion object {
        fun fromJSON(json: JSONObject): CustomAiProvider = CustomAiProvider(
            id = json.optString("id", UUID.randomUUID().toString()),
            name = json.optString("name", "Custom AI"),
            url = json.optString("url", "https://api.groq.com/openai/v1/"),
            model = json.optString("model", "openai/gpt-oss-120b"),
            apiKey = json.optString("apiKey", "")
        )
    }
}

data class SavedReadingPosition(
    val chapterIndex: Int,
    val paragraphIndex: Int,
    val paragraphPageOffset: Int = 0,
    val paragraphProgress: Float? = null,
    val segmentIndex: Int = 0,
)

data class BookTranslationSettings(
    val showTranslations: Boolean = false,
    val manualTranslation: Boolean = false
)

internal fun resolveBookTranslationSettings(
    savedSettings: BookTranslationSettings?
): BookTranslationSettings {
    val settings = savedSettings ?: BookTranslationSettings(showTranslations = false, manualTranslation = false)
    return if (settings.showTranslations) settings.copy(manualTranslation = false) else settings
}

data class UserSettings(
    // Display
    val fontSize: Int = 20,
    val customSpacing: Boolean = false,
    val characterSpacing: Int = 0,
    val wordSpacing: Int = 0,
    val lineSpacing: Float = 1.2f,
    val paragraphSpacing: Int = 8,
    val margin: Int = 16,
    val leftMargin: Int = 16,
    val rightMargin: Int = 16,
    val topMargin: Int = 0,
    val bottomMargin: Int = 0,
    val paragraphIndent: Int = 24,
    val customParagraphIndent: Boolean = false,
    val textAlignment: String = "book",
    val hyphenation: String = "book",
    val bwTheme: Boolean = true,
    val readingTheme: String = "light",
    val showTranslations: Boolean = true,
    val manualTranslation: Boolean = false,
    val keepTranslationParagraphsTogether: Boolean = true,
    val translationFontSize: Int = 16,
    val translationFontFamily: String = "Sans-Serif Font",
    val overrideBookFont: Boolean = false,
    val minFontSize: Int = 14,
    val fontWeight: Int = 500,
    val fontContrast: Int = 0,
    val fontFamily: String = "Original Book Font",
    val serifFont: String = "Bitter",
    val sansSerifFont: String = "Roboto",
    val monospaceFont: String = "Consolas",

    // Status Bar
    val showStatusBar: Boolean = true,
    val statusBarShowClock: Boolean = true,
    val statusBarShowBattery: Boolean = true,
    val statusBarShowChapter: Boolean = true,
    val statusBarShowPageProgress: Boolean = true,
    val statusBarShowPercentage: Boolean = true,

    // Controls & Device
    val useHwButtons: Boolean = true,
    val reverseHwButtons: Boolean = false,
    val useEdgeZones: Boolean = true,
    val oneHandedTapMode: Boolean = false,
    val edgeZoneWidth: Float = 0.15f,
    val longPressDuration: Long = 500L,
    val keepScreenOn: Boolean = false,
    val screenOrientation: String = "auto", // "auto" | "portrait" | "landscape"

    // Translation
    val translationProvider: String = "google",
    val sourceLanguage: String = "auto",
    val targetLanguage: String = "Czech",
    val reasoningEffort: String = "medium",
    val temperature: Float = 0.2f,
    val longParagraphThreshold: Int = 50,
    val deepLServerUrl: String = "",
    val deepLApiKey: String = "",
    val fallbackToGoogleTranslate: Boolean = true,
    val wordExplanationMode: String = "hybrid", // "hybrid" | "ai_only" | "wiktionary_only"

    // Multiple Custom AI Providers
    val customAiProviders: List<CustomAiProvider> = emptyList(),
    val activeCustomAiProviderId: String? = null,
    val translationProviderOrder: List<String> = emptyList(),

    // Word Explanation settings
    val termExplanationProviderId: String? = null,
    val useWiktionaryFallback: Boolean = true,

    // PDF Global Defaults
    val pdfAutoCrop: Boolean = false,
    val pdfCropTopPct: Float = 0f,
    val pdfCropBottomPct: Float = 0f,
    val pdfCropLeftPct: Float = 0f,
    val pdfCropRightPct: Float = 0f,

    // E-ink
    val booxOptimization: Boolean = true,
    val refreshMode: String = "QUALITY",
    val fullRefreshInterval: Int = 5,
    val isLoaded: Boolean = false
) {
    val activeCustomAiProvider: CustomAiProvider?
        get() = customAiProviders.find { it.id == activeCustomAiProviderId } ?: customAiProviders.firstOrNull()

    val orderedCustomAiProviders: List<CustomAiProvider>
        get() {
            val providersById = customAiProviders.associateBy { it.id }
            val orderedIds = (listOfNotNull(activeCustomAiProviderId) + translationProviderOrder + customAiProviders.map { it.id })
                .distinct()
                .filter { it in providersById }
            return orderedIds.mapNotNull { providersById[it] }.take(3)
        }

    val termExplanationProvider: CustomAiProvider?
        get() = when (termExplanationProviderId) {
            "none" -> null
            null -> activeCustomAiProvider
            else -> customAiProviders.find { it.id == termExplanationProviderId } ?: activeCustomAiProvider
        }
}
