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

class UserPreferencesRepository(
    private val context: Context,
    private val apiKeyStore: ApiKeyStore = ApiKeySecretStore(context),
) {
    private val bookStore = BookPreferencesStore(context, context.dataStore)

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
        val FONT_CONTRAST = intPreferencesKey("font_contrast")
        val FONT_FAMILY = stringPreferencesKey("font_family")
        val SERIF_FONT = stringPreferencesKey("serif_font")
        val SANS_SERIF_FONT = stringPreferencesKey("sans_serif_font")
        val MONOSPACE_FONT = stringPreferencesKey("monospace_font")
        val CUSTOM_SPACING = booleanPreferencesKey("custom_spacing")
        val CHARACTER_SPACING = intPreferencesKey("character_spacing")
        val WORD_SPACING = intPreferencesKey("word_spacing")
        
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
        val PARAGRAPH_SPACING = intPreferencesKey("paragraph_spacing")
        val ONE_HANDED_TAP_MODE = booleanPreferencesKey("one_handed_tap_mode")
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
        val SCREEN_ORIENTATION = stringPreferencesKey("screen_orientation")
        val SHOW_STATUS_BAR = booleanPreferencesKey("show_status_bar")
        val STATUS_BAR_SHOW_CLOCK = booleanPreferencesKey("status_bar_show_clock")
        val STATUS_BAR_SHOW_BATTERY = booleanPreferencesKey("status_bar_show_battery")
        val STATUS_BAR_SHOW_CHAPTER = booleanPreferencesKey("status_bar_show_chapter")
        val STATUS_BAR_SHOW_PAGE_PROGRESS = booleanPreferencesKey("status_bar_show_page_progress")
        val STATUS_BAR_SHOW_PERCENTAGE = booleanPreferencesKey("status_bar_show_percentage")
        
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
            paragraphSpacing = prefs[Keys.PARAGRAPH_SPACING] ?: 8,
            oneHandedTapMode = prefs[Keys.ONE_HANDED_TAP_MODE] ?: false,
            keepScreenOn = prefs[Keys.KEEP_SCREEN_ON] ?: false,
            screenOrientation = prefs[Keys.SCREEN_ORIENTATION] ?: "auto",
            showStatusBar = prefs[Keys.SHOW_STATUS_BAR] ?: true,
            statusBarShowClock = prefs[Keys.STATUS_BAR_SHOW_CLOCK] ?: true,
            statusBarShowBattery = prefs[Keys.STATUS_BAR_SHOW_BATTERY] ?: true,
            statusBarShowChapter = prefs[Keys.STATUS_BAR_SHOW_CHAPTER] ?: true,
            statusBarShowPageProgress = prefs[Keys.STATUS_BAR_SHOW_PAGE_PROGRESS] ?: true,
            statusBarShowPercentage = prefs[Keys.STATUS_BAR_SHOW_PERCENTAGE] ?: true,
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
            fontWeight = prefs[Keys.FONT_WEIGHT] ?: 500,
            fontContrast = prefs[Keys.FONT_CONTRAST] ?: 0,
            customSpacing = prefs[Keys.CUSTOM_SPACING] ?: false,
            characterSpacing = prefs[Keys.CHARACTER_SPACING] ?: 0,
            wordSpacing = prefs[Keys.WORD_SPACING] ?: 0,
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
            refreshMode = prefs[Keys.REFRESH_MODE] ?: "QUALITY",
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
                paragraphSpacing = prefs[Keys.PARAGRAPH_SPACING] ?: 8,
                oneHandedTapMode = prefs[Keys.ONE_HANDED_TAP_MODE] ?: false,
                keepScreenOn = prefs[Keys.KEEP_SCREEN_ON] ?: false,
                screenOrientation = prefs[Keys.SCREEN_ORIENTATION] ?: "auto",
                showStatusBar = prefs[Keys.SHOW_STATUS_BAR] ?: true,
                statusBarShowClock = prefs[Keys.STATUS_BAR_SHOW_CLOCK] ?: true,
                statusBarShowBattery = prefs[Keys.STATUS_BAR_SHOW_BATTERY] ?: true,
                statusBarShowChapter = prefs[Keys.STATUS_BAR_SHOW_CHAPTER] ?: true,
                statusBarShowPageProgress = prefs[Keys.STATUS_BAR_SHOW_PAGE_PROGRESS] ?: true,
                statusBarShowPercentage = prefs[Keys.STATUS_BAR_SHOW_PERCENTAGE] ?: true,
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
                fontWeight = prefs[Keys.FONT_WEIGHT] ?: 500,
                fontContrast = prefs[Keys.FONT_CONTRAST] ?: 0,
                customSpacing = prefs[Keys.CUSTOM_SPACING] ?: false,
                characterSpacing = prefs[Keys.CHARACTER_SPACING] ?: 0,
                wordSpacing = prefs[Keys.WORD_SPACING] ?: 0,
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
                refreshMode = prefs[Keys.REFRESH_MODE] ?: "QUALITY",
                fullRefreshInterval = prefs[Keys.FULL_REFRESH_INTERVAL] ?: 5
            )
            val updated = update(current)
            prefs[Keys.FONT_SIZE] = updated.fontSize
            prefs[Keys.LINE_SPACING] = updated.lineSpacing
            prefs[Keys.PARAGRAPH_SPACING] = updated.paragraphSpacing
            prefs[Keys.ONE_HANDED_TAP_MODE] = updated.oneHandedTapMode
            prefs[Keys.KEEP_SCREEN_ON] = updated.keepScreenOn
            prefs[Keys.SCREEN_ORIENTATION] = updated.screenOrientation
            prefs[Keys.SHOW_STATUS_BAR] = updated.showStatusBar
            prefs[Keys.STATUS_BAR_SHOW_CLOCK] = updated.statusBarShowClock
            prefs[Keys.STATUS_BAR_SHOW_BATTERY] = updated.statusBarShowBattery
            prefs[Keys.STATUS_BAR_SHOW_CHAPTER] = updated.statusBarShowChapter
            prefs[Keys.STATUS_BAR_SHOW_PAGE_PROGRESS] = updated.statusBarShowPageProgress
            prefs[Keys.STATUS_BAR_SHOW_PERCENTAGE] = updated.statusBarShowPercentage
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
            prefs[Keys.FONT_CONTRAST] = updated.fontContrast
            prefs[Keys.CUSTOM_SPACING] = updated.customSpacing
            prefs[Keys.CHARACTER_SPACING] = updated.characterSpacing
            prefs[Keys.WORD_SPACING] = updated.wordSpacing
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
    
    suspend fun saveBookmarks(bookId: String, bookmarksJson: String) = bookStore.saveBookmarks(bookId, bookmarksJson)

    fun getBookmarks(bookId: String): Flow<String?> = bookStore.getBookmarks(bookId)

    suspend fun saveLastBookUri(uri: String) = bookStore.saveLastBookUri(uri)

    fun getLastBookUri(): Flow<String?> = bookStore.getLastBookUri()

    suspend fun saveDetectedSourceLanguage(bookId: String, language: String) = bookStore.saveDetectedSourceLanguage(bookId, language)

    fun getDetectedSourceLanguage(bookId: String): Flow<String?> = bookStore.getDetectedSourceLanguage(bookId)

    suspend fun saveBookTranslationSettings(bookId: String, settings: BookTranslationSettings) = bookStore.saveBookTranslationSettings(bookId, settings)

    fun getBookTranslationSettings(bookId: String): Flow<BookTranslationSettings?> = bookStore.getBookTranslationSettings(bookId)

    suspend fun saveBookTitleOverride(bookId: String, title: String) = bookStore.saveBookTitleOverride(bookId, title)

    fun getBookTitleOverride(bookId: String): Flow<String?> = bookStore.getBookTitleOverride(bookId)

    suspend fun saveLastChapter(
        bookId: String,
        chapter: Int,
        scrollFraction: Float = 0f,
        segmentIndex: Int = 0,
    ) = bookStore.saveLastChapter(bookId, chapter, scrollFraction, segmentIndex)

    suspend fun saveReadingPosition(
        bookId: String,
        chapterIndex: Int,
        paragraphIndex: Int,
        paragraphPageOffset: Int = 0,
        paragraphProgress: Float? = null,
        segmentIndex: Int = 0,
    ) = bookStore.saveReadingPosition(bookId, chapterIndex, paragraphIndex, paragraphPageOffset, paragraphProgress, segmentIndex)

    fun getReadingPosition(bookId: String): Flow<SavedReadingPosition?> = bookStore.getReadingPosition(bookId)

    fun getLastChapter(bookId: String): Flow<Int?> = bookStore.getLastChapter(bookId)

    fun getLastSegmentIndex(bookId: String): Flow<Int?> = bookStore.getLastSegmentIndex(bookId)

    suspend fun saveLastScroll(bookId: String, progress: Float) = bookStore.saveLastScroll(bookId, progress)

    fun getLastScroll(bookId: String): Flow<Float?> = bookStore.getLastScroll(bookId)

    suspend fun savePdfSettings(bookId: String, pdfSettings: PdfSettings) = bookStore.savePdfSettings(bookId, pdfSettings)

    fun getPdfSettings(bookId: String): Flow<PdfSettings?> = bookStore.getPdfSettings(bookId)
}
