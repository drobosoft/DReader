package com.drobosoft.DReader.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.drobosoft.DReader.reader.pdf.PdfSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_prefs")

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
    val lineSpacing: Float = 1.2f,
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
    val fontWeight: Int = 400,
    val fontFamily: String = "Original Book Font",
    val serifFont: String = "Bitter",
    val sansSerifFont: String = "Roboto",
    val monospaceFont: String = "Consolas",
    
    // Controls
    val useHwButtons: Boolean = true,
    val reverseHwButtons: Boolean = false,
    val useEdgeZones: Boolean = true,
    val edgeZoneWidth: Float = 0.15f,
    val longPressDuration: Long = 500L,
    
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
    val refreshMode: String = "FAST",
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

class UserPreferencesRepository(
    private val context: Context,
    private val apiKeyStore: ApiKeyStore = ApiKeySecretStore(context),
) {

    private object Keys {
        val LAST_BOOK_URI = stringPreferencesKey("last_book_uri")
        val FONT_SIZE = intPreferencesKey("font_size")
        val LINE_SPACING = floatPreferencesKey("line_spacing")
        val MARGIN = intPreferencesKey("margin")
        val LEFT_MARGIN = intPreferencesKey("left_margin")
        val RIGHT_MARGIN = intPreferencesKey("right_margin")
        val TOP_MARGIN = intPreferencesKey("top_margin")
        val BOTTOM_MARGIN = intPreferencesKey("bottom_margin")
        val PARAGRAPH_INDENT = intPreferencesKey("paragraph_indent")
        val CUSTOM_PARAGRAPH_INDENT = booleanPreferencesKey("custom_paragraph_indent")
        val TEXT_ALIGNMENT = stringPreferencesKey("text_alignment")
        val HYPHENATION = stringPreferencesKey("hyphenation")
        val BW_THEME = booleanPreferencesKey("bw_theme")
        val READING_THEME = stringPreferencesKey("reading_theme")
        val SHOW_TRANSLATIONS = booleanPreferencesKey("show_translations")
        val MANUAL_TRANSLATION = booleanPreferencesKey("manual_translation")
        val KEEP_TRANSLATION_PARAGRAPHS_TOGETHER = booleanPreferencesKey("keep_translation_paragraphs_together")
        val TRANSLATION_FONT_SIZE = intPreferencesKey("translation_font_size")
        val TRANSLATION_FONT_FAMILY = stringPreferencesKey("translation_font_family")
        val OVERRIDE_BOOK_FONT = booleanPreferencesKey("override_book_font")
        val MIN_FONT_SIZE = intPreferencesKey("min_font_size")
        val FONT_WEIGHT = intPreferencesKey("font_weight")
        val FONT_FAMILY = stringPreferencesKey("font_family")
        val SERIF_FONT = stringPreferencesKey("serif_font")
        val SANS_SERIF_FONT = stringPreferencesKey("sans_serif_font")
        val MONOSPACE_FONT = stringPreferencesKey("monospace_font")
        
        val USE_HW_BUTTONS = booleanPreferencesKey("use_hw_buttons")
        val REVERSE_HW_BUTTONS = booleanPreferencesKey("reverse_hw_buttons")
        val USE_EDGE_ZONES = booleanPreferencesKey("use_edge_zones")
        val EDGE_ZONE_WIDTH = floatPreferencesKey("edge_zone_width")
        val LONG_PRESS_DURATION = longPreferencesKey("long_press_duration")
        
        val TRANSLATION_PROVIDER = stringPreferencesKey("translation_provider")
        val SOURCE_LANGUAGE = stringPreferencesKey("source_language")
        val TARGET_LANGUAGE = stringPreferencesKey("target_language")
        val REASONING_EFFORT = stringPreferencesKey("reasoning_effort")
        val TEMPERATURE = floatPreferencesKey("temperature")
        val LONG_PARAGRAPH_THRESHOLD = intPreferencesKey("long_paragraph_threshold")
        val DEEPL_SERVER_URL = stringPreferencesKey("deepl_server_url")
        val FALLBACK_TO_GOOGLE_TRANSLATE = booleanPreferencesKey("fallback_to_google_translate")
        val WORD_EXPLANATION_MODE = stringPreferencesKey("word_explanation_mode")
        
        val BOOX_OPTIMIZATION = booleanPreferencesKey("boox_optimization")
        val REFRESH_MODE = stringPreferencesKey("refresh_mode")
        val FULL_REFRESH_INTERVAL = intPreferencesKey("full_refresh_interval")

        val CUSTOM_AI_PROVIDERS = stringPreferencesKey("custom_ai_providers")
        val ACTIVE_CUSTOM_AI_PROVIDER_ID = stringPreferencesKey("active_custom_ai_provider_id")
        val TRANSLATION_PROVIDER_ORDER = stringPreferencesKey("translation_provider_order")
        val TERM_EXPLANATION_PROVIDER_ID = stringPreferencesKey("term_explanation_provider_id")
        val USE_WIKTIONARY_FALLBACK = booleanPreferencesKey("use_wiktionary_fallback")
        val BOOKMARKS = stringPreferencesKey("book_bookmarks")
        val PDF_AUTO_CROP = booleanPreferencesKey("pdf_auto_crop")
        val PDF_CROP_TOP_PCT = floatPreferencesKey("pdf_crop_top_pct")
        val PDF_CROP_BOTTOM_PCT = floatPreferencesKey("pdf_crop_bottom_pct")
        val PDF_CROP_LEFT_PCT = floatPreferencesKey("pdf_crop_left_pct")
        val PDF_CROP_RIGHT_PCT = floatPreferencesKey("pdf_crop_right_pct")
    }

    private fun parseProvidersWithSecrets(prefs: Preferences): List<CustomAiProvider> {
        val providersJson = prefs[Keys.CUSTOM_AI_PROVIDERS] ?: "[]"
        val storedKeys = apiKeyStore.readAll()
        val parsed = try {
            val arr = JSONArray(providersJson)
            List(arr.length()) { i ->
                CustomAiProvider.fromJSON(arr.getJSONObject(i))
            }
        } catch (_: Exception) {
            emptyList()
        }
        return parsed.map { provider ->
            val resolvedKey =
                storedKeys[provider.id]?.takeIf { it.isNotBlank() }
                    ?: provider.apiKey
            provider.copy(apiKey = resolvedKey)
        }
    }

    suspend fun migratePlaintextApiKeysIfNeeded() {
        context.dataStore.edit { prefs ->
            val providersJson =
                prefs[Keys.CUSTOM_AI_PROVIDERS] ?: return@edit
            val parsed = try {
                val arr = JSONArray(providersJson)
                List(arr.length()) { i ->
                    CustomAiProvider.fromJSON(arr.getJSONObject(i))
                }
            } catch (_: Exception) {
                return@edit
            }
            val legacyKeys = parsed
                .filter { it.apiKey.isNotBlank() }
                .associate { it.id to it.apiKey }
            if (legacyKeys.isEmpty()) return@edit

            val merged = apiKeyStore.readAll().toMutableMap()
            merged.putAll(legacyKeys)
            apiKeyStore.writeAll(merged)

            val sanitized = JSONArray()
            parsed.forEach {
                sanitized.put(it.toJSON(includeApiKey = false))
            }
            prefs[Keys.CUSTOM_AI_PROVIDERS] = sanitized.toString()
        }
    }

    val userSettings: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        val providers = parseProvidersWithSecrets(prefs)

        UserSettings(
            fontSize = prefs[Keys.FONT_SIZE] ?: 20,
            lineSpacing = prefs[Keys.LINE_SPACING] ?: 1.2f,
            margin = prefs[Keys.MARGIN] ?: 16,
            leftMargin = prefs[Keys.LEFT_MARGIN] ?: prefs[Keys.MARGIN] ?: 16,
            rightMargin = prefs[Keys.RIGHT_MARGIN] ?: prefs[Keys.MARGIN] ?: 16,
            topMargin = prefs[Keys.TOP_MARGIN] ?: 0,
            bottomMargin = prefs[Keys.BOTTOM_MARGIN] ?: 0,
            paragraphIndent = prefs[Keys.PARAGRAPH_INDENT] ?: 24,
            customParagraphIndent = prefs[Keys.CUSTOM_PARAGRAPH_INDENT] ?: false,
            textAlignment = prefs[Keys.TEXT_ALIGNMENT] ?: "book",
            hyphenation = prefs[Keys.HYPHENATION] ?: "book",
            bwTheme = true, // Forced high contrast
            readingTheme = prefs[Keys.READING_THEME] ?: "light",
            showTranslations = prefs[Keys.SHOW_TRANSLATIONS] ?: true,
            manualTranslation = prefs[Keys.MANUAL_TRANSLATION] ?: false,
            keepTranslationParagraphsTogether = prefs[Keys.KEEP_TRANSLATION_PARAGRAPHS_TOGETHER] ?: true,
            translationFontSize = prefs[Keys.TRANSLATION_FONT_SIZE] ?: 16,
            translationFontFamily = prefs[Keys.TRANSLATION_FONT_FAMILY] ?: "Sans-Serif Font",
            overrideBookFont = prefs[Keys.OVERRIDE_BOOK_FONT] ?: false,
            minFontSize = prefs[Keys.MIN_FONT_SIZE] ?: 14,
            fontWeight = prefs[Keys.FONT_WEIGHT] ?: 400,
            fontFamily = prefs[Keys.FONT_FAMILY] ?: "Original Book Font",
            serifFont = prefs[Keys.SERIF_FONT] ?: "Bitter",
            sansSerifFont = prefs[Keys.SANS_SERIF_FONT] ?: "Roboto",
            monospaceFont = prefs[Keys.MONOSPACE_FONT] ?: "Consolas",
            useHwButtons = prefs[Keys.USE_HW_BUTTONS] ?: true,
            reverseHwButtons = prefs[Keys.REVERSE_HW_BUTTONS] ?: false,
            useEdgeZones = prefs[Keys.USE_EDGE_ZONES] ?: true,
            edgeZoneWidth = prefs[Keys.EDGE_ZONE_WIDTH] ?: 0.15f,
            longPressDuration = prefs[Keys.LONG_PRESS_DURATION] ?: 500L,
            translationProvider = prefs[Keys.TRANSLATION_PROVIDER] ?: "google",
            sourceLanguage = prefs[Keys.SOURCE_LANGUAGE] ?: "auto",
            targetLanguage = prefs[Keys.TARGET_LANGUAGE] ?: "Czech",
            reasoningEffort = prefs[Keys.REASONING_EFFORT] ?: "medium",
            temperature = prefs[Keys.TEMPERATURE] ?: 0.2f,
            longParagraphThreshold = prefs[Keys.LONG_PARAGRAPH_THRESHOLD] ?: 50,
            deepLServerUrl = prefs[Keys.DEEPL_SERVER_URL] ?: "",
            deepLApiKey = apiKeyStore.readAll()["__deepl_api_key__"].orEmpty(),
            fallbackToGoogleTranslate = prefs[Keys.FALLBACK_TO_GOOGLE_TRANSLATE] ?: true,
            wordExplanationMode = prefs[Keys.WORD_EXPLANATION_MODE]
                ?: if (prefs[Keys.TERM_EXPLANATION_PROVIDER_ID] == "none") "wiktionary_only"
                   else if (prefs[Keys.USE_WIKTIONARY_FALLBACK] == false) "ai_only"
                   else "hybrid",
            customAiProviders = providers,
            activeCustomAiProviderId = prefs[Keys.ACTIVE_CUSTOM_AI_PROVIDER_ID],
            translationProviderOrder = parseProviderOrder(prefs[Keys.TRANSLATION_PROVIDER_ORDER]),
            termExplanationProviderId = prefs[Keys.TERM_EXPLANATION_PROVIDER_ID],
            useWiktionaryFallback = prefs[Keys.USE_WIKTIONARY_FALLBACK] ?: true,
            pdfAutoCrop = prefs[Keys.PDF_AUTO_CROP] ?: false,
            pdfCropTopPct = prefs[Keys.PDF_CROP_TOP_PCT] ?: 0f,
            pdfCropBottomPct = prefs[Keys.PDF_CROP_BOTTOM_PCT] ?: 0f,
            pdfCropLeftPct = prefs[Keys.PDF_CROP_LEFT_PCT] ?: 0f,
            pdfCropRightPct = prefs[Keys.PDF_CROP_RIGHT_PCT] ?: 0f,
            booxOptimization = true, // Forced Boox optimization
            refreshMode = prefs[Keys.REFRESH_MODE] ?: "FAST",
            fullRefreshInterval = prefs[Keys.FULL_REFRESH_INTERVAL] ?: 5,
            isLoaded = true
        )
    }

    suspend fun updateSettings(update: (UserSettings) -> UserSettings) {
        context.dataStore.edit { prefs ->
            val providers = parseProvidersWithSecrets(prefs)

            val current = UserSettings(
                fontSize = prefs[Keys.FONT_SIZE] ?: 20,
                lineSpacing = prefs[Keys.LINE_SPACING] ?: 1.2f,
                margin = prefs[Keys.MARGIN] ?: 16,
                leftMargin = prefs[Keys.LEFT_MARGIN] ?: prefs[Keys.MARGIN] ?: 16,
                rightMargin = prefs[Keys.RIGHT_MARGIN] ?: prefs[Keys.MARGIN] ?: 16,
                topMargin = prefs[Keys.TOP_MARGIN] ?: 0,
                bottomMargin = prefs[Keys.BOTTOM_MARGIN] ?: 0,
                paragraphIndent = prefs[Keys.PARAGRAPH_INDENT] ?: 24,
                customParagraphIndent = prefs[Keys.CUSTOM_PARAGRAPH_INDENT] ?: false,
                textAlignment = prefs[Keys.TEXT_ALIGNMENT] ?: "book",
                hyphenation = prefs[Keys.HYPHENATION] ?: "book",
                bwTheme = true,
                readingTheme = prefs[Keys.READING_THEME] ?: "light",
                showTranslations = prefs[Keys.SHOW_TRANSLATIONS] ?: true,
                manualTranslation = prefs[Keys.MANUAL_TRANSLATION] ?: false,
                keepTranslationParagraphsTogether = prefs[Keys.KEEP_TRANSLATION_PARAGRAPHS_TOGETHER] ?: true,
                translationFontSize = prefs[Keys.TRANSLATION_FONT_SIZE] ?: 16,
                translationFontFamily = prefs[Keys.TRANSLATION_FONT_FAMILY] ?: "Sans-Serif Font",
                overrideBookFont = prefs[Keys.OVERRIDE_BOOK_FONT] ?: false,
                minFontSize = prefs[Keys.MIN_FONT_SIZE] ?: 8,
                fontWeight = prefs[Keys.FONT_WEIGHT] ?: 400,
                fontFamily = prefs[Keys.FONT_FAMILY] ?: "Original Book Font",
                serifFont = prefs[Keys.SERIF_FONT] ?: "Bitter",
                sansSerifFont = prefs[Keys.SANS_SERIF_FONT] ?: "Roboto",
                monospaceFont = prefs[Keys.MONOSPACE_FONT] ?: "Consolas",
                useHwButtons = prefs[Keys.USE_HW_BUTTONS] ?: true,
                reverseHwButtons = prefs[Keys.REVERSE_HW_BUTTONS] ?: false,
                useEdgeZones = prefs[Keys.USE_EDGE_ZONES] ?: true,
                edgeZoneWidth = prefs[Keys.EDGE_ZONE_WIDTH] ?: 0.15f,
                longPressDuration = prefs[Keys.LONG_PRESS_DURATION] ?: 500L,
                translationProvider = prefs[Keys.TRANSLATION_PROVIDER] ?: "google",
                sourceLanguage = prefs[Keys.SOURCE_LANGUAGE] ?: "auto",
                targetLanguage = prefs[Keys.TARGET_LANGUAGE] ?: "Czech",
                reasoningEffort = prefs[Keys.REASONING_EFFORT] ?: "medium",
                temperature = prefs[Keys.TEMPERATURE] ?: 0.2f,
                longParagraphThreshold = prefs[Keys.LONG_PARAGRAPH_THRESHOLD] ?: 50,
                deepLServerUrl = prefs[Keys.DEEPL_SERVER_URL] ?: "",
                deepLApiKey = apiKeyStore.readAll()["__deepl_api_key__"].orEmpty(),
                fallbackToGoogleTranslate = prefs[Keys.FALLBACK_TO_GOOGLE_TRANSLATE] ?: true,
                wordExplanationMode = prefs[Keys.WORD_EXPLANATION_MODE]
                    ?: if (prefs[Keys.TERM_EXPLANATION_PROVIDER_ID] == "none") "wiktionary_only"
                       else if (prefs[Keys.USE_WIKTIONARY_FALLBACK] == false) "ai_only"
                       else "hybrid",
                customAiProviders = providers,
                activeCustomAiProviderId = prefs[Keys.ACTIVE_CUSTOM_AI_PROVIDER_ID],
                translationProviderOrder = parseProviderOrder(prefs[Keys.TRANSLATION_PROVIDER_ORDER]),
                termExplanationProviderId = prefs[Keys.TERM_EXPLANATION_PROVIDER_ID],
                useWiktionaryFallback = prefs[Keys.USE_WIKTIONARY_FALLBACK] ?: true,
                pdfAutoCrop = prefs[Keys.PDF_AUTO_CROP] ?: false,
                pdfCropTopPct = prefs[Keys.PDF_CROP_TOP_PCT] ?: 0f,
                pdfCropBottomPct = prefs[Keys.PDF_CROP_BOTTOM_PCT] ?: 0f,
                pdfCropLeftPct = prefs[Keys.PDF_CROP_LEFT_PCT] ?: 0f,
                pdfCropRightPct = prefs[Keys.PDF_CROP_RIGHT_PCT] ?: 0f,
                booxOptimization = true,
                refreshMode = prefs[Keys.REFRESH_MODE] ?: "FAST",
                fullRefreshInterval = prefs[Keys.FULL_REFRESH_INTERVAL] ?: 5
            )
            val updated = update(current)
            prefs[Keys.FONT_SIZE] = updated.fontSize
            prefs[Keys.LINE_SPACING] = updated.lineSpacing
            prefs[Keys.MARGIN] = updated.margin
            prefs[Keys.LEFT_MARGIN] = updated.leftMargin
            prefs[Keys.RIGHT_MARGIN] = updated.rightMargin
            prefs[Keys.TOP_MARGIN] = updated.topMargin
            prefs[Keys.BOTTOM_MARGIN] = updated.bottomMargin
            prefs[Keys.PARAGRAPH_INDENT] = updated.paragraphIndent
            prefs[Keys.CUSTOM_PARAGRAPH_INDENT] = updated.customParagraphIndent
            prefs[Keys.TEXT_ALIGNMENT] = updated.textAlignment
            prefs[Keys.HYPHENATION] = updated.hyphenation
            prefs[Keys.BW_THEME] = true // Force save as true
            prefs[Keys.READING_THEME] = updated.readingTheme
            prefs[Keys.SHOW_TRANSLATIONS] = updated.showTranslations
            prefs[Keys.MANUAL_TRANSLATION] = updated.manualTranslation
            prefs[Keys.KEEP_TRANSLATION_PARAGRAPHS_TOGETHER] = updated.keepTranslationParagraphsTogether
            prefs[Keys.TRANSLATION_FONT_SIZE] = updated.translationFontSize
            prefs[Keys.TRANSLATION_FONT_FAMILY] = updated.translationFontFamily
            prefs[Keys.OVERRIDE_BOOK_FONT] = updated.overrideBookFont
            prefs[Keys.MIN_FONT_SIZE] = updated.minFontSize
            prefs[Keys.FONT_WEIGHT] = updated.fontWeight
            prefs[Keys.FONT_FAMILY] = updated.fontFamily
            prefs[Keys.SERIF_FONT] = updated.serifFont
            prefs[Keys.SANS_SERIF_FONT] = updated.sansSerifFont
            prefs[Keys.MONOSPACE_FONT] = updated.monospaceFont
            prefs[Keys.USE_HW_BUTTONS] = updated.useHwButtons
            prefs[Keys.REVERSE_HW_BUTTONS] = updated.reverseHwButtons
            prefs[Keys.USE_EDGE_ZONES] = updated.useEdgeZones
            prefs[Keys.EDGE_ZONE_WIDTH] = updated.edgeZoneWidth
            prefs[Keys.LONG_PRESS_DURATION] = updated.longPressDuration
            prefs[Keys.TRANSLATION_PROVIDER] = updated.translationProvider
            prefs[Keys.SOURCE_LANGUAGE] = updated.sourceLanguage
            prefs[Keys.TARGET_LANGUAGE] = updated.targetLanguage
            prefs[Keys.REASONING_EFFORT] = updated.reasoningEffort
            prefs[Keys.TEMPERATURE] = updated.temperature
            prefs[Keys.LONG_PARAGRAPH_THRESHOLD] = updated.longParagraphThreshold
            prefs[Keys.BOOX_OPTIMIZATION] = true // Force save as true
            prefs[Keys.REFRESH_MODE] = updated.refreshMode
            prefs[Keys.FULL_REFRESH_INTERVAL] = updated.fullRefreshInterval
            prefs[Keys.DEEPL_SERVER_URL] = updated.deepLServerUrl.trim()
            prefs[Keys.FALLBACK_TO_GOOGLE_TRANSLATE] = updated.fallbackToGoogleTranslate
            prefs[Keys.WORD_EXPLANATION_MODE] = updated.wordExplanationMode

            val secrets = updated.customAiProviders
                .filter { it.apiKey.isNotBlank() }
                .associate { it.id to it.apiKey }
                .toMutableMap()
            if (updated.deepLApiKey.isNotBlank()) {
                secrets["__deepl_api_key__"] = updated.deepLApiKey.trim()
            }
            apiKeyStore.writeAll(secrets)

            val updatedProvidersArr = JSONArray()
            updated.customAiProviders.forEach {
                updatedProvidersArr.put(it.toJSON(includeApiKey = false))
            }
            prefs[Keys.CUSTOM_AI_PROVIDERS] = updatedProvidersArr.toString()
            prefs[Keys.ACTIVE_CUSTOM_AI_PROVIDER_ID] = updated.activeCustomAiProviderId ?: ""
            prefs[Keys.TRANSLATION_PROVIDER_ORDER] = JSONArray(updated.translationProviderOrder).toString()
            prefs[Keys.TERM_EXPLANATION_PROVIDER_ID] = updated.termExplanationProviderId ?: ""
            prefs[Keys.USE_WIKTIONARY_FALLBACK] = updated.useWiktionaryFallback
            prefs[Keys.PDF_AUTO_CROP] = updated.pdfAutoCrop
            prefs[Keys.PDF_CROP_TOP_PCT] = updated.pdfCropTopPct
            prefs[Keys.PDF_CROP_BOTTOM_PCT] = updated.pdfCropBottomPct
            prefs[Keys.PDF_CROP_LEFT_PCT] = updated.pdfCropLeftPct
            prefs[Keys.PDF_CROP_RIGHT_PCT] = updated.pdfCropRightPct

            val activeBookUri = prefs[Keys.LAST_BOOK_URI]
            if (!activeBookUri.isNullOrBlank()) {
                val automaticKey = booleanPreferencesKey("book_show_translations_$activeBookUri")
                val manualKey = booleanPreferencesKey("book_manual_translation_$activeBookUri")
                prefs[automaticKey] = updated.showTranslations
                prefs[manualKey] = updated.manualTranslation
            }
        }
    }

    private fun parseProviderOrder(value: String?): List<String> = try {
        val array = JSONArray(value ?: "[]")
        List(array.length()) { array.optString(it) }
    } catch (_: Exception) {
        emptyList()
    }
    
    suspend fun saveBookmarks(bookId: String, bookmarksJson: String) {
        context.dataStore.edit { prefs ->
            val allBookmarks = try {
                JSONObject(prefs[Keys.BOOKMARKS] ?: "{}")
            } catch (e: Exception) {
                JSONObject()
            }
            allBookmarks.put(bookId, bookmarksJson)
            prefs[Keys.BOOKMARKS] = allBookmarks.toString()
        }
    }

    fun getBookmarks(bookId: String): Flow<String?> = context.dataStore.data.map { prefs ->
        try {
            val allBookmarks = JSONObject(prefs[Keys.BOOKMARKS] ?: "{}")
            allBookmarks.optString(bookId, null)
        } catch (e: Exception) {
            null
        }
    }

    suspend fun saveLastBookUri(uri: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LAST_BOOK_URI] = uri
        }
    }

    fun getLastBookUri(): Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[Keys.LAST_BOOK_URI]
    }

    suspend fun saveDetectedSourceLanguage(bookId: String, language: String) {
        context.dataStore.edit { prefs ->
            prefs[stringPreferencesKey("source_language_$bookId")] = language
        }
    }

    fun getDetectedSourceLanguage(bookId: String): Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[stringPreferencesKey("source_language_$bookId")]
    }

    suspend fun saveBookTranslationSettings(bookId: String, settings: BookTranslationSettings) {
        val automaticKey = booleanPreferencesKey("book_show_translations_$bookId")
        val manualKey = booleanPreferencesKey("book_manual_translation_$bookId")
        context.dataStore.edit { prefs ->
            prefs[automaticKey] = settings.showTranslations
            prefs[manualKey] = settings.manualTranslation
        }
    }

    fun getBookTranslationSettings(bookId: String): Flow<BookTranslationSettings?> =
        context.dataStore.data.map { prefs ->
            val automaticKey = booleanPreferencesKey("book_show_translations_$bookId")
            val manualKey = booleanPreferencesKey("book_manual_translation_$bookId")
            if (!prefs.contains(automaticKey) && !prefs.contains(manualKey)) {
                null
            } else {
                BookTranslationSettings(
                    showTranslations = prefs[automaticKey] ?: false,
                    manualTranslation = prefs[manualKey] ?: false
                )
            }
        }

    suspend fun saveBookTitleOverride(bookId: String, title: String) {
        val normalizedTitle = title.trim()
        require(normalizedTitle.isNotEmpty()) { "Book title cannot be blank." }
        val key = stringPreferencesKey("book_title_override_$bookId")
        context.dataStore.edit { prefs -> prefs[key] = normalizedTitle }
    }

    fun getBookTitleOverride(bookId: String): Flow<String?> {
        val key = stringPreferencesKey("book_title_override_$bookId")
        return context.dataStore.data.map { prefs -> prefs[key]?.takeIf { it.isNotBlank() } }
    }

    suspend fun saveLastChapter(
        bookId: String,
        chapter: Int,
        scrollFraction: Float = 0f,
        segmentIndex: Int = 0,
    ) {
        val chapterKey = intPreferencesKey("chapter_$bookId")
        val segmentKey = intPreferencesKey("reading_segment_$bookId")
        val paragraphKey = intPreferencesKey("reading_paragraph_$bookId")
        val paragraphPageOffsetKey = intPreferencesKey("reading_paragraph_page_offset_$bookId")
        val paragraphProgressKey = floatPreferencesKey("reading_paragraph_progress_$bookId")
        val scrollKey = floatPreferencesKey("scroll_$bookId")
        context.dataStore.edit { prefs ->
            prefs[chapterKey] = chapter
            prefs[segmentKey] = segmentIndex.coerceAtLeast(0)
            prefs.remove(paragraphKey)
            prefs.remove(paragraphPageOffsetKey)
            prefs.remove(paragraphProgressKey)
            prefs[scrollKey] = scrollFraction.coerceIn(0f, 1f)
        }
    }

    suspend fun saveReadingPosition(
        bookId: String,
        chapterIndex: Int,
        paragraphIndex: Int,
        paragraphPageOffset: Int = 0,
        paragraphProgress: Float? = null,
        segmentIndex: Int = 0,
    ) {
        val chapterKey = intPreferencesKey("chapter_$bookId")
        val segmentKey = intPreferencesKey("reading_segment_$bookId")
        val paragraphKey = intPreferencesKey("reading_paragraph_$bookId")
        val paragraphPageOffsetKey = intPreferencesKey("reading_paragraph_page_offset_$bookId")
        val paragraphProgressKey = floatPreferencesKey("reading_paragraph_progress_$bookId")
        context.dataStore.edit { prefs ->
            prefs[chapterKey] = chapterIndex
            prefs[segmentKey] = segmentIndex.coerceAtLeast(0)
            prefs[paragraphKey] = paragraphIndex
            prefs[paragraphPageOffsetKey] = paragraphPageOffset.coerceAtLeast(0)
            if (paragraphProgress != null && paragraphProgress.isFinite()) {
                prefs[paragraphProgressKey] = paragraphProgress.coerceIn(0f, 1f)
            } else {
                prefs.remove(paragraphProgressKey)
            }
        }
    }

    fun getReadingPosition(bookId: String): Flow<SavedReadingPosition?> = context.dataStore.data.map { prefs ->
        val chapterIndex = prefs[intPreferencesKey("chapter_$bookId")]
        val paragraphIndex = prefs[intPreferencesKey("reading_paragraph_$bookId")]
        if (chapterIndex != null && paragraphIndex != null) {
            SavedReadingPosition(
                chapterIndex = chapterIndex,
                paragraphIndex = paragraphIndex,
                paragraphPageOffset = prefs[intPreferencesKey("reading_paragraph_page_offset_$bookId")]?.coerceAtLeast(0) ?: 0,
                paragraphProgress = prefs[floatPreferencesKey("reading_paragraph_progress_$bookId")]
                    ?.takeIf { it.isFinite() }
                    ?.coerceIn(0f, 1f),
                segmentIndex = prefs[intPreferencesKey("reading_segment_$bookId")]?.coerceAtLeast(0) ?: 0,
            )
        } else {
            null
        }
    }

    fun getLastChapter(bookId: String): Flow<Int?> = context.dataStore.data.map { 
        it[intPreferencesKey("chapter_$bookId")]
    }

    fun getLastSegmentIndex(bookId: String): Flow<Int?> = context.dataStore.data.map { prefs ->
        prefs[intPreferencesKey("reading_segment_$bookId")]?.coerceAtLeast(0)
    }

    suspend fun saveLastScroll(bookId: String, progress: Float) {
        val key = floatPreferencesKey("scroll_$bookId")
        context.dataStore.edit { it[key] = progress }
    }

    fun getLastScroll(bookId: String): Flow<Float?> = context.dataStore.data.map { 
        it[floatPreferencesKey("scroll_$bookId")]
    }

    suspend fun savePdfSettings(bookId: String, pdfSettings: PdfSettings) {
        val key = stringPreferencesKey("pdf_settings_$bookId")
        context.dataStore.edit { prefs ->
            prefs[key] = pdfSettings.toJSON().toString()
        }
    }

    fun getPdfSettings(bookId: String): Flow<PdfSettings?> = context.dataStore.data.map { prefs ->
        val key = stringPreferencesKey("pdf_settings_$bookId")
        val jsonStr = prefs[key] ?: return@map null
        try {
            PdfSettings.fromJSON(JSONObject(jsonStr))
        } catch (_: Exception) {
            null
        }
    }
}
