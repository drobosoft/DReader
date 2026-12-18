package com.drobosoft.DReader.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import com.drobosoft.DReader.reader.pdf.PdfSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONObject

private object BookKeys {
    val BOOKMARKS = stringPreferencesKey("book_bookmarks")
    val LAST_BOOK_URI = stringPreferencesKey("last_book_uri")
}

class BookPreferencesStore(private val context: Context, private val dataStore: DataStore<Preferences>) {
    suspend fun saveBookmarks(bookId: String, bookmarksJson: String) {
        dataStore.edit { prefs ->
            val allBookmarks = try {
                JSONObject(prefs[BookKeys.BOOKMARKS] ?: "{}")
            } catch (e: Exception) {
                JSONObject()
            }
            allBookmarks.put(bookId, bookmarksJson)
            prefs[BookKeys.BOOKMARKS] = allBookmarks.toString()
        }
    }

    fun getBookmarks(bookId: String): Flow<String?> = dataStore.data.map { prefs ->
        try {
            val allBookmarks = JSONObject(prefs[BookKeys.BOOKMARKS] ?: "{}")
            allBookmarks.optString(bookId, null)
        } catch (e: Exception) {
            null
        }
    }

    suspend fun saveLastBookUri(uri: String) {
        dataStore.edit { prefs ->
            prefs[BookKeys.LAST_BOOK_URI] = uri
        }
    }

    fun getLastBookUri(): Flow<String?> = dataStore.data.map { prefs ->
        prefs[BookKeys.LAST_BOOK_URI]
    }

    suspend fun saveDetectedSourceLanguage(bookId: String, language: String) {
        dataStore.edit { prefs ->
            prefs[stringPreferencesKey("source_language_$bookId")] = language
        }
    }

    fun getDetectedSourceLanguage(bookId: String): Flow<String?> = dataStore.data.map { prefs ->
        prefs[stringPreferencesKey("source_language_$bookId")]
    }

    suspend fun saveBookTranslationSettings(bookId: String, settings: BookTranslationSettings) {
        val automaticKey = booleanPreferencesKey("book_show_translations_$bookId")
        val manualKey = booleanPreferencesKey("book_manual_translation_$bookId")
        dataStore.edit { prefs ->
            prefs[automaticKey] = settings.showTranslations
            prefs[manualKey] = settings.manualTranslation
        }
    }

    fun getBookTranslationSettings(bookId: String): Flow<BookTranslationSettings?> =
        dataStore.data.map { prefs ->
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
        dataStore.edit { prefs -> prefs[key] = normalizedTitle }
    }

    fun getBookTitleOverride(bookId: String): Flow<String?> {
        val key = stringPreferencesKey("book_title_override_$bookId")
        return dataStore.data.map { prefs -> prefs[key]?.takeIf { it.isNotBlank() } }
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
        dataStore.edit { prefs ->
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
        dataStore.edit { prefs ->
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

    fun getReadingPosition(bookId: String): Flow<SavedReadingPosition?> = dataStore.data.map { prefs ->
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

    fun getLastChapter(bookId: String): Flow<Int?> = dataStore.data.map {
        it[intPreferencesKey("chapter_$bookId")]
    }

    fun getLastSegmentIndex(bookId: String): Flow<Int?> = dataStore.data.map { prefs ->
        prefs[intPreferencesKey("reading_segment_$bookId")]?.coerceAtLeast(0)
    }

    suspend fun saveLastScroll(bookId: String, progress: Float) {
        val key = floatPreferencesKey("scroll_$bookId")
        dataStore.edit { it[key] = progress }
    }

    fun getLastScroll(bookId: String): Flow<Float?> = dataStore.data.map {
        it[floatPreferencesKey("scroll_$bookId")]
    }

    suspend fun savePdfSettings(bookId: String, pdfSettings: PdfSettings) {
        val key = stringPreferencesKey("pdf_settings_$bookId")
        dataStore.edit { prefs ->
            prefs[key] = pdfSettings.toJSON().toString()
        }
    }

    fun getPdfSettings(bookId: String): Flow<PdfSettings?> = dataStore.data.map { prefs ->
        val key = stringPreferencesKey("pdf_settings_$bookId")
        val jsonStr = prefs[key] ?: return@map null
        try {
            PdfSettings.fromJSON(JSONObject(jsonStr))
        } catch (_: Exception) {
            null
        }
    }
}
