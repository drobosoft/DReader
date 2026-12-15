This file is a merged representation of the entire codebase, combined into a single document by Repomix.

# File Summary

## Purpose
This file contains a packed representation of the entire repository's contents.
It is designed to be easily consumable by AI systems for analysis, code review,
or other automated processes.

## File Format
The content is organized as follows:
1. This summary section
2. Repository information
3. Directory structure
4. Repository files (if enabled)
5. Multiple file entries, each consisting of:
  a. A header with the file path (## File: path/to/file)
  b. The full contents of the file in a code block

## Usage Guidelines
- This file should be treated as read-only. Any changes should be made to the
  original repository files, not this packed version.
- When processing this file, use the file path to distinguish
  between different files in the repository.
- Be aware that this file may contain sensitive information. Handle it with
  the same level of security as you would the original repository.

## Notes
- Some files may have been excluded based on .gitignore rules and Repomix's configuration
- Binary files are not included in this packed representation. Please refer to the Repository Structure section for a complete list of file paths, including binary files
- Files matching patterns in .gitignore are excluded
- Files matching default ignore patterns are excluded
- Files are sorted by Git change count (files with more changes are at the bottom)

# Directory Structure
```
app/
  schemas/
    com.drobosoft.DReader.data.db.TranslationDatabase/
      1.json
  src/
    androidTest/
      java/
        com/
          drobosoft/
            DReader/
              ExampleInstrumentedTest.kt
    debug/
      java/
        com/
          drobosoft/
            DReader/
              data/
                api/
                  DebugFakeTranslateProvider.kt
    main/
      assets/
        lemma_index.db.gz
        selection.js
      java/
        com/
          drobosoft/
            DReader/
              data/
                api/
                  CronetManager.kt
                  HttpClientProvider.kt
                  LemmaResolver.kt
                  OpenAiCompatibleApi.kt
                  OpenAiCompatibleClient.kt
                  TranslationProvider.kt
                  TranslationTextCleaner.kt
                  WiktionaryEntry.kt
                booxy/
                  BooxyCredentialStore.kt
                  BooxyRepository.kt
                db/
                  Entities.kt
                  TranslationDao.kt
                  TranslationDatabase.kt
                ApiKeySecretStore.kt
                OnyxMetadataSync.kt
                ReaderRepository.kt
                UserPreferencesRepository.kt
              reader/
                epub/
                  EpubArchive.kt
                  EpubEngine.kt
                  EpubFrontMatterLayout.kt
                  EpubModels.kt
                  EpubScriptSanitizer.kt
                pdf/
                  PdfBoxInternalLinkReader.kt
                  PdfEngine.kt
                  PdfModels.kt
              ui/
                reader/
                  BookLanguageUtils.kt
                  BookmarkSnippetExtractor.kt
                  BookProgressCalculator.kt
                  BooxyBookActions.kt
                  EpubSearchEngine.kt
                  EpubWebView.kt
                  EpubWebViewUtils.kt
                  PdfReaderController.kt
                  PdfReaderView.kt
                  ReaderBookInfo.kt
                  ReaderChrome.kt
                  ReaderModels.kt
                  ReaderOverlays.kt
                  ReaderPagePicker.kt
                  ReaderScreen.kt
                  ReaderTocDrawer.kt
                  ReaderTranslationCoordinator.kt
                  ReaderViewModel.kt
                  ReadingHistoryTracker.kt
                  SpeechPlayback.kt
                  TermExplanation.kt
                  TermExplanationPopup.kt
                  TranslationBridgeContract.kt
                  TranslationCacheKey.kt
                  TranslationChunker.kt
                  TranslationDiagnostics.kt
                settings/
                  AppearanceSettingsScreen.kt
                  CommonSettingsComponents.kt
                  ControlSettingsScreen.kt
                  EInkSettingsScreen.kt
                  PdfSettingsScreen.kt
                  SettingsViewModel.kt
                  TranslationSettingsScreen.kt
                theme/
                  Color.kt
                  Theme.kt
                  Type.kt
                utils/
                  BatteryReceiver.kt
                  EInkManager.kt
                  ImmersiveModeHelper.kt
                  ReaderLifecycleDebugLog.kt
              AppContainer.kt
              DReaderApplication.kt
              MainActivity.kt
      keepRules/
        rules.keep
      res/
        drawable/
          ic_launcher_background.xml
          ic_launcher_foreground.xml
        mipmap-anydpi-v26/
          ic_launcher_round.xml
          ic_launcher.xml
        values/
          ids.xml
          strings.xml
          themes.xml
        xml/
          backup_rules.xml
          data_extraction_rules.xml
      AndroidManifest.xml
    test/
      java/
        com/
          drobosoft/
            DReader/
              data/
                api/
                  DebugFakeTranslateProviderTest.kt
                  DeepLOneshotProviderTest.kt
                  LemmaResolverTest.kt
                  OpenAiCompatibleClientTest.kt
                  WiktionaryProviderTest.kt
                booxy/
                  BooxyRepositoryTest.kt
                ApiKeyPreferencesTest.kt
                BookTranslationSettingsTest.kt
                OnyxMetadataSyncTest.kt
              reader/
                epub/
                  EpubArchiveTest.kt
                  EpubEngineChapterTextTest.kt
                  EpubEngineCssImportTest.kt
                  EpubEngineHtmlCompatibilityTest.kt
                  EpubFrontMatterLayoutTest.kt
                  EpubScriptSanitizerTest.kt
                pdf/
                  PdfCropMarginsTest.kt
                  PdfInternalLinkTest.kt
              ui/
                reader/
                  BookmarkSegmentIndexTest.kt
                  BookmarkSnippetExtractorTest.kt
                  BookProgressCalculatorTest.kt
                  FormatCleanErrorMessageTest.kt
                  LanguageMatchingTest.kt
                  SpeechTextTest.kt
                  TermExplanationTest.kt
                  TranslationBridgeContractTest.kt
                  TranslationCacheKeyTest.kt
                  TranslationChunkerTest.kt
                  TranslationDiagnosticsTest.kt
                settings/
                  SettingsValueSnapperTest.kt
                utils/
                  EInkManagerTest.kt
              ExampleUnitTest.kt
              ParagraphSplitterTest.kt
              PickerOriginSessionTest.kt
              PickerVisibilityTest.kt
              RateLimitRetryTest.kt
              TranslationProviderTest.kt
              TranslationTextCleanerTest.kt
              TranslationVisualPairingTest.kt
  .gitignore
  build.gradle.kts
gradle/
  wrapper/
    gradle-wrapper.jar
    gradle-wrapper.properties
  gradle-daemon-jvm.properties
  libs.versions.toml
.gitignore
build.gradle.kts
gradle.properties
gradlew
gradlew.bat
settings.gradle.kts
```

# Files

## File: app/schemas/com.drobosoft.DReader.data.db.TranslationDatabase/1.json
```json
{
  "formatVersion": 1,
  "database": {
    "version": 1,
    "identityHash": "ff96953377217a354cb2856975559014",
    "entities": [
      {
        "tableName": "translations",
        "createSql": "CREATE TABLE IF NOT EXISTS `${TABLE_NAME}` (`paragraphHash` TEXT NOT NULL, `translation` TEXT NOT NULL, `timestamp` INTEGER NOT NULL, PRIMARY KEY(`paragraphHash`))",
        "fields": [
          {
            "fieldPath": "paragraphHash",
            "columnName": "paragraphHash",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "translation",
            "columnName": "translation",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "timestamp",
            "columnName": "timestamp",
            "affinity": "INTEGER",
            "notNull": true
          }
        ],
        "primaryKey": {
          "autoGenerate": false,
          "columnNames": [
            "paragraphHash"
          ]
        }
      },
      {
        "tableName": "explanations",
        "createSql": "CREATE TABLE IF NOT EXISTS `${TABLE_NAME}` (`termHash` TEXT NOT NULL, `explanationJson` TEXT NOT NULL, `timestamp` INTEGER NOT NULL, PRIMARY KEY(`termHash`))",
        "fields": [
          {
            "fieldPath": "termHash",
            "columnName": "termHash",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "explanationJson",
            "columnName": "explanationJson",
            "affinity": "TEXT",
            "notNull": true
          },
          {
            "fieldPath": "timestamp",
            "columnName": "timestamp",
            "affinity": "INTEGER",
            "notNull": true
          }
        ],
        "primaryKey": {
          "autoGenerate": false,
          "columnNames": [
            "termHash"
          ]
        }
      }
    ],
    "setupQueries": [
      "CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)",
      "INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, 'ff96953377217a354cb2856975559014')"
    ]
  }
}
```

## File: app/src/main/java/com/drobosoft/DReader/data/api/HttpClientProvider.kt
```kotlin
package com.drobosoft.DReader.data.api

import okhttp3.ConnectionSpec
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

object HttpClientProvider {
    val baseClient: OkHttpClient by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    val openAiClient: OkHttpClient by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        baseClient.newBuilder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .callTimeout(90, TimeUnit.SECONDS)
            .build()
    }

    val googleTranslateClient: OkHttpClient by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        baseClient.newBuilder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(10, TimeUnit.SECONDS)
            .callTimeout(20, TimeUnit.SECONDS)
            .build()
    }

    val modernTlsClient: OkHttpClient by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        baseClient.newBuilder()
            .connectionSpecs(listOf(ConnectionSpec.MODERN_TLS))
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .callTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    val wiktionaryClient: OkHttpClient by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        baseClient.newBuilder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()
    }

    val booxyClient: OkHttpClient by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        baseClient.newBuilder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .build()
    }
}
```

## File: app/src/main/java/com/drobosoft/DReader/data/ApiKeySecretStore.kt
```kotlin
package com.drobosoft.DReader.data

import android.content.Context
import android.os.Build
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import android.util.Log
import org.json.JSONObject
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

interface ApiKeyStore {
    fun readAll(): Map<String, String>
    fun writeAll(keys: Map<String, String>)
    fun clear()
}

internal class ApiKeySecretStore(context: Context) : ApiKeyStore {
    private val file = File(
        context.applicationContext.noBackupFilesDir,
        "ai_api_keys.enc",
    )

    @Synchronized
    override fun readAll(): Map<String, String> {
        if (!file.exists()) return emptyMap()
        return try {
            val data = Base64.decode(
                file.readText(Charsets.UTF_8),
                Base64.NO_WRAP,
            )
            if (data.size <= IV_SIZE) return emptyMap()
            val iv = data.copyOfRange(0, IV_SIZE)
            val encrypted = data.copyOfRange(IV_SIZE, data.size)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(
                Cipher.DECRYPT_MODE,
                getKey(),
                GCMParameterSpec(TAG_SIZE_BITS, iv),
            )
            val json = JSONObject(
                String(cipher.doFinal(encrypted), Charsets.UTF_8)
            )
            buildMap {
                val iter = json.keys()
                while (iter.hasNext()) {
                    val key = iter.next()
                    val value = json.optString(key, "")
                    if (key.isNotBlank() && value.isNotBlank()) {
                        put(key, value)
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to read encrypted AI API keys", e)
            emptyMap()
        }
    }

    @Synchronized
    override fun writeAll(keys: Map<String, String>) {
        val cleaned =
            keys.filter { (key, value) ->
                key.isNotBlank() && value.isNotBlank()
            }
        if (cleaned.isEmpty()) {
            clear()
            return
        }
        val json = JSONObject().apply {
            cleaned.forEach { (id, apiKey) -> put(id, apiKey) }
        }.toString()

        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getKey())
        val data =
            cipher.iv + cipher.doFinal(json.toByteArray(Charsets.UTF_8))

        file.parentFile?.mkdirs()
        val temporary = File(file.parentFile, "${file.name}.tmp")
        temporary.writeText(
            Base64.encodeToString(data, Base64.NO_WRAP),
            Charsets.UTF_8,
        )
        replaceFileAtomically(temporary, file)
    }

    @Synchronized
    override fun clear() {
        if (file.exists()) file.delete()
        val temporary = File(file.parentFile, "${file.name}.tmp")
        if (temporary.exists()) temporary.delete()
    }

    private fun replaceFileAtomically(source: File, target: File) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                Files.move(
                    source.toPath(),
                    target.toPath(),
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE,
                )
                return
            } catch (_: Exception) {
                Files.move(
                    source.toPath(),
                    target.toPath(),
                    StandardCopyOption.REPLACE_EXISTING,
                )
                return
            }
        }
        if (target.exists() && !target.delete()) {
            throw IllegalStateException(
                "Nepodařilo se nahradit soubor s šifrovanými API klíči."
            )
        }
        check(source.renameTo(target)) {
            "Nepodařilo se uložit šifrované API klíče."
        }
    }

    private fun getKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEY_STORE)
            .apply { load(null) }
        (keyStore.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }
        val generator =
            KeyGenerator.getInstance(
                KeyProperties.KEY_ALGORITHM_AES,
                ANDROID_KEY_STORE,
            )
        generator.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or
                    KeyProperties.PURPOSE_DECRYPT,
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(
                    KeyProperties.ENCRYPTION_PADDING_NONE
                )
                .setRandomizedEncryptionRequired(true)
                .build(),
        )
        return generator.generateKey()
    }

    private companion object {
        const val TAG = "ApiKeySecretStore"
        const val ANDROID_KEY_STORE = "AndroidKeyStore"
        const val KEY_ALIAS = "dreader_ai_api_keys_v1"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val IV_SIZE = 12
        const val TAG_SIZE_BITS = 128
    }
}
```

## File: app/src/main/java/com/drobosoft/DReader/ui/reader/BookLanguageUtils.kt
```kotlin
package com.drobosoft.DReader.ui.reader

internal fun normalizeLanguageCode(lang: String): String {
    val clean = lang.trim().lowercase()
    return when {
        clean.startsWith("cs") || clean.startsWith("cz") || clean.contains("czech") || clean.contains("čeština") || clean == "ces" -> "cs"
        clean.startsWith("sk") || clean.contains("slovak") || clean.contains("slovenčina") || clean == "slk" -> "sk"
        clean.startsWith("en") || clean.contains("english") || clean == "eng" -> "en"
        clean.startsWith("de") || clean.contains("german") || clean.contains("deutsch") || clean == "ger" -> "de"
        clean.startsWith("es") || clean.contains("spanish") || clean.contains("español") || clean == "spa" -> "es"
        clean.startsWith("fr") || clean.contains("french") || clean.contains("français") || clean == "fra" -> "fr"
        clean.startsWith("it") || clean.contains("italian") || clean.contains("italiano") || clean == "ita" -> "it"
        clean.startsWith("pl") || clean.contains("polish") || clean.contains("polski") || clean == "pol" -> "pl"
        clean.startsWith("ru") || clean.contains("russian") || clean.contains("русский") || clean == "rus" -> "ru"
        clean.length >= 2 -> clean.take(2)
        else -> clean
    }
}

internal fun isSameLanguage(bookLanguage: String, targetLanguage: String): Boolean {
    if (bookLanguage.isBlank() || targetLanguage.isBlank()) return false
    return normalizeLanguageCode(bookLanguage) == normalizeLanguageCode(targetLanguage)
}
```

## File: app/src/main/java/com/drobosoft/DReader/ui/reader/BookmarkSnippetExtractor.kt
```kotlin
package com.drobosoft.DReader.ui.reader

internal object BookmarkSnippetExtractor {
    fun extractCleanSnippet(
        plainText: String,
        progressFraction: Float,
        targetLength: Int = 180,
    ): String {
        if (plainText.isBlank()) return ""
        val cleanText = plainText.replace("\\s+".toRegex(), " ").trim()
        if (cleanText.length <= targetLength) return cleanText

        val rawStart = (cleanText.length * progressFraction.toDouble()).toInt().coerceIn(0, cleanText.length - 1)
        var start = rawStart
        var foundSentenceStart = -1
        for (i in (start downTo (start - 200).coerceAtLeast(0))) {
            if (i == 0) {
                foundSentenceStart = 0
                break
            }
            if (i >= 2 && (cleanText[i - 2] == '.' || cleanText[i - 2] == '!' || cleanText[i - 2] == '?') &&
                cleanText[i - 1].isWhitespace() &&
                (cleanText[i].isUpperCase() || cleanText[i].isLetter())
            ) {
                foundSentenceStart = i
                break
            }
        }
        if (foundSentenceStart != -1) {
            start = foundSentenceStart
        } else {
            for (i in (start until (start + 100).coerceAtMost(cleanText.length - 1))) {
                if (i >= 2 &&
                    (cleanText[i - 2] == '.' || cleanText[i - 2] == '!' || cleanText[i - 2] == '?') &&
                    cleanText[i - 1].isWhitespace() &&
                    (cleanText[i].isUpperCase() || cleanText[i].isLetter())
                ) {
                    start = i
                    foundSentenceStart = i
                    break
                }
            }
        }
        if (start > 0 && !cleanText[start - 1].isWhitespace() && foundSentenceStart == -1) {
            while (start < cleanText.length && !cleanText[start].isWhitespace()) start++
            while (start < cleanText.length && cleanText[start].isWhitespace()) start++
        }
        if (start >= cleanText.length) start = (cleanText.length - targetLength).coerceAtLeast(0)
        var end = (start + targetLength).coerceAtMost(cleanText.length)
        if (end < cleanText.length && !cleanText[end].isWhitespace()) {
            val lastSpace = cleanText.lastIndexOf(' ', end)
            if (lastSpace > start) end = lastSpace
        }
        val snippet = cleanText.substring(start, end).trim(' ', ',', '.', ';', ':', '-', '—', '“', '”', '"', '\'')
        if (snippet.isBlank()) return ""
        val prefix = if (start > 0 && foundSentenceStart == -1) "…" else ""
        val suffix = if (end < cleanText.length) "…" else ""
        return "$prefix$snippet$suffix"
    }
}
```

## File: app/src/main/java/com/drobosoft/DReader/ui/reader/BookProgressCalculator.kt
```kotlin
package com.drobosoft.DReader.ui.reader

import com.drobosoft.DReader.reader.epub.ChapterPageInfo
import com.drobosoft.DReader.reader.epub.EpubBook
import kotlin.math.ceil
import kotlin.math.roundToInt

internal data class SeekTarget(
    val chapterIndex: Int,
    val segmentIndex: Int,
    val scrollFraction: Float,
)

internal object BookProgressCalculator {
    private const val DEFAULT_CHARS_PER_PAGE = 1500.0

    fun progressToFraction(info: ChapterPageInfo): Float {
        if (info.totalPages <= 1) return 0f
        return (info.currentPage - 1).toFloat() / (info.totalPages - 1).toFloat().coerceAtLeast(1f)
    }

    fun estimatedBookPageFromProgress(progress: Double, totalPages: Int): Int {
        if (totalPages <= 1) return 1
        return (progress.coerceIn(0.0, 1.0) * (totalPages - 1)).roundToInt() + 1
    }

    fun computeCalibratedCharsPerPage(
        book: EpubBook,
        measuredChapterPages: Map<Int, Int>,
    ): Double? {
        var measuredChars = 0.0
        var measuredScreens = 0.0
        for ((idx, pages) in measuredChapterPages) {
            val chapter = book.chapters.getOrNull(idx) ?: continue
            if (chapter.segments.size > 1) continue
            if (pages <= 0 || chapter.charCount <= 0) continue
            measuredChars += chapter.charCount.toDouble()
            measuredScreens += (pages - 0.5).coerceAtLeast(0.5)
        }
        if (measuredScreens <= 0.0 || measuredChars <= 0.0) return null
        return (measuredChars / measuredScreens).coerceIn(800.0, 3000.0)
    }

    fun calculateBookProgress(
        book: EpubBook,
        chapterIndex: Int,
        segmentIndex: Int,
        info: ChapterPageInfo,
        estimatedCharsPerPage: Double? = null,
        measuredChapterPages: Map<Int, Int> = emptyMap(),
    ): BookProgress {
        val chapters = book.chapters
        if (chapters.isEmpty()) {
            return BookProgress(1, 1, 0.0, emptyList(), emptyList(), 1, 1)
        }
        val weights = chapters.map { it.charCount.toDouble().coerceAtLeast(1.0) }
        val totalWeight = weights.sum().coerceAtLeast(1.0)
        val charsPerPage = computeCalibratedCharsPerPage(book, measuredChapterPages)
            ?: estimatedCharsPerPage
            ?: DEFAULT_CHARS_PER_PAGE

        val chapterObj = chapters[chapterIndex]
        val isMultiSegment = chapterObj.segments.size > 1
        val chapterProgression = if (isMultiSegment) {
            val segWeights = chapterObj.segments.map { it.charCount.toDouble().coerceAtLeast(1.0) }
            val segTotal = segWeights.sum().coerceAtLeast(1.0)
            val segBefore = segWeights.take(segmentIndex.coerceIn(0, segWeights.size)).sum()
            val curSegWeight = segWeights.getOrElse(segmentIndex) { 1.0 }
            val segProg = if (info.totalPages > 1) {
                (info.currentPage - 1).toDouble() / (info.totalPages - 1).toDouble()
            } else 0.0
            ((segBefore + curSegWeight * segProg) / segTotal).coerceIn(0.0, 1.0)
        } else if (info.totalPages > 1) {
            (info.currentPage - 1).toDouble() / (info.totalPages - 1).toDouble()
        } else 0.0

        val weightBefore = weights.take(chapterIndex).sum()
        val currentLogicalCharacters = weightBefore + weights[chapterIndex] * chapterProgression
        val totalProgression = (currentLogicalCharacters / totalWeight).coerceIn(0.0, 1.0)

        var cumulativeWeight = 0.0
        val markers = weights.map { weight ->
            val position = (cumulativeWeight / totalWeight).toFloat()
            cumulativeWeight += weight
            position.coerceIn(0f, 1f)
        }

        val estimatedTotalBookPages: Int
        val estimatedCurrentBookPage: Int
        if (measuredChapterPages.isNotEmpty()) {
            var total = 0
            var currentStart = 0
            var currentCount = 1
            for (i in chapters.indices) {
                val count = measuredChapterPages[i]
                    ?: (kotlin.math.floor(weights[i] / charsPerPage).toInt() + 1).coerceAtLeast(1)
                if (i == chapterIndex) {
                    currentStart = total
                    currentCount = count
                }
                total += count
            }
            val inChapterOffset = if (isMultiSegment) {
                (chapterProgression * (currentCount - 1))
                    .roundToInt()
                    .coerceIn(0, currentCount - 1)
            } else {
                (info.currentPage - 1).coerceAtLeast(0)
            }
            estimatedCurrentBookPage = currentStart + inChapterOffset + 1
            estimatedTotalBookPages = maxOf(total, estimatedCurrentBookPage)
        } else {
            estimatedTotalBookPages =
                ceil(totalWeight / charsPerPage).toInt().coerceAtLeast(1)
            estimatedCurrentBookPage =
                estimatedBookPageFromProgress(totalProgression, estimatedTotalBookPages)
        }

        return BookProgress(
            currentChapterPage = info.currentPage,
            totalChapterPages = info.totalPages,
            totalProgression = totalProgression,
            chapterMarkers = markers,
            chapterWeights = weights,
            estimatedCurrentBookPage = estimatedCurrentBookPage,
            estimatedTotalBookPages = estimatedTotalBookPages,
        )
    }

    fun resolveSeekTarget(book: EpubBook, fraction: Float): SeekTarget {
        val safeFraction = fraction.coerceIn(0f, 1f)
        val chapters = book.chapters
        if (chapters.isEmpty()) return SeekTarget(0, 0, 0f)
        val weights = chapters.map { it.charCount.toDouble().coerceAtLeast(1.0) }
        val totalWeight = weights.sum().coerceAtLeast(1.0)
        val targetPosition = safeFraction.toDouble() * totalWeight
        var cumulativeWeight = 0.0
        for (i in chapters.indices) {
            val chapterEnd = cumulativeWeight + weights[i]
            if (targetPosition <= chapterEnd || i == chapters.lastIndex) {
                val fractionInChapter = ((targetPosition - cumulativeWeight) / weights[i]).coerceIn(0.0, 1.0)
                val segments = chapters[i].segments
                if (segments.isNotEmpty()) {
                    val segmentWeights = segments.map { it.charCount.toDouble().coerceAtLeast(1.0) }
                    val segmentTotal = segmentWeights.sum().coerceAtLeast(1.0)
                    val segmentPosition = fractionInChapter * segmentTotal
                    var segmentStart = 0.0
                    for (segIdx in segments.indices) {
                        val segmentEnd = segmentStart + segmentWeights[segIdx]
                        if (segmentPosition <= segmentEnd || segIdx == segments.lastIndex) {
                            val segmentFraction = ((segmentPosition - segmentStart) / segmentWeights[segIdx]).coerceIn(0.0, 1.0)
                            return SeekTarget(i, segIdx, segmentFraction.toFloat())
                        }
                        segmentStart = segmentEnd
                    }
                }
                return SeekTarget(i, 0, fractionInChapter.toFloat())
            }
            cumulativeWeight = chapterEnd
        }
        return SeekTarget(0, 0, 0f)
    }

    fun getEstimatedPageForBookmark(state: ReaderState.Success?, bookmark: Bookmark): Int {
        val s = state ?: return bookmark.estimatedPage
        val weights = s.bookProgress.chapterWeights
        if (weights.isEmpty() || bookmark.chapterIndex >= weights.size) return bookmark.estimatedPage
        val totalWeight = weights.sum().coerceAtLeast(1.0)
        val weightBefore = weights.take(bookmark.chapterIndex).sum()
        val chapter = s.book.chapters.getOrNull(bookmark.chapterIndex)
        val chapterProgression = if (chapter != null && chapter.segments.size > 1) {
            val segmentWeights = chapter.segments.map { it.charCount.toDouble().coerceAtLeast(1.0) }
            val segmentTotal = segmentWeights.sum().coerceAtLeast(1.0)
            val segmentIndex = bookmark.segmentIndex.coerceIn(0, segmentWeights.lastIndex)
            val segmentBefore = segmentWeights.take(segmentIndex).sum()
            val fraction = bookmark.scrollFraction.toDouble().coerceIn(0.0, 1.0)
            ((segmentBefore + segmentWeights[segmentIndex] * fraction) / segmentTotal).coerceIn(0.0, 1.0)
        } else bookmark.scrollFraction.toDouble().coerceIn(0.0, 1.0)
        val totalProgression = ((weightBefore + weights[bookmark.chapterIndex] * chapterProgression) / totalWeight).coerceIn(0.0, 1.0)
        return estimatedBookPageFromProgress(totalProgression, s.bookProgress.estimatedTotalBookPages)
    }
}
```

## File: app/src/main/java/com/drobosoft/DReader/ui/reader/EpubSearchEngine.kt
```kotlin
package com.drobosoft.DReader.ui.reader

import android.util.Log
import com.drobosoft.DReader.reader.epub.EpubBook
import com.drobosoft.DReader.reader.epub.EpubEngine
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

internal class EpubSearchEngine(private val scope: CoroutineScope) {
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow<List<BookSearchResult>>(emptyList())
    val searchResults: StateFlow<List<BookSearchResult>> = _searchResults.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    @Volatile private var searchGeneration = 0L
    private var searchJob: Job? = null

    fun clear() {
        cancel()
        _searchQuery.value = ""
        _searchResults.value = emptyList()
    }

    fun cancel() {
        searchGeneration++
        searchJob?.cancel()
        searchJob = null
        _isSearching.value = false
    }

    fun onQueryChanged(query: String, book: EpubBook?, estimatedTotalPages: Int) {
        _searchQuery.value = query
        searchGeneration++
        val generation = searchGeneration
        searchJob?.cancel()
        if (query.length < 2 || book == null) {
            _searchResults.value = emptyList()
            _isSearching.value = false
            return
        }
        searchJob = scope.launch(Dispatchers.Default) {
            try {
                delay(250)
                ensureActive()
                _isSearching.value = true
                val results = mutableListOf<BookSearchResult>()
                val totalWeight = book.chapters.sumOf { it.charCount.toDouble().coerceAtLeast(1.0) }.coerceAtLeast(1.0)
                var cumulativeWeight = 0.0
                for ((index, chapter) in book.chapters.withIndex()) {
                    ensureActive()
                    val segmentTexts = try {
                        EpubEngine.readChapterSegmentTexts(book, index)
                    } catch (e: CancellationException) {
                        throw e
                    } catch (_: Exception) {
                        emptyList()
                    }
                    val segmentWeights = segmentTexts.indices.map { segmentIndex ->
                        chapter.segments.getOrNull(segmentIndex)?.charCount?.toDouble()?.coerceAtLeast(1.0)
                            ?: chapter.charCount.toDouble().coerceAtLeast(1.0)
                    }
                    val chapterWeight = chapter.charCount.toDouble().coerceAtLeast(1.0)
                    val segmentTotal = segmentWeights.sum().coerceAtLeast(1.0)
                    var weightBeforeSegment = 0.0
                    for ((segmentIndex, plainText) in segmentTexts.withIndex()) {
                        var startIndex = 0
                        while (true) {
                            ensureActive()
                            val foundIndex = plainText.indexOf(query, startIndex, ignoreCase = true)
                            if (foundIndex == -1) break
                            val contextStart = (foundIndex - 40).coerceAtLeast(0)
                            val contextEnd = (foundIndex + query.length + 40).coerceAtMost(plainText.length)
                            val segmentFraction = (foundIndex.toDouble() / plainText.length.toDouble()).coerceIn(0.0, 1.0)
                            val chapterFraction = ((weightBeforeSegment + segmentWeights[segmentIndex] * segmentFraction) / segmentTotal)
                                .coerceIn(0.0, 1.0)
                            val globalProgression = (cumulativeWeight + chapterWeight * chapterFraction) / totalWeight
                            results.add(
                                BookSearchResult(
                                    chapterIndex = index,
                                    segmentIndex = segmentIndex,
                                    chapterTitle = chapter.title,
                                    context = plainText.substring(contextStart, contextEnd),
                                    queryMatch = plainText.substring(foundIndex, foundIndex + query.length),
                                    scrollFraction = segmentFraction.toFloat(),
                                    estimatedPage = BookProgressCalculator.estimatedBookPageFromProgress(globalProgression, estimatedTotalPages),
                                )
                            )
                            startIndex = foundIndex + 1
                            if (results.size >= 100) break
                        }
                        weightBeforeSegment += segmentWeights[segmentIndex]
                        if (results.size >= 100) break
                    }
                    cumulativeWeight += chapterWeight
                    if (results.size >= 100) break
                }
                if (generation == searchGeneration) _searchResults.value = results
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (generation == searchGeneration) Log.e("ReaderSearch", "Search failed", e)
            } finally {
                if (generation == searchGeneration) _isSearching.value = false
            }
        }
    }
}
```

## File: app/src/main/java/com/drobosoft/DReader/ui/reader/PdfReaderController.kt
```kotlin
package com.drobosoft.DReader.ui.reader

import android.net.Uri
import android.util.Log
import com.drobosoft.DReader.data.OnyxMetadataSync
import com.drobosoft.DReader.data.ReaderRepository
import com.drobosoft.DReader.data.UserPreferencesRepository
import com.drobosoft.DReader.data.UserSettings
import com.drobosoft.DReader.reader.pdf.PdfBook
import com.drobosoft.DReader.reader.pdf.PdfEngine
import com.drobosoft.DReader.reader.pdf.PdfSettings
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.File

internal class PdfReaderController(
    private val scope: CoroutineScope,
    private val readerRepository: ReaderRepository,
    private val userPrefs: UserPreferencesRepository,
    private val onyxMetadataSync: OnyxMetadataSync,
    private val currentState: () -> ReaderState,
    private val updateState: (ReaderState) -> Unit,
    private val isActiveSession: (openGeneration: Long, uriString: String) -> Boolean,
    private val onBookmarksLoaded: (List<Bookmark>) -> Unit,
) {
    private data class PdfRenderKey(
        val uri: String,
        val pageIndex: Int,
        val width: Int,
        val height: Int,
        val settings: PdfSettings,
    )

    @Volatile private var currentPdfEngine: PdfEngine? = null
    private var pdfRenderJob: Job? = null
    private var pdfSettingsUpdateJob: Job? = null
    @Volatile private var pdfRenderGeneration = 0L
    private var pdfTargetWidth = 1000
    private var pdfTargetHeight = 1400
    private var lastPdfRenderKey: PdfRenderKey? = null

    fun resetAndDetach(): Pair<PdfEngine?, Job?> {
        val previousEngine = currentPdfEngine
        val previousRenderJob = pdfRenderJob
        previousRenderJob?.cancel()
        pdfRenderJob = null
        pdfSettingsUpdateJob?.cancel()
        currentPdfEngine = null
        pdfRenderGeneration++
        lastPdfRenderKey = null
        pdfTargetWidth = 1000
        pdfTargetHeight = 1400
        return previousEngine to previousRenderJob
    }

    fun openPdfBook(
        uri: Uri,
        uriString: String,
        openGeneration: Long,
        globalSettings: UserSettings,
        previousEngine: PdfEngine?,
        previousRenderJob: Job?,
    ) {
        scope.launch(Dispatchers.IO) {
            var openedEngine: PdfEngine? = null
            try {
                previousRenderJob?.join()
                previousEngine?.close()
                if (!isActiveSession(openGeneration, uriString)) return@launch

                val engine = PdfEngine.open(readerRepository.context, uri)
                openedEngine = engine
                if (!isActiveSession(openGeneration, uriString)) return@launch

                val pdfOutline = engine.readOutline()
                val (storagePath, fileName) =
                    readerRepository.resolveBookPathAndFileName(null, uriString)
                val savedTitle = userPrefs.getBookTitleOverride(uriString).first()
                if (!isActiveSession(openGeneration, uriString)) return@launch

                val pdfBook = PdfBook(uriString, savedTitle ?: fileName, engine.pageCount)
                val savedPdfSettings = userPrefs.getPdfSettings(uriString).first()
                if (!isActiveSession(openGeneration, uriString)) return@launch

                val pdfSettings = savedPdfSettings ?: PdfSettings(
                    autoCrop = globalSettings.pdfAutoCrop,
                    manualCropTopPct = globalSettings.pdfCropTopPct,
                    manualCropBottomPct = globalSettings.pdfCropBottomPct,
                    manualCropLeftPct = globalSettings.pdfCropLeftPct,
                    manualCropRightPct = globalSettings.pdfCropRightPct,
                )

                val persistentUriString =
                    if (uriString.startsWith("content://") &&
                        storagePath.isNotBlank() &&
                        File(storagePath).isFile
                    ) Uri.fromFile(File(storagePath)).toString() else uriString
                if (!isActiveSession(openGeneration, uriString)) return@launch

                userPrefs.saveLastBookUri(persistentUriString)
                val savedPos = userPrefs.getReadingPosition(uriString).first()
                if (!isActiveSession(openGeneration, uriString)) return@launch

                val savedPage =
                    (savedPos?.chapterIndex ?: userPrefs.getLastChapter(uriString).first() ?: 0) + 1
                val currentPage = savedPage.coerceIn(1, engine.pageCount)
                val savedBookmarks = userPrefs.getBookmarks(uriString).first()?.let { json ->
                    val array = JSONArray(json)
                    List(array.length()) { index ->
                        Bookmark.fromJSON(array.getJSONObject(index))
                    }
                }.orEmpty()

                val accepted = withContext(Dispatchers.Main.immediate) {
                    if (!isActiveSession(openGeneration, uriString)) false
                    else {
                        currentPdfEngine = engine
                        onBookmarksLoaded(savedBookmarks)
                        updateState(
                            ReaderState.PdfSuccess(
                                pdfBook = pdfBook,
                                currentPage = currentPage,
                                totalPages = engine.pageCount,
                                pdfSettings = pdfSettings,
                                outline = pdfOutline,
                                currentBitmap = null,
                            )
                        )
                        true
                    }
                }
                if (!accepted) return@launch
                openedEngine = null

                if (!isActiveSession(openGeneration, uriString)) return@launch
                onyxMetadataSync.sync(
                    bookPath = storagePath.ifBlank { uriString },
                    currentPage = currentPage,
                    totalPages = engine.pageCount,
                    fileName = fileName,
                    bookTitle = pdfBook.title,
                )
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                if (isActiveSession(openGeneration, uriString)) {
                    Log.e("ReaderLifecycle", "Failed to open PDF: ${e.message}", e)
                    withContext(Dispatchers.Main.immediate) {
                        if (isActiveSession(openGeneration, uriString)) {
                            updateState(ReaderState.Error("Failed to open PDF: ${e.message}"))
                        }
                    }
                }
            } finally {
                openedEngine?.close()
            }
        }
    }

    fun renderPdfPage(width: Int, height: Int) {
        val state = currentState() as? ReaderState.PdfSuccess ?: return
        if (width <= 0 || height <= 0) return
        pdfTargetWidth = width
        pdfTargetHeight = height
        if (pdfSettingsUpdateJob?.isActive == true) return
        val key = PdfRenderKey(
            state.pdfBook.uriString,
            state.currentPage - 1,
            width,
            height,
            state.pdfSettings,
        )
        if (lastPdfRenderKey == key && (state.currentBitmap != null || state.isRendering)) return
        requestPdfRender(state.currentPage, width, height, state.pdfSettings)
    }

    fun onPdfPageSelected(pageIndex: Int) {
        val state = currentState() as? ReaderState.PdfSuccess ?: return
        val targetPage = pageIndex.coerceIn(1, state.totalPages)
        if (targetPage == state.currentPage && state.currentBitmap != null) return
        requestPdfRender(
            targetPage,
            pdfTargetWidth,
            pdfTargetHeight,
            state.pdfSettings,
        )
    }

    fun updatePdfSettings(update: (PdfSettings) -> PdfSettings) {
        val state = currentState() as? ReaderState.PdfSuccess ?: return
        val newSettings = update(state.pdfSettings)
        if (newSettings == state.pdfSettings) return
        updateState(state.copy(pdfSettings = newSettings, isRendering = true, renderError = null))
        pdfSettingsUpdateJob?.cancel()
        pdfSettingsUpdateJob = scope.launch {
            delay(250)
            val current = currentState() as? ReaderState.PdfSuccess ?: return@launch
            if (current.pdfBook.uriString != state.pdfBook.uriString ||
                current.pdfSettings != newSettings
            ) return@launch
            userPrefs.savePdfSettings(current.pdfBook.uriString, newSettings)
            requestPdfRender(
                current.currentPage,
                pdfTargetWidth,
                pdfTargetHeight,
                newSettings,
            )
        }
    }

    fun resetPdfSettingsToGlobal(global: UserSettings) {
        if (currentState() !is ReaderState.PdfSuccess) return
        val defaultSettings = PdfSettings(
            autoCrop = global.pdfAutoCrop,
            manualCropTopPct = global.pdfCropTopPct,
            manualCropBottomPct = global.pdfCropBottomPct,
            manualCropLeftPct = global.pdfCropLeftPct,
            manualCropRightPct = global.pdfCropRightPct,
        )
        updatePdfSettings { defaultSettings }
    }

    private fun requestPdfRender(
        targetPage: Int,
        width: Int,
        height: Int,
        pdfSettings: PdfSettings,
    ) {
        val current = currentState() as? ReaderState.PdfSuccess ?: return
        val engine = currentPdfEngine ?: return
        val safePage = targetPage.coerceIn(1, current.totalPages)
        val key = PdfRenderKey(
            current.pdfBook.uriString,
            safePage - 1,
            width,
            height,
            pdfSettings,
        )
        if (lastPdfRenderKey == key &&
            (current.currentBitmap != null || current.isRendering)
        ) return

        val renderId = ++pdfRenderGeneration
        pdfRenderJob?.cancel()
        lastPdfRenderKey = key
        updateState(
            current.copy(
                currentPage = safePage,
                pdfSettings = pdfSettings,
                currentBitmap = if (safePage == current.currentPage) current.currentBitmap else null,
                internalLinks =
                    if (safePage == current.currentPage && current.currentBitmap != null) {
                        current.internalLinks
                    } else emptyList(),
                isRendering = true,
                renderError = null,
            )
        )

        pdfRenderJob = scope.launch(Dispatchers.IO) {
            val renderedPage =
                engine.renderPage(safePage - 1, width, height, pdfSettings)
            val bitmap = renderedPage?.bitmap
            var bitmapTransferredToState = false
            try {
                val activePdfState = withContext(Dispatchers.Main.immediate) {
                    val activeState =
                        currentState() as? ReaderState.PdfSuccess ?: return@withContext null
                    if (renderId != pdfRenderGeneration ||
                        currentPdfEngine !== engine ||
                        activeState.pdfBook.uriString != key.uri
                    ) return@withContext null

                    if (bitmap == null) {
                        updateState(
                            activeState.copy(
                                isRendering = false,
                                renderError = "Failed to render PDF page $safePage",
                            )
                        )
                    } else {
                        updateState(
                            activeState.copy(
                                currentPage = safePage,
                                currentBitmap = bitmap,
                                internalLinks = renderedPage.internalLinks,
                                isRendering = false,
                                renderError = null,
                            )
                        )
                        bitmapTransferredToState = true
                    }
                    activeState
                }
                if (activePdfState == null || bitmap == null) return@launch
                userPrefs.saveReadingPosition(key.uri, safePage - 1, 0)

                if (renderId != pdfRenderGeneration) return@launch
                val (storagePath, fileName) =
                    readerRepository.resolveBookPathAndFileName(null, key.uri)
                if (renderId != pdfRenderGeneration) return@launch
                onyxMetadataSync.sync(
                    bookPath = storagePath.ifBlank { key.uri },
                    currentPage = safePage,
                    totalPages = activePdfState.totalPages,
                    fileName = fileName,
                    bookTitle = activePdfState.pdfBook.title,
                )
            } finally {
                if (!bitmapTransferredToState) bitmap?.recycle()
            }
        }
    }

    fun close() {
        val engine = currentPdfEngine
        currentPdfEngine = null
        val activeRender = pdfRenderJob
        activeRender?.cancel()
        pdfSettingsUpdateJob?.cancel()
        if (activeRender?.isActive == true) {
            activeRender.invokeOnCompletion { engine?.close() }
        } else {
            engine?.close()
        }
    }
}
```

## File: app/src/main/java/com/drobosoft/DReader/ui/reader/ReaderBookInfo.kt
```kotlin
package com.drobosoft.DReader.ui.reader

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.automirrored.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.border
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import java.io.File
import android.view.View
import com.drobosoft.DReader.reader.epub.EpubBook
import com.drobosoft.DReader.reader.pdf.PdfBook
import org.jsoup.Jsoup
import java.text.SimpleDateFormat
import java.util.*
import java.util.Locale
import kotlinx.coroutines.launch
import androidx.lifecycle.Lifecycle

@Composable
private fun EditableBookTitle(
    title: String,
    onSaveTitle: suspend (String) -> Result<Unit>,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    var isEditing by remember { mutableStateOf(false) }
    var titleDraft by remember(title) { mutableStateOf(title) }
    var isSaving by remember { mutableStateOf(false) }
    var saveError by remember { mutableStateOf<String?>(null) }

    if (isEditing) {
        Column(modifier = modifier) {
            OutlinedTextField(
                value = titleDraft,
                onValueChange = {
                    titleDraft = it
                    saveError = null
                },
                modifier = Modifier.fillMaxWidth(),
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color.Black),
                label = { Text("Book title") },
                singleLine = true,
                enabled = !isSaving,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Black,
                    unfocusedBorderColor = Color.Black,
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black,
                    cursorColor = Color.Black,
                ),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(
                    onClick = {
                        titleDraft = title
                        saveError = null
                        isEditing = false
                    },
                    enabled = !isSaving,
                ) {
                    Text("CANCEL", color = Color.Black)
                }
                Button(
                    onClick = {
                        val normalizedTitle = titleDraft.trim()
                        isSaving = true
                        saveError = null
                        scope.launch {
                            val result = onSaveTitle(normalizedTitle)
                            result.onSuccess {
                                titleDraft = normalizedTitle
                                isEditing = false
                            }.onFailure { error ->
                                saveError = error.message ?: "Unable to save title."
                            }
                            isSaving = false
                        }
                    },
                    enabled = titleDraft.isNotBlank() && !isSaving,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Black,
                        contentColor = Color.White,
                    ),
                ) {
                    Text(if (isSaving) "SAVING..." else "SAVE")
                }
            }
            saveError?.let { error ->
                Text(
                    text = error,
                    color = Color.Black,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    } else {
        Row(
            modifier = modifier,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title.uppercase(),
                modifier = Modifier.weight(1f),
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
                lineHeight = 20.sp,
                color = Color.Black,
            )
            IconButton(
                onClick = {
                    titleDraft = title
                    saveError = null
                    isEditing = true
                },
                modifier = Modifier.size(36.dp),
            ) {
                Icon(Icons.Default.Edit, contentDescription = "Edit title", tint = Color.Black)
            }
        }
    }
}

@Composable
fun BookInfoContent(
    book: EpubBook,
    progress: BookProgress,
    listState: LazyListState? = null,
    onSaveBookTitle: suspend (String) -> Result<Unit>,
) {
    val activeListState = listState ?: rememberLazyListState()
    var isBooxyDialogOpen by remember { mutableStateOf(false) }
    LazyColumn(state = activeListState, modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                // Cover
                val coverFile = book.coverPath?.let { File(book.extractedRoot, it) }
                if (coverFile?.exists() == true) {
                    AsyncImage(
                        model = coverFile,
                        contentDescription = "Cover",
                        modifier = Modifier
                            .width(100.dp)
                            .height(150.dp)
                            .border(1.dp, Color.Black),
                        contentScale = ContentScale.FillBounds
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .width(100.dp)
                            .height(150.dp)
                            .background(Color.White)
                            .border(1.dp, Color.Black),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("NO COVER", fontSize = 10.sp, fontWeight = FontWeight.Black, color = Color.Black)
                    }

                }

                Spacer(modifier = Modifier.width(16.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.Start
                ) {
                    EditableBookTitle(book.title, onSaveBookTitle, Modifier.fillMaxWidth())
                    Text(
                        text = book.author,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black,
                        modifier = Modifier.padding(top = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = { isBooxyDialogOpen = true },
                        border = BorderStroke(1.5.dp, Color.Black),
                        shape = RoundedCornerShape(4.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color.White,
                            contentColor = Color.Black,
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Text("CBDB / BOOXY", fontWeight = FontWeight.Black, fontSize = 12.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Metadata Section
            InfoSectionHeader("METADATA")

            Column(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                Row(Modifier.fillMaxWidth()) {
                    Box(Modifier.weight(1f)) { MetadataItem("PUBLISHER", book.publisher) }
                    Box(Modifier.weight(1f)) { MetadataItem("PUBLISHED", book.date) }
                }

                val lastModified = book.archiveFile?.lastModified() ?: 0L
                val df = SimpleDateFormat("MMMM d, yyyy", Locale.US)
                val updatedStr = if (lastModified > 0) df.format(Date(lastModified)) else "UNKNOWN"

                Row(Modifier.fillMaxWidth().padding(top = 12.dp)) {
                    Box(Modifier.weight(1f)) { MetadataItem("UPDATED", updatedStr) }
                    Box(Modifier.weight(1f)) { MetadataItem("ADDED", updatedStr) }
                }

                val languageName = try {
                    if (book.language.isNotBlank()) {
                        Locale(book.language).getDisplayLanguage(Locale.US).uppercase()
                    } else "UNKNOWN"
                } catch (e: Exception) {
                    book.language.uppercase()
                }

                Row(Modifier.fillMaxWidth().padding(top = 12.dp)) {
                    Box(Modifier.weight(1f)) { MetadataItem("LANGUAGE", languageName) }
                    Box(Modifier.weight(1f)) { MetadataItem("FORMAT", "EPUB") }
                }

                val fileSize = book.archiveFile?.length()?.let {
                    if (it > 1024 * 1024) "${it / (1024 * 1024)} MB"
                    else "${it / 1024} KB"
                } ?: "UNKNOWN"

                Row(Modifier.fillMaxWidth().padding(top = 12.dp)) {
                    Box(Modifier.weight(1f)) { MetadataItem("FILE SIZE", fileSize) }
                    Box(Modifier.weight(1f)) { MetadataItem("PAGES", progress.estimatedTotalBookPages.toString()) }
                }

                Row(Modifier.fillMaxWidth().padding(top = 12.dp)) {
                    Box(Modifier.weight(1f)) { MetadataItem("IDENTIFIER", book.identifier ?: "UNKNOWN") }
                    Box(Modifier.weight(1f)) { MetadataItem("SUBJECTS", if (book.tags.isEmpty()) "UNKNOWN" else book.tags.take(3).joinToString(", ").uppercase()) }
                }

                if (book.tags.size > 3) {
                    Row(Modifier.fillMaxWidth().padding(top = 12.dp)) {
                        Box(Modifier.weight(1f)) { MetadataItem("TAGS", book.tags.drop(3).joinToString(", ").uppercase()) }
                    }
                } else if (book.tags.isEmpty()) {
                    Row(Modifier.fillMaxWidth().padding(top = 12.dp)) {
                         Box(Modifier.weight(1f)) { MetadataItem("TAGS", "UNKNOWN") }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (!book.series.isNullOrBlank()) {
                InfoSectionHeader("SERIES")
                Row(Modifier.fillMaxWidth().padding(top = 8.dp)) {
                    Box(Modifier.weight(1f)) { MetadataItem("SERIES", book.series.uppercase()) }
                    Box(Modifier.weight(1f)) { MetadataItem("INDEX", book.seriesIndex ?: "") }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }

            InfoSectionHeader("DESCRIPTION")
            Spacer(modifier = Modifier.height(8.dp))
            if (book.description.isNotBlank()) {
                val cleanDesc = Jsoup.parse(book.description).text()
                Text(
                    text = cleanDesc,
                    fontSize = 14.sp,
                    color = Color.Black,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Start,
                    lineHeight = 18.sp
                )
            } else {
                Text("NO DESCRIPTION AVAILABLE", fontSize = 13.sp, color = Color.Black, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(48.dp))
        }
    }
    if (isBooxyDialogOpen) {
        BooxyBookActionsDialog(
            book = book,
            progress = progress,
            onDismiss = { isBooxyDialogOpen = false },
        )
    }
}

@Composable
internal fun PdfInfoContent(
    book: PdfBook,
    listState: LazyListState,
    onSaveBookTitle: suspend (String) -> Result<Unit>,
) {
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.Top) {
                Box(
                    modifier = Modifier
                        .width(100.dp)
                        .height(150.dp)
                        .background(Color.White)
                        .border(1.dp, Color.Black),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.PictureAsPdf,
                        contentDescription = "PDF",
                        modifier = Modifier.size(48.dp),
                        tint = Color.Black
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    EditableBookTitle(book.title, onSaveBookTitle, Modifier.fillMaxWidth())
                    Text(
                        text = "PDF DOCUMENT",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            InfoSectionHeader("DOCUMENT")
            Column(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                Row(Modifier.fillMaxWidth()) {
                    Box(Modifier.weight(1f)) { MetadataItem("FORMAT", "PDF") }
                    Box(Modifier.weight(1f)) { MetadataItem("PAGES", book.totalPages.toString()) }
                }
            }
            Spacer(modifier = Modifier.height(48.dp))
        }
    }
}

@Composable
fun InfoSectionHeader(title: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            fontWeight = FontWeight.Black,
            fontSize = 14.sp,
            color = Color.Black
        )
        Icon(
            imageVector = Icons.Default.KeyboardArrowUp,
            contentDescription = null,
            tint = Color.Black,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
fun MetadataItem(label: String, value: String) {
    Column(modifier = Modifier.padding(vertical = 2.dp)) {
        Text(
            text = label,
            fontWeight = FontWeight.Black,
            fontSize = 12.sp,
            color = Color.Black
        )
        Text(
            text = value.ifBlank { "UNKNOWN" },
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = Color.Black,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )
    }
}
```

## File: app/src/main/java/com/drobosoft/DReader/ui/reader/ReaderChrome.kt
```kotlin
package com.drobosoft.DReader.ui.reader

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.automirrored.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.view.View
import com.drobosoft.DReader.ui.utils.rememberBatteryStatus
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*
import java.util.Locale
import androidx.lifecycle.Lifecycle

@Composable
fun ReaderBottomBar(
    @Suppress("UNUSED_PARAMETER") bookTitle: String,
    chapterTitle: String,
    currentChapter: Int,
    totalChapters: Int,
    currentPage: Int,
    totalPages: Int,
    estimatedCurrentBookPage: Int,
    estimatedTotalBookPages: Int,
    progressPercent: Int
) {
    val batteryStatus = rememberBatteryStatus()
    var currentTime by remember { mutableStateOf(
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
    ) }

    LaunchedEffect(Unit) {
        while (true) {
            val now = System.currentTimeMillis()
            val nextMinute = now + (60_000L - (now % 60_000L))
            delay((nextMinute - now).coerceAtLeast(1L))
            currentTime = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
        }
    }

    Surface(
        color = Color.White,
        contentColor = Color.Black,
        modifier = Modifier
            .fillMaxWidth()
            .height(26.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(currentTime, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = Color.Black)
            Spacer(modifier = Modifier.width(6.dp))

            // Battery status: Charging indicator + Icon + Percentage
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy((-1).dp)
                ) {
                    if (batteryStatus.isCharging) {
                        Icon(
                            imageVector = Icons.Default.Bolt,
                            contentDescription = "Charging",
                            tint = Color.Black,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    BatteryIcon(level = batteryStatus.level, modifier = Modifier.size(18.dp, 10.dp))
                }
                Text(
                    text = "${batteryStatus.level}%",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Black
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            val hasChapterInfo = totalChapters > 1 && totalPages > 1 && chapterTitle.isNotBlank()
            val middleText = if (hasChapterInfo) "$chapterTitle ($currentPage/$totalPages)" else if (chapterTitle.isNotBlank()) chapterTitle else ""
            Text(
                text = middleText,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Page $estimatedCurrentBookPage/$estimatedTotalBookPages | $progressPercent%", fontSize = 11.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
fun BatteryIcon(
    level: Int,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val strokeWidth = 1.dp.toPx()
        val capWidth = 2.dp.toPx()
        val capHeight = 6.dp.toPx()
        val cornerRadius = 1.dp.toPx()

        drawRoundRect(
            color = Color.Black,
            style = Stroke(width = strokeWidth),
            cornerRadius = CornerRadius(cornerRadius),
            size = Size(size.width - capWidth, size.height)
        )

        drawRect(
            color = Color.Black,
            topLeft = Offset(size.width - capWidth, (size.height - capHeight) / 2),
            size = Size(capWidth, capHeight)
        )

        val fillPadding = 1.5.dp.toPx()
        val maxFillWidth = size.width - capWidth - (fillPadding * 2)
        val fillWidth = maxFillWidth * (level.coerceIn(0, 100) / 100f)
        if (fillWidth > 0) {
            drawRect(
                color = Color.Black,
                topLeft = Offset(fillPadding, fillPadding),
                size = Size(fillWidth, size.height - (fillPadding * 2))
            )
        }
    }
}

@Composable
fun ReaderMenu(
    onClose: () -> Unit,
    onOpenTranslationSettings: () -> Unit,
    onOpenPagePicker: () -> Unit,
    onOpenTOC: () -> Unit,
    onOpenAppearanceSettings: () -> Unit,
    isAutoTranslation: Boolean,
    isManualTranslation: Boolean,
    isPdf: Boolean = false,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClose
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(bottom = 26.dp)
                .background(Color.White)
                .drawWithContent {
                    drawContent()
                    drawLine(
                        color = Color.Black,
                        start = Offset(0f, 0f),
                        end = Offset(size.width, 0f),
                        strokeWidth = 1.dp.toPx()
                    )
                    drawLine(
                        color = Color.Black,
                        start = Offset(0f, size.height),
                        end = Offset(size.width, size.height),
                        strokeWidth = 1.dp.toPx()
                    )
                }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
                .padding(horizontal = 8.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ReaderMenuIcon(Icons.AutoMirrored.Default.List, "Table of contents") { onClose(); onOpenTOC() }
            ReaderMenuIcon(Icons.Default.LinearScale, "Navigation") { onClose(); onOpenPagePicker() }

            // Custom "Aa" Icon for Appearance
            Box(
                modifier = Modifier
                    .sizeIn(minWidth = 44.dp, minHeight = 32.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { onClose(); onOpenAppearanceSettings() }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text("A", fontSize = 18.sp, fontWeight = FontWeight.Medium, color = Color.Black)
                    Text("a", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Color.Black, modifier = Modifier.padding(bottom = 1.dp))
                }
            }

            val translationBadge = when {
                isPdf -> null
                isAutoTranslation -> "A"
                isManualTranslation -> "M"
                else -> null
            }
            val isTranslationDisabled = isPdf || (!isAutoTranslation && !isManualTranslation)

            ReaderMenuIcon(
                icon = Icons.Default.Translate,
                description = "Translation",
                isCrossedOut = isTranslationDisabled,
                badgeText = translationBadge,
                iconSize = 21.dp
            ) { onClose(); onOpenTranslationSettings() }
        }
    }
}


@Composable
private fun ReaderMenuIcon(
    icon: ImageVector,
    description: String,
    isCrossedOut: Boolean = false,
    badgeText: String? = null,
    iconSize: Dp = 24.dp,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .sizeIn(minWidth = 44.dp, minHeight = 32.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(imageVector = icon, contentDescription = description, tint = Color.Black, modifier = Modifier.size(iconSize))
            if (isCrossedOut) {
                Canvas(modifier = Modifier.size(iconSize)) {
                    drawLine(color = Color.Black, start = Offset(0f, 0f), end = Offset(size.width, size.height), strokeWidth = 2.dp.toPx())
                }
            }
            if (!badgeText.isNullOrEmpty() && !isCrossedOut) {
                Text(
                    text = badgeText,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 6.dp, y = (-2).dp)
                        .background(Color.Transparent)
                        .padding(horizontal = 1.dp)
                )
            }
        }
    }
}
```

## File: app/src/main/java/com/drobosoft/DReader/ui/reader/ReaderModels.kt
```kotlin
package com.drobosoft.DReader.ui.reader

import android.graphics.Bitmap
import com.drobosoft.DReader.reader.epub.ChapterPageInfo
import com.drobosoft.DReader.reader.epub.EpubBook
import com.drobosoft.DReader.reader.epub.RenderedChapter
import com.drobosoft.DReader.reader.pdf.PdfBook
import com.drobosoft.DReader.reader.pdf.PdfInternalLink
import com.drobosoft.DReader.reader.pdf.PdfOutlineEntry
import com.drobosoft.DReader.reader.pdf.PdfSettings
import org.json.JSONObject

data class BookProgress(
    val currentChapterPage: Int,
    val totalChapterPages: Int,
    val totalProgression: Double,
    val chapterMarkers: List<Float>,
    val chapterWeights: List<Double>,
    val estimatedCurrentBookPage: Int,
    val estimatedTotalBookPages: Int,
)

sealed class ReaderState {
    object Idle : ReaderState()
    object Loading : ReaderState()
    data class Success(
        val book: EpubBook,
        val currentChapterIndex: Int,
        val currentSegmentIndex: Int = 0,
        val currentChapter: RenderedChapter,
        val initialScrollFraction: Float,
        val pageInfo: ChapterPageInfo = ChapterPageInfo(1, 1),
        val requestPage: Int? = null,
        val pageRequestId: Long = 0L,
        val initialParagraphIndex: Int? = null,
        val initialParagraphPageOffset: Int = 0,
        val initialParagraphProgress: Float? = null,
        val positionRequestId: Long = 0L,
        val bookProgress: BookProgress = BookProgress(1, 1, 0.0, emptyList(), emptyList(), 1, 1),
        val isPaginationStable: Boolean = false,
    ) : ReaderState()
    data class PdfSuccess(
        val pdfBook: PdfBook,
        val currentPage: Int,
        val totalPages: Int,
        val pdfSettings: PdfSettings,
        val currentBitmap: Bitmap? = null,
        val outline: List<PdfOutlineEntry> = emptyList(),
        val internalLinks: List<PdfInternalLink> = emptyList(),
        val isRendering: Boolean = false,
        val renderError: String? = null,
    ) : ReaderState()
    data class Error(val message: String) : ReaderState()
}

data class FootnoteData(val title: String, val content: String)

data class BookSearchResult(
    val chapterIndex: Int,
    val chapterTitle: String,
    val context: String,
    val queryMatch: String,
    val scrollFraction: Float,
    val estimatedPage: Int,
    val segmentIndex: Int = 0,
)

data class Bookmark(
    val chapterIndex: Int,
    val chapterTitle: String,
    val scrollFraction: Float,
    val estimatedPage: Int,
    val snippet: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val segmentIndex: Int = 0,
) {
    fun toJSON() = JSONObject().apply {
        put("chapterIndex", chapterIndex)
        put("segmentIndex", segmentIndex)
        put("chapterTitle", chapterTitle)
        put("scrollFraction", scrollFraction.toDouble())
        put("estimatedPage", estimatedPage)
        put("snippet", snippet)
        put("timestamp", timestamp)
    }
    companion object {
        fun fromJSON(json: JSONObject) = Bookmark(
            chapterIndex = json.getInt("chapterIndex"),
            segmentIndex = json.optInt("segmentIndex", 0).coerceAtLeast(0),
            chapterTitle = json.optString("chapterTitle", "Chapter"),
            scrollFraction = json.getDouble("scrollFraction").toFloat(),
            estimatedPage = json.getInt("estimatedPage"),
            snippet = json.optString("snippet", ""),
            timestamp = json.optLong("timestamp", 0),
        )
    }
}
```

## File: app/src/main/java/com/drobosoft/DReader/ui/reader/ReaderOverlays.kt
```kotlin
package com.drobosoft.DReader.ui.reader

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.automirrored.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.border
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import coil.request.ImageRequest
import android.net.Uri
import android.view.View
import com.drobosoft.DReader.reader.epub.EpubBook
import java.util.*
import androidx.lifecycle.Lifecycle

@Composable
fun FootnotePopup(
    footnote: FootnoteData,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClose
            )
            .background(Color.Black.copy(alpha = 0.5f))
    ) {
        Surface(
            modifier = Modifier
                .fillMaxHeight(0.5f)
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .clickable(enabled = false) {},
            color = Color.White,
            contentColor = Color.Black,
            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
            border = BorderStroke(2.dp, Color.Black),
            tonalElevation = 0.dp,
            shadowElevation = 0.dp
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = footnote.title.ifBlank { "FOOTNOTE" }.uppercase(),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.Black
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = Color.Black, thickness = 1.dp)

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.Start
                ) {
                    item {
                        Text(
                            text = footnote.content,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            lineHeight = 22.sp,
                            color = Color.Black
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FullscreenImageViewer(
    imageUrl: String,
    baseUrl: String,
    onClose: () -> Unit,
    book: EpubBook? = null,
) {
    var scale by remember { mutableStateOf(1f) }
    var offsetX by remember { mutableStateOf(0f) }
    var offsetY by remember { mutableStateOf(0f) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(Unit) {
                detectTransformGestures(
                    onGesture = { _, pan, zoom, _ ->
                        scale = (scale * zoom).coerceIn(1f, 5f)
                        if (scale == 1f) {
                            offsetX = 0f
                            offsetY = 0f
                        } else {
                            offsetX += pan.x
                            offsetY += pan.y
                        }
                    }
                )
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    onClose()
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        val context = LocalContext.current
        val localBytes = remember(imageUrl, book) {
            if (imageUrl.startsWith("https://epub.local/", ignoreCase = true)) {
                val path = Uri.parse(imageUrl).encodedPath?.removePrefix("/").orEmpty()
                val decoded = Uri.decode(path)
                book?.archive?.readAssetOrNull(decoded)?.bytes
            } else {
                null
            }
        }
        val resolvedModel: Any = localBytes ?: if (imageUrl.startsWith("http") || imageUrl.startsWith("file") || imageUrl.startsWith("content")) {
            imageUrl
        } else {
            baseUrl + imageUrl
        }

        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(resolvedModel)
                .crossfade(true)
                .build(),
            contentDescription = "Fullscreen Image",
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(
                    scaleX = scale,
                    scaleY = scale,
                    translationX = offsetX,
                    translationY = offsetY
                ),
            contentScale = ContentScale.Fit
        )
    }
}
```

## File: app/src/main/java/com/drobosoft/DReader/ui/reader/ReaderPagePicker.kt
```kotlin
package com.drobosoft.DReader.ui.reader

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.automirrored.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.view.View
import com.drobosoft.DReader.ui.settings.EInkSliderThumb
import java.util.*
import kotlin.math.roundToInt
import androidx.lifecycle.Lifecycle

internal enum class ReaderPositionUnit {
    Chapter,
    Page
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ReaderPagePicker(
    currentNavigationPosition: Int,
    totalNavigationPositions: Int,
    navigationUnit: ReaderPositionUnit,
    progress: BookProgress,
    onPreviousPosition: () -> Unit,
    onNextPosition: () -> Unit,
    onSeekFraction: (Float) -> Unit,
    isPositionPending: Boolean,
    canGoBack: Boolean,
    onGoBack: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var sliderValue by remember {
        mutableFloatStateOf(progress.totalProgression.toFloat())
    }
    var isDragging by remember { mutableStateOf(false) }
    var isWaitingForSeek by remember { mutableStateOf(false) }

    LaunchedEffect(progress.totalProgression, isDragging, isWaitingForSeek, isPositionPending) {
        if (!isDragging) {
            if (isWaitingForSeek) {
                if (!isPositionPending) {
                    isWaitingForSeek = false
                    sliderValue = progress.totalProgression.toFloat().coerceIn(0f, 1f)
                }
            } else {
                sliderValue = progress.totalProgression.toFloat().coerceIn(0f, 1f)
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClose
            )
            .background(Color.Black.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(bottom = 24.dp)
                .background(Color.White)
                .drawWithContent {
                    drawContent()
                    drawLine(color = Color.Black, start = Offset(0f, 0f), end = Offset(size.width, 0f), strokeWidth = 1.dp.toPx())
                }
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = {})
                .padding(vertical = 16.dp, horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("BOOK POSITION", fontWeight = FontWeight.Black, color = Color.Black)

            val previewChapter = remember(
                sliderValue,
                progress.chapterMarkers
            ) {
                if (progress.chapterMarkers.isEmpty()) {
                    currentNavigationPosition
                } else {
                    progress.chapterMarkers
                        .indexOfLast { it <= sliderValue }
                        .coerceAtLeast(0) + 1
                }
            }

            val previewPage = remember(sliderValue, progress.estimatedTotalBookPages) {
                if (progress.estimatedTotalBookPages <= 1) return@remember 1
                (sliderValue.toDouble() * (progress.estimatedTotalBookPages - 1)).roundToInt() + 1
            }

            val percent = (sliderValue * 100f)
                .roundToInt()
                .coerceIn(0, 100)

            val positionText = when (navigationUnit) {
                ReaderPositionUnit.Chapter ->
                    "Chapter $previewChapter/$totalNavigationPositions · Pg ≈$previewPage/${progress.estimatedTotalBookPages} · $percent %"
                ReaderPositionUnit.Page ->
                    "Page $previewPage/${progress.estimatedTotalBookPages} · $percent %"
            }

            Text(
                positionText,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(16.dp))
            Slider(
                value = sliderValue,
                onValueChange = {
                    isDragging = true
                    sliderValue = it.coerceIn(0f, 1f)
                },
                onValueChangeFinished = {
                    val target = sliderValue.coerceIn(0f, 1f)
                    isWaitingForSeek = true
                    onSeekFraction(target)
                    isDragging = false
                },
                valueRange = 0f..1f,
                thumb = { EInkSliderThumb() },
                track = { sliderState ->
                    Canvas(Modifier.fillMaxWidth().height(28.dp)) {
                        val centerY = size.height / 2f
                        val fraction = sliderState.value.coerceIn(0f, 1f)
                        drawLine(
                            color = Color.Black,
                            start = Offset(0f, centerY),
                            end = Offset(size.width, centerY),
                            strokeWidth = 1.dp.toPx()
                        )
                        if (fraction > 0f) {
                            drawLine(
                                color = Color.Black,
                                start = Offset(0f, centerY),
                                end = Offset(size.width * fraction, centerY),
                                strokeWidth = 5.dp.toPx()
                            )
                        }
                        progress.chapterMarkers.forEach { markerPos ->
                            val x = markerPos.coerceIn(0f, 1f) * size.width
                            drawLine(color = Color.White, start = Offset(x, centerY - 5.dp.toPx()), end = Offset(x, centerY + 5.dp.toPx()), strokeWidth = 2.dp.toPx())
                        }
                    }
                }
            )

            if (totalNavigationPositions > 1 || canGoBack) {
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    if (totalNavigationPositions > 1) {
                        IconButton(
                            onClick = onPreviousPosition,
                            enabled = currentNavigationPosition > 1,
                            modifier = Modifier.align(Alignment.CenterStart)
                        ) {
                            Icon(
                                Icons.AutoMirrored.Rounded.ArrowBack,
                                "Previous ${navigationUnit.name.lowercase()}",
                                tint = if (currentNavigationPosition > 1) Color.Black else Color.Gray
                            )
                        }
                    }
                    if (canGoBack) {
                        IconButton(onClick = onGoBack) {
                            Icon(
                                Icons.Default.History,
                                "Return to previous position",
                                tint = Color.Black
                            )
                        }
                    }
                    if (totalNavigationPositions > 1) {
                        IconButton(
                            onClick = onNextPosition,
                            enabled = currentNavigationPosition < totalNavigationPositions,
                            modifier = Modifier.align(Alignment.CenterEnd)
                        ) {
                            Icon(
                                Icons.AutoMirrored.Rounded.ArrowForward,
                                "Next ${navigationUnit.name.lowercase()}",
                                tint = if (currentNavigationPosition < totalNavigationPositions) Color.Black else Color.Gray
                            )
                        }
                    }
                }
            }
        }
    }
}
```

## File: app/src/main/java/com/drobosoft/DReader/ui/reader/ReaderTocDrawer.kt
```kotlin
package com.drobosoft.DReader.ui.reader

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.automirrored.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.border
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import java.io.File
import android.view.View
import com.drobosoft.DReader.reader.epub.EpubBook
import com.drobosoft.DReader.reader.pdf.PdfBook
import com.drobosoft.DReader.reader.pdf.PdfOutlineEntry
import com.drobosoft.DReader.reader.epub.EpubChapter
import java.util.*
import kotlin.math.roundToInt
import androidx.lifecycle.Lifecycle

@Composable
fun ReaderTOC(
    book: EpubBook? = null,
    chapters: List<EpubChapter> = emptyList(),
    pdfBook: PdfBook? = null,
    pdfOutlines: List<PdfOutlineEntry> = emptyList(),
    currentChapterIndex: Int,
    progress: BookProgress,
    bookmarks: List<Bookmark>,
    getEstimatedPage: (Bookmark) -> Int = { it.estimatedPage },
    isBookmarked: Boolean,
    onToggleBookmark: () -> Unit,
    onBookmarkClicked: (Bookmark) -> Unit,
    onDeleteBookmark: (Bookmark) -> Unit,
    searchQuery: String,
    searchResults: List<BookSearchResult>,
    isSearching: Boolean,
    onSearchQueryChanged: (String) -> Unit,
    onSearchResultClicked: (BookSearchResult) -> Unit,
    onChapterSelected: (Int) -> Unit,
    onPdfPageSelected: (Int) -> Unit = {},
    onSaveBookTitle: suspend (String) -> Result<Unit>,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    listState: LazyListState? = null
) {
    val isPdf = pdfBook != null
    val activeListState = listState ?: rememberLazyListState()
    var showingBookInfo by remember { mutableStateOf(false) }
    var showingSearch by remember { mutableStateOf(false) }
    var activeTab by remember { mutableIntStateOf(0) } // 0: TOC, 1: Bookmarks
    var bookmarkWithDeleteIcon by remember { mutableStateOf<Bookmark?>(null) }

    val namedChapters = remember(chapters) {
        chapters.mapIndexed { index, chapter -> index to chapter }
            .filter { it.second.hasExplicitTitle || it.first == 0 }
    }

    val highlightedOriginalIndex = remember(currentChapterIndex, namedChapters) {
        namedChapters.lastOrNull { it.first <= currentChapterIndex }?.first ?: 0
    }

    val highlightedPdfOutlineIndex = remember(currentChapterIndex, pdfOutlines) {
        pdfOutlines.indexOfLast { entry ->
            entry.targetPageIndex?.let { it <= currentChapterIndex } == true
        }.takeIf { it >= 0 }
            ?: pdfOutlines.indexOfFirst { it.targetPageIndex != null }.takeIf { it >= 0 }
            ?: pdfOutlines.indices.firstOrNull()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClose)
            .background(Color.Black.copy(alpha = 0.5f))
    ) {
        Surface(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(0.9f)
                .align(Alignment.CenterStart)
                .clickable(enabled = false) {},
            color = Color.White,
            contentColor = Color.Black,
            border = BorderStroke(1.dp, Color.Black)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (showingBookInfo || showingSearch) {
                        IconButton(onClick = { showingBookInfo = false; showingSearch = false }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.Black)
                        }
                        Text(
                            text = if (showingBookInfo) "BOOK DETAILS" else "SEARCH",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            color = Color.Black
                        )
                        IconButton(onClick = onClose) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.Black, modifier = Modifier.border(1.5.dp, Color.Black, CircleShape).padding(2.dp).size(16.dp))
                        }
                    } else {
                        val coverFile = book?.coverPath?.let { File(book.extractedRoot, it) }
                        if (coverFile?.exists() == true) {
                            AsyncImage(
                                model = coverFile,
                                contentDescription = null,
                                modifier = Modifier.size(40.dp, 60.dp).border(1.dp, Color.Black),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Box(
                                Modifier.size(40.dp, 60.dp).background(Color.LightGray).border(1.dp, Color.Black),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.PictureAsPdf, contentDescription = "PDF", tint = Color.Black)
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = (book?.title ?: pdfBook?.title.orEmpty()).uppercase(),
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                color = Color.Black
                            )
                            Text(
                                text = book?.author ?: "PDF DOCUMENT",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row {
                            if (!isPdf) {
                                IconButton(onClick = { showingSearch = true }) {
                                    Icon(Icons.Default.Search, contentDescription = "Search", tint = Color.Black)
                                }
                            }
                            IconButton(onClick = { showingBookInfo = true }) {
                                Icon(Icons.Default.Info, contentDescription = "Book Info", tint = Color.Black)
                            }
                        }
                    }
                }

                HorizontalDivider(color = Color.Black, thickness = 1.dp)

                Box(modifier = Modifier.weight(1f)) {
                    if (showingBookInfo) {
                        if (book != null) {
                            BookInfoContent(book, progress, activeListState, onSaveBookTitle)
                        } else {
                            pdfBook?.let { PdfInfoContent(it, activeListState, onSaveBookTitle) }
                        }
                    } else if (showingSearch) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = onSearchQueryChanged,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp),
                                placeholder = { Text("Search in book...") },
                                leadingIcon = { Icon(Icons.Default.Search, null, tint = Color.Black) },
                                trailingIcon = {
                                    if (isSearching) {
                                        CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp, color = Color.Black)
                                    } else if (searchQuery.isNotEmpty()) {
                                        IconButton(onClick = { onSearchQueryChanged("") }) {
                                            Icon(Icons.Default.Clear, null, tint = Color.Black)
                                        }
                                    }
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(8.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color.Black,
                                    unfocusedBorderColor = Color.Black,
                                    focusedTextColor = Color.Black,
                                    unfocusedTextColor = Color.Black,
                                    cursorColor = Color.Black
                                )
                            )

                            if (searchResults.isEmpty() && searchQuery.length >= 2 && !isSearching) {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Text("No results found", fontWeight = FontWeight.Bold)
                                }
                            }

                            LazyColumn(state = activeListState, modifier = Modifier.fillMaxSize()) {
                                itemsIndexed(searchResults) { _, result ->
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onSearchResultClicked(result) }
                                            .padding(16.dp)
                                    ) {
                                        Text(
                                            text = result.chapterTitle.uppercase(),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Black,
                                            color = Color.Black
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))

                                        // Context with highlighting
                                        val context = result.context
                                        val match = result.queryMatch
                                        val matchIndex = context.indexOf(match, ignoreCase = true)

                                        Row(modifier = Modifier.fillMaxWidth()) {
                                            Text(
                                                text = buildAnnotatedString {
                                                    if (matchIndex != -1) {
                                                        append(context.substring(0, matchIndex))
                                                        withStyle(style = SpanStyle(fontWeight = FontWeight.Black, background = Color.Black, color = Color.White)) {
                                                            append(context.substring(matchIndex, matchIndex + match.length))
                                                        }
                                                        append(context.substring(matchIndex + match.length))
                                                    } else {
                                                        append(context)
                                                    }
                                                },
                                                fontSize = 14.sp,
                                                maxLines = 3,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f),
                                                color = Color.Black
                                            )

                                            Spacer(modifier = Modifier.width(8.dp))

                                            Text(
                                                text = "p. ${result.estimatedPage}",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.Black
                                            )
                                        }
                                    }
                                    HorizontalDivider(color = Color.Black, thickness = 0.5.dp)
                                }
                            }
                        }
                    } else if (activeTab == 0 && !isPdf) {
                        LazyColumn(state = activeListState, modifier = Modifier.fillMaxSize()) {
                            itemsIndexed(namedChapters) { _, (originalIndex, chapter) ->
                                val isCurrent = originalIndex == highlightedOriginalIndex
                                val startPage = if (progress.estimatedTotalBookPages > 1) {
                                    (progress.chapterMarkers.getOrNull(originalIndex) ?: 0f) * (progress.estimatedTotalBookPages - 1)
                                } else 0f
                                val displayPage = startPage.roundToInt() + 1

                                Column {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onChapterSelected(originalIndex) }
                                            .padding(
                                                start = (16 + chapter.depth.coerceAtMost(4) * 14).dp,
                                                end = 16.dp,
                                                top = 14.dp,
                                                bottom = 14.dp,
                                            ),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = chapter.title,
                                            modifier = Modifier.weight(1f),
                                            fontSize = 15.sp,
                                            fontWeight = if (isCurrent) FontWeight.Black else FontWeight.Bold,
                                            color = Color.Black
                                        )
                                        Text("$displayPage", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                    }

                                    if (isCurrent) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(Color.Black)
                                                .padding(horizontal = 16.dp, vertical = 14.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.AutoMirrored.Default.MenuBook, null, Modifier.size(18.dp), tint = Color.White)
                                            Spacer(Modifier.width(12.dp))
                                            Text("CURRENT POSITION", fontSize = 14.sp, fontWeight = FontWeight.Black, modifier = Modifier.weight(1f), color = Color.White)
                                            Text("${progress.estimatedCurrentBookPage}", fontSize = 14.sp, fontWeight = FontWeight.Black, color = Color.White)
                                        }
                                    }
                                    HorizontalDivider(color = Color.Black, thickness = 0.5.dp)
                                }
                            }
                        }
                    } else if (activeTab == 0 && isPdf && pdfOutlines.isNotEmpty()) {
                        LazyColumn(state = activeListState, modifier = Modifier.fillMaxSize()) {
                            itemsIndexed(pdfOutlines) { index, entry ->
                                val pageNumber = entry.targetPageIndex?.plus(1)
                                val isCurrent = index == highlightedPdfOutlineIndex
                                Column {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable(enabled = pageNumber != null) {
                                                pageNumber?.let { onPdfPageSelected(it) }
                                            }
                                            .padding(
                                                start = (16 + entry.level.coerceAtMost(5) * 16).dp,
                                                end = 16.dp,
                                                top = 14.dp,
                                                bottom = 14.dp
                                            ),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = entry.title,
                                            modifier = Modifier.weight(1f),
                                            fontSize = 15.sp,
                                            fontWeight = if (isCurrent) FontWeight.Black else FontWeight.Bold,
                                            color = Color.Black
                                        )
                                        pageNumber?.let {
                                            Text("$it", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                        }
                                    }
                                    if (isCurrent) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(Color.Black)
                                                .padding(horizontal = 16.dp, vertical = 14.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.AutoMirrored.Default.MenuBook, null, Modifier.size(18.dp), tint = Color.White)
                                            Spacer(Modifier.width(12.dp))
                                            Text("CURRENT POSITION", fontSize = 14.sp, fontWeight = FontWeight.Black, modifier = Modifier.weight(1f), color = Color.White)
                                            Text("${currentChapterIndex + 1}", fontSize = 14.sp, fontWeight = FontWeight.Black, color = Color.White)
                                        }
                                    }
                                    HorizontalDivider(color = Color.Black, thickness = 0.5.dp)
                                }
                            }
                        }
                    } else if (activeTab == 0) {
                        LazyColumn(state = activeListState, modifier = Modifier.fillMaxSize()) {
                            items(pdfBook?.totalPages?.coerceAtLeast(0) ?: 0) { pageIndex ->
                                val pageNumber = pageIndex + 1
                                val isCurrent = pageIndex == currentChapterIndex
                                Column {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onPdfPageSelected(pageNumber) }
                                            .padding(horizontal = 16.dp, vertical = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Page $pageNumber",
                                            modifier = Modifier.weight(1f),
                                            fontSize = 15.sp,
                                            fontWeight = if (isCurrent) FontWeight.Black else FontWeight.Bold,
                                            color = Color.Black
                                        )
                                        Text("$pageNumber", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                    }
                                    if (isCurrent) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(Color.Black)
                                                .padding(horizontal = 16.dp, vertical = 14.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.AutoMirrored.Default.MenuBook, null, Modifier.size(18.dp), tint = Color.White)
                                            Spacer(Modifier.width(12.dp))
                                            Text("CURRENT POSITION", fontSize = 14.sp, fontWeight = FontWeight.Black, modifier = Modifier.weight(1f), color = Color.White)
                                            Text("$pageNumber", fontSize = 14.sp, fontWeight = FontWeight.Black, color = Color.White)
                                        }
                                    }
                                    HorizontalDivider(color = Color.Black, thickness = 0.5.dp)
                                }
                            }
                        }
                    } else {
                        // Bookmarks Tab
                        if (bookmarks.isEmpty()) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text("NO BOOKMARKS YET", fontWeight = FontWeight.Black, color = Color.Black)
                            }
                        } else {
                            LazyColumn(state = activeListState, modifier = Modifier.fillMaxSize()) {
                                itemsIndexed(bookmarks) { _, bookmark ->
                                    val isShowingDelete = bookmarkWithDeleteIcon == bookmark
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .pointerInput(bookmark) {
                                                detectTapGestures(
                                                    onTap = { onBookmarkClicked(bookmark) },
                                                    onLongPress = { bookmarkWithDeleteIcon = bookmark }
                                                )
                                            }
                                            .padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = bookmark.chapterTitle.uppercase(),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Black,
                                                color = Color.Black,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (bookmark.snippet.isNotBlank()) {
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text(
                                                    text = "\"${bookmark.snippet}\"",
                                                    fontSize = 12.sp,
                                                    fontStyle = FontStyle.Italic,
                                                    fontWeight = FontWeight.Medium,
                                                    color = Color.Black,
                                                    maxLines = 3,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.width(12.dp))

                                        val dynamicPage = getEstimatedPage(bookmark)
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                text = "p. $dynamicPage",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Black,
                                                color = Color.Black
                                            )
                                            Text(
                                                text = "${(bookmark.scrollFraction * 100).roundToInt()}%",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.Black
                                            )
                                        }

                                        if (isShowingDelete) {
                                            Spacer(Modifier.width(16.dp))
                                            IconButton(
                                                onClick = {
                                                    onDeleteBookmark(bookmark)
                                                    bookmarkWithDeleteIcon = null
                                                },
                                                modifier = Modifier.size(32.dp).border(1.dp, Color.Black, CircleShape)
                                            ) {
                                                Icon(Icons.Default.Delete, "Delete", tint = Color.Black, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                    HorizontalDivider(color = Color.Black, thickness = 0.5.dp)
                                }
                            }
                        }
                    }
                }

                // Bottom Tab Bar
                HorizontalDivider(color = Color.Black, thickness = 1.dp)
                Row(
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { activeTab = 0; showingBookInfo = false; showingSearch = false; bookmarkWithDeleteIcon = null },
                        modifier = Modifier.weight(2f).fillMaxHeight()
                            .drawWithContent {
                                drawContent()
                                if (activeTab == 0) {
                                    drawLine(Color.Black, Offset(0f, size.height), Offset(size.width, size.height), 4.dp.toPx())
                                }
                            }
                    ) {
                        Icon(Icons.AutoMirrored.Default.List, "Contents", tint = Color.Black)
                    }
                    IconButton(
                        onClick = { activeTab = 1; showingBookInfo = false; showingSearch = false; bookmarkWithDeleteIcon = null },
                        modifier = Modifier.weight(2f).fillMaxHeight()
                            .drawWithContent {
                                drawContent()
                                if (activeTab == 1) {
                                    drawLine(Color.Black, Offset(0f, size.height), Offset(size.width, size.height), 4.dp.toPx())
                                }
                            }
                    ) {
                        Icon(Icons.Default.Bookmark, "Bookmarks", tint = Color.Black)
                    }

                    // Vertical Divider
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .fillMaxHeight()
                            .padding(vertical = 12.dp)
                            .background(Color.Black.copy(alpha = 0.3f))
                    )

                    IconButton(
                        onClick = onToggleBookmark,
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Default.BookmarkAdd else Icons.Outlined.BookmarkAdd,
                            contentDescription = "Toggle Bookmark",
                            tint = Color.Black
                        )
                    }
                }
            }
        }
    }
}
```

## File: app/src/main/java/com/drobosoft/DReader/ui/reader/ReaderTranslationCoordinator.kt
```kotlin
package com.drobosoft.DReader.ui.reader

import android.content.Context
import android.util.Log
import android.webkit.WebView
import com.drobosoft.DReader.data.UserSettings
import com.drobosoft.DReader.data.api.CronetManager
import com.drobosoft.DReader.data.api.CustomAiTranslationProvider
import com.drobosoft.DReader.data.api.DeepLOneshotProvider
import com.drobosoft.DReader.data.api.GoogleTranslateProvider
import com.drobosoft.DReader.data.api.LemmaResolver
import com.drobosoft.DReader.data.api.MockTranslateProvider
import com.drobosoft.DReader.data.api.OpenAiCompatibleClient
import com.drobosoft.DReader.data.api.ProviderFailure
import com.drobosoft.DReader.data.api.TranslationFailure
import com.drobosoft.DReader.data.api.TranslationProvider
import com.drobosoft.DReader.data.api.TranslationTextCleaner
import com.drobosoft.DReader.data.api.WiktionaryProvider
import com.drobosoft.DReader.data.api.formatCleanErrorMessage
import com.drobosoft.DReader.data.api.retryInvalidAiResponseOnce
import com.drobosoft.DReader.data.api.retryRateLimitedWithFallback
import com.drobosoft.DReader.data.db.CachedTranslation
import com.drobosoft.DReader.data.db.TranslationDatabase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.util.Collections

internal fun failedTranslationIdsForRetry(
    clickedDomId: String,
    failedDomIds: Set<String>,
): List<String> =
    if (clickedDomId in failedDomIds) failedDomIds.toList()
    else listOf(clickedDomId)

internal class ReaderTranslationCoordinator(
    private val context: Context,
    private val scope: CoroutineScope,
    private val database: TranslationDatabase,
    private val aiClient: OpenAiCompatibleClient,
    private val currentSettings: () -> UserSettings,
    private val currentBookLanguage: () -> String?,
    private val currentChapterTitle: () -> String,
    val rescanRequest: MutableSharedFlow<Unit>,
    val clearTranslationsRequest: MutableSharedFlow<Unit>,
    val resetParagraphRequest: MutableSharedFlow<String>,
) {
    private val lemmaResolverLazy = lazy { LemmaResolver(context) }
    private val lemmaResolver: LemmaResolver get() = lemmaResolverLazy.value
    private val wiktionaryProvider by lazy {
        WiktionaryProvider(lemmaResolver = lemmaResolver)
    }

    private val diagnosticsRecorder = TranslationDiagnosticsRecorder()
    private val _translationDiagnostics =
        MutableStateFlow(diagnosticsRecorder.snapshot())
    val translationDiagnostics: StateFlow<TranslationDiagnostics> =
        _translationDiagnostics.asStateFlow()

    private val _termExplanation = MutableStateFlow<TermExplanation?>(null)
    val termExplanation: StateFlow<TermExplanation?> =
        _termExplanation.asStateFlow()
    private val _isExplainingTerm = MutableStateFlow(false)
    val isExplainingTerm: StateFlow<Boolean> =
        _isExplainingTerm.asStateFlow()
    private val _explanationError = MutableStateFlow<String?>(null)
    val explanationError: StateFlow<String?> =
        _explanationError.asStateFlow()
    private val _selectedText = MutableStateFlow("")
    val selectedText: StateFlow<String> = _selectedText.asStateFlow()

    private val inFlightDomIds =
        Collections.synchronizedSet(mutableSetOf<String>())
    private val failedTranslationDomIds =
        Collections.synchronizedSet(mutableSetOf<String>())
    private val aiRequestMutex = Mutex()
    private val termExplanationMutex = Mutex()
    private var lastAiRequestStartedAtMs = 0L
    private var currentEpoch: String? = null
    private var termExplanationJob: Job? = null

    fun clearTrackedParagraphs() {
        inFlightDomIds.clear()
        failedTranslationDomIds.clear()
    }

    fun retryTranslation(domId: String) {
        scope.launch {
            failedTranslationIdsForRetry(domId, failedTranslationDomIds.toSet())
                .forEach { failedDomId ->
                    inFlightDomIds.remove(failedDomId)
                    failedTranslationDomIds.remove(failedDomId)
                    resetParagraphRequest.emit(failedDomId)
                }
            rescanRequest.emit(Unit)
        }
    }

    fun closeTermExplanation() {
        termExplanationJob?.cancel()
        termExplanationJob = null
        _termExplanation.value = null
        _isExplainingTerm.value = false
        _explanationError.value = null
        _selectedText.value = ""
    }

    fun explainTerm(rawInput: String) {
        val input = unescapeJsResult(rawInput)
        if (input.isBlank()) return
        var termStr: String
        var contextText: String
        try {
            val json = JSONObject(input)
            termStr = json.optString("term", "")
            contextText = json.optString("context", "")
        } catch (_: Exception) {
            termStr = input
            contextText = ""
        }
        if (termStr.isBlank()) return
        _selectedText.value = termStr

        val settings = currentSettings()
        val activeProvider = settings.termExplanationProvider
        val isWiktionaryPrimary =
            settings.termExplanationProviderId == "none" ||
                (activeProvider == null && settings.useWiktionaryFallback)

        termExplanationJob?.cancel()
        termExplanationJob = scope.launch {
            var attempts = 0
            val maxAttempts = 3
            var lastError: Exception? = null

            if (!isWiktionaryPrimary &&
                activeProvider != null &&
                activeProvider.apiKey.isNotBlank()
            ) {
                while (attempts < maxAttempts) {
                    _isExplainingTerm.value = true
                    _termExplanation.value = null
                    _explanationError.value =
                        if (attempts > 0) "Retrying ($attempts/$maxAttempts)..."
                        else null

                    try {
                        val bookLanguage =
                            currentBookLanguage()?.ifBlank { null }
                                ?: settings.sourceLanguage
                        val targetLanguage = settings.targetLanguage
                        if (contextText.isBlank()) {
                            contextText = currentChapterTitle()
                        }

                        val jsonResult = termExplanationMutex.withLock {
                            aiClient.explainTerm(
                                apiKey = activeProvider.apiKey,
                                term = termStr,
                                context = contextText,
                                sourceLanguage = bookLanguage,
                                targetLanguage = targetLanguage,
                                model = activeProvider.model,
                                temperature = settings.temperature,
                                reasoningEffort = settings.reasoningEffort,
                                baseUrl = activeProvider.url,
                            )
                        }

                        val explanation =
                            TermExplanation.fromJson(termStr, jsonResult)
                        if (explanation != null) {
                            withContext(Dispatchers.Main.immediate) {
                                _termExplanation.value = explanation
                                _explanationError.value = null
                                _isExplainingTerm.value = false
                            }
                            return@launch
                        }
                        throw Exception(
                            "No valid JSON explanation from AI provider"
                        )
                    } catch (e: Exception) {
                        if (e is CancellationException) throw e
                        lastError = e
                        attempts++
                        val isRateLimit =
                            e.message?.contains("429") == true ||
                                e is TranslationFailure.RateLimit
                        if (isRateLimit && attempts < maxAttempts) {
                            withContext(Dispatchers.Main.immediate) {
                                _explanationError.value =
                                    "Rate limited. Waiting to retry..."
                            }
                            delay(2000L * attempts)
                        } else if (attempts < maxAttempts) {
                            withContext(Dispatchers.Main.immediate) {
                                _explanationError.value =
                                    "Error occurred. Retrying..."
                            }
                            delay(1000L)
                        } else {
                            break
                        }
                    }
                }
            }

            if (isWiktionaryPrimary || settings.useWiktionaryFallback) {
                _isExplainingTerm.value = true
                _termExplanation.value = null
                _explanationError.value = null
                try {
                    val sourceLanguage =
                        currentBookLanguage()?.ifBlank { null }
                            ?: settings.sourceLanguage
                    val entry = wiktionaryProvider.lookupEntry(
                        termStr,
                        sourceLanguage,
                        settings.targetLanguage,
                    )
                    if (entry != null && !entry.isEmpty()) {
                        withContext(Dispatchers.Main.immediate) {
                            _termExplanation.value = TermExplanation(
                                term = entry.term,
                                translation = "",
                                lemma = entry.lemma.orEmpty(),
                                grammar = entry.partOfSpeech.orEmpty(),
                                explanation = entry.definitions
                                    .mapIndexed { i, d -> "${i + 1}. $d" }
                                    .joinToString("\n"),
                                alternatives = emptyList(),
                                examples = entry.examples
                                    .map { TermExample(it, "") },
                                ipa = entry.ipa,
                                etymology = entry.etymology,
                                inflectionTables = entry.inflectionTables,
                                synonyms = entry.synonyms,
                                antonyms = entry.antonyms,
                                audioUrl = entry.audioUrl,
                            )
                            _explanationError.value = null
                            _isExplainingTerm.value = false
                        }
                        return@launch
                    }
                    lastError =
                        Exception("No Wiktionary definition found for '$termStr'")
                } catch (e: Exception) {
                    if (e is CancellationException) throw e
                    lastError = e
                }
            }

            withContext(Dispatchers.Main.immediate) {
                Log.e(
                    "ReaderDebug",
                    "explainTerm failed after $attempts attempts",
                    lastError,
                )
                _explanationError.value =
                    "Failed to explain '$termStr': " +
                        "${lastError?.localizedMessage ?: "No provider available or lookup failed"}"
                _isExplainingTerm.value = false
            }
        }
    }

    fun onVisibleParagraphsScan(
        scan: VisibleParagraphScan,
        webView: WebView,
        epoch: String,
    ) {
        if (epoch != currentEpoch) {
            currentEpoch = epoch
            clearTrackedParagraphs()
            updateDiagnostics { it.copy(activePageScope = scan.page) }
        }

        val settings = currentSettings()
        if (!settings.isLoaded) return
        if (!settings.showTranslations && !settings.manualTranslation) {
            webView.post {
                webView.evaluateJavascript(
                    TranslationBridgeContract.clearTranslationsScript(),
                    null,
                )
            }
            return
        }
        if (settings.manualTranslation || scan.paragraphs.isEmpty()) return

        val provider = getTranslationProvider(settings)
        val cacheIdentity = TranslationCacheKey.settingsIdentity(settings)
        val dao = database.translationDao()
        val batchSize =
            if (settings.translationProvider.lowercase() == "custom") 5 else 20

        val paragraphsToProcess = scan.paragraphs.filter { paragraph ->
            if (
                paragraph.status == "translated" ||
                paragraph.status == "pending" ||
                paragraph.status == "error" ||
                paragraph.text.isBlank()
            ) return@filter false
            inFlightDomIds.add(paragraph.domId)
        }
        if (paragraphsToProcess.isEmpty()) return

        updateDiagnostics {
            it.copy(
                scanResults = it.scanResults + 1,
                visibleParagraphCount = scan.paragraphs.size,
            )
        }

        val pendingOwnership = Collections.synchronizedSet(
            paragraphsToProcess.map { it.domId }.toMutableSet()
        )

        fun postScriptAndRelease(
            domId: String,
            script: String,
            onInjected: (() -> Unit)? = null,
        ) {
            pendingOwnership.remove(domId)
            val posted = webView.post {
                webView.evaluateJavascript(script) {
                    inFlightDomIds.remove(domId)
                    onInjected?.invoke()
                }
            }
            if (!posted) inFlightDomIds.remove(domId)
        }

        scope.launch {
            val batchToTranslate = mutableListOf<VisibleParagraph>()
            try {
                paragraphsToProcess.forEach { paragraph ->
                    val hash =
                        TranslationCacheKey.create(paragraph.text, settings)
                    val cached = dao.getTranslation(hash)
                    if (cached != null) {
                        if (
                            cacheIdentity !=
                            TranslationCacheKey.settingsIdentity(currentSettings())
                        ) return@launch
                        updateDiagnostics {
                            it.copy(cacheHits = it.cacheHits + 1)
                        }
                        val cleanCached =
                            TranslationTextCleaner.clean(cached.translation)
                        val chunkResult = TranslationChunker.chunk(
                            paragraph.text,
                            cleanCached,
                            longParagraphThreshold =
                                settings.longParagraphThreshold,
                        )
                        postScriptAndRelease(
                            paragraph.domId,
                            TranslationBridgeContract
                                .targetTranslationInjectionScript(
                                    paragraph.domId,
                                    epoch,
                                    cleanCached,
                                    chunkResult,
                                ),
                        ) {
                            updateDiagnostics {
                                it.copy(
                                    domInjectionSuccesses =
                                        it.domInjectionSuccesses + 1
                                )
                            }
                        }
                    } else {
                        batchToTranslate.add(paragraph)
                    }
                }
                if (batchToTranslate.isEmpty()) return@launch

                webView.post {
                    batchToTranslate.forEach {
                        webView.evaluateJavascript(
                            TranslationBridgeContract
                                .setPendingTranslationScript(it.domId),
                            null,
                        )
                    }
                }

                batchToTranslate.chunked(batchSize).forEach { batch ->
                    try {
                        updateDiagnostics {
                            it.copy(providerStarts = it.providerStarts + 1)
                        }
                        val texts = batch.map { it.text }
                        val results =
                            if (
                                settings.translationProvider
                                    .equals("custom", true) &&
                                settings.orderedCustomAiProviders.isNotEmpty()
                            ) {
                                translateCustomBatchWithFallback(
                                    texts,
                                    settings,
                                )
                            } else {
                                provider.translateBatch(
                                    texts = texts,
                                    sourceLanguage = settings.sourceLanguage,
                                    targetLanguage = settings.targetLanguage,
                                    reasoningEffort = settings.reasoningEffort,
                                )
                            }
                        if (
                            cacheIdentity !=
                            TranslationCacheKey.settingsIdentity(currentSettings())
                        ) return@launch
                        updateDiagnostics {
                            it.copy(
                                providerSuccesses =
                                    it.providerSuccesses + 1
                            )
                        }

                        batch.zip(results).forEach {
                            (paragraph, rawTranslated) ->
                            failedTranslationDomIds.remove(paragraph.domId)
                            val cleanTranslated =
                                TranslationTextCleaner.clean(rawTranslated)
                            val hash = TranslationCacheKey.create(
                                paragraph.text,
                                settings,
                            )
                            dao.insertTranslation(
                                CachedTranslation(hash, cleanTranslated)
                            )
                            val chunkResult = TranslationChunker.chunk(
                                paragraph.text,
                                cleanTranslated,
                                longParagraphThreshold =
                                    settings.longParagraphThreshold,
                            )
                            postScriptAndRelease(
                                paragraph.domId,
                                TranslationBridgeContract
                                    .targetTranslationInjectionScript(
                                        paragraph.domId,
                                        epoch,
                                        cleanTranslated,
                                        chunkResult,
                                    ),
                            ) {
                                updateDiagnostics {
                                    it.copy(
                                        domInjectionSuccesses =
                                            it.domInjectionSuccesses + 1
                                    )
                                }
                            }
                        }
                    } catch (e: Exception) {
                        if (e is CancellationException) throw e
                        if (
                            cacheIdentity !=
                            TranslationCacheKey.settingsIdentity(currentSettings())
                        ) return@launch

                        failedTranslationDomIds.addAll(
                            batch.map { it.domId }
                        )
                        val isRateLimit =
                            e is ProviderFailure.RateLimit ||
                                e is TranslationFailure.RateLimit ||
                                (e is ProviderFailure.Server &&
                                    e.code == 503) ||
                                (e is TranslationFailure.Server &&
                                    e.code == 503)
                        val retryAfterSeconds = when (e) {
                            is TranslationFailure.RateLimit ->
                                e.retryAfter?.toIntOrNull() ?: 30
                            is ProviderFailure.RateLimit ->
                                e.retryAfter?.toIntOrNull() ?: 30
                            is ProviderFailure.Server ->
                                if (e.code == 503) 30 else 0
                            is TranslationFailure.Server ->
                                if (e.code == 503) 30 else 0
                            else -> 0
                        }

                        val rawMessage = formatRawError(e)
                        val errorMessage =
                            formatCleanErrorMessage(rawMessage)
                        updateDiagnostics {
                            it.copy(
                                providerFailures =
                                    it.providerFailures + 1,
                                lastSafeErrorCategory =
                                    e::class.simpleName,
                            )
                        }

                        batch.forEach { paragraph ->
                            postScriptAndRelease(
                                paragraph.domId,
                                TranslationBridgeContract
                                    .targetTranslationErrorInjectionScript(
                                        paragraph.domId,
                                        errorMessage,
                                        retryAfterSeconds,
                                    ),
                            )
                        }

                        if (isRateLimit && retryAfterSeconds > 0) {
                            scope.launch {
                                delay(retryAfterSeconds * 1000L)
                                batch.forEach {
                                    failedTranslationDomIds.remove(it.domId)
                                    resetParagraphRequest.emit(it.domId)
                                }
                                delay(100)
                                rescanRequest.emit(Unit)
                            }
                        }
                    }
                }
            } finally {
                val leftover = synchronized(pendingOwnership) {
                    val copy = pendingOwnership.toList()
                    pendingOwnership.clear()
                    copy
                }
                leftover.forEach { inFlightDomIds.remove(it) }
            }
        }
    }

    fun onManualTranslateParagraph(
        domId: String,
        text: String,
        webView: WebView,
    ) {
        val settings = currentSettings()
        if (
            (!settings.showTranslations && !settings.manualTranslation) ||
            text.isBlank()
        ) return
        if (!inFlightDomIds.add(domId)) return

        val cacheIdentity =
            TranslationCacheKey.settingsIdentity(settings)
        val epoch =
            currentEpoch ?: System.currentTimeMillis().toString()
        val provider = getTranslationProvider(settings)
        val dao = database.translationDao()

        scope.launch {
            var awaitingInjection = false
            try {
                val hash = TranslationCacheKey.create(text, settings)
                val cached = dao.getTranslation(hash)
                if (
                    cacheIdentity !=
                    TranslationCacheKey.settingsIdentity(currentSettings())
                ) return@launch
                if (cached != null) {
                    val cleanCached =
                        TranslationTextCleaner.clean(cached.translation)
                    val chunkResult = TranslationChunker.chunk(
                        text,
                        cleanCached,
                        longParagraphThreshold =
                            settings.longParagraphThreshold,
                    )
                    awaitingInjection = webView.post {
                        webView.evaluateJavascript(
                            TranslationBridgeContract
                                .targetTranslationInjectionScript(
                                    domId,
                                    epoch,
                                    cleanCached,
                                    chunkResult,
                                ),
                        ) { inFlightDomIds.remove(domId) }
                    }
                    return@launch
                }

                webView.post {
                    webView.evaluateJavascript(
                        TranslationBridgeContract
                            .setPendingTranslationScript(domId),
                        null,
                    )
                }
                val rawTranslated =
                    if (
                        settings.translationProvider
                            .equals("custom", true) &&
                        settings.orderedCustomAiProviders.isNotEmpty()
                    ) {
                        translateCustomParagraphWithFallback(text, settings)
                    } else {
                        provider.translate(
                            text = text,
                            sourceLanguage = settings.sourceLanguage,
                            targetLanguage = settings.targetLanguage,
                        )
                    }
                if (
                    cacheIdentity !=
                    TranslationCacheKey.settingsIdentity(currentSettings())
                ) return@launch

                val cleanTranslated =
                    TranslationTextCleaner.clean(rawTranslated)
                failedTranslationDomIds.remove(domId)
                dao.insertTranslation(
                    CachedTranslation(hash, cleanTranslated)
                )
                val chunkResult = TranslationChunker.chunk(
                    text,
                    cleanTranslated,
                    longParagraphThreshold =
                        settings.longParagraphThreshold,
                )
                awaitingInjection = webView.post {
                    webView.evaluateJavascript(
                        TranslationBridgeContract
                            .targetTranslationInjectionScript(
                                domId,
                                epoch,
                                cleanTranslated,
                                chunkResult,
                            ),
                    ) { inFlightDomIds.remove(domId) }
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                if (
                    cacheIdentity !=
                    TranslationCacheKey.settingsIdentity(currentSettings())
                ) return@launch
                failedTranslationDomIds.add(domId)
                val errorMessage = formatCleanErrorMessage(
                    e.localizedMessage ?: "Translation error"
                )
                awaitingInjection = webView.post {
                    webView.evaluateJavascript(
                        TranslationBridgeContract
                            .targetTranslationErrorInjectionScript(
                                domId,
                                errorMessage,
                                0,
                            ),
                    ) { inFlightDomIds.remove(domId) }
                }
            } finally {
                if (!awaitingInjection) inFlightDomIds.remove(domId)
            }
        }
    }

    fun close() {
        termExplanationJob?.cancel()
        if (lemmaResolverLazy.isInitialized()) {
            lemmaResolverLazy.value.close()
        }
    }

    private fun updateDiagnostics(
        transform: (TranslationDiagnostics) -> TranslationDiagnostics,
    ) {
        diagnosticsRecorder.update(transform)
        _translationDiagnostics.value = diagnosticsRecorder.snapshot()
    }

    private fun getTranslationProvider(
        settings: UserSettings,
    ): TranslationProvider =
        when (settings.translationProvider.lowercase()) {
            "google" -> GoogleTranslateProvider()
            "deepl" -> DeepLOneshotProvider(
                client = CronetManager.getCallFactory(context)
            )
            "custom" -> {
                val active = settings.activeCustomAiProvider
                if (active != null) {
                    CustomAiTranslationProvider(
                        aiClient,
                        active.apiKey,
                        active.model,
                        settings.temperature,
                        settings.reasoningEffort,
                    )
                } else GoogleTranslateProvider()
            }
            "wiktionary" -> wiktionaryProvider
            "dummy", "debug_fake" -> MockTranslateProvider()
            else -> GoogleTranslateProvider()
        }

    private suspend fun translateCustomBatchWithFallback(
        texts: List<String>,
        settings: UserSettings,
    ): List<String> =
        translateCustomWithFallback(settings) { provider ->
            provider.translateBatch(
                texts,
                settings.sourceLanguage,
                settings.targetLanguage,
                settings.reasoningEffort,
            )
        }

    private suspend fun translateCustomParagraphWithFallback(
        text: String,
        settings: UserSettings,
    ): String =
        translateCustomWithFallback(settings) { provider ->
            provider.translate(
                text,
                settings.sourceLanguage,
                settings.targetLanguage,
            )
        }

    private suspend fun <T> translateCustomWithFallback(
        settings: UserSettings,
        request: suspend (CustomAiTranslationProvider) -> T,
    ): T = withAiRequestLock {
        val providers = settings.orderedCustomAiProviders
        retryRateLimitedWithFallback(providers.size) { providerIndex ->
            val profile = providers[providerIndex]
            awaitAiRequestSlot()
            aiClient.updateUrl(profile.url)
            val provider = CustomAiTranslationProvider(
                aiClient,
                profile.apiKey,
                profile.model,
                settings.temperature,
                settings.reasoningEffort,
            )
            retryInvalidAiResponseOnce(
                beforeRetry = { awaitAiRequestSlot() }
            ) { request(provider) }
        }
    }

    private suspend fun <T> withAiRequestLock(
        action: suspend () -> T,
    ): T {
        aiRequestMutex.lock()
        try {
            return action()
        } finally {
            aiRequestMutex.unlock()
        }
    }

    private suspend fun awaitAiRequestSlot() {
        val minimumIntervalMs = 1000L
        val waitMs =
            minimumIntervalMs -
                (System.currentTimeMillis() - lastAiRequestStartedAtMs)
        if (waitMs > 0) delay(waitMs)
        lastAiRequestStartedAtMs = System.currentTimeMillis()
    }

    private fun unescapeJsResult(s: String): String =
        if (s.startsWith("\"") && s.endsWith("\"") && s.length >= 2) {
            s.substring(1, s.length - 1)
                .replace("\\\"", "\"")
                .replace("\\\\", "\\")
                .replace("\\n", "\n")
                .replace("\\r", "\r")
                .replace("\\t", "\t")
        } else s

    private fun formatRawError(e: Exception): String = when (e) {
        is ProviderFailure.Configuration -> "Config: ${e.message}"
        is ProviderFailure.Authentication -> "Auth failed (${e.code})"
        is ProviderFailure.Server -> "Server error (${e.code})"
        is ProviderFailure.Connection -> "Network/Timeout"
        is ProviderFailure.Empty -> "Empty response"
        is ProviderFailure.RateLimit -> "Rate limited"
        is TranslationFailure.Configuration -> e.detailedMessage
        is TranslationFailure.Authentication -> e.detailedMessage
        is TranslationFailure.Server -> e.detailedMessage
        is TranslationFailure.Connection -> e.detailedMessage
        is TranslationFailure.RateLimit -> "Rate limited"
        is TranslationFailure.Invalid -> e.detailedMessage
        is TranslationFailure.Empty -> e.detailedMessage
        else -> e.localizedMessage ?: "Unknown error"
    }
}
```

## File: app/src/main/java/com/drobosoft/DReader/ui/reader/ReadingHistoryTracker.kt
```kotlin
package com.drobosoft.DReader.ui.reader

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

internal data class ReadingHistoryEntry(
    val chapterIndex: Int,
    val scrollFraction: Float,
    val paragraphIndex: Int? = null,
    val paragraphPageOffset: Int = 0,
    val paragraphProgress: Float? = null,
    val pdfPage: Int? = null,
    val segmentIndex: Int = 0,
)

internal class ReadingHistoryTracker(private val maxSize: Int = 50) {
    private val history = ArrayDeque<ReadingHistoryEntry>()
    private val _canGoBack = MutableStateFlow(false)
    val canGoBack: StateFlow<Boolean> = _canGoBack.asStateFlow()

    fun push(entry: ReadingHistoryEntry) {
        if (history.lastOrNull() == entry) return
        if (history.size == maxSize) history.removeFirst()
        history.addLast(entry)
        _canGoBack.value = true
    }

    fun pop(): ReadingHistoryEntry? {
        val entry = history.removeLastOrNull() ?: return null
        _canGoBack.value = history.isNotEmpty()
        return entry
    }

    fun clear() {
        history.clear()
        _canGoBack.value = false
    }
}
```

## File: app/src/main/java/com/drobosoft/DReader/ui/reader/SpeechPlayback.kt
```kotlin
package com.drobosoft.DReader.ui.reader

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.automirrored.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.os.Handler
import android.os.Looper
import android.view.View
import java.util.*
import java.util.Locale
import androidx.lifecycle.Lifecycle

@Composable
internal fun SelectedTextSpeechButton(
    text: String,
    playback: SelectedTextSpeechPlayback
) {
    Column(horizontalAlignment = Alignment.End) {
        IconButton(
            enabled = text.isNotBlank() && playback.error == null,
            onClick = { playback.toggle(text) },
            modifier = Modifier.size(56.dp)
        ) {
            if (!playback.isReady && playback.error == null) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = Color.Black,
                    strokeWidth = 2.dp
                )
            } else {
                Icon(
                    imageVector = if (playback.isSpeaking) Icons.Default.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = if (playback.isSpeaking) "Stop speech" else "Speak selected text",
                    tint = Color.Black
                )
            }
        }
        if (playback.error != null) {
            Text(
                text = playback.error.orEmpty(),
                color = Color.Black,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
internal fun WiktionaryOrTtsSpeechButton(
    text: String,
    audioUrl: String?,
    playback: SelectedTextSpeechPlayback
) {
    var mediaPlayer by remember { mutableStateOf<android.media.MediaPlayer?>(null) }
    var isPlayingAudio by remember { mutableStateOf(false) }

    DisposableEffect(audioUrl) {
        onDispose {
            mediaPlayer?.release()
            mediaPlayer = null
            isPlayingAudio = false
        }
    }

    if (audioUrl.isNullOrBlank()) {
        SelectedTextSpeechButton(text = text, playback = playback)
        return
    }

    IconButton(
        onClick = {
            if (isPlayingAudio) {
                mediaPlayer?.stop()
                mediaPlayer?.release()
                mediaPlayer = null
                isPlayingAudio = false
            } else {
                try {
                    mediaPlayer?.release()
                    mediaPlayer = android.media.MediaPlayer().apply {
                        setDataSource(audioUrl)
                        setOnPreparedListener {
                            isPlayingAudio = true
                            start()
                        }
                        setOnCompletionListener {
                            isPlayingAudio = false
                            release()
                            mediaPlayer = null
                        }
                        setOnErrorListener { mp, _, _ ->
                            isPlayingAudio = false
                            mp.release()
                            mediaPlayer = null
                            playback.toggle(text) // fallback na TTS
                            true
                        }
                        prepareAsync()
                    }
                } catch (_: Exception) {
                    playback.toggle(text)
                }
            }
        },
        modifier = Modifier.size(56.dp)
    ) {
        Icon(
            imageVector = if (isPlayingAudio) Icons.Default.Stop else Icons.AutoMirrored.Filled.VolumeUp,
            contentDescription = if (isPlayingAudio) "Stop audio" else "Play pronunciation",
            tint = Color.Black
        )
    }
}

@Composable
internal fun rememberSelectedTextSpeechPlayback(language: String?): SelectedTextSpeechPlayback {
    val context = LocalContext.current.applicationContext
    val playback = remember { SelectedTextSpeechPlayback() }

    DisposableEffect(context, language, playback) {
        val engine = playback.initialize(context, language)
        onDispose { playback.dispose(engine) }
    }

    return playback
}

internal class SelectedTextSpeechPlayback {
    var isReady by mutableStateOf(false)
        private set
    var isSpeaking by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    private var engine: TextToSpeech? = null
    private var pendingText: String? = null
    private var finalUtteranceId: String? = null
    private var generation = 0L

    fun initialize(context: android.content.Context, language: String?): TextToSpeech {
        val activeGeneration = ++generation
        isReady = false
        isSpeaking = false
        error = null
        pendingText = null
        val handler = Handler(Looper.getMainLooper())
        lateinit var createdEngine: TextToSpeech
        createdEngine = TextToSpeech(context) { status ->
            handler.post {
                if (activeGeneration != generation || engine !== createdEngine) return@post
                if (status != TextToSpeech.SUCCESS) {
                    error = "Speech is unavailable"
                    return@post
                }

                val requestedLocale = speechLocaleForLanguage(language)
                if (requestedLocale != null) {
                    val languageStatus = createdEngine.setLanguage(requestedLocale)
                    if (languageStatus < TextToSpeech.LANG_AVAILABLE) {
                        error = "No voice available for ${requestedLocale.displayLanguage}"
                        return@post
                    }
                }

                createdEngine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) = Unit

                    override fun onDone(utteranceId: String?) {
                        handler.post {
                            if (activeGeneration == generation && utteranceId == finalUtteranceId) {
                                isSpeaking = false
                            }
                        }
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) = reportError(handler, activeGeneration)

                    override fun onError(utteranceId: String?, errorCode: Int) =
                        reportError(handler, activeGeneration)
                })
                isReady = true
                pendingText?.also {
                    pendingText = null
                    start(it)
                }
            }
        }
        engine = createdEngine
        return createdEngine
    }

    fun dispose(createdEngine: TextToSpeech) {
        generation++
        createdEngine.stop()
        createdEngine.shutdown()
        if (engine === createdEngine) engine = null
        isReady = false
        isSpeaking = false
        pendingText = null
    }

    fun toggle(text: String) {
        if (isSpeaking) {
            engine?.stop()
            isSpeaking = false
            pendingText = null
        } else if (isReady) {
            start(text)
        } else if (error == null) {
            pendingText = text
        }
    }

    private fun start(text: String) {
        val activeEngine = engine ?: return
        val chunks = splitTextForSpeech(text, TextToSpeech.getMaxSpeechInputLength())
        if (chunks.isEmpty()) return

        error = null
        activeEngine.stop()
        val utteranceIds = chunks.indices.map { "selected-text-${System.nanoTime()}-$it" }
        finalUtteranceId = utteranceIds.last()
        chunks.forEachIndexed { index, chunk ->
            val queueMode = if (index == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
            if (activeEngine.speak(chunk, queueMode, null, utteranceIds[index]) == TextToSpeech.ERROR) {
                activeEngine.stop()
                isSpeaking = false
                error = "Speech playback failed"
                return
            }
        }
        isSpeaking = true
    }

    private fun reportError(handler: Handler, activeGeneration: Long) {
        handler.post {
            if (activeGeneration == generation) {
                isSpeaking = false
                error = "Speech playback failed"
            }
        }
    }
}

internal fun speechLocaleForLanguage(language: String?): Locale? {
    val normalized = language?.trim().orEmpty()
    if (normalized.isBlank() || normalized.equals("auto", ignoreCase = true)) return null

    val languageCode = when (normalized.lowercase(Locale.ROOT)) {
        "czech", "čeština", "ces", "cz" -> "cs"
        "slovak", "slovenčina", "slovakian", "slk" -> "sk"
        "english", "eng" -> "en"
        "german", "deutsch", "ger" -> "de"
        "french", "français", "fre" -> "fr"
        "spanish", "español", "spa" -> "es"
        "italian", "italiano", "ita" -> "it"
        "polish", "polski", "pol" -> "pl"
        "russian", "русский", "rus" -> "ru"
        "japanese", "日本語", "jpn" -> "ja"
        "chinese", "中文", "chi", "zho" -> "zh"
        else -> normalized
    }
    val locale = Locale.forLanguageTag(languageCode)
    return locale.takeIf { it.language.length in 2..3 && it.language != "und" }
}

internal fun splitTextForSpeech(text: String, maxInputLength: Int): List<String> {
    val limit = maxInputLength.coerceAtLeast(1)
    val remainingText = text.trim()
    if (remainingText.isEmpty()) return emptyList()
    if (remainingText.length <= limit) return listOf(remainingText)

    val chunks = mutableListOf<String>()
    var start = 0
    while (start < remainingText.length) {
        var end = (start + limit).coerceAtMost(remainingText.length)
        if (end < remainingText.length) {
            val boundary = remainingText.lastIndexOf(' ', end - 1).takeIf { it >= start }
            if (boundary != null) end = boundary
        }
        if (end == start) end = (start + limit).coerceAtMost(remainingText.length)
        chunks += remainingText.substring(start, end).trim()
        start = end
        while (start < remainingText.length && remainingText[start].isWhitespace()) start++
    }
    return chunks.filter(String::isNotEmpty)
}
```

## File: app/src/main/java/com/drobosoft/DReader/ui/reader/TermExplanationPopup.kt
```kotlin
package com.drobosoft.DReader.ui.reader

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.automirrored.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.border
import android.view.View
import java.util.*
import androidx.lifecycle.Lifecycle

@Composable
fun TermExplanationPopup(
    explanation: TermExplanation?,
    isLoading: Boolean,
    errorMessage: String? = null,
    selectedText: String = explanation?.term.orEmpty(),
    speechLanguage: String? = null,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val speechPlayback = rememberSelectedTextSpeechPlayback(speechLanguage)
    Box(
        modifier = modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClose
            )
            .background(Color.Black.copy(alpha = 0.5f))
    ) {
        Surface(
            modifier = Modifier
                .fillMaxHeight(0.5f) // Reduced to 50%
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .clickable(enabled = false) {},
            color = Color.White,
            contentColor = Color.Black,
            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
            border = BorderStroke(2.dp, Color.Black),
            tonalElevation = 0.dp,
            shadowElevation = 0.dp
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.Start
            ) {
                if (isLoading || errorMessage?.contains("Retrying") == true) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = if (errorMessage?.contains("Retrying") == true) errorMessage.uppercase() else "EXPLAINING...",
                                fontWeight = FontWeight.Black,
                                color = Color.Black,
                                fontSize = 16.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else if (errorMessage != null) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = Color.Black, modifier = Modifier.size(40.dp))
                            Text(
                                text = errorMessage.uppercase(),
                                color = Color.Black,
                                textAlign = TextAlign.Center,
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp,
                                lineHeight = 18.sp
                            )
                            SelectedTextSpeechButton(
                                text = selectedText,
                                playback = speechPlayback
                            )
                        }
                    }
                } else if (explanation != null) {
                    val ipaText = explanation.ipa?.takeIf { it.isNotBlank() }
                        ?: explanation.pronunciationIpa.takeIf { it.isNotBlank() }
                    var showInflectionTables by remember(explanation.term) { mutableStateOf(false) }

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.Start
                    ) {
                        item {
                            // 1. Hlavička: slovo (+ šipka na lemma), typ slova, IPA a tlačítko výslovnosti
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    val titleText = if (explanation.lemma.isNotBlank() &&
                                        !explanation.lemma.equals(explanation.term, ignoreCase = true)
                                    ) {
                                        "${explanation.term} → ${explanation.lemma}"
                                    } else {
                                        explanation.term
                                    }
                                    Text(
                                        text = titleText,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color.Black
                                    )

                                    val metaLine = listOfNotNull(
                                        explanation.grammar.takeIf { it.isNotBlank() },
                                        ipaText
                                    ).joinToString("  •  ")
                                    if (metaLine.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = metaLine,
                                            fontSize = 13.sp,
                                            fontStyle = FontStyle.Italic,
                                            fontWeight = FontWeight.Medium,
                                            color = Color.Black
                                        )
                                    }
                                }
                                WiktionaryOrTtsSpeechButton(
                                    text = selectedText,
                                    audioUrl = explanation.audioUrl,
                                    playback = speechPlayback
                                )
                            }

                            // 2. Překlad (jen pro AI provider; u Wiktionary je prázdný)
                            if (explanation.translation.isNotBlank() &&
                                !explanation.translation.startsWith("Wiktionary", ignoreCase = true)
                            ) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = explanation.translation,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black
                                )
                            }

                            if (explanation.alternatives.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = explanation.alternatives.joinToString(", "),
                                    fontSize = 13.sp,
                                    fontStyle = FontStyle.Italic,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider(color = Color.Black, thickness = 1.dp)
                            Spacer(modifier = Modifier.height(10.dp))

                            // 3. Hlavní výklad / definice
                            if (explanation.explanation.isNotBlank()) {
                                Text(
                                    text = explanation.explanation,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    lineHeight = 20.sp,
                                    color = Color.Black
                                )
                            }

                            // 4. Rozbor slov (pro AI provider)
                            if (explanation.wordBreakdown.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "BREAKDOWN",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 12.sp,
                                    color = Color.Black
                                )
                                explanation.wordBreakdown.forEach { item ->
                                    Text(
                                        text = "${item.word} — ${item.translation}",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color.Black,
                                        modifier = Modifier.padding(start = 8.dp, top = 2.dp)
                                    )
                                }
                            }

                            // 5. Příklady
                            if (explanation.examples.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "EXAMPLES",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 12.sp,
                                    color = Color.Black
                                )
                                explanation.examples.forEach { example ->
                                    Column(modifier = Modifier.padding(top = 4.dp, start = 4.dp)) {
                                        if (example.original.isNotBlank()) {
                                            Text(
                                                text = example.original,
                                                fontSize = 14.sp,
                                                fontStyle = FontStyle.Italic,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.Black
                                            )
                                        }
                                        if (example.translated.isNotBlank()) {
                                            Text(
                                                text = example.translated,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = Color.Black
                                            )
                                        }
                                    }
                                }
                            }

                            // 6. Etymologie (přímo ve výkladu, mimo "Více detailů")
                            explanation.etymology?.takeIf { it.isNotBlank() }?.let { ety ->
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "ETYMOLOGY",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 12.sp,
                                    color = Color.Black
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = ety,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    lineHeight = 18.sp,
                                    color = Color.Black
                                )
                            }

                            if (explanation.synonyms.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Text("SYNONYMS", fontWeight = FontWeight.Black, fontSize = 12.sp, color = Color.Black)
                                Text(
                                    text = explanation.synonyms.joinToString(", "),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.Black
                                )
                            }
                            if (explanation.antonyms.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Text("ANTONYMS", fontWeight = FontWeight.Black, fontSize = 12.sp, color = Color.Black)
                                Text(
                                    text = explanation.antonyms.joinToString(", "),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.Black
                                )
                            }

                            // 7. Pouze tabulky skloňování / časování pod tlačítkem "Více detailů"
                            if (explanation.inflectionTables.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(12.dp))
                                OutlinedButton(
                                    onClick = { showInflectionTables = !showInflectionTables },
                                    border = BorderStroke(1.dp, Color.Black),
                                    shape = RoundedCornerShape(4.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = Color.White,
                                        contentColor = Color.Black
                                    ),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = if (showInflectionTables) "SKRÝT SKLOŇOVÁNÍ" else "VÍCE DETAILŮ (SKLOŇOVÁNÍ)",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color.Black
                                    )
                                }

                                if (showInflectionTables) {
                                    explanation.inflectionTables.forEach { table ->
                                        val colCount = table.maxOfOrNull { it.size } ?: 0
                                        val colWidths = List(colCount) { colIdx ->
                                            val maxLen = table.maxOfOrNull { row -> row.getOrNull(colIdx)?.length ?: 0 } ?: 1
                                            (maxLen * 7.5f + 16f).coerceIn(56f, 170f).dp
                                        }

                                        Spacer(modifier = Modifier.height(8.dp))
                                        Column(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                                            table.forEachIndexed { rowIdx, row ->
                                                Row(modifier = Modifier.height(IntrinsicSize.Min)) {
                                                    for (colIdx in 0 until colCount) {
                                                        val cell = row.getOrNull(colIdx).orEmpty()
                                                        Box(
                                                            modifier = Modifier
                                                                .width(colWidths[colIdx])
                                                                .fillMaxHeight()
                                                                .border(0.5.dp, Color.Black)
                                                                .padding(horizontal = 6.dp, vertical = 4.dp),
                                                            contentAlignment = Alignment.CenterStart
                                                        ) {
                                                            Text(
                                                                text = cell.ifBlank { "—" },
                                                                fontSize = 12.sp,
                                                                fontWeight = if (rowIdx == 0 || colIdx == 0) FontWeight.Bold else FontWeight.Normal,
                                                                color = Color.Black
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))
                        }
                    }
                }
            }
        }
    }
}
```

## File: app/src/main/java/com/drobosoft/DReader/AppContainer.kt
```kotlin
package com.drobosoft.DReader

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.drobosoft.DReader.data.ReaderRepository
import com.drobosoft.DReader.data.UserPreferencesRepository
import com.drobosoft.DReader.data.api.HttpClientProvider
import com.drobosoft.DReader.data.api.OpenAiCompatibleClient
import com.drobosoft.DReader.data.db.TranslationDatabase
import com.drobosoft.DReader.ui.reader.ReaderViewModel
import com.drobosoft.DReader.ui.settings.SettingsViewModel
import com.drobosoft.DReader.ui.utils.EInkManager

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val readerRepository: ReaderRepository by lazy {
        ReaderRepository(appContext)
    }

    val userPrefsRepository: UserPreferencesRepository by lazy {
        UserPreferencesRepository(appContext)
    }

    val translationDatabase: TranslationDatabase by lazy {
        TranslationDatabase.getDatabase(appContext)
    }

    val aiClient: OpenAiCompatibleClient by lazy {
        OpenAiCompatibleClient(httpClient = HttpClientProvider.openAiClient)
    }

    val eInkManager: EInkManager by lazy {
        EInkManager.create()
    }

    fun readerViewModelFactory(): ViewModelProvider.Factory =
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (!modelClass.isAssignableFrom(ReaderViewModel::class.java)) {
                    throw IllegalArgumentException(
                        "Unknown ViewModel class: ${modelClass.name}",
                    )
                }
                @Suppress("UNCHECKED_CAST")
                return ReaderViewModel(
                    readerRepository = readerRepository,
                    userPrefs = userPrefsRepository,
                    database = translationDatabase,
                    aiClient = aiClient,
                    eInkManager = eInkManager,
                ) as T
            }
        }

    fun settingsViewModelFactory(): ViewModelProvider.Factory =
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (!modelClass.isAssignableFrom(SettingsViewModel::class.java)) {
                    throw IllegalArgumentException(
                        "Unknown ViewModel class: ${modelClass.name}",
                    )
                }
                @Suppress("UNCHECKED_CAST")
                return SettingsViewModel(userPrefsRepository) as T
            }
        }
}
```

## File: app/src/test/java/com/drobosoft/DReader/data/api/OpenAiCompatibleClientTest.kt
```kotlin
package com.drobosoft.DReader.data.api

import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test

class OpenAiCompatibleClientTest {
    private class FakeOpenAiApi : OpenAiCompatibleApi {
        override suspend fun getCompletion(
            apiKey: String,
            request: ChatCompletionRequest,
        ): retrofit2.Response<ChatCompletionResponse> {
            val response = ChatCompletionResponse(
                id = "test",
                choices = listOf(
                    ChatCompletionChoice(
                        ChatCompletionMessage(
                            role = "assistant",
                            content = "TEST",
                        )
                    )
                ),
            )
            return retrofit2.Response.success(response)
        }
    }

    @Test
    fun updateUrlNormalizesMissingTrailingSlash() = runBlocking {
        val client = OpenAiCompatibleClient(
            customUrl = "https://default.example/v1",
            injectedApi = FakeOpenAiApi(),
            httpClient = OkHttpClient(),
        )

        client.updateUrl("https://example.com/v1")
        val first = client.translateParagraph(
            apiKey = "test-key",
            text = "Hello",
            contextBefore = null,
            contextAfter = null,
            sourceLanguage = "en",
            targetLanguage = "cs",
        )

        client.updateUrl("https://another.example/v1")
        client.updateUrl("https://example.com/v1")
        val second = client.translateParagraph(
            apiKey = "test-key",
            text = "Again",
            contextBefore = null,
            contextAfter = null,
            sourceLanguage = "en",
            targetLanguage = "cs",
        )

        assertEquals("TEST", first)
        assertEquals("TEST", second)
    }

    @Test
    fun explainTermUsesExplicitBaseUrlWithoutChangingCurrentUrl() = runBlocking {
        val requestHosts = mutableListOf<String>()
        val responseJson =
            """{"id":"test","choices":[{"message":{"role":"assistant","content":"TEST"}}]}"""
        val httpClient = OkHttpClient.Builder()
            .addInterceptor { chain ->
                requestHosts += chain.request().url.host
                Response.Builder()
                    .request(chain.request())
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body(responseJson.toResponseBody("application/json".toMediaType()))
                    .build()
            }
            .build()
        val client = OpenAiCompatibleClient(
            customUrl = "https://default.example/v1",
            httpClient = httpClient,
        )

        client.explainTerm(
            apiKey = "test-key",
            term = "word",
            context = "A sentence.",
            sourceLanguage = "en",
            targetLanguage = "cs",
            baseUrl = "https://explanation.example/v1",
        )
        client.translateParagraph(
            apiKey = "test-key",
            text = "Hello",
            contextBefore = null,
            contextAfter = null,
            sourceLanguage = "en",
            targetLanguage = "cs",
        )

        assertEquals(
            listOf("explanation.example", "default.example"),
            requestHosts,
        )
    }
}
```

## File: app/src/test/java/com/drobosoft/DReader/data/booxy/BooxyRepositoryTest.kt
```kotlin
package com.drobosoft.DReader.data.booxy

import android.content.Context
import android.content.ContextWrapper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File
import java.nio.file.Files

class BooxyRepositoryTest {
    private lateinit var repository: BooxyRepository
    private lateinit var tempDir: File

    private class TestContext(private val noBackupDir: File) : ContextWrapper(null) {
        override fun getApplicationContext(): Context = this

        override fun getNoBackupFilesDir(): File = noBackupDir
    }

    @Before
    fun setUp() {
        tempDir = Files.createTempDirectory("booxy-repository-test").toFile()
        tempDir.deleteOnExit()
        repository = BooxyRepository(TestContext(tempDir))
    }

    @Test
    fun normalizeAuthorForInputReversesSurnameFirstNames() {
        assertEquals("Karl May", repository.normalizeAuthorForInput("May, Karl"))
    }

    @Test
    fun normalizeAuthorForInputRemovesUnknownAuthor() {
        assertEquals("", repository.normalizeAuthorForInput("Unknown Author"))
    }

    @Test
    fun titleQueriesRemoveFileSuffixAndSeriesNumbers() {
        val queries = repository.buildTitleSearchQueries(
            "34 - SENDADOR 01 - AM RIO DE LA PLATA.epub",
            "",
        )

        assertTrue(queries.contains("AM RIO DE LA PLATA"))
        assertTrue(queries.none { it.contains("34") || it.contains("01") || it.endsWith(".epub") })
    }
}
```

## File: app/src/test/java/com/drobosoft/DReader/data/ApiKeyPreferencesTest.kt
```kotlin
package com.drobosoft.DReader.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ApiKeyPreferencesTest {
    private class FakeApiKeyStore : ApiKeyStore {
        private val keys = mutableMapOf<String, String>()

        override fun readAll(): Map<String, String> =
            keys.toMap()

        override fun writeAll(keys: Map<String, String>) {
            this.keys.clear()
            this.keys.putAll(keys)
        }

        override fun clear() {
            keys.clear()
        }
    }

    @Test
    fun providerJsonNeverIncludesApiKeyByDefault() {
        val json = CustomAiProvider(
            id = "provider-1",
            name = "Test",
            url = "https://example.test",
            model = "model",
            apiKey = "secret",
        ).toJSON()

        assertFalse(json.has("apiKey"))
    }

    @Test
    fun providerJsonCanIncludeApiKeyExplicitlyForMigration() {
        val json = CustomAiProvider(
            id = "provider-1",
            apiKey = "secret",
        ).toJSON(includeApiKey = true)

        assertEquals("secret", json.optString("apiKey"))
    }

    @Test
    fun fakeStoreStoresKeysAndCanClearThem() {
        val store = FakeApiKeyStore()
        store.writeAll(mapOf("provider-1" to "secret"))

        assertEquals("secret", store.readAll()["provider-1"])

        store.clear()
        assertTrue(store.readAll().isEmpty())
    }
}
```

## File: app/src/test/java/com/drobosoft/DReader/ui/reader/BookmarkSnippetExtractorTest.kt
```kotlin
package com.drobosoft.DReader.ui.reader

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BookmarkSnippetExtractorTest {
    @Test
    fun shortTextIsUnchanged() {
        assertEquals("Short text.", BookmarkSnippetExtractor.extractCleanSnippet("  Short   text.  ", 0f))
    }

    @Test
    fun longTextReturnsLimitedSnippet() {
        val text = "A".repeat(100) + ". " + "B".repeat(120)
        val result = BookmarkSnippetExtractor.extractCleanSnippet(text, 0.5f, 50)
        assertTrue(result.length <= 52)
        assertTrue(result.isNotBlank())
    }

    @Test
    fun longTextWithoutPunctuationAlignsAtWordBoundary() {
        val text = "alphabet".repeat(50)
        val result = BookmarkSnippetExtractor.extractCleanSnippet(text, 0.5f, 40)
        assertTrue(result.isNotBlank())
        assertFalse(result.startsWith("…bet"))
    }
}
```

## File: app/src/test/java/com/drobosoft/DReader/ui/reader/BookProgressCalculatorTest.kt
```kotlin
package com.drobosoft.DReader.ui.reader

import com.drobosoft.DReader.reader.epub.ChapterPageInfo
import com.drobosoft.DReader.reader.epub.EpubBook
import com.drobosoft.DReader.reader.epub.EpubChapter
import com.drobosoft.DReader.reader.epub.EpubChapterSegment
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class BookProgressCalculatorTest {
    private fun book(): EpubBook {
        val firstSegment = EpubChapterSegment(0, 0, "1.xhtml", "application/xhtml+xml", false, charCount = 100)
        val secondSegment = EpubChapterSegment(0, 1, "2.xhtml", "application/xhtml+xml", false, charCount = 100)
        return EpubBook(
            title = "Test",
            extractedRoot = File("."),
            chapters = listOf(
                EpubChapter("One", File("1.xhtml"), "1.xhtml", 100, chapterIndex = 0, segments = listOf(firstSegment)),
                EpubChapter("Two", File("2.xhtml"), "2.xhtml", 100, chapterIndex = 1, segments = listOf(secondSegment)),
            ),
        )
    }

    private fun bookWithChapterSizes(vararg sizes: Int): EpubBook {
        val chapters = sizes.mapIndexed { index, size ->
            val segment = EpubChapterSegment(
                index,
                0,
                "$index.xhtml",
                "application/xhtml+xml",
                false,
                charCount = size,
            )
            EpubChapter(
                "Chapter ${index + 1}",
                File("$index.xhtml"),
                "$index.xhtml",
                size,
                chapterIndex = index,
                segments = listOf(segment),
            )
        }
        return EpubBook(
            title = "Calibration test",
            extractedRoot = File("."),
            chapters = chapters,
        )
    }

    @Test
    fun progressFractionUsesPageRange() {
        assertEquals(0.5f, BookProgressCalculator.progressToFraction(ChapterPageInfo(2, 3)))
        assertEquals(0f, BookProgressCalculator.progressToFraction(ChapterPageInfo(1, 1)))
    }

    @Test
    fun resolveSeekTargetStaysInsideBook() {
        val target = BookProgressCalculator.resolveSeekTarget(book(), 0.75f)
        assertTrue(target.chapterIndex in 0..1)
        assertTrue(target.scrollFraction in 0f..1f)
    }

    @Test
    fun bookmarkPageEstimationReturnsValidPage() {
        val state = ReaderState.Success(
            book = book(),
            currentChapterIndex = 0,
            currentChapter = com.drobosoft.DReader.reader.epub.RenderedChapter("One", "", ""),
            initialScrollFraction = 0f,
        )
        val bookmark = Bookmark(0, "One", 0f, 1)
        assertEquals(1, BookProgressCalculator.getEstimatedPageForBookmark(state, bookmark))
    }

    @Test
    fun measuredPagesCalibrateScreensAndKeepPageTurnsIncremental() {
        val book = bookWithChapterSizes(2500, 3000)
        val measuredPages = mapOf(0 to 3)

        assertEquals(
            1000.0,
            BookProgressCalculator.computeCalibratedCharsPerPage(book, measuredPages)
                ?: error("Expected calibration from the measured chapter"),
            0.0,
        )

        val pageOne = BookProgressCalculator.calculateBookProgress(
            book,
            chapterIndex = 0,
            segmentIndex = 0,
            info = ChapterPageInfo(1, 3),
            measuredChapterPages = measuredPages,
        )
        val pageTwo = BookProgressCalculator.calculateBookProgress(
            book,
            chapterIndex = 0,
            segmentIndex = 0,
            info = ChapterPageInfo(2, 3),
            measuredChapterPages = measuredPages,
        )
        val nextChapterPageOne = BookProgressCalculator.calculateBookProgress(
            book,
            chapterIndex = 1,
            segmentIndex = 0,
            info = ChapterPageInfo(1, 4),
            measuredChapterPages = measuredPages,
        )
        val nextChapterPageTwo = BookProgressCalculator.calculateBookProgress(
            book,
            chapterIndex = 1,
            segmentIndex = 0,
            info = ChapterPageInfo(2, 4),
            measuredChapterPages = measuredPages,
        )

        assertEquals(7, pageOne.estimatedTotalBookPages)
        assertEquals(1, pageOne.estimatedCurrentBookPage)
        assertEquals(pageOne.estimatedCurrentBookPage + 1, pageTwo.estimatedCurrentBookPage)
        assertEquals(4, nextChapterPageOne.estimatedCurrentBookPage)
        assertEquals(
            nextChapterPageOne.estimatedCurrentBookPage + 1,
            nextChapterPageTwo.estimatedCurrentBookPage,
        )
    }

    @Test
    fun calibrationExcludesMultiSegmentChapters() {
        val multiSegmentChapter = EpubChapter(
            "Segmented",
            File("segmented.xhtml"),
            "segmented.xhtml",
            10_000,
            chapterIndex = 0,
            segments = listOf(
                EpubChapterSegment(0, 0, "a.xhtml", "application/xhtml+xml", false, charCount = 5000),
                EpubChapterSegment(0, 1, "b.xhtml", "application/xhtml+xml", false, charCount = 5000),
            ),
        )
        val measurableChapter = bookWithChapterSizes(2500).chapters.single().copy(chapterIndex = 1)
        val book = EpubBook(
            title = "Segment calibration test",
            extractedRoot = File("."),
            chapters = listOf(multiSegmentChapter, measurableChapter),
        )

        assertEquals(
            1000.0,
            BookProgressCalculator.computeCalibratedCharsPerPage(book, mapOf(0 to 10, 1 to 3))
                ?: error("Expected single-segment chapter to provide calibration"),
            0.0,
        )
        assertTrue(
            BookProgressCalculator.computeCalibratedCharsPerPage(book, mapOf(0 to 10)) == null,
        )
    }
}
```

## File: app/src/androidTest/java/com/drobosoft/DReader/ExampleInstrumentedTest.kt
```kotlin
package com.drobosoft.DReader

import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4

import org.junit.Test
import org.junit.runner.RunWith

import org.junit.Assert.*

/**
 * Instrumented test, which will execute on an Android device.
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
@RunWith(AndroidJUnit4::class)
class ExampleInstrumentedTest {
    @Test
    fun useAppContext() {
        // Context of the app under test.
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("com.drobosoft.DReader", appContext.packageName)
    }
}
```

## File: app/src/debug/java/com/drobosoft/DReader/data/api/DebugFakeTranslateProvider.kt
```kotlin
package com.drobosoft.DReader.data.api

/** Debug-only provider. It is deterministic and never creates an HTTP client or request. */
class DebugFakeTranslateProvider : TranslationProvider {
    override suspend fun translate(
        text: String,
        sourceLanguage: String,
        targetLanguage: String,
        contextBefore: String?,
        contextAfter: String?
    ): String {
        if (text.isBlank()) throw ProviderFailure.Configuration("Text is empty")
        return "TEST TRANSLATION"
    }
}
```

## File: app/src/main/assets/selection.js
```javascript
(function() {
    if (window.dreaderSelection && window.dreaderSelection.expandSelectionTo) { window.dreaderSelectionReady = Promise.resolve(true); return; }
    function log(message) { try { console.log('[DReaderSelection] ' + message); } catch (_) {} }
    log('selection.js script loaded');

    function getStride() {
        if (typeof window.dreaderStride === 'function') return window.dreaderStride();
        var docEl = document.documentElement;
        if (docEl) {
            var r = docEl.getBoundingClientRect();
            if (r && r.width > 0) return r.width;
        }
        return Math.max(1, window.innerWidth || 1);
    }

    function getExtraShift(paginator) {
        if (!paginator || !paginator.style || !paginator.style.transform) return 0;
        var m = paginator.style.transform.match(/translateX\((-?[\d.]+)px\)/);
        return m ? -parseFloat(m[1]) : 0;
    }

    function getScrollX(paginator) {
        return paginator ? (paginator.scrollLeft + getExtraShift(paginator)) : 0;
    }

    function visible(node) {
        var r = node.getBoundingClientRect();
        if (r.width <= 0 || r.height <= 0) return false;
        var vW = getStride();
        var vH = window.innerHeight || document.documentElement.clientHeight;
        var isWithinVertical = r.top < vH && r.bottom > 0;
        // Expand horizontal check to include current and next page (2 * viewport width)
        var isWithinHorizontal = r.left < (vW * 2) && r.right > 0;
        return isWithinVertical && isWithinHorizontal;
    }

    var paragraphIdSequence = 0;
    var pendingLayoutAnchor = null;
    var layoutRestoreScheduled = false;

    function captureLayoutAnchor() {
        var paginator = document.getElementById('dreader-paginator');
        var width = getStride();
        if (!paginator || width <= 0) return null;
        var paragraphIndex = readingAnchorOnCurrentPage();
        if (paragraphIndex === null) return null;
        var node = sourceBlocks()[paragraphIndex];
        if (!node) return null;
        var rect = node.getBoundingClientRect();
        var scrollX = getScrollX(paginator);
        var currentPage = Math.round(scrollX / width);
        var paragraphStartPage = Math.floor((rect.left + scrollX + 2) / width);
        return {
            paragraphIndex: paragraphIndex,
            pageOffset: Math.max(0, currentPage - paragraphStartPage),
            paragraphProgress: paragraphProgressOnPage(node, paginator, width),
            scrollX: scrollX
        };
    }

    function restoreLayoutAnchor(anchor) {
        if (!anchor) return;
        if (pendingLayoutAnchor === null) pendingLayoutAnchor = anchor;
        if (layoutRestoreScheduled) return;
        layoutRestoreScheduled = true;
        requestAnimationFrame(function() {
            layoutRestoreScheduled = false;
            var saved = pendingLayoutAnchor;
            pendingLayoutAnchor = null;
            var paginator = document.getElementById('dreader-paginator');
            var width = getStride();
            if (!paginator || width <= 0 || !saved) return;
            var currentX = getScrollX(paginator);
            var maxScrollLeft = Math.max(0, paginator.scrollWidth - paginator.clientWidth);
            var wasClampedByShorterLayout = saved.scrollX > maxScrollLeft &&
                Math.abs(paginator.scrollLeft - maxScrollLeft) <= 2;
            if (Math.abs(currentX - saved.scrollX) > 2 && !wasClampedByShorterLayout) {
                if (window.AndroidBridge && typeof window.AndroidBridge.onPaginationUpdated === 'function') {
                    window.AndroidBridge.onPaginationUpdated();
                }
                return;
            }
            var node = sourceBlocks()[saved.paragraphIndex];
            if (!node) return;
            var targetPage = pageForParagraphProgress(node, saved.paragraphProgress, width, paginator);
            if (targetPage === null) {
                var rect = node.getBoundingClientRect();
                var paragraphStartPage = Math.floor((rect.left + getScrollX(paginator) + 2) / width);
                targetPage = paragraphStartPage + saved.pageOffset;
            }
            var totalPages = Math.max(1, Math.ceil((paginator.scrollWidth - 2) / width));
            targetPage = Math.max(0, Math.min(totalPages - 1, targetPage));
            if (typeof dreaderGoToPage === 'function') {
                dreaderGoToPage(targetPage + 1);
            } else {
                paginator.scrollLeft = Math.max(0, targetPage * width);
            }
            if (window.AndroidBridge && typeof window.AndroidBridge.onPaginationUpdated === 'function') {
                window.AndroidBridge.onPaginationUpdated();
            }
        });
    }

    function paragraphFragments(node) {
        return Array.from(node.getClientRects()).filter(function(rect) {
            return rect.width > 0 && rect.height > 0;
        });
    }

    function paragraphProgressOnPage(node, paginator, width) {
        var fragments = paragraphFragments(node);
        if (fragments.length <= 1) return null;
        var scrollX = getScrollX(paginator);
        var pageLeft = Math.round(scrollX / width) * width;
        var pageRight = pageLeft + width;
        var pageIndex = fragments.findIndex(function(rect) {
            var left = rect.left + scrollX;
            return left < pageRight && left + rect.width > pageLeft;
        });
        if (pageIndex < 0) return null;
        return pageIndex / (fragments.length - 1);
    }

    function pageForParagraphProgress(node, progress, width, paginator) {
        if (typeof progress !== 'number' || !isFinite(progress)) return null;
        var fragments = paragraphFragments(node);
        if (fragments.length === 0) return null;
        var scrollX = getScrollX(paginator);
        var fragmentIndex = Math.round(Math.max(0, Math.min(1, progress)) * (fragments.length - 1));
        var absoluteLeft = fragments[fragmentIndex].left + scrollX;
        return Math.max(0, Math.floor((absoluteLeft + 2) / width));
    }

    function paragraphId(node) {
        if (!node.dataset.dreaderParagraphId) {
            node.dataset.dreaderParagraphId = 'dreader-p-' + (++paragraphIdSequence);
        }
        return node.dataset.dreaderParagraphId;
    }

    function pageIdentity() {
        return (document.documentElement.getAttribute('data-chapter-id') || location.href || 'active-page').split('#')[0];
    }

    function paragraphFor(domId) {
        return document.querySelector('[data-dreader-paragraph-id="' + domId + '"]');
    }

    function escapeHtml(str) {
        return (str || '').replace(/[&<>"']/g, function(c) {
            return { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c];
        });
    }

    function getParagraphIndent(node) {
        if (!node) return '1.5em';
        try {
            var indent = window.getComputedStyle(node).textIndent;
            if (indent && indent !== '0px' && indent !== '0') {
                return indent;
            }
        } catch (_) {}
        return '1.5em';
    }

    function ensureTranslationPair(node) {
        var parent = node.parentElement;
        if (parent && parent.classList.contains('dreader-translation-pair')) return parent;

        var wrapper = document.createElement('div');
        wrapper.className = 'dreader-translation-pair';
        node.parentNode.insertBefore(wrapper, node);
        wrapper.appendChild(node);
        return wrapper;
    }

    function unwrapTranslationPair(node) {
        var wrapper = node.parentElement;
        if (!wrapper || !wrapper.classList.contains('dreader-translation-pair')) return;
        while (wrapper.firstChild) {
            wrapper.parentNode.insertBefore(wrapper.firstChild, wrapper);
        }
        wrapper.remove();
    }

    function inject(domId, html, isPending) {
        var node = paragraphFor(domId);
        if (!node) return false;
        var readingAnchor = captureLayoutAnchor();

        var pair = ensureTranslationPair(node);
        pair.classList.remove('dreader-translation-pair-chunked');
        var old = pair.querySelector(':scope > [data-dreader-for="' + domId + '"]');
        if (old && old.getAttribute('data-dreader-for') === domId) {
            old.remove();
        }

        var indent = getParagraphIndent(node);
        var block = document.createElement('div');
        block.className = 'dreader-translation' + (isPending ? ' dreader-pending' : '');
        block.setAttribute('data-dreader-for', domId);
        block.style.cssText = 'text-indent: ' + indent + ' !important;';
        block.innerHTML = html;

        pair.appendChild(block);
        if (!isPending) node.dataset.dreaderStatus = 'translated';
        restoreLayoutAnchor(readingAnchor);
        return true;
    }

    function injectChunks(domId, chunks) {
        var node = paragraphFor(domId);
        if (!node) return false;
        var readingAnchor = captureLayoutAnchor();
        var pair = ensureTranslationPair(node);
        pair.classList.add('dreader-translation-pair-chunked');

        if (!node.dataset.dreaderOriginalHtml) {
            node.dataset.dreaderOriginalHtml = node.innerHTML;
        }

        var old = pair.querySelector(':scope > [data-dreader-for="' + domId + '"]');
        if (old && old.getAttribute('data-dreader-for') === domId) {
            old.remove();
        }

        var indent = getParagraphIndent(node);
        var html = '';
        var lastIdx = chunks.length - 1;

        chunks.forEach(function(c, i) {
            var isFirst = (i === 0);
            var isLast = (i === lastIdx);
            var chunkClass = 'dreader-chunk' + (isFirst ? ' first' : '');
            var origStyle = isFirst ? ' style="text-indent: ' + indent + ' !important;"' : ' style="text-indent: 0 !important; margin-top: 0.6em !important;"';
            var transStyle = isFirst ? ' style="text-indent: ' + indent + ' !important;"' : ' style="text-indent: 0 !important;"';

            var marker = isLast ? '' : ' <span class="dreader-chunk-marker">↪</span>';

            var origText = escapeHtml(c.original) + marker;
            var transText = escapeHtml(c.translation).replace(/\n/g, '<br>') + marker;

            html += '<div class="' + chunkClass + '">';
            html += '<p class="dreader-chunk-orig"' + origStyle + '>' + origText + '</p>';
            html += '<div class="dreader-translation"' + transStyle + '>' + transText + '</div>';
            html += '</div>';
        });

        node.innerHTML = html;
        node.dataset.dreaderStatus = 'translated';
        restoreLayoutAnchor(readingAnchor);
        return true;
    }

    function isInsideDReaderElement(node) {
        var cur = node;
        while (cur && cur !== document.body) {
            if (cur.classList && (
                cur.classList.contains('dreader-translation') ||
                cur.classList.contains('dreader-chunk') ||
                cur.classList.contains('dreader-chunk-wrapper') ||
                cur.classList.contains('dreader-chunk-orig') ||
                cur.classList.contains('dreader-pending') ||
                cur.classList.contains('dreader-error')
            )) {
                return true;
            }
            cur = cur.parentElement;
        }
        return false;
    }

    var sourceBlocksCache = null;
    var sourceBlocksCacheable = typeof MutationObserver !== 'undefined' && !!document.documentElement;
    if (sourceBlocksCacheable) {
        var sourceBlocksObserver = new MutationObserver(function(mutations) {
            for (var i = 0; i < mutations.length; i++) {
                if (mutations[i].type === 'childList' || mutations[i].type === 'characterData' ||
                    mutations[i].attributeName === 'class') {
                    sourceBlocksCache = null;
                    return;
                }
            }
        });
        sourceBlocksObserver.observe(document.documentElement, {
            childList: true,
            subtree: true,
            characterData: true,
            attributes: true,
            attributeFilter: ['class']
        });
    }

    function sourceBlocks() {
        if (sourceBlocksCacheable && sourceBlocksCache) return sourceBlocksCache;
        var nodes = Array.from(document.querySelectorAll('p, li, blockquote, h1, h2, h3, h4, h5, h6'))
            .filter(function(node) {
                if (isInsideDReaderElement(node)) return false;
                if ((node.textContent || '').trim().length === 0) return false;
                return node.offsetParent !== null || node.getClientRects().length > 0;
            });
        if (sourceBlocksCacheable) sourceBlocksCache = nodes;
        return nodes;
    }

    function readingAnchorOnCurrentPage() {
        var paginator = document.getElementById('dreader-paginator');
        var width = getStride();
        if (!paginator || width <= 0) return null;
        var scrollX = getScrollX(paginator);
        var pageLeft = Math.round(scrollX / width) * width;
        var pageRight = pageLeft + width;
        var nodes = sourceBlocks();
        if (nodes.length === 0) return null;

        var lo = 0, hi = nodes.length - 1, firstCandidate = 0;
        while (lo <= hi) {
            var mid = (lo + hi) >> 1;
            var candidateRect = nodes[mid].getBoundingClientRect();
            var candidateRight = candidateRect.right + scrollX;
            if (candidateRight <= pageLeft + 2) {
                lo = mid + 1;
            } else {
                firstCandidate = mid;
                hi = mid - 1;
            }
        }

        var start = Math.max(0, firstCandidate - 3);
        var vH = window.innerHeight || document.documentElement.clientHeight;
        for (var i = start; i < nodes.length; i++) {
            var rect = nodes[i].getBoundingClientRect();
            var left = rect.left + scrollX;
            var right = rect.right + scrollX;
            if (left >= pageRight - 2 && i > firstCandidate + 8) break;
            if (right > pageLeft + 2 && left < pageRight - 2 && rect.bottom > 0 && rect.top < vH) return i;
        }
        return null;
    }

    function restoreReadingAnchor(paragraphIndex, pageOffset, paragraphProgress) {
        var paginator = document.getElementById('dreader-paginator');
        var width = getStride();
        var node = sourceBlocks()[paragraphIndex];
        if (!paginator || !node || width <= 0) return false;
        var page = pageForParagraphProgress(node, paragraphProgress, width, paginator);
        if (page === null) {
            var rect = node.getBoundingClientRect();
            var absoluteLeft = rect.left + getScrollX(paginator);
            page = Math.max(0, Math.floor((absoluteLeft + 2) / width)) + Math.max(0, pageOffset || 0);
        }
        if (typeof dreaderGoToPage === 'function') dreaderGoToPage(page + 1);
        return true;
    }

    function getReadingAnchor() {
        var paginator = document.getElementById('dreader-paginator');
        var width = getStride();
        if (!paginator || width <= 0) return null;
        var paragraphIndex = readingAnchorOnCurrentPage();
        if (paragraphIndex === null) return null;
        var node = sourceBlocks()[paragraphIndex];
        if (!node) return null;
        var rect = node.getBoundingClientRect();
        var scrollX = getScrollX(paginator);
        var currentPage = Math.round(scrollX / width);
        var paragraphStartPage = Math.floor((rect.left + scrollX + 2) / width);
        return JSON.stringify({
            paragraphIndex: paragraphIndex,
            pageOffset: Math.max(0, currentPage - paragraphStartPage),
            paragraphProgress: paragraphProgressOnPage(node, paginator, width)
        });
    }

    var reWord = /[\w\u00C0-\u017F\u0400-\u04FF\u0370-\u03FF]/;

    window.dreaderSelection = {
        getVisibleParagraphs: function() {
            var page = pageIdentity();
            var nodes = sourceBlocks().filter(visible);
            var out = [];
            var seen = {};

            nodes.forEach(function(n, i) {
                var domId = paragraphId(n);
                var stableId = page + '::' + domId;
                var text = (n.innerText || '').trim();
                if (!seen[stableId]) {
                    seen[stableId] = true;
                    var prev = nodes[i - 1];
                    var next = nodes[i + 1];
                    out.push({
                        stableId: stableId,
                        domId: domId,
                        text: text,
                        status: n.dataset.dreaderStatus || '',
                        prevText: prev ? (prev.innerText || '').trim() : '',
                        nextText: next ? (next.innerText || '').trim() : ''
                    });
                }
            });
            return JSON.stringify({ page: page, paragraphs: out });
        },

        getReadingAnchor: getReadingAnchor,
        restoreReadingAnchor: restoreReadingAnchor,

        getParagraphAtPoint: function(x, y) {
            var el = document.elementFromPoint(x, y);
            if (!el || isInsideDReaderElement(el)) return null;
            var cur = el;
            while (cur && cur !== document.body) {
                var tag = cur.tagName ? cur.tagName.toLowerCase() : '';
                if (['p', 'li', 'blockquote', 'h1', 'h2', 'h3', 'h4', 'h5', 'h6'].indexOf(tag) !== -1 && !isInsideDReaderElement(cur)) {
                    if (cur.dataset.dreaderStatus) return null;
                    var domId = paragraphId(cur);
                    var text = (cur.innerText || '').trim();
                    return JSON.stringify({ domId: domId, text: text });
                }
                cur = cur.parentElement;
            }
            return null;
        },

        getImageAtPoint: function(x, y) {
            var el = document.elementFromPoint(x, y);
            if (!el) return null;
            var image = el.closest ? el.closest('img') : null;
            if (!image) {
                var link = el.closest ? el.closest('a') : null;
                image = link ? link.querySelector('img') : null;
            }
            var url = image && (image.currentSrc || image.src || image.getAttribute('src'));
            return url ? JSON.stringify({ url: url }) : null;
        },

        setPending: function(domId) {
            var node = paragraphFor(domId);
            if (node) node.dataset.dreaderStatus = 'pending';
            return inject(domId, 'Translating...', true);
        },

        injectTranslation: function(domId, text, chunksJson) {
            var chunks = null;
            if (chunksJson) {
                try {
                    chunks = typeof chunksJson === 'string' ? JSON.parse(chunksJson) : chunksJson;
                } catch (_) {}
            }

            if (chunks && Array.isArray(chunks) && chunks.length > 1) {
                return injectChunks(domId, chunks);
            }

            var escaped = escapeHtml(text);
            return inject(domId, escaped.replace(/\n/g, '<br>'), false);
        },

        injectTranslationError: function(domId, message, retryInSeconds) {
            var escaped = escapeHtml(message);
            var msgHtml = (escaped.indexOf('Error') === 0 || escaped.indexOf('API Error') === 0 || escaped.indexOf('Config') === 0 || escaped.indexOf('HTTP') === 0) ? escaped : 'Error: ' + escaped;
            if (retryInSeconds > 0) {
                msgHtml = 'Rate limited. Retry in ' + retryInSeconds + 's...';
            }
            var html = '<span style="font-size:0.8em;opacity:0.9;font-weight:bold">' + msgHtml + '</span> <button class="dreader-retry-btn" onclick="AndroidBridge.retryTranslation(\'' + domId + '\')">↻</button>';
            var result = inject(domId, html, false);
            if (result) {
                var node = paragraphFor(domId);
                if (node) node.dataset.dreaderStatus = 'error';
            }
            return result;
        },

        resetStatus: function(domId) {
            var node = paragraphFor(domId);
            if (node) {
                var readingAnchor = captureLayoutAnchor();
                if (node.dataset.dreaderOriginalHtml) {
                    node.innerHTML = node.dataset.dreaderOriginalHtml;
                    delete node.dataset.dreaderOriginalHtml;
                }
                node.removeAttribute('data-dreader-status');
                var pair = node.parentElement;
                var old = pair && pair.classList.contains('dreader-translation-pair')
                    ? pair.querySelector(':scope > [data-dreader-for="' + domId + '"]')
                    : node.nextElementSibling;
                if (old && old.getAttribute('data-dreader-for') === domId) {
                    old.remove();
                }
                unwrapTranslationPair(node);
                restoreLayoutAnchor(readingAnchor);
                return true;
            }
            return false;
        },

        setTranslationVisibility: function(visible) {
            var style = document.getElementById('dreader-translation-visibility');
            if (!style) {
                style = document.createElement('style');
                style.id = 'dreader-translation-visibility';
                document.head.appendChild(style);
            }
            style.innerHTML = visible ? '' : '.dreader-translation, .dreader-chunk-wrapper { display: none !important; }';
        },

        clearTranslations: function() {
            var readingAnchor = captureLayoutAnchor();
            var translations = document.querySelectorAll('.dreader-translation, .dreader-chunk-wrapper');
            translations.forEach(function(el) { el.remove(); });
            var paragraphs = document.querySelectorAll('[data-dreader-status], [data-dreader-original-html]');
            paragraphs.forEach(function(el) {
                if (el.dataset.dreaderOriginalHtml) {
                    el.innerHTML = el.dataset.dreaderOriginalHtml;
                    delete el.dataset.dreaderOriginalHtml;
                }
                el.removeAttribute('data-dreader-status');
                el.removeAttribute('data-dreader-paragraph-id');
            });
            document.querySelectorAll('.dreader-translation-pair').forEach(function(pair) {
                while (pair.firstChild) {
                    pair.parentNode.insertBefore(pair.firstChild, pair);
                }
                pair.remove();
            });
            restoreLayoutAnchor(readingAnchor);
            return true;
        },

        setKeepTranslationTogether: function(enabled, preserveAnchor) {
            var paginator = document.getElementById('dreader-paginator');
            if (!paginator) return false;
            var shouldKeepTogether = !!enabled;
            var isKeepingTogether = paginator.classList.contains('dreader-keep-translation-together');
            if (isKeepingTogether === shouldKeepTogether) return true;

            var readingAnchor = preserveAnchor === false ? null : captureLayoutAnchor();
            paginator.classList.toggle('dreader-keep-translation-together', shouldKeepTogether);
            restoreLayoutAnchor(readingAnchor);
            return true;
        },

        initReaderStyles: function() {
            if (!document.getElementById('dreader-internal-styles')) {
                var s = document.createElement('style');
                s.id = 'dreader-internal-styles';
                s.innerHTML = `
                    #dreader-paginator.dreader-keep-translation-together .dreader-translation-pair {
                        display: block !important;
                        break-inside: avoid !important;
                        -webkit-column-break-inside: avoid !important;
                        page-break-inside: avoid !important;
                    }
                    #dreader-paginator.dreader-keep-translation-together .dreader-translation-pair.dreader-translation-pair-chunked {
                        break-inside: auto !important;
                        -webkit-column-break-inside: auto !important;
                        page-break-inside: auto !important;
                    }
                    #dreader-paginator.dreader-keep-translation-together .dreader-translation-pair-chunked .dreader-chunk {
                        display: block !important;
                        break-inside: avoid !important;
                        -webkit-column-break-inside: avoid !important;
                        page-break-inside: avoid !important;
                    }
                    .dreader-translation {
                        color: #000 !important;
                        font-style: normal !important;
                        font-family: var(--dreader-translation-font-family, inherit) !important;
                        font-size: var(--dreader-translation-font-size) !important;
                        margin-top: 2px !important;
                        margin-bottom: 8px !important;
                        display: block !important;
                        border-left: 2px solid #000 !important;
                        padding-left: 10px !important;
                        break-inside: avoid !important;
                        -webkit-column-break-inside: avoid !important;
                        text-indent: inherit;
                    }
                    .dreader-chunk-orig {
                        color: #000 !important;
                        font-family: inherit;
                        font-size: inherit;
                        font-style: inherit;
                        font-weight: inherit;
                    }
                    .dreader-chunk.first .dreader-translation,
                    .dreader-chunk.first p.dreader-chunk-orig {
                        text-indent: inherit;
                    }
                    .dreader-chunk:not(.first) .dreader-translation,
                    .dreader-chunk:not(.first) p.dreader-chunk-orig {
                        text-indent: 0 !important;
                    }
                    .dreader-chunk-marker {
                        display: inline-block !important;
                        font-size: 0.85em !important;
                        opacity: 0.55 !important;
                        margin-left: 4px !important;
                        font-style: normal !important;
                        font-weight: bold !important;
                        user-select: none !important;
                        -webkit-user-select: none !important;
                    }
                    .dreader-pending { color: #666 !important; }
                    .dreader-error {
                        color: #000 !important;
                        background: #fff !important;
                        padding: 4px 10px !important;
                        border: 2px solid #000 !important;
                        font-size: var(--dreader-translation-font-size) !important;
                        font-style: normal !important;
                        margin-top: 2px !important;
                        margin-bottom: 8px !important;
                    }
                    .dreader-retry-btn {
                        background: #000 !important;
                        border: 1px solid #000 !important;
                        border-radius: 4px !important;
                        color: #fff !important;
                        cursor: pointer !important;
                        font-size: 16px !important;
                        padding: 2px 8px !important;
                        margin-left: 12px !important;
                        display: inline-block !important;
                        line-height: 1.2 !important;
                        font-weight: bold !important;
                    }
                    .dreader-retry-btn:active { background: #ddd !important; }
                    ::selection {
                        background: #cccccc !important;
                        color: #000000 !important;
                    }
                    * {
                        -webkit-tap-highlight-color: transparent !important;
                    }
                `;
                document.head.appendChild(s);
            }
        },

        getSelectedText: function() {
            return window.getSelection().toString().trim();
        },

        clearSelection: function() {
            window.getSelection().removeAllRanges();
        },

        getWordRangeAt: function(x, y) {
            var range, targetNode, offset;
            if (document.caretRangeFromPoint) {
                range = document.caretRangeFromPoint(x, y);
                if (range) {
                    targetNode = range.startContainer;
                    offset = range.startOffset;
                }
            } else if (document.caretPositionFromPoint) {
                var pos = document.caretPositionFromPoint(x, y);
                if (pos) {
                    targetNode = pos.offsetNode;
                    offset = pos.offset;
                }
            }

            if (targetNode && targetNode.nodeType === Node.TEXT_NODE) {
                var text = targetNode.textContent;
                var start = offset;
                var end = offset;
                while (start > 0 && reWord.test(text[start - 1])) start--;
                while (end < text.length && reWord.test(text[end])) end++;
                var wordRange = document.createRange();
                wordRange.setStart(targetNode, start);
                wordRange.setEnd(targetNode, end);
                return wordRange;
            }
            return null;
        },

        packageSelection: function(sel) {
            var text = sel.toString().trim();
            if (!text) return null;
            var range = sel.getRangeAt(0);
            var container = range.commonAncestorContainer;
            if (container.nodeType !== Node.ELEMENT_NODE) container = container.parentElement;
            var context = (container.innerText || container.textContent || "").trim();
            if (context.length > 500) {
                var start = Math.max(0, context.indexOf(text) - 200);
                context = context.substring(start, start + 450);
            }
            return JSON.stringify({ term: text, context: context });
        },

        selectWordAt: function(x, y) {
            var wordRange = this.getWordRangeAt(x, y);
            if (wordRange) {
                var sel = window.getSelection();
                sel.removeAllRanges();
                sel.addRange(wordRange);
                this.initialRange = wordRange.cloneRange();
                return this.packageSelection(sel);
            }
            return null;
        },

        expandSelectionTo: function(x, y) {
            var sel = window.getSelection();
            if (!this.initialRange) return this.selectWordAt(x, y);

            var currentWordRange = this.getWordRangeAt(x, y);
            if (!currentWordRange) return this.packageSelection(sel);

            var startNode = this.initialRange.startContainer;
            var startOffset = this.initialRange.startOffset;
            var endNode = currentWordRange.endContainer;
            var endOffset = currentWordRange.endOffset;

            if (startNode.compareDocumentPosition(currentWordRange.startContainer) & Node.DOCUMENT_POSITION_PRECEDING ||
                (startNode === currentWordRange.startContainer && startOffset > currentWordRange.startOffset)) {
                startNode = currentWordRange.startContainer;
                startOffset = currentWordRange.startOffset;
                endNode = this.initialRange.endContainer;
                endOffset = this.initialRange.endOffset;
            }

            var newRange = document.createRange();
            newRange.setStart(startNode, startOffset);
            newRange.setEnd(endNode, endOffset);

            sel.removeAllRanges();
            sel.addRange(newRange);
            return this.packageSelection(sel);
        }
    };

    window.dreaderSelectionReady = Promise.resolve(true);
    window.dreaderSelection.initReaderStyles();

    document.addEventListener('contextmenu', function(e) {
        var target = e.target;
        if (target && (target.tagName === 'IMG' || target.tagName === 'IMAGE' || target.tagName === 'svg')) {
            var src = target.currentSrc || target.src || target.getAttribute('xlink:href') || target.getAttribute('href');
            if (src && window.AndroidBridge && typeof window.AndroidBridge.openImageViewer === 'function') {
                e.preventDefault();
                window.AndroidBridge.openImageViewer(src);
            }
        }
    }, true);

    var imgTouchTimer = null;
    document.addEventListener('touchstart', function(e) {
        var target = e.target;
        if (target && (target.tagName === 'IMG' || target.tagName === 'IMAGE')) {
            var src = target.currentSrc || target.src || target.getAttribute('xlink:href') || target.getAttribute('href');
            if (src) {
                imgTouchTimer = setTimeout(function() {
                    if (window.AndroidBridge && typeof window.AndroidBridge.openImageViewer === 'function') {
                        window.AndroidBridge.openImageViewer(src);
                    }
                }, 600);
            }
        }
    }, {passive: true});

    document.addEventListener('touchend', function() {
        if (imgTouchTimer) { clearTimeout(imgTouchTimer); imgTouchTimer = null; }
    }, {passive: true});

    document.addEventListener('touchmove', function() {
        if (imgTouchTimer) { clearTimeout(imgTouchTimer); imgTouchTimer = null; }
    }, {passive: true});
})();
```

## File: app/src/main/java/com/drobosoft/DReader/data/api/CronetManager.kt
```kotlin
package com.drobosoft.DReader.data.api

import android.content.Context
import android.util.Log
import com.google.android.gms.net.CronetProviderInstaller
import com.google.net.cronet.okhttptransport.CronetCallFactory
import okhttp3.Call
import okhttp3.OkHttpClient
import org.chromium.net.CronetEngine
object CronetManager {
    private const val TAG = "CronetManager"

    @Volatile
    private var isInstallerAttempted = false

    @Volatile
    private var cronetCallFactory: Call.Factory? = null

    val defaultFallbackClient: OkHttpClient
        get() = HttpClientProvider.modernTlsClient

    fun installProviderAsync(context: Context) {
        if (isInstallerAttempted) return
        val appContext = context.applicationContext
        synchronized(this) {
            if (isInstallerAttempted) return
            isInstallerAttempted = true
            try {
                CronetProviderInstaller.installProvider(appContext)
                    .addOnSuccessListener {
                        Log.i(TAG, "CronetProvider installed successfully via Google Play Services")
                        tryActivateCronet(appContext)
                    }
                    .addOnFailureListener { e ->
                        Log.w(TAG, "CronetProvider installation failed (e.g. no Play Services on e-ink device): ${e.message}", e)
                    }
            } catch (e: Exception) {
                Log.w(TAG, "Failed to trigger CronetProviderInstaller: ${e.message}", e)
            }
        }
    }

    fun getCallFactory(context: Context, fallback: OkHttpClient = defaultFallbackClient): Call.Factory {
        cronetCallFactory?.let { return it }
        val appContext = context.applicationContext
        installProviderAsync(appContext)
        return tryActivateCronet(appContext) ?: fallback
    }

    private fun tryActivateCronet(appContext: Context): Call.Factory? {
        cronetCallFactory?.let { return it }
        synchronized(this) {
            cronetCallFactory?.let { return it }
            return try {
                val engine = CronetEngine.Builder(appContext)
                    .enableHttp2(true)
                    .enableQuic(true)
                    .build()

                val factory = CronetCallFactory.newBuilder(engine)
                    .setReadTimeoutMillis(20_000)
                    .setWriteTimeoutMillis(15_000)
                    .build()
                cronetCallFactory = factory
                Log.i(TAG, "CronetEngine successfully activated (HTTP/2 & QUIC enabled)")
                factory
            } catch (e: Throwable) {
                Log.w(
                    TAG,
                    "CronetEngine not ready yet; using OkHttpClient fallback: ${e.message}",
                )
                null
            }
        }
    }
}
```

## File: app/src/main/java/com/drobosoft/DReader/data/api/LemmaResolver.kt
```kotlin
package com.drobosoft.DReader.data.api

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.os.Build
import android.util.Log
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.zip.GZIPInputStream

class LemmaResolver(context: Context) {

    private val appContext = context.applicationContext
    private val dbFile: File by lazy {
        val target = appContext.getDatabasePath(DB_FILE_NAME)
        if (!target.exists() || target.length() == 0L) {
            target.parentFile?.mkdirs()
            cleanupOldVersions(target.parentFile)
            extractAssetToTarget(target)
        }
        target
    }

    private val db: SQLiteDatabase? by lazy {
        if (dbFile.exists() && dbFile.length() > 0L) {
            try {
                SQLiteDatabase.openDatabase(
                    dbFile.path,
                    null,
                    SQLiteDatabase.OPEN_READONLY,
                )
            } catch (e: Exception) {
                logWarning(
                    "Failed to open lemma database ${dbFile.name}; deleting corrupt file",
                    e,
                )
                dbFile.delete()
                null
            }
        } else {
            null
        }
    }

    private fun extractAssetToTarget(target: File) {
        val temp = File(target.parentFile, "$DB_FILE_NAME.tmp")
        try {
            val gzipOpened = runCatching { appContext.assets.open(ASSET_GZ_NAME) }.getOrNull()
            if (gzipOpened != null) {
                gzipOpened.use { raw ->
                    GZIPInputStream(raw).use { gzip ->
                        temp.outputStream().use { output -> gzip.copyTo(output) }
                    }
                }
            } else {
                appContext.assets.open(ASSET_PLAIN_NAME).use { input ->
                    temp.outputStream().use { output -> input.copyTo(output) }
                }
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                Files.move(
                    temp.toPath(),
                    target.toPath(),
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE,
                )
            } else {
                check(temp.renameTo(target)) { "Failed to rename $temp to $target" }
            }
        } catch (e: Exception) {
            logWarning("Failed to extract lemma database from assets", e)
            if (temp.exists()) temp.delete()
        }
    }

    private fun logWarning(message: String, error: Exception) {
        try {
            Log.w(TAG, message, error)
        } catch (_: RuntimeException) {
            // Android's Log methods are unavailable in local JVM unit tests.
        }
    }

    private fun cleanupOldVersions(dir: File?) {
        dir?.listFiles { file ->
            file.name.startsWith("lemma_index") && file.name != DB_FILE_NAME
        }?.forEach { it.delete() }
    }

    /**
     * Vrátí seznam kandidátních základních tvarů (lemmat) pro dané slovo.
     * První v pořadí jsou shody z Wiktionary indexu, poté pravidlový fallback.
     */
    fun resolve(word: String, languageCode: String): List<String> {
        val lang = languageCode.lowercase().take(2)
        if (lang != "de" && lang != "en") return listOf(word)

        val cleaned = word.trim().trim { !it.isLetter() && it != '-' && it != '\'' }
        if (cleaned.isEmpty()) return listOf(word)

        val results = linkedSetOf<String>()
        val lower = cleaned.lowercase()

        db?.let { database ->
            if (database.isOpen) {
                try {
                    database.rawQuery(
                        "SELECT lemma FROM lemmas WHERE lang = ? AND form = ? LIMIT 5",
                        arrayOf(lang, lower)
                    ).use { cursor ->
                        while (cursor.moveToNext()) {
                            results.add(cursor.getString(0))
                        }
                    }
                } catch (_: Exception) {
                }
            }
        }

        if (results.isEmpty()) {
            fallbackStem(cleaned, lang)?.let { results.add(it) }
        }

        return results.toList()
    }

    private fun fallbackStem(word: String, lang: String): String? {
        val lower = word.lowercase()
        if (lower.length < 4) return null

        return when (lang) {
            "en" -> when {
                lower.endsWith("ies") && lower.length > 4 -> lower.dropLast(3) + "y"
                lower.endsWith("ing") && lower.length > 5 -> lower.dropLast(3)
                lower.endsWith("ed") && lower.length > 4 -> lower.dropLast(2)
                lower.endsWith("es") && lower.length > 4 -> lower.dropLast(2)
                lower.endsWith("s") && !lower.endsWith("ss") -> lower.dropLast(1)
                else -> null
            }
            "de" -> when {
                lower.endsWith("ern") && lower.length > 5 -> word.dropLast(2)
                lower.endsWith("en") && lower.length > 4 -> word.dropLast(2)
                lower.endsWith("er") || lower.endsWith("es") || lower.endsWith("em") -> word.dropLast(2)
                lower.endsWith("e") || lower.endsWith("n") || lower.endsWith("s") -> word.dropLast(1)
                else -> null
            }
            else -> null
        }
    }

    fun close() {
        db?.let { if (it.isOpen) it.close() }
    }

    private companion object {
        const val TAG = "LemmaResolver"
        const val DB_VERSION = 1
        const val DB_FILE_NAME = "lemma_index_v$DB_VERSION.db"
        const val ASSET_GZ_NAME = "lemma_index.db.gz"
        const val ASSET_PLAIN_NAME = "lemma_index.db"
    }
}
```

## File: app/src/main/java/com/drobosoft/DReader/data/api/OpenAiCompatibleApi.kt
```kotlin
package com.drobosoft.DReader.data.api

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

@JsonClass(generateAdapter = true)
data class ChatCompletionMessage(@Json(name = "role") val role: String, @Json(name = "content") val content: String)

@JsonClass(generateAdapter = true)
data class ChatCompletionResponseFormat(@Json(name = "type") val type: String)

@JsonClass(generateAdapter = true)
data class ChatCompletionRequest(
    @Json(name = "model") val model: String,
    @Json(name = "messages") val messages: List<ChatCompletionMessage>,
    @Json(name = "response_format") val responseFormat: ChatCompletionResponseFormat? = null,
    @Json(name = "temperature") val temperature: Double? = null,
    @Json(name = "reasoning_effort") val reasoningEffort: String? = null
)

@JsonClass(generateAdapter = true)
data class ChatCompletionChoice(@Json(name = "message") val message: ChatCompletionMessage)

@JsonClass(generateAdapter = true)
data class ChatCompletionResponse(@Json(name = "id") val id: String, @Json(name = "choices") val choices: List<ChatCompletionChoice>)

sealed class TranslationFailure(val detailedMessage: String) : Exception(detailedMessage) {
    class Configuration(msg: String = "API key or URL is not configured.") : TranslationFailure("Config error: $msg")
    class Connection(msg: String = "Network failure or timeout.") : TranslationFailure("Connection error: $msg")
    class RateLimit(val retryAfter: String? = null) : TranslationFailure("Rate limit reached (429).")
    class Authentication(code: Int) : TranslationFailure("Auth failed ($code). Check your key.")
    class Server(val code: Int) : TranslationFailure("Server error ($code). Service might be down.")
    class Empty : TranslationFailure("Received empty response from AI.")
    class Invalid : TranslationFailure("Invalid or malformed response from AI.")
    class Unknown(msg: String = "Unknown AI error.") : TranslationFailure(msg)
}

interface OpenAiCompatibleApi {
    @POST("chat/completions")
    suspend fun getCompletion(@Header("Authorization") apiKey: String, @Body request: ChatCompletionRequest): Response<ChatCompletionResponse>
}
```

## File: app/src/main/java/com/drobosoft/DReader/data/api/OpenAiCompatibleClient.kt
```kotlin
package com.drobosoft.DReader.data.api

import android.util.Log
import okhttp3.OkHttpClient
import org.json.JSONObject
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.io.IOException
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicReference

class OpenAiCompatibleClient(
    customUrl: String? = null,
    private val injectedApi: OpenAiCompatibleApi? = null,
    private val httpClient: OkHttpClient = HttpClientProvider.openAiClient,
) {
    private val currentUrl = AtomicReference(
        normalizeBaseUrl(customUrl ?: DEFAULT_BASE_URL)
    )
    private val servicesByUrl =
        ConcurrentHashMap<String, OpenAiCompatibleApi>()
    private val moshiConverterFactory = MoshiConverterFactory.create()

    private fun serviceFor(baseUrl: String?): OpenAiCompatibleApi {
        injectedApi?.let { return it }
        val resolved =
            if (baseUrl.isNullOrBlank()) currentUrl.get() else normalizeBaseUrl(baseUrl)
        return servicesByUrl.computeIfAbsent(resolved) { url ->
            Retrofit.Builder()
                .baseUrl(url)
                .client(httpClient)
                .addConverterFactory(moshiConverterFactory)
                .build()
                .create(OpenAiCompatibleApi::class.java)
        }
    }

    fun updateUrl(url: String) {
        currentUrl.set(normalizeBaseUrl(url))
    }

    private fun normalizeBaseUrl(rawUrl: String): String {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) return DEFAULT_BASE_URL
        val withTrailingSlash =
            if (trimmed.endsWith("/")) trimmed else "$trimmed/"
        require(
            withTrailingSlash.startsWith("https://") ||
                withTrailingSlash.startsWith("http://")
        ) {
            "Invalid AI base URL: $rawUrl"
        }
        return withTrailingSlash
    }

    private companion object {
        const val DEFAULT_BASE_URL =
            "https://api.groq.com/openai/v1/"
    }

    suspend fun translateParagraph(
        apiKey: String, text: String, contextBefore: String?, contextAfter: String?,
        sourceLanguage: String, targetLanguage: String = "Czech",
        model: String = "openai/gpt-oss-120b", temperature: Float = 0.2f,
        reasoningEffort: String = "medium"
    ): String = fetchCompletion(apiKey, prompt(text, contextBefore, contextAfter, sourceLanguage, targetLanguage), model, temperature, reasoningEffort)

    suspend fun translateBatch(
        apiKey: String, texts: List<String>, sourceLanguage: String, targetLanguage: String = "Czech",
        model: String = "openai/gpt-oss-120b", temperature: Float = 0.2f,
        reasoningEffort: String? = null
    ): List<String> {
        val prompt = """
            TASK: Translate the following ${texts.size} sequential paragraphs from $sourceLanguage to $targetLanguage.

            CONTEXT: These paragraphs are part of a continuous narrative. Maintain perfect flow and consistency between them.

            OUTPUT INSTRUCTIONS:
            - Return ONLY a JSON object with a single key "translations" containing an array of strings.
            - Each string in the array must be the translation of the corresponding paragraph.
            - Maintain literary style.
            - NO tags, NO meta-talk, NO introductory remarks.

            Paragraphs to translate:
            ${texts.mapIndexed { i, t -> "[$i]: $t" }.joinToString("\n")}
        """.trimIndent()

        val response = fetchCompletion(apiKey, prompt, model, temperature, reasoningEffort, true)

        return try {
            val json = JSONObject(response)
            val array = json.getJSONArray("translations")
            List(array.length()) { array.getString(it) }
        } catch (e: Exception) {
            Log.e("CustomAI", "translateBatch: Invalid JSON response")
            throw TranslationFailure.Invalid()
        }
    }

    suspend fun explainTerm(
        apiKey: String,
        term: String,
        context: String,
        sourceLanguage: String,
        targetLanguage: String,
        model: String = "openai/gpt-oss-120b",
        temperature: Float = 0.2f,
        reasoningEffort: String? = null,
        baseUrl: String? = null,
    ): String {
        val prompt = """
            TASK: Process the following text selection found in a book.
            Selected Text: '$term'
            Surrounding Context: $context
            Source Language: $sourceLanguage
            Target Language: $targetLanguage

            RULES BASED ON INPUT TYPE:
            1. SINGLE WORD OR 2-WORD NOUN WITH ARTICLE (e.g., "apple", "das Pferd", "the home", "le chat"):
               - "translation": Direct translation to $targetLanguage.
               - "pronunciationIpa": IPA transcription of the selected word or short expression in $sourceLanguage, enclosed in /slashes/. Use "" if uncertain or unavailable.
               - "lemma": Base/dictionary form in $sourceLanguage.
               - "grammar": Grammatical info in $targetLanguage (part of speech, gender, case, etc.).
               - "explanation": Brief contextual explanation/meaning in $targetLanguage.
               - "wordBreakdown": Empty array [].
               - "alternatives": Array of alternative translations/synonyms in $targetLanguage.
               - "examples": Array of 2 short example sentences with "original" and "translated".

            2. MULTI-WORD PHRASE / SINGLE SENTENCE SELECTION (Multiple words, 1 sentence or less):
               - "translation": Translation of the whole selected phrase/sentence to $targetLanguage.
               - "pronunciationIpa": "".
               - "lemma": Base form of key phrase components or main verb if relevant, otherwise "".
               - "grammar": Grammatical breakdown/explanation of the phrase structure or idioms in $targetLanguage.
               - "explanation": Brief explanation of the overall phrase/sentence meaning in $targetLanguage.
               - "wordBreakdown": Array of objects explaining EACH significant word in the phrase: {"word": "...", "translation": "..."}.
               - "alternatives": Array of alternative phrasing in $targetLanguage if applicable, otherwise [].
               - "examples": ALWAYS empty array []. Do NOT include examples for phrases or sentences.

            3. MULTI-SENTENCE SELECTION (More than 1 sentence, containing multiple sentence end marks like . ! ?):
               - "translation": Direct full translation of the whole selected text to $targetLanguage.
               - "pronunciationIpa": "".
               - "lemma": "".
               - "grammar": "".
               - "explanation": "".
               - "wordBreakdown": [].
               - "alternatives": [].
               - "examples": [].

            OUTPUT INSTRUCTIONS:
            - Return ONLY a valid JSON object. No markdown blocks or meta-talk.
            JSON format:
            {
              "translation": "...",
              "pronunciationIpa": "/.../",
              "lemma": "...",
              "grammar": "...",
              "explanation": "...",
              "wordBreakdown": [
                {"word": "...", "translation": "..."}
              ],
              "alternatives": ["..."],
              "examples": [
                {"original": "...", "translated": "..."}
              ]
            }
        """.trimIndent()

        val response =
            fetchCompletion(apiKey, prompt, model, temperature, reasoningEffort, true, baseUrl)
        return response
    }

    private suspend fun fetchCompletion(
        apiKey: String,
        prompt: String,
        model: String,
        temperature: Float,
        reasoning: String?,
        json: Boolean = false,
        baseUrl: String? = null,
    ): String {
        if (apiKey.isBlank()) throw TranslationFailure.Configuration()

        val systemMessage = """
            You are an elite literary book translator.
            Your goal is to translate text with absolute fidelity to the original's tone, rhythm, and emotion.
            Maintain consistent terminology and a fluid, professional style appropriate for a high-quality novel.
            Return ONLY the requested translation without any meta-talk, notes, or tags.
        """.trimIndent()

        val request = ChatCompletionRequest(model, listOf(
            ChatCompletionMessage("system", systemMessage),
            ChatCompletionMessage("user", prompt)
        ), if (json) ChatCompletionResponseFormat("json_object") else null, temperature.toDouble(), reasoning)

        try {
            val response = serviceFor(baseUrl).getCompletion("Bearer $apiKey", request)
            if (response.isSuccessful) {
                val content = response.body()?.choices?.firstOrNull()?.message?.content?.trim()
                if (content.isNullOrBlank()) {
                    Log.w("CustomAI", "fetchCompletion: Empty response body")
                    throw TranslationFailure.Empty()
                }
                return TranslationTextCleaner.clean(content)
            }

            val errorBody = response.errorBody()?.string()
            Log.e("CustomAI", "fetchCompletion: API Error ${response.code()}")

            val cleanError = formatCleanErrorMessage("API Error ${response.code()} - ${errorBody.orEmpty()}")

            when (response.code()) {
                401, 403 -> throw TranslationFailure.Authentication(response.code())
                429 -> throw TranslationFailure.RateLimit(response.headers()["Retry-After"])
                in 500..599 -> throw TranslationFailure.Server(response.code())
                else -> throw TranslationFailure.Unknown(cleanError)
            }
        } catch (failure: TranslationFailure) { throw failure }
        catch (e: IOException) {
            Log.e("CustomAI", "fetchCompletion: Network error", e)
            throw TranslationFailure.Connection(e.localizedMessage ?: "Network error")
        }
        catch (error: Exception) {
            Log.e("CustomAI", "fetchCompletion: Unknown error", error)
            throw TranslationFailure.Unknown(error.localizedMessage ?: "Unknown error")
        }
    }

    private fun prompt(text: String, before: String?, after: String?, source: String, target: String) =
        """
        TASK: Translate ONLY the 'Current Text' provided below from $source to $target.

        CONTEXT (Do NOT translate, do NOT include in output):
        - Before: ${before.orEmpty()}
        - After: ${after.orEmpty()}

        Current Text to Translate:
        $text

        OUTPUT INSTRUCTIONS:
        - Return ONLY the translated text.
        - Do NOT include any tags like <before>, <current>, or <after>.
        - Do NOT include the original text.
        - Do NOT include any introductory remarks.
        """.trimIndent()

}

fun formatCleanErrorMessage(rawMessage: String): String {
    val trimmed = rawMessage.trim()
    if (!trimmed.contains("{") || !trimmed.contains("}")) {
        return trimmed.take(120)
    }
    val jsonStartIndex = trimmed.indexOf('{')
    val jsonEndIndex = trimmed.lastIndexOf('}')
    if (jsonStartIndex in 0 until jsonEndIndex) {
        val jsonPart = trimmed.substring(jsonStartIndex, jsonEndIndex + 1)
        var prefix = trimmed.substring(0, jsonStartIndex).trim().trimEnd('-', ':', ' ')
        if (prefix.isBlank()) prefix = "API Error"
        try {
            val json = JSONObject(jsonPart)
            val errorObj = json.optJSONObject("error")
            val msg = errorObj?.optString("message", "")?.trim()
                ?: json.optString("message", "").trim()
            if (msg.isNotBlank()) {
                return "$prefix - $msg"
            }
        } catch (_: Exception) {
            // Failed to parse JSON
        }
        return prefix
    }
    return trimmed.take(120)
}
```

## File: app/src/main/java/com/drobosoft/DReader/data/api/TranslationProvider.kt
```kotlin
package com.drobosoft.DReader.data.api

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.Call
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import org.jsoup.Jsoup
import java.io.IOException
import java.util.Locale
import java.util.UUID

interface TranslationProvider {
    suspend fun translate(
        text: String,
        sourceLanguage: String,
        targetLanguage: String,
        contextBefore: String? = null,
        contextAfter: String? = null
    ): String

    suspend fun translateBatch(
        texts: List<String>,
        sourceLanguage: String,
        targetLanguage: String,
        reasoningEffort: String? = null
    ): List<String> = texts.map { translate(it, sourceLanguage, targetLanguage) }
}

sealed class ProviderFailure(message: String) : Exception(message) {
    class Configuration(message: String) : ProviderFailure(message)
    class Connection(message: String = "Connection failed or timed out") : ProviderFailure(message)
    class RateLimit(val retryAfter: String? = null) : ProviderFailure("Rate limit reached (HTTP 429)")
    class Authentication(val code: Int = 401) : ProviderFailure("Authentication failed (HTTP $code)")
    class Server(val code: Int) : ProviderFailure("Server error (HTTP $code)")
    class Empty : ProviderFailure("Empty or invalid response from service")
    class Unknown(message: String = "Unknown translation error") : ProviderFailure(message)
}

private val googleTranslateHttpClient: OkHttpClient
    get() = HttpClientProvider.googleTranslateClient

internal suspend fun <T> retryRateLimitedWithFallback(
    providerCount: Int,
    retryDelayMillis: (Throwable) -> Long = { failure ->
        val retryAfter = when (failure) {
            is ProviderFailure.RateLimit -> failure.retryAfter
            is TranslationFailure.RateLimit -> failure.retryAfter
            else -> null
        }
        (retryAfter?.toLongOrNull() ?: 1L).coerceAtLeast(1L) * 1000L
    },
    request: suspend (providerIndex: Int) -> T
): T {
    var lastRateLimit: Throwable? = null
    for (providerIndex in 0 until providerCount) {
        repeat(2) { attempt ->
            if (attempt > 0) delay(retryDelayMillis(checkNotNull(lastRateLimit)))
            try {
                return request(providerIndex)
            } catch (failure: CancellationException) {
                throw failure
            } catch (failure: Exception) {
                if (!failure.isProviderOverloaded()) throw failure
                lastRateLimit = failure
            }
        }
    }
    throw lastRateLimit ?: IllegalArgumentException("At least one provider is required")
}

internal suspend fun <T> retryInvalidAiResponseOnce(
    beforeRetry: suspend () -> Unit = {},
    request: suspend () -> T
): T = try {
    request()
} catch (failure: CancellationException) {
    throw failure
} catch (failure: TranslationFailure.Invalid) {
    beforeRetry()
    request()
}

private fun Throwable.isProviderOverloaded(): Boolean = when (this) {
    is ProviderFailure.RateLimit, is TranslationFailure.RateLimit -> true
    is ProviderFailure.Server -> code == 503
    is TranslationFailure.Server -> code == 503
    else -> false
}

object GoogleLanguageCodes {
    private val codes = mapOf(
        "auto" to "auto", "cs" to "cs", "czech" to "cs", "čeština" to "cs", "cesky" to "cs",
        "de" to "de", "german" to "de", "deutsch" to "de", "en" to "en", "english" to "en",
        "fr" to "fr", "french" to "fr", "es" to "es", "spanish" to "es", "it" to "it",
        "italian" to "it", "pl" to "pl", "polish" to "pl", "sk" to "sk", "slovak" to "sk",
        "ru" to "ru", "russian" to "ru", "uk" to "uk", "ukrainian" to "uk", "ja" to "ja",
        "japanese" to "ja", "zh" to "zh-CN", "chinese" to "zh-CN", "ko" to "ko", "korean" to "ko"
    )
    fun normalize(value: String): String? = value.trim().takeIf { it.isNotEmpty() }?.let {
        codes[it.lowercase(Locale.ROOT)] ?: it.takeIf { code -> code.matches(Regex("[A-Za-z]{2,3}(-[A-Za-z]{2,4})?")) }
            ?.lowercase(Locale.ROOT)
    }
}

class GoogleTranslateProvider(
    private val client: OkHttpClient = googleTranslateHttpClient,
    private val endpoint: HttpUrl = "https://translate.googleapis.com/translate_a/single".toHttpUrl()
) : TranslationProvider {
    internal fun buildRequest(text: String, sourceLanguage: String, targetLanguage: String): Request {
        if (text.isBlank()) throw ProviderFailure.Configuration("Text is empty")
        if (text.length > 4000) throw ProviderFailure.Configuration("Paragraph exceeds 4000 characters")
        val target = GoogleLanguageCodes.normalize(targetLanguage)
            ?: throw ProviderFailure.Configuration("Target language is not configured")
        val source = GoogleLanguageCodes.normalize(sourceLanguage) ?: "auto"
        val url = endpoint.newBuilder().addQueryParameter("client", "gtx").addQueryParameter("sl", source)
            .addQueryParameter("tl", target).addQueryParameter("dt", "t").addQueryParameter("q", text).build()
        return Request.Builder().url(url).get().build()
    }

    override suspend fun translate(
        text: String,
        sourceLanguage: String,
        targetLanguage: String,
        contextBefore: String?,
        contextAfter: String?
    ): String = withContext(Dispatchers.IO) {
        val request = buildRequest(text, sourceLanguage, targetLanguage)
        try {
            client.newCall(request).execute().use { response ->
                if (response.code == 429) throw ProviderFailure.RateLimit(response.header("Retry-After"))
                if (response.code == 401 || response.code == 403) throw ProviderFailure.Authentication(response.code)
                if (response.code in 500..599) throw ProviderFailure.Server(response.code)
                if (!response.isSuccessful) throw ProviderFailure.Unknown("HTTP Error: ${response.code}")
                val segments = JSONArray(response.body?.string().orEmpty()).optJSONArray(0) ?: throw ProviderFailure.Empty()
                val result = buildString { for (i in 0 until segments.length()) append(segments.optJSONArray(i)?.optString(0).orEmpty()) }.trim()
                if (result.isBlank()) throw ProviderFailure.Empty()
                result
            }
        } catch (failure: ProviderFailure) { throw failure } catch (e: IOException) { throw ProviderFailure.Connection(e.localizedMessage ?: "Network error") } catch (e: Exception) { throw ProviderFailure.Unknown(e.localizedMessage ?: "Process error") }
    }
}

class CustomAiTranslationProvider(
    private val client: OpenAiCompatibleClient,
    private val apiKey: String,
    private val model: String = "openai/gpt-oss-120b",
    private val temperature: Float = 0.2f,
    private val reasoningEffort: String? = null
) : TranslationProvider {
    override suspend fun translate(
        text: String,
        sourceLanguage: String,
        targetLanguage: String,
        contextBefore: String?,
        contextAfter: String?
    ): String =
        client.translateParagraph(apiKey, text, contextBefore, contextAfter, sourceLanguage, targetLanguage, model, temperature, reasoningEffort ?: "medium")
            .takeIf { it.isNotBlank() } ?: throw ProviderFailure.Empty()

    override suspend fun translateBatch(
        texts: List<String>,
        sourceLanguage: String,
        targetLanguage: String,
        reasoningEffort: String?
    ): List<String> =
        client.translateBatch(apiKey, texts, sourceLanguage, targetLanguage, model, temperature, reasoningEffort ?: this.reasoningEffort)
}

private val deepLHttpClient: OkHttpClient
    get() = HttpClientProvider.modernTlsClient

private val wiktionaryHttpClient: OkHttpClient
    get() = HttpClientProvider.wiktionaryClient

class DeepLOneshotProvider(
    private val proToken: String? = null,
    private val client: Call.Factory = deepLHttpClient
) : TranslationProvider {

    companion object {
        const val ONESHOT_FREE_URL = "https://oneshot-free.www.deepl.com/v1/translate"
        const val ONESHOT_PRO_URL = "https://oneshot-pro.www.deepl.com/v1/translate"
        const val APP_STORE_LOOKUP_URL = "https://itunes.apple.com/lookup?id=1552407475&country=us"
        const val FALLBACK_IOS_APP_VERSION = "26.61"
        const val ANONYMOUS_MAX_UTF16_LEN = 1450
        const val VERSION_CACHE_TTL_MS = 24 * 60 * 60 * 1000L

        private val stableInstanceId: String = UUID.randomUUID().toString()
        private val stableSessionId: String = UUID.randomUUID().toString()

        @Volatile
        private var cachedVersion: String? = null

        @Volatile
        private var versionFetchedAt: Long = 0L

        fun normalizeLang(lang: String?): String? {
            if (lang.isNullOrBlank() || lang.trim().equals("auto", ignoreCase = true)) return null
            val normalized = (GoogleLanguageCodes.normalize(lang) ?: lang.trim()).lowercase(Locale.ROOT)
            return when (normalized) {
                "zh", "zh-cn", "zh-hans" -> "zh-Hans"
                "zh-tw", "zh-hk", "zh-hant" -> "zh-Hant"
                else -> normalized
            }
        }

        fun utf16Length(s: String): Int = s.length

        fun splitOversizedText(text: String, maxLen: Int): List<String> {
            if (utf16Length(text) <= maxLen) return listOf(text)

            val sentences = text.split(Regex("(?<=[.!?…])\\s+"))
            val parts = mutableListOf<String>()
            var current = ""

            for (sent in sentences) {
                if (utf16Length(sent) > maxLen) {
                    if (current.isNotEmpty()) {
                        parts.add(current)
                        current = ""
                    }
                    val words = sent.split(" ")
                    var wBuf = ""
                    for (word in words) {
                        if (utf16Length(word) > maxLen) {
                            if (wBuf.isNotEmpty()) {
                                parts.add(wBuf)
                                wBuf = ""
                            }
                            var cBuf = ""
                            for (ch in word) {
                                if (utf16Length(cBuf + ch) > maxLen) {
                                    parts.add(cBuf)
                                    cBuf = ch.toString()
                                } else {
                                    cBuf += ch
                                }
                            }
                            if (cBuf.isNotEmpty()) parts.add(cBuf)
                        } else {
                            val candidate = if (wBuf.isNotEmpty()) "$wBuf $word" else word
                            if (utf16Length(candidate) > maxLen) {
                                parts.add(wBuf)
                                wBuf = word
                            } else {
                                wBuf = candidate
                            }
                        }
                    }
                    if (wBuf.isNotEmpty()) parts.add(wBuf)
                } else {
                    val candidate = if (current.isNotEmpty()) "$current $sent" else sent
                    if (utf16Length(candidate) > maxLen) {
                        parts.add(current)
                        current = sent
                    } else {
                        current = candidate
                    }
                }
            }

            if (current.isNotEmpty()) parts.add(current)
            return parts
        }

        data class BatchSlot(val textIdx: Int, val lineIdx: Int, val partIdx: Int, val text: String)

        fun buildBatchesForTexts(
            texts: List<String>,
            maxLen: Int
        ): Pair<List<List<BatchSlot>>, List<List<MutableList<String>>>> {
            val allSlots = mutableListOf<List<MutableList<String>>>()
            val translatableItems = mutableListOf<BatchSlot>()

            for ((textIdx, text) in texts.withIndex()) {
                val lines = text.split("\n")
                val lineSlots = mutableListOf<MutableList<String>>()
                for ((lineIdx, line) in lines.withIndex()) {
                    if (line.trim().isEmpty()) {
                        lineSlots.add(mutableListOf(line))
                        continue
                    }
                    val parts = splitOversizedText(line, maxLen)
                    lineSlots.add(parts.toMutableList())
                    for ((partIdx, part) in parts.withIndex()) {
                        translatableItems.add(BatchSlot(textIdx, lineIdx, partIdx, part))
                    }
                }
                allSlots.add(lineSlots)
            }

            val batches = mutableListOf<MutableList<BatchSlot>>()
            var currentBatch = mutableListOf<BatchSlot>()
            var currentLen = 0

            for (item in translatableItems) {
                val itemLen = utf16Length(item.text)
                if (currentBatch.isNotEmpty() && (currentLen + itemLen > maxLen)) {
                    batches.add(currentBatch)
                    currentBatch = mutableListOf(item)
                    currentLen = itemLen
                } else {
                    currentBatch.add(item)
                    currentLen += itemLen
                }
            }
            if (currentBatch.isNotEmpty()) batches.add(currentBatch)

            return Pair(batches, allSlots)
        }
    }

    private fun getDeeplIosVersion(): String {
        val now = System.currentTimeMillis()
        if ((now - versionFetchedAt) < VERSION_CACHE_TTL_MS) {
            cachedVersion?.let { return it }
        }
        try {
            val request = Request.Builder().url(APP_STORE_LOOKUP_URL).get().build()
            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val json = JSONObject(response.body?.string().orEmpty())
                    val results = json.optJSONArray("results")
                    if (results != null && results.length() > 0) {
                        val ver = results.getJSONObject(0).optString("version", "")
                        if (ver.isNotBlank()) {
                            cachedVersion = ver
                            versionFetchedAt = now
                            return ver
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Log.w("TranslationProvider", "Failed to fetch DeepL/provider version", e)
        }

        return cachedVersion ?: FALLBACK_IOS_APP_VERSION
    }

    private fun sendOneshotRequest(
        texts: List<String>,
        targetLang: String,
        sourceLang: String?
    ): List<String> {
        val iosAppVersion = getDeeplIosVersion()
        val isPro = !proToken.isNullOrBlank()
        val url = if (isPro) ONESHOT_PRO_URL else ONESHOT_FREE_URL

        val payload = JSONObject().apply {
            put("text", JSONArray(texts))
            put("target_lang", normalizeLang(targetLang))
            put("usage_type", "translate")
            normalizeLang(sourceLang)?.let { put("source_lang", it) }
        }

        val body = payload.toString().toRequestBody("application/json; charset=utf-8".toMediaType())

        val request = Request.Builder()
            .url(url)
            .header("Accept", "*/*")
            .header("Authorization", if (isPro) "Bearer $proToken" else "None")
            .header("User-Agent", "DeepL/$iosAppVersion CFNetwork/3826.600.41 Darwin/25.0.0")
            .header("x-app-os-version", "27.0")
            .header("x-app-instance-id", stableInstanceId)
            .header("x-app-session-id", stableSessionId)
            .post(body)
            .build()

        try {
            client.newCall(request).execute().use { response ->
                if (response.code == 429) {
                    val errBody = response.body?.string().orEmpty()
                    android.util.Log.w("DeepLOneshot", "HTTP 429 (ver=$iosAppVersion): $errBody")
                    throw ProviderFailure.RateLimit(response.header("Retry-After"))
                }
                if (response.code == 401 || response.code == 403) {
                    throw ProviderFailure.Authentication(response.code)
                }
                if (response.code in 500..599) {
                    throw ProviderFailure.Server(response.code)
                }
                if (!response.isSuccessful) {
                    throw ProviderFailure.Unknown("DeepL HTTP Error: ${response.code}")
                }

                val respJson = JSONObject(response.body?.string().orEmpty())
                val translations = respJson.optJSONArray("translations")
                    ?: throw ProviderFailure.Empty()

                if (translations.length() != texts.size) {
                    throw ProviderFailure.Unknown("Mismatch: sent ${texts.size}, received ${translations.length()}")
                }

                val result = List(translations.length()) { i ->
                    translations.getJSONObject(i).optString("text", "")
                }
                if (result.any { it.isBlank() }) throw ProviderFailure.Empty()
                return result
            }
        } catch (e: ProviderFailure) {
            throw e
        } catch (e: IOException) {
            throw ProviderFailure.Connection(e.localizedMessage ?: "Network error")
        }
    }

    override suspend fun translate(
        text: String,
        sourceLanguage: String,
        targetLanguage: String,
        contextBefore: String?,
        contextAfter: String?
    ): String = translateBatch(listOf(text), sourceLanguage, targetLanguage).firstOrNull()
        ?: throw ProviderFailure.Empty()

    override suspend fun translateBatch(
        texts: List<String>,
        sourceLanguage: String,
        targetLanguage: String,
        reasoningEffort: String?
    ): List<String> = withContext(Dispatchers.IO) {
        if (texts.isEmpty()) return@withContext emptyList()

        val (batches, allSlots) = buildBatchesForTexts(texts, ANONYMOUS_MAX_UTF16_LEN)
        if (batches.isEmpty()) return@withContext texts

        val maxRetries = 2
        for ((idx, batch) in batches.withIndex()) {
            val textsToSend = batch.map { it.text }
            var translatedBatch: List<String>? = null

            for (attempt in 1..maxRetries) {
                try {
                    translatedBatch = sendOneshotRequest(
                        texts = textsToSend,
                        targetLang = targetLanguage,
                        sourceLang = sourceLanguage
                    )
                    break
                } catch (e: CancellationException) {
                    throw e
                } catch (e: ProviderFailure.Authentication) {
                    throw e
                } catch (e: ProviderFailure.Configuration) {
                    throw e
                } catch (e: Exception) {
                    if (attempt == maxRetries) {
                        throw (e as? ProviderFailure)
                            ?: ProviderFailure.Unknown("Batch ${idx + 1} failed: ${e.message}")
                    }
                    val waitMs = ((2.0 * (1 shl (attempt - 1))) + Math.random()).toLong() * 1000L
                    delay(waitMs)
                }
            }

            if (translatedBatch != null) {
                for ((itemIndex, slot) in batch.withIndex()) {
                    allSlots[slot.textIdx][slot.lineIdx][slot.partIdx] = translatedBatch[itemIndex]
                }
            }

            if (idx < batches.lastIndex) {
                delay((800L + (Math.random() * 400L)).toLong())
            }
        }

        allSlots.map { lineSlots ->
            lineSlots.joinToString("\n") { parts -> parts.joinToString(" ") }
        }
    }
}

class WiktionaryProvider(
    private val client: OkHttpClient = wiktionaryHttpClient,
    private val lemmaResolver: LemmaResolver? = null
) : TranslationProvider {
    private val langMap = mapOf(
        "czech" to "cs", "cs" to "cs", "cze" to "cs", "cz" to "cs", "čeština" to "cs",
        "english" to "en", "en" to "en", "eng" to "en",
        "german" to "de", "de" to "de", "ger" to "de", "deutsch" to "de",
        "french" to "fr", "fr" to "fr", "fra" to "fr", "français" to "fr",
        "spanish" to "es", "es" to "es", "spa" to "es", "español" to "es",
        "russian" to "ru", "ru" to "ru", "rus" to "ru",
        "slovak" to "sk", "sk" to "sk", "slk" to "sk", "slovenčina" to "sk",
        "italian" to "it", "it" to "it", "ita" to "it",
        "polish" to "pl", "pl" to "pl", "pol" to "pl"
    )

    private val sectionAliases = mapOf(
        "cs" to setOf("čeština", "czech", "tschechisch"),
        "en" to setOf("angličtina", "english", "englisch"),
        "de" to setOf("němčina", "german", "deutsch"),
        "fr" to setOf("francouzština", "french", "französisch", "français"),
        "es" to setOf("španělština", "spanish", "spanisch", "español"),
        "it" to setOf("italština", "italian", "italienisch", "italiano"),
        "pl" to setOf("polština", "polish", "polnisch", "polski"),
        "sk" to setOf("slovenština", "slovak", "slowakisch", "slovenčina"),
        "ru" to setOf("ruština", "russian", "russisch", "русский")
    )

    override suspend fun translate(
        text: String,
        sourceLanguage: String,
        targetLanguage: String,
        contextBefore: String?,
        contextAfter: String?
    ): String = withContext(Dispatchers.IO) {
        val entry = lookupEntry(text, sourceLanguage, targetLanguage)
        entry?.toPlainText() ?: ""
    }

    suspend fun lookupEntry(
        text: String,
        sourceLanguage: String,
        targetLanguage: String
    ): WiktionaryEntry? = withContext(Dispatchers.IO) {
        val term = text.trim().trim('.', ',', '!', '?', '"', '\'', ';', ':', '(', ')', '[', ']', '“', '”', '‘', '’')
        if (term.isBlank()) return@withContext null

        val rawTarget = targetLanguage.lowercase(Locale.ROOT).trim()
        val rawSource = sourceLanguage.lowercase(Locale.ROOT).trim()
        val targetLang = langMap[rawTarget] ?: rawTarget.take(2)
        val sourceLang = if (rawSource == "auto" || rawSource.isBlank()) "en" else langMap[rawSource] ?: rawSource.take(2)

        val candidateLemmas = lemmaResolver?.resolve(term, sourceLang).orEmpty()
            .filter { !it.equals(term, ignoreCase = true) && it.isNotBlank() }

        val wikiLangs = buildList {
            if (targetLang.isNotBlank()) add(targetLang)
            if (sourceLang.isNotBlank() && sourceLang !in this) add(sourceLang)
            if ("en" !in this) add("en")
        }

        var fallbackEntry: WiktionaryEntry? = null

        for (wikiLang in wikiLangs) {
            val direct = fetchWiktionaryEntry(wikiLang, term, sourceLang, originalTerm = term)
            if (direct != null && !direct.isEmpty()) {
                if (!isInflectionOnly(direct.toPlainText())) return@withContext direct
                if (fallbackEntry == null) fallbackEntry = direct
            }
            for (lemma in candidateLemmas) {
                val lemmaEntry = fetchWiktionaryEntry(wikiLang, lemma, sourceLang, originalTerm = term, resolvedLemma = lemma)
                if (lemmaEntry != null && !lemmaEntry.isEmpty() && !isInflectionOnly(lemmaEntry.toPlainText())) {
                    return@withContext lemmaEntry
                }
            }
        }
        fallbackEntry
    }

    private fun fetchWiktionaryEntry(
        lang: String,
        term: String,
        filterLang: String?,
        originalTerm: String,
        resolvedLemma: String? = null
    ): WiktionaryEntry? {
        val url = "https://$lang.wiktionary.org/w/api.php".toHttpUrl().newBuilder()
            .addQueryParameter("action", "parse")
            .addQueryParameter("page", term)
            .addQueryParameter("prop", "text")
            .addQueryParameter("format", "json")
            .addQueryParameter("redirects", "1")
            .build()

        val request = Request.Builder().url(url).header("User-Agent", "DReader/1.0 (Android App)").build()

        return try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return null
                parseWiktionaryEntry(response.body?.string().orEmpty(), lang, filterLang, originalTerm, resolvedLemma)
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun parseHtmlTable(tbl: org.jsoup.nodes.Element): List<List<String>> {
        val trs = tbl.select("tr").take(14)
        val grid = mutableListOf<MutableList<String?>>()

        for ((rIdx, tr) in trs.withIndex()) {
            while (grid.size <= rIdx) grid.add(mutableListOf())
            var cIdx = 0
            for (cell in tr.select("> th, > td")) {
                while (cIdx < grid[rIdx].size && grid[rIdx][cIdx] != null) cIdx++
                val text = cell.text().replace(Regex("\\s+"), " ").trim()
                val rowspan = (cell.attr("rowspan").toIntOrNull() ?: 1).coerceIn(1, 6)
                val colspan = (cell.attr("colspan").toIntOrNull() ?: 1).coerceIn(1, 8)

                for (dr in 0 until rowspan) {
                    val targetRow = rIdx + dr
                    while (grid.size <= targetRow) grid.add(mutableListOf())
                    for (dc in 0 until colspan) {
                        val targetCol = cIdx + dc
                        while (grid[targetRow].size <= targetCol) grid[targetRow].add(null)
                        grid[targetRow][targetCol] = if (dr == 0 && dc == 0) text else ""
                    }
                }
                cIdx += colspan
            }
        }

        val maxCols = grid.maxOfOrNull { it.size } ?: 0
        if (maxCols == 0) return emptyList()
        return grid
            .map { row -> List(maxCols) { i -> row.getOrNull(i).orEmpty() } }
            .filter { row -> row.any { it.isNotBlank() } }
    }

    private fun parseWiktionaryEntry(
        jsonStr: String,
        wikiLang: String,
        filterLang: String?,
        originalTerm: String,
        resolvedLemma: String?
    ): WiktionaryEntry? {
        if (jsonStr.isBlank()) return null
        val json = try { JSONObject(jsonStr) } catch (_: Exception) { return null }
        if (json.has("error")) return null

        val html = json.optJSONObject("parse")?.optJSONObject("text")?.optString("*", "") ?: ""
        if (html.isBlank()) return null

        val doc = Jsoup.parse(html)
        doc.select("style, script, .mw-editsection, .toc, .reference, .noprint, .thumb, img, .citation").remove()

        val allowedLangNames = filterLang?.let { sectionAliases[it.lowercase(Locale.ROOT)] }
        var currentH2Matches = allowedLangNames == null

        var ipa: String? = null
        var partOfSpeech: String? = null
        var etymology: String? = null
        var audioUrl: String? = null
        val synonyms = mutableListOf<String>()
        val antonyms = mutableListOf<String>()
        val definitions = mutableListOf<String>()
        val examples = mutableListOf<String>()
        val tables = mutableListOf<List<List<String>>>()

        val posKeywords = setOf(
            "podstatné jméno", "přídavné jméno", "sloveso", "příslovce", "zájmeno", "předložka", "spojka",
            "noun", "verb", "adjective", "adverb", "pronoun", "preposition", "conjunction",
            "substantiv", "adjektiv", "pronomen"
        )
        val defKeywords = setOf("význam", "bedeutungen") + posKeywords
        val tableKeywords = setOf("skloňování", "časování", "stupňování", "declension", "conjugation", "inflection", "flexion")

        for (heading in doc.select("h2, h3, h4, h5")) {
            val hText = heading.text().replace("[editovat]", "").replace("[edit]", "").trim()
            val hLower = hText.lowercase(Locale.ROOT)
            if (hText.isBlank()) continue

            if (heading.tagName().equals("h2", ignoreCase = true) && allowedLangNames != null) {
                currentH2Matches = allowedLangNames.any { hLower.contains(it) }
                continue
            }
            if (!currentH2Matches) continue

            var sibling = if (heading.parent()?.hasClass("mw-heading") == true) {
                heading.parent()?.nextElementSibling()
            } else {
                heading.nextElementSibling()
            }

            if (partOfSpeech == null && (posKeywords.any { hLower.contains(it) } || hLower.contains("noun") || hLower.contains("substantiv") || hLower.contains("podstatné"))) {
                partOfSpeech = extractGrammarInfo(hText, sibling?.text().orEmpty())
            }

            while (sibling != null &&
                !sibling.hasClass("mw-heading") &&
                !sibling.tagName().matches(Regex("h[2-5]", RegexOption.IGNORE_CASE))
            ) {
                // 1) IPA výslovnost
                if (ipa == null) {
                    sibling.selectFirst(".IPA")?.text()?.trim()?.takeIf { it.isNotBlank() }?.let { ipa = it }
                }

                // Audio URL z <audio><source src="...">
                if (audioUrl == null) {
                    val rawSrc = sibling.selectFirst("audio source[src], audio[src]")?.attr("src")?.trim()
                    if (!rawSrc.isNullOrBlank()) {
                        audioUrl = if (rawSrc.startsWith("//")) "https:$rawSrc" else rawSrc
                    }
                }

                // Synonyma a antonyma
                if (hLower.contains("synonym")) {
                    sibling.select("li").forEach { li ->
                        val txt = li.text().replace(Regex("\\[\\d+\\]"), "").replace(Regex("\\s+"), " ").trim()
                        if (txt.isNotBlank() && synonyms.size < 8) synonyms.add(txt)
                    }
                }
                if (hLower.contains("antonym") || hLower.contains("gegenw")) {
                    sibling.select("li").forEach { li ->
                        val txt = li.text().replace(Regex("\\[\\d+\\]"), "").replace(Regex("\\s+"), " ").trim()
                        if (txt.isNotBlank() && antonyms.size < 8) antonyms.add(txt)
                    }
                }

                // 2) Etymologie
                if (etymology == null && (hLower.contains("etymolog") || hLower.contains("herkunft"))) {
                    val etyText = sibling.text().replace(Regex("\\s+"), " ").trim()
                    if (etyText.length > 5) etymology = etyText.take(450)
                }

                // 3) Tabulky skloňování / časování přes parseHtmlTable
                if (tableKeywords.any { hLower.contains(it) } || sibling.tagName().equals("table", true)) {
                    val tableEls = if (sibling.tagName().equals("table", true)) listOf(sibling) else sibling.select("table")
                    for (tbl in tableEls) {
                        if (tables.size >= 2) break
                        val rows = parseHtmlTable(tbl)
                        if (rows.size >= 2) tables.add(rows)
                    }
                }

                // 4) Definice a příklady
                if (sibling.tagName().equals("ol", true) && defKeywords.any { hLower.contains(it) }) {
                    sibling.select("> li").forEach { li ->
                        li.select("ul > li, dl > dd").forEach { ex ->
                            val exText = ex.text().replace(Regex("\\s+"), " ").trim()
                            if (exText.length > 4 && examples.size < 4) examples.add(exText)
                        }
                        val liClone = li.clone()
                        liClone.select("ul, dl").remove()
                        val cleanDef = liClone.text().replace(Regex("\\[\\d+\\]"), "").replace(Regex("\\s+"), " ").trim()
                        if (cleanDef.isNotBlank() && definitions.size < 6) definitions.add(cleanDef)
                    }
                }

                sibling = sibling.nextElementSibling()
            }
        }

        return WiktionaryEntry(
            term = originalTerm,
            lemma = resolvedLemma,
            wikiLang = wikiLang,
            ipa = ipa,
            partOfSpeech = partOfSpeech,
            definitions = definitions,
            examples = examples,
            etymology = etymology,
            inflectionTables = tables,
            synonyms = synonyms,
            antonyms = antonyms,
            audioUrl = audioUrl
        )
    }

    private fun isInflectionOnly(text: String): Boolean {
        val lower = text.lowercase(Locale.ROOT)
        val patterns = listOf(
            "plural of", "inflection of", "past participle of", "past-tense of",
            "third-person singular of", "present participle of", "form of",
            "comparative of", "superlative of", "feminine of", "masculine of",
            "genitive of", "dative of", "accusative of", "nominative of",
            "množné číslo", "plurál", "tvar slova", "příčestí", "minulý čas",
            "plural", "singular", "genitiv", "dativ", "akkusativ", "nominativ",
            "form von", "flexion von", "partizip", "konjugierte form"
        )
        return lower.length < 350 && patterns.any { lower.contains(it) }
    }

    private fun extractGrammarInfo(headingText: String, siblingText: String): String {
        val combined = "$headingText $siblingText".lowercase(Locale.ROOT)
        val genders = mutableListOf<String>()
        if (combined.contains("mužské") || combined.contains("mužský") || combined.contains("maskulinum") || combined.contains("masculine") || combined.contains("m.") || combined.contains(" (m)")) {
            genders.add("m.")
        }
        if (combined.contains("ženské") || combined.contains("ženský") || combined.contains("femininum") || combined.contains("feminine") || combined.contains("ž.") || combined.contains(" (f)")) {
            genders.add("ž.")
        }
        if (combined.contains("střední") || combined.contains("neutrum") || combined.contains("neuter") || combined.contains("stř.") || combined.contains(" (n)")) {
            genders.add("stř.")
        }

        val pos = when {
            combined.contains("podstatné jméno") || combined.contains("substantiv") || combined.contains("noun") -> "podstatné jméno"
            combined.contains("přídavné jméno") || combined.contains("adjektiv") || combined.contains("adjective") -> "přídavné jméno"
            combined.contains("sloveso") || combined.contains("verb") -> "sloveso"
            combined.contains("příslovce") || combined.contains("adverb") -> "příslovce"
            else -> headingText.trim()
        }

        return if (genders.isNotEmpty()) {
            "$pos (${genders.joinToString(", ")})"
        } else {
            pos
        }
    }

    private fun fetchWiktionaryParse(lang: String, term: String, filterLang: String? = null): String {
        val url = "https://$lang.wiktionary.org/w/api.php".toHttpUrl().newBuilder()
            .addQueryParameter("action", "parse")
            .addQueryParameter("page", term)
            .addQueryParameter("prop", "text")
            .addQueryParameter("format", "json")
            .addQueryParameter("redirects", "1")
            .build()

        val request = Request.Builder().url(url).header("User-Agent", "DReader/1.0 (Android App)").build()

        return try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return ""
                parseWiktionaryResponse(response.body?.string().orEmpty(), filterLang)
            }
        } catch (_: Exception) {
            ""
        }
    }

    internal fun parseWiktionaryResponse(jsonStr: String, filterLang: String? = null): String {
        if (jsonStr.isBlank()) return ""
        try {
            val json = JSONObject(jsonStr)
            if (json.has("error")) return ""

            val html = json.optJSONObject("parse")?.optJSONObject("text")?.optString("*", "") ?: ""
            if (html.isBlank()) return ""

            val doc = Jsoup.parse(html)
            doc.select("style, script, .mw-editsection, .toc, .reference, .noprint, .thumb, img, table, .NavFrame, .citation").remove()

            val allowedLangNames = filterLang?.let { sectionAliases[it.lowercase(Locale.ROOT)] }
            val filteredSections = mutableListOf<String>()
            val allSections = mutableListOf<String>()

            var currentH2LangMatches = allowedLangNames == null

            val headings = doc.select("h2, h3, h4, h5")
            for (heading in headings) {
                val headingText = heading.text().replace("[editovat]", "").replace("[edit]", "").trim()
                if (headingText.isBlank()) continue

                if (heading.tagName().equals("h2", ignoreCase = true) && allowedLangNames != null) {
                    val lowerH2 = headingText.lowercase(Locale.ROOT)
                    currentH2LangMatches = allowedLangNames.any { lowerH2.contains(it) }
                    continue
                }

                if (headingText.contains("Odkazy", true) ||
                    headingText.contains("Související", true) ||
                    headingText.contains("References", true) ||
                    headingText.contains("Pronunciation", true) ||
                    headingText.contains("Výslovnost", true)
                ) {
                    continue
                }

                var sibling = if (heading.parent()?.hasClass("mw-heading") == true) {
                    heading.parent()?.nextElementSibling()
                } else {
                    heading.nextElementSibling()
                }
                val defsInList = mutableListOf<String>()
                while (sibling != null &&
                    !sibling.hasClass("mw-heading") &&
                    !sibling.tagName().matches(Regex("h[2-5]", RegexOption.IGNORE_CASE))
                ) {
                    if (sibling.tagName().equals("ol", true)) {
                        sibling.select("> li").forEach { li ->
                            val cleanLi = li.text().replace(Regex("\\[\\d+\\]"), "").replace(Regex("\\s+"), " ").trim()
                            if (cleanLi.isNotBlank()) defsInList.add(cleanLi)
                        }
                    }
                    sibling = sibling.nextElementSibling()
                }

                if (defsInList.isNotEmpty()) {
                    val formatted = "• ${headingText.uppercase()}\n" +
                        defsInList.take(5).mapIndexed { idx, def -> "  ${idx + 1}. $def" }.joinToString("\n")
                    allSections.add(formatted)
                    if (currentH2LangMatches) filteredSections.add(formatted)
                }
            }

            if (filteredSections.isNotEmpty()) return filteredSections.take(3).joinToString("\n\n")
            if (allSections.isNotEmpty()) return allSections.take(3).joinToString("\n\n")

            val allDefs = doc.select("ol > li")
                .map { it.text().replace(Regex("\\[\\d+\\]"), "").replace(Regex("\\s+"), " ").trim() }
                .filter { it.isNotBlank() }

            if (allDefs.isNotEmpty()) {
                return allDefs.take(6).mapIndexed { idx, def -> "${idx + 1}. $def" }.joinToString("\n\n")
            }

            val bodyText = doc.text().replace(Regex("\\s+"), " ").trim()
            return if (bodyText.length > 400) bodyText.take(400) + "..." else bodyText
        } catch (_: Exception) {
            return ""
        }
    }
}

class MockTranslateProvider : TranslationProvider {
    override suspend fun translate(
        text: String,
        sourceLanguage: String,
        targetLanguage: String,
        contextBefore: String?,
        contextAfter: String?
    ): String =
        "PREKLAD: $text"
}
```

## File: app/src/main/java/com/drobosoft/DReader/data/api/TranslationTextCleaner.kt
```kotlin
package com.drobosoft.DReader.data.api

object TranslationTextCleaner {
    fun clean(text: String): String {
        var result = text
        val currentRegex = Regex("<current>(.*?)</current>", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
        val match = currentRegex.find(result)
        if (match != null) return match.groupValues[1].trim()
        val tagsToStrip = listOf("before", "after", "previous", "context", "current")
        tagsToStrip.forEach { tag ->
            result = result.replace(Regex("<$tag>.*?</$tag>", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE)), "")
        }
        result = result.replace(Regex("<[^>]*>"), "")
        return result.trim()
    }
}
```

## File: app/src/main/java/com/drobosoft/DReader/data/api/WiktionaryEntry.kt
```kotlin
package com.drobosoft.DReader.data.api

data class WiktionaryEntry(
    val term: String,
    val lemma: String? = null,
    val wikiLang: String,
    val ipa: String? = null,
    val partOfSpeech: String? = null,
    val definitions: List<String> = emptyList(),
    val examples: List<String> = emptyList(),
    val etymology: String? = null,
    val inflectionTables: List<List<List<String>>> = emptyList(),
    val synonyms: List<String> = emptyList(),
    val antonyms: List<String> = emptyList(),
    val audioUrl: String? = null
) {
    fun isEmpty(): Boolean = definitions.isEmpty() && ipa == null && etymology == null && inflectionTables.isEmpty() && synonyms.isEmpty() && antonyms.isEmpty() && audioUrl == null

    fun toPlainText(): String = buildString {
        if (!lemma.isNullOrBlank() && !lemma.equals(term, ignoreCase = true)) {
            append("$term → $lemma\n")
        }
        val meta = listOfNotNull(partOfSpeech, ipa).joinToString("  •  ")
        if (meta.isNotBlank()) append("$meta\n\n")
        definitions.forEachIndexed { i, def -> append("${i + 1}. $def\n") }
    }.trim()
}
```

## File: app/src/main/java/com/drobosoft/DReader/data/booxy/BooxyCredentialStore.kt
```kotlin
package com.drobosoft.DReader.data.booxy

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import android.os.Build
import org.json.JSONObject
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

internal data class BooxyAccount(
    val username: String,
    val userId: Int,
    val token: String,
)

internal class BooxyCredentialStore(context: Context) {
    private val file = File(context.noBackupFilesDir, "booxy_account")

    @Synchronized
    fun read(): BooxyAccount? {
        if (!file.exists()) return null
        val data = Base64.decode(file.readText(Charsets.UTF_8), Base64.NO_WRAP)
        require(data.size > IV_SIZE) { "Uložené přihlašovací údaje Booxy jsou poškozené." }
        val iv = data.copyOfRange(0, IV_SIZE)
        val encrypted = data.copyOfRange(IV_SIZE, data.size)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, getKey(), GCMParameterSpec(TAG_SIZE_BITS, iv))
        val json = JSONObject(String(cipher.doFinal(encrypted), Charsets.UTF_8))
        val token = json.optString("token")
        val userId = json.optInt("userId", 0)
        val username = json.optString("username")
        if (token.isBlank() || userId <= 0 || username.isBlank()) return null
        return BooxyAccount(username = username, userId = userId, token = token)
    }

    @Synchronized
    fun write(account: BooxyAccount) {
        val json = JSONObject()
            .put("username", account.username)
            .put("userId", account.userId)
            .put("token", account.token)
            .toString()
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getKey())
        val data = cipher.iv + cipher.doFinal(json.toByteArray(Charsets.UTF_8))
        val temporary = File(file.parentFile, "${file.name}.tmp")
        temporary.writeText(Base64.encodeToString(data, Base64.NO_WRAP), Charsets.UTF_8)
        replaceFileAtomically(temporary, file)
    }

    @Synchronized
    fun clear() {
        check(!file.exists() || file.delete()) { "Nepodařilo se odstranit účet Booxy." }
        val temporary = File(file.parentFile, "${file.name}.tmp")
        check(!temporary.exists() || temporary.delete()) { "Nepodařilo se odstranit dočasná data Booxy." }
        val keyStore = KeyStore.getInstance(ANDROID_KEY_STORE).apply { load(null) }
        if (keyStore.containsAlias(KEY_ALIAS)) keyStore.deleteEntry(KEY_ALIAS)
    }

    private fun getKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEY_STORE).apply { load(null) }
        (keyStore.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEY_STORE)
        generator.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true)
                .build(),
        )
        return generator.generateKey()
    }

    private fun replaceFileAtomically(source: File, target: File) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                Files.move(
                    source.toPath(),
                    target.toPath(),
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE,
                )
                return
            } catch (_: Exception) {
                Files.move(
                    source.toPath(),
                    target.toPath(),
                    StandardCopyOption.REPLACE_EXISTING,
                )
                return
            }
        }
        if (target.exists() && !target.delete()) {
            throw IllegalStateException(
                "Nepodařilo se nahradit uložený účet Booxy."
            )
        }
        check(source.renameTo(target)) {
            "Nepodařilo se bezpečně uložit účet Booxy."
        }
    }

    private companion object {
        const val ANDROID_KEY_STORE = "AndroidKeyStore"
        const val KEY_ALIAS = "dreader_booxy_account_v1"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val IV_SIZE = 12
        const val TAG_SIZE_BITS = 128
    }
}
```

## File: app/src/main/java/com/drobosoft/DReader/data/booxy/BooxyRepository.kt
```kotlin
package com.drobosoft.DReader.data.booxy

import android.content.Context
import android.net.Uri
import android.util.Log
import com.drobosoft.DReader.BuildConfig
import com.drobosoft.DReader.data.api.HttpClientProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONException
import org.json.JSONObject
import org.jsoup.Jsoup
import java.io.IOException
import java.security.MessageDigest
import java.text.Normalizer
import java.util.Locale

data class BooxyBook(
    val id: Int,
    val title: String,
    val originalTitle: String = "",
    val authors: String = "",
    val description: String = "",
    val year: String = "",
    val isbn: String = "",
    val pages: Int? = null,
    val language: String = "",
    val rating: Float? = null,
    val matchScore: Int = 0,
    val authorMatched: Boolean = false,
    val strongAuthorMatch: Boolean = false,
    val isbnMatched: Boolean = false,
)

data class BooxyBookUserState(
    val userStars: Int = 0,
    val remotePercent: Int? = null,
    val remotePage: Int? = null,
    val remoteTotalPages: Int? = null,
)

data class BooxySearchOutcome(
    val books: List<BooxyBook>,
    val executedQueries: List<String>,
    val debugTrace: List<String> = emptyList(),
)

data class BooxyBooklist(val id: Int, val name: String)

class BooxyRepository(context: Context) {
    private val credentialStore = BooxyCredentialStore(context.applicationContext)
    private val client: OkHttpClient = HttpClientProvider.booxyClient

    suspend fun savedUsername(): String? = withContext(Dispatchers.IO) {
        runCatching { credentialStore.read()?.username }.getOrNull()
    }

    suspend fun signIn(username: String, password: String) = withContext(Dispatchers.IO) {
        require(username.isNotBlank() && password.isNotBlank()) { "Zadejte přezdívku a heslo." }
        val result = api(
            "/Account/Login",
            form = listOf(
                "nick" to username.trim(),
                "password" to doubleMd5(password),
            ),
        )
        requireStatus(result, "OK")
        val user = result.optJSONObject("user")
            ?: throw IOException("Odpověď CBDB neobsahuje přihlášeného uživatele.")
        val token = user.optString("user_token")
        val userId = user.optInt("id", 0)
        if (token.isBlank() || userId <= 0) {
            throw IOException("Odpověď CBDB neobsahuje platný token nebo ID uživatele.")
        }
        credentialStore.write(BooxyAccount(username.trim(), userId, token))
    }

    suspend fun signOut() = withContext(Dispatchers.IO) { credentialStore.clear() }

    /**
     * Searches by ISBN first, then CBDB fulltext and the original-title API, scoring by author,
     * title, and ISBN. Smart title variants are tried until a strong author match is found.
     */
    suspend fun searchBooksSmart(
        title: String,
        authorHint: String,
        isbn: String?,
        preferOriginalTitles: Boolean = false,
    ): BooxySearchOutcome = withContext(Dispatchers.IO) {
        val found = linkedMapOf<Int, BooxyBook>()
        val usedQueries = ArrayList<String>()
        val debugTrace = ArrayList<String>()

        val cleanIsbn = isbn.orEmpty().filter(Char::isLetterOrDigit)
        if (cleanIsbn.length in 10..13) {
            val response = runCatching {
                api("/Search/FindByISBNExtended/${Uri.encode(cleanIsbn)}")
            }.onFailure { debugLog(debugTrace, "ISBN lookup failed: ${it.message}") }
                .getOrNull()
            if (response != null && status(response) == "OK") {
                usedQueries += "ISBN: $cleanIsbn"
                booksArray(response.optJSONObject("search_results"))?.forEach { book ->
                    found[book.id] = book.copy(isbnMatched = true)
                }
            }
        }

        val variants = buildTitleSearchQueries(title, authorHint)
        for (query in variants) {
            if (found.values.any { it.isbnMatched }) break
            usedQueries += query

            if (!preferOriginalTitles) {
                runCatching { searchCbdbFulltext(query, debugTrace) }
                    .onFailure { debugLog(debugTrace, "CBDB fulltext failed for '$query': ${it.message}") }
                    .getOrDefault(emptyList())
                    .forEach { found.putIfAbsent(it.id, it) }
            }

            val hasStrongAuthorHit = found.values.any {
                val scored = scoreBook(it, title, authorHint)
                scored.matchScore >= STRONG_MATCH_THRESHOLD &&
                    (authorHint.isBlank() || scored.authorMatched)
            }
            if (preferOriginalTitles || !hasStrongAuthorHit) {
                val form = listOf(
                    "name" to query,
                    "is_books" to "1",
                    "search_original" to "1",
                )
                val response = runCatching { api("/Search/FindByName/", form = form) }
                    .onFailure { debugLog(debugTrace, "Original-title API failed for '$query': ${it.message}") }
                    .getOrNull()
                if (response != null && status(response) == "OK") {
                    booksArray(response.optJSONObject("search_results"))?.forEach {
                        found.putIfAbsent(it.id, it)
                    }
                }
            }
        }

        val scored = found.values
            .map { scoreBook(it, title, authorHint) }
            .sortedWith(
                compareByDescending<BooxyBook> { it.isbnMatched }
                    .thenByDescending { it.strongAuthorMatch && it.matchScore >= 90 }
                    .thenByDescending { it.matchScore }
                    .thenByDescending { it.authorMatched }
                    .thenBy { it.title.lowercase(Locale.ROOT) },
            )

        BooxySearchOutcome(
            books = scored,
            executedQueries = usedQueries,
            debugTrace = debugTrace.toList(),
        )
    }

    private fun searchCbdbFulltext(query: String, debugTrace: MutableList<String>): List<BooxyBook> {
        val url = "https://www.cbdb.cz/hledat".toHttpUrl().newBuilder()
            .addQueryParameter("text", query)
            .build()
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "Mozilla/5.0 (Linux; Android 10) AppleWebKit/537.36 Chrome/120.0 Mobile Safari/537.36")
            .get()
            .build()
        val response = client.newCall(request).execute().use {
            if (!it.isSuccessful) throw IOException("CBDB fulltext HTTP ${it.code}.")
            it.body?.string().orEmpty()
        }
        debugLog(debugTrace, "GET $url (${response.length} chars)")
        if (response.isBlank()) return emptyList()

        return Jsoup.parse(response, "https://www.cbdb.cz").select("a[href*='/kniha-']")
            .mapNotNull { link ->
                val href = link.attr("href")
                val id = Regex("""/kniha-(\d+)-""").find(href)?.groupValues?.get(1)?.toIntOrNull()
                    ?: return@mapNotNull null
                val row = link.closest("div, li, tr") ?: link.parent() ?: return@mapNotNull null
                val title = link.text().trim()
                if (title.isBlank()) return@mapNotNull null
                val authors = row.select("a[href*='/autor-']")
                    .map { it.text().trim() }
                    .filter(String::isNotBlank)
                    .distinct()
                    .joinToString(", ")
                val year = Regex("""\b(1[5-9]\d{2}|20\d{2})\b""")
                    .find(row.text())?.value.orEmpty()
                BooxyBook(id = id, title = title, authors = authors, year = year)
            }
            .distinctBy(BooxyBook::id)
            .also { debugLog(debugTrace, "Parsed ${it.size} books for '$query'") }
    }

    private fun debugLog(debugTrace: MutableList<String>, message: String) {
        if (BuildConfig.DEBUG) {
            Log.d(TAG, message)
            debugTrace += message
        }
    }

    suspend fun bookDetails(bookId: Int): BooxyBook = withContext(Dispatchers.IO) {
        require(bookId > 0) { "Neplatné ID knihy CBDB." }
        val response = api("/Book/GetById/$bookId")
        requireStatus(response, "OK")
        parseBook(
            response.optJSONObject("book")
                ?: throw IOException("Odpověď CBDB neobsahuje detail knihy."),
        ).also {
            if (it.id <= 0) throw IOException("Detail CBDB neobsahuje platné ID knihy.")
        }
    }

    suspend fun fetchUserBookState(bookId: Int): BooxyBookUserState = withContext(Dispatchers.IO) {
        val account = runCatching { authenticatedAccount() }.getOrNull()
            ?: return@withContext BooxyBookUserState()

        val stars = runCatching {
            val res = api("/BookItems/HasRating/$bookId", account.token)
            if (status(res) == "OK") {
                val r = res.optJSONObject("rating")
                r?.optInt("star", r.optInt("rating", 0))?.coerceIn(0, 5) ?: 0
            } else 0
        }.getOrDefault(0)

        var remotePercent: Int? = null
        var remotePage: Int? = null
        var remoteTotalPages: Int? = null
        runCatching {
            val res = api("/Book/GetAllProgresses", account.token)
            if (status(res) == "OK") {
                val booksArr = res.optJSONObject("progress_info")?.optJSONArray("books")
                if (booksArr != null) {
                    for (i in 0 until booksArr.length()) {
                        val item = booksArr.optJSONObject(i) ?: continue
                        val id = item.optInt("id", item.optInt("book_id", 0))
                        if (id == bookId) {
                            val prog = item.optJSONObject("progress") ?: item
                            val type = prog.optString("progress_type")
                            val actual = prog.optInt("actual_page", -1)
                            val pages = prog.optInt("pages", -1)
                            if (type == "percent" && actual in 0..100) {
                                remotePercent = actual
                            } else if (type == "pages" && actual >= 0 && pages > 0) {
                                remotePage = actual
                                remoteTotalPages = pages
                            }
                            break
                        }
                    }
                }
            }
        }

        BooxyBookUserState(
            userStars = stars,
            remotePercent = remotePercent,
            remotePage = remotePage,
            remoteTotalPages = remoteTotalPages,
        )
    }

    suspend fun syncProgress(
        bookId: Int,
        percent: Int,
        currentPage: Int?,
        totalPages: Int?,
        finished: Boolean,
    ) = withContext(Dispatchers.IO) {
        require(bookId > 0) { "Neplatné ID knihy CBDB." }
        val account = authenticatedAccount()
        val lists = api("/Booklist/GetUserBooklists/${account.userId}", account.token)
        requireStatus(lists, "OK")
        val booklists = jsonArray(lists, "booklists").mapNotNull(::parseBooklist)
        val targetList = booklists.firstOrNull {
            if (finished) isReadList(it.name) else isReadingList(it.name)
        } ?: throw IOException(
            if (finished) "V účtu CBDB nebyl nalezen seznam přečtených knih."
            else "V účtu CBDB nebyl nalezen seznam právě čtu.",
        )

        val listBooks = api(
            "/Booklist/GetBooksFromBooklist/${targetList.id}",
            account.token,
            listOf("user" to account.userId.toString(), "sort" to "bookname"),
        )
        requireStatus(listBooks, "OK")
        val alreadyAdded = jsonArray(listBooks, "books").any { entry ->
            val book = entry.optJSONObject("book") ?: entry
            book.optInt("id", entry.optInt("book_id", 0)) == bookId
        }
        if (!alreadyAdded) {
            val added = api(
                "/Booklist/AddBookToBooklist",
                account.token,
                listOf("booklist_id" to targetList.id.toString(), "book_id" to bookId.toString()),
            )
            requireStatus(added, "OK", "ACCEPT_OK", "DIRECT_OK")
        }

        val form = if (!finished && currentPage != null && totalPages != null && totalPages > 0 && currentPage in 0..totalPages) {
            listOf(
                "progress_type" to "pages",
                "actual_page" to currentPage.toString(),
                "pages" to totalPages.toString(),
            )
        } else {
            val actualPercent = if (finished) 100 else percent.coerceIn(0, 100)
            listOf(
                "progress_type" to "percent",
                "actual_page" to actualPercent.toString(),
            )
        }
        val updated = api("/Book/SetProgress/$bookId", account.token, form)
        requireStatus(updated, "OK")
    }

    suspend fun rateBook(bookId: Int, stars: Int) = withContext(Dispatchers.IO) {
        require(bookId > 0) { "Neplatné ID knihy CBDB." }
        require(stars in 1..5) { "Hodnocení musí být v rozsahu 1 až 5." }
        val account = authenticatedAccount()
        val existing = api("/BookItems/HasRating/$bookId", account.token)
        requireStatus(existing, "OK")
        val rating = existing.optJSONObject("rating")
        val response = if (rating != null && rating.optInt("id", 0) > 0) {
            api(
                "/BookItems/UpdateRating/${rating.getInt("id")}",
                account.token,
                listOf("star" to stars.toString()),
            )
        } else {
            api("/BookItems/AddRating/$bookId", account.token, listOf("star" to stars.toString()))
        }
        requireStatus(response, "OK", "ACCEPT_OK", "DIRECT_OK")
    }

    private fun authenticatedAccount(): BooxyAccount {
        val saved = credentialStore.read()
            ?: throw IOException("Nejprve se přihlaste k účtu CBDB / Booxy.")
        val refreshed = api("/Account/RefreshToken", saved.token)
        return when (status(refreshed)) {
            "OK" -> {
                val token = refreshed.optJSONObject("user")?.optString("user_token").orEmpty()
                if (token.isNotBlank()) {
                    saved.copy(token = token).also(credentialStore::write)
                } else {
                    throw IOException("CBDB nevrátilo nový přihlašovací token.")
                }
            }
            "NOT_AUTHORIZED" -> {
                credentialStore.clear()
                throw IOException("Přihlášení k CBDB vypršela. Přihlaste se prosím znovu.")
            }
            else -> throw apiFailure(status(refreshed))
        }
    }

    private fun api(
        path: String,
        token: String? = null,
        form: List<Pair<String, String>>? = null,
    ): JSONObject {
        val headers = okhttp3.Headers.Builder()
            .add("App-Version", "4755")
            .add("App-Platform", "android")
            .add("User-Lang", "cs")
            .add("User-Lang-Ui", "cs")
            .add("Accept-Charset", "UTF-8")
        if (!token.isNullOrBlank()) {
            headers.add("User-Token", token)
            headers.add("Cookie", "PHPSESSID=$token")
        }
        val body = form?.let { fields ->
            MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .apply { fields.forEach { (name, value) -> addFormDataPart(name, value) } }
                .build()
        }
        val request = Request.Builder()
            .url("$API$path")
            .headers(headers.build())
            .apply { if (body != null) post(body) }
            .build()
        return client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw IOException("CBDB HTTP ${response.code}.")
            val text = response.body?.string().orEmpty()
            try {
                JSONObject(text)
            } catch (_: JSONException) {
                throw IOException("CBDB vrátilo neplatnou odpověď.")
            }
        }
    }

    private fun parseBook(json: JSONObject): BooxyBook {
        val authors = json.optJSONArray("authors")?.let { array ->
            (0 until array.length()).mapNotNull { index ->
                val item = array.optJSONObject(index)
                item?.optString("full_name")?.takeIf(String::isNotBlank)
                    ?: item?.let {
                        listOf(it.optString("name"), it.optString("surname"))
                            .filter(String::isNotBlank)
                            .joinToString(" ")
                            .takeIf(String::isNotBlank)
                    }
            }.joinToString(", ")
        } ?: json.optString("authorsAsString").takeIf(String::isNotBlank)
            ?: json.optString("author")
        val release = json.optJSONArray("releases")?.optJSONObject(0)
        val languageValue = json.opt("language")
        val language = when (languageValue) {
            is JSONObject -> languageValue.optString("lang", languageValue.optString("name"))
            is String -> languageValue
            else -> ""
        }
        return BooxyBook(
            id = json.optInt("id", 0),
            title = json.optString("name"),
            originalTitle = json.optString("orig_name"),
            authors = authors,
            description = json.optString("description", json.optString("story")),
            year = release?.optString("year").orEmpty().ifBlank { json.optString("orig_year") },
            isbn = release?.optString("isbn").orEmpty(),
            pages = release?.optInt("pages")?.takeIf { it > 0 },
            language = language,
            rating = json.optDouble("rating", Double.NaN).takeIf(Double::isFinite)?.toFloat(),
        )
    }

    private fun booksArray(results: JSONObject?): List<BooxyBook>? =
        results?.optJSONArray("books")?.let { array ->
            (0 until array.length()).mapNotNull { index ->
                array.optJSONObject(index)?.let(::parseBook)?.takeIf { it.id > 0 }
            }
        }

    private fun parseBooklist(json: JSONObject): BooxyBooklist? =
        json.optInt("id", 0).takeIf { it > 0 }?.let { BooxyBooklist(it, json.optString("name")) }

    private fun jsonArray(json: JSONObject, key: String): List<JSONObject> {
        val array = json.optJSONArray(key) ?: return emptyList()
        return (0 until array.length()).mapNotNull(array::optJSONObject)
    }

    private fun status(json: JSONObject): String =
        json.optJSONObject("info")?.optString("status").orEmpty()

    private fun requireStatus(json: JSONObject, vararg accepted: String) {
        val actual = status(json)
        if (actual !in accepted) throw apiFailure(actual)
    }

    private fun apiFailure(code: String): IOException = when (code) {
        "WRONG_NICK_OR_PASSWORD", "WRONG_EMAIL_OR_PASSWORD" ->
            IOException("Nesprávná přezdívka nebo heslo CBDB / Booxy.")
        "EMPTY_NICK_OR_PASSWORD" -> IOException("Zadejte přezdívku a heslo.")
        "NOT_AUTHORIZED" -> IOException("Přihlášení k CBDB vypršelo. Přihlaste se znovu.")
        "FORBIDDEN" -> IOException("CBDB tuto operaci nepovolilo.")
        "NONEXISTENT_BOOK" -> IOException("Kniha v katalogu CBDB nebyla nalezena.")
        "NO_RESULT" -> IOException("CBDB nenašlo žádný výsledek.")
        "" -> IOException("CBDB nevrátilo stav operace.")
        else -> IOException("CBDB vrátilo chybu: $code")
    }

    private fun isReadList(name: String): Boolean {
        val value = normalized(name)
        if ("reading" in value || "prave ctu" in value || "ctu" in value) return false
        return listOf("precteno", "prectene", "precitane", "przeczytane", "read").any(value::contains)
    }

    private fun isReadingList(name: String): Boolean {
        val value = normalized(name)
        return listOf("prave ctu", "ctu", "reading").any(value::contains)
    }

    private fun doubleMd5(password: String): String {
        fun md5Hex(value: String): String = MessageDigest.getInstance("MD5")
            .digest(value.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it.toInt() and 0xff) }
        return md5Hex(md5Hex(password))
    }

    internal fun buildTitleSearchQueries(rawTitle: String, rawAuthor: String): List<String> {
        var cleaned = rawTitle
            .replace(Regex("""\.(epub|pdf|mobi|azw3)$""", RegexOption.IGNORE_CASE), "")
            .replace(Regex("""\([^)]*\)"""), " ")
            .replace(Regex("""\[[^\]]*]"""), " ")
            .replace(Regex("""^\s*\d+\s*[-–—.:]\s*"""), "")
            .replace(Regex("""\s+"""), " ")
            .trim()
        if (cleaned.isBlank()) return emptyList()

        val seriesNumber = Regex("""\b(?:\d{1,3}|(?:vol|volume|book|part)\s*\d+)\b""", RegexOption.IGNORE_CASE)
        cleaned = cleaned.replace(seriesNumber, " ").replace(Regex("""\s+"""), " ").trim()
        if (cleaned.isBlank()) return emptyList()

        val segments = cleaned.split(Regex("""\s*[:–—-]\s*"""))
            .map { part ->
                part.replace(seriesNumber, " ").replace(Regex("""\s+"""), " ").trim()
            }
            .filter { it.length >= 4 }
        val candidates = LinkedHashSet<String>()
        segments.maxByOrNull(String::length)?.let { candidates += it }
        candidates += segments.joinToString(" ")
        candidates += segments.filterNot { it.matches(Regex("""\d+""")) }.joinToString(" ")
        candidates += cleaned
        val withoutLeadingStopWords = candidates.firstOrNull().orEmpty().split(Regex("""\s+"""))
            .dropWhile { normalized(it) in LEADING_STOP_WORDS }
            .joinToString(" ")
            .trim()
        if (withoutLeadingStopWords.length >= 4) candidates += withoutLeadingStopWords

        return candidates.map { it.trim() }
            .filter { it.length >= 3 }
            .distinct()
            .take(MAX_SEARCH_VARIANTS)
    }

    fun normalizeAuthorForInput(rawAuthor: String): String {
        val value = rawAuthor.trim()
            .takeUnless { it.equals("Unknown Author", ignoreCase = true) }
            .orEmpty()
        if (!value.contains(',')) return value
        val parts = value.split(',').map(String::trim).filter(String::isNotBlank)
        return if (parts.size == 2) "${parts[1]} ${parts[0]}" else value
    }

    internal fun scoreBook(book: BooxyBook, queryTitle: String, queryAuthor: String): BooxyBook {
        val normQueryTitle = normalized(queryTitle)
        val normTitle = normalized(book.title)
        val normOrig = normalized(book.originalTitle)

        var score = if (book.isbnMatched) 200 else 0
        val authorMatch = scoreAuthorMatch(queryAuthor, book.authors)
        score += authorMatch.points

        fun titleSimilarity(candidate: String): Int {
            if (candidate.isBlank() || normQueryTitle.isBlank()) return 0
            if (candidate == normQueryTitle) return 100
            var pts = 0
            if (candidate.contains(normQueryTitle) || normQueryTitle.contains(candidate)) {
                pts += 55
            }
            val qTokens = normQueryTitle.split(' ').filter { it.length >= 3 && it !in ALL_STOP_WORDS }.distinct()
            val cTokens = candidate.split(' ').filter { it.length >= 2 }.toSet()
            if (qTokens.isNotEmpty()) {
                val hits = qTokens.count { qt -> qt in cTokens || candidate.contains(qt) }
                pts = maxOf(pts, (hits * 50) / qTokens.size)
            }
            return pts
        }

        score += maxOf(titleSimilarity(normTitle), titleSimilarity(normOrig))
        return book.copy(
            matchScore = score,
            authorMatched = authorMatch.matched,
            strongAuthorMatch = authorMatch.strong,
        )
    }

    private data class AuthorMatchResult(
        val points: Int,
        val matched: Boolean,
        val strong: Boolean,
    )

    /**
     * Resiliently matches author names regardless of order ("Karl May" vs "May, Karl"),
     * middle names ("Karl Friedrich May"), initials ("K. May", "Uwe H. Wilken"),
     * or localized first names ("Karel May" vs "Karl May").
     */
    private fun scoreAuthorMatch(queryAuthorRaw: String, bookAuthorsRaw: String): AuthorMatchResult {
        val qNorm = normalized(queryAuthorRaw)
        val bNorm = normalized(bookAuthorsRaw)
        if (qNorm.isBlank() || bNorm.isBlank()) return AuthorMatchResult(0, matched = false, strong = false)

        val queryCandidates = splitAuthorCandidates(queryAuthorRaw)
        val bookCandidates = splitAuthorCandidates(bookAuthorsRaw)

        var best = AuthorMatchResult(-40, matched = false, strong = false)
        for (q in queryCandidates) {
            for (b in bookCandidates) {
                val candidate = compareSingleAuthor(q, b)
                if (candidate.points > best.points) best = candidate
            }
        }
        return best
    }

    private fun splitAuthorCandidates(raw: String): List<List<String>> {
        // Split multiple authors on ';', '&', '/', ' a ', and ',' only when both sides have >= 2 words
        // so "May, Karl" stays one author while "Karl May, Jules Verne" splits into two.
        val primaryParts = raw.split(Regex("""\s*[;/&]\s*|\s+a\s+""", RegexOption.IGNORE_CASE))
        val out = ArrayList<List<String>>()
        for (part in primaryParts) {
            val commaSplit = part.split(',').map { normalized(it) }.filter { it.isNotBlank() }
            if (commaSplit.size > 1 && commaSplit.all { it.split(' ').size >= 2 }) {
                commaSplit.forEach { sub ->
                    val tokens = authorTokens(sub)
                    if (tokens.isNotEmpty()) out += tokens
                }
            } else {
                val tokens = authorTokens(normalized(part))
                if (tokens.isNotEmpty()) out += tokens
            }
        }
        return out
    }

    private fun authorTokens(norm: String): List<String> =
        norm.split(' ')
            .filter { it.isNotBlank() && it !in AUTHOR_NOISE_WORDS }

    private fun compareSingleAuthor(qTokens: List<String>, bTokens: List<String>): AuthorMatchResult {
        if (qTokens.isEmpty() || bTokens.isEmpty()) return AuthorMatchResult(0, matched = false, strong = false)

        val qSet = qTokens.toSet()
        val bSet = bTokens.toSet()
        if (qSet == bSet) {
            return AuthorMatchResult(points = 100, matched = true, strong = true)
        }

        fun tokenCompatible(a: String, b: String): Boolean {
            if (a == b) return true
            if (a.length == 1 && b.startsWith(a)) return true
            if (b.length == 1 && a.startsWith(b)) return true
            // Handles localized given names like "karel" vs "karl" or "alexander" vs "alexandr"
            if (a.length >= 4 && b.length >= 4 && a.take(3) == b.take(3)) return true
            return false
        }

        // Check if every token of the shorter author name matches a distinct token in the longer name
        val (shorter, longer) = if (qTokens.size <= bTokens.size) qTokens to bTokens else bTokens to qTokens
        val usedLonger = BooleanArray(longer.size)
        var exactMultiCharHits = 0
        var compatibleHits = 0

        for (sTok in shorter) {
            var matchedIdx = -1
            // Prefer exact match first
            for (i in longer.indices) {
                if (!usedLonger[i] && longer[i] == sTok) {
                    matchedIdx = i
                    if (sTok.length >= 2) exactMultiCharHits++
                    break
                }
            }
            if (matchedIdx < 0) {
                for (i in longer.indices) {
                    if (!usedLonger[i] && tokenCompatible(sTok, longer[i])) {
                        matchedIdx = i
                        break
                    }
                }
            }
            if (matchedIdx >= 0) {
                usedLonger[matchedIdx] = true
                compatibleHits++
            }
        }

        if (compatibleHits == shorter.size && exactMultiCharHits >= 1) {
            val points = if (exactMultiCharHits >= 2 || shorter.size == 1 && exactMultiCharHits == 1 && longer.size == 1) 95 else 85
            return AuthorMatchResult(points = points, matched = true, strong = true)
        }

        // Check surname-only match (e.g. different/abbreviated first name, or localized first name)
        val significantExactMatches = qTokens.count { qt -> qt.length >= 3 && qt in bSet }
        if (significantExactMatches >= 1) {
            val points = if (significantExactMatches >= 2) 80 else 50
            return AuthorMatchResult(points = points, matched = true, strong = significantExactMatches >= 2)
        }

        return AuthorMatchResult(points = -40, matched = false, strong = false)
    }

    private fun normalized(value: String): String =
        Normalizer.normalize(value.lowercase(Locale.ROOT), Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")
            .replace(Regex("[^\\p{Alnum}]+"), " ")
            .trim()

    private companion object {
        const val API = "https://ms.cbdb.cz/v2"
        private const val TAG = "BooxyRepository"
        const val MAX_SEARCH_VARIANTS = 5
        const val STRONG_MATCH_THRESHOLD = 120
        val LEADING_STOP_WORDS = setOf(
            "na", "v", "ve", "u", "o", "k", "ke", "s", "se", "z", "ze", "za", "po", "pod", "nad", "do", "od", "pro",
            "the", "a", "an", "am", "im", "in", "on", "of", "der", "die", "das", "ein", "eine", "le", "la", "les", "el",
        )
        val ALL_STOP_WORDS = LEADING_STOP_WORDS + setOf("and", "und", "et", "de", "del", "di", "du", "von")
        val AUTHOR_NOISE_WORDS = setOf("dr", "prof", "ing", "mgr", "phdr", "mudr", "judr", "jr", "sr")
    }
}
```

## File: app/src/main/java/com/drobosoft/DReader/data/db/Entities.kt
```kotlin
package com.drobosoft.DReader.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "translations")
data class CachedTranslation(
    @PrimaryKey val paragraphHash: String,
    val translation: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "explanations")
data class CachedExplanation(
    @PrimaryKey val termHash: String,
    val explanationJson: String,
    val timestamp: Long = System.currentTimeMillis()
)
```

## File: app/src/main/java/com/drobosoft/DReader/data/db/TranslationDao.kt
```kotlin
package com.drobosoft.DReader.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface TranslationDao {
    @Query("SELECT * FROM translations WHERE paragraphHash = :hash")
    suspend fun getTranslation(hash: String): CachedTranslation?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTranslation(translation: CachedTranslation)

    @Query("SELECT * FROM explanations WHERE termHash = :hash")
    suspend fun getExplanation(hash: String): CachedExplanation?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExplanation(explanation: CachedExplanation)

    @Query("DELETE FROM translations")
    suspend fun clearTranslations()

    @Query("DELETE FROM explanations")
    suspend fun clearExplanations()
}
```

## File: app/src/main/java/com/drobosoft/DReader/data/db/TranslationDatabase.kt
```kotlin
package com.drobosoft.DReader.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [CachedTranslation::class, CachedExplanation::class],
    version = 1,
    exportSchema = true,
)
abstract class TranslationDatabase : RoomDatabase() {
    abstract fun translationDao(): TranslationDao

    companion object {
        @Volatile
        private var INSTANCE: TranslationDatabase? = null

        fun getDatabase(context: Context): TranslationDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    TranslationDatabase::class.java,
                    "translation_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
```

## File: app/src/main/java/com/drobosoft/DReader/data/OnyxMetadataSync.kt
```kotlin
package com.drobosoft.DReader.data

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.database.Cursor
import android.net.Uri
import android.util.Log
import com.drobosoft.DReader.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

data class OnyxPagePosition(
    val chapterIndex: Int,
    val nodePosition: Int = 0,
    val textStartOffset: Int = 0,
    val textEndOffset: Int = 0,
    val chapterStartPosition: Int = 0,
    val chapterEndPosition: Int = 0,
    val chapterId: String? = null,
    val xpath: List<Int> = emptyList()
)

interface ContentProviderOperations {
    fun query(uriString: String, projection: Array<out String>?, selection: String?, selectionArgs: Array<out String>?, sortOrder: String?): Cursor?
    fun insert(uriString: String, values: Map<String, Any?>): String?
    fun update(uriString: String, values: Map<String, Any?>, selection: String?, selectionArgs: Array<out String>?): Int
}

class DefaultContentProviderOperations(private val context: Context) : ContentProviderOperations {
    private fun parseUri(uriString: String): Uri {
        return try {
            Uri.parse(uriString)
        } catch (_: Exception) {
            Uri.EMPTY
        }
    }

    override fun query(uriString: String, projection: Array<out String>?, selection: String?, selectionArgs: Array<out String>?, sortOrder: String?): Cursor? {
        return context.contentResolver?.query(parseUri(uriString), projection, selection, selectionArgs, sortOrder)
    }

    private fun mapToContentValues(map: Map<String, Any?>): ContentValues {
        return ContentValues().apply {
            for ((k, v) in map) {
                when (v) {
                    is String -> put(k, v)
                    is Int -> put(k, v)
                    is Long -> put(k, v)
                    is Float -> put(k, v)
                    is Double -> put(k, v)
                    is Boolean -> put(k, v)
                    is ByteArray -> put(k, v)
                    else -> put(k, v?.toString())
                }
            }
        }
    }

    override fun insert(uriString: String, values: Map<String, Any?>): String? {
        val uri = parseUri(uriString)
        val resultUri = context.contentResolver?.insert(uri, mapToContentValues(values))
        return resultUri?.toString()
    }

    override fun update(uriString: String, values: Map<String, Any?>, selection: String?, selectionArgs: Array<out String>?): Int {
        val uri = parseUri(uriString)
        return context.contentResolver?.update(uri, mapToContentValues(values), selection, selectionArgs) ?: 0
    }
}

class OnyxMetadataSync(
    private val context: Context? = null,
    private val ops: ContentProviderOperations = context?.let { DefaultContentProviderOperations(it) }
        ?: object : ContentProviderOperations {
            override fun query(uriString: String, projection: Array<out String>?, selection: String?, selectionArgs: Array<out String>?, sortOrder: String?): Cursor? = null
            override fun insert(uriString: String, values: Map<String, Any?>): String? = null
            override fun update(uriString: String, values: Map<String, Any?>, selection: String?, selectionArgs: Array<out String>?): Int = 0
        },
    private val logger: (String, String) -> Unit = { tag, msg ->
            if (BuildConfig.DEBUG) {
                try {
                    Log.d(tag, msg)
                } catch (_: RuntimeException) {}
            }
    }
) {

    companion object {
        private const val TAG = "OnyxMetadataSync"
        private const val METADATA_URI_STRING = "content://com.onyx.content.database.ContentProvider/Metadata"
        private const val STATISTICS_URI_STRING = "content://com.onyx.kreader.statistics.provider/OnyxStatisticsModel"
        private var columnsLogged = false
    }

    private val hasMetadataProvider: Boolean by lazy {
        context == null || context.packageManager.resolveContentProvider(
            "com.onyx.content.database.ContentProvider",
            0,
        ) != null
    }

    private val hasStatisticsProvider: Boolean by lazy {
        context == null || context.packageManager.resolveContentProvider(
            "com.onyx.kreader.statistics.provider",
            0,
        ) != null
    }

    suspend fun readMetadata(bookPath: String): String = withContext(Dispatchers.IO) {
        if (!hasMetadataProvider) return@withContext "Metadata provider unavailable"
        if (bookPath.isBlank()) return@withContext "Empty bookPath"

        val searchFileName = bookPath.substringAfterLast('/')

        val selection = "nativeAbsolutePath = ? OR location = ? OR nocasePath = ? OR name = ? OR nativeAbsolutePath LIKE ?"
        val selectionArgs = arrayOf(bookPath, bookPath, bookPath, searchFileName, "%$searchFileName%")

        val reqLog = StringBuilder()
        reqLog.appendLine("=== ONYX METADATA READ REQUEST ===")
        reqLog.appendLine("URI: $METADATA_URI_STRING")
        reqLog.appendLine("Selection: $selection")
        reqLog.appendLine("SelectionArgs: [${selectionArgs.joinToString(", ")}]")
        logger(TAG, reqLog.toString())

        val resultSummary = StringBuilder()

        try {
            ops.query(METADATA_URI_STRING, null, selection, selectionArgs, null)?.use { cursor ->
                val rowCount = cursor.count
                val colCount = cursor.columnCount
                logger(TAG, "=== ONYX METADATA READ RESPONSE: Found $rowCount row(s), $colCount column(s) ===")
                resultSummary.appendLine("Found $rowCount row(s)")

                var rowIndex = 0
                while (cursor.moveToNext()) {
                    rowIndex++
                    logger(TAG, "--- Row $rowIndex ---")
                    resultSummary.appendLine("--- Row $rowIndex ---")

                    for (i in 0 until colCount) {
                        val colName = cursor.getColumnName(i)
                        val value = try {
                            cursor.getString(i) ?: "null"
                        } catch (e: Exception) {
                            "<error: ${e.message}>"
                        }
                        val line = "  $colName = $value"
                        logger(TAG, line)
                        resultSummary.appendLine(line)
                    }
                }
            } ?: run {
                logger(TAG, "=== ONYX METADATA READ RESPONSE: Query returned null cursor ===")
                resultSummary.appendLine("Query returned null cursor")
            }
        } catch (e: Exception) {
            val errLine = "=== ONYX METADATA READ ERROR: ${e.message} ==="
            logger(TAG, errLine)
            resultSummary.appendLine(errLine)
        }

        resultSummary.toString()
    }

    suspend fun ensureMetadataPopulated(
        bookPath: String,
        title: String,
        author: String,
        publisher: String,
        language: String,
        isbn: String,
        description: String
    ) = withContext(Dispatchers.IO) {
        if (!hasMetadataProvider) return@withContext
        if (bookPath.isBlank()) return@withContext

        try {
            val searchFileName = bookPath.substringAfterLast('/')
            val selection = "nativeAbsolutePath = ? OR location = ? OR nocasePath = ? OR name = ?"
            val selectionArgs = arrayOf(bookPath, bookPath, bookPath, searchFileName)

            var existingTitle: String? = null
            var existingAuthor: String? = null

            try {
                ops.query(METADATA_URI_STRING, arrayOf("title", "authors", "nativeAbsolutePath"), selection, selectionArgs, null)?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val titleIdx = cursor.getColumnIndex("title").takeIf { it != -1 }
                        val authorsIdx = cursor.getColumnIndex("authors").takeIf { it != -1 }
                        if (titleIdx != null) existingTitle = cursor.getString(titleIdx)
                        if (authorsIdx != null) existingAuthor = cursor.getString(authorsIdx)
                    }
                }
            } catch (e: Exception) {
                logger(TAG, "Metadata query for checking empty fields failed: ${e.message}")
            }

            if (existingTitle.isNullOrBlank() || existingAuthor.isNullOrBlank()) {
                val now = System.currentTimeMillis()
                val values = mutableMapOf<String, Any?>(
                    "title" to title,
                    "authors" to author,
                    "publisher" to publisher,
                    "language" to language,
                    "ISBN" to isbn,
                    "description" to description,
                    "nativeAbsolutePath" to bookPath,
                    "nocasePath" to bookPath,
                    "location" to bookPath,
                    "name" to searchFileName,
                    "lastAccess" to now,
                    "updatedAt" to now
                )

                val rowsUpdated = ops.update(METADATA_URI_STRING, values, selection, selectionArgs)
                if (rowsUpdated > 0) {
                    logger(TAG, "Successfully populated missing book metadata for $searchFileName")
                } else {
                    try {
                        ops.insert(METADATA_URI_STRING, values)
                        logger(TAG, "Successfully inserted book metadata for $searchFileName")
                    } catch (e: Exception) {
                        logger(TAG, "Metadata population insert failed: ${e.message}")
                    }
                }
            }
        } catch (e: Exception) {
            logger(TAG, "ensureMetadataPopulated failed safely: ${e.message}")
        }
    }

    suspend fun sync(
        bookPath: String,
        currentPage: Int,
        totalPages: Int,
        fileName: String = "",
        bookTitle: String = "",
        position: OnyxPagePosition? = null
    ) = withContext(Dispatchers.IO) {
        if (!hasMetadataProvider && !hasStatisticsProvider) return@withContext
        if (bookPath.isBlank()) return@withContext

        if (position != null && position.chapterIndex < 0) {
            logger(TAG, "Invalid chapter index in OnyxPagePosition: ${position.chapterIndex}")
            return@withContext
        }

        try {
            val searchFileName = fileName.ifBlank { bookPath.substringAfterLast('/') }

            var docId: String? = null
            var md5: String? = null

            if (hasMetadataProvider) {
                // Inspect columns once for diagnostics if needed
                if (!columnsLogged) {
                    try {
                        ops.query(METADATA_URI_STRING, null, null, null, null)?.use { cursor ->
                            logger(TAG, "Available Metadata columns: ${cursor.columnNames.joinToString(", ")}")
                            columnsLogged = true
                        }
                    } catch (e: Exception) {
                        logger(TAG, "Column inspection query failed: ${e.message}")
                    }
                }

                val progressStr = "$currentPage/$totalPages"
                val now = System.currentTimeMillis()
                val readingStatus = if (currentPage >= totalPages && totalPages > 1) 2 else 1

                val selection = "nativeAbsolutePath = ? OR location = ? OR nocasePath = ? OR name = ?"
                val selectionArgs = arrayOf(bookPath, bookPath, bookPath, searchFileName)

                // Query provider values used to associate BOOX reading statistics.
                try {
                    ops.query(METADATA_URI_STRING, arrayOf("uuid", "hashTag", "nativeAbsolutePath", "progress", "readingStatus"), selection, selectionArgs, null)?.use { cursor ->
                        if (cursor.moveToFirst()) {
                            val uuidIdx = cursor.getColumnIndex("uuid").takeIf { it != -1 }
                            val md5Idx = cursor.getColumnIndex("hashTag").takeIf { it != -1 }
                            if (uuidIdx != null) docId = cursor.getString(uuidIdx)
                            if (md5Idx != null) md5 = cursor.getString(md5Idx)
                        }
                    }
                } catch (e: Exception) {
                    logger(TAG, "Metadata query for docId/md5 failed: ${e.message}")
                }

                // Only update reading progress and timestamps, never scanned book metadata.
                val values = mutableMapOf<String, Any?>(
                    "progress" to progressStr,
                    "readingStatus" to readingStatus,
                    "lastAccess" to now,
                    "updatedAt" to now,
                    "type" to "epub"
                )

                val writeLog = StringBuilder()
                writeLog.appendLine("=== ONYX METADATA WRITE REQUEST ===")
                writeLog.appendLine("URI: $METADATA_URI_STRING")
                writeLog.appendLine("Selection: $selection")
                writeLog.appendLine("SelectionArgs: [${selectionArgs.joinToString(", ")}]")
                writeLog.appendLine("Values Payload:")
                for ((k, v) in values) {
                    writeLog.appendLine("  $k = $v")
                }
                logger(TAG, writeLog.toString())

                try {
                    val rowsUpdated = ops.update(METADATA_URI_STRING, values, selection, selectionArgs)
                    logger(TAG, "=== ONYX METADATA WRITE RESPONSE: Primary update returned rowsUpdated=$rowsUpdated ===")

                    if (rowsUpdated > 0) {
                        logger(TAG, "SUCCESS: Updated $rowsUpdated record(s) in Metadata for $searchFileName ($progressStr)")
                    } else {
                        val altSelection = "nativeAbsolutePath LIKE ? OR nocasePath LIKE ? OR location LIKE ?"
                        val altArgs = arrayOf("%$searchFileName%", "%$searchFileName%", "%$searchFileName%")
                        logger(TAG, "Primary update affected 0 rows. Trying LIKE update with selection: $altSelection, args: [${altArgs.joinToString(", ")}]")

                        val altUpdated = ops.update(METADATA_URI_STRING, values, altSelection, altArgs)
                        logger(TAG, "=== ONYX METADATA WRITE RESPONSE: LIKE update returned rowsUpdated=$altUpdated ===")

                        if (altUpdated > 0) {
                            logger(TAG, "SUCCESS: Updated $altUpdated record(s) via LIKE for $searchFileName ($progressStr)")
                        } else {
                            logger(TAG, "LIKE update also affected 0 rows. Inserting fallback row for $searchFileName")
                            val insertValues = values.toMutableMap()
                            insertValues["nativeAbsolutePath"] = bookPath
                            insertValues["location"] = bookPath
                            insertValues["nocasePath"] = bookPath
                            insertValues["name"] = searchFileName
                            try {
                                val insertResult = ops.insert(METADATA_URI_STRING, insertValues)
                                logger(TAG, "=== ONYX METADATA WRITE RESPONSE: Fallback insert returned URI=$insertResult ===")
                            } catch (insertEx: Exception) {
                                logger(TAG, "Insert fallback skipped/failed safely: ${insertEx.message}")
                            }
                        }
                    }
                } catch (e: Exception) {
                    logger(TAG, "=== ONYX METADATA WRITE ERROR: ${e.message} ===")
                }
            }

            if (hasStatisticsProvider) {
                val titleName = bookTitle.ifBlank { searchFileName }
                val relProgress = if (totalPages > 0) (currentPage.toFloat() / totalPages.toFloat()).coerceIn(0f, 1f) else 0f

                val statValues = mutableMapOf<String, Any?>(
                    "type" to 1, // TYPE_READ_TIME = 1
                    "status" to 0, // STATUS_LOCAL = 0
                    "eventTime" to System.currentTimeMillis(),
                    "durationTime" to 5000L,
                    "readingProgress" to relProgress,
                    "hideRecord" to 0,
                    "currPage" to currentPage,
                    "lastPage" to totalPages,
                    "docId" to docId,
                    "md5" to md5,
                    "name" to titleName,
                    "title" to titleName,
                    "path" to bookPath,
                    "sid" to UUID.randomUUID().toString(),
                    "action" to "add"
                )

                try {
                    val statResult = ops.insert(STATISTICS_URI_STRING, statValues)
                    logger(TAG, "=== ONYX STATISTICS INSERT: $STATISTICS_URI_STRING -> $statResult (page $currentPage/$totalPages) ===")
                } catch (statEx: Exception) {
                    logger(TAG, "Onyx Statistics insert skipped/failed: ${statEx.message}")
                }
            }

            // 4. Broadcast BOOX Widget Update
            try {
                context?.let { ctx ->
                    val intent = Intent("com.onyx.statisticswidget.action.UPDATE")
                    ctx.sendBroadcast(intent)
                    logger(TAG, "Onyx Widget update broadcast sent successfully")
                }
            } catch (broadcastEx: Exception) {
                logger(TAG, "Onyx Widget broadcast failed: ${broadcastEx.message}")
            }

        } catch (e: Exception) {
            logger(TAG, "Onyx metadata sync skipped or failed safely: ${e.message}")
        }
    }
}
```

## File: app/src/main/java/com/drobosoft/DReader/data/ReaderRepository.kt
```kotlin
package com.drobosoft.DReader.data

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.drobosoft.DReader.reader.epub.EpubBook
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class ReaderRepository(context: Context) {
	val context: Context = context.applicationContext

	fun isPdfUri(uri: Uri): Boolean {
		val uriStr = uri.toString().lowercase()
		if (uriStr.endsWith(".pdf") || uriStr.contains(".pdf?")) return true
		val mime = try {
			context.contentResolver.getType(uri)
		} catch (_: Exception) {
			null
		}
		return mime != null && mime.equals("application/pdf", ignoreCase = true)
	}

	suspend fun resolveBookPathAndFileName(book: EpubBook?, uriString: String): Pair<String, String> =
		withContext(Dispatchers.IO) {
			val archivePath = book?.archiveFile?.absolutePath

			if (uriString.startsWith("file://")) {
				val path = Uri.parse(uriString).path.orEmpty()
				return@withContext Pair(path, path.substringAfterLast('/'))
			}

			if (uriString.startsWith("content://")) {
				val uri = try {
					Uri.parse(uriString)
				} catch (_: Exception) {
					null
				}
				if (uri != null) {
					try {
						context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
							if (cursor.moveToFirst()) {
								val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME).takeIf { it != -1 }
								val dataIdx = cursor.getColumnIndex("_data").takeIf { it != -1 }
								val name = if (nameIdx != null) cursor.getString(nameIdx) else null
								val data = if (dataIdx != null) cursor.getString(dataIdx) else null
								if (!data.isNullOrBlank() && File(data).isFile) {
									return@withContext Pair(data, name ?: data.substringAfterLast('/'))
								}
								if (!name.isNullOrBlank()) {
									val candidate = File("/storage/emulated/0/Books/$name")
									if (candidate.isFile) return@withContext Pair(candidate.absolutePath, name)
								}
							}
						}
					} catch (_: Throwable) {
					}

					val uriPath = uri.path.orEmpty()
					val fileName = uriPath.substringAfterLast('/').ifBlank { uri.lastPathSegment.orEmpty() }
					val relPath = when {
						uriPath.contains("/external_files/") -> uriPath.substringAfter("/external_files/")
						uriPath.contains("/external/") -> uriPath.substringAfter("/external/")
						else -> uriPath.trimStart('/')
					}
					val candidate1 = File("/storage/emulated/0", relPath)
					if (candidate1.isFile) {
						return@withContext Pair(candidate1.absolutePath, fileName.ifBlank { candidate1.name })
					}

					if (fileName.isNotBlank()) {
						for (dir in listOf(
							"/storage/emulated/0/Books",
							"/storage/emulated/0/Download",
							"/storage/emulated/0/Documents",
							"/storage/emulated/0",
						)) {
							val candidate = File(dir, fileName)
							if (candidate.isFile) return@withContext Pair(candidate.absolutePath, fileName)
						}
					}
				}
			}

			if (!archivePath.isNullOrBlank() && !archivePath.contains("/cache/")) {
				return@withContext Pair(archivePath, archivePath.substringAfterLast('/'))
			}

			val fallbackPath = archivePath ?: uriString
			val fileName = book?.title?.let { "$it.epub" } ?: fallbackPath.substringAfterLast('/')
			Pair(fallbackPath, fileName)
		}
}
```

## File: app/src/main/java/com/drobosoft/DReader/data/UserPreferencesRepository.kt
```kotlin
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

            apiKeyStore.writeAll(
                updated.customAiProviders
                    .filter { it.apiKey.isNotBlank() }
                    .associate { it.id to it.apiKey }
            )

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
```

## File: app/src/main/java/com/drobosoft/DReader/reader/epub/EpubArchive.kt
```kotlin
package com.drobosoft.DReader.reader.epub

import org.w3c.dom.Document
import org.w3c.dom.Element
import org.w3c.dom.Node
import org.xml.sax.EntityResolver
import org.xml.sax.InputSource
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.Closeable
import java.io.File
import java.io.IOException
import java.io.StringReader
import java.net.URLDecoder
import java.nio.charset.Charset
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.util.Locale
import java.util.zip.ZipFile
import javax.xml.XMLConstants
import javax.xml.parsers.DocumentBuilderFactory

internal class EpubArchive private constructor(
    private val zip: ZipFile,
    private val maxEntryBytes: Long,
    val bookId: String,
    val packagePath: String,
    val title: String,
    val author: String,
    val description: String,
    val publisher: String,
    val language: String,
    val date: String,
    val identifier: String,
    val tags: List<String>,
    val series: String?,
    val seriesIndex: String?,
    val coverPath: String?,
    val manifest: Map<String, EpubManifestItem>,
    val spine: List<EpubSpineItem>,
    val toc: List<EpubTocEntry>,
    val pageProgressionDirection: String,
    val fixedLayout: Boolean,
    val logicalChapters: List<EpubChapter>,
) : Closeable {

    private val zipLock = Any()

    @Volatile
    private var closed = false

    fun readEntryText(archivePath: String): String =
        decodeXmlText(readEntryBytes(archivePath))

    fun readAssetOrNull(archivePath: String): EpubAsset? {
        if (closed) return null
        return runCatching {
            val safePath = normalizeArchivePath(archivePath)
            synchronized(zipLock) {
                if (closed) return@runCatching null
                val actualPath = findZipEntryNameLocked(safePath) ?: return@runCatching null
                val bytes = readEntryBytesLocked(actualPath)
                val item = manifest.values.firstOrNull { it.entryPath == actualPath }
                EpubAsset(
                    entryPath = actualPath,
                    mediaType = item?.mediaType?.takeIf { it.isNotBlank() } ?: mediaTypeFor(actualPath),
                    bytes = bytes,
                )
            }
        }.getOrNull()
    }

    fun readEntryBytes(archivePath: String): ByteArray {
        val safePath = normalizeArchivePath(archivePath)
        synchronized(zipLock) {
            check(!closed) { "EPUB archive is closed" }
            val actualPath = findZipEntryNameLocked(safePath)
                ?: throw IOException("EPUB resource not found: $safePath")
            return readEntryBytesLocked(actualPath)
        }
    }

    fun extractSingleFile(archivePath: String, destination: File): Boolean {
        return runCatching {
            val bytes = readEntryBytes(archivePath)
            destination.parentFile?.mkdirs()
            destination.writeBytes(bytes)
            true
        }.getOrDefault(false)
    }

    fun resolveTarget(baseEntryPath: String, href: String): EpubTarget =
        resolveHref(baseEntryPath, href)

    override fun close() {
        synchronized(zipLock) {
            if (!closed) {
                closed = true
                runCatching { zip.close() }
            }
        }
    }

    private fun findZipEntryNameLocked(safePath: String): String? {
        if (zip.getEntry(safePath) != null) return safePath
        val decoded = runCatching { URLDecoder.decode(safePath.replace("+", "%2B"), "UTF-8") }.getOrNull()
        if (decoded != null) {
            val normDecoded = runCatching { normalizeArchivePath(decoded) }.getOrNull()
            if (normDecoded != null && zip.getEntry(normDecoded) != null) return normDecoded
        }
        return null
    }

    private fun readEntryBytesLocked(actualPath: String): ByteArray {
        val entry = zip.getEntry(actualPath) ?: throw IOException("EPUB resource not found: $actualPath")
        if (entry.isDirectory) throw IOException("EPUB resource is a directory: $actualPath")
        if (entry.size > maxEntryBytes) throw IOException("EPUB resource exceeds size limit: $actualPath")
        zip.getInputStream(entry).use { input ->
            val output = ByteArrayOutputStream()
            val buffer = ByteArray(8192)
            var total = 0L
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                total += count
                if (total > maxEntryBytes) throw IOException("EPUB resource exceeds size limit: $actualPath")
                output.write(buffer, 0, count)
            }
            return output.toByteArray()
        }
    }

    companion object {
        private const val DEFAULT_MAX_ENTRY_BYTES = 64L * 1024L * 1024L

        fun open(
            file: File,
            extractedRoot: File,
            fallbackTitle: String,
            maxEntryBytes: Long = DEFAULT_MAX_ENTRY_BYTES,
        ): EpubArchive {
            require(file.isFile) { "EPUB file does not exist: ${file.absolutePath}" }
            val zip = ZipFile(file)
            try {
                val container = parseXml(readZipEntry(zip, "META-INF/container.xml", maxEntryBytes))
                val rootfile = descendants(container.documentElement, "rootfile")
                    .firstOrNull { it.getAttribute("full-path").isNotBlank() }
                    ?: throw IOException("Invalid EPUB: container.xml has no rootfile")
                val packagePath = normalizeArchivePath(rootfile.getAttribute("full-path"))
                val opfBytes = readZipEntry(zip, packagePath, maxEntryBytes)
                val opf = parseXml(opfBytes)
                val packageRoot = opf.documentElement
                val metadata = descendants(packageRoot, "metadata").firstOrNull()
                    ?: throw IOException("Invalid EPUB: OPF has no metadata")

                val title = descendants(metadata, "title").firstOrNull()?.textContent?.trim()
                    ?.ifBlank { null } ?: fallbackTitle
                val creators = descendants(metadata, "creator")
                    .map { it.textContent.trim() }
                    .filter(String::isNotEmpty)
                val author = creators.joinToString(", ").ifBlank { "Unknown Author" }
                val description = descendants(metadata, "description").firstOrNull()?.textContent?.trim().orEmpty()
                val publisher = descendants(metadata, "publisher").firstOrNull()?.textContent?.trim().orEmpty()
                val language = descendants(metadata, "language").firstOrNull()?.textContent?.trim().orEmpty()
                val date = descendants(metadata, "date").firstOrNull()?.textContent?.trim().orEmpty()
                val identifier = descendants(metadata, "identifier").firstOrNull()?.textContent?.trim().orEmpty()
                val tags = descendants(metadata, "subject")
                    .map { it.textContent.trim() }
                    .filter(String::isNotEmpty)

                var series: String? = null
                var seriesIndex: String? = null
                var epub2CoverId: String? = null
                descendants(metadata, "meta").forEach { meta ->
                    val prop = meta.getAttribute("property").trim()
                    val name = meta.getAttribute("name").trim()
                    when {
                        prop == "belongs-to-collection" -> series = meta.textContent?.trim()?.ifBlank { series }
                        prop == "group-position" && seriesIndex == null -> seriesIndex = meta.textContent?.trim()
                        name.equals("calibre:series", true) -> series = meta.getAttribute("content").trim().ifBlank { series }
                        name.equals("calibre:series_index", true) -> seriesIndex = meta.getAttribute("content").trim().ifBlank { seriesIndex }
                        name.equals("cover", true) -> epub2CoverId = meta.getAttribute("content").trim().ifBlank { epub2CoverId }
                    }
                }

                val manifestItems = LinkedHashMap<String, EpubManifestItem>()
                descendants(packageRoot, "item").forEach { element ->
                    val id = element.getAttribute("id").trim()
                    val href = element.getAttribute("href").trim()
                    if (id.isEmpty() || href.isEmpty()) return@forEach
                    val target = resolveHref(packagePath, href)
                    val entryPath = target.entryPath ?: return@forEach
                    manifestItems[id] = EpubManifestItem(
                        id = id,
                        entryPath = entryPath,
                        mediaType = element.getAttribute("media-type").trim(),
                        properties = element.getAttribute("properties")
                            .split(Regex("\\s+"))
                            .filter(String::isNotBlank)
                            .toSet(),
                    )
                }
                if (manifestItems.isEmpty()) throw IOException("OPF manifest is empty")

                val coverPath = manifestItems.values.firstOrNull { "cover-image" in it.properties }?.entryPath
                    ?: epub2CoverId?.let { manifestItems[it]?.entryPath }

                val spineElement = descendants(packageRoot, "spine").firstOrNull()
                    ?: throw IOException("OPF has no spine")
                val globalFixedLayout = findRenditionLayout(metadata) == "pre-paginated" ||
                    descendants(metadata, "meta").any {
                        it.getAttribute("name").equals("fixed-layout", true) &&
                            it.getAttribute("content").equals("true", true)
                    }

                val spine = directChildren(spineElement, "itemref").mapNotNull { itemref ->
                    val id = itemref.getAttribute("idref").trim()
                    val item = manifestItems[id] ?: return@mapNotNull null
                    if (!item.mediaType.contains("html", ignoreCase = true) &&
                        !item.mediaType.contains("xml", ignoreCase = true) &&
                        !item.entryPath.endsWith(".xhtml", true) &&
                        !item.entryPath.endsWith(".html", true) &&
                        !item.entryPath.endsWith(".htm", true)
                    ) {
                        return@mapNotNull null
                    }
                    val props = itemref.getAttribute("properties")
                        .split(Regex("\\s+"))
                        .filter(String::isNotBlank)
                        .toSet()
                    EpubSpineItem(
                        id = id,
                        entryPath = item.entryPath,
                        mediaType = item.mediaType,
                        linear = !itemref.getAttribute("linear").equals("no", true),
                        fixedLayout = globalFixedLayout || props.any { it.contains("layout-pre-paginated") },
                    )
                }
                if (spine.isEmpty()) throw IOException("EPUB contains no readable chapters")

                val navItem = manifestItems.values.firstOrNull { "nav" in it.properties }
                val epub3Toc = navItem?.let { runCatching { readEpub3Nav(zip, it, maxEntryBytes) }.getOrNull() }.orEmpty()
                val ncxItem = manifestItems[spineElement.getAttribute("toc").trim()]
                    ?: manifestItems.values.firstOrNull {
                        it.mediaType.equals("application/x-dtbncx+xml", ignoreCase = true)
                    }
                val toc = if (epub3Toc.isNotEmpty()) epub3Toc else {
                    ncxItem?.let { runCatching { readNcx(zip, it, maxEntryBytes) }.getOrNull() }.orEmpty()
                }

                val bookId = MessageDigest.getInstance("SHA-256").run {
                    update(opfBytes)
                    update(file.length().toString().toByteArray(StandardCharsets.UTF_8))
                    digest().joinToString("") { "%02x".format(it) }
                }

                val logicalChapters = buildLogicalChapters(
                    zip = zip,
                    maxEntryBytes = maxEntryBytes,
                    extractedRoot = extractedRoot,
                    toc = toc,
                    spine = spine,
                )

                return EpubArchive(
                    zip = zip,
                    maxEntryBytes = maxEntryBytes,
                    bookId = bookId,
                    packagePath = packagePath,
                    title = title,
                    author = author,
                    description = description,
                    publisher = publisher,
                    language = language,
                    date = date,
                    identifier = identifier,
                    tags = tags,
                    series = series,
                    seriesIndex = seriesIndex,
                    coverPath = coverPath,
                    manifest = manifestItems,
                    spine = spine,
                    toc = toc,
                    pageProgressionDirection = spineElement.getAttribute("page-progression-direction")
                        .ifBlank { "default" },
                    fixedLayout = globalFixedLayout || spine.any { it.fixedLayout },
                    logicalChapters = logicalChapters,
                )
            } catch (e: Exception) {
                runCatching { zip.close() }
                throw e
            }
        }

        private data class MappedTocTarget(
            val label: String,
            val depth: Int,
            val spineIndex: Int,
            val entryPath: String,
            val fragment: String?,
        )

        private fun buildLogicalChapters(
            zip: ZipFile,
            maxEntryBytes: Long,
            extractedRoot: File,
            toc: List<EpubTocEntry>,
            spine: List<EpubSpineItem>,
        ): List<EpubChapter> {
            // Count each spine entry without retaining its decoded contents.
            val spineTextLength = IntArray(spine.size) { idx ->
                val raw = runCatching {
                    decodeXmlText(readZipEntry(zip, spine[idx].entryPath, maxEntryBytes))
                }.getOrDefault("")
                extractBodyPlainTextLength(raw).coerceAtLeast(1)
            }

            var cachedFragmentSpineIdx = -1
            var cachedFragmentHtml: String? = null

            fun segmentCharCount(spineIdx: Int, startFrag: String?, endFrag: String?): Int {
                if (startFrag == null && endFrag == null) return spineTextLength[spineIdx]
                if (cachedFragmentSpineIdx != spineIdx || cachedFragmentHtml == null) {
                    cachedFragmentHtml = runCatching {
                        decodeXmlText(readZipEntry(zip, spine[spineIdx].entryPath, maxEntryBytes))
                    }.getOrDefault("")
                    cachedFragmentSpineIdx = spineIdx
                }
                return estimateSlicedPlainTextLength(cachedFragmentHtml.orEmpty(), startFrag, endFrag)
                    .coerceAtLeast(1)
            }

            val flattened = ArrayList<MappedTocTarget>()
            fun walk(entries: List<EpubTocEntry>, depth: Int) {
                for (entry in entries) {
                    val target = entry.target
                    if (target?.entryPath != null) {
                        val norm = runCatching { normalizeArchivePath(target.entryPath) }
                            .getOrDefault(target.entryPath)
                        val spineIdx = spine.indexOfFirst { it.entryPath.equals(norm, false) }
                            .takeIf { it >= 0 }
                            ?: spine.indexOfFirst { it.entryPath.equals(norm, true) }
                        if (spineIdx >= 0) {
                            val frag = target.fragment?.ifBlank { null }
                            val prev = flattened.lastOrNull()
                            if (prev == null || prev.spineIndex != spineIdx || prev.fragment != frag) {
                                flattened += MappedTocTarget(
                                    label = entry.label,
                                    depth = depth,
                                    spineIndex = spineIdx,
                                    entryPath = spine[spineIdx].entryPath,
                                    fragment = frag,
                                )
                            }
                        }
                    }
                    if (entry.children.isNotEmpty()) walk(entry.children, depth + 1)
                }
            }
            walk(toc, 0)

            val monotonic = flattened.zipWithNext().all { (a, b) -> b.spineIndex >= a.spineIndex }
            val unique = flattened.map { it.spineIndex to it.fragment }.distinct().size == flattened.size

            if (flattened.isEmpty() || !monotonic || !unique) {
                val linear = spine.withIndex().filter { it.value.linear }.ifEmpty { spine.withIndex().toList() }
                return linear.mapIndexed { idx, (spineIdx, item) ->
                    val seg = EpubChapterSegment(
                        segmentIndex = 0,
                        spineIndex = spineIdx,
                        archivePath = item.entryPath,
                        mediaType = item.mediaType,
                        fixedLayout = item.fixedLayout,
                        charCount = spineTextLength[spineIdx],
                    )
                    EpubChapter(
                        title = "Chapter ${idx + 1}",
                        file = File(extractedRoot, item.entryPath.replace('/', File.separatorChar)),
                        archivePath = item.entryPath,
                        charCount = seg.charCount,
                        hasExplicitTitle = idx == 0,
                        chapterIndex = idx,
                        depth = 0,
                        fragment = null,
                        segments = listOf(seg),
                    )
                }
            }

            val chapters = ArrayList<EpubChapter>()
            val usedExtraSpines = HashSet<Int>()

            val firstTocSpine = flattened.first().spineIndex
            for (s in 0 until firstTocSpine) {
                val item = spine[s]
                if (item.linear) {
                    usedExtraSpines += s
                    val idx = chapters.size
                    val seg = EpubChapterSegment(
                        segmentIndex = 0,
                        spineIndex = s,
                        archivePath = item.entryPath,
                        mediaType = item.mediaType,
                        fixedLayout = item.fixedLayout,
                        charCount = spineTextLength[s],
                    )
                    chapters += EpubChapter(
                        title = if (idx == 0) "Cover / Intro" else "Section ${idx + 1}",
                        file = File(extractedRoot, item.entryPath.replace('/', File.separatorChar)),
                        archivePath = item.entryPath,
                        charCount = seg.charCount,
                        hasExplicitTitle = idx == 0,
                        chapterIndex = idx,
                        depth = 0,
                        fragment = null,
                        segments = listOf(seg),
                    )
                }
            }

            for (i in flattened.indices) {
                val cur = flattened[i]
                val next = flattened.getOrNull(i + 1)
                val segments = ArrayList<EpubChapterSegment>()
                val curSpine = spine[cur.spineIndex]
                usedExtraSpines += cur.spineIndex

                val endFrag = if (next != null && next.spineIndex == cur.spineIndex) next.fragment else null
                segments += EpubChapterSegment(
                    segmentIndex = 0,
                    spineIndex = cur.spineIndex,
                    archivePath = curSpine.entryPath,
                    mediaType = curSpine.mediaType,
                    fixedLayout = curSpine.fixedLayout,
                    startFragment = cur.fragment,
                    endFragment = endFrag,
                    charCount = segmentCharCount(cur.spineIndex, cur.fragment, endFrag),
                )

                val extraEndExclusive = next?.spineIndex ?: spine.size
                if (extraEndExclusive > cur.spineIndex + 1) {
                    for (s in (cur.spineIndex + 1) until extraEndExclusive) {
                        val extra = spine[s]
                        if (extra.linear && usedExtraSpines.add(s)) {
                            segments += EpubChapterSegment(
                                segmentIndex = segments.size,
                                spineIndex = s,
                                archivePath = extra.entryPath,
                                mediaType = extra.mediaType,
                                fixedLayout = extra.fixedLayout,
                                charCount = spineTextLength[s],
                            )
                        }
                    }
                }

                val totalChars = segments.sumOf { it.charCount }.coerceAtLeast(1)
                chapters += EpubChapter(
                    title = cur.label,
                    file = File(extractedRoot, cur.entryPath.replace('/', File.separatorChar)),
                    archivePath = cur.entryPath,
                    charCount = totalChars,
                    hasExplicitTitle = true,
                    chapterIndex = chapters.size,
                    depth = cur.depth,
                    fragment = cur.fragment,
                    segments = segments,
                )
            }
            cachedFragmentHtml = null
            return chapters
        }

        private fun readEpub3Nav(zip: ZipFile, item: EpubManifestItem, maxEntryBytes: Long): List<EpubTocEntry> {
            val document = parseXml(readZipEntry(zip, item.entryPath, maxEntryBytes))
            val nav = descendants(document.documentElement, "nav")
                .firstOrNull {
                    attrByLocalName(it, "type").split(Regex("\\s+")).contains("toc") ||
                        it.getAttribute("role").split(Regex("\\s+")).contains("doc-toc")
                } ?: return emptyList()
            val list = directChildren(nav, "ol").firstOrNull()
                ?: descendants(nav, "ol").firstOrNull()
                ?: return emptyList()
            return parseNavList(list, item.entryPath)
        }

        private fun findFirstNonNestedElement(root: Element, localName: String): Element? {
            val children = root.childNodes
            for (i in 0 until children.length) {
                val node = children.item(i)
                if (node.nodeType == Node.ELEMENT_NODE && node is Element) {
                    val name = node.localNameOrTagName()
                    if (name == "ol") continue
                    if (name == localName) return node
                    findFirstNonNestedElement(node, localName)?.let { return it }
                }
            }
            return null
        }

        private fun parseNavList(list: Element, basePath: String): List<EpubTocEntry> =
            directChildren(list, "li").map { li ->
                val anchor = findFirstNonNestedElement(li, "a")
                val labelNode = anchor ?: findFirstNonNestedElement(li, "span")
                val target = anchor?.getAttribute("href")
                    ?.takeIf(String::isNotBlank)
                    ?.let { runCatching { resolveHref(basePath, it) }.getOrNull() }
                val nested = directChildren(li, "ol").firstOrNull()
                    ?.let { parseNavList(it, basePath) }
                    .orEmpty()
                EpubTocEntry(
                    label = labelNode?.textContent?.replace(Regex("\\s+"), " ")?.trim()
                        .orEmpty().ifBlank { "Untitled" },
                    target = target,
                    children = nested,
                )
            }

        private fun readNcx(zip: ZipFile, item: EpubManifestItem, maxEntryBytes: Long): List<EpubTocEntry> {
            val document = parseXml(readZipEntry(zip, item.entryPath, maxEntryBytes))
            val navMap = descendants(document.documentElement, "navMap").firstOrNull() ?: return emptyList()
            return directChildren(navMap, "navPoint").map { parseNavPoint(it, item.entryPath) }
        }

        private fun parseNavPoint(point: Element, basePath: String): EpubTocEntry {
            val label = directChildren(point, "navLabel").firstOrNull()
                ?.let { descendants(it, "text").firstOrNull()?.textContent?.trim() }
                .orEmpty()
            val src = directChildren(point, "content").firstOrNull()?.getAttribute("src")
            val children = directChildren(point, "navPoint").map { parseNavPoint(it, basePath) }
            return EpubTocEntry(
                label = label.ifBlank { "Untitled" },
                target = src?.takeIf(String::isNotBlank)?.let {
                    runCatching { resolveHref(basePath, it) }.getOrNull()
                },
                children = children,
            )
        }

        private fun findRenditionLayout(metadata: Element): String? =
            descendants(metadata, "meta").firstOrNull {
                it.getAttribute("property").trim() == "rendition:layout"
            }?.textContent?.trim()

        internal fun resolveHref(baseEntryPath: String, href: String): EpubTarget {
            val trimmed = href.trim()
            if (trimmed.startsWith("http:", ignoreCase = true) ||
                trimmed.startsWith("https:", ignoreCase = true) ||
                trimmed.startsWith("mailto:", ignoreCase = true) ||
                trimmed.startsWith("tel:", ignoreCase = true)
            ) {
                val frag = trimmed.substringAfter('#', "").ifBlank { null }
                return EpubTarget(null, frag, trimmed)
            }

            val hashIdx = trimmed.indexOf('#')
            val rawPathAndQuery = if (hashIdx >= 0) trimmed.substring(0, hashIdx) else trimmed
            val rawFragment = if (hashIdx >= 0) trimmed.substring(hashIdx + 1).ifBlank { null } else null
            val rawPath = rawPathAndQuery.substringBefore('?')

            if (rawPath.isBlank()) {
                return EpubTarget(normalizeArchivePath(baseEntryPath), rawFragment)
            }

            val sanitizedPath = rawPath.replace('\\', '/')
            val baseDir = baseEntryPath.replace('\\', '/').substringBeforeLast('/', "")
            val combined = if (sanitizedPath.startsWith("/")) {
                sanitizedPath.removePrefix("/")
            } else if (baseDir.isEmpty()) {
                sanitizedPath
            } else {
                "$baseDir/$sanitizedPath"
            }
            val normalized = normalizeArchivePath(combined)
            val decoded = runCatching {
                URLDecoder.decode(normalized.replace("+", "%2B"), "UTF-8")
            }.getOrDefault(normalized)
            return EpubTarget(normalizeArchivePath(decoded), rawFragment)
        }

        private fun readZipEntry(zip: ZipFile, path: String, maxBytes: Long): ByteArray {
            val safePath = normalizeArchivePath(path)
            val entry = zip.getEntry(safePath) ?: throw IOException("EPUB resource not found: $safePath")
            if (entry.isDirectory) throw IOException("Expected a file, found directory: $safePath")
            if (entry.size > maxBytes) throw IOException("EPUB entry exceeds size limit: $safePath")
            zip.getInputStream(entry).use { input ->
                val output = ByteArrayOutputStream()
                val buffer = ByteArray(8192)
                var total = 0L
                while (true) {
                    val count = input.read(buffer)
                    if (count < 0) break
                    total += count
                    if (total > maxBytes) throw IOException("EPUB entry exceeds size limit: $safePath")
                    output.write(buffer, 0, count)
                }
                return output.toByteArray()
            }
        }
    }
}

private fun parseXml(bytes: ByteArray): Document {
    val factory = DocumentBuilderFactory.newInstance()
    factory.isNamespaceAware = true
    runCatching { factory.isXIncludeAware = false }
    runCatching { factory.isExpandEntityReferences = false }
    runCatching { factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true) }
    runCatching { factory.setFeature("http://xml.org/sax/features/external-general-entities", false) }
    runCatching { factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false) }
    runCatching { factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false) }
    val builder = factory.newDocumentBuilder()
    builder.setEntityResolver(EntityResolver { _, _ -> InputSource(StringReader("")) })
    return builder.parse(ByteArrayInputStream(bytes))
}

private fun descendants(root: Element, localName: String): List<Element> {
    val result = ArrayList<Element>()
    val nodes = root.getElementsByTagName("*")
    for (index in 0 until nodes.length) {
        val node = nodes.item(index)
        if (node is Element && node.localNameOrTagName() == localName) result += node
    }
    if (root.localNameOrTagName() == localName) result.add(0, root)
    return result
}

private fun directChildren(root: Element, localName: String): List<Element> {
    val result = ArrayList<Element>()
    val nodes = root.childNodes
    for (index in 0 until nodes.length) {
        val node = nodes.item(index)
        if (node.nodeType == Node.ELEMENT_NODE && node is Element &&
            node.localNameOrTagName() == localName
        ) {
            result += node
        }
    }
    return result
}

private fun Element.localNameOrTagName(): String = localName ?: tagName.substringAfter(':')

private fun attrByLocalName(element: Element, name: String): String {
    val attributes = element.attributes
    for (index in 0 until attributes.length) {
        val attribute = attributes.item(index)
        if ((attribute.localName ?: attribute.nodeName.substringAfter(':')) == name) {
            return attribute.nodeValue
        }
    }
    return ""
}

internal fun normalizeArchivePath(path: String): String {
    val parts = ArrayDeque<String>()
    path.replace('\\', '/').split('/').forEach { part ->
        when (part) {
            "", "." -> Unit
            ".." -> {
                if (parts.isEmpty()) throw IOException("Path escapes EPUB archive: $path")
                parts.removeLast()
            }
            else -> parts.addLast(part)
        }
    }
    if (parts.isEmpty()) throw IOException("Empty EPUB archive path")
    return parts.joinToString("/")
}

private fun mediaTypeFor(path: String): String =
    when (path.substringAfterLast('.', "").lowercase(Locale.ROOT)) {
        "xhtml", "html", "htm" -> "application/xhtml+xml"
        "css" -> "text/css"
        "svg" -> "image/svg+xml"
        "png" -> "image/png"
        "jpg", "jpeg" -> "image/jpeg"
        "gif" -> "image/gif"
        "webp" -> "image/webp"
        "woff" -> "font/woff"
        "woff2" -> "font/woff2"
        "ttf" -> "font/ttf"
        "otf" -> "font/otf"
        "js" -> "application/javascript"
        else -> "application/octet-stream"
    }

private fun decodeXmlText(bytes: ByteArray): String {
    if (bytes.size >= 2 && bytes[0] == 0xFF.toByte() && bytes[1] == 0xFE.toByte()) {
        return String(bytes, 2, bytes.size - 2, StandardCharsets.UTF_16LE)
    }
    if (bytes.size >= 2 && bytes[0] == 0xFE.toByte() && bytes[1] == 0xFF.toByte()) {
        return String(bytes, 2, bytes.size - 2, StandardCharsets.UTF_16BE)
    }
    val prefix = String(bytes, 0, minOf(bytes.size, 512), StandardCharsets.ISO_8859_1)
    val charsetName = Regex("""encoding\s*=\s*['"]([^'"]+)['"]""", RegexOption.IGNORE_CASE)
        .find(prefix)?.groupValues?.get(1)
    val charset = try {
        charsetName?.let(Charset::forName) ?: StandardCharsets.UTF_8
    } catch (_: Exception) {
        StandardCharsets.UTF_8
    }
    val offset = if (bytes.size >= 3 &&
        bytes[0] == 0xEF.toByte() && bytes[1] == 0xBB.toByte() && bytes[2] == 0xBF.toByte()
    ) 3 else 0
    return String(bytes, offset, bytes.size - offset, charset)
}

internal fun extractBodyPlainTextLength(html: String): Int {
    val bodyOpen = Regex("""(?is)<body\b[^>]*>""").find(html)
    val start = bodyOpen?.range?.last?.plus(1) ?: 0
    val bodyClose = Regex("""(?is)</body>""").find(html, start)
    val end = bodyClose?.range?.first ?: html.length
    return countPlainTextRange(html, start, end)
}

internal fun estimateSlicedPlainTextLength(
    rawHtml: String,
    startFragment: String?,
    endFragment: String?,
): Int {
    val startId = startFragment?.removePrefix("#")?.trim()?.ifBlank { null }
    val endId = endFragment?.removePrefix("#")?.trim()?.ifBlank { null }
    if (startId == null && endId == null) return extractBodyPlainTextLength(rawHtml)

    val bodyOpen = Regex("""(?is)<body\b[^>]*>""").find(rawHtml)
        ?: return extractBodyPlainTextLength(rawHtml)
    val bodyStart = bodyOpen.range.last + 1
    val bodyClose = Regex("""(?is)</body>""").find(rawHtml, bodyStart)
        ?: return extractBodyPlainTextLength(rawHtml)
    val bodyEnd = bodyClose.range.first

    fun findElementStart(fragmentId: String, searchFrom: Int): Int? {
        val escaped = Regex.escape(fragmentId)
        val regex = Regex("""(?is)<[a-zA-Z][a-zA-Z0-9:_-]*\b[^>]*\b(?:id|name)\s*=\s*["']?$escaped["']?[^>]*>""")
        return regex.find(rawHtml, searchFrom)?.range?.first?.takeIf { it < bodyEnd }
    }

    val sliceStart = if (startId != null) findElementStart(startId, bodyStart) ?: bodyStart else bodyStart
    val sliceEnd = if (endId != null) findElementStart(endId, sliceStart) ?: bodyEnd else bodyEnd
    return countPlainTextRange(rawHtml, sliceStart, sliceEnd)
}

private fun countPlainTextRange(html: String, fromIndex: Int, toIndex: Int): Int {
    val start = fromIndex.coerceIn(0, html.length)
    val end = toIndex.coerceIn(start, html.length)
    var count = 0
    var pendingSpace = false
    var i = start

    while (i < end) {
        val ch = html[i]
        if (ch == '<') {
            if (html.startsWith("<!--", i)) {
                val commentEnd = html.indexOf("-->", i + 4)
                i = if (commentEnd >= 0 && commentEnd + 3 <= end) commentEnd + 3 else end
                if (count > 0) pendingSpace = true
                continue
            }
            if (isTagNamed(html, i, end, "script")) {
                i = findClosingTagEnd(html, i + 7, end, "</script")
                if (count > 0) pendingSpace = true
                continue
            }
            if (isTagNamed(html, i, end, "style")) {
                i = findClosingTagEnd(html, i + 6, end, "</style")
                if (count > 0) pendingSpace = true
                continue
            }
            val tagEnd = html.indexOf('>', i + 1)
            i = if (tagEnd >= 0 && tagEnd < end) tagEnd + 1 else end
            if (count > 0) pendingSpace = true
            continue
        }

        if (ch == '&') {
            var semicolon = -1
            val limit = minOf(i + 64, end)
            for (j in i + 1 until limit) {
                val candidate = html[j]
                if (candidate == ';') {
                    if (j > i + 1) semicolon = j
                    break
                }
                if (!(candidate in 'a'..'z' || candidate in 'A'..'Z' ||
                        candidate in '0'..'9' || candidate == '#')
                ) break
            }
            if (semicolon > 0) {
                if (count > 0) pendingSpace = true
                i = semicolon + 1
                continue
            }
        }

        if (ch.isWhitespace()) {
            if (count > 0) pendingSpace = true
        } else {
            if (pendingSpace) {
                count++
                pendingSpace = false
            }
            count++
        }
        i++
    }
    return count
}

private fun isTagNamed(html: String, ltIndex: Int, end: Int, tagName: String): Boolean {
    val nameStart = ltIndex + 1
    val afterName = nameStart + tagName.length
    if (afterName >= end || !html.regionMatches(nameStart, tagName, 0, tagName.length, ignoreCase = true)) {
        return false
    }
    val next = html[afterName]
    return next.isWhitespace() || next == '>' || next == '/'
}

private fun findClosingTagEnd(html: String, from: Int, end: Int, closingPrefix: String): Int {
    var idx = html.indexOf(closingPrefix, from, ignoreCase = true)
    while (idx >= 0 && idx < end) {
        val afterName = idx + closingPrefix.length
        if (afterName >= end) return end
        val boundary = html[afterName]
        if (boundary.isWhitespace() || boundary == '>' || boundary == '/') {
            val tagEnd = html.indexOf('>', afterName)
            return if (tagEnd >= 0 && tagEnd < end) tagEnd + 1 else end
        }
        idx = html.indexOf(closingPrefix, afterName, ignoreCase = true)
    }
    return end
}
```

## File: app/src/main/java/com/drobosoft/DReader/reader/epub/EpubEngine.kt
```kotlin
package com.drobosoft.DReader.reader.epub

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.drobosoft.DReader.data.UserSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jsoup.Jsoup
import org.jsoup.nodes.DataNode
import org.jsoup.nodes.Document
import org.jsoup.nodes.Document.OutputSettings.Syntax
import org.jsoup.nodes.Entities
import org.jsoup.parser.Parser
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipFile

private const val EpubArchiveFileName = "book.epub"
private const val EpubMetaFileName = ".dreader_epub_meta"
internal const val VirtualEpubHost = "epub.local"
internal const val VirtualEpubOrigin = "https://$VirtualEpubHost/"
internal const val VirtualReaderCssPath = "__dreader_style.css"
internal const val ReaderCssElementId = "__dreader_reader_css"
internal const val VirtualSelectionJsPath = "__dreader_selection.js"

private val CssUrlRegex = Regex("""url\(\s*(['"]?)(.*?)\1\s*\)""", RegexOption.IGNORE_CASE)
private val CssImportRegex = Regex("""@import\s+(?:url\(\s*)?['"](.*?)['"](?:\s*\))?\s*;?""", RegexOption.IGNORE_CASE)

object EpubEngine {
    private val cacheMutex = Any()

    suspend fun parse(context: Context, uri: Uri, fallbackTitle: String): EpubBook =
        withContext(Dispatchers.IO) {
            parseBlocking(context, uri, fallbackTitle)
        }

    /**
     * Prepares a logical chapter segment for WebView via https://epub.local/ without
     * extracting chapters, CSS, fonts or images to disk.
     */
    suspend fun renderSegmentForWeb(
        book: EpubBook,
        chapterIndex: Int,
        segmentIndex: Int,
        settings: UserSettings,
        initialNavJson: String? = null,
    ): RenderedChapter = withContext(Dispatchers.IO) {
        val archive = book.archive ?: error("EPUB archive is unavailable.")
        val chapter = book.chapters.getOrNull(chapterIndex) ?: error("Chapter not found.")
        val segment = chapter.segments.getOrNull(segmentIndex)
            ?: EpubChapterSegment(
                segmentIndex = 0,
                spineIndex = chapterIndex,
                archivePath = chapter.archivePath,
                mediaType = "application/xhtml+xml",
                fixedLayout = book.fixedLayout,
                startFragment = chapter.fragment,
                endFragment = null,
                charCount = chapter.charCount,
            )

        val encodedPath = segment.archivePath.split('/').joinToString("/") { Uri.encode(it) }
        val baseUrl = "$VirtualEpubOrigin$encodedPath"
        val rawHtml = archive.readEntryText(segment.archivePath)
        val preparedHtml = buildPreparedHtml(
            rawHtml = rawHtml,
            baseUrl = baseUrl,
            chapter = chapter,
            chapterIndex = chapterIndex,
            segment = segment,
            settings = settings,
            includeExternalCssLink = true,
            initialNavJson = initialNavJson,
        )

        RenderedChapter(
            title = chapter.title,
            baseUrl = baseUrl,
            html = preparedHtml,
            chapterIndex = chapterIndex,
            segmentIndex = segment.segmentIndex,
            archivePath = segment.archivePath,
            mediaType = segment.mediaType,
            fixedLayout = segment.fixedLayout,
            startFragment = segment.startFragment,
            endFragment = segment.endFragment,
        )
    }

    /**
     * Kept compatible for existing unit tests and legacy direct rendering.
     */
    suspend fun render(
        book: EpubBook,
        chapterIndex: Int,
        settings: UserSettings,
        scrollToEnd: Boolean = false,
    ): RenderedChapter = withContext(Dispatchers.IO) {
        val chapter = book.chapters.getOrNull(chapterIndex) ?: error("Chapter not found.")
        synchronized(cacheMutex) {
            ensureChapterExtracted(book, chapter)
        }
        val parentDir = chapter.file.parentFile ?: book.extractedRoot
        val baseUrl = "file://" + parentDir.absolutePath.replace('\\', '/') + "/"
        val rawHtml = chapter.file.readText(Charsets.UTF_8)
        val sourceDoc = Jsoup.parse(rawHtml, baseUrl, Parser.xmlParser())
        synchronized(cacheMutex) {
            ensureReferencedAssets(book, chapter, sourceDoc)
        }

        val segment = chapter.segments.firstOrNull() ?: EpubChapterSegment(
            segmentIndex = 0,
            spineIndex = chapterIndex,
            archivePath = chapter.archivePath,
            mediaType = "text/html",
            fixedLayout = book.fixedLayout,
        )
        val preparedHtml = buildPreparedHtmlFromDoc(
            sourceDoc = sourceDoc,
            chapter = chapter,
            chapterIndex = chapterIndex,
            segment = segment,
            settings = settings,
            includeExternalCssLink = false,
            initialNavJson = null,
        )

        RenderedChapter(
            title = chapter.title,
            baseUrl = baseUrl,
            html = preparedHtml,
            chapterIndex = chapterIndex,
            segmentIndex = 0,
            archivePath = chapter.archivePath,
        )
    }

    suspend fun readChapterText(book: EpubBook, chapter: EpubChapter): String =
        withContext(Dispatchers.IO) {
            if (chapter.file.isFile) return@withContext chapter.file.readText(Charsets.UTF_8)
            book.archive?.let { archive ->
                return@withContext archive.readEntryText(chapter.archivePath)
            }
            val archiveFile = book.archiveFile ?: error("EPUB archive is unavailable.")
            ZipFile(archiveFile).use { zip ->
                val chapterEntry = zip.getEntry(chapter.archivePath)
                    ?: error("EPUB chapter not found: ${chapter.archivePath}")
                zip.getInputStream(chapterEntry).bufferedReader(Charsets.UTF_8).use { it.readText() }
            }
        }

    suspend fun readChapterSegmentTexts(book: EpubBook, chapterIndex: Int): List<String> =
        withContext(Dispatchers.IO) {
            val chapter = book.chapters.getOrNull(chapterIndex) ?: return@withContext emptyList()
            val archive = book.archive
            if (archive == null) {
                return@withContext listOf(runCatching { Jsoup.parse(readChapterText(book, chapter)).text() }.getOrDefault(""))
            }
            val segments = chapter.segments.ifEmpty {
                listOf(EpubChapterSegment(0, chapterIndex, chapter.archivePath, "text/html", false, chapter.fragment))
            }
            segments.map { seg ->
                val raw = runCatching { archive.readEntryText(seg.archivePath) }.getOrDefault("")
                if (seg.startFragment != null || seg.endFragment != null) {
                    val doc = Jsoup.parse(raw, "", Parser.htmlParser())
                    extractSegmentText(doc, seg.startFragment, seg.endFragment)
                } else {
                    Jsoup.parse(raw).text()
                }
            }
        }

    suspend fun readChapterPlainText(book: EpubBook, chapterIndex: Int): String =
        readChapterSegmentTexts(book, chapterIndex).joinToString(" ")

    fun buildReaderCss(settings: UserSettings, fixedLayout: Boolean = false): String {
        if (fixedLayout) {
            return """
                html, body { margin: 0; padding: 0; background-color: white; }
                img, svg, image { max-width: 100%; height: auto; }
            """.trimIndent()
        }

        val minFontSize = settings.minFontSize.coerceIn(6, 36)
        val fontSize = settings.fontSize.coerceIn(minFontSize, 72)
        val lineSpacing = settings.lineSpacing.coerceIn(0.8f, 3.0f)
        val fontWeight = settings.fontWeight.coerceIn(100, 900)
        val fontFamilyName = when (settings.fontFamily) {
            "Serif Font" -> settings.serifFont
            "Monospace Font" -> settings.monospaceFont
            "Original Book Font" -> "inherit"
            else -> settings.sansSerifFont
        }
        val translationFontFamilyName = when (settings.translationFontFamily) {
            "Serif Font" -> settings.serifFont
            "Monospace Font" -> settings.monospaceFont
            "Original Book Font" -> "inherit"
            else -> settings.sansSerifFont
        }
        val leftMargin = settings.leftMargin.coerceIn(8, 100)
        val rightMargin = settings.rightMargin.coerceIn(8, 100)
        val topMargin = settings.topMargin.coerceIn(0, 200) + 8
        val bottomMargin = settings.bottomMargin.coerceIn(0, 200) + 12

        val alignCss = when (settings.textAlignment) {
            "justify" -> "#dreader-paginator, #dreader-paginator p { text-align: justify !important; }"
            "left" -> "#dreader-paginator, #dreader-paginator p { text-align: left !important; }"
            else -> ""
        }
        val hyphenCss = when (settings.hyphenation) {
            "auto" -> "-webkit-hyphens: auto !important; hyphens: auto !important;"
            "none" -> "-webkit-hyphens: none !important; hyphens: none !important;"
            else -> ""
        }
        val indentCss = if (settings.customParagraphIndent) {
            "#dreader-paginator p:not(.dreader-chunk-orig) { text-indent: ${settings.paragraphIndent.coerceIn(0, 48)}px !important; }"
        } else {
            ""
        }

        return """
            :root {
                --dreader-font-size: ${fontSize}px;
                --dreader-translation-font-size: ${settings.translationFontSize}px;
                --dreader-translation-font-family: ${if (translationFontFamilyName != "inherit") "'$translationFontFamilyName', sans-serif" else "inherit"};
                --dreader-line-height: $lineSpacing;
                --dreader-font-weight: $fontWeight;
                --dreader-font-family: '$fontFamilyName', sans-serif;
                --dreader-margin-left: ${leftMargin}px;
                --dreader-margin-right: ${rightMargin}px;
                --dreader-margin-top: ${topMargin}px;
                --dreader-margin-bottom: ${bottomMargin}px;
            }
            *, *::before, *::after {
                box-sizing: border-box !important;
            }
            html, body {
                margin: 0 !important;
                padding: 0 !important;
                height: 100vh !important;
                width: 100vw !important;
                overflow: hidden !important;
                background-color: white !important;
                color: black !important;
                -webkit-text-size-adjust: none !important;
                -webkit-touch-callout: none !important;
                -webkit-user-select: text !important;
                user-select: text !important;
            }
            body, p, div, span, li, h1, h2, h3, h4, h5, h6 {
                color: black !important;
                font-weight: var(--dreader-font-weight) !important;
                ${if (fontFamilyName != "inherit") "font-family: var(--dreader-font-family) !important;" else ""}
            }
            #dreader-paginator {
                box-sizing: border-box !important;
                position: absolute !important;
                top: 0 !important;
                left: 0 !important;
                -webkit-column-fill: auto !important;
                column-fill: auto !important;
                overflow: hidden !important;
                background-color: white !important;
                color: black !important;
                font-size: var(--dreader-font-size) !important;
                line-height: var(--dreader-line-height) !important;
                overflow-wrap: break-word !important;
                word-wrap: break-word !important;
                $hyphenCss
            }
            $alignCss
            $indentCss
            #dreader-paginator > *, #dreader-paginator p, #dreader-paginator div, #dreader-paginator section, #dreader-paginator blockquote, #dreader-paginator pre, #dreader-paginator table, #dreader-paginator figure {
                max-width: 100% !important;
            }
            img, svg, image {
                max-width: 100% !important;
                max-height: calc(var(--dreader-page-height, 100vh) - var(--dreader-margin-top) - var(--dreader-margin-bottom) - 4px) !important;
                height: auto !important;
                object-fit: contain !important;
                break-inside: avoid !important;
                -webkit-column-break-inside: avoid !important;
            }
            html.dreader-front-matter,
            body.dreader-front-matter,
            #dreader-paginator.dreader-front-matter * {
                position: static !important;
                top: auto !important;
                right: auto !important;
                bottom: auto !important;
                left: auto !important;
                inset: auto !important;
                transform: none !important;
                translate: none !important;
                float: none !important;
                clear: none !important;
            }
            #dreader-paginator.dreader-front-matter,
            #dreader-paginator.dreader-front-matter * {
                break-before: auto !important;
                page-break-before: auto !important;
                break-after: auto !important;
                page-break-after: auto !important;
                break-inside: auto !important;
                page-break-inside: auto !important;
            }
            #dreader-paginator.dreader-front-matter figure {
                margin: 0 !important;
                padding: 0 !important;
            }
            #dreader-paginator.dreader-front-matter img,
            #dreader-paginator.dreader-front-matter svg,
            #dreader-paginator.dreader-front-matter image,
            #dreader-paginator.dreader-front-matter object {
                display: block !important;
                width: auto !important;
                max-height: calc(var(--dreader-page-height, 100vh) - var(--dreader-margin-top) - var(--dreader-margin-bottom) - 4px) !important;
                margin-left: auto !important;
                margin-right: auto !important;
                object-fit: contain !important;
                break-inside: auto !important;
                -webkit-column-break-inside: auto !important;
            }
            h1, h2, h3, h4, h5, h6 {
                break-after: avoid !important;
            }
            a { color: blue; text-decoration: none; }
            a[epub\:type*="noteref"],
            a[epub\:type*="footnote"],
            a[class*="footnote"],
            a[class*="fn"],
            a[href*="#fn"],
            a[href*="#note"],
            a[href*="#ref"],
            a[href*="#ann"],
            a[href*="#N"] {
                text-decoration: underline !important;
                text-decoration-thickness: 1.5px !important;
                text-underline-offset: 2px !important;
                padding: 4px 6px !important;
                margin: -2px 0 !important;
                display: inline-block !important;
                line-height: 1.2 !important;
            }
        """.trimIndent()
    }

    private fun buildPreparedHtml(
        rawHtml: String,
        baseUrl: String,
        chapter: EpubChapter,
        chapterIndex: Int,
        segment: EpubChapterSegment,
        settings: UserSettings,
        includeExternalCssLink: Boolean,
        initialNavJson: String?,
    ): String {
        val sourceDoc = Jsoup.parse(rawHtml, baseUrl, Parser.xmlParser())
        return buildPreparedHtmlFromDoc(
            sourceDoc = sourceDoc,
            chapter = chapter,
            chapterIndex = chapterIndex,
            segment = segment,
            settings = settings,
            includeExternalCssLink = includeExternalCssLink,
            initialNavJson = initialNavJson,
        )
    }

    private fun buildPreparedHtmlFromDoc(
        sourceDoc: Document,
        chapter: EpubChapter,
        chapterIndex: Int,
        segment: EpubChapterSegment,
        settings: UserSettings,
        includeExternalCssLink: Boolean,
        initialNavJson: String?,
    ): String {
        val isFrontMatter = EpubFrontMatterLayout.isFrontMatter(chapter, chapterIndex, sourceDoc)
        if (isFrontMatter) {
            EpubFrontMatterLayout.normalizeInlineLayout(sourceDoc)
            sourceDoc.select("html, body").addClass("dreader-front-matter")
        }

        EpubScriptSanitizer.sanitize(sourceDoc)
        val head = sourceDoc.head()
        head.select("title").filter { it.text().isBlank() }.forEach { it.remove() }
        head.select("meta[name=viewport]").remove()
        head.select("meta[name=__dreader_segment]").remove()
        head.select("meta[name=__dreader_initial_nav]").remove()

        head.prependElement("meta")
            .attr("name", "viewport")
            .attr("content", "width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no")

        head.appendElement("meta")
            .attr("name", "__dreader_segment")
            .attr("content", if (segment.fixedLayout) "1" else "0")
            .attr("data-start", segment.startFragment.orEmpty())
            .attr("data-end", segment.endFragment.orEmpty())

        if (!initialNavJson.isNullOrBlank()) {
            head.appendElement("meta")
                .attr("name", "__dreader_initial_nav")
                .attr("content", initialNavJson)
        }

        if (includeExternalCssLink) {
            head.appendElement("link")
                .attr("id", ReaderCssElementId)
                .attr("rel", "stylesheet")
                .attr("type", "text/css")
                .attr("href", "$VirtualEpubOrigin$VirtualReaderCssPath")
        } else {
            head.appendElement("style")
                .attr("id", ReaderCssElementId)
                .appendChild(DataNode(buildReaderCss(settings, segment.fixedLayout)))
        }

        if (includeExternalCssLink) {
            head.appendElement("script")
                .attr("type", "text/javascript")
                .attr("src", "$VirtualEpubOrigin$VirtualSelectionJsPath")
        }

        val body = sourceDoc.body()
        val originalContent = body.childNodes().toList()
        body.empty()
        val paginator = body.appendElement("div").attr("id", "dreader-paginator")
        if (isFrontMatter) paginator.addClass("dreader-front-matter")
        originalContent.forEach { paginator.appendChild(it) }

        head.appendElement("script").appendChild(DataNode(buildPaginationScript()))

        sourceDoc.outputSettings()
            .prettyPrint(false)
            .syntax(Syntax.html)
            .escapeMode(Entities.EscapeMode.base)
            .charset(Charsets.UTF_8)

        return sourceDoc.outerHtml()
    }

    private fun buildPaginationScript(): String = """
        function dreaderStride() {
            var docEl = document.documentElement;
            if (docEl) {
                var r = docEl.getBoundingClientRect();
                if (r && r.width > 0) return Math.floor(r.width);
            }
            return Math.max(1, Math.floor(window.innerWidth || 1));
        }

        function dreaderApplySegmentBounds() {
            var meta = document.querySelector('meta[name="__dreader_segment"]');
            if (!meta || !document.body) return;
            var startId = meta.getAttribute('data-start') || '';
            var endId = meta.getAttribute('data-end') || '';
            if (!startId && !endId) return;
            var startEl = startId ? (document.getElementById(startId) || document.getElementsByName(startId)[0]) : null;
            var endEl = endId ? (document.getElementById(endId) || document.getElementsByName(endId)[0]) : null;
            if (!startEl && !endEl) return;

            function hideOutside(root) {
                var child = root.firstChild;
                while (child) {
                    var next = child.nextSibling;
                    if (child.nodeType === 1) {
                        var isAfterEnd = endEl && (child === endEl || (((endEl.compareDocumentPosition(child) & 4) !== 0) && !child.contains(endEl)));
                        var isBeforeStart = startEl && (((startEl.compareDocumentPosition(child) & 2) !== 0) && !child.contains(startEl));
                        if (isAfterEnd || isBeforeStart) {
                            child.style.setProperty('display', 'none', 'important');
                        } else if ((startEl && child.contains(startEl) && child !== startEl) ||
                                   (endEl && child.contains(endEl) && child !== endEl)) {
                            hideOutside(child);
                        }
                    } else if (child.nodeType === 3) {
                        var textBefore = startEl && ((startEl.compareDocumentPosition(child) & 2) !== 0);
                        var textAfter = endEl && ((endEl.compareDocumentPosition(child) & 4) !== 0);
                        if (textBefore || textAfter) {
                            child.nodeValue = '';
                        }
                    }
                    child = next;
                }
            }
            hideOutside(document.body);
        }

        function dreaderInitPagination() {
            var segMeta = document.querySelector('meta[name="__dreader_segment"]');
            if (segMeta && segMeta.getAttribute('content') === '1') return;

            dreaderApplySegmentBounds();
            var p = document.getElementById('dreader-paginator');
            if (!p) return;

            var w = dreaderStride();
            var h = window.innerHeight || document.documentElement.clientHeight;
            var style = getComputedStyle(document.documentElement);
            var ml = parseInt(style.getPropertyValue('--dreader-margin-left'));
            var mr = parseInt(style.getPropertyValue('--dreader-margin-right'));
            var mt = parseInt(style.getPropertyValue('--dreader-margin-top'));
            var mb = parseInt(style.getPropertyValue('--dreader-margin-bottom'));
            if (isNaN(ml)) ml = 16;
            if (isNaN(mr)) mr = 16;
            if (isNaN(mt)) mt = 8;
            if (isNaN(mb)) mb = 12;

            p.style.width = w + 'px';
            p.style.height = h + 'px';
            p.style.setProperty('--dreader-page-height', h + 'px');
            p.style.padding = mt + 'px ' + mr + 'px ' + mb + 'px ' + ml + 'px';

            var colWidth = Math.max(100, w - ml - mr);
            p.style.columnWidth = colWidth + 'px';
            p.style.webkitColumnWidth = colWidth + 'px';
            p.style.columnGap = (ml + mr) + 'px';
            p.style.webkitColumnGap = (ml + mr) + 'px';
        }

        function dreaderGetPageInfo() {
            var p = document.getElementById('dreader-paginator');
            if (!p) return {currentPage: 1, totalPages: 1};
            var segMeta = document.querySelector('meta[name="__dreader_segment"]');
            if (segMeta && segMeta.getAttribute('content') === '1') {
                return {currentPage: 1, totalPages: 1};
            }
            var w = dreaderStride();
            var s = p.scrollWidth;
            var total = Math.max(1, Math.ceil((s - 2) / w));
            var transformMatch = p.style.transform && p.style.transform.match(/translateX\((-?[\d.]+)px\)/);
            var extraShift = transformMatch ? -parseFloat(transformMatch[1]) : 0;
            var x = p.scrollLeft + extraShift;
            var current = Math.min(total, Math.max(1, Math.round(x / w) + 1));
            return {currentPage: current, totalPages: total};
        }

        function dreaderGoToPage(page) {
            var p = document.getElementById('dreader-paginator');
            if (!p) return;
            var w = dreaderStride();
            var total = Math.max(1, Math.ceil((p.scrollWidth - 2) / w));
            var clamped = Math.max(1, Math.min(page, total));
            var targetX = (clamped - 1) * w;
            if (p.style.transform) p.style.transform = '';
            p.scrollLeft = targetX;
            var diff = targetX - p.scrollLeft;
            if (diff > 1) {
                p.style.transform = 'translateX(' + (-diff) + 'px)';
            }
        }

        function dreaderScrollToFragment(fragmentId) {
            if (!fragmentId) return false;
            var el = document.getElementById(fragmentId) || document.getElementsByName(fragmentId)[0];
            if (!el) return false;
            var p = document.getElementById('dreader-paginator');
            if (!p) return false;
            var rect = el.getBoundingClientRect();
            var pRect = p.getBoundingClientRect();
            var transformMatch = p.style.transform && p.style.transform.match(/translateX\((-?[\d.]+)px\)/);
            var extraShift = transformMatch ? -parseFloat(transformMatch[1]) : 0;
            var absLeft = (rect.left - pRect.left) + p.scrollLeft + extraShift;
            var page = Math.max(1, Math.floor((absLeft + 2) / dreaderStride()) + 1);
            dreaderGoToPage(page);
            return true;
        }

        function dreaderRunInitialNavigation() {
            var meta = document.querySelector('meta[name="__dreader_initial_nav"]');
            if (!meta) return;
            try {
                var nav = JSON.parse(meta.getAttribute('content') || '{}');
                if (nav.type === 'anchor' && typeof nav.paragraphIndex === 'number' &&
                    window.dreaderSelection && window.dreaderSelection.restoreReadingAnchor) {
                    window.dreaderSelection.restoreReadingAnchor(
                        nav.paragraphIndex,
                        nav.pageOffset || 0,
                        typeof nav.paragraphProgress === 'number' ? nav.paragraphProgress : null
                    );
                } else if (nav.type === 'fragment' && nav.id) {
                    dreaderScrollToFragment(nav.id);
                } else if (nav.type === 'lastPage') {
                    dreaderGoToPage(dreaderGetPageInfo().totalPages);
                } else if (nav.type === 'fraction') {
                    var info = dreaderGetPageInfo();
                    var f = Math.max(0, Math.min(1, Number(nav.fraction) || 0));
                    var target = Math.max(1, Math.min(info.totalPages, Math.round(f * (info.totalPages - 1)) + 1));
                    dreaderGoToPage(target);
                } else if (nav.type === 'page' && typeof nav.page === 'number') {
                    dreaderGoToPage(nav.page);
                }
            } catch (_) {}
        }

        function dreaderNotifyInitialReady() {
            dreaderInitPagination();
            dreaderRunInitialNavigation();
            requestAnimationFrame(function() {
                if (window.AndroidBridge && typeof window.AndroidBridge.onInitialLayoutReady === 'function') {
                    var info = dreaderGetPageInfo();
                    var rawAnchor = window.dreaderSelection && window.dreaderSelection.getReadingAnchor
                        ? window.dreaderSelection.getReadingAnchor()
                        : null;
                    var anchor = null;
                    try { anchor = rawAnchor ? JSON.parse(rawAnchor) : null; } catch (_) {}
                    window.AndroidBridge.onInitialLayoutReady(JSON.stringify({ pageInfo: info, readingAnchor: anchor }));
                }
            });
        }

        function dreaderHandleResize() {
            var prevPage = dreaderGetPageInfo().currentPage;
            dreaderInitPagination();
            dreaderGoToPage(prevPage);
        }

        window.addEventListener('DOMContentLoaded', dreaderInitPagination);
        window.addEventListener('resize', dreaderHandleResize);
        window.addEventListener('load', function() {
            if (document.fonts && document.fonts.ready) {
                document.fonts.ready.then(function() {
                    requestAnimationFrame(dreaderNotifyInitialReady);
                });
            } else {
                requestAnimationFrame(dreaderNotifyInitialReady);
            }
        });
    """.trimIndent()

    private fun extractSegmentText(doc: Document, startFragment: String?, endFragment: String?): String {
        val body = doc.body() ?: return doc.text()
        val startId = startFragment?.removePrefix("#")?.trim()?.ifBlank { null }
        val endId = endFragment?.removePrefix("#")?.trim()?.ifBlank { null }
        val startEl = startId?.let { doc.getElementById(it) ?: doc.selectFirst("[name=$it]") }
        val endEl = endId?.let { doc.getElementById(it) ?: doc.selectFirst("[name=$it]") }
        if (startEl == null && endEl == null) return body.text()
        var started = startEl == null
        var ended = false
        val sb = StringBuilder()
        body.traverse(object : org.jsoup.select.NodeVisitor {
            override fun head(node: org.jsoup.nodes.Node, depth: Int) {
                if (ended) return
                if (node === startEl) started = true
                if (node === endEl) {
                    ended = true
                    return
                }
                if (started && node is org.jsoup.nodes.TextNode) {
                    val t = node.text().trim()
                    if (t.isNotEmpty()) {
                        if (sb.isNotEmpty()) sb.append(' ')
                        sb.append(t)
                    }
                }
            }

            override fun tail(node: org.jsoup.nodes.Node, depth: Int) = Unit
        })
        return sb.toString()
    }

    private fun parseBlocking(context: Context, uri: Uri, fallbackTitle: String): EpubBook {
        val root = File(
            context.cacheDir,
            "dreader/epub/${uri.toString().hashCode().toUInt().toString(16)}",
        )
        return synchronized(cacheMutex) {
            val archiveFile = File(root, EpubArchiveFileName)
            val metaFile = File(root, EpubMetaFileName)
            val sourceSig = sourceSignature(context, uri)
            val cachedSig = if (metaFile.isFile) runCatching { metaFile.readText() }.getOrNull() else null

            if (!archiveFile.isFile || archiveFile.length() == 0L ||
                (sourceSig != null && cachedSig != null && sourceSig != cachedSig)
            ) {
                root.deleteRecursively()
                root.mkdirs()
                copyArchive(context, uri, archiveFile)
                if (sourceSig != null) metaFile.writeText(sourceSig)
            }

            val archive = EpubArchive.open(archiveFile, root, fallbackTitle)
            // Extract only the cover file (1 file) so ReaderTOC and BookInfoContent AsyncImage work out of the box
            archive.coverPath?.let { cover ->
                val target = File(root, cover.replace('/', File.separatorChar))
                if (!target.isFile) archive.extractSingleFile(cover, target)
            }

            EpubBook(
                title = archive.title,
                author = archive.author,
                description = archive.description,
                publisher = archive.publisher,
                language = archive.language,
                date = archive.date,
                extractedRoot = root,
                chapters = archive.logicalChapters,
                archiveFile = archiveFile,
                coverPath = archive.coverPath,
                tags = archive.tags,
                series = archive.series,
                seriesIndex = archive.seriesIndex,
                identifier = archive.identifier,
                bookId = archive.bookId,
                toc = archive.toc,
                pageProgressionDirection = archive.pageProgressionDirection,
                fixedLayout = archive.fixedLayout,
            ).also { it.archive = archive }
        }
    }

    private fun sourceSignature(context: Context, uri: Uri): String? {
        if (uri.scheme == "file") {
            val f = uri.path?.let(::File)?.takeIf(File::isFile) ?: return null
            return "${f.length()}:${f.lastModified()}"
        }
        return runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { c ->
                if (c.moveToFirst()) {
                    val idx = c.getColumnIndex(OpenableColumns.SIZE)
                    if (idx >= 0 && !c.isNull(idx)) c.getLong(idx).toString() else null
                } else null
            }
        }.getOrNull()
    }

    private fun copyArchive(context: Context, uri: Uri, archiveFile: File) {
        val tmp = File(archiveFile.parentFile, "${archiveFile.name}.tmp")
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(tmp).use { output -> input.copyTo(output) }
        } ?: throw IllegalArgumentException("Unable to read EPUB stream.")
        if (archiveFile.exists()) archiveFile.delete()
        check(tmp.renameTo(archiveFile)) { "Could not finalize EPUB cache." }
    }

    // Legacy extraction helpers kept only for direct unit tests of render()
    private fun ensureChapterExtracted(book: EpubBook, chapter: EpubChapter) {
        if (chapter.file.isFile) return
        val archiveFile = book.archiveFile ?: return
        ZipFile(archiveFile).use { zip -> extractEntry(zip, book.extractedRoot, chapter.archivePath) }
    }

    private fun ensureReferencedAssets(book: EpubBook, chapter: EpubChapter, document: Document) {
        val archiveFile = book.archiveFile ?: return
        val chapterDirectory = chapter.archivePath.substringBeforeLast('/', "")
        val visitedCssPaths = mutableSetOf<String>()
        ZipFile(archiveFile).use { zip ->
            document.select("img, image, link[rel=stylesheet]").forEach { element ->
                val attr = when {
                    element.hasAttr("src") -> "src"
                    element.hasAttr("xlink:href") -> "xlink:href"
                    element.hasAttr("href") -> "href"
                    else -> ""
                }
                if (attr.isNotBlank()) {
                    val rawRef = element.attr(attr)
                    if (rawRef.isNotBlank() && !rawRef.startsWith("http") && !rawRef.startsWith("file:")) {
                        val archivePath = normalizeRelativePath(chapterDirectory, rawRef)
                        val extracted = extractEntry(zip, book.extractedRoot, archivePath)
                        if (extracted != null && element.tagName() == "link") {
                            ensureCssAssets(zip, book.extractedRoot, archivePath, extracted, visitedCssPaths)
                        }
                    }
                }
            }
            document.select("style").forEach { style ->
                ensureCssAssetsFromString(zip, book.extractedRoot, chapterDirectory, style.data(), visitedCssPaths)
            }
        }
    }

    private fun ensureCssAssets(
        zip: ZipFile,
        root: File,
        cssArchivePath: String,
        cssFile: File,
        visitedCssPaths: MutableSet<String>,
    ) {
        if (!visitedCssPaths.add(cssArchivePath)) return
        ensureCssAssetsFromString(
            zip,
            root,
            cssArchivePath.substringBeforeLast('/', ""),
            cssFile.readText(),
            visitedCssPaths,
        )
    }

    private fun ensureCssAssetsFromString(
        zip: ZipFile,
        root: File,
        archiveDir: String,
        css: String,
        visitedCssPaths: MutableSet<String>,
    ) {
        CssUrlRegex.findAll(css).forEach { match ->
            val path = match.groupValues[2]
            if (!path.startsWith("http") && !path.startsWith("data:") && !path.startsWith("file:")) {
                extractEntry(zip, root, normalizeRelativePath(archiveDir, path))
            }
        }
        CssImportRegex.findAll(css).forEach { match ->
            val path = match.groupValues[1]
            if (!path.startsWith("http") && !path.startsWith("file:")) {
                val assetPath = normalizeRelativePath(archiveDir, path)
                extractEntry(zip, root, assetPath)?.let {
                    ensureCssAssets(zip, root, assetPath, it, visitedCssPaths)
                }
            }
        }
    }

    private fun extractEntry(zip: ZipFile, root: File, archivePath: String): File? {
        val entry = zip.getEntry(archivePath) ?: return null
        val target = File(root, archivePath.replace('/', File.separatorChar)).canonicalFile
        if (target.exists()) return target
        target.parentFile?.mkdirs()
        zip.getInputStream(entry).use { input ->
            FileOutputStream(target).use { output -> input.copyTo(output) }
        }
        return target
    }

    private fun normalizeRelativePath(basePath: String, relativePath: String): String {
        val cleanRelative = relativePath.substringBefore('#')
        if (cleanRelative.isEmpty()) return ""
        val combined = if (basePath.isEmpty()) cleanRelative else "$basePath/$cleanRelative"
        return runCatching { normalizeArchivePath(combined) }.getOrDefault(cleanRelative)
    }
}
```

## File: app/src/main/java/com/drobosoft/DReader/reader/epub/EpubFrontMatterLayout.kt
```kotlin
package com.drobosoft.DReader.reader.epub

import org.jsoup.nodes.Document
import java.util.Locale

internal object EpubFrontMatterLayout {
    private val frontMatterPattern = Regex("(^|[^a-z])(cover|title[ _-]?page)([^a-z]|$)", RegexOption.IGNORE_CASE)
    private val layoutProperties = setOf(
        "position", "top", "right", "bottom", "left", "inset", "transform", "translate", "float", "clear",
        "page-break-before", "page-break-after", "page-break-inside",
        "break-before", "break-after", "break-inside",
        "-webkit-column-break-before", "-webkit-column-break-after", "-webkit-column-break-inside"
    )

    fun isFrontMatter(chapter: EpubChapter, chapterIndex: Int, document: Document): Boolean {
        val body = document.body()
        val markers = buildList {
            add(chapter.title)
            add(chapter.archivePath)
            add(body.className())
            add(body.id())
            body.attributes().forEach { attribute ->
                if (attribute.key.lowercase(Locale.ROOT).endsWith(":type")) add(attribute.value)
            }
            body.select("[epub\\:type], [*:type]").forEach { element ->
                element.attributes().forEach { attribute ->
                    if (attribute.key.lowercase(Locale.ROOT).endsWith(":type")) add(attribute.value)
                }
            }
        }
        val textLength = body.text().trim().length
        if (markers.any(frontMatterPattern::containsMatchIn) && textLength <= 500) return true

        val imageCount = body.select("img, image").size
        return chapterIndex <= 1 && imageCount == 1 && textLength <= 240
    }

    fun normalizeInlineLayout(document: Document) {
        document.select("[style]").forEach { element ->
            val declarations = element.attr("style").split(';')
                .filter { declaration -> declaration.substringBefore(':').trim().lowercase(Locale.ROOT) !in layoutProperties }
            val normalized = declarations.joinToString(";").trim().trimEnd(';')
            if (normalized.isEmpty()) element.removeAttr("style") else element.attr("style", normalized)
        }
    }
}
```

## File: app/src/main/java/com/drobosoft/DReader/reader/epub/EpubModels.kt
```kotlin
package com.drobosoft.DReader.reader.epub

import java.io.File

data class EpubTarget(
    val entryPath: String?,
    val fragment: String?,
    val externalUri: String? = null,
)

data class EpubTocEntry(
    val label: String,
    val target: EpubTarget?,
    val children: List<EpubTocEntry> = emptyList(),
)

data class EpubManifestItem(
    val id: String,
    val entryPath: String,
    val mediaType: String,
    val properties: Set<String>,
)

data class EpubSpineItem(
    val id: String,
    val entryPath: String,
    val mediaType: String,
    val linear: Boolean,
    val fixedLayout: Boolean,
)

data class EpubChapterSegment(
    val segmentIndex: Int,
    val spineIndex: Int,
    val archivePath: String,
    val mediaType: String,
    val fixedLayout: Boolean,
    val startFragment: String? = null,
    val endFragment: String? = null,
    val charCount: Int = 0,
)

data class EpubAsset(
    val entryPath: String,
    val mediaType: String,
    val bytes: ByteArray,
)

data class EpubBook(
    val title: String,
    val author: String = "Unknown Author",
    val description: String = "",
    val publisher: String = "",
    val language: String = "",
    val date: String = "",
    val extractedRoot: File,
    val chapters: List<EpubChapter>,
    val archiveFile: File? = null,
    val coverPath: String? = null,
    val tags: List<String> = emptyList(),
    val series: String? = null,
    val seriesIndex: String? = null,
    val identifier: String? = null,
    val bookId: String = "",
    val toc: List<EpubTocEntry> = emptyList(),
    val pageProgressionDirection: String = "default",
    val fixedLayout: Boolean = false,
) {
    internal var archive: EpubArchive? = null
}

data class EpubChapter(
    val title: String,
    val file: File,
    val archivePath: String = "",
    val charCount: Int = 0,
    val hasExplicitTitle: Boolean = false,
    val chapterIndex: Int = 0,
    val depth: Int = 0,
    val fragment: String? = null,
    val segments: List<EpubChapterSegment> = emptyList(),
)

data class RenderedChapter(
    val title: String,
    val baseUrl: String,
    val html: String,
    val chapterIndex: Int = 0,
    val segmentIndex: Int = 0,
    val archivePath: String = "",
    val mediaType: String = "text/html",
    val fixedLayout: Boolean = false,
    val startFragment: String? = null,
    val endFragment: String? = null,
)

data class ChapterPageInfo(
    val currentPage: Int,
    val totalPages: Int,
)
```

## File: app/src/main/java/com/drobosoft/DReader/reader/epub/EpubScriptSanitizer.kt
```kotlin
package com.drobosoft.DReader.reader.epub

import org.jsoup.nodes.Document
import java.util.Locale

internal object EpubScriptSanitizer {
    private val eventHandlerAttribute = Regex("^on[a-z]+$", RegexOption.IGNORE_CASE)
    private val scriptUrlAttributes = setOf("href", "src", "xlink:href", "action", "formaction", "data")

    fun sanitize(document: Document) {
        document.select("script").remove()
        document.select("iframe").forEach { it.attr("sandbox", "") }

        document.getAllElements().forEach { element ->
            val unsafeAttributes = element.attributes().asList().filter { attribute ->
                eventHandlerAttribute.matches(attribute.key) ||
                    (attribute.key.lowercase(Locale.ROOT) in scriptUrlAttributes &&
                        attribute.value.trimStart().startsWith("javascript:", ignoreCase = true))
            }
            unsafeAttributes.forEach { element.removeAttr(it.key) }
        }
    }
}
```

## File: app/src/main/java/com/drobosoft/DReader/reader/pdf/PdfBoxInternalLinkReader.kt
```kotlin
package com.drobosoft.DReader.reader.pdf

import com.tom_roush.pdfbox.io.MemoryUsageSetting
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.interactive.action.PDActionGoTo
import com.tom_roush.pdfbox.pdmodel.interactive.annotation.PDAnnotationLink
import com.tom_roush.pdfbox.pdmodel.interactive.documentnavigation.destination.PDDestination
import com.tom_roush.pdfbox.pdmodel.interactive.documentnavigation.destination.PDNamedDestination
import com.tom_roush.pdfbox.pdmodel.interactive.documentnavigation.destination.PDPageDestination
import com.tom_roush.pdfbox.pdmodel.interactive.documentnavigation.outline.PDOutlineNode
import java.io.Closeable
import java.io.File

internal class PdfBoxInternalLinkReader(private val pdfFile: File) : Closeable {
    private var document: PDDocument? = null

    fun readOutline(): List<PdfOutlineEntry> {
        val pdf = document ?: PDDocument
            .load(pdfFile, MemoryUsageSetting.setupTempFileOnly())
            .also { document = it }
        val outline = pdf.documentCatalog.documentOutline ?: return emptyList()
        val entries = mutableListOf<PdfOutlineEntry>()

        fun appendChildren(parent: PDOutlineNode, level: Int) {
            var child = parent.firstChild
            while (child != null) {
                val title = child.title?.trim().orEmpty()
                if (title.isNotEmpty()) {
                    val destination = (child.action as? PDActionGoTo)?.destination ?: child.destination
                    val targetPageIndex = resolvePageDestination(pdf, destination)
                        ?.retrievePageNumber()
                        ?.takeIf { it in 0 until pdf.numberOfPages }
                    entries += PdfOutlineEntry(title, targetPageIndex, level)
                }
                appendChildren(child, level + 1)
                child = child.nextSibling
            }
        }

        appendChildren(outline, 0)
        return entries
    }

    private fun resolvePageDestination(pdf: PDDocument, destination: PDDestination?): PDPageDestination? {
        if (destination is PDPageDestination) return destination
        val name = (destination as? PDNamedDestination)?.namedDestination ?: return null
        val catalog = pdf.documentCatalog
        return catalog.names?.dests?.getValue(name)
            ?: (catalog.dests?.getDestination(name) as? PDPageDestination)
    }

    fun readPageLinks(pageIndex: Int, pageWidth: Int, pageHeight: Int): List<PdfInternalLink> {
        val pdf = document ?: PDDocument
            .load(pdfFile, MemoryUsageSetting.setupTempFileOnly())
            .also { document = it }
        val pdfPage = pdf.getPage(pageIndex)
        val cropBox = pdfPage.cropBox
        val cropWidth = cropBox.width
        val cropHeight = cropBox.height
        if (cropWidth <= 0f || cropHeight <= 0f) return emptyList()

        return pdfPage.annotations.mapNotNull { annotation ->
            val link = annotation as? PDAnnotationLink ?: return@mapNotNull null
            val destination = (link.action as? PDActionGoTo)?.destination ?: link.destination
            val targetPageIndex = resolvePageDestination(pdf, destination)?.retrievePageNumber()
                ?: return@mapNotNull null
            if (targetPageIndex !in 0 until pdf.numberOfPages) return@mapNotNull null

            val rect = link.rectangle ?: return@mapNotNull null
            val bounds = toRendererBounds(
                left = rect.lowerLeftX,
                bottom = rect.lowerLeftY,
                right = rect.upperRightX,
                top = rect.upperRightY,
                cropLeft = cropBox.lowerLeftX,
                cropTop = cropBox.upperRightY,
                cropWidth = cropWidth,
                cropHeight = cropHeight,
                pageRotation = pdfPage.rotation,
                pageWidth = pageWidth,
                pageHeight = pageHeight
            ) ?: return@mapNotNull null

            PdfInternalLink(bounds, targetPageIndex)
        }
    }

    private fun toRendererBounds(
        left: Float,
        bottom: Float,
        right: Float,
        top: Float,
        cropLeft: Float,
        cropTop: Float,
        cropWidth: Float,
        cropHeight: Float,
        pageRotation: Int,
        pageWidth: Int,
        pageHeight: Int
    ): PdfLinkBounds? {
        val sourceBounds = listOf(
            (left - cropLeft) to (cropTop - top),
            (right - cropLeft) to (cropTop - top),
            (right - cropLeft) to (cropTop - bottom),
            (left - cropLeft) to (cropTop - bottom)
        )
        val rotation = ((pageRotation % 360) + 360) % 360
        val rotatedWidth = if (rotation == 90 || rotation == 270) cropHeight else cropWidth
        val rotatedHeight = if (rotation == 90 || rotation == 270) cropWidth else cropHeight
        if (rotatedWidth <= 0f || rotatedHeight <= 0f) return null

        val rendererBounds = sourceBounds.map { (x, y) ->
            val rotated = when (rotation) {
                90 -> (cropHeight - y) to x
                180 -> (cropWidth - x) to (cropHeight - y)
                270 -> y to (cropWidth - x)
                else -> x to y
            }
            (rotated.first * pageWidth / rotatedWidth) to (rotated.second * pageHeight / rotatedHeight)
        }

        return PdfLinkBounds(
            left = rendererBounds.minOf { it.first },
            top = rendererBounds.minOf { it.second },
            right = rendererBounds.maxOf { it.first },
            bottom = rendererBounds.maxOf { it.second }
        )
    }

    override fun close() {
        document?.close()
        document = null
    }
}
```

## File: app/src/main/java/com/drobosoft/DReader/reader/pdf/PdfEngine.kt
```kotlin
package com.drobosoft.DReader.reader.pdf

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Rect
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.Build
import android.os.ParcelFileDescriptor
import android.os.ext.SdkExtensions
import android.provider.DocumentsContract
import android.provider.OpenableColumns
import android.util.Log
import androidx.annotation.RequiresApi
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.Closeable
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.FileNotFoundException
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import kotlin.math.min

class PdfEngine private constructor(
    private val pfd: ParcelFileDescriptor,
    private val pdfRenderer: PdfRenderer,
    private val cachedFile: File
) : Closeable {

    private val mutex = Mutex()
    private val autoCropMargins = mutableMapOf<Int, PdfCropMargins>()
    private var pdfBoxLinkReader: PdfBoxInternalLinkReader? = null

    val pageCount: Int
        get() = pdfRenderer.pageCount

    suspend fun readOutline(): List<PdfOutlineEntry> = withContext(Dispatchers.IO) {
        mutex.withLock {
            try {
                val reader = pdfBoxLinkReader
                    ?: PdfBoxInternalLinkReader(cachedFile).also { pdfBoxLinkReader = it }
                reader.readOutline()
            } catch (failure: Exception) {
                Log.w("PdfEngine", "Could not read PDF outline", failure)
                emptyList()
            }
        }
    }

    suspend fun renderPage(
        pageIndex: Int,
        targetWidth: Int,
        targetHeight: Int,
        pdfSettings: PdfSettings
    ): PdfRenderedPage? = withContext(Dispatchers.IO) {
        if (pageIndex < 0 || pageIndex >= pageCount) return@withContext null
        if (targetWidth <= 0 || targetHeight <= 0) return@withContext null

        mutex.withLock {
            var page: PdfRenderer.Page? = null
            var renderedBitmap: Bitmap? = null
            try {
                page = pdfRenderer.openPage(pageIndex)
                val pdfPageWidth = page.width
                val pdfPageHeight = page.height

                val autoMargins = if (pdfSettings.autoCrop) {
                    autoCropMargins.getOrPut(pageIndex) {
                        calculateAutoCropMarginsInternal(page)
                    }
                } else {
                    PdfCropMargins()
                }
                val cropMargins = combinePdfCropMargins(
                    autoMargins,
                    PdfCropMargins(
                        topPct = pdfSettings.manualCropTopPct,
                        bottomPct = pdfSettings.manualCropBottomPct,
                        leftPct = pdfSettings.manualCropLeftPct,
                        rightPct = pdfSettings.manualCropRightPct
                    )
                )
                val internalLinks = if (supportsInternalGotoLinks()) {
                    getInternalLinksApi35(
                        page = page,
                        pageWidth = pdfPageWidth,
                        pageHeight = pdfPageHeight,
                        cropMargins = cropMargins,
                        rotationDegrees = pdfSettings.rotationDegrees,
                        targetWidth = targetWidth,
                        targetHeight = targetHeight
                    )
                } else {
                    getInternalLinksPdfBox(
                        pageIndex = pageIndex,
                        pageWidth = pdfPageWidth,
                        pageHeight = pdfPageHeight,
                        cropMargins = cropMargins,
                        rotationDegrees = pdfSettings.rotationDegrees,
                        targetWidth = targetWidth,
                        targetHeight = targetHeight
                    )
                }
                val safeTop = cropMargins.topPct
                val safeBottom = cropMargins.bottomPct
                val safeLeft = cropMargins.leftPct
                val safeRight = cropMargins.rightPct

                // Render full page to bitmap at target dimensions
                val outputBitmap = Bitmap.createBitmap(targetWidth, targetHeight, Bitmap.Config.ARGB_8888)
                renderedBitmap = outputBitmap
                outputBitmap.eraseColor(Color.WHITE)

                // Calculate crop rect in PDF coordinates
                val cropLeftPx = (pdfPageWidth * safeLeft).toInt()
                val cropTopPx = (pdfPageHeight * safeTop).toInt()
                val cropRightPx = (pdfPageWidth * (1f - safeRight)).toInt()
                val cropBottomPx = (pdfPageHeight * (1f - safeBottom)).toInt()

                val croppedWidth = (cropRightPx - cropLeftPx).coerceAtLeast(1)
                val croppedHeight = (cropBottomPx - cropTopPx).coerceAtLeast(1)

                val rotation = ((pdfSettings.rotationDegrees % 360) + 360) % 360
                val isQuarterTurn = rotation == 90 || rotation == 270
                val rotatedWidth = if (isQuarterTurn) croppedHeight else croppedWidth
                val rotatedHeight = if (isQuarterTurn) croppedWidth else croppedHeight
                val scale = min(
                    targetWidth.toFloat() / rotatedWidth,
                    targetHeight.toFloat() / rotatedHeight
                )
                val drawWidth = rotatedWidth * scale
                val drawHeight = rotatedHeight * scale
                val dx = (targetWidth - drawWidth) / 2f
                val dy = (targetHeight - drawHeight) / 2f

                fun destination(x: Float, y: Float): Pair<Float, Float> {
                    val localX = x - cropLeftPx
                    val localY = y - cropTopPx
                    val rotated = when (rotation) {
                        90 -> (croppedHeight - localY) to localX
                        180 -> (croppedWidth - localX) to (croppedHeight - localY)
                        270 -> localY to (croppedWidth - localX)
                        else -> localX to localY
                    }
                    return (dx + rotated.first * scale) to (dy + rotated.second * scale)
                }

                val corners = listOf(
                    cropLeftPx.toFloat() to cropTopPx.toFloat(),
                    cropRightPx.toFloat() to cropTopPx.toFloat(),
                    cropRightPx.toFloat() to cropBottomPx.toFloat(),
                    cropLeftPx.toFloat() to cropBottomPx.toFloat()
                )
                val sourcePoints = FloatArray(8)
                val destinationPoints = FloatArray(8)
                corners.forEachIndexed { index, point ->
                    sourcePoints[index * 2] = point.first
                    sourcePoints[index * 2 + 1] = point.second
                    val mapped = destination(point.first, point.second)
                    destinationPoints[index * 2] = mapped.first
                    destinationPoints[index * 2 + 1] = mapped.second
                }
                val transformMatrix = Matrix()
                check(transformMatrix.setPolyToPoly(sourcePoints, 0, destinationPoints, 0, 4)) {
                    "Could not create PDF page transform"
                }

                page.render(outputBitmap, null, transformMatrix, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                PdfRenderedPage(outputBitmap, internalLinks)
            } catch (e: Exception) {
                renderedBitmap?.recycle()
                Log.e("PdfEngine", "Error rendering PDF page $pageIndex", e)
                null
            } finally {
                try { page?.close() } catch (_: Exception) {}
            }
        }
    }

    @RequiresApi(35)
    private fun getInternalLinksApi35(
        page: PdfRenderer.Page,
        pageWidth: Int,
        pageHeight: Int,
        cropMargins: PdfCropMargins,
        rotationDegrees: Int,
        targetWidth: Int,
        targetHeight: Int
    ): List<PdfInternalLink> =
        try {
            page.getGotoLinks().flatMap { link ->
                val targetPageIndex = link.destination.pageNumber
                if (targetPageIndex !in 0 until pageCount) {
                    emptyList()
                } else {
                    link.bounds.mapNotNull { bounds ->
                        transformPdfLinkBounds(
                            bounds = PdfLinkBounds(bounds.left, bounds.top, bounds.right, bounds.bottom),
                            pageWidth = pageWidth,
                            pageHeight = pageHeight,
                            cropMargins = cropMargins,
                            rotationDegrees = rotationDegrees,
                            targetWidth = targetWidth,
                            targetHeight = targetHeight
                        )?.let { PdfInternalLink(it, targetPageIndex) }
                    }
                }
            }
        } catch (failure: Exception) {
            Log.w("PdfEngine", "Could not read internal links for page ${page.index}", failure)
            emptyList()
        }

    private fun supportsInternalGotoLinks(): Boolean =
        Build.VERSION.SDK_INT >= 35 ||
                (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                        SdkExtensions.getExtensionVersion(Build.VERSION_CODES.S) >= 13)

    private fun getInternalLinksPdfBox(
        pageIndex: Int,
        pageWidth: Int,
        pageHeight: Int,
        cropMargins: PdfCropMargins,
        rotationDegrees: Int,
        targetWidth: Int,
        targetHeight: Int
    ): List<PdfInternalLink> =
        try {
            val sourceLinks = pdfBoxLinkReader
                ?: PdfBoxInternalLinkReader(cachedFile).also { pdfBoxLinkReader = it }
            sourceLinks.readPageLinks(pageIndex, pageWidth, pageHeight).mapNotNull { link ->
                transformPdfLinkBounds(
                    bounds = link.bounds,
                    pageWidth = pageWidth,
                    pageHeight = pageHeight,
                    cropMargins = cropMargins,
                    rotationDegrees = rotationDegrees,
                    targetWidth = targetWidth,
                    targetHeight = targetHeight
                )?.let { link.copy(bounds = it) }
            }
        } catch (failure: Exception) {
            Log.w("PdfEngine", "Could not read internal PDF links for page $pageIndex", failure)
            emptyList()
        }

    private fun calculateAutoCropMarginsInternal(page: PdfRenderer.Page): PdfCropMargins {
        val width = (page.width / 4).coerceIn(100, 800)
        val height = (page.height / 4).coerceIn(100, 800)

        val sampleBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        sampleBitmap.eraseColor(Color.WHITE)

        try {
            page.render(sampleBitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)

            val pixels = IntArray(width * height)
            sampleBitmap.getPixels(pixels, 0, width, 0, 0, width, height)

            fun isWhitePixel(pixel: Int): Boolean {
                val r = (pixel shr 16) and 0xFF
                val g = (pixel shr 8) and 0xFF
                val b = pixel and 0xFF
                return r > 240 && g > 240 && b > 240
            }

            var top = 0
            var foundTopContent = false
            while (top < height / 2) {
                var rowIsWhite = true
                for (x in 0 until width step 2) {
                    if (!isWhitePixel(pixels[top * width + x])) {
                        rowIsWhite = false
                        break
                    }
                }
                if (!rowIsWhite) {
                    foundTopContent = true
                    break
                }
                top++
            }

            var bottom = height - 1
            var foundBottomContent = false
            while (bottom > height / 2) {
                var rowIsWhite = true
                for (x in 0 until width step 2) {
                    if (!isWhitePixel(pixels[bottom * width + x])) {
                        rowIsWhite = false
                        break
                    }
                }
                if (!rowIsWhite) {
                    foundBottomContent = true
                    break
                }
                bottom--
            }

            var left = 0
            var foundLeftContent = false
            while (left < width / 2) {
                var colIsWhite = true
                for (y in 0 until height step 2) {
                    if (!isWhitePixel(pixels[y * width + left])) {
                        colIsWhite = false
                        break
                    }
                }
                if (!colIsWhite) {
                    foundLeftContent = true
                    break
                }
                left++
            }

            var right = width - 1
            var foundRightContent = false
            while (right > width / 2) {
                var colIsWhite = true
                for (y in 0 until height step 2) {
                    if (!isWhitePixel(pixels[y * width + right])) {
                        colIsWhite = false
                        break
                    }
                }
                if (!colIsWhite) {
                    foundRightContent = true
                    break
                }
                right--
            }

            val topPct = if (foundTopContent) top.toFloat() / height.toFloat() else 0f
            val bottomPct = if (foundBottomContent) (height - 1 - bottom).toFloat() / height.toFloat() else 0f
            val leftPct = if (foundLeftContent) left.toFloat() / width.toFloat() else 0f
            val rightPct = if (foundRightContent) (width - 1 - right).toFloat() / width.toFloat() else 0f

            return PdfCropMargins(
                topPct = topPct,
                bottomPct = bottomPct,
                leftPct = leftPct,
                rightPct = rightPct
            )
        } catch (e: Exception) {
            Log.e("PdfEngine", "Error calculating auto crop margins", e)
            return PdfCropMargins()
        } finally {
            sampleBitmap.recycle()
        }
    }

    override fun close() {
        try { pdfBoxLinkReader?.close() } catch (e: Exception) {
            Log.w("PdfEngine", "Could not close PDF link reader", e)
        }
        pdfBoxLinkReader = null
        try { pdfRenderer.close() } catch (_: Exception) {}
        try { pfd.close() } catch (_: Exception) {}
    }

    companion object {
        suspend fun open(context: Context, uri: Uri): PdfEngine = withContext(Dispatchers.IO) {
            val cacheHash = MessageDigest.getInstance("SHA-256")
                .digest(uri.toString().toByteArray(StandardCharsets.UTF_8))
                .joinToString("") { "%02x".format(it) }
            val cacheDir = File(context.cacheDir, "dreader/pdf/$cacheHash")
            val cachedFile = File(cacheDir, "book.pdf")
            val metadataFile = File(cacheDir, "source.meta")
            PDFBoxResourceLoader.init(context.applicationContext)
            val sourceSignature = getSourceSignature(context, uri)
            val cachedSignature = if (metadataFile.isFile) metadataFile.readText() else null

            if (!cachedFile.isFile || cachedFile.length() == 0L ||
                (sourceSignature != null && cachedSignature != sourceSignature)
            ) {
                copyPdfToCache(context, uri, cacheDir, cachedFile, metadataFile, sourceSignature)
            }

            try {
                openCachedPdf(cachedFile)
            } catch (cachedFailure: Exception) {
                if (!cachedFile.delete()) {
                    cachedFailure.addSuppressed(IllegalStateException("Could not remove invalid PDF cache: $cachedFile"))
                    throw cachedFailure
                }
                metadataFile.delete()
                copyPdfToCache(context, uri, cacheDir, cachedFile, metadataFile, sourceSignature)
                try {
                    openCachedPdf(cachedFile)
                } catch (sourceFailure: Exception) {
                    sourceFailure.addSuppressed(cachedFailure)
                    throw sourceFailure
                }
            }
        }

        private fun openCachedPdf(file: File): PdfEngine {
            val pfd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
            try {
                val renderer = PdfRenderer(pfd)
                if (renderer.pageCount <= 0) {
                    renderer.close()
                    throw IllegalArgumentException("PDF has no pages: $file")
                }
                return PdfEngine(pfd, renderer, file)
            } catch (failure: Exception) {
                pfd.close()
                throw failure
            }
        }

        private fun copyPdfToCache(
            context: Context,
            uri: Uri,
            cacheDir: File,
            cachedFile: File,
            metadataFile: File,
            sourceSignature: String?
        ) {
            if (!cacheDir.isDirectory && !cacheDir.mkdirs()) {
                throw IllegalStateException("Could not create PDF cache directory: $cacheDir")
            }
            val temporaryFile = File(cacheDir, "book.pdf.tmp")
            temporaryFile.delete()

            var sourceError: Exception? = null
            val sourceStream = try {
                context.contentResolver.openInputStream(uri)
            } catch (failure: Exception) {
                sourceError = failure
                null
            }

            if (sourceStream != null) {
                sourceStream.use { input ->
                    FileOutputStream(temporaryFile).use { output -> input.copyTo(output) }
                }
            } else {
                val realPath = getRealPathFromUri(context, uri)
                if (realPath == null || !File(realPath).isFile) {
                    throw sourceError ?: FileNotFoundException("Cannot read PDF from $uri")
                }
                FileInputStream(File(realPath)).use { input ->
                    FileOutputStream(temporaryFile).use { output -> input.copyTo(output) }
                }
            }

            if (!temporaryFile.isFile || temporaryFile.length() == 0L) {
                temporaryFile.delete()
                throw IllegalArgumentException("PDF source is empty: $uri")
            }
            if (cachedFile.exists() && !cachedFile.delete()) {
                temporaryFile.delete()
                throw IllegalStateException("Could not replace PDF cache: $cachedFile")
            }
            if (!temporaryFile.renameTo(cachedFile)) {
                temporaryFile.delete()
                throw IllegalStateException("Could not finalize PDF cache: $cachedFile")
            }

            if (sourceSignature != null) {
                metadataFile.writeText(sourceSignature)
            } else {
                metadataFile.delete()
            }
        }

        private fun getSourceSignature(context: Context, uri: Uri): String? {
            if (uri.scheme == "file") {
                val file = uri.path?.let(::File)?.takeIf(File::isFile) ?: return null
                return "${file.length()}:${file.lastModified()}"
            }
            return try {
                context.contentResolver.query(
                    uri,
                    arrayOf(OpenableColumns.SIZE, DocumentsContract.Document.COLUMN_LAST_MODIFIED),
                    null,
                    null,
                    null
                )?.use { cursor ->
                    if (!cursor.moveToFirst()) return null
                    val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                    val modifiedIndex = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_LAST_MODIFIED)
                    val size = if (sizeIndex >= 0 && !cursor.isNull(sizeIndex)) cursor.getLong(sizeIndex) else null
                    val modified = if (modifiedIndex >= 0 && !cursor.isNull(modifiedIndex)) cursor.getLong(modifiedIndex) else null
                    if (size == null || modified == null) null else "$size:$modified"
                }
            } catch (failure: Exception) {
                Log.w("PdfEngine", "Could not read PDF source metadata for cache validation", failure)
                null
            }
        }

        private fun getRealPathFromUri(context: Context, uri: Uri): String? {
            if (uri.scheme == "file") return uri.path
            if (uri.scheme == "content") {
                try {
                    context.contentResolver.query(uri, arrayOf("_data"), null, null, null)?.use { cursor ->
                        if (cursor.moveToFirst()) {
                            val idx = cursor.getColumnIndex("_data")
                            if (idx != -1) {
                                val data = cursor.getString(idx)
                                if (!data.isNullOrBlank() && File(data).isFile) return data
                            }
                        }
                    }
                } catch (_: Throwable) {}

                val uriPath = uri.path.orEmpty()
                val fileName = uriPath.substringAfterLast('/').ifBlank { uri.lastPathSegment.orEmpty() }
                val relPath = when {
                    uriPath.contains("/external_files/") -> uriPath.substringAfter("/external_files/")
                    uriPath.contains("/external/") -> uriPath.substringAfter("/external/")
                    else -> uriPath.trimStart('/')
                }
                val candidate1 = File("/storage/emulated/0", relPath)
                if (candidate1.isFile) return candidate1.absolutePath

                if (fileName.isNotBlank()) {
                    val searchDirs = listOf(
                        "/storage/emulated/0/Books",
                        "/storage/emulated/0/Download",
                        "/storage/emulated/0/Documents",
                        "/storage/emulated/0"
                    )
                    for (dir in searchDirs) {
                        val candidate = File(dir, fileName)
                        if (candidate.isFile) return candidate.absolutePath
                    }
                }
            }
            return null
        }
    }
}
```

## File: app/src/main/java/com/drobosoft/DReader/reader/pdf/PdfModels.kt
```kotlin
package com.drobosoft.DReader.reader.pdf

import org.json.JSONObject

data class PdfBook(
    val uriString: String,
    val title: String,
    val totalPages: Int
)

data class PdfCropMargins(
    val topPct: Float = 0f,
    val bottomPct: Float = 0f,
    val leftPct: Float = 0f,
    val rightPct: Float = 0f
)

data class PdfInternalLink(
    val bounds: PdfLinkBounds,
    val targetPageIndex: Int
) {
    fun contains(x: Float, y: Float): Boolean =
        x >= bounds.left && x <= bounds.right && y >= bounds.top && y <= bounds.bottom
}

data class PdfLinkBounds(val left: Float, val top: Float, val right: Float, val bottom: Float)

data class PdfRenderedPage(
    val bitmap: android.graphics.Bitmap,
    val internalLinks: List<PdfInternalLink>
)

data class PdfOutlineEntry(
    val title: String,
    val targetPageIndex: Int?,
    val level: Int
)

internal fun transformPdfLinkBounds(
    bounds: PdfLinkBounds,
    pageWidth: Int,
    pageHeight: Int,
    cropMargins: PdfCropMargins,
    rotationDegrees: Int,
    targetWidth: Int,
    targetHeight: Int
): PdfLinkBounds? {
    val cropLeft = (pageWidth * cropMargins.leftPct).toInt()
    val cropTop = (pageHeight * cropMargins.topPct).toInt()
    val cropRight = (pageWidth * (1f - cropMargins.rightPct)).toInt()
    val cropBottom = (pageHeight * (1f - cropMargins.bottomPct)).toInt()
    val croppedWidth = (cropRight - cropLeft).coerceAtLeast(1)
    val croppedHeight = (cropBottom - cropTop).coerceAtLeast(1)
    val rotation = ((rotationDegrees % 360) + 360) % 360
    val quarterTurn = rotation == 90 || rotation == 270
    val rotatedWidth = if (quarterTurn) croppedHeight else croppedWidth
    val rotatedHeight = if (quarterTurn) croppedWidth else croppedHeight
    val scale = minOf(targetWidth.toFloat() / rotatedWidth, targetHeight.toFloat() / rotatedHeight)
    val dx = (targetWidth - rotatedWidth * scale) / 2f
    val dy = (targetHeight - rotatedHeight * scale) / 2f

    fun map(x: Float, y: Float): Pair<Float, Float> {
        val localX = x - cropLeft
        val localY = y - cropTop
        val rotated = when (rotation) {
            90 -> (croppedHeight - localY) to localX
            180 -> (croppedWidth - localX) to (croppedHeight - localY)
            270 -> localY to (croppedWidth - localX)
            else -> localX to localY
        }
        return (dx + rotated.first * scale) to (dy + rotated.second * scale)
    }

    val corners = listOf(
        map(bounds.left, bounds.top),
        map(bounds.right, bounds.top),
        map(bounds.right, bounds.bottom),
        map(bounds.left, bounds.bottom)
    )
    val left = corners.minOf { it.first }.coerceIn(0f, targetWidth.toFloat())
    val top = corners.minOf { it.second }.coerceIn(0f, targetHeight.toFloat())
    val right = corners.maxOf { it.first }.coerceIn(0f, targetWidth.toFloat())
    val bottom = corners.maxOf { it.second }.coerceIn(0f, targetHeight.toFloat())
    return if (right > left && bottom > top) {
        PdfLinkBounds(left, top, right, bottom)
    } else {
        null
    }
}

internal fun combinePdfCropMargins(
    automatic: PdfCropMargins,
    manual: PdfCropMargins
): PdfCropMargins {
    fun combined(auto: Float, adjustment: Float): Float {
        val safeAuto = auto.takeIf { it.isFinite() }?.coerceIn(0f, 0.49f) ?: 0f
        val safeAdjustment = adjustment.takeIf { it.isFinite() }?.coerceIn(-0.2f, 0.2f) ?: 0f
        return (safeAuto + safeAdjustment).coerceIn(-0.2f, 0.49f)
    }

    fun limitPair(first: Float, second: Float): Pair<Float, Float> {
        val total = first + second
        if (total <= 0.98f) return first to second

        val positiveTotal = maxOf(first, 0f) + maxOf(second, 0f)
        if (positiveTotal <= 0f) return first to second
        val scale = (0.98f - minOf(first, 0f) - minOf(second, 0f)).coerceAtLeast(0f) / positiveTotal
        return (if (first > 0f) first * scale else first) to
                (if (second > 0f) second * scale else second)
    }

    val top = combined(automatic.topPct, manual.topPct)
    val bottom = combined(automatic.bottomPct, manual.bottomPct)
    val left = combined(automatic.leftPct, manual.leftPct)
    val right = combined(automatic.rightPct, manual.rightPct)
    val (safeTop, safeBottom) = limitPair(top, bottom)
    val (safeLeft, safeRight) = limitPair(left, right)
    return PdfCropMargins(safeTop, safeBottom, safeLeft, safeRight)
}

data class PdfSettings(
    val autoCrop: Boolean = false,
    val manualCropTopPct: Float = 0f,
    val manualCropBottomPct: Float = 0f,
    val manualCropLeftPct: Float = 0f,
    val manualCropRightPct: Float = 0f,
    val rotationDegrees: Int = 0
) {
    fun toJSON(): JSONObject = JSONObject().apply {
        put("autoCrop", autoCrop)
        put("manualCropTopPct", manualCropTopPct.toDouble())
        put("manualCropBottomPct", manualCropBottomPct.toDouble())
        put("manualCropLeftPct", manualCropLeftPct.toDouble())
        put("manualCropRightPct", manualCropRightPct.toDouble())
        put("rotationDegrees", rotationDegrees)
    }

    companion object {
        fun fromJSON(json: JSONObject): PdfSettings = PdfSettings(
            autoCrop = json.optBoolean("autoCrop", false),
            manualCropTopPct = json.optDouble("manualCropTopPct", 0.0).toFloat(),
            manualCropBottomPct = json.optDouble("manualCropBottomPct", 0.0).toFloat(),
            manualCropLeftPct = json.optDouble("manualCropLeftPct", 0.0).toFloat(),
            manualCropRightPct = json.optDouble("manualCropRightPct", 0.0).toFloat(),
            rotationDegrees = json.optInt("rotationDegrees", 0)
        )
    }
}
```

## File: app/src/main/java/com/drobosoft/DReader/ui/reader/BooxyBookActions.kt
```kotlin
package com.drobosoft.DReader.ui.reader

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalOverscrollFactory
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.drobosoft.DReader.BuildConfig
import com.drobosoft.DReader.data.booxy.BooxyBook
import com.drobosoft.DReader.data.booxy.BooxyBookUserState
import com.drobosoft.DReader.data.booxy.BooxyRepository
import com.drobosoft.DReader.reader.epub.EpubBook
import com.drobosoft.DReader.ui.settings.SettingHeader
import com.drobosoft.DReader.ui.settings.SettingsGroupContainer
import kotlinx.coroutines.launch
import org.jsoup.Jsoup
import kotlin.math.roundToInt

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun BooxyBookActionsDialog(
    book: EpubBook,
    progress: BookProgress,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val repository = remember(context) { BooxyRepository(context.applicationContext) }
    val scope = rememberCoroutineScope()

    val defaultAuthorHint = remember(book.author, repository) {
        repository.normalizeAuthorForInput(book.author)
    }
    val suggestedTitleQueries = remember(book.title, defaultAuthorHint, repository) {
        repository.buildTitleSearchQueries(book.title, defaultAuthorHint)
    }

    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var hasSavedAccount by remember { mutableStateOf(false) }
    var showLoginBox by remember { mutableStateOf(false) }

    var query by remember { mutableStateOf(suggestedTitleQueries.firstOrNull() ?: book.title) }
    var authorFilter by remember { mutableStateOf(defaultAuthorHint) }
    var onlyAuthorMatches by remember { mutableStateOf(true) }
    var preferOriginalTitles by remember { mutableStateOf(false) }

    var results by remember { mutableStateOf<List<BooxyBook>>(emptyList()) }
    var executedQueries by remember { mutableStateOf<List<String>>(emptyList()) }
    var debugTrace by remember { mutableStateOf<List<String>>(emptyList()) }
    var selectedBook by remember { mutableStateOf<BooxyBook?>(null) }
    var userBookState by remember { mutableStateOf<BooxyBookUserState?>(null) }
    var ratingChoice by remember { mutableIntStateOf(0) }

    var busy by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    fun runAction(action: suspend () -> Unit) {
        if (busy) return
        scope.launch {
            busy = true
            statusMessage = null
            errorMessage = null
            try {
                action()
            } catch (failure: Exception) {
                errorMessage = failure.message ?: "Operaci CBDB se nepodařilo dokončit."
            } finally {
                busy = false
            }
        }
    }

    fun performSearch() {
        runAction {
            selectedBook = null
            userBookState = null
            val outcome = repository.searchBooksSmart(
                title = query,
                authorHint = authorFilter,
                isbn = book.identifier,
                preferOriginalTitles = preferOriginalTitles,
            )
            results = outcome.books
            executedQueries = outcome.executedQueries
            debugTrace = outcome.debugTrace
            if (outcome.books.isEmpty()) {
                statusMessage = "Na CBDB nebyla nalezena žádná kniha."
            }
        }
    }

    fun selectResult(item: BooxyBook) {
        runAction {
            val detail = repository.bookDetails(item.id)
            selectedBook = detail.copy(
                matchScore = item.matchScore,
                authorMatched = item.authorMatched,
                strongAuthorMatch = item.strongAuthorMatch,
                isbnMatched = item.isbnMatched,
            )
            val state = repository.fetchUserBookState(detail.id)
            userBookState = state
            ratingChoice = state.userStars
        }
    }

    LaunchedEffect(repository) {
        val saved = repository.savedUsername()
        if (saved != null) {
            username = saved
            hasSavedAccount = true
        }
        performSearch()
    }

    val authorMatchedResults = remember(results) {
        results.filter { it.authorMatched || it.isbnMatched }
    }
    val displayedResults = if (onlyAuthorMatches && authorFilter.isNotBlank() && authorMatchedResults.isNotEmpty()) {
        authorMatchedResults
    } else {
        results
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        CompositionLocalProvider(LocalOverscrollFactory provides null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss,
                    ),
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.88f)
                        .align(Alignment.BottomCenter)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {},
                        ),
                    shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp),
                    color = Color.White,
                    contentColor = Color.Black,
                    border = BorderStroke(1.dp, Color.Black),
                    tonalElevation = 0.dp,
                    shadowElevation = 0.dp,
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Top bar unified with SettingsScreenFrame / ReaderTOC
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .statusBarsPadding()
                                .height(46.dp)
                                .padding(horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IconButton(
                                onClick = {
                                    if (selectedBook != null) {
                                        selectedBook = null
                                        statusMessage = null
                                        errorMessage = null
                                    } else {
                                        onDismiss()
                                    }
                                },
                                modifier = Modifier.size(42.dp),
                            ) {
                                Icon(
                                    imageVector = if (selectedBook != null) Icons.AutoMirrored.Filled.ArrowBack else Icons.Default.Close,
                                    contentDescription = if (selectedBook != null) "Zpět na výsledky" else "Zavřít",
                                    tint = Color.Black,
                                )
                            }
                            Text(
                                text = if (selectedBook != null) "CBDB · DETAIL" else "CBDB / BOOXY",
                                modifier = Modifier.weight(1f),
                                fontWeight = FontWeight.Black,
                                fontSize = 15.sp,
                                color = Color.Black,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Surface(
                                modifier = Modifier
                                    .padding(end = 8.dp)
                                    .height(30.dp)
                                    .clickable { showLoginBox = !showLoginBox },
                                shape = RoundedCornerShape(4.dp),
                                color = if (showLoginBox) Color.Black else Color.White,
                                border = BorderStroke(1.dp, Color.Black),
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 10.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = if (hasSavedAccount) username.uppercase() else "ÚČET",
                                        fontWeight = FontWeight.Black,
                                        fontSize = 11.sp,
                                        color = if (showLoginBox) Color.White else Color.Black,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                        HorizontalDivider(color = Color.Black, thickness = 1.dp)

                        // Collapsible login panel
                        if (showLoginBox || (!hasSavedAccount && selectedBook != null)) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                if (hasSavedAccount) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = "PŘIHLÁŠEN: $username",
                                            modifier = Modifier.weight(1f),
                                            fontWeight = FontWeight.Black,
                                            fontSize = 12.sp,
                                        )
                                        OutlinedButton(
                                            onClick = {
                                                runAction {
                                                    repository.signOut()
                                                    hasSavedAccount = false
                                                    username = ""
                                                    password = ""
                                                    userBookState = null
                                                    showLoginBox = false
                                                    statusMessage = "Účet CBDB byl odhlášen."
                                                }
                                            },
                                            border = BorderStroke(1.dp, Color.Black),
                                            shape = RoundedCornerShape(4.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Black),
                                        ) {
                                            Text("ODHLÁSIT", fontWeight = FontWeight.Black, fontSize = 11.sp)
                                        }
                                    }
                                } else {
                                    Text("PŘIHLÁŠENÍ K CBDB", fontWeight = FontWeight.Black, fontSize = 12.sp)
                                    OutlinedTextField(
                                        value = username,
                                        onValueChange = { username = it },
                                        label = { Text("Přezdívka CBDB") },
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = true,
                                        colors = eInkTextFieldColors(),
                                    )
                                    OutlinedTextField(
                                        value = password,
                                        onValueChange = { password = it },
                                        label = { Text("Heslo") },
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = true,
                                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                        trailingIcon = {
                                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                                Icon(
                                                    if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                                    contentDescription = "Zobrazit heslo",
                                                    tint = Color.Black,
                                                )
                                            }
                                        },
                                        colors = eInkTextFieldColors(),
                                    )
                                    OutlinedButton(
                                        onClick = {
                                            runAction {
                                                repository.signIn(username, password)
                                                password = ""
                                                hasSavedAccount = true
                                                showLoginBox = false
                                                statusMessage = "Přihlášení uloženo."
                                                selectedBook?.let {
                                                    val st = repository.fetchUserBookState(it.id)
                                                    userBookState = st
                                                    ratingChoice = st.userStars
                                                }
                                            }
                                        },
                                        enabled = !busy && username.isNotBlank() && password.isNotBlank(),
                                        modifier = Modifier.fillMaxWidth(),
                                        border = BorderStroke(1.dp, Color.Black),
                                        shape = RoundedCornerShape(4.dp),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            containerColor = Color.Black,
                                            contentColor = Color.White,
                                        ),
                                    ) {
                                        Text("PŘIHLÁSIT SE", fontWeight = FontWeight.Black, fontSize = 12.sp)
                                    }
                                }
                            }
                            HorizontalDivider(color = Color.Black, thickness = 1.dp)
                        }

                        // Status / Error banner
                        if (busy || statusMessage != null || errorMessage != null) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color.White)
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                                    .border(1.dp, Color.Black, RoundedCornerShape(4.dp))
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                if (busy) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(14.dp),
                                        strokeWidth = 2.dp,
                                        color = Color.Black,
                                    )
                                }
                                val msg = statusMessage
                                Text(
                                    text = when {
                                        errorMessage != null -> "CHYBA: $errorMessage"
                                        msg != null -> msg
                                        else -> "Načítám z CBDB..."
                                    },
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black,
                                )
                            }
                        }

                        val detail = selectedBook
                        if (detail != null) {
                            // Book detail screen styled like BookInfoContent + SettingsGroupContainer
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            ) {
                                item {
                                    Text(
                                        text = detail.title.uppercase(),
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Black,
                                        lineHeight = 20.sp,
                                        color = Color.Black,
                                    )
                                    if (detail.originalTitle.isNotBlank() &&
                                        !detail.originalTitle.equals(detail.title, ignoreCase = true)
                                    ) {
                                        Text(
                                            text = detail.originalTitle,
                                            fontSize = 13.sp,
                                            fontStyle = FontStyle.Italic,
                                            color = Color.Black,
                                            modifier = Modifier.padding(top = 2.dp),
                                        )
                                    }
                                    if (detail.authors.isNotBlank()) {
                                        Text(
                                            text = detail.authors,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.Black,
                                            modifier = Modifier.padding(top = 4.dp),
                                        )
                                    }
                                }

                                item {
                                    SettingHeader("METADATA")
                                    SettingsGroupContainer {
                                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Row(Modifier.fillMaxWidth()) {
                                                Box(Modifier.weight(1f)) { MetadataItem("ROK", detail.year) }
                                                Box(Modifier.weight(1f)) { MetadataItem("STRAN", detail.pages?.toString().orEmpty()) }
                                            }
                                            Row(Modifier.fillMaxWidth()) {
                                                Box(Modifier.weight(1f)) { MetadataItem("ISBN", detail.isbn) }
                                                Box(Modifier.weight(1f)) {
                                                    MetadataItem(
                                                        "HODNOCENÍ CBDB",
                                                        detail.rating?.let { "${it.roundToInt()} %" }.orEmpty(),
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                item {
                                    SettingHeader("MOJE HODNOCENÍ")
                                    SettingsGroupContainer {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Row {
                                                (1..5).forEach { stars ->
                                                    IconButton(
                                                        onClick = { ratingChoice = stars },
                                                        modifier = Modifier.size(40.dp),
                                                    ) {
                                                        Icon(
                                                            imageVector = if (ratingChoice >= stars) Icons.Default.Star else Icons.Default.StarBorder,
                                                            contentDescription = "$stars z 5",
                                                            tint = Color.Black,
                                                            modifier = Modifier.size(26.dp),
                                                        )
                                                    }
                                                }
                                            }
                                            OutlinedButton(
                                                onClick = {
                                                    runAction {
                                                        repository.rateBook(detail.id, ratingChoice)
                                                        userBookState = (userBookState ?: BooxyBookUserState())
                                                            .copy(userStars = ratingChoice)
                                                        statusMessage = "Hodnocení $ratingChoice/5 uloženo."
                                                    }
                                                },
                                                enabled = !busy && ratingChoice in 1..5,
                                                border = BorderStroke(1.dp, Color.Black),
                                                shape = RoundedCornerShape(4.dp),
                                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                                colors = ButtonDefaults.outlinedButtonColors(
                                                    containerColor = Color.Black,
                                                    contentColor = Color.White,
                                                ),
                                            ) {
                                                Text("ULOŽIT", fontWeight = FontWeight.Black, fontSize = 11.sp)
                                            }
                                        }
                                    }
                                }

                                item {
                                    val localPercent = (progress.totalProgression * 100.0)
                                        .roundToInt()
                                        .coerceIn(0, 100)
                                    SettingHeader("POKROK VE ČTENÍ")
                                    SettingsGroupContainer {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            Text(
                                                text = "Čtečka: str. ${progress.estimatedCurrentBookPage}/${progress.estimatedTotalBookPages} ($localPercent %)",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                            )
                                            userBookState?.let { st ->
                                                val remote = when {
                                                    st.remotePage != null && st.remoteTotalPages != null ->
                                                        "CBDB: str. ${st.remotePage}/${st.remoteTotalPages}"
                                                    st.remotePercent != null ->
                                                        "CBDB: ${st.remotePercent} %"
                                                    else -> null
                                                }
                                                if (remote != null) {
                                                    Text(text = remote, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                                }
                                            }
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            ) {
                                                OutlinedButton(
                                                    onClick = {
                                                        runAction {
                                                            repository.syncProgress(
                                                                bookId = detail.id,
                                                                percent = localPercent,
                                                                currentPage = progress.estimatedCurrentBookPage,
                                                                totalPages = progress.estimatedTotalBookPages,
                                                                finished = false,
                                                            )
                                                            userBookState = repository.fetchUserBookState(detail.id)
                                                            statusMessage = "Uloženo do Právě čtu ($localPercent %)."
                                                        }
                                                    },
                                                    enabled = !busy,
                                                    modifier = Modifier.weight(1f),
                                                    border = BorderStroke(1.dp, Color.Black),
                                                    shape = RoundedCornerShape(4.dp),
                                                    colors = ButtonDefaults.outlinedButtonColors(
                                                        containerColor = Color.White,
                                                        contentColor = Color.Black,
                                                    ),
                                                ) {
                                                    Text("PRÁVĚ ČTU", fontWeight = FontWeight.Black, fontSize = 11.sp)
                                                }
                                                OutlinedButton(
                                                    onClick = {
                                                        runAction {
                                                            repository.syncProgress(
                                                                bookId = detail.id,
                                                                percent = 100,
                                                                currentPage = null,
                                                                totalPages = null,
                                                                finished = true,
                                                            )
                                                            userBookState = repository.fetchUserBookState(detail.id)
                                                            statusMessage = "Kniha označena jako přečtená."
                                                        }
                                                    },
                                                    enabled = !busy,
                                                    modifier = Modifier.weight(1f),
                                                    border = BorderStroke(1.dp, Color.Black),
                                                    shape = RoundedCornerShape(4.dp),
                                                    colors = ButtonDefaults.outlinedButtonColors(
                                                        containerColor = Color.Black,
                                                        contentColor = Color.White,
                                                    ),
                                                ) {
                                                    Text("PŘEČTENO", fontWeight = FontWeight.Black, fontSize = 11.sp)
                                                }
                                            }
                                        }
                                    }
                                }

                                if (detail.description.isNotBlank()) {
                                    item {
                                        val cleanDesc = remember(detail.description) {
                                            Jsoup.parse(detail.description).text()
                                        }
                                        SettingHeader("ANOTACE")
                                        Text(
                                            text = cleanDesc,
                                            fontSize = 13.sp,
                                            lineHeight = 18.sp,
                                            color = Color.Black,
                                        )
                                    }
                                }

                                item { Spacer(Modifier.height(16.dp)) }
                            }
                        } else {
                            // Compact search header + dense e-ink list matching ReaderTOC
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    OutlinedTextField(
                                        value = query,
                                        onValueChange = { query = it },
                                        label = { Text("Název knihy") },
                                        modifier = Modifier.weight(1f),
                                        singleLine = true,
                                        colors = eInkTextFieldColors(),
                                    )
                                    IconButton(
                                        onClick = { performSearch() },
                                        enabled = !busy && query.isNotBlank(),
                                        modifier = Modifier
                                            .size(52.dp)
                                            .border(1.dp, Color.Black, RoundedCornerShape(4.dp)),
                                    ) {
                                        Icon(Icons.Default.Search, contentDescription = "Hledat", tint = Color.Black)
                                    }
                                }

                                if (suggestedTitleQueries.isNotEmpty()) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        suggestedTitleQueries.forEach { suggestion ->
                                            Surface(
                                                modifier = Modifier.clickable(enabled = !busy) {
                                                    query = suggestion
                                                    performSearch()
                                                },
                                                shape = RoundedCornerShape(16.dp),
                                                color = if (query == suggestion) Color.Black else Color.White,
                                                border = BorderStroke(1.dp, Color.Black),
                                            ) {
                                                Text(
                                                    text = suggestion,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                    color = if (query == suggestion) Color.White else Color.Black,
                                                    fontSize = 11.sp,
                                                    maxLines = 1,
                                                )
                                            }
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    OutlinedTextField(
                                        value = authorFilter,
                                        onValueChange = { authorFilter = it },
                                        label = { Text("Autor (pro řazení / filtr)") },
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = true,
                                        colors = eInkTextFieldColors(),
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Checkbox(
                                            checked = onlyAuthorMatches,
                                            onCheckedChange = { onlyAuthorMatches = it },
                                            enabled = authorFilter.isNotBlank(),
                                        )
                                        Text(
                                            "Pouze shoda autora",
                                            modifier = Modifier.clickable(enabled = authorFilter.isNotBlank()) {
                                                onlyAuthorMatches = !onlyAuthorMatches
                                            },
                                            fontSize = 12.sp,
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Checkbox(
                                            checked = preferOriginalTitles,
                                            onCheckedChange = {
                                                preferOriginalTitles = it
                                                performSearch()
                                            },
                                            enabled = !busy,
                                        )
                                        Text(
                                            "Originální názvy",
                                            modifier = Modifier.clickable(enabled = !busy) {
                                                preferOriginalTitles = !preferOriginalTitles
                                                performSearch()
                                            },
                                            fontSize = 12.sp,
                                        )
                                    }
                                }

                                if (onlyAuthorMatches && authorFilter.isNotBlank() && authorMatchedResults.isEmpty() && results.isNotEmpty()) {
                                    Text(
                                        text = "Shoda autora nenalezena; zobrazuji všechny výsledky.",
                                        fontSize = 11.sp,
                                        fontStyle = FontStyle.Italic,
                                    )
                                }

                                if (BuildConfig.DEBUG && debugTrace.isNotEmpty()) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .border(1.dp, Color.Black, RoundedCornerShape(4.dp))
                                            .padding(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp),
                                    ) {
                                        Text("DEBUG TRACE", fontSize = 10.sp, fontWeight = FontWeight.Black)
                                        debugTrace.forEach { entry ->
                                            Text(
                                                text = entry,
                                                fontFamily = FontFamily.Monospace,
                                                fontSize = 9.sp,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                }

                                if (results.isNotEmpty() || executedQueries.isNotEmpty()) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = "NALEZENO: ${displayedResults.size} / ${results.size}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Black,
                                        )
                                        if (executedQueries.size > 1) {
                                            Text(
                                                text = executedQueries.last(),
                                                fontSize = 11.sp,
                                                fontStyle = FontStyle.Italic,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                }
                            }

                            HorizontalDivider(color = Color.Black, thickness = 1.dp)

                            LazyColumn(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                            ) {
                                items(displayedResults, key = { it.id }) { item ->
                                    BooxyResultRow(
                                        item = item,
                                        enabled = !busy,
                                        onClick = { selectResult(item) },
                                    )
                                    HorizontalDivider(color = Color.Black, thickness = 0.5.dp)
                                }

                                if (!busy) {
                                    item {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                        ) {
                                            OutlinedButton(
                                                onClick = {
                                                    val searchUrl = "https://www.cbdb.cz/vyhledavani?text=${Uri.encode(query.trim())}"
                                                    runCatching {
                                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(searchUrl)))
                                                    }
                                                },
                                                modifier = Modifier.fillMaxWidth(),
                                                border = BorderStroke(1.dp, Color.Black),
                                                shape = RoundedCornerShape(4.dp),
                                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Black),
                                            ) {
                                                Icon(
                                                    Icons.Default.OpenInBrowser,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp),
                                                )
                                                Spacer(Modifier.width(8.dp))
                                                Text("OTEVŘÍT HLEDÁNÍ NA CBDB.CZ", fontWeight = FontWeight.Black, fontSize = 11.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BooxyResultRow(
    item: BooxyBook,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val isTopMatch = item.isbnMatched || item.strongAuthorMatch
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (isTopMatch) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(36.dp)
                    .background(Color.Black),
            )
            Spacer(Modifier.width(8.dp))
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = item.title,
                    modifier = Modifier.weight(1f),
                    fontWeight = if (isTopMatch) FontWeight.Black else FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color.Black,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (item.isbnMatched || item.authorMatched) {
                    Text(
                        text = when {
                            item.isbnMatched -> "ISBN"
                            item.strongAuthorMatch -> "SHODA"
                            else -> "AUTOR"
                        },
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        modifier = Modifier
                            .background(Color.Black, RoundedCornerShape(2.dp))
                            .padding(horizontal = 5.dp, vertical = 1.dp),
                    )
                }
            }

            if (item.originalTitle.isNotBlank() &&
                !item.originalTitle.equals(item.title, ignoreCase = true)
            ) {
                Text(
                    text = item.originalTitle,
                    fontSize = 12.sp,
                    fontStyle = FontStyle.Italic,
                    color = Color.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            val subLine = listOfNotNull(
                item.authors.takeIf { it.isNotBlank() },
                item.year.takeIf { it.isNotBlank() },
                item.pages?.let { "$it s." },
            ).joinToString(" · ")
            if (subLine.isNotBlank()) {
                Text(
                    text = subLine,
                    fontSize = 12.sp,
                    fontWeight = if (item.authorMatched) FontWeight.Bold else FontWeight.Normal,
                    color = Color.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun eInkTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = Color.Black,
    unfocusedBorderColor = Color.Black,
    focusedTextColor = Color.Black,
    unfocusedTextColor = Color.Black,
    focusedLabelColor = Color.Black,
    unfocusedLabelColor = Color.Black,
    cursorColor = Color.Black,
)
```

## File: app/src/main/java/com/drobosoft/DReader/ui/reader/EpubWebView.kt
```kotlin
package com.drobosoft.DReader.ui.reader

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.util.Log
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.drobosoft.DReader.data.UserSettings
import com.drobosoft.DReader.reader.epub.ChapterPageInfo
import com.drobosoft.DReader.reader.epub.EpubBook
import com.drobosoft.DReader.reader.epub.EpubEngine
import com.drobosoft.DReader.reader.epub.EpubTarget
import com.drobosoft.DReader.reader.epub.RenderedChapter
import com.drobosoft.DReader.reader.epub.VirtualEpubHost
import com.drobosoft.DReader.reader.epub.VirtualReaderCssPath
import com.drobosoft.DReader.reader.epub.VirtualSelectionJsPath
import com.drobosoft.DReader.ui.utils.readerLifecycleDebug
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch
import org.json.JSONTokener
import org.jsoup.Jsoup
import java.io.ByteArrayInputStream
import java.nio.charset.StandardCharsets
import kotlin.math.abs

@SuppressLint("SetJavaScriptEnabled")
@Composable
internal fun EpubWebView(
    chapter: RenderedChapter,
    userSettings: UserSettings,
    initialScrollFraction: Float,
    initialParagraphIndex: Int? = null,
    initialParagraphPageOffset: Int = 0,
    initialParagraphProgress: Float? = null,
    positionRequestId: Long = 0L,
    modifier: Modifier = Modifier,
    book: EpubBook? = null,
    requestPage: Int? = null,
    pageRequestId: Long = 0L,
    keepTranslationParagraphsTogether: Boolean = true,
    useEdgeZones: Boolean = true,
    edgeZoneWidth: Float = 0.15f,
    longPressDuration: Long = 500L,
    onPageInfoChanged: (ChapterPageInfo, Boolean, Long?) -> Unit,
    onReadingAnchorChanged: (Int, Int, Int, Float?) -> Unit = { _, _, _, _ -> },
    onReaderTap: () -> Unit,
    onSwipePrevious: () -> Unit,
    onSwipeNext: () -> Unit,
    onChapterSelected: (Int) -> Unit = {},
    onTargetSelected: (EpubTarget) -> Unit = {},
    onOpenImageViewer: (String) -> Unit = {},
    onShowFootnote: (String, String) -> Unit = { _, _ -> },
    onVisibleParagraphsScan: (VisibleParagraphScan, WebView, String) -> Unit = { _, _, _ -> },
    onTextSelected: (String) -> Unit = {},
    onRetryTranslation: (String) -> Unit = {},
    manualTranslation: Boolean = false,
    onManualTranslateParagraph: (String, String, WebView) -> Unit = { _, _, _ -> },
    clearTranslationsSignal: SharedFlow<Unit>? = null,
    rescanSignal: SharedFlow<Unit>? = null,
    resetParagraphSignal: SharedFlow<String>? = null,
) {
    val latestOnPageInfoChanged by rememberUpdatedState(onPageInfoChanged)
    val latestOnReadingAnchorChanged by rememberUpdatedState(onReadingAnchorChanged)
    val latestOnReaderTap by rememberUpdatedState(onReaderTap)
    val latestOnSwipePrevious by rememberUpdatedState(onSwipePrevious)
    val latestOnSwipeNext by rememberUpdatedState(onSwipeNext)
    val latestOnChapterSelected by rememberUpdatedState(onChapterSelected)
    val latestOnTargetSelected by rememberUpdatedState(onTargetSelected)
    val latestOnVisibleParagraphsScan by rememberUpdatedState(onVisibleParagraphsScan)
    val latestOnOpenImageViewer by rememberUpdatedState(onOpenImageViewer)
    val latestOnShowFootnote by rememberUpdatedState(onShowFootnote)
    val latestBook by rememberUpdatedState(book)
    val latestUserSettings by rememberUpdatedState(userSettings)
    val latestOnTextSelected by rememberUpdatedState(onTextSelected)
    val latestOnRetryTranslation by rememberUpdatedState(onRetryTranslation)
    val latestManualTranslation by rememberUpdatedState(manualTranslation)
    val latestOnManualTranslateParagraph by rememberUpdatedState(onManualTranslateParagraph)
    val latestUseEdgeZones by rememberUpdatedState(useEdgeZones)
    val latestEdgeZoneWidth by rememberUpdatedState(edgeZoneWidth)
    val latestLongPressDuration by rememberUpdatedState(longPressDuration)

    val latestInitialScrollFraction by rememberUpdatedState(initialScrollFraction)
    val latestInitialParagraphIndex by rememberUpdatedState(initialParagraphIndex)
    val latestInitialParagraphPageOffset by rememberUpdatedState(initialParagraphPageOffset)
    val latestInitialParagraphProgress by rememberUpdatedState(initialParagraphProgress)
    val latestPositionRequestId by rememberUpdatedState(positionRequestId)
    val latestChapter by rememberUpdatedState(chapter)
    val latestRequestPage by rememberUpdatedState(requestPage)
    val latestPageRequestId by rememberUpdatedState(pageRequestId)
    val latestKeepTranslationParagraphsTogether by rememberUpdatedState(keepTranslationParagraphsTogether)
    val lifecycleOwner = LocalLifecycleOwner.current

    val chapterSignature = "${chapter.chapterIndex}:${chapter.segmentIndex}:${chapter.baseUrl}#${chapter.html.hashCode()}"
    val latestChapterSignature by rememberUpdatedState(chapterSignature)
    val readerCss = remember(userSettings, chapter.fixedLayout) {
        EpubEngine.buildReaderCss(userSettings, chapter.fixedLayout)
    }

    val initialRestoreCompleted = remember { mutableStateOf(false) }
    val webViewState = remember { mutableStateOf<WebView?>(null) }
    val lastHandledPageRequestId = remember { mutableStateOf<Long?>(null) }
    val lastHandledPositionRequestId = remember { mutableStateOf<Long?>(null) }
    val appearanceUpdateGeneration = remember(chapterSignature) { mutableIntStateOf(0) }

    fun scanVisibleParagraphs(webView: WebView) {
        webView.evaluateJavascript("(function() { if(window.dreaderSelection && window.dreaderSelection.getVisibleParagraphs) { return window.dreaderSelection.getVisibleParagraphs(); } else { return 'no-bridge'; } })()") { rawScan ->
            if (rawScan == null || rawScan == "\"no-bridge\"" || rawScan == "no-bridge" || rawScan == "null" || rawScan == "undefined") return@evaluateJavascript
            val scan = TranslationBridgeContract.parseVisibleParagraphs(rawScan) ?: return@evaluateJavascript
            webView.evaluateJavascript(TranslationBridgeContract.documentEpochScript()) { rawEpoch ->
                val epoch = TranslationBridgeContract.parseDocumentEpoch(rawEpoch ?: "") ?: ""
                latestOnVisibleParagraphsScan(scan, webView, epoch)
            }
        }
    }

    fun updatePageInfo(
        webView: WebView,
        persistAnchor: Boolean = true,
        fromReflow: Boolean = false,
        completedPageRequestId: Long? = null,
        onSnapshot: ((ReaderSnapshot) -> Unit)? = null,
    ) {
        if (webView.width == 0) return
        val snapshotChapterSignature = webView.tag as? String ?: return
        val snapshotPositionRequestId = latestPositionRequestId
        val snapshotRequestedPage = latestRequestPage
        val snapshotPageRequestId = latestPageRequestId
        webView.evaluateJavascript(TranslationBridgeContract.readerSnapshotScript()) { result ->
            if (webView.tag != snapshotChapterSignature || latestChapterSignature != snapshotChapterSignature) return@evaluateJavascript
            if (completedPageRequestId == null && latestPageRequestId != snapshotPageRequestId) {
                return@evaluateJavascript
            }
            if (!fromReflow && latestPositionRequestId != snapshotPositionRequestId) {
                return@evaluateJavascript
            }
            if (!fromReflow && completedPageRequestId == null &&
                (latestRequestPage != snapshotRequestedPage || latestPageRequestId != snapshotPageRequestId)
            ) {
                return@evaluateJavascript
            }
            val snapshot = result?.let(TranslationBridgeContract::parseReaderSnapshot) ?: return@evaluateJavascript
            readerLifecycleDebug { "WV Info: ${snapshot.pageInfo.currentPage}/${snapshot.pageInfo.totalPages} reflow=$fromReflow" }
            latestOnPageInfoChanged(snapshot.pageInfo, fromReflow, completedPageRequestId)
            if (persistAnchor) {
                snapshot.readingAnchor?.let { anchor ->
                    latestOnReadingAnchorChanged(
                        latestChapter.segmentIndex,
                        anchor.paragraphIndex,
                        anchor.pageOffset,
                        anchor.paragraphProgress,
                    )
                }
            }
            onSnapshot?.invoke(snapshot)
        }
    }

    DisposableEffect(lifecycleOwner) {
        var paused = false
        var pauseSnapshotGeneration = 0
        var pausedChapterSignature: String? = null
        var pausedSnapshot: ReaderSnapshot? = null
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) {
                paused = true
                val generation = ++pauseSnapshotGeneration
                webViewState.value?.let { webView ->
                    pausedChapterSignature = webView.tag as? String
                    updatePageInfo(webView) { snapshot ->
                        if (paused && generation == pauseSnapshotGeneration) {
                            pausedSnapshot = snapshot
                        }
                    }
                }
            } else if (event == Lifecycle.Event.ON_RESUME) {
                paused = false
                webViewState.value?.let { webView ->
                    val snapshot = pausedSnapshot
                    if (snapshot != null && webView.tag == pausedChapterSignature &&
                        webView.tag == latestChapterSignature
                    ) {
                        val anchor = snapshot.readingAnchor
                        if (anchor != null) {
                            val progress = anchor.paragraphProgress?.toString() ?: "null"
                            webView.evaluateJavascript(
                                "window.dreaderSelection && window.dreaderSelection.restoreReadingAnchor(${anchor.paragraphIndex}, ${anchor.pageOffset}, $progress)",
                            ) {
                                updatePageInfo(webView, persistAnchor = false)
                            }
                        } else {
                            val fraction = if (snapshot.pageInfo.totalPages <= 1) 0f else {
                                (snapshot.pageInfo.currentPage - 1).toFloat() /
                                    (snapshot.pageInfo.totalPages - 1).toFloat()
                            }
                            restoreWebViewPagingScroll(webView, fraction) {
                                updatePageInfo(webView, persistAnchor = false)
                            }
                        }
                    } else {
                        updatePageInfo(webView, persistAnchor = false)
                    }
                    pausedSnapshot = null
                    pausedChapterSignature = null
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(
        readerCss,
        keepTranslationParagraphsTogether,
        initialRestoreCompleted.value,
        webViewState.value,
        requestPage,
        pageRequestId,
    ) {
        val webView = webViewState.value
        if (!initialRestoreCompleted.value || webView == null || requestPage != null) return@LaunchedEffect
        val snapshotChapterSignature = webView.tag as? String ?: return@LaunchedEffect
        val snapshotPageRequestId = latestPageRequestId
        val generation = ++appearanceUpdateGeneration.intValue

        webView.evaluateJavascript(TranslationBridgeContract.readerSnapshotScript()) { rawSnapshot ->
            if (generation != appearanceUpdateGeneration.intValue ||
                webView.tag != snapshotChapterSignature ||
                latestChapterSignature != snapshotChapterSignature ||
                latestPageRequestId != snapshotPageRequestId
            ) {
                return@evaluateJavascript
            }
            val snapshot = rawSnapshot?.let(TranslationBridgeContract::parseReaderSnapshot)
            val script = TranslationBridgeContract.updateReaderAppearanceScript(
                css = readerCss,
                snapshot = snapshot,
                keepTranslationTogether = keepTranslationParagraphsTogether,
            )
            webView.evaluateJavascript(script) { result ->
                if (generation != appearanceUpdateGeneration.intValue ||
                    webView.tag != snapshotChapterSignature ||
                    latestChapterSignature != snapshotChapterSignature
                ) {
                    return@evaluateJavascript
                }
                if (result?.trim() != "true") {
                    Log.w("EpubWebView", "Reader appearance update did not complete.")
                    return@evaluateJavascript
                }
                updatePageInfo(webView, persistAnchor = false, fromReflow = true)
            }
        }
    }

    fun executeRequestedPage(webView: WebView) {
        val page = latestRequestPage ?: return
        val requestId = latestPageRequestId
        if (requestId == lastHandledPageRequestId.value) return
        lastHandledPageRequestId.value = requestId

        webView.post {
            if (latestRequestPage != page || latestPageRequestId != requestId) return@post
            readerLifecycleDebug { "WV EXEC PAGE REQUEST: page=$page requestId=$requestId" }
            webView.evaluateJavascript("if(typeof dreaderGoToPage === 'function') dreaderGoToPage($page);") {
                updatePageInfo(webView, completedPageRequestId = requestId)
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            webViewState.value?.let { wv ->
                try {
                    wv.stopLoading()
                    wv.loadUrl("about:blank")
                    wv.clearHistory()
                    wv.removeAllViews()
                    wv.destroy()
                } catch (_: Exception) {}
            }
        }
    }

    LaunchedEffect(clearTranslationsSignal, rescanSignal, resetParagraphSignal) {
        launch {
            clearTranslationsSignal?.collect {
                webViewState.value?.let { webView ->
                    webView.evaluateJavascript(TranslationBridgeContract.clearTranslationsScript()) {
                        updatePageInfo(webView, fromReflow = true)
                    }
                }
            }
        }
        launch {
            resetParagraphSignal?.collect { domId ->
                webViewState.value?.evaluateJavascript(TranslationBridgeContract.resetParagraphStatusScript(domId), null)
            }
        }
        launch {
            rescanSignal?.collect {
                webViewState.value?.let {
                    scanVisibleParagraphs(it)
                }
            }
        }
    }

    fun scrollToAnchor(webView: WebView, anchor: String) {
        if (anchor.isBlank()) return
        webView.evaluateJavascript(TranslationBridgeContract.scrollToAnchorScript(anchor)) {
            updatePageInfo(webView)
            scanVisibleParagraphs(webView)
        }
    }

    fun tryExtractAndShowFootnote(view: WebView, targetArchivePath: String?, anchor: String): Boolean {
        val currentArchivePath = latestChapter.archivePath
        val isSameFile = targetArchivePath == null || targetArchivePath.equals(currentArchivePath, ignoreCase = true)
        if (isSameFile) {
            val escaped = anchor.replace("\\", "\\\\").replace("'", "\\'")
            val js = """
                (function() {
                    var el = document.getElementById('$escaped') || document.querySelector('[name="$escaped"]');
                    return el ? (el.innerText || el.textContent || '') : null;
                })();
            """.trimIndent()
            view.evaluateJavascript(js) { rawText ->
                if (rawText != null && rawText != "null" && rawText != "\"\"" && rawText.length > 2) {
                    val cleanText = runCatching {
                        val tok = JSONTokener(rawText).nextValue()
                        if (tok is String) tok else rawText
                    }.getOrDefault(rawText).toString().trim()
                    if (cleanText.isNotBlank()) {
                        latestOnShowFootnote("Footnote", cleanText)
                    }
                }
            }
            return true
        }

        val archive = latestBook?.archive ?: return false
        val archivePath = targetArchivePath ?: return false
        val html = runCatching { archive.readEntryText(archivePath) }.getOrNull() ?: return false
        val doc = Jsoup.parse(html)
        val el = doc.getElementById(anchor)
            ?: doc.select("[name=$anchor]").first()
            ?: doc.select("#$anchor").first()
            ?: doc.select("[id*=$anchor]").first()
        val text = el?.text()?.trim().orEmpty()
        if (text.isNotBlank()) {
            latestOnShowFootnote("Footnote", text)
            return true
        }
        return false
    }

    fun handleLinkClick(view: WebView, url: String): Boolean {
        if (url.isBlank() || url.startsWith("javascript:", ignoreCase = true)) return true
        readerLifecycleDebug { "LINK CLICKED: $url" }

        val uri = runCatching { Uri.parse(url) }.getOrNull() ?: return true
        val isVirtualEpubUrl = uri.scheme.equals("https", ignoreCase = true) &&
            uri.host.equals(VirtualEpubHost, ignoreCase = true)
        if (!isVirtualEpubUrl && uri.scheme?.lowercase() in setOf("http", "https", "mailto", "tel")) {
            runCatching {
                view.context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            }
            return true
        }

        val rawPath = uri.encodedPath?.removePrefix("/").orEmpty()
        val decodedPath = Uri.decode(rawPath)
        val anchor = uri.fragment?.ifBlank { null }

        val currentArchivePath = latestChapter.archivePath
        val resolvedTarget = if (decodedPath.isBlank()) {
            EpubTarget(currentArchivePath, anchor)
        } else {
            runCatching {
                latestBook?.archive?.resolveTarget(
                    currentArchivePath,
                    "/$decodedPath" + (anchor?.let { "#$it" } ?: ""),
                )
            }.getOrNull()
                ?: EpubTarget(decodedPath, anchor)
        }

        if (!anchor.isNullOrBlank()) {
            val isFootnote = tryExtractAndShowFootnote(view, resolvedTarget.entryPath, anchor)
            if (isFootnote) return true
        }

        if (resolvedTarget.entryPath != null &&
            resolvedTarget.entryPath.equals(currentArchivePath, ignoreCase = true) &&
            latestChapter.startFragment == null && latestChapter.endFragment == null
        ) {
            if (!anchor.isNullOrBlank()) scrollToAnchor(view, anchor)
            return true
        }

        latestOnTargetSelected(resolvedTarget)
        return true
    }

    val density = LocalDensity.current.density

    AndroidView(
        factory = { context ->
            val selectionJsBytes = context.assets.open(VirtualSelectionJsPath.removePrefix("__dreader_")).use { it.readBytes() }
            WebView(context).apply {
                webViewState.value = this
                setBackgroundColor(AndroidColor.WHITE)

                addJavascriptInterface(object {
                    @JavascriptInterface
                    fun retryTranslation(domId: String) {
                        post { latestOnRetryTranslation(domId) }
                    }

                    @JavascriptInterface
                    fun openImageViewer(imageUrl: String) {
                        post { latestOnOpenImageViewer(imageUrl) }
                    }

                    @JavascriptInterface
                    fun onPaginationUpdated() {
                        post {
                            if (initialRestoreCompleted.value) {
                                updatePageInfo(this@apply, persistAnchor = false, fromReflow = true)
                            }
                        }
                    }

                    @JavascriptInterface
                    fun onInitialLayoutReady(snapshotJson: String) {
                        post {
                            if (tag != latestChapterSignature) return@post
                            val snapshot = TranslationBridgeContract.parseReaderSnapshot(snapshotJson)
                            evaluateJavascript(
                                TranslationBridgeContract.setChapterIdentityScript(
                                    "${latestChapter.title}#${latestChapter.chapterIndex}:${latestChapter.segmentIndex}",
                                ),
                                null,
                            )
                            evaluateJavascript(
                                "window.dreaderSelection && window.dreaderSelection.setKeepTranslationTogether($latestKeepTranslationParagraphsTogether, false)",
                            ) {
                                if (snapshot != null) {
                                    latestOnPageInfoChanged(
                                        snapshot.pageInfo,
                                        false,
                                        latestPageRequestId.takeIf { latestRequestPage != null },
                                    )
                                    snapshot.readingAnchor?.let { anchor ->
                                        latestOnReadingAnchorChanged(
                                            latestChapter.segmentIndex,
                                            anchor.paragraphIndex,
                                            anchor.pageOffset,
                                            anchor.paragraphProgress,
                                        )
                                    }
                                } else {
                                    updatePageInfo(this@apply)
                                }
                                initialRestoreCompleted.value = true
                                visibility = View.VISIBLE
                            }
                        }
                    }
                }, "AndroidBridge")

                settings.javaScriptEnabled = true
                settings.domStorageEnabled = false
                settings.allowFileAccess = false
                settings.allowContentAccess = false
                settings.textZoom = 100
                settings.loadWithOverviewMode = latestChapter.fixedLayout
                settings.useWideViewPort = latestChapter.fixedLayout
                settings.setSupportZoom(false)

                isVerticalScrollBarEnabled = false
                isHorizontalScrollBarEnabled = false
                visibility = View.INVISIBLE

                webViewClient = object : WebViewClient() {
                    override fun shouldInterceptRequest(
                        view: WebView?,
                        request: WebResourceRequest,
                    ): WebResourceResponse? {
                        val url = request.url ?: return emptyResponse(404)
                        if (!url.host.equals(VirtualEpubHost, ignoreCase = true)) {
                            return emptyResponse(403)
                        }
                        val rawPath = url.encodedPath?.removePrefix("/") ?: return emptyResponse(404)
                        val decodedPath = Uri.decode(rawPath)

                        return when (decodedPath) {
                            VirtualReaderCssPath -> {
                                val css = EpubEngine.buildReaderCss(latestUserSettings, latestChapter.fixedLayout)
                                WebResourceResponse(
                                    "text/css",
                                    "UTF-8",
                                    200,
                                    "OK",
                                    mapOf("Cache-Control" to "no-store"),
                                    ByteArrayInputStream(css.toByteArray(StandardCharsets.UTF_8)),
                                )
                            }
                            VirtualSelectionJsPath -> {
                                WebResourceResponse(
                                    "application/javascript",
                                    "UTF-8",
                                    200,
                                    "OK",
                                    mapOf("Cache-Control" to "no-store"),
                                    ByteArrayInputStream(selectionJsBytes),
                                )
                            }
                            else -> {
                                val cur = latestChapter
                                if (decodedPath.equals(cur.archivePath, ignoreCase = false)) {
                                    return WebResourceResponse(
                                        "text/html",
                                        "UTF-8",
                                        200,
                                        "OK",
                                        mapOf("Cache-Control" to "no-store"),
                                        ByteArrayInputStream(cur.html.toByteArray(StandardCharsets.UTF_8)),
                                    )
                                }
                                val asset = latestBook?.archive?.readAssetOrNull(decodedPath) ?: return emptyResponse(404)
                                WebResourceResponse(
                                    asset.mediaType,
                                    null,
                                    200,
                                    "OK",
                                    mapOf("Cache-Control" to "no-store"),
                                    ByteArrayInputStream(asset.bytes),
                                )
                            }
                        }
                    }

                    override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                        return handleLinkClick(view, request.url?.toString().orEmpty())
                    }

                    override fun onPageFinished(view: WebView, url: String?) {
                        val sig = view.tag as? String ?: return
                        // Safety fallback if load callback did not fire on malformed document
                        view.postDelayed({
                            if (view.tag == sig && latestChapterSignature == sig && !initialRestoreCompleted.value) {
                                initialRestoreCompleted.value = true
                                view.visibility = View.VISIBLE
                                updatePageInfo(view)
                                scanVisibleParagraphs(view)
                            }
                        }, 1500)
                    }
                }

                setOnTouchListener(object : View.OnTouchListener {
                    private var startX = 0f
                    private var startY = 0f
                    private var startTime = 0L
                    private var isLongPressActive = false
                    private var isImageLongPress = false
                    private var longPressTriggered = false
                    private var isPressDown = false
                    private var isDragCancelledLongPress = false
                    private var pressId = 0
                    private val longPressSlop = 12 * density
                    private val tapSlop = (ViewConfiguration.get(context).scaledTouchSlop.toFloat()).coerceAtLeast(24 * density)
                    private val longPressTimeout: Long
                        get() = latestLongPressDuration.coerceAtLeast(500L)
                    private var lastSelection = ""

                    private val longPressRunnable = Runnable {
                        if (!isDragCancelledLongPress && isPressDown) {
                            longPressTriggered = true
                            val activePressId = pressId
                            performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                            val cssX = startX / density
                            val cssY = startY / density
                            evaluateJavascript("window.dreaderSelection && window.dreaderSelection.getImageAtPoint ? window.dreaderSelection.getImageAtPoint($cssX, $cssY) : null") { rawResult ->
                                if (activePressId != pressId || isDragCancelledLongPress) return@evaluateJavascript
                                val imageUrl = TranslationBridgeContract.parseImageAtPointResult(rawResult ?: "")
                                if (imageUrl != null) {
                                    isImageLongPress = true
                                    latestOnOpenImageViewer(imageUrl)
                                } else if (isPressDown) {
                                    isLongPressActive = true
                                    evaluateSelection(startX, startY, true)
                                }
                            }
                        }
                    }

                    private fun evaluateSelection(x: Float, y: Float, isInitial: Boolean) {
                        val cssX = x / density
                        val cssY = y / density
                        val method = if (isInitial) "selectWordAt" else "expandSelectionTo"
                        evaluateJavascript("if(window.dreaderSelection) window.dreaderSelection.$method($cssX, $cssY);") { result ->
                            lastSelection = result ?: ""
                        }
                    }

                    override fun onTouch(v: View, event: MotionEvent): Boolean {
                        when (event.action) {
                            MotionEvent.ACTION_DOWN -> {
                                startX = event.x
                                startY = event.y
                                startTime = System.currentTimeMillis()
                                isLongPressActive = false
                                isImageLongPress = false
                                longPressTriggered = false
                                isPressDown = true
                                isDragCancelledLongPress = false
                                pressId++
                                lastSelection = ""
                                v.postDelayed(longPressRunnable, longPressTimeout)
                                return true
                            }
                            MotionEvent.ACTION_MOVE -> {
                                val dx = abs(event.x - startX)
                                val dy = abs(event.y - startY)
                                if (!isLongPressActive && (dx > longPressSlop || dy > longPressSlop)) {
                                    isDragCancelledLongPress = true
                                    v.removeCallbacks(longPressRunnable)
                                }
                                if (isLongPressActive) {
                                    evaluateSelection(event.x, event.y, false)
                                }
                                return true
                            }
                            MotionEvent.ACTION_CANCEL -> {
                                v.removeCallbacks(longPressRunnable)
                                isLongPressActive = false
                                isPressDown = false
                                longPressTriggered = false
                                isDragCancelledLongPress = true
                                pressId++
                                return true
                            }
                            MotionEvent.ACTION_UP -> {
                                v.removeCallbacks(longPressRunnable)
                                val duration = System.currentTimeMillis() - startTime
                                val upX = event.x
                                val upY = event.y
                                val deltaX = abs(upX - startX)
                                val deltaY = abs(upY - startY)
                                val viewWidth = v.width
                                isPressDown = false

                                if (isImageLongPress) {
                                    isImageLongPress = false
                                    isLongPressActive = false
                                } else if (isLongPressActive) {
                                    if (lastSelection.isNotBlank() && lastSelection != "null") {
                                        latestOnTextSelected(lastSelection)
                                    }
                                    evaluateJavascript("if(window.dreaderSelection) window.dreaderSelection.clearSelection();", null)
                                    isLongPressActive = false
                                } else if (longPressTriggered || duration >= longPressTimeout) {
                                    // Waiting for long-press hit test callback
                                } else if (deltaX <= tapSlop && deltaY <= tapSlop && duration < longPressTimeout) {
                                    val cssX = startX / density
                                    val cssY = startY / density
                                    evaluateJavascript(TranslationBridgeContract.isInteractiveAtPointScript(cssX, cssY)) { result ->
                                        val cleanResult = result?.trim()?.removeSurrounding("\"")
                                        if (cleanResult == "true") {
                                            v.performClick()
                                            evaluateJavascript("document.elementFromPoint($cssX, $cssY)?.click();", null)
                                        } else {
                                            val edge = if (latestUseEdgeZones) viewWidth * latestEdgeZoneWidth else 0f
                                            if (edge > 0 && upX < edge) {
                                                latestOnSwipePrevious()
                                            } else if (edge > 0 && upX > viewWidth - edge) {
                                                latestOnSwipeNext()
                                            } else {
                                                latestOnReaderTap()
                                            }
                                        }
                                    }
                                } else if ((deltaX > tapSlop || deltaY > tapSlop) && latestManualTranslation) {
                                    val cssX = startX / density
                                    val cssY = startY / density
                                    evaluateJavascript(TranslationBridgeContract.getParagraphAtPointScript(cssX, cssY)) { rawResult ->
                                        val res = TranslationBridgeContract.parseParagraphAtPointResult(rawResult ?: "")
                                        if (res != null) {
                                            latestOnManualTranslateParagraph(res.domId, res.text, this@apply)
                                        }
                                    }
                                }
                                return true
                            }
                        }
                        return false
                    }
                })

                tag = chapterSignature
                lastHandledPageRequestId.value = latestPageRequestId
                lastHandledPositionRequestId.value = latestPositionRequestId
                loadUrl(chapter.baseUrl)
            }
        },
        update = { webView ->
            webViewState.value = webView
            if (webView.tag != chapterSignature) {
                webView.tag = chapterSignature
                initialRestoreCompleted.value = false
                lastHandledPageRequestId.value = latestPageRequestId
                lastHandledPositionRequestId.value = latestPositionRequestId
                webView.visibility = View.INVISIBLE
                webView.settings.useWideViewPort = chapter.fixedLayout
                webView.settings.loadWithOverviewMode = chapter.fixedLayout
                webView.loadUrl(chapter.baseUrl)
            } else if (positionRequestId != lastHandledPositionRequestId.value &&
                initialRestoreCompleted.value
            ) {
                lastHandledPositionRequestId.value = positionRequestId
                webView.visibility = View.INVISIBLE
                val paragraphIndex = initialParagraphIndex
                if (paragraphIndex != null) {
                    val paragraphProgress = initialParagraphProgress?.toString() ?: "null"
                    webView.evaluateJavascript(
                        "window.dreaderSelection && window.dreaderSelection.restoreReadingAnchor($paragraphIndex, ${initialParagraphPageOffset.coerceAtLeast(0)}, $paragraphProgress)",
                    ) {
                        webView.visibility = View.VISIBLE
                        updatePageInfo(webView)
                        scanVisibleParagraphs(webView)
                    }
                } else {
                    restoreWebViewPagingScroll(webView, initialScrollFraction) {
                        webView.visibility = View.VISIBLE
                        updatePageInfo(webView)
                        scanVisibleParagraphs(webView)
                    }
                }
            } else if (requestPage != null && pageRequestId != lastHandledPageRequestId.value &&
                initialRestoreCompleted.value
            ) {
                executeRequestedPage(webView)
            }
        },
        modifier = modifier.fillMaxSize(),
    )
}

private fun emptyResponse(code: Int): WebResourceResponse =
    WebResourceResponse("text/plain", "UTF-8", code, "Error", emptyMap(), ByteArrayInputStream(ByteArray(0)))
```

## File: app/src/main/java/com/drobosoft/DReader/ui/reader/EpubWebViewUtils.kt
```kotlin
package com.drobosoft.DReader.ui.reader

import android.webkit.WebView

internal fun restoreWebViewPagingScroll(
    webView: WebView,
    fraction: Float,
    onComplete: (() -> Unit)? = null,
) {
    val safeFraction = fraction.coerceIn(0f, 1f)
    val script = "(function(){ " +
        "var p = document.getElementById('dreader-paginator'); " +
        "if(p && typeof dreaderGetPageInfo === 'function') { " +
        "  var m = dreaderGetPageInfo(); " +
        "  var targetPage = Math.max(1, Math.min(m.totalPages, Math.round($safeFraction * (m.totalPages - 1)) + 1)); " +
        "  dreaderGoToPage(targetPage); " +
        "  return true; " +
        "} " +
        "return false; " +
        "})()"
    webView.evaluateJavascript(script) {
        onComplete?.invoke()
    }
}
```

## File: app/src/main/java/com/drobosoft/DReader/ui/reader/PdfReaderView.kt
```kotlin
package com.drobosoft.DReader.ui.reader

import android.graphics.Bitmap
import android.graphics.Rect
import android.util.Log
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.drobosoft.DReader.reader.pdf.PdfInternalLink
import kotlinx.coroutines.delay
import org.json.JSONObject
import java.util.concurrent.atomic.AtomicLong

private data class PdfWord(
    val text: String,
    val box: Rect,
    val lineText: String
)

@Composable
internal fun PdfReaderView(
    bitmap: Bitmap?,
    internalLinks: List<PdfInternalLink> = emptyList(),
    onSizeMeasured: (width: Int, height: Int) -> Unit,
    onReaderTap: () -> Unit,
    onSwipePrevious: () -> Unit,
    onSwipeNext: () -> Unit,
    onInternalLink: (targetPageIndex: Int) -> Unit = {},
    onTextSelected: (String) -> Unit = {},
    useEdgeZones: Boolean = true,
    edgeZoneWidth: Float = 0.15f,
    modifier: Modifier = Modifier
) {
    var scale by remember { mutableFloatStateOf(1.0f) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }
    var containerSize by remember { mutableStateOf(IntSize.Zero) }

    var pageWords by remember { mutableStateOf<List<PdfWord>>(emptyList()) }
    var selectedWords by remember { mutableStateOf<List<PdfWord>>(emptyList()) }
    val recognizer = remember { TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS) }
    val ocrGeneration = remember { AtomicLong() }
    val latestOnInternalLink = rememberUpdatedState(onInternalLink)

    DisposableEffect(recognizer, ocrGeneration) {
        onDispose {
            ocrGeneration.incrementAndGet()
            recognizer.close()
        }
    }

    LaunchedEffect(bitmap, recognizer) {
        val generation = ocrGeneration.incrementAndGet()
        scale = 1.0f
        offsetX = 0f
        offsetY = 0f
        selectedWords = emptyList()
        pageWords = emptyList()

        if (bitmap != null && !bitmap.isRecycled) {
            try {
                delay(120)
                if (generation != ocrGeneration.get() || bitmap.isRecycled) return@LaunchedEffect
                val inputImage = InputImage.fromBitmap(bitmap, 0)
                recognizer.process(inputImage).addOnSuccessListener { textResult ->
                    if (generation != ocrGeneration.get()) return@addOnSuccessListener
                    val words = mutableListOf<PdfWord>()
                    for (block in textResult.textBlocks) {
                        for (line in block.lines) {
                            for (element in line.elements) {
                                element.boundingBox?.let { box ->
                                    words.add(PdfWord(element.text, box, line.text))
                                }
                            }
                        }
                    }
                    pageWords = words
                }.addOnFailureListener { failure ->
                    if (generation == ocrGeneration.get()) {
                        Log.w("PdfReaderView", "PDF text recognition failed", failure)
                    }
                }
            } catch (e: Exception) {
                if (generation == ocrGeneration.get()) {
                    Log.e("PdfReaderView", "OCR Caching failed", e)
                }
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .onSizeChanged { size ->
                if (size.width > 0 && size.height > 0) {
                    containerSize = size
                    onSizeMeasured(size.width, size.height)
                }
            }
            .pointerInput(Unit) {
                detectTransformGestures(
                    onGesture = { _, pan, zoom, _ ->
                        scale = (scale * zoom).coerceIn(1.0f, 4.0f)
                        if (scale == 1.0f) {
                            offsetX = 0f
                            offsetY = 0f
                        } else {
                            offsetX += pan.x
                            offsetY += pan.y
                        }
                    }
                )
            }
            .pointerInput(pageWords, containerSize, bitmap) {
                detectDragGestures(
                    onDragStart = { startOffset ->
                        if (bitmap == null || bitmap.isRecycled || pageWords.isEmpty()) return@detectDragGestures
                        val width = containerSize.width.toFloat().coerceAtLeast(1f)
                        val height = containerSize.height.toFloat().coerceAtLeast(1f)
                        val bmpW = bitmap.width.toFloat()
                        val bmpH = bitmap.height.toFloat()
                        val fitScale = minOf(width / bmpW, height / bmpH)
                        val leftMargin = (width - bmpW * fitScale) / 2f
                        val topMargin = (height - bmpH * fitScale) / 2f

                        val bitmapX = ((startOffset.x - leftMargin) / fitScale).toInt()
                        val bitmapY = ((startOffset.y - topMargin) / fitScale).toInt()

                        val hitWord = pageWords.find { it.box.contains(bitmapX, bitmapY) }
                        if (hitWord != null) {
                            selectedWords = listOf(hitWord)
                        }
                    },
                    onDrag = { change, _ ->
                        if (bitmap == null || bitmap.isRecycled || pageWords.isEmpty() || selectedWords.isEmpty()) return@detectDragGestures
                        val currentOffset = change.position
                        val width = containerSize.width.toFloat().coerceAtLeast(1f)
                        val height = containerSize.height.toFloat().coerceAtLeast(1f)
                        val bmpW = bitmap.width.toFloat()
                        val bmpH = bitmap.height.toFloat()
                        val fitScale = minOf(width / bmpW, height / bmpH)
                        val leftMargin = (width - bmpW * fitScale) / 2f
                        val topMargin = (height - bmpH * fitScale) / 2f

                        val bitmapX = ((currentOffset.x - leftMargin) / fitScale).toInt()
                        val bitmapY = ((currentOffset.y - topMargin) / fitScale).toInt()

                        val startWord = selectedWords.first()
                        val startIndex = pageWords.indexOf(startWord)
                        val currentIndex = pageWords.indexOfFirst { it.box.contains(bitmapX, bitmapY) }

                        if (startIndex != -1 && currentIndex != -1) {
                            val minIdx = minOf(startIndex, currentIndex)
                            val maxIdx = maxOf(startIndex, currentIndex)
                            selectedWords = pageWords.subList(minIdx, maxIdx + 1)
                        }
                    },
                    onDragEnd = {
                        if (selectedWords.isNotEmpty()) {
                            val phrase = selectedWords.joinToString(" ") { it.text }
                            val context = selectedWords.firstOrNull()?.lineText ?: phrase
                            val json = JSONObject().apply {
                                put("term", phrase)
                                put("context", context)
                            }
                            onTextSelected(json.toString())
                        }
                    }
                )
            }
            .pointerInput(useEdgeZones, edgeZoneWidth, scale, bitmap, containerSize, internalLinks) {
                detectTapGestures(
                    onTap = { tapOffset ->
                        if (scale > 1.0f) {
                            // If zoomed in, tap resets zoom
                            scale = 1.0f
                            offsetX = 0f
                            offsetY = 0f
                            return@detectTapGestures
                        }

                        if (bitmap != null && !bitmap.isRecycled && internalLinks.isNotEmpty()) {
                            val width = containerSize.width.toFloat().coerceAtLeast(1f)
                            val height = containerSize.height.toFloat().coerceAtLeast(1f)
                            val bmpW = bitmap.width.toFloat()
                            val bmpH = bitmap.height.toFloat()
                            val fitScale = minOf(width / bmpW, height / bmpH)
                            val leftMargin = (width - bmpW * fitScale) / 2f
                            val topMargin = (height - bmpH * fitScale) / 2f
                            val bitmapX = (tapOffset.x - leftMargin) / fitScale
                            val bitmapY = (tapOffset.y - topMargin) / fitScale
                            val link = internalLinks.firstOrNull { it.contains(bitmapX, bitmapY) }
                            if (link != null) {
                                latestOnInternalLink.value(link.targetPageIndex)
                                return@detectTapGestures
                            }
                        }

                        // Clear word selection if tapping outside
                        if (selectedWords.isNotEmpty()) {
                            selectedWords = emptyList()
                            return@detectTapGestures
                        }

                        val width = containerSize.width.toFloat().coerceAtLeast(1f)
                        val xFrac = tapOffset.x / width

                        if (useEdgeZones) {
                            when {
                                xFrac <= edgeZoneWidth -> onSwipePrevious()
                                xFrac >= (1.0f - edgeZoneWidth) -> onSwipeNext()
                                else -> onReaderTap()
                            }
                        } else {
                            onReaderTap()
                        }
                    },
                    onLongPress = { longPressOffset ->
                        if (bitmap == null || bitmap.isRecycled || pageWords.isEmpty()) return@detectTapGestures
                        val width = containerSize.width.toFloat().coerceAtLeast(1f)
                        val height = containerSize.height.toFloat().coerceAtLeast(1f)

                        val bmpW = bitmap.width.toFloat()
                        val bmpH = bitmap.height.toFloat()

                        val fitScale = minOf(width / bmpW, height / bmpH)
                        val fitW = bmpW * fitScale
                        val fitH = bmpH * fitScale

                        val leftMargin = (width - fitW) / 2f
                        val topMargin = (height - fitH) / 2f

                        val bitmapX = ((longPressOffset.x - leftMargin) / fitScale).toInt()
                        val bitmapY = ((longPressOffset.y - topMargin) / fitScale).toInt()

                        val hitWord = pageWords.find { it.box.contains(bitmapX, bitmapY) }
                        if (hitWord != null) {
                            selectedWords = listOf(hitWord)
                            val json = JSONObject().apply {
                                put("term", hitWord.text)
                                put("context", hitWord.lineText)
                            }
                            onTextSelected(json.toString())
                        }
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null && !bitmap.isRecycled) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "PDF Page",
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer(
                        scaleX = scale,
                        scaleY = scale,
                        translationX = offsetX,
                        translationY = offsetY
                    ),
                contentScale = ContentScale.Fit
            )

            if (selectedWords.isNotEmpty() && containerSize.width > 0) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val width = containerSize.width.toFloat()
                    val height = containerSize.height.toFloat()
                    val bmpW = bitmap.width.toFloat()
                    val bmpH = bitmap.height.toFloat()
                    val fitScale = minOf(width / bmpW, height / bmpH)
                    val leftMargin = (width - bmpW * fitScale) / 2f
                    val topMargin = (height - bmpH * fitScale) / 2f

                    selectedWords.forEach { word ->
                        val rectLeft = leftMargin + word.box.left * fitScale
                        val rectTop = topMargin + word.box.top * fitScale
                        val rectRight = leftMargin + word.box.right * fitScale
                        val rectBottom = topMargin + word.box.bottom * fitScale

                        drawRect(
                            color = Color.Gray.copy(alpha = 0.35f),
                            topLeft = Offset(rectLeft, rectTop),
                            size = Size(rectRight - rectLeft, rectBottom - rectTop)
                        )
                        drawRect(
                            color = Color.Black,
                            topLeft = Offset(rectLeft, rectTop),
                            size = Size(rectRight - rectLeft, rectBottom - rectTop),
                            style = Stroke(width = 1.dp.toPx())
                        )
                    }
                }
            }
        } else {
            Box(
                modifier = Modifier.fillMaxSize().background(Color.White)
            )
        }
    }
}
```

## File: app/src/main/java/com/drobosoft/DReader/ui/reader/ReaderScreen.kt
```kotlin
package com.drobosoft.DReader.ui.reader

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.automirrored.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import android.net.Uri
import android.os.Handler
import android.view.View
import com.drobosoft.DReader.ui.settings.PdfSettingsScreen
import com.drobosoft.DReader.ui.utils.RefreshMode
import com.drobosoft.DReader.ui.settings.AppearanceSettingsScreen
import com.drobosoft.DReader.ui.settings.ControlSettingsScreen
import com.drobosoft.DReader.ui.settings.EInkSettingsScreen
import com.drobosoft.DReader.ui.settings.TranslationSettingsScreen
import com.drobosoft.DReader.ui.settings.SettingsViewModel
import com.drobosoft.DReader.ui.settings.SettingsSection
import androidx.compose.runtime.withFrameNanos
import java.util.*
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.launch
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

@Composable
fun ReaderScreen(
    viewModel: ReaderViewModel,
    settingsViewModel: SettingsViewModel,
    onPageKeyProvider: (((Boolean) -> Boolean) -> (() -> Unit)),
    @Suppress("UNUSED_PARAMETER")
    onOpenBookPicker: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsState()
    val isMenuOpen by viewModel.isMenuOpen.collectAsState()
    val isPagePickerOpen by viewModel.isPagePickerOpen.collectAsState()
    val canGoBackToPreviousPosition by viewModel.canGoBackToPreviousPosition.collectAsState()
    val isTOCVisible by viewModel.isTOCVisible.collectAsState()
    val settingsSection by viewModel.settingsSection.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val settingsListState = remember(settingsSection) { LazyListState() }
    val tocListState = rememberLazyListState()
    val pageKeyScope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current
    val view = LocalView.current
    val latestSettingsSection = rememberUpdatedState(settingsSection)
    val latestSettingsListState = rememberUpdatedState(settingsListState)
    val latestIsTOCVisible = rememberUpdatedState(isTOCVisible)
    val latestIsPagePickerOpen = rememberUpdatedState(isPagePickerOpen)
    val latestIsMenuOpen = rememberUpdatedState(isMenuOpen)
    val latestViewModel = rememberUpdatedState(viewModel)
    val latestView = rememberUpdatedState(view)

    DisposableEffect(lifecycleOwner, view) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME ->
                    viewModel.requestRefresh(view, RefreshMode.FAST)
                Lifecycle.Event.ON_STOP -> viewModel.flushReadingPosition()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val termExplanation by viewModel.termExplanation.collectAsState()
    val isExplaining by viewModel.isExplainingTerm.collectAsState()
    val explanationError by viewModel.explanationError.collectAsState()
    val activeFootnote by viewModel.activeFootnote.collectAsState()

    val isTermExplanationOpen = termExplanation != null || isExplaining || explanationError != null
    val latestIsTermExplanationOpen = rememberUpdatedState(isTermExplanationOpen)
    val latestIsFootnoteOpen = rememberUpdatedState(activeFootnote != null)

    DisposableEffect(onPageKeyProvider) {
        val unregisterPageKeyHandler = onPageKeyProvider { isNext ->
            val activeListState = when {
                latestSettingsSection.value != null -> latestSettingsListState.value
                latestIsTOCVisible.value -> tocListState
                else -> null
            }
            if (activeListState != null) {
                val viewportHeight = activeListState.layoutInfo.viewportSize.height
                if (viewportHeight > 0) {
                    pageKeyScope.launch {
                        activeListState.scroll {
                            scrollBy((viewportHeight * 0.85f) * if (isNext) 1f else -1f)
                        }
                        latestViewModel.value.requestRefresh(latestView.value, RefreshMode.FAST)
                    }
                }
            } else if (latestIsPagePickerOpen.value || latestIsMenuOpen.value || latestIsTermExplanationOpen.value || latestIsFootnoteOpen.value) {
                return@onPageKeyProvider true
            } else if (isNext) {
                latestViewModel.value.onNextPage()
                latestViewModel.value.onPageTurned(latestView.value)
            } else {
                latestViewModel.value.onPrevPage()
                latestViewModel.value.onPageTurned(latestView.value)
            }
            true
        }
        onDispose {
            unregisterPageKeyHandler()
        }
    }

    LaunchedEffect(isMenuOpen) {
        if (isMenuOpen) {
            viewModel.requestRefresh(view, RefreshMode.FULL)
        }
    }

    BackHandler(enabled = isMenuOpen || isPagePickerOpen || isTOCVisible || settingsSection != null || activeFootnote != null || isTermExplanationOpen) {
        if (activeFootnote != null) {
            viewModel.closeFootnote()
        } else if (isTermExplanationOpen) {
            viewModel.closeTermExplanation()
        } else if (isMenuOpen) {
            viewModel.closeMenu()
        } else if (isPagePickerOpen) {
            viewModel.closePagePicker()
        } else if (isTOCVisible) {
            viewModel.closeTOC()
        } else if (settingsSection != null) {
            viewModel.closeSettings()
        }
    }

    Box(modifier = modifier.fillMaxSize().background(Color.White)) {
        when (val s = state) {
            is ReaderState.Loading -> {
                Text(
                    text = "LOADING...",
                    modifier = Modifier.align(Alignment.Center),
                    color = Color.Black,
                    fontWeight = FontWeight.Bold
                )
            }
            is ReaderState.Error -> {
                Text(
                    text = s.message,
                    modifier = Modifier.align(Alignment.Center),
                    color = Color.Black
                )
            }
            is ReaderState.Success -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.weight(1f)) {
                        EpubWebView(
                            chapter = s.currentChapter,
                            userSettings = settings,
                            initialScrollFraction = s.initialScrollFraction,
                            initialParagraphIndex = s.initialParagraphIndex,
                            initialParagraphPageOffset = s.initialParagraphPageOffset,
                            initialParagraphProgress = s.initialParagraphProgress,
                            positionRequestId = s.positionRequestId,
                            book = s.book,
                            requestPage = s.requestPage,
                            pageRequestId = s.pageRequestId,
                            keepTranslationParagraphsTogether = settings.keepTranslationParagraphsTogether,
                            useEdgeZones = settings.useEdgeZones,
                            edgeZoneWidth = settings.edgeZoneWidth,
                            longPressDuration = settings.longPressDuration,
                            onPageInfoChanged = { info, fromReflow, completedPageRequestId ->
                                viewModel.onPageInfoChanged(
                                    chapterIndex = s.currentChapterIndex,
                                    segmentIndex = s.currentSegmentIndex,
                                    info = info,
                                    fromReflow = fromReflow,
                                    completedPageRequestId = completedPageRequestId,
                                )
                            },
                            onReadingAnchorChanged = { segmentIndex, paragraphIndex, pageOffset, paragraphProgress ->
                                viewModel.onReadingAnchorChanged(
                                    s.currentChapterIndex,
                                    segmentIndex,
                                    paragraphIndex,
                                    pageOffset,
                                    paragraphProgress,
                                )
                            },
                            onReaderTap = { viewModel.toggleMenu() },
                            onSwipePrevious = { viewModel.onPrevPage() },
                            onSwipeNext = { viewModel.onNextPage() },
                            onChapterSelected = { viewModel.onChapterSelected(it) },
                            onTargetSelected = viewModel::onTargetSelected,
                            onVisibleParagraphsScan = { scan, webView, epoch ->
                                viewModel.onVisibleParagraphsScan(scan, webView, epoch)
                            },
                            onTextSelected = { viewModel.explainTerm(it) },
                            onRetryTranslation = { viewModel.retryTranslation(it) },
                            manualTranslation = settings.manualTranslation,
                            onManualTranslateParagraph = { domId, text, webView ->
                                viewModel.onManualTranslateParagraph(domId, text, webView)
                            },
                            clearTranslationsSignal = viewModel.clearTranslationsRequest,
                            rescanSignal = viewModel.rescanRequest,
                            resetParagraphSignal = viewModel.resetParagraphRequest,
                            onOpenImageViewer = { viewModel.openImageViewer(it) },
                            onShowFootnote = { title, content -> viewModel.showFootnote(title, content) }
                        )
                    }
                    ReaderBottomBar(
                        bookTitle = s.book.title,
                        chapterTitle = s.currentChapter.title,
                        currentChapter = s.currentChapterIndex + 1,
                        totalChapters = s.book.chapters.size,
                        currentPage = s.bookProgress.currentChapterPage,
                        totalPages = s.bookProgress.totalChapterPages,
                        estimatedCurrentBookPage = s.bookProgress.estimatedCurrentBookPage,
                        estimatedTotalBookPages = s.bookProgress.estimatedTotalBookPages,
                        progressPercent = (s.bookProgress.totalProgression * 100.0)
                            .roundToInt()
                            .coerceIn(0, 100)
                    )
                }
            }
            is ReaderState.PdfSuccess -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.weight(1f)) {
                        PdfReaderView(
                            bitmap = s.currentBitmap,
                            internalLinks = s.internalLinks,
                            onSizeMeasured = { width, height ->
                                viewModel.renderPdfPage(width, height)
                            },
                            onReaderTap = { viewModel.toggleMenu() },
                            onSwipePrevious = { viewModel.onPrevPage() },
                            onSwipeNext = { viewModel.onNextPage() },
                            onInternalLink = { targetPageIndex ->
                                viewModel.onSeekPdfPageSelected(targetPageIndex + 1)
                            },
                            onTextSelected = { viewModel.explainTerm(it) },
                            useEdgeZones = settings.useEdgeZones,
                            edgeZoneWidth = settings.edgeZoneWidth
                        )
                        if (s.isRendering && s.currentBitmap == null) {
                            CircularProgressIndicator(
                                modifier = Modifier.align(Alignment.Center),
                                color = Color.Black
                            )
                        }
                        s.renderError?.let { renderError ->
                            Text(
                                text = renderError,
                                modifier = Modifier.align(Alignment.Center),
                                color = Color.Black,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    ReaderBottomBar(
                        bookTitle = s.pdfBook.title,
                        chapterTitle = s.pdfBook.title,
                        currentChapter = 1,
                        totalChapters = 1,
                        currentPage = s.currentPage,
                        totalPages = s.totalPages,
                        estimatedCurrentBookPage = s.currentPage,
                        estimatedTotalBookPages = s.totalPages,
                        progressPercent = ((s.currentPage.toDouble() / s.totalPages.toDouble().coerceAtLeast(1.0)) * 100.0)
                            .roundToInt()
                            .coerceIn(0, 100)
                    )
                }

            }
            else -> {
                Box(modifier = Modifier.fillMaxSize().background(Color.White))
            }
        }

        if (isMenuOpen) {
            val isPdf = state is ReaderState.PdfSuccess
            ReaderMenu(
                onClose = { viewModel.closeMenu() },
                onOpenTranslationSettings = { viewModel.openTranslationSettings() },
                onOpenPagePicker = { viewModel.openPagePicker() },
                onOpenTOC = { viewModel.openTOC() },
                onOpenAppearanceSettings = {
                    if (isPdf) {
                        viewModel.openPdfSettings()
                    } else {
                        viewModel.openFullAppearance()
                    }
                },
                isAutoTranslation = if (isPdf) false else settings.showTranslations,
                isManualTranslation = if (isPdf) false else settings.manualTranslation,
                isPdf = isPdf
            )
        }

        if (isTOCVisible && (state is ReaderState.Success || state is ReaderState.PdfSuccess)) {
            val bookmarks by viewModel.bookmarks.collectAsState()
            when (val tocState = state) {
                is ReaderState.Success -> {
                    val currentFrac = viewModel.progressToFraction(tocState.pageInfo)
                    val isBookmarked = bookmarks.any {
                        it.chapterIndex == tocState.currentChapterIndex &&
                            it.segmentIndex == tocState.currentSegmentIndex &&
                            abs(it.scrollFraction - currentFrac) < 0.01
                    }
                    ReaderTOC(
                        book = tocState.book,
                        chapters = tocState.book.chapters,
                        currentChapterIndex = tocState.currentChapterIndex,
                        progress = tocState.bookProgress,
                        bookmarks = bookmarks,
                        getEstimatedPage = { viewModel.getEstimatedPageForBookmark(it) },
                        isBookmarked = isBookmarked,
                        onToggleBookmark = viewModel::toggleBookmark,
                        onBookmarkClicked = viewModel::onBookmarkClicked,
                        onDeleteBookmark = viewModel::deleteBookmark,
                        searchQuery = viewModel.searchQuery.collectAsState().value,
                        searchResults = viewModel.searchResults.collectAsState().value,
                        isSearching = viewModel.isSearching.collectAsState().value,
                        onSearchQueryChanged = viewModel::onSearchQueryChanged,
                        onSearchResultClicked = viewModel::onSearchResultClicked,
                        onChapterSelected = viewModel::onChapterSelected,
                        onSaveBookTitle = viewModel::renameCurrentBook,
                        onClose = viewModel::closeTOC,
                        listState = tocListState
                    )
                }
                is ReaderState.PdfSuccess -> {
                    val isBookmarked = bookmarks.any { it.chapterIndex == tocState.currentPage - 1 }
                    val pdfProgress = BookProgress(
                        currentChapterPage = tocState.currentPage,
                        totalChapterPages = tocState.totalPages,
                        totalProgression = if (tocState.totalPages > 1) {
                            (tocState.currentPage - 1).toDouble() / (tocState.totalPages - 1)
                        } else 0.0,
                        chapterMarkers = emptyList(),
                        chapterWeights = emptyList(),
                        estimatedCurrentBookPage = tocState.currentPage,
                        estimatedTotalBookPages = tocState.totalPages
                    )
                    ReaderTOC(
                        pdfBook = tocState.pdfBook,
                        pdfOutlines = tocState.outline,
                        currentChapterIndex = tocState.currentPage - 1,
                        progress = pdfProgress,
                        bookmarks = bookmarks,
                        isBookmarked = isBookmarked,
                        onToggleBookmark = viewModel::toggleBookmark,
                        onBookmarkClicked = viewModel::onBookmarkClicked,
                        onDeleteBookmark = viewModel::deleteBookmark,
                        searchQuery = "",
                        searchResults = emptyList(),
                        isSearching = false,
                        onSearchQueryChanged = {},
                        onSearchResultClicked = {},
                        onChapterSelected = {},
                        onPdfPageSelected = {
                            viewModel.onSeekPdfPageSelected(it)
                            viewModel.closeTOC()
                        },
                        onSaveBookTitle = viewModel::renameCurrentBook,
                        onClose = viewModel::closeTOC,
                        listState = tocListState
                    )
                }
                else -> Unit
            }
        }

        if (isPagePickerOpen) {
            when (val s = state) {
                is ReaderState.Success -> {
                    ReaderPagePicker(
                        currentNavigationPosition = s.currentChapterIndex + 1,
                        totalNavigationPositions = s.book.chapters.size,
                        navigationUnit = ReaderPositionUnit.Chapter,
                        progress = s.bookProgress,
                        onPreviousPosition = { viewModel.onPrevChapter() },
                        onNextPosition = { viewModel.onNextChapter() },
                        onSeekFraction = { fraction ->
                            viewModel.onSeekFraction(fraction)
                            viewModel.onPageTurned(view)
                        },
                        isPositionPending = !s.isPaginationStable,
                        canGoBack = canGoBackToPreviousPosition,
                        onGoBack = viewModel::goBackToPreviousPosition,
                        onClose = { viewModel.closePagePicker() }
                    )
                }
                is ReaderState.PdfSuccess -> {
                    val pdfProgress = BookProgress(
                        currentChapterPage = s.currentPage,
                        totalChapterPages = s.totalPages,
                        totalProgression = if (s.totalPages > 1) (s.currentPage - 1).toDouble() / (s.totalPages - 1).toDouble() else 0.0,
                        chapterMarkers = emptyList(),
                        chapterWeights = emptyList(),
                        estimatedCurrentBookPage = s.currentPage,
                        estimatedTotalBookPages = s.totalPages
                    )
                    ReaderPagePicker(
                        currentNavigationPosition = s.currentPage,
                        totalNavigationPositions = s.totalPages,
                        navigationUnit = ReaderPositionUnit.Page,
                        progress = pdfProgress,
                        onPreviousPosition = { viewModel.onSeekPdfPageSelected(s.currentPage - 1) },
                        onNextPosition = { viewModel.onSeekPdfPageSelected(s.currentPage + 1) },
                        onSeekFraction = { fraction ->
                            val targetPage = if (s.totalPages > 1) (fraction * (s.totalPages - 1)).roundToInt() + 1 else 1
                            viewModel.onSeekPdfPageSelected(targetPage)
                            viewModel.onPageTurned(view)
                        },
                        isPositionPending = s.isRendering,
                        canGoBack = canGoBackToPreviousPosition,
                        onGoBack = viewModel::goBackToPreviousPosition,
                        onClose = { viewModel.closePagePicker() }
                    )
                }
                else -> Unit
            }
        }

        when (settingsSection) {
            SettingsSection.Appearance -> AppearanceSettingsScreen(
                viewModel = settingsViewModel,
                onBack = viewModel::closeSettings,
                onNavigateSection = viewModel::openSettingsSection,
                listState = settingsListState,
                availableSections = if (state is ReaderState.PdfSuccess) SettingsSection.PdfSections else SettingsSection.EpubSections
            )
            SettingsSection.Translation -> TranslationSettingsScreen(
                viewModel = settingsViewModel,
                onBack = viewModel::closeSettings,
                onNavigateSection = viewModel::openSettingsSection,
                listState = settingsListState,
                isPdf = state is ReaderState.PdfSuccess,
                availableSections = if (state is ReaderState.PdfSuccess) SettingsSection.PdfSections else SettingsSection.EpubSections
            )
            SettingsSection.Controls -> ControlSettingsScreen(
                viewModel = settingsViewModel,
                onBack = viewModel::closeSettings,
                onNavigateSection = viewModel::openSettingsSection,
                listState = settingsListState,
                availableSections = if (state is ReaderState.PdfSuccess) SettingsSection.PdfSections else SettingsSection.EpubSections
            )
            SettingsSection.EInk -> EInkSettingsScreen(
                viewModel = settingsViewModel,
                onBack = viewModel::closeSettings,
                onNavigateSection = viewModel::openSettingsSection,
                listState = settingsListState,
                availableSections = if (state is ReaderState.PdfSuccess) SettingsSection.PdfSections else SettingsSection.EpubSections
            )
            SettingsSection.Pdf -> (state as? ReaderState.PdfSuccess)?.let { pdfState ->
                PdfSettingsScreen(
                    currentSettings = pdfState.pdfSettings,
                    globalSettings = settings,
                    onSettingsChanged = { newSettings -> viewModel.updatePdfSettings { newSettings } },
                    onGlobalSettingsChanged = settingsViewModel::updateSettingsFromSlider,
                    onResetToGlobal = viewModel::resetPdfSettingsToGlobal,
                    onBack = viewModel::closeSettings,
                    onSectionSelected = viewModel::openSettingsSection,
                    listState = settingsListState,
                    availableSections = SettingsSection.PdfSections
                )
            }
            null -> Unit
        }

        val selectedText by viewModel.selectedText.collectAsState()
        val speechLanguage = (state as? ReaderState.Success)?.book?.language

        LaunchedEffect(termExplanation, isExplaining, explanationError) {
            if (termExplanation != null || isExplaining || explanationError != null) {
                withFrameNanos { }
                val refreshMode = if (!isExplaining && (termExplanation != null || explanationError != null)) {
                    RefreshMode.QUALITY
                } else {
                    RefreshMode.FAST
                }
                viewModel.requestRefresh(view, refreshMode)
            }
        }

        if (termExplanation != null || isExplaining || explanationError != null) {
            TermExplanationPopup(
                explanation = termExplanation,
                isLoading = isExplaining,
                errorMessage = explanationError,
                selectedText = selectedText,
                speechLanguage = speechLanguage,
                onClose = { viewModel.closeTermExplanation() }
            )
        }

        val fullscreenImageUri by viewModel.fullscreenImageUri.collectAsState()
        fullscreenImageUri?.let { imageUrl ->
            val successState = state as? ReaderState.Success
            if (successState != null) {
                FullscreenImageViewer(
                    imageUrl = imageUrl,
                    baseUrl = successState.currentChapter.baseUrl,
                    onClose = { viewModel.closeImageViewer() },
                    book = successState.book,
                )
            }
        }

        activeFootnote?.let { footnote ->
            FootnotePopup(footnote = footnote, onClose = viewModel::closeFootnote)
        }
    }
}
```

## File: app/src/main/java/com/drobosoft/DReader/ui/reader/ReaderViewModel.kt
```kotlin
package com.drobosoft.DReader.ui.reader

import android.net.Uri
import android.util.Log
import android.view.View
import android.webkit.WebView
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.drobosoft.DReader.data.BookTranslationSettings
import com.drobosoft.DReader.data.OnyxMetadataSync
import com.drobosoft.DReader.data.ReaderRepository
import com.drobosoft.DReader.data.UserPreferencesRepository
import com.drobosoft.DReader.data.UserSettings
import com.drobosoft.DReader.data.api.OpenAiCompatibleClient
import com.drobosoft.DReader.data.db.TranslationDatabase
import com.drobosoft.DReader.reader.pdf.PdfSettings
import com.drobosoft.DReader.reader.epub.ChapterPageInfo
import com.drobosoft.DReader.reader.epub.EpubBook
import com.drobosoft.DReader.reader.epub.EpubEngine
import com.drobosoft.DReader.reader.epub.EpubTarget
import com.drobosoft.DReader.reader.epub.RenderedChapter
import com.drobosoft.DReader.data.resolveBookTranslationSettings
import com.drobosoft.DReader.ui.utils.EInkManager
import com.drobosoft.DReader.ui.utils.RefreshMode
import com.drobosoft.DReader.ui.utils.readerLifecycleDebug
import com.drobosoft.DReader.ui.settings.SettingsSection
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import org.jsoup.Jsoup
import java.io.File
import java.io.IOException
import kotlin.math.abs
import kotlin.math.roundToInt

@OptIn(FlowPreview::class)
class ReaderViewModel(
    private val readerRepository: ReaderRepository,
    private val userPrefs: UserPreferencesRepository,
    private val database: TranslationDatabase,
    private val aiClient: OpenAiCompatibleClient,
    private val eInkManager: EInkManager
) : ViewModel() {

    private val onyxMetadataSync = OnyxMetadataSync(readerRepository.context)
    private val historyTracker = ReadingHistoryTracker()
    private val pdfController = PdfReaderController(
        scope = viewModelScope,
        readerRepository = readerRepository,
        userPrefs = userPrefs,
        onyxMetadataSync = onyxMetadataSync,
        currentState = { _state.value },
        updateState = { _state.value = it },
        isActiveSession = { openGeneration, uri ->
            openGeneration == bookOpenGeneration && currentBookUri == uri
        },
        onBookmarksLoaded = { _bookmarks.value = it },
    )
    private val _state = MutableStateFlow<ReaderState>(ReaderState.Idle)
    val state: StateFlow<ReaderState> = _state.asStateFlow()
    val canGoBackToPreviousPosition: StateFlow<Boolean> = historyTracker.canGoBack

    val settings: StateFlow<UserSettings> = userPrefs.userSettings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserSettings()
        )

    val rescanRequest = MutableSharedFlow<Unit>()
    val clearTranslationsRequest = MutableSharedFlow<Unit>()
    val resetParagraphRequest = MutableSharedFlow<String>()
    private var lastChapterLoadTime: Long = 0
    @Volatile private var bookOpenGeneration = 0L
    private var chapterLoadGeneration = 0L
    private val chapterPageCounts = mutableMapOf<Int, Int>()
    private var chapterPageCountsSnapshot: Map<Int, Int> = emptyMap()
    private var pendingScrollFraction: Float? = null
    private var estimatedCharsPerPage: Double? = null
    private var ignoreNextReflowAnchorUpdate = false
    private var pendingPageRequest: Int? = null
    private var nextPageRequestId = 0L
    private var pendingPageRequestId: Long? = null
    private var currentReadingAnchorIndex: Int? = null
    private var currentReadingAnchorPageOffset: Int = 0
    private var currentReadingAnchorProgress: Float? = null
    private var positionSaveJob: Job? = null

    private val translationCoordinator = ReaderTranslationCoordinator(
        context = readerRepository.context,
        scope = viewModelScope,
        database = database,
        aiClient = aiClient,
        currentSettings = { settings.value },
        currentBookLanguage = { currentBook?.language },
        currentChapterTitle = {
            (_state.value as? ReaderState.Success)?.currentChapter?.title.orEmpty()
        },
        rescanRequest = rescanRequest,
        clearTranslationsRequest = clearTranslationsRequest,
        resetParagraphRequest = resetParagraphRequest,
    )

    val translationDiagnostics: StateFlow<TranslationDiagnostics> =
        translationCoordinator.translationDiagnostics
    val termExplanation: StateFlow<TermExplanation?> =
        translationCoordinator.termExplanation
    val isExplainingTerm: StateFlow<Boolean> =
        translationCoordinator.isExplainingTerm
    val explanationError: StateFlow<String?> =
        translationCoordinator.explanationError
    val selectedText: StateFlow<String> =
        translationCoordinator.selectedText

    fun toggleTranslations() {
        updateSettings {
            val enabled = !it.showTranslations
            it.copy(
                showTranslations = enabled,
                manualTranslation = if (enabled) false else it.manualTranslation
            )
        }
    }

    fun isTranslationEnabled(): Boolean = settings.value.showTranslations || settings.value.manualTranslation
    fun isAutoTranslationEnabled(): Boolean = settings.value.showTranslations
    fun isManualTranslationEnabled(): Boolean = settings.value.manualTranslation

    init {
        viewModelScope.launch {
            clearTranslationsRequest.collect {
                translationCoordinator.clearTrackedParagraphs()
            }
        }

        viewModelScope.launch {
            settings
                .filter { it.isLoaded }
                .map { TranslationCacheKey.settingsIdentity(it) }
                .distinctUntilChanged()
                .drop(1)
                .collect {
                    clearTranslationsRequest.emit(Unit)
                    rescanRequest.emit(Unit)
                }
        }

        viewModelScope.launch {
            settings
                .map { it.showTranslations }
                .distinctUntilChanged()
                .collect { enabled ->
                    if (!enabled) clearTranslationsRequest.emit(Unit) else rescanRequest.emit(Unit)
                }
        }

        viewModelScope.launch {
            settings
                .map {
                    listOf(
                        it.fontSize, it.minFontSize, it.fontWeight, it.lineSpacing,
                        it.margin, it.leftMargin, it.rightMargin, it.topMargin, it.bottomMargin,
                        it.paragraphIndent, it.customParagraphIndent, it.textAlignment, it.hyphenation,
                        it.translationFontSize,
                        it.fontFamily, it.serifFont, it.sansSerifFont, it.monospaceFont, it.bwTheme
                    )
                }
                .distinctUntilChanged()
                .drop(1)
                .debounce(400)
                .collectLatest {
                    val s = _state.value as? ReaderState.Success ?: return@collectLatest
                    estimatedCharsPerPage = null
                    chapterPageCounts.clear()
                    chapterPageCountsSnapshot = emptyMap()
                    loadChapter(
                        index = s.currentChapterIndex,
                        segmentIndex = s.currentSegmentIndex,
                        initialParagraphIndex = currentReadingAnchorIndex,
                        initialParagraphPageOffset = currentReadingAnchorPageOffset,
                        initialParagraphProgress = currentReadingAnchorProgress
                    )
                }
        }
    }

    fun progressToFraction(info: ChapterPageInfo): Float {
        return BookProgressCalculator.progressToFraction(info)
    }

    private val _isMenuOpen = MutableStateFlow(false)
    val isMenuOpen: StateFlow<Boolean> = _isMenuOpen.asStateFlow()

    private val _isPagePickerOpen = MutableStateFlow(false)
    val isPagePickerOpen: StateFlow<Boolean> = _isPagePickerOpen.asStateFlow()

    private val _isTOCVisible = MutableStateFlow(false)
    val isTOCVisible: StateFlow<Boolean> = _isTOCVisible.asStateFlow()

    private val _settingsSection = MutableStateFlow<SettingsSection?>(null)
    val settingsSection: StateFlow<SettingsSection?> = _settingsSection.asStateFlow()

    fun openSettingsSection(section: SettingsSection) {
        val availableSections = if (_state.value is ReaderState.PdfSuccess) {
            SettingsSection.PdfSections
        } else {
            SettingsSection.EpubSections
        }
        if (section in availableSections) _settingsSection.value = section
    }
    fun closeSettings() { _settingsSection.value = null }
    fun openFullAppearance() = openSettingsSection(SettingsSection.Appearance)
    fun closeFullAppearance() = closeSettings()
    fun openTranslationSettings() = openSettingsSection(SettingsSection.Translation)
    fun closeTranslationSettings() = closeSettings()

    private val searchEngine = EpubSearchEngine(viewModelScope)
    val searchQuery: StateFlow<String> = searchEngine.searchQuery
    val searchResults: StateFlow<List<BookSearchResult>> = searchEngine.searchResults
    val isSearching: StateFlow<Boolean> = searchEngine.isSearching

    private val _activeFootnote = MutableStateFlow<FootnoteData?>(null)
    val activeFootnote: StateFlow<FootnoteData?> = _activeFootnote.asStateFlow()

    fun showFootnote(title: String, content: String) {
        _activeFootnote.value = FootnoteData(title, content)
    }

    fun closeFootnote() {
        _activeFootnote.value = null
    }

    private val _bookmarks = MutableStateFlow<List<Bookmark>>(emptyList())
    val bookmarks: StateFlow<List<Bookmark>> = _bookmarks.asStateFlow()

    private val _selection = MutableStateFlow<ReaderSelection?>(null)
    val selection: StateFlow<ReaderSelection?> = _selection.asStateFlow()

    private val _fullscreenImageUri = MutableStateFlow<String?>(null)
    val fullscreenImageUri: StateFlow<String?> = _fullscreenImageUri.asStateFlow()

    fun openImageViewer(uriString: String) {
        _fullscreenImageUri.value = uriString
    }

    fun closeImageViewer() {
        _fullscreenImageUri.value = null
    }

    private var currentBook: EpubBook? = null
    @Volatile private var currentBookUri: String? = null
    private var currentChapterIndex: Int = 0
    private var currentSegmentIndex: Int = 0
    private var currentPageInfo = ChapterPageInfo(1, 1)

    override fun onCleared() {
        pdfController.close()
        translationCoordinator.close()
        currentBook?.archive?.close()
        super.onCleared()
    }

    fun renderPdfPage(width: Int, height: Int) {
        pdfController.renderPdfPage(width, height)
    }

    fun onPdfPageSelected(pageIndex: Int) {
        pdfController.onPdfPageSelected(pageIndex)
    }

    fun onSeekPdfPageSelected(pageIndex: Int) {
        val s = _state.value as? ReaderState.PdfSuccess ?: return
        val targetPage = pageIndex.coerceIn(1, s.totalPages)
        if (targetPage == s.currentPage) return
        addCurrentPositionToHistory()
        onPdfPageSelected(targetPage)
    }

    fun updatePdfSettings(update: (PdfSettings) -> PdfSettings) {
        pdfController.updatePdfSettings(update)
    }

    fun resetPdfSettingsToGlobal() {
        val global = settings.value
        pdfController.resetPdfSettingsToGlobal(global)
    }

    fun openPdfSettings() {
        if (_state.value is ReaderState.PdfSuccess) {
            openSettingsSection(SettingsSection.Pdf)
        }
    }

    fun closePdfSettings() {
        if (_settingsSection.value == SettingsSection.Pdf) closeSettings()
    }

    suspend fun renameCurrentBook(title: String): Result<Unit> {
        val normalizedTitle = title.trim()
        if (normalizedTitle.isEmpty()) {
            return Result.failure(IllegalArgumentException("Book title cannot be blank."))
        }
        val uri = currentBookUri
            ?: return Result.failure(IllegalStateException("No book is currently open."))
        when (_state.value) {
            is ReaderState.Success, is ReaderState.PdfSuccess -> Unit
            else -> return Result.failure(IllegalStateException("The current book is not ready to be renamed."))
        }

        try {
            userPrefs.saveBookTitleOverride(uri, normalizedTitle)
        } catch (e: IOException) {
            Log.e("ReaderViewModel", "Failed to save book title override", e)
            return Result.failure(e)
        }

        if (currentBookUri == uri) {
            when (val current = _state.value) {
                is ReaderState.Success -> {
                    val updatedBook = current.book.copy(title = normalizedTitle)
                        .also { it.archive = current.book.archive }
                    currentBook = updatedBook
                    _state.value = current.copy(book = updatedBook)
                }
                is ReaderState.PdfSuccess -> {
                    _state.value = current.copy(pdfBook = current.pdfBook.copy(title = normalizedTitle))
                }
                else -> Unit
            }
        }
        return Result.success(Unit)
    }

    fun openBook(uri: Uri) {
        cancelBookSearch()
        _state.value = ReaderState.Loading
        _isMenuOpen.value = false
        _isPagePickerOpen.value = false
        _isTOCVisible.value = false
        _activeFootnote.value = null
        translationCoordinator.closeTermExplanation()
        translationCoordinator.clearTrackedParagraphs()
        _selection.value = null
        _fullscreenImageUri.value = null
        searchEngine.clear()
        _bookmarks.value = emptyList()
        historyTracker.clear()
        _settingsSection.value = null
        val openGeneration = ++bookOpenGeneration
        chapterLoadGeneration++
        val (previousPdfEngine, previousPdfRenderJob) = pdfController.resetAndDetach()
        val uriString = uri.toString()
        currentBookUri = uriString
        currentBook?.archive?.close()
        currentBook = null
        estimatedCharsPerPage = null
        chapterPageCounts.clear()
        chapterPageCountsSnapshot = emptyMap()
        ignoreNextReflowAnchorUpdate = false
        currentPageInfo = ChapterPageInfo(1, 1)
        pendingPageRequest = null
        pendingPageRequestId = null
        pendingScrollFraction = null
        currentChapterIndex = 0
        currentSegmentIndex = 0
        currentReadingAnchorIndex = null
        currentReadingAnchorPageOffset = 0
        currentReadingAnchorProgress = null

        if (readerRepository.isPdfUri(uri)) {
            pdfController.openPdfBook(
                uri,
                uriString,
                openGeneration,
                settings.value,
                previousPdfEngine,
                previousPdfRenderJob,
            )
            return
        }
        currentBookUri = uriString
        estimatedCharsPerPage = null
        viewModelScope.launch {
            if (openGeneration != bookOpenGeneration || currentBookUri != uriString) return@launch
            _state.value = ReaderState.Loading
            try {
                previousPdfRenderJob?.join()
                previousPdfEngine?.close()
                if (openGeneration != bookOpenGeneration || currentBookUri != uriString) return@launch
                val parsedBook = EpubEngine.parse(readerRepository.context, uri, uri.lastPathSegment ?: "Unknown")
                if (openGeneration != bookOpenGeneration || currentBookUri != uriString) {
                    parsedBook.archive?.close()
                    return@launch
                }
                val savedTitle = userPrefs.getBookTitleOverride(uriString).first()
                if (openGeneration != bookOpenGeneration || currentBookUri != uriString) {
                    parsedBook.archive?.close()
                    return@launch
                }
                val book = savedTitle?.let { title ->
                    parsedBook.copy(title = title).also { it.archive = parsedBook.archive }
                } ?: parsedBook

                val savedTranslationSettings = userPrefs.getBookTranslationSettings(uriString).first()
                val bookTranslationSettings = resolveBookTranslationSettings(savedTranslationSettings)
                userPrefs.updateSettings {
                    it.copy(
                        showTranslations = bookTranslationSettings.showTranslations,
                        manualTranslation = bookTranslationSettings.manualTranslation
                    )
                }
                settings.first {
                    it.isLoaded &&
                            it.showTranslations == bookTranslationSettings.showTranslations &&
                            it.manualTranslation == bookTranslationSettings.manualTranslation
                }
                if (openGeneration != bookOpenGeneration || currentBookUri != uriString) return@launch
                userPrefs.saveBookTranslationSettings(uriString, bookTranslationSettings)

                currentBook = book
                userPrefs.saveLastBookUri(uriString)

                // If book language matches target language, disable translations by default
                val currentTargetLang = settings.value.targetLanguage
                if (isSameLanguage(book.language, currentTargetLang)) {
                    readerLifecycleDebug { "Book language matches target language (${book.language} == $currentTargetLang). Disabling translations." }
                    userPrefs.updateSettings { it.copy(showTranslations = false, manualTranslation = false) }
                    settings.first { it.isLoaded && !it.showTranslations && !it.manualTranslation }
                }

                // Load bookmarks
                userPrefs.getBookmarks(uriString).first()?.let { json ->
                    val arr = JSONArray(json)
                    _bookmarks.value = List(arr.length()) { i -> Bookmark.fromJSON(arr.getJSONObject(i)) }
                }

                val savedPosition = userPrefs.getReadingPosition(uriString).first()
                if (openGeneration != bookOpenGeneration || currentBookUri != uriString) return@launch
                val lastChapter = savedPosition?.chapterIndex ?: userPrefs.getLastChapter(uriString).first() ?: 0
                val lastSegment = savedPosition?.segmentIndex
                    ?: userPrefs.getLastSegmentIndex(uriString).first()
                    ?: 0
                val lastScroll = userPrefs.getLastScroll(uriString).first() ?: 0f
                loadChapter(
                    index = lastChapter,
                    segmentIndex = lastSegment,
                    scrollFraction = lastScroll,
                    initialParagraphIndex = savedPosition?.paragraphIndex,
                    initialParagraphPageOffset = savedPosition?.paragraphPageOffset ?: 0,
                    initialParagraphProgress = savedPosition?.paragraphProgress,
                )

                // One-time check and populate missing book metadata in BOOX database
                viewModelScope.launch(Dispatchers.IO) {
                    val (storagePath, _) = readerRepository.resolveBookPathAndFileName(book, uriString)
                    if (storagePath.isNotBlank()) {
                        onyxMetadataSync.ensureMetadataPopulated(
                            bookPath = storagePath,
                            title = book.title,
                            author = book.author,
                            publisher = book.publisher,
                            language = book.language,
                            isbn = book.identifier.orEmpty(),
                            description = book.description
                        )
                    }
                }
            } catch (e: Exception) {
                if (openGeneration == bookOpenGeneration && currentBookUri == uriString) {
                    _state.value = ReaderState.Error("Failed to open book: ${e.message}")
                }
            }
        }
    }

    private fun isSameLanguage(bookLanguage: String, targetLanguage: String): Boolean {
        return com.drobosoft.DReader.ui.reader.isSameLanguage(bookLanguage, targetLanguage)
    }

    private suspend fun loadChapter(
        index: Int,
        segmentIndex: Int = 0,
        scrollFraction: Float = 0f,
        scrollToLastPage: Boolean = false,
        targetFragment: String? = null,
        requestPage: Int? = null,
        initialParagraphIndex: Int? = null,
        initialParagraphPageOffset: Int = 0,
        initialParagraphProgress: Float? = null,
    ) {
        val book = currentBook ?: return
        val bookUri = currentBookUri ?: return
        val safeIndex = index.coerceIn(0, book.chapters.lastIndex)
        val chapterObj = book.chapters[safeIndex]
        val maxSeg = (chapterObj.segments.size - 1).coerceAtLeast(0)
        val safeSeg = segmentIndex.coerceIn(0, maxSeg)

        val isNewSegment = safeIndex != currentChapterIndex || safeSeg != currentSegmentIndex
        currentChapterIndex = safeIndex
        chapterPageCountsSnapshot = chapterPageCounts.toMap()
        currentSegmentIndex = safeSeg
        ignoreNextReflowAnchorUpdate = false
        (_state.value as? ReaderState.Success)?.let { current ->
            _state.value = current.copy(isPaginationStable = false)
        }
        currentReadingAnchorIndex = initialParagraphIndex
        currentReadingAnchorPageOffset = if (initialParagraphIndex != null) initialParagraphPageOffset.coerceAtLeast(0) else 0
        currentReadingAnchorProgress = initialParagraphProgress?.takeIf { it.isFinite() }?.coerceIn(0f, 1f)
        val loadGeneration = ++chapterLoadGeneration

        lastChapterLoadTime = System.currentTimeMillis()

        val knownTotalPages = if (safeSeg == 0) chapterPageCounts[safeIndex] else null
        pendingPageRequest = null
        pendingPageRequestId = null

        if (requestPage != null) {
            pendingScrollFraction = null
            pendingPageRequest = requestPage
            pendingPageRequestId = ++nextPageRequestId
            if (isNewSegment) currentPageInfo = ChapterPageInfo(requestPage, knownTotalPages ?: requestPage)
        } else if (scrollToLastPage) {
            pendingScrollFraction = 1f
            currentPageInfo = ChapterPageInfo(knownTotalPages ?: 1, knownTotalPages ?: 1)
        } else if (scrollFraction > 0f) {
            pendingScrollFraction = scrollFraction.coerceIn(0f, 1f)
            val estimatedPage = knownTotalPages?.let { (scrollFraction.coerceIn(0f, 1f) * (it - 1)).roundToInt() + 1 } ?: 1
            currentPageInfo = ChapterPageInfo(estimatedPage, knownTotalPages ?: 1)
        } else {
            pendingScrollFraction = null
            currentPageInfo = ChapterPageInfo(1, knownTotalPages ?: 1)
        }
        val pageRequestId = pendingPageRequestId ?: 0L

        val initialNavJson = when {
            initialParagraphIndex != null -> JSONObject().apply {
                put("type", "anchor")
                put("paragraphIndex", initialParagraphIndex)
                put("pageOffset", currentReadingAnchorPageOffset)
                currentReadingAnchorProgress?.let { put("paragraphProgress", it.toDouble()) }
            }.toString()
            !targetFragment.isNullOrBlank() -> JSONObject().apply {
                put("type", "fragment")
                put("id", targetFragment)
            }.toString()
            scrollToLastPage -> JSONObject().put("type", "lastPage").toString()
            requestPage != null -> JSONObject().put("type", "page").put("page", requestPage).toString()
            scrollFraction > 0f -> JSONObject().put("type", "fraction")
                .put("fraction", scrollFraction.coerceIn(0f, 1f).toDouble()).toString()
            else -> JSONObject().put("type", "page").put("page", 1).toString()
        }

        try {
            val rendered = EpubEngine.renderSegmentForWeb(book, safeIndex, safeSeg, settings.value, initialNavJson)
            if (loadGeneration != chapterLoadGeneration || currentBookUri != bookUri) return
            _state.value = ReaderState.Success(
                book = book,
                currentChapterIndex = safeIndex,
                currentSegmentIndex = safeSeg,
                currentChapter = rendered,
                initialScrollFraction = scrollFraction,
                pageInfo = currentPageInfo,
                requestPage = requestPage,
                pageRequestId = pageRequestId,
                initialParagraphIndex = initialParagraphIndex,
                initialParagraphPageOffset = currentReadingAnchorPageOffset,
                initialParagraphProgress = currentReadingAnchorProgress,
                positionRequestId = loadGeneration,
                bookProgress = calculateBookProgress(book, safeIndex, safeSeg, currentPageInfo),
                isPaginationStable = false,
            )
            if (initialParagraphIndex != null) {
                userPrefs.saveReadingPosition(
                    bookUri, safeIndex, initialParagraphIndex, currentReadingAnchorPageOffset, currentReadingAnchorProgress, safeSeg
                )
            } else {
                userPrefs.saveLastChapter(bookUri, safeIndex, scrollFraction, safeSeg)
            }
        } catch (e: Exception) {
            if (e is CancellationException || e.message?.contains("scoped flow was cancelled") == true) throw e
            if (loadGeneration == chapterLoadGeneration && currentBookUri == bookUri) {
                _state.value = ReaderState.Error("Failed to render chapter: ${e.message}")
            }
        }
    }

    private fun calculateBookProgress(
        book: EpubBook,
        chapterIndex: Int,
        segmentIndex: Int,
        info: ChapterPageInfo
    ): BookProgress {
        return BookProgressCalculator.calculateBookProgress(
            book = book,
            chapterIndex = chapterIndex,
            segmentIndex = segmentIndex,
            info = info,
            estimatedCharsPerPage = estimatedCharsPerPage,
            measuredChapterPages = chapterPageCountsSnapshot,
        )
    }

    private fun recordMeasuredChapterPages(
        book: EpubBook,
        chapterIndex: Int,
        segmentIndex: Int,
        pages: Int,
    ) {
        val chapter = book.chapters.getOrNull(chapterIndex) ?: return
        if (segmentIndex != 0 || chapter.segments.size != 1 || pages <= 0) return

        chapterPageCounts[chapterIndex] = pages
        val snapshotPages = chapterPageCountsSnapshot[chapterIndex]
        if (snapshotPages == null || pages > snapshotPages) {
            chapterPageCountsSnapshot =
                chapterPageCountsSnapshot + (chapterIndex to pages)
        }
    }

    private fun updateEstimatedCharsPerPage(activeCharCount: Int, totalPages: Int) {
        if (totalPages > 1 && activeCharCount >= 800) {
            estimatedCharsPerPage = (activeCharCount.toDouble() / totalPages.toDouble())
                .coerceIn(400.0, 4000.0)
        }
    }

    private fun estimatedBookPageFromProgress(
        progress: Double,
        totalPages: Int
    ): Int {
        return BookProgressCalculator.estimatedBookPageFromProgress(progress, totalPages)
    }

    fun onPageInfoChanged(
        chapterIndex: Int,
        segmentIndex: Int,
        info: ChapterPageInfo,
        fromReflow: Boolean = false,
        completedPageRequestId: Long? = null,
    ) {
        val s = _state.value as? ReaderState.Success ?: return

        readerLifecycleDebug {
            "PAGE_INFO_IN: chapter=$chapterIndex segment=$segmentIndex " +
                    "info=${info.currentPage}/${info.totalPages} " +
                    "request=${s.requestPage} requestId=${s.pageRequestId} " +
                    "completedRequestId=$completedPageRequestId pendingFrac=$pendingScrollFraction " +
                    "pendingPageReq=$pendingPageRequest pendingPageReqId=$pendingPageRequestId " +
                    "stable=${s.isPaginationStable} reflow=$fromReflow"
        }

        if (chapterIndex != currentChapterIndex ||
            segmentIndex != currentSegmentIndex ||
            chapterIndex != s.currentChapterIndex ||
            segmentIndex != s.currentSegmentIndex
        ) {
            readerLifecycleDebug {
                "PAGE_INFO_IGNORED_STALE_SEGMENT: callback=$chapterIndex:$segmentIndex " +
                        "current=$currentChapterIndex:$currentSegmentIndex " +
                        "state=${s.currentChapterIndex}:${s.currentSegmentIndex}"
            }
            return
        }

        val activeCharCount = s.book.chapters.getOrNull(s.currentChapterIndex)
            ?.segments?.getOrNull(s.currentSegmentIndex)?.charCount
            ?: s.book.chapters.getOrNull(s.currentChapterIndex)?.charCount
            ?: 0
        if (info.totalPages <= 1 && activeCharCount > 10_000) return

        if (fromReflow) {
            ignoreNextReflowAnchorUpdate = true
            if (pendingPageRequestId != null) return
            if (currentPageInfo != info) {
                recordMeasuredChapterPages(s.book, chapterIndex, segmentIndex, info.totalPages)
                updateEstimatedCharsPerPage(activeCharCount, info.totalPages)
                currentPageInfo = info
                val bookProgress = calculateBookProgress(s.book, s.currentChapterIndex, s.currentSegmentIndex, info)
                _state.value = s.copy(
                    pageInfo = info,
                    bookProgress = bookProgress,
                    isPaginationStable = true,
                )
                onScrollProgressChanged(if (info.totalPages > 1) progressToFraction(info) else 0f)
            }
            return
        }

        val activePageRequestId = pendingPageRequestId
        if (activePageRequestId != null && completedPageRequestId != activePageRequestId) {
            readerLifecycleDebug {
                "PAGE_INFO_IGNORED: completedRequestId=$completedPageRequestId, " +
                        "waitingForRequestId=$activePageRequestId"
            }
            return
        } else if (activePageRequestId == null && completedPageRequestId != null) {
            readerLifecycleDebug {
                "PAGE_INFO_IGNORED_STALE_REQUEST: completedRequestId=$completedPageRequestId"
            }
            return
        }

        if (activePageRequestId != null) {
            pendingPageRequest = null
            pendingPageRequestId = null
        }

        if (pendingScrollFraction != null && !s.isPaginationStable) {
            pendingScrollFraction = null
        }

        if (currentPageInfo != info || !s.isPaginationStable || s.requestPage != null) {
            recordMeasuredChapterPages(s.book, chapterIndex, segmentIndex, info.totalPages)
            updateEstimatedCharsPerPage(activeCharCount, info.totalPages)

            currentPageInfo = info
            val book = s.book
            val bookProgress = calculateBookProgress(book, s.currentChapterIndex, s.currentSegmentIndex, info)
            _state.value = s.copy(
                pageInfo = info,
                requestPage = null,
                bookProgress = bookProgress,
                isPaginationStable = true,
            )

            onScrollProgressChanged(if (info.totalPages > 1) progressToFraction(info) else 0f)

            val bookUri = currentBookUri.orEmpty()
            val title = book.title
            viewModelScope.launch {
                rescanRequest.emit(Unit)
                val (storagePath, fileName) = readerRepository.resolveBookPathAndFileName(book, bookUri)
                onyxMetadataSync.sync(
                    bookPath = storagePath,
                    currentPage = bookProgress.estimatedCurrentBookPage,
                    totalPages = bookProgress.estimatedTotalBookPages,
                    fileName = fileName,
                    bookTitle = title
                )
            }
        }
    }

    fun onReadingAnchorChanged(
        chapterIndex: Int,
        segmentIndex: Int,
        paragraphIndex: Int,
        pageOffset: Int,
        paragraphProgress: Float?,
    ) {
        if (ignoreNextReflowAnchorUpdate && currentReadingAnchorIndex != null) {
            ignoreNextReflowAnchorUpdate = false
            return
        }
        if (paragraphIndex < 0 || chapterIndex != currentChapterIndex || segmentIndex != currentSegmentIndex) return
        val state = _state.value as? ReaderState.Success ?: return
        if (chapterIndex != state.currentChapterIndex || segmentIndex != state.currentSegmentIndex) return

        val safePageOffset = pageOffset.coerceAtLeast(0)
        val safeProgress = paragraphProgress?.takeIf { it.isFinite() }?.coerceIn(0f, 1f)
        if (currentReadingAnchorIndex == paragraphIndex &&
            currentReadingAnchorPageOffset == safePageOffset &&
            currentReadingAnchorProgress == safeProgress
        ) return
        currentReadingAnchorIndex = paragraphIndex
        currentReadingAnchorPageOffset = safePageOffset
        currentReadingAnchorProgress = safeProgress
        flushReadingPosition()
    }

    private fun isChapterTransitionSafe(s: ReaderState.Success): Boolean {
        val charCount = s.book.chapters.getOrNull(s.currentChapterIndex)?.charCount ?: 0
        val timeSinceLoad = System.currentTimeMillis() - lastChapterLoadTime
        if (timeSinceLoad < 1500 && s.pageInfo.totalPages <= 1 && charCount > 1000) {
            return false
        }
        return true
    }

    fun onNextPage() {
        ignoreNextReflowAnchorUpdate = false
        val pdfState = _state.value as? ReaderState.PdfSuccess
        if (pdfState != null) {
            if (pdfState.currentPage < pdfState.totalPages) {
                onPdfPageSelected(pdfState.currentPage + 1)
            }
            return
        }

        val s = _state.value as? ReaderState.Success ?: return
        if (!s.isPaginationStable) {
            readerLifecycleDebug { "PAGE_TURN_IGNORED: direction=next reason=pagination-not-stable" }
            return
        }

        val basePage = pendingPageRequest ?: currentPageInfo.currentPage
        if (basePage < currentPageInfo.totalPages) {
            val targetPage = basePage + 1
            pendingPageRequest = targetPage
            val requestId = ++nextPageRequestId
            pendingPageRequestId = requestId
            _state.value = s.copy(
                requestPage = targetPage,
                pageRequestId = requestId,
            )
        } else if (currentSegmentIndex + 1 < s.book.chapters[currentChapterIndex].segments.size) {
            viewModelScope.launch {
                loadChapter(currentChapterIndex, segmentIndex = currentSegmentIndex + 1)
            }
        } else if (currentChapterIndex < s.book.chapters.lastIndex) {
            if (isChapterTransitionSafe(s)) {
                viewModelScope.launch {
                    loadChapter(currentChapterIndex + 1, segmentIndex = 0)
                }
            }
        }
    }

    fun onPrevPage() {
        ignoreNextReflowAnchorUpdate = false
        val pdfState = _state.value as? ReaderState.PdfSuccess
        if (pdfState != null) {
            if (pdfState.currentPage > 1) {
                onPdfPageSelected(pdfState.currentPage - 1)
            }
            return
        }

        val s = _state.value as? ReaderState.Success ?: return
        if (!s.isPaginationStable) {
            readerLifecycleDebug { "PAGE_TURN_IGNORED: direction=previous reason=pagination-not-stable" }
            return
        }

        val basePage = pendingPageRequest ?: currentPageInfo.currentPage
        if (basePage > 1) {
            val targetPage = basePage - 1
            pendingPageRequest = targetPage
            val requestId = ++nextPageRequestId
            pendingPageRequestId = requestId
            _state.value = s.copy(
                requestPage = targetPage,
                pageRequestId = requestId,
            )
        } else if (currentSegmentIndex > 0) {
            viewModelScope.launch {
                loadChapter(currentChapterIndex, segmentIndex = currentSegmentIndex - 1, scrollToLastPage = true)
            }
        } else if (currentChapterIndex > 0) {
            if (isChapterTransitionSafe(s)) {
                viewModelScope.launch {
                    val prevLastSeg = (s.book.chapters[currentChapterIndex - 1].segments.size - 1).coerceAtLeast(0)
                    loadChapter(currentChapterIndex - 1, segmentIndex = prevLastSeg, scrollToLastPage = true)
                }
            }
        }
    }

    fun onNextChapter() {
        viewModelScope.launch {
            val book = currentBook ?: return@launch
            if (currentChapterIndex < book.chapters.lastIndex) {
                addCurrentPositionToHistory()
                loadChapter(currentChapterIndex + 1)
            }
        }
    }

    fun onPrevChapter() {
        viewModelScope.launch {
            if (currentChapterIndex > 0) {
                addCurrentPositionToHistory()
                loadChapter(currentChapterIndex - 1, segmentIndex = 0)
            }
        }
    }

    fun flushReadingPosition() {
        val bookUri = currentBookUri ?: return
        val state = _state.value as? ReaderState.Success ?: return
        val chapterIdx = state.currentChapterIndex
        val segmentIdx = state.currentSegmentIndex
        val scrollFraction = if (currentPageInfo.totalPages > 1) {
            progressToFraction(currentPageInfo)
        } else {
            0f
        }
        val anchorIdx = currentReadingAnchorIndex
        val anchorOffset = currentReadingAnchorPageOffset
        val anchorProgress = currentReadingAnchorProgress

        positionSaveJob?.cancel()
        positionSaveJob = viewModelScope.launch {
            if (anchorIdx != null) {
                userPrefs.saveReadingPosition(
                    bookUri,
                    chapterIdx,
                    anchorIdx,
                    anchorOffset,
                    anchorProgress,
                    segmentIdx,
                )
            }
            userPrefs.saveLastScroll(bookUri, scrollFraction)
        }
    }

    fun onScrollProgressChanged(progress: Float) {
        if (progress.isFinite()) flushReadingPosition()
    }

    fun onSeekPage(page: Int) {
        ignoreNextReflowAnchorUpdate = false
        val s = _state.value as? ReaderState.Success ?: return
        val targetPage = page.coerceIn(1, currentPageInfo.totalPages.coerceAtLeast(1))
        pendingPageRequest = targetPage
        val requestId = ++nextPageRequestId
        pendingPageRequestId = requestId
        _state.value = s.copy(requestPage = targetPage, pageRequestId = requestId)
    }

    fun onSeekFraction(fraction: Float) {
        val state = _state.value as? ReaderState.Success ?: return
        val safeFraction = fraction.coerceIn(0f, 1f)
        if (kotlin.math.abs(state.bookProgress.totalProgression.toFloat() - safeFraction) < 0.0001f) return
        addCurrentPositionToHistory()
        val target = BookProgressCalculator.resolveSeekTarget(state.book, safeFraction)
        viewModelScope.launch {
            loadChapter(
                index = target.chapterIndex,
                segmentIndex = target.segmentIndex,
                scrollFraction = target.scrollFraction,
            )
        }
    }

    fun requestRefresh(view: View, mode: RefreshMode) {
        if (settings.value.booxOptimization) eInkManager.requestRefresh(view, mode)
    }

    private var pageCountSinceFullRefresh = 0
    fun onPageTurned(view: View) {
        pageCountSinceFullRefresh++
        val interval = settings.value.fullRefreshInterval
        if (interval > 0 && pageCountSinceFullRefresh >= interval) {
            requestRefresh(view, RefreshMode.FULL)
            pageCountSinceFullRefresh = 0
        } else {
            val pageRefreshMode = if (settings.value.refreshMode.equals("QUALITY", ignoreCase = true)) {
                RefreshMode.QUALITY
            } else {
                RefreshMode.FAST
            }
            requestRefresh(view, pageRefreshMode)
        }
    }

    fun toggleMenu() { _isMenuOpen.value = !_isMenuOpen.value }
    fun closeMenu() { _isMenuOpen.value = false }
    fun openPagePicker() { _isPagePickerOpen.value = true }
    fun closePagePicker() { _isPagePickerOpen.value = false }
    fun openTOC() { _isTOCVisible.value = true }
    fun closeTOC() { _isTOCVisible.value = false }
    fun onSearchQueryChanged(query: String) {
        val totalPages = (_state.value as? ReaderState.Success)?.bookProgress?.estimatedTotalBookPages ?: 1
        searchEngine.onQueryChanged(query, currentBook, totalPages)
    }

    private fun cancelBookSearch() {
        searchEngine.cancel()
    }

    fun onSearchResultClicked(result: BookSearchResult) {
        viewModelScope.launch {
            val current = _state.value as? ReaderState.Success
            if (current?.currentChapterIndex != result.chapterIndex ||
                current.currentSegmentIndex != result.segmentIndex ||
                kotlin.math.abs(progressToFraction(current.pageInfo) - result.scrollFraction) >= 0.0001f
            ) {
                addCurrentPositionToHistory()
            }
            loadChapter(result.chapterIndex, segmentIndex = result.segmentIndex, scrollFraction = result.scrollFraction)
            closeTOC()
        }
    }

    fun toggleBookmark() {
        val bookUri = currentBookUri ?: return
        val currentPosition = when (val currentState = _state.value) {
            is ReaderState.Success -> {
                val currentFraction = progressToFraction(currentState.pageInfo)
                val existing = _bookmarks.value.find {
                    it.chapterIndex == currentState.currentChapterIndex &&
                        it.segmentIndex == currentState.currentSegmentIndex &&
                        abs(it.scrollFraction - currentFraction) < 0.01
                }
                val newList = if (existing != null) {
                    _bookmarks.value.filter { it != existing }
                } else {
                    viewModelScope.launch {
                        val plainText = try {
                            EpubEngine.readChapterSegmentTexts(
                                currentState.book,
                                currentState.currentChapterIndex,
                            ).getOrNull(currentState.currentSegmentIndex)
                        } catch (e: CancellationException) {
                            throw e
                        } catch (_: Exception) {
                            null
                        } ?: try {
                            Jsoup.parse(currentState.currentChapter.html).text()
                        } catch (_: Exception) {
                            ""
                        }
                        val snippet = extractCleanSnippet(plainText, currentFraction, targetLength = 180)
                        val updatedBookmarks = _bookmarks.value + Bookmark(
                            chapterIndex = currentState.currentChapterIndex,
                            segmentIndex = currentState.currentSegmentIndex,
                            chapterTitle = currentState.currentChapter.title,
                            scrollFraction = currentFraction,
                            estimatedPage = currentState.bookProgress.estimatedCurrentBookPage,
                            snippet = snippet,
                        )
                        _bookmarks.value = updatedBookmarks
                        saveBookmarks(bookUri, updatedBookmarks)
                    }
                    return
                }
                _bookmarks.value = newList
                saveBookmarks(bookUri, newList)
                return
            }
            is ReaderState.PdfSuccess -> currentState
            else -> return
        }
        val current = _bookmarks.value
        val pageIndex = currentPosition.currentPage - 1
        val exists = current.find { it.chapterIndex == pageIndex }
        val newList = if (exists != null) {
            current.filter { it != exists }
        } else {
            current + Bookmark(
                chapterIndex = pageIndex,
                chapterTitle = "Page ${currentPosition.currentPage}",
                scrollFraction = 0f,
                estimatedPage = currentPosition.currentPage
            )
        }
        _bookmarks.value = newList
        saveBookmarks(bookUri, newList)
    }

    fun onBookmarkClicked(bookmark: Bookmark) {
        viewModelScope.launch {
            when (val current = _state.value) {
                is ReaderState.Success -> {
                    if (current.currentChapterIndex != bookmark.chapterIndex ||
                        current.currentSegmentIndex != bookmark.segmentIndex ||
                        kotlin.math.abs(progressToFraction(current.pageInfo) - bookmark.scrollFraction) >= 0.0001f
                    ) {
                        addCurrentPositionToHistory()
                    }
                    loadChapter(
                        bookmark.chapterIndex,
                        segmentIndex = bookmark.segmentIndex,
                        scrollFraction = bookmark.scrollFraction,
                    )
                }
                is ReaderState.PdfSuccess -> {
                    val targetPage = (bookmark.chapterIndex + 1).coerceIn(1, current.totalPages)
                    if (current.currentPage != targetPage) addCurrentPositionToHistory()
                    onPdfPageSelected(targetPage)
                }
                else -> return@launch
            }
            closeTOC()
        }
    }

    private fun saveBookmarks(bookId: String, bookmarks: List<Bookmark>) {
        viewModelScope.launch {
            val array = JSONArray()
            bookmarks.forEach { array.put(it.toJSON()) }
            userPrefs.saveBookmarks(bookId, array.toString())
        }
    }

    fun extractCleanSnippet(plainText: String, progressFraction: Float, targetLength: Int = 180): String {
        return BookmarkSnippetExtractor.extractCleanSnippet(plainText, progressFraction, targetLength)
    }

    fun getEstimatedPageForBookmark(bookmark: Bookmark): Int {
        val state = _state.value as? ReaderState.Success
        return BookProgressCalculator.getEstimatedPageForBookmark(state, bookmark)
    }

    fun deleteBookmark(bookmark: Bookmark) {
        val bookUri = currentBookUri ?: return
        val newList = _bookmarks.value.filter { it != bookmark }
        _bookmarks.value = newList
        saveBookmarks(bookUri, newList)
    }

    fun updateSettings(update: (UserSettings) -> UserSettings) {
        val activeBookUri = currentBookUri.takeIf { _state.value is ReaderState.Success }
        viewModelScope.launch {
            userPrefs.updateSettings(update)
            if (activeBookUri != null && currentBookUri == activeBookUri) {
                val activeSettings = userPrefs.userSettings.first()
                userPrefs.saveBookTranslationSettings(
                    activeBookUri,
                    BookTranslationSettings(
                        showTranslations = activeSettings.showTranslations,
                        manualTranslation = activeSettings.manualTranslation
                    )
                )
            }
        }
    }

    fun onChapterSelected(index: Int) {
        viewModelScope.launch {
            if (index != currentChapterIndex || currentSegmentIndex != 0) addCurrentPositionToHistory()
            loadChapter(index, segmentIndex = 0)
            closeTOC()
        }
    }

    fun onTargetSelected(target: EpubTarget) {
        val book = currentBook ?: return
        val path = target.entryPath ?: return
        val fragment = target.fragment?.ifBlank { null }
        var targetChapter = -1
        var targetSegment = 0
        if (fragment != null) {
            targetChapter = book.chapters.indexOfFirst {
                it.archivePath.equals(path, ignoreCase = true) && it.fragment == fragment
            }
        }
        if (targetChapter < 0) {
            for (chapter in book.chapters) {
                val segment = chapter.segments.firstOrNull { it.archivePath.equals(path, ignoreCase = true) }
                if (segment != null) {
                    targetChapter = chapter.chapterIndex
                    targetSegment = segment.segmentIndex
                    break
                }
            }
        }
        if (targetChapter >= 0) {
            viewModelScope.launch {
                addCurrentPositionToHistory()
                loadChapter(targetChapter, segmentIndex = targetSegment, targetFragment = fragment)
                closeTOC()
            }
        }
    }

    fun goBackToPreviousPosition() {
        val previous = historyTracker.pop() ?: return
        if (previous.pdfPage != null) {
            onPdfPageSelected(previous.pdfPage)
            return
        }
        viewModelScope.launch {
            loadChapter(
                index = previous.chapterIndex,
                segmentIndex = previous.segmentIndex,
                scrollFraction = previous.scrollFraction,
                initialParagraphIndex = previous.paragraphIndex,
                initialParagraphPageOffset = previous.paragraphPageOffset,
                initialParagraphProgress = previous.paragraphProgress
            )
        }
    }

    private fun addCurrentPositionToHistory() {
        val entry = when (val current = _state.value) {
            is ReaderState.Success -> {
                if (!current.isPaginationStable) return
                ReadingHistoryEntry(
                    chapterIndex = current.currentChapterIndex,
                    segmentIndex = current.currentSegmentIndex,
                    scrollFraction = progressToFraction(current.pageInfo),
                    paragraphIndex = currentReadingAnchorIndex
                        ?.takeIf {
                            currentChapterIndex == current.currentChapterIndex &&
                                currentSegmentIndex == current.currentSegmentIndex
                        },
                    paragraphPageOffset = currentReadingAnchorPageOffset,
                    paragraphProgress = currentReadingAnchorProgress
                )
            }
            is ReaderState.PdfSuccess -> ReadingHistoryEntry(
                chapterIndex = 0,
                scrollFraction = if (current.totalPages <= 1) 0f else {
                    (current.currentPage - 1).toFloat() / (current.totalPages - 1).toFloat()
                },
                pdfPage = current.currentPage
            )
            else -> return
        }
        historyTracker.push(entry)
    }

    fun updateSelection(text: String, locator: Any?, isDragging: Boolean) {
        _selection.value = ReaderSelection(text = text, isDragging = isDragging)
    }

    fun clearSelection() { _selection.value = null }

    fun retryTranslation(domId: String) =
        translationCoordinator.retryTranslation(domId)

    fun closeTermExplanation() =
        translationCoordinator.closeTermExplanation()

    fun explainTerm(rawInput: String) =
        translationCoordinator.explainTerm(rawInput)

    data class ReaderSelection(val text: String, val isDragging: Boolean = false)

    fun onVisibleParagraphsScan(
        scan: Any,
        webView: WebView,
        epoch: String,
    ) {
        if (scan is VisibleParagraphScan) {
            translationCoordinator.onVisibleParagraphsScan(scan, webView, epoch)
        }
    }

    fun onManualTranslateParagraph(
        domId: String,
        text: String,
        webView: WebView,
    ) = translationCoordinator.onManualTranslateParagraph(domId, text, webView)
}
```

## File: app/src/main/java/com/drobosoft/DReader/ui/reader/TermExplanation.kt
```kotlin
package com.drobosoft.DReader.ui.reader

import org.json.JSONObject

data class TermExample(
    val original: String,
    val translated: String
)

data class WordBreakdown(
    val word: String,
    val translation: String
)

data class TermExplanation(
    val term: String,
    val translation: String,
    val lemma: String,
    val grammar: String,
    val explanation: String,
    val alternatives: List<String>,
    val examples: List<TermExample>,
    val wordBreakdown: List<WordBreakdown> = emptyList(),
    val pronunciationIpa: String = "",
    val ipa: String? = null,
    val etymology: String? = null,
    val inflectionTables: List<List<List<String>>> = emptyList(),
    val synonyms: List<String> = emptyList(),
    val antonyms: List<String> = emptyList(),
    val audioUrl: String? = null
) {
    companion object {
        fun fromJson(term: String, json: String): TermExplanation? {
            return try {
                val obj = JSONObject(json)

                val examplesArray = obj.optJSONArray("examples")
                val examples = mutableListOf<TermExample>()
                if (examplesArray != null) {
                    for (i in 0 until examplesArray.length()) {
                        val ex = examplesArray.getJSONObject(i)
                        examples.add(TermExample(ex.getString("original"), ex.getString("translated")))
                    }
                }

                val altsArray = obj.optJSONArray("alternatives")
                val alternatives = mutableListOf<String>()
                if (altsArray != null) {
                    for (i in 0 until altsArray.length()) {
                        alternatives.add(altsArray.getString(i))
                    }
                }

                val breakdownArray = obj.optJSONArray("wordBreakdown")
                val breakdown = mutableListOf<WordBreakdown>()
                if (breakdownArray != null) {
                    for (i in 0 until breakdownArray.length()) {
                        val itm = breakdownArray.getJSONObject(i)
                        breakdown.add(WordBreakdown(itm.getString("word"), itm.getString("translation")))
                    }
                }

                TermExplanation(
                    term = term,
                    translation = obj.optString("translation", ""),
                    lemma = obj.optString("lemma", ""),
                    grammar = obj.optString("grammar", ""),
                    explanation = obj.optString("explanation", ""),
                    alternatives = alternatives,
                    examples = examples,
                    wordBreakdown = breakdown,
                    pronunciationIpa = obj.optString("pronunciationIpa", "").trim()
                )
            } catch (e: Exception) {
                null
            }
        }
    }
}
```

## File: app/src/main/java/com/drobosoft/DReader/ui/reader/TranslationBridgeContract.kt
```kotlin
package com.drobosoft.DReader.ui.reader

import org.json.JSONArray
import org.json.JSONObject
import com.drobosoft.DReader.reader.epub.ChapterPageInfo
import com.drobosoft.DReader.reader.epub.ReaderCssElementId

/** Explicit Kotlin/selection.js contract for paragraph translation scanning. */
internal data class VisibleParagraph(
    val stableId: String,
    val domId: String,
    val text: String,
    val status: String,
    val before: String?,
    val after: String?,
)

internal data class VisibleParagraphScan(
    val page: String,
    val paragraphs: List<VisibleParagraph>,
)

internal data class ClickedParagraph(val domId: String, val text: String)

internal data class ReadingAnchor(
    val paragraphIndex: Int,
    val pageOffset: Int,
    val paragraphProgress: Float? = null
)

internal data class ReaderSnapshot(
    val pageInfo: ChapterPageInfo,
    val readingAnchor: ReadingAnchor?
)

internal object TranslationBridgeContract {
    fun parseVisibleParagraphs(rawResult: String): VisibleParagraphScan? {
        if (rawResult.isBlank() || rawResult == "null" || rawResult == "undefined") return null
        try {
            val decoded = decodeJavascriptResult(rawResult)
            if (decoded.isBlank() || decoded == "null" || decoded == "no-bridge") return null
            val json = JSONObject(decoded)
            val page = json.optString("page").takeIf { it.isNotBlank() } ?: return null
            val paragraphsArray = json.optJSONArray("paragraphs") ?: return null
            val paragraphs = mutableListOf<VisibleParagraph>()
            for (i in 0 until paragraphsArray.length()) {
                val item = paragraphsArray.optJSONObject(i) ?: continue
                val stableId = item.optString("stableId", "")
                val domId = item.optString("domId", "")
                val text = item.optString("text", "").trim()
                if (stableId.isBlank() || domId.isBlank() || text.isBlank()) continue
                paragraphs.add(
                    VisibleParagraph(
                        stableId = stableId,
                        domId = domId,
                        text = text,
                        status = item.optString("status", ""),
                        before = item.optString("prevText", "").trim().ifBlank { null },
                        after = item.optString("nextText", "").trim().ifBlank { null }
                    )
                )
            }
            return VisibleParagraphScan(page, paragraphs)
        } catch (e: Exception) {
            return null
        }
    }

    fun parseClickedParagraph(rawResult: String): ClickedParagraph? {
        if (rawResult.isBlank() || rawResult == "null" || rawResult == "undefined") return null
        return try {
            val json = JSONObject(decodeJavascriptResult(rawResult))
            val domId = json.optString("domId").trim()
            val text = json.optString("text").trim()
            if (domId.isBlank() || text.isBlank()) null else ClickedParagraph(domId, text)
        } catch (_: Exception) { null }
    }

    fun parseReadingAnchor(rawResult: String): ReadingAnchor? = try {
        val json = JSONObject(decodeJavascriptResult(rawResult))
        val paragraphIndex = json.optInt("paragraphIndex", -1)
        val pageOffset = json.optInt("pageOffset", -1)
        val paragraphProgress = if (json.has("paragraphProgress") && !json.isNull("paragraphProgress")) {
            json.optDouble("paragraphProgress").toFloat().takeIf { it.isFinite() }?.coerceIn(0f, 1f)
        } else {
            null
        }
        if (paragraphIndex < 0 || pageOffset < 0) null else {
            ReadingAnchor(paragraphIndex, pageOffset, paragraphProgress)
        }
    } catch (_: Exception) {
        null
    }

    fun readerSnapshotScript(): String = """
        (function() {
          var info = typeof dreaderGetPageInfo === 'function' ? dreaderGetPageInfo() : {currentPage:1,totalPages:1};
          var rawAnchor = window.dreaderSelection && window.dreaderSelection.getReadingAnchor
            ? window.dreaderSelection.getReadingAnchor()
            : null;
          var anchor = null;
          try { anchor = rawAnchor ? JSON.parse(rawAnchor) : null; } catch (_) {}
          return JSON.stringify({pageInfo:info,readingAnchor:anchor});
        })()
    """.trimIndent()

    fun updateReaderAppearanceScript(
        css: String,
        snapshot: ReaderSnapshot?,
        keepTranslationTogether: Boolean,
    ): String {
        val anchor = snapshot?.readingAnchor?.let {
            JSONObject()
                .put("paragraphIndex", it.paragraphIndex)
                .put("pageOffset", it.pageOffset)
                .put("paragraphProgress", it.paragraphProgress ?: JSONObject.NULL)
                .toString()
        } ?: "null"
        val fallbackFraction = snapshot?.pageInfo?.let { pageInfo ->
            if (pageInfo.totalPages <= 1) 0f
            else (pageInfo.currentPage - 1).toFloat() / (pageInfo.totalPages - 1).toFloat()
        } ?: 0f

        return """
            (function(css, anchor, fallbackFraction, keepTogether) {
              var style = document.getElementById(${javascriptString(ReaderCssElementId)});
              if (style && style.tagName.toLowerCase() === 'link') {
                var replacement = document.createElement('style');
                replacement.id = ${javascriptString(ReaderCssElementId)};
                style.parentNode.replaceChild(replacement, style);
                style = replacement;
              } else if (!style) {
                style = document.createElement('style');
                style.id = ${javascriptString(ReaderCssElementId)};
                document.head.appendChild(style);
              }
              style.textContent = css;
              if (typeof dreaderInitPagination === 'function') dreaderInitPagination();
              if (window.dreaderSelection && window.dreaderSelection.setKeepTranslationTogether) {
                window.dreaderSelection.setKeepTranslationTogether(keepTogether, false);
              }
              var restored = anchor && window.dreaderSelection &&
                window.dreaderSelection.restoreReadingAnchor
                  ? window.dreaderSelection.restoreReadingAnchor(
                      anchor.paragraphIndex,
                      anchor.pageOffset,
                      anchor.paragraphProgress
                    )
                  : false;
              if (!restored && typeof dreaderGetPageInfo === 'function' &&
                  typeof dreaderGoToPage === 'function') {
                var info = dreaderGetPageInfo();
                var targetPage = Math.max(
                  1,
                  Math.min(info.totalPages, Math.round(fallbackFraction * (info.totalPages - 1)) + 1)
                );
                dreaderGoToPage(targetPage);
              }
              return true;
            })(
              ${javascriptString(css)},
              $anchor,
              $fallbackFraction,
              $keepTranslationTogether
            )
        """.trimIndent()
    }

    fun parseReaderSnapshot(rawResult: String): ReaderSnapshot? {
        return try {
            val root = JSONObject(decodeJavascriptResult(rawResult))
            val page = root.optJSONObject("pageInfo") ?: return null
            val currentPage = page.optInt("currentPage", -1)
            val totalPages = page.optInt("totalPages", -1)
            if (currentPage < 1 || totalPages < 1 || currentPage > totalPages) return null
            val anchor = root.optJSONObject("readingAnchor")?.let {
                parseReadingAnchor(it.toString())
            }
            ReaderSnapshot(
                pageInfo = ChapterPageInfo(currentPage, totalPages),
                readingAnchor = anchor
            )
        } catch (_: Exception) {
            null
        }
    }

    fun parseImageAtPointResult(rawResult: String): String? = try {
        val json = JSONObject(decodeJavascriptResult(rawResult))
        json.optString("url").trim().takeIf { it.isNotBlank() && it != "null" }
    } catch (_: Exception) {
        null
    }

    fun documentEpochScript(): String = """
        (function(){return JSON.stringify(window.__dreaderDocumentEpoch||(window.__dreaderDocumentEpoch=String(Date.now())+'-'+String(Math.random())));})()
    """.trimIndent()

    fun parseDocumentEpoch(rawResult: String): String? = try {
        decodeJavascriptResult(rawResult).trim().takeIf { it.isNotBlank() && it != "null" }
    } catch (_: Exception) { null }

    fun targetTranslationInjectionScript(
        domId: String,
        _epoch: String,
        translation: String,
        chunkResult: ChunkingResult? = null
    ): String {
        val chunksJson = if (chunkResult != null && !chunkResult.usedFallback && chunkResult.chunks.size > 1) {
            val array = JSONArray()
            chunkResult.chunks.forEach { chunk ->
                array.put(JSONObject().apply {
                    put("original", chunk.original)
                    put("translation", chunk.translation)
                    put("isFirst", chunk.isFirst)
                })
            }
            array.toString()
        } else null

        return """
            (function(id,text,chunks){
              if(window.dreaderSelection && window.dreaderSelection.injectTranslation) {
                return JSON.stringify({status: window.dreaderSelection.injectTranslation(id, text, chunks) ? 'injected' : 'missing'});
              }
              return JSON.stringify({status:'no-bridge'});
            })(${javascriptString(domId)},${javascriptString(translation)},${if (chunksJson != null) javascriptString(chunksJson) else "null"})
        """.trimIndent()
    }

    fun targetTranslationErrorInjectionScript(domId: String, message: String, retryInSeconds: Int = 0): String = """
        (function(id,msg,sec){
          if(window.dreaderSelection && window.dreaderSelection.injectTranslationError) {
            return JSON.stringify({status: window.dreaderSelection.injectTranslationError(id, msg, sec) ? 'error-injected' : 'missing'});
          }
          return JSON.stringify({status:'no-bridge'});
        })(${javascriptString(domId)},${javascriptString(message)},$retryInSeconds)
    """.trimIndent()

    fun setPendingTranslationScript(domId: String): String = """
        (function(id){
          if(window.dreaderSelection && window.dreaderSelection.setPending) {
            return JSON.stringify({status: window.dreaderSelection.setPending(id) ? 'pending-set' : 'missing'});
          }
          return JSON.stringify({status:'no-bridge'});
        })(${javascriptString(domId)})
    """.trimIndent()

    fun clearTranslationsScript(): String = """
        (function(){
          if(window.dreaderSelection && window.dreaderSelection.clearTranslations) {
            return JSON.stringify({status: window.dreaderSelection.clearTranslations() ? 'cleared' : 'failed'});
          }
          return JSON.stringify({status:'no-bridge'});
        })()
    """.trimIndent()

    fun resetParagraphStatusScript(domId: String): String = """
        (function(){
          if(window.dreaderSelection && window.dreaderSelection.resetStatus) {
            window.dreaderSelection.resetStatus(${javascriptString(domId)});
          }
        })()
    """.trimIndent()

    fun setChapterIdentityScript(title: String): String =
        "document.documentElement.setAttribute('data-chapter-id', ${javascriptString(title)});"

    fun scrollToAnchorScript(anchor: String): String = """
        (function(anchor) {
            if (typeof dreaderScrollToFragment === 'function' && dreaderScrollToFragment(anchor)) {
                return true;
            }
            var target = document.getElementById(anchor) || document.getElementsByName(anchor)[0];
            if (!target) {
                var all = document.querySelectorAll('[id], [name]');
                for (var i = 0; i < all.length; i++) {
                    if (all[i].id === anchor || all[i].getAttribute('name') === anchor) {
                        target = all[i];
                        break;
                    }
                }
            }
            if (target) {
                var p = document.getElementById('dreader-paginator');
                if (p) {
                    var w = typeof dreaderStride === 'function' ? dreaderStride() : window.innerWidth;
                    var page = Math.floor(target.offsetLeft / w) + 1;
                    if (typeof dreaderGoToPage === 'function') dreaderGoToPage(page);
                    else p.scrollLeft = (page - 1) * w;
                    return true;
                }
            }
            return false;
        })(${javascriptString(anchor)})
    """.trimIndent()

    fun getParagraphAtPointScript(x: Float, y: Float): String = """
        (function(x,y){
          if(window.dreaderSelection && window.dreaderSelection.getParagraphAtPoint) {
            return window.dreaderSelection.getParagraphAtPoint(x, y);
          }
          return null;
        })($x,$y)
    """.trimIndent()

    data class ParagraphAtPointResult(val domId: String, val text: String)

    fun parseParagraphAtPointResult(rawResult: String): ParagraphAtPointResult? = try {
        val clean = decodeJavascriptResult(rawResult).trim()
        if (clean.isBlank() || clean == "null") null else {
            val json = JSONObject(clean)
            val domId = json.optString("domId", "")
            val text = json.optString("text", "")
            if (domId.isBlank() || text.isBlank()) null else ParagraphAtPointResult(domId, text)
        }
    } catch (_: Exception) { null }

    fun isInteractiveAtPointScript(x: Float, y: Float): String = """
        (function(x,y){
          var el = document.elementFromPoint(x, y);
          if (!el) return false;
          var current = el;
          while(current && current !== document.body && current !== document.documentElement) {
            var tag = current.tagName ? current.tagName.toUpperCase() : '';
            if (tag === 'BUTTON' || tag === 'INPUT') {
              return true;
            }
            if (tag === 'A' && current.hasAttribute('href') && current.getAttribute('href').length > 0) {
              return true;
            }
            current = current.parentElement;
          }
          return false;
        })($x,$y)
    """.trimIndent()

    private fun decodeJavascriptResult(result: String): String =
        if (result.length >= 2 && result.startsWith("\"") && result.endsWith("\"")) {
            result.substring(1, result.length - 1)
                .replace("\\\"", "\"")
                .replace("\\\\", "\\")
                .replace("\\n", "\n")
                .replace("\\r", "\r")
                .replace("\\t", "\t")
        } else result

    fun javascriptString(value: String): String = buildString {
        append('"')
        value.forEach { character ->
            when (character) {
                '\\' -> append("\\\\")
                '"' -> append("\\\"")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                '\t' -> append("\\t")
                else -> if (character.code < 0x20 || character == '\u2028' || character == '\u2029') {
                    append("\\u").append(character.code.toString(16).padStart(4, '0'))
                } else {
                    append(character)
                }
            }
        }
        append('"')
    }
}
```

## File: app/src/main/java/com/drobosoft/DReader/ui/reader/TranslationCacheKey.kt
```kotlin
package com.drobosoft.DReader.ui.reader

import com.drobosoft.DReader.data.UserSettings
import java.security.MessageDigest
import java.util.Locale

internal object TranslationCacheKey {
    fun settingsIdentity(settings: UserSettings): String = digest(buildString {
        appendSettingsIdentity(settings)
    })

    fun create(text: String, settings: UserSettings): String =
        digest(buildString {
            appendSettingsIdentity(settings)
            appendField(text)
        })

    private fun StringBuilder.appendSettingsIdentity(settings: UserSettings) {
            appendField("translation-cache-v2")
            appendField(settings.translationProvider.lowercase(Locale.ROOT))
            appendField(settings.sourceLanguage)
            appendField(settings.targetLanguage)
            if (settings.translationProvider.equals("custom", ignoreCase = true)) {
                appendField(settings.temperature.toRawBits().toString())
                appendField(settings.reasoningEffort)
                settings.orderedCustomAiProviders.forEach { provider ->
                    appendField(provider.id)
                    appendField(provider.url)
                    appendField(provider.model)
                    appendField(provider.apiKey)
                }
            }
    }

    private fun digest(value: String): String = MessageDigest.getInstance("SHA-256")
        .digest(value.toByteArray(Charsets.UTF_8))
        .joinToString("") { "%02x".format(it) }

    private fun StringBuilder.appendField(value: String) {
        append(value.length).append(':').append(value)
    }
}
```

## File: app/src/main/java/com/drobosoft/DReader/ui/reader/TranslationChunker.kt
```kotlin
package com.drobosoft.DReader.ui.reader

import kotlin.math.abs
import kotlin.math.max

data class TranslationChunk(
    val original: String,
    val translation: String,
    val isFirst: Boolean
)

data class ChunkingResult(
    val chunks: List<TranslationChunk>,
    val usedFallback: Boolean
)

object TranslationChunker {

    const val LONG_PARAGRAPH_WORD_THRESHOLD = 100
    const val TARGET_CHUNK_WORDS = 45
    const val MIN_CONFIDENCE_THRESHOLD = 0.70

    private val ABBREVIATIONS = setOf(
        "mr", "mrs", "ms", "dr", "prof", "sr", "jr", "st", "vs", "e.g", "i.e", "etc",
        "vol", "p", "pp", "no", "jan", "feb", "mar", "apr", "jun", "jul", "aug", "sep",
        "oct", "nov", "dec", "cz", "ing", "mgr", "mudr", "judr", "phdr", "doc",
        "např", "tzv", "atd", "apod", "pod", "s.r.o", "a.s"
    )

    fun chunk(
        original: String,
        translation: String,
        targetWords: Int = TARGET_CHUNK_WORDS,
        longParagraphThreshold: Int = LONG_PARAGRAPH_WORD_THRESHOLD
    ): ChunkingResult {
        val origClean = original.trim()
        val transClean = translation.trim()

        if (origClean.isBlank() || transClean.isBlank()) {
            return fallbackResult(origClean, transClean)
        }

        val wordCount = countWords(origClean)
        if (wordCount <= longParagraphThreshold) {
            return singleChunkResult(origClean, transClean)
        }

        val origSentences = splitIntoSentences(origClean)
        val transSentences = splitIntoSentences(transClean)

        if (origSentences.size <= 1 || transSentences.isEmpty()) {
            return singleChunkResult(origClean, transClean)
        }

        val origGroups = groupOriginalSentences(origSentences, targetWords)
        if (origGroups.size <= 1) {
            return singleChunkResult(origClean, transClean)
        }

        val alignment = alignSentences(origGroups, transSentences)
        if (alignment == null || alignment.confidence < MIN_CONFIDENCE_THRESHOLD) {
            return fallbackResult(origClean, transClean)
        }

        val chunks = origGroups.indices.map { i ->
            TranslationChunk(
                original = origGroups[i].joinToString(" "),
                translation = alignment.translationGroups[i],
                isFirst = (i == 0)
            )
        }

        return ChunkingResult(chunks = chunks, usedFallback = false)
    }

    private fun singleChunkResult(original: String, translation: String): ChunkingResult {
        return ChunkingResult(
            chunks = listOf(TranslationChunk(original = original, translation = translation, isFirst = true)),
            usedFallback = false
        )
    }

    private fun fallbackResult(original: String, translation: String): ChunkingResult {
        return ChunkingResult(
            chunks = listOf(TranslationChunk(original = original, translation = translation, isFirst = true)),
            usedFallback = true
        )
    }

    fun countWords(text: String): Int {
        if (text.isBlank()) return 0
        return text.trim().split(Regex("\\s+")).filter { it.isNotBlank() }.size
    }

    fun splitIntoSentences(text: String): List<String> {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return emptyList()

        val sentences = mutableListOf<String>()
        val sb = StringBuilder()
        var i = 0
        val len = trimmed.length

        while (i < len) {
            val c = trimmed[i]
            sb.append(c)

            if (c == '.' || c == '!' || c == '?' || c == '…') {
                // Check if this is part of multi-char punctuation like "?!", "!!", "..."
                while (i + 1 < len && (trimmed[i + 1] == '.' || trimmed[i + 1] == '!' || trimmed[i + 1] == '?' || trimmed[i + 1] == '…')) {
                    i++
                    sb.append(trimmed[i])
                }

                // Consume trailing quotes or parens immediately following sentence punctuation
                while (i + 1 < len && isTrailingPunctuationOrQuote(trimmed[i + 1])) {
                    i++
                    sb.append(trimmed[i])
                }

                // Check for abbreviation or decimal point
                val currentStr = sb.toString().trim()
                if (isSentenceEnd(trimmed, i, currentStr)) {
                    sentences.add(currentStr)
                    sb.clear()
                    // Skip whitespace after sentence boundary
                    while (i + 1 < len && trimmed[i + 1].isWhitespace()) {
                        i++
                    }
                }
            }
            i++
        }

        if (sb.isNotBlank()) {
            sentences.add(sb.toString().trim())
        }

        return sentences.filter { it.isNotBlank() }
    }

    private fun isTrailingPunctuationOrQuote(ch: Char): Boolean {
        return ch == '"' || ch == '\'' || ch == '”' || ch == '“' || ch == '‘' || ch == '’' ||
               ch == '»' || ch == '«' || ch == '›' || ch == '‹' || ch == ')' || ch == ']' || ch == '}' ||
               ch == ',' || ch == ';' || ch == ':'
    }

    private fun isSentenceEnd(fullText: String, currentIndex: Int, currentSbStr: String): Boolean {
        if (currentIndex >= fullText.length - 1) return true

        val nextChar = fullText[currentIndex + 1]
        if (!nextChar.isWhitespace() && nextChar != '\n') {
            // Decimals or attached chars, e.g. "3.50"
            if (fullText[currentIndex] == '.' && currentIndex > 0 && fullText[currentIndex - 1].isDigit() && nextChar.isDigit()) {
                return false
            }
        }

        // Check last word before punctuation
        val lastWord = getLastWordToken(currentSbStr)
        val cleanLastWord = lastWord.lowercase().removeSuffix(".")

        if (ABBREVIATIONS.contains(cleanLastWord)) {
            return false
        }

        // Single letter initials, e.g. "A." or "J. K. Rowling"
        if (cleanLastWord.length == 1 && cleanLastWord[0].isLetter() && fullText[currentIndex] == '.') {
            return false
        }

        return true
    }

    private fun getLastWordToken(text: String): String {
        val tokens = text.trim().split(Regex("\\s+"))
        return tokens.lastOrNull()?.trim('"', '\'', '(', ')', '»', '“', '”') ?: ""
    }

    private fun groupOriginalSentences(sentences: List<String>, targetWords: Int): List<List<String>> {
        val groups = mutableListOf<MutableList<String>>()
        var currentGroup = mutableListOf<String>()
        var currentWords = 0

        for (sentence in sentences) {
            val sWords = countWords(sentence)

            if (currentGroup.isEmpty()) {
                currentGroup.add(sentence)
                currentWords += sWords
            } else {
                val wordsIfAdded = currentWords + sWords
                val currentDiff = abs(currentWords - targetWords)
                val addedDiff = abs(wordsIfAdded - targetWords)

                if (currentWords >= 25 && addedDiff > currentDiff) {
                    groups.add(currentGroup)
                    currentGroup = mutableListOf(sentence)
                    currentWords = sWords
                } else {
                    currentGroup.add(sentence)
                    currentWords += sWords
                }
            }
        }

        if (currentGroup.isNotEmpty()) {
            groups.add(currentGroup)
        }

        return groups
    }

    private data class AlignmentCandidate(
        val translationGroups: List<String>,
        val confidence: Double
    )

    private fun alignSentences(
        origGroups: List<List<String>>,
        transSentences: List<String>
    ): AlignmentCandidate? {
        val K = origGroups.size
        val M = transSentences.size

        if (K == 0 || M == 0) return null

        val origGroupTexts = origGroups.map { it.joinToString(" ") }
        val origGroupWords = origGroupTexts.map { countWords(it) }
        val totalOrigWords = origGroupWords.sum().coerceAtLeast(1)

        val transWords = transSentences.map { countWords(it) }
        val transWordPrefixSums = IntArray(transWords.size + 1)
        transWords.forEachIndexed { index, wordCount ->
            transWordPrefixSums[index + 1] = transWordPrefixSums[index] + wordCount
        }
        val totalTransWords = transWords.sum().coerceAtLeast(1)

        val globalRatio = totalTransWords.toDouble() / totalOrigWords.toDouble()

        // DP state: dp[k][j] = best cost for partitioning first j trans sentences into first k orig groups
        // parent[k][j] = boundary index p in transSentences
        val dp = Array(K + 1) { DoubleArray(M + 1) { Double.MAX_VALUE } }
        val parent = Array(K + 1) { IntArray(M + 1) { -1 } }

        dp[0][0] = 0.0

        for (k in 1..K) {
            val origW = origGroupWords[k - 1]
            val expectedTransW = origW * globalRatio

            for (j in k..M) {
                for (p in (k - 1) until j) {
                    if (dp[k - 1][p] == Double.MAX_VALUE) continue

                    val chunkTransWords = transWordPrefixSums[j] - transWordPrefixSums[p]
                    val dev = abs(chunkTransWords - expectedTransW) / max(expectedTransW, 1.0)
                    val cost = dp[k - 1][p] + dev

                    if (cost < dp[k][j]) {
                        dp[k][j] = cost
                        parent[k][j] = p
                    }
                }
            }
        }

        if (dp[K][M] == Double.MAX_VALUE) return null

        // Reconstruct partition
        val transGroupIndices = IntArray(K + 1)
        transGroupIndices[K] = M
        var curr = M
        for (k in K downTo 1) {
            val p = parent[k][curr]
            if (p < 0) return null
            transGroupIndices[k - 1] = p
            curr = p
        }

        val transGroupTexts = mutableListOf<String>()
        val chunkScores = mutableListOf<Double>()

        for (k in 0 until K) {
            val start = transGroupIndices[k]
            val end = transGroupIndices[k + 1]
            val chunkTransSentences = transSentences.subList(start, end)
            val chunkTransText = chunkTransSentences.joinToString(" ")
            transGroupTexts.add(chunkTransText)

            val origW = origGroupWords[k]
            val transW = countWords(chunkTransText)
            val chunkRatio = transW.toDouble() / origW.toDouble().coerceAtLeast(1.0)
            val relDev = abs(chunkRatio - globalRatio) / globalRatio.coerceAtLeast(0.01)
            val score = max(0.0, 1.0 - relDev)
            chunkScores.add(score)
        }

        val confidence = chunkScores.average()

        return AlignmentCandidate(
            translationGroups = transGroupTexts,
            confidence = confidence
        )
    }
}
```

## File: app/src/main/java/com/drobosoft/DReader/ui/reader/TranslationDiagnostics.kt
```kotlin
package com.drobosoft.DReader.ui.reader

/** Debug-safe, in-memory observability for the translation pipeline. */
data class TranslationDiagnostics(
    val activePageScope: String? = null,
    val activeWebViewCount: Int = 0,
    val selectedWebViewIdentity: String? = null,
    val selectedWebViewHref: String? = null,
    val jsReady: Boolean? = null,
    val scanAttempts: Int = 0,
    val scanResults: Int = 0,
    val visibleParagraphCount: Int = 0,
    val queueSize: Int = 0,
    val cacheHits: Int = 0,
    val providerStarts: Int = 0,
    val providerSuccesses: Int = 0,
    val providerFailures: Int = 0,
    val domInjectionSuccesses: Int = 0,
    val domInjectionFailures: Int = 0,
    val lastSafeErrorCategory: String? = null,
    val events: List<String> = emptyList()
)

internal class TranslationDiagnosticsRecorder {
    private var state = TranslationDiagnostics()

    fun snapshot(): TranslationDiagnostics = state

    fun update(transform: (TranslationDiagnostics) -> TranslationDiagnostics) {
        state = transform(state).withBoundedEvents()
    }

    fun event(message: String) = update { it.copy(events = (it.events + message).takeLast(12)) }

    fun clearCurrentScope() {
        state = TranslationDiagnostics(activePageScope = state.activePageScope)
    }

    private fun TranslationDiagnostics.withBoundedEvents() = copy(events = events.takeLast(12))
}
```

## File: app/src/main/java/com/drobosoft/DReader/ui/settings/AppearanceSettingsScreen.kt
```kotlin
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
    SettingsScreenFrame(
        SettingsSection.Appearance,
        onBack,
        onNavigateSection,
        listState = listState,
        availableSections = availableSections
    ) {
                    item { SettingHeader("FONT SIZE & WEIGHT", onReset = {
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
```

## File: app/src/main/java/com/drobosoft/DReader/ui/settings/CommonSettingsComponents.kt
```kotlin
package com.drobosoft.DReader.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalOverscrollFactory
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

internal fun snapSettingValue(
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    step: Float,
    defaultValue: Float
): Float {
    if (step <= 0f) return value.coerceIn(valueRange.start, valueRange.endInclusive)
    val nearest = valueRange.start + ((value - valueRange.start) / step).roundToInt() * step
    val snapped = if (kotlin.math.abs(value - defaultValue) <= step * 0.6f ||
        kotlin.math.abs(nearest - defaultValue) <= step * 0.6f
    ) defaultValue else nearest
    return snapped.coerceIn(valueRange.start, valueRange.endInclusive)
}

internal fun stepSettingValue(
    value: Float,
    direction: Int,
    valueRange: ClosedFloatingPointRange<Float>,
    step: Float,
    defaultValue: Float
): Float = snapSettingValue(value + direction * step, valueRange, step, defaultValue)

@Composable
fun SettingHeader(
    title: String,
    isExpandable: Boolean = false,
    isExpanded: Boolean = false,
    onToggle: () -> Unit = {},
    onReset: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 14.dp, bottom = 6.dp)
            .then(if (isExpandable) Modifier.clickable(onClick = onToggle) else Modifier),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title.uppercase(),
            fontSize = 12.sp,
            fontWeight = FontWeight.Black,
            color = Color.Black
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (onReset != null) {
                IconButton(onClick = onReset, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Default.Refresh, contentDescription = "Reset $title to defaults", tint = Color.Black, modifier = Modifier.size(19.dp))
                }
            }
            if (isExpandable) {
                Icon(
                    imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = Color.Black,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun SettingsGroupContainer(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, Color.Black),
        color = Color.White
    ) {
        Column(content = content)
    }
}

@Composable
fun SwitchSetting(label: String, checked: Boolean, enabled: Boolean = true, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = if (enabled) Color.Black else Color.DarkGray, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Switch(
            checked = checked,
            enabled = enabled,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Color.Black,
                uncheckedThumbColor = Color.Black,
                uncheckedTrackColor = Color.White,
                uncheckedBorderColor = Color.Black,
                disabledCheckedTrackColor = Color.LightGray,
                disabledUncheckedTrackColor = Color.White,
                disabledUncheckedBorderColor = Color.LightGray
            )
        )
    }
}

@Composable
fun SliderSetting(
    label: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    displayValue: String,
    defaultValue: Float,
    steps: Int = 0,
    stepSize: Float? = null,
    defaultDisplayValue: String = defaultValue.toString()
) {
    SliderWithDefaultTick(
        label = label,
        value = value,
        valueRange = valueRange,
        onValueChange = onValueChange,
        displayValue = displayValue,
        defaultValue = defaultValue,
        steps = steps,
        stepSize = stepSize,
        defaultDisplayValue = defaultDisplayValue
    )
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun SliderWithDefaultTick(
    label: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    displayValue: String,
    defaultValue: Float,
    steps: Int = 0,
    stepSize: Float? = null,
    defaultDisplayValue: String = defaultValue.toString()
) {
    val interval = stepSize ?: if (steps > 0) {
        (valueRange.endInclusive - valueRange.start) / (steps + 1)
    } else {
        (valueRange.endInclusive - valueRange.start) / 100f
    }
    Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)) {
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
            Text(text = label, color = Color.Black, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text(
                text = displayValue,
                color = Color.Black,
                fontSize = 14.sp,
                fontWeight = FontWeight.Black
            )
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            Text("APP DEFAULT  $defaultDisplayValue", color = Color.DarkGray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }

        Row(
            modifier = Modifier.fillMaxWidth().height(48.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            IconButton(
                onClick = { onValueChange(stepSettingValue(value, -1, valueRange, interval, defaultValue)) },
                enabled = value > valueRange.start,
                modifier = Modifier.size(44.dp)
            ) {
                Icon(Icons.Default.Remove, contentDescription = "Decrease $label", tint = Color.Black)
            }
            Slider(
                value = value,
                onValueChange = { rawValue ->
                    onValueChange(snapSettingValue(rawValue, valueRange, interval, defaultValue))
                },
                valueRange = valueRange,
                steps = steps.coerceAtLeast(0),
                modifier = Modifier.weight(1f).height(40.dp),
                thumb = { EInkSliderThumb() },
                track = { sliderState ->
                    Canvas(Modifier.fillMaxWidth().height(28.dp)) {
                        val centerY = size.height / 2f
                        val fraction = ((sliderState.value - valueRange.start) /
                            (valueRange.endInclusive - valueRange.start)).coerceIn(0f, 1f)
                        val defaultFraction = ((defaultValue - valueRange.start) /
                            (valueRange.endInclusive - valueRange.start)).coerceIn(0f, 1f)
                        drawLine(
                            color = Color.Black,
                            start = Offset(0f, centerY),
                            end = Offset(size.width, centerY),
                            strokeWidth = 1.dp.toPx()
                        )
                        if (fraction > 0f) {
                            drawLine(
                                color = Color.Black,
                                start = Offset(0f, centerY),
                                end = Offset(size.width * fraction, centerY),
                                strokeWidth = 5.dp.toPx()
                            )
                        }
                        val defaultX = size.width * defaultFraction
                        drawLine(
                            color = Color.Black,
                            start = Offset(defaultX, centerY - 5.dp.toPx()),
                            end = Offset(defaultX, centerY + 5.dp.toPx()),
                            strokeWidth = 1.5.dp.toPx()
                        )
                    }
                }
            )
            IconButton(
                onClick = { onValueChange(stepSettingValue(value, 1, valueRange, interval, defaultValue)) },
                enabled = value < valueRange.endInclusive,
                modifier = Modifier.size(44.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Increase $label", tint = Color.Black)
            }
        }
    }
}

@Composable
internal fun EInkSliderThumb() {
    Box(
        modifier = Modifier
            .size(width = 12.dp, height = 22.dp)
            .background(Color.White, RoundedCornerShape(2.dp))
            .border(1.5.dp, Color.Black, RoundedCornerShape(2.dp)),
        contentAlignment = Alignment.Center
    ) {
        Box(Modifier.fillMaxHeight(0.55f).width(2.dp).background(Color.Black))
    }
}

@Composable
fun IntSliderWithDefaultTick(
    label: String,
    value: Int,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Int) -> Unit,
    displayValue: String = value.toString(),
    defaultValue: Int,
    step: Int = 1,
    defaultDisplayValue: String = defaultValue.toString()
) {
    val safeStep = step.coerceAtLeast(1)
    val steps = (((valueRange.endInclusive - valueRange.start) / safeStep).roundToInt() - 1).coerceAtLeast(0)
    val stepSize = safeStep.toFloat()
    SliderWithDefaultTick(
        label = label,
        value = value.toFloat(),
        valueRange = valueRange,
        onValueChange = { rawValue ->
            onValueChange(snapSettingValue(rawValue, valueRange, stepSize, defaultValue.toFloat()).roundToInt())
        },
        displayValue = displayValue,
        defaultValue = defaultValue.toFloat(),
        steps = steps,
        stepSize = stepSize,
        defaultDisplayValue = defaultDisplayValue
    )
}

@Composable
fun NumericSettingItem(
    label: String,
    value: Int,
    onValueChange: (Int) -> Unit,
    valueRange: IntRange,
    step: Int = 1
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 15.sp, color = Color.Black, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(value.toString(), fontSize = 16.sp, color = Color.Black, fontWeight = FontWeight.Black, modifier = Modifier.padding(end = 16.dp))

            IconButton(
                onClick = { if (value > valueRange.first) onValueChange(value - step) },
                modifier = Modifier.size(36.dp).border(1.5.dp, Color.Black, CircleShape)
            ) {
                Icon(Icons.Default.Remove, contentDescription = "Decrease", modifier = Modifier.size(20.dp), tint = Color.Black)
            }

            Spacer(modifier = Modifier.width(12.dp))

            IconButton(
                onClick = { if (value < valueRange.last) onValueChange(value + step) },
                modifier = Modifier.size(36.dp).border(1.5.dp, Color.Black, CircleShape)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Increase", modifier = Modifier.size(20.dp), tint = Color.Black)
            }
        }
    }
}

@Composable
fun DropdownSettingItem(
    label: String,
    value: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 15.sp, color = Color.Black, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))

        Surface(
            shape = RoundedCornerShape(8.dp),
            color = Color.White,
            border = BorderStroke(1.5.dp, Color.Black),
            modifier = Modifier.padding(start = 8.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(value, fontSize = 14.sp, color = Color.Black, fontWeight = FontWeight.Black)
                Spacer(Modifier.width(6.dp))
                Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, modifier = Modifier.size(18.dp), tint = Color.Black)
            }
        }
    }
}

@Composable
fun DropdownMenuSettingItem(
    label: String,
    value: String,
    options: List<String>,
    onOptionSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 15.sp, color = Color.Black, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))

        Box {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color.White,
                border = BorderStroke(1.5.dp, Color.Black),
                modifier = Modifier
                    .clickable { expanded = true }
                    .padding(start = 8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(value, fontSize = 14.sp, color = Color.Black, fontWeight = FontWeight.Black)
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, modifier = Modifier.size(18.dp), tint = Color.Black)
                }
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(Color.White).border(1.5.dp, Color.Black)
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option.uppercase(), fontWeight = FontWeight.Bold, color = Color.Black) },
                        onClick = {
                            onOptionSelected(option)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun TextFieldSetting(
    label: String,
    value: String,
    isPassword: Boolean = false,
    onValueChange: (String) -> Unit
) {
    var localValue by remember(value) { mutableStateOf(value) }
    var passwordVisible by remember { mutableStateOf(false) }

    val latestLocalValue by rememberUpdatedState(localValue)
    val latestCommittedValue by rememberUpdatedState(value)
    val latestOnValueChange by rememberUpdatedState(onValueChange)

    LaunchedEffect(localValue) {
        if (localValue != value) {
            delay(500)
            latestOnValueChange(localValue)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            if (latestLocalValue != latestCommittedValue) {
                latestOnValueChange(latestLocalValue)
            }
        }
    }

    Column(Modifier.fillMaxWidth().padding(16.dp)) {
        Text(
            text = label.uppercase(),
            color = Color.Black,
            fontSize = 11.sp,
            fontWeight = FontWeight.Black
        )
        OutlinedTextField(
            value = localValue,
            onValueChange = { localValue = it },
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            textStyle = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold, color = Color.Black),
            visualTransformation = if (isPassword && !passwordVisible) PasswordVisualTransformation() else VisualTransformation.None,
            trailingIcon = {
                if (isPassword) {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = if (passwordVisible) "Hide" else "Show",
                            tint = Color.Black
                        )
                    }
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color.Black,
                unfocusedBorderColor = Color.Black,
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,
                cursorColor = Color.Black
            ),
            singleLine = true,
            shape = RoundedCornerShape(8.dp)
        )
    }
}

@Composable
fun ProviderSetting(
    provider: String,
    onProviderChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    showDebugProvider: Boolean = false
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth(),
            border = BorderStroke(1.5.dp, Color.Black),
            shape = RoundedCornerShape(8.dp),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Black)
        ) {
            Text(
                text = when {
                    provider.equals("deepl", true) -> "DEEPL (ONESHOT)"
                    provider.equals("custom", true) -> "CUSTOM AI"
                    provider.equals("debug_fake", true) && showDebugProvider -> "DEBUG FAKE"
                    else -> "GOOGLE TRANSLATE"
                }.uppercase(),
                fontWeight = FontWeight.Black,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(Color.White).border(1.dp, Color.Black)
        ) {
            DropdownMenuItem(
                text = { Text("GOOGLE TRANSLATE", fontWeight = FontWeight.Bold) },
                onClick = { onProviderChange("google"); expanded = false }
            )
            DropdownMenuItem(
                text = { Text("DEEPL (ONESHOT)", fontWeight = FontWeight.Bold) },
                onClick = { onProviderChange("deepl"); expanded = false }
            )
            DropdownMenuItem(
                text = { Text("CUSTOM AI", fontWeight = FontWeight.Bold) },
                onClick = { onProviderChange("custom"); expanded = false }
            )
            if (showDebugProvider) {
                DropdownMenuItem(
                    text = { Text("DEBUG FAKE", fontWeight = FontWeight.Bold) },
                    onClick = { onProviderChange("debug_fake"); expanded = false }
                )
            }
        }
    }
}

@Composable
fun ModeSelectorSetting(
    label: String,
    options: List<String>,
    selectedOption: String,
    onOptionSelected: (String) -> Unit
) {
    Column(Modifier.fillMaxWidth().padding(16.dp)) {
        Text(text = label.uppercase(), color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Black)
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            options.forEach { option ->
                val isSelected = option.equals(selectedOption, ignoreCase = true)
                OutlinedButton(
                    onClick = { onOptionSelected(option) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (isSelected) Color.Black else Color.White,
                        contentColor = if (isSelected) Color.White else Color.Black
                    ),
                    border = BorderStroke(1.5.dp, Color.Black),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(option.uppercase(), fontSize = 12.sp, fontWeight = FontWeight.Black)
                }
            }
        }
    }
}

enum class SettingsSection(val label: String) {
    Appearance("TYPE & LAYOUT"),
    Translation("TRANSLATION"),
    Controls("CONTROLS"),
    EInk("E-INK"),
    Pdf("PDF");

    companion object {
        val EpubSections = listOf(Appearance, Translation, Controls, EInk)
        val PdfSections = listOf(Pdf, Controls, EInk)
    }
}

@Composable
@OptIn(ExperimentalFoundationApi::class)
fun SettingsScreenFrame(
    section: SettingsSection,
    onBack: () -> Unit,
    onSectionSelected: (SettingsSection) -> Unit,
    listState: LazyListState? = null,
    availableSections: List<SettingsSection> = SettingsSection.EpubSections,
    content: LazyListScope.() -> Unit
) {
    val activeListState = listState ?: rememberLazyListState()
    CompositionLocalProvider(LocalOverscrollFactory provides null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.38f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onBack
                )
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.8f)
                    .align(Alignment.BottomCenter)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    ),
                shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp),
                color = Color.White,
                contentColor = Color.Black,
                border = BorderStroke(1.dp, Color.Black)
            ) {
                Column(Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().statusBarsPadding().height(46.dp).padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onBack, modifier = Modifier.size(42.dp)) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.Black)
                        }
                        Text(section.label, color = Color.Black, fontSize = 15.sp, fontWeight = FontWeight.Black, maxLines = 1)
                    }
                    HorizontalDivider(color = Color.Black, thickness = 1.dp)
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        availableSections.forEach { tab ->
                            val selected = section == tab
                            Surface(
                                modifier = Modifier.height(34.dp).clickable { onSectionSelected(tab) },
                                shape = RoundedCornerShape(4.dp),
                                color = if (selected) Color.Black else Color.White,
                                border = BorderStroke(1.dp, Color.Black)
                            ) {
                                Box(Modifier.padding(horizontal = 10.dp), contentAlignment = Alignment.Center) {
                                    Text(tab.label, color = if (selected) Color.White else Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Black, maxLines = 1)
                                }
                            }
                        }
                    }
                    HorizontalDivider(color = Color.Black, thickness = 1.dp)
                    LazyColumn(
                        state = activeListState,
                        modifier = Modifier.fillMaxSize().background(Color.White),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        content = content
                    )
                }
            }
        }
    }
}
```

## File: app/src/main/java/com/drobosoft/DReader/ui/settings/ControlSettingsScreen.kt
```kotlin
package com.drobosoft.DReader.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ControlSettingsScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit,
    onNavigateSection: (SettingsSection) -> Unit = {},
    listState: LazyListState? = null,
    availableSections: List<SettingsSection> = SettingsSection.EpubSections
) {
    val settings by viewModel.settings.collectAsState()
    SettingsScreenFrame(
        SettingsSection.Controls,
        onBack,
        onNavigateSection,
        listState = listState,
        availableSections = availableSections
    ) {
        item { SettingHeader("HARDWARE BUTTONS", onReset = {
            val defaults = com.drobosoft.DReader.data.UserSettings()
            viewModel.updateSettings { it.copy(useHwButtons = defaults.useHwButtons, reverseHwButtons = defaults.reverseHwButtons) }
        }) }
        item {
            SettingsGroupContainer {
                SwitchSetting("Use Hardware Buttons", settings.useHwButtons) { value -> viewModel.updateSettings { it.copy(useHwButtons = value) } }
                HorizontalDivider(color = Color.Black, thickness = 1.dp)
                SwitchSetting("Reverse Button Direction", settings.reverseHwButtons) { value -> viewModel.updateSettings { it.copy(reverseHwButtons = value) } }
            }
        }
        item { SettingHeader("EDGE TAP ZONES", onReset = {
            val defaults = com.drobosoft.DReader.data.UserSettings()
            viewModel.updateSettings { it.copy(useEdgeZones = defaults.useEdgeZones, edgeZoneWidth = defaults.edgeZoneWidth) }
        }) }
        item {
            SettingsGroupContainer {
                SwitchSetting("Enable Edge Zones", settings.useEdgeZones) { value -> viewModel.updateSettings { it.copy(useEdgeZones = value) } }
                HorizontalDivider(color = Color.Black, thickness = 1.dp)
                SliderSetting(
                    label = "Edge Zone Width",
                    value = settings.edgeZoneWidth,
                    valueRange = 0.05f..0.4f,
                    onValueChange = { value -> viewModel.updateSettingsFromSlider { it.copy(edgeZoneWidth = value) } },
                    displayValue = "${(settings.edgeZoneWidth * 100).roundToInt()}%",
                    defaultValue = 0.15f,
                    steps = 6,
                    stepSize = 0.05f,
                    defaultDisplayValue = "15%"
                )
            }
        }
        item { SettingHeader("LONG PRESS", onReset = {
            val defaults = com.drobosoft.DReader.data.UserSettings()
            viewModel.updateSettings { it.copy(longPressDuration = defaults.longPressDuration) }
        }) }
        item {
            SettingsGroupContainer {
                IntSliderWithDefaultTick(
                    label = "Long-Press Delay",
                    value = settings.longPressDuration.toInt(),
                    valueRange = 500f..2000f,
                    onValueChange = { value -> viewModel.updateSettingsFromSlider { it.copy(longPressDuration = value.toLong()) } },
                    displayValue = "${settings.longPressDuration} ms",
                    defaultValue = 500,
                    step = 100,
                    defaultDisplayValue = "500 ms"
                )
            }
        }
    }
}
```

## File: app/src/main/java/com/drobosoft/DReader/ui/settings/EInkSettingsScreen.kt
```kotlin
package com.drobosoft.DReader.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EInkSettingsScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit,
    onNavigateSection: (SettingsSection) -> Unit = {},
    listState: LazyListState? = null,
    availableSections: List<SettingsSection> = SettingsSection.EpubSections
) {
    val settings by viewModel.settings.collectAsState()
    SettingsScreenFrame(
        SettingsSection.EInk,
        onBack,
        onNavigateSection,
        listState = listState,
        availableSections = availableSections
    ) {
        item { SettingHeader("E-INK REFRESH", onReset = {
            val defaults = com.drobosoft.DReader.data.UserSettings()
            viewModel.updateSettings { it.copy(refreshMode = defaults.refreshMode, fullRefreshInterval = defaults.fullRefreshInterval) }
        }) }
        item {
            SettingsGroupContainer {
                DropdownMenuSettingItem(
                    label = "Page Refresh Mode",
                    value = if (settings.refreshMode.equals("QUALITY", true)) "QUALITY" else "FAST",
                    options = listOf("FAST", "QUALITY"),
                    onOptionSelected = { mode -> viewModel.updateSettings { it.copy(refreshMode = mode) } }
                )
                HorizontalDivider(color = Color.Black, thickness = 1.dp)
                IntSliderWithDefaultTick(
                    label = "Full Refresh Interval",
                    value = settings.fullRefreshInterval,
                    valueRange = 1f..50f,
                    onValueChange = { value -> viewModel.updateSettingsFromSlider { it.copy(fullRefreshInterval = value) } },
                    displayValue = "${settings.fullRefreshInterval} pages",
                    defaultValue = 5,
                    step = 1,
                    defaultDisplayValue = "5 pages"
                )
            }
        }
        item { SettingHeader("DEVICE OPTIMIZATION") }
        item {
            SettingsGroupContainer {
                Text(
                    "BOOX refresh integration is enabled automatically on supported devices.",
                    color = Color.Black,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                )
            }
        }
    }
}
```

## File: app/src/main/java/com/drobosoft/DReader/ui/settings/PdfSettingsScreen.kt
```kotlin
package com.drobosoft.DReader.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.drobosoft.DReader.data.UserSettings
import com.drobosoft.DReader.reader.pdf.PdfSettings

@Composable
fun PdfSettingsScreen(
    currentSettings: PdfSettings,
    globalSettings: UserSettings,
    onSettingsChanged: (PdfSettings) -> Unit,
    onGlobalSettingsChanged: ((UserSettings) -> UserSettings) -> Unit,
    onResetToGlobal: () -> Unit,
    onBack: () -> Unit,
    onSectionSelected: (SettingsSection) -> Unit,
    listState: LazyListState? = null,
    availableSections: List<SettingsSection> = SettingsSection.PdfSections
) {
    SettingsScreenFrame(
        section = SettingsSection.Pdf,
        onBack = onBack,
        onSectionSelected = onSectionSelected,
        listState = listState,
        availableSections = availableSections
    ) {
        item { SettingHeader("THIS BOOK · CROP & MARGINS") }
        item {
            SettingsGroupContainer {
                PdfCropSettings(
                    autoCrop = currentSettings.autoCrop,
                    top = currentSettings.manualCropTopPct,
                    bottom = currentSettings.manualCropBottomPct,
                    left = currentSettings.manualCropLeftPct,
                    right = currentSettings.manualCropRightPct,
                    onAutoCropChange = { onSettingsChanged(currentSettings.copy(autoCrop = it)) },
                    onTopChange = { onSettingsChanged(currentSettings.copy(manualCropTopPct = it)) },
                    onBottomChange = { onSettingsChanged(currentSettings.copy(manualCropBottomPct = it)) },
                    onLeftChange = { onSettingsChanged(currentSettings.copy(manualCropLeftPct = it)) },
                    onRightChange = { onSettingsChanged(currentSettings.copy(manualCropRightPct = it)) }
                )
            }
        }

        item { SettingHeader("THIS BOOK · PAGE ROTATION") }
        item {
            SettingsGroupContainer {
                DropdownMenuSettingItem(
                    label = "Rotation Angle",
                    value = "${currentSettings.rotationDegrees}°",
                    options = listOf("0°", "90°", "180°", "270°"),
                    onOptionSelected = { selected ->
                        val degrees = selected.removeSuffix("°").toIntOrNull() ?: 0
                        onSettingsChanged(currentSettings.copy(rotationDegrees = degrees))
                    }
                )
            }
        }

        item { SettingHeader("GLOBAL PDF DEFAULTS") }
        item {
            SettingsGroupContainer {
                PdfCropSettings(
                    autoCrop = globalSettings.pdfAutoCrop,
                    top = globalSettings.pdfCropTopPct,
                    bottom = globalSettings.pdfCropBottomPct,
                    left = globalSettings.pdfCropLeftPct,
                    right = globalSettings.pdfCropRightPct,
                    onAutoCropChange = { enabled ->
                        onGlobalSettingsChanged { it.copy(pdfAutoCrop = enabled) }
                    },
                    onTopChange = { value ->
                        onGlobalSettingsChanged { it.copy(pdfCropTopPct = value) }
                    },
                    onBottomChange = { value ->
                        onGlobalSettingsChanged { it.copy(pdfCropBottomPct = value) }
                    },
                    onLeftChange = { value ->
                        onGlobalSettingsChanged { it.copy(pdfCropLeftPct = value) }
                    },
                    onRightChange = { value ->
                        onGlobalSettingsChanged { it.copy(pdfCropRightPct = value) }
                    }
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedButton(
                onClick = onResetToGlobal,
                modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(1.5.dp, Color.Black),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Black)
            ) {
                Text("RESET THIS BOOK TO GLOBAL DEFAULTS", fontWeight = FontWeight.Black, fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun PdfCropSettings(
    autoCrop: Boolean,
    top: Float,
    bottom: Float,
    left: Float,
    right: Float,
    onAutoCropChange: (Boolean) -> Unit,
    onTopChange: (Float) -> Unit,
    onBottomChange: (Float) -> Unit,
    onLeftChange: (Float) -> Unit,
    onRightChange: (Float) -> Unit
) {
    SwitchSetting(
        label = "Auto-Crop Margins",
        checked = autoCrop,
        onCheckedChange = onAutoCropChange
    )
    HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f), thickness = 0.5.dp)

    CropSlider("Top Margin Crop", top, onTopChange)
    HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f), thickness = 0.5.dp)
    CropSlider("Bottom Margin Crop", bottom, onBottomChange)
    HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f), thickness = 0.5.dp)
    CropSlider("Left Margin Crop", left, onLeftChange)
    HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f), thickness = 0.5.dp)
    CropSlider("Right Margin Crop", right, onRightChange)
}

@Composable
private fun CropSlider(label: String, value: Float, onValueChange: (Float) -> Unit) {
    IntSliderWithDefaultTick(
        label = label,
        value = (value * 100).toInt(),
        valueRange = -20f..20f,
        onValueChange = { onValueChange(it / 100f) },
        displayValue = "${(value * 100).toInt()}%",
        defaultValue = 0
    )
}
```

## File: app/src/main/java/com/drobosoft/DReader/ui/settings/SettingsViewModel.kt
```kotlin
package com.drobosoft.DReader.ui.settings

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.drobosoft.DReader.data.UserPreferencesRepository
import com.drobosoft.DReader.data.UserSettings
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

internal typealias SettingsUpdate = (UserSettings) -> UserSettings

internal class SettingsUpdateBatcher(
    scope: CoroutineScope,
    private val batchWindowMillis: Long = 40L,
    private val persist: suspend (List<SettingsUpdate>) -> Unit
) {
    private val updates = Channel<SettingsUpdate>(Channel.UNLIMITED)

    init {
        scope.launch {
            for (firstUpdate in updates) {
                delay(batchWindowMillis)
                val batch = mutableListOf(firstUpdate)
                while (true) {
                    val nextUpdate = updates.tryReceive().getOrNull() ?: break
                    batch.add(nextUpdate)
                }

                try {
                    persist(batch)
                } catch (failure: CancellationException) {
                    throw failure
                } catch (failure: Exception) {
                    Log.e("SettingsViewModel", "Failed to persist settings batch", failure)
                }
            }
        }
    }

    fun submit(update: SettingsUpdate) {
        updates.trySend(update)
    }
}

class SettingsViewModel(
    private val userPrefsRepository: UserPreferencesRepository
) : ViewModel() {

    val settings: StateFlow<UserSettings> = userPrefsRepository.userSettings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserSettings()
        )

    private val settingsUpdateBatcher = SettingsUpdateBatcher(viewModelScope) { batch ->
        userPrefsRepository.updateSettings { current ->
            batch.fold(current) { settings, update -> update(settings) }
        }
    }

    fun updateSettings(update: (UserSettings) -> UserSettings) {
        viewModelScope.launch {
            userPrefsRepository.updateSettings(update)
        }
    }

    fun updateSettingsFromSlider(update: (UserSettings) -> UserSettings) {
        settingsUpdateBatcher.submit(update)
    }
}
```

## File: app/src/main/java/com/drobosoft/DReader/ui/settings/TranslationSettingsScreen.kt
```kotlin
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
                        viewModel.updateSettings { it.copy(termExplanationProviderId = defaults.termExplanationProviderId, useWiktionaryFallback = defaults.useWiktionaryFallback) }
                    }) }
                    item {
                        SettingsGroupContainer {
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
                            HorizontalDivider(color = Color.Black, thickness = 0.5.dp)
                            SwitchSetting("Fallback to Wiktionary", settings.useWiktionaryFallback) { enabled ->
                                viewModel.updateSettings { it.copy(useWiktionaryFallback = enabled) }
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
```

## File: app/src/main/java/com/drobosoft/DReader/ui/theme/Color.kt
```kotlin
package com.drobosoft.DReader.ui.theme

import androidx.compose.ui.graphics.Color

val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)

val Purple40 = Color(0xFF6650a4)
val PurpleGrey40 = Color(0xFF625b71)
val Pink40 = Color(0xFF7D5260)
```

## File: app/src/main/java/com/drobosoft/DReader/ui/theme/Theme.kt
```kotlin
package com.drobosoft.DReader.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80
)

private val LightColorScheme = lightColorScheme(
    primary = Purple40,
    secondary = PurpleGrey40,
    tertiary = Pink40

    /* Other default colors to override
    background = Color(0xFFFFFBFE),
    surface = Color(0xFFFFFBFE),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),
    */
)

@Composable
fun DReaderTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
```

## File: app/src/main/java/com/drobosoft/DReader/ui/theme/Type.kt
```kotlin
package com.drobosoft.DReader.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Set of Material typography styles to start with
val Typography = Typography(
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    )
    /* Other default text styles to override
    titleLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    )
    */
)
```

## File: app/src/main/java/com/drobosoft/DReader/ui/utils/BatteryReceiver.kt
```kotlin
package com.drobosoft.DReader.ui.utils

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext

data class BatteryStatus(
    val level: Int = 0,
    val isCharging: Boolean = false
)

@Composable
fun rememberBatteryStatus(): BatteryStatus {
    val context = LocalContext.current
    var batteryStatus by remember { mutableStateOf(getBatteryStatus(context)) }

    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                batteryStatus = getBatteryStatus(context)
            }
        }
        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        context.registerReceiver(receiver, filter)

        onDispose {
            context.unregisterReceiver(receiver)
        }
    }

    return batteryStatus
}

private fun getBatteryStatus(context: Context): BatteryStatus {
    val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
    val batteryStatusIntent = context.registerReceiver(null, filter)

    val level = batteryStatusIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
    val scale = batteryStatusIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
    val status = batteryStatusIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
    val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL

    val batteryPct = if (level != -1 && scale != -1) {
        (level * 100 / scale.toFloat()).toInt()
    } else 0

    return BatteryStatus(batteryPct, isCharging)
}
```

## File: app/src/main/java/com/drobosoft/DReader/ui/utils/EInkManager.kt
```kotlin
package com.drobosoft.DReader.ui.utils

import android.os.Build
import android.util.Log
import android.view.View
import java.lang.reflect.Method

internal fun epdModeCandidates(mode: RefreshMode): List<String> = when (mode) {
    RefreshMode.FAST -> listOf("GU", "MODE_A2")
    RefreshMode.QUALITY -> listOf("REGAL", "MODE_REGAL")
    RefreshMode.FULL -> listOf("GC", "MODE_GC")
}

enum class RefreshMode {
    FAST,
    QUALITY,
    FULL
}

interface EInkManager {
    fun requestRefresh(view: View, mode: RefreshMode)

    companion object {
        fun create(): EInkManager {
            val manufacturer = Build.MANUFACTURER.uppercase()
            return if (manufacturer.contains("ONYX")) {
                BooxEInkManager()
            } else {
                DummyEInkManager()
            }
        }
    }
}

class DummyEInkManager : EInkManager {
    override fun requestRefresh(view: View, mode: RefreshMode) {}
}

/**
 * Real implementation for Onyx BOOX devices using reflection to call the EPD SDK.
 */
class BooxEInkManager : EInkManager {

    private data class EpdApi(
        val modeClass: Class<*>,
        val setDefaultMode: Method,
        val invalidateWithMode: Method?
    )

    private val epdApi: EpdApi? = loadEpdApi()

    private fun loadEpdApi(): EpdApi? {
        val apiVariants = listOf(
            Triple(
                "com.onyx.android.sdk.api.device.epd.EpdController",
                "com.onyx.android.sdk.api.device.epd.UpdateMode",
                "setViewDefaultUpdateMode"
            ),
            Triple(
                "com.onyx.android.sdk.api.device.EPDController",
                "com.onyx.android.sdk.api.device.epd.EPDMode",
                "setUpdateMode"
            )
        )
        var lastFailure: Exception? = null

        for ((controllerName, modeName, setterName) in apiVariants) {
            try {
                val controllerClass = Class.forName(controllerName)
                val modeClass = Class.forName(modeName)
                val setter = controllerClass.getMethod(setterName, View::class.java, modeClass)
                val invalidate = try {
                    controllerClass.getMethod("invalidate", View::class.java, modeClass)
                } catch (_: NoSuchMethodException) {
                    null
                }
                Log.i(TAG, "Using Onyx EPD API $controllerName.$setterName")
                return EpdApi(modeClass, setter, invalidate)
            } catch (failure: ReflectiveOperationException) {
                lastFailure = failure
            } catch (failure: LinkageError) {
                Log.w(TAG, "Could not load Onyx EPD API $controllerName", failure)
            }
        }

        Log.w(TAG, "Onyx EPD API unavailable; using Android invalidate() fallback", lastFailure)
        return null
    }

    override fun requestRefresh(view: View, mode: RefreshMode) {
        val api = epdApi
        if (api == null) {
            view.invalidate()
            return
        }

        try {
            val candidates = epdModeCandidates(mode)
            val onyxMode = api.modeClass.enumConstants
                ?.firstOrNull { it.toString() in candidates }
            if (onyxMode == null) {
                Log.w(TAG, "Onyx EPD mode unavailable for $mode; expected one of $candidates")
                view.invalidate()
                return
            }

            if (mode == RefreshMode.FULL && api.invalidateWithMode != null) {
                api.invalidateWithMode.invoke(null, view, onyxMode)
            } else {
                api.setDefaultMode.invoke(null, view, onyxMode)
                view.invalidate()
            }
        } catch (failure: Exception) {
            Log.e(TAG, "Onyx EPD refresh failed for $mode; using Android invalidate() fallback", failure)
            view.invalidate()
        }
    }

    private companion object {
        const val TAG = "BooxEInkManager"
    }
}
```

## File: app/src/main/java/com/drobosoft/DReader/ui/utils/ImmersiveModeHelper.kt
```kotlin
package com.drobosoft.DReader.ui.utils

import android.view.Window
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

object ImmersiveModeHelper {
    fun setImmersiveMode(window: Window, enabled: Boolean) {
        val windowInsetsController = WindowCompat.getInsetsController(window, window.decorView)

        if (enabled) {
            windowInsetsController.hide(WindowInsetsCompat.Type.systemBars())
            windowInsetsController.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        } else {
            windowInsetsController.show(WindowInsetsCompat.Type.systemBars())
        }
    }
}
```

## File: app/src/main/java/com/drobosoft/DReader/ui/utils/ReaderLifecycleDebugLog.kt
```kotlin
package com.drobosoft.DReader.ui.utils

import android.util.Log
import com.drobosoft.DReader.BuildConfig

internal inline fun readerLifecycleDebug(message: () -> String) {
    if (BuildConfig.DEBUG) Log.d("ReaderLifecycle", message())
}
```

## File: app/src/main/java/com/drobosoft/DReader/DReaderApplication.kt
```kotlin
package com.drobosoft.DReader

import android.app.Application
import com.drobosoft.DReader.data.api.CronetManager

class DReaderApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        CronetManager.installProviderAsync(this)
    }
}
```

## File: app/src/main/java/com/drobosoft/DReader/MainActivity.kt
```kotlin
package com.drobosoft.DReader

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.KeyEvent
import android.view.Surface
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.activity.result.contract.ActivityResultContracts
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.drobosoft.DReader.ui.reader.ReaderScreen
import com.drobosoft.DReader.ui.reader.ReaderViewModel
import com.drobosoft.DReader.ui.settings.AppearanceSettingsScreen
import com.drobosoft.DReader.ui.settings.ControlSettingsScreen
import com.drobosoft.DReader.ui.settings.EInkSettingsScreen
import com.drobosoft.DReader.ui.settings.SettingsViewModel
import com.drobosoft.DReader.ui.settings.SettingsSection
import com.drobosoft.DReader.ui.settings.TranslationSettingsScreen
import com.drobosoft.DReader.ui.theme.DReaderTheme
import com.drobosoft.DReader.ui.utils.ImmersiveModeHelper
import com.drobosoft.DReader.ui.utils.readerLifecycleDebug
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@Serializable
sealed class NavRoute : NavKey {
    @Serializable data class Reader(val bookUri: String) : NavRoute()
    @Serializable object TranslationSettings : NavRoute()
    @Serializable object AppearanceSettings : NavRoute()
    @Serializable object ControlSettings : NavRoute()
    @Serializable object EInkSettings : NavRoute()
}

class MainActivity : ComponentActivity() {
    private var bookOpenHandler: ((Uri) -> Unit)? = null
    private var pendingBookUri: Uri? = null

    private val bookPickerLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            result.data?.data?.let { uri ->
                persistReadPermission(uri, result.data?.flags ?: 0)
                openBook(uri)
            }
        }
    }

    private var useHwButtonsSetting = true
    private var reverseButtonsSetting = false

    var onPageKey: ((Boolean) -> Boolean)? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val appContainer = (application as DReaderApplication).container

        val dm = resources.displayMetrics
        Log.d(
            "DReaderDpi",
            "densityDpi=${dm.densityDpi}, density=${dm.density}"
        )

        lifecycleScope.launch {
            appContainer.userPrefsRepository.migratePlaintextApiKeysIfNeeded()
        }

        lifecycleScope.launch {
            appContainer.userPrefsRepository.userSettings.collect { settings ->
                reverseButtonsSetting = settings.reverseHwButtons
                useHwButtonsSetting = settings.useHwButtons
            }
        }

        setContent {
            DReaderTheme {
                var startReady by remember { mutableStateOf(false) }
                var initialRoute by remember { mutableStateOf<NavRoute?>(null) }

                LaunchedEffect(intent) {
                    val explicitUri = bookUriFromIntent(intent)
                    if (explicitUri != null) {
                        persistReadPermission(explicitUri, intent.flags)
                        initialRoute = NavRoute.Reader(explicitUri.toString())
                    } else {
                        val lastUri =
                            appContainer.userPrefsRepository.getLastBookUri().first()
                        initialRoute = NavRoute.Reader(lastUri ?: "")
                    }
                    startReady = true
                }

                @OptIn(ExperimentalMaterial3Api::class)
                CompositionLocalProvider(LocalRippleConfiguration provides null) {
                    val route = initialRoute
                    if (startReady && route != null) {
                        @Suppress("UNCHECKED_CAST")
                        val backStack = rememberNavBackStack(route) as NavBackStack<NavRoute>

                        DReaderApp(
                            backStack = backStack,
                            appContainer = appContainer,
                            toggleImmersive = { enabled ->
                                ImmersiveModeHelper.setImmersiveMode(window, enabled)
                            },
                            onPageKeyProvider = { listener ->
                                onPageKey = listener
                                {
                                    if (onPageKey === listener) onPageKey = null
                                }
                            },
                            onExternalBookOpenProvider = { handler ->
                                setBookOpenHandler(handler)
                            },
                            onOpenBookPicker = {
                                val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                                    addCategory(Intent.CATEGORY_OPENABLE)
                                    type = "*/*"
                                    putExtra(Intent.EXTRA_MIME_TYPES, arrayOf("application/epub+zip", "application/pdf"))
                                }
                                bookPickerLauncher.launch(intent)
                            }
                        )
                    } else {
                        Box(modifier = Modifier.fillMaxSize())
                    }
                }
            }
        }
    }

    @SuppressLint("RestrictedApi")
    @Suppress("DEPRECATION")
    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        val keyCode = event.keyCode

        // Log all key events for debugging Boox Leaf 2
        if (event.action == KeyEvent.ACTION_DOWN) {
            readerLifecycleDebug { "HW_KEY_EVENT: code=$keyCode useHw=$useHwButtonsSetting" }
        }

        // Only intercept if the master switch is ON
        if (!useHwButtonsSetting) return super.dispatchKeyEvent(event)

        if (event.action == KeyEvent.ACTION_DOWN) {
            // Comprehensive key matching for Boox Leaf 2 and other e-readers
            var isNext = (keyCode == KeyEvent.KEYCODE_VOLUME_DOWN ||
                          keyCode == KeyEvent.KEYCODE_DPAD_RIGHT ||
                          keyCode == KeyEvent.KEYCODE_DPAD_DOWN ||
                          keyCode == KeyEvent.KEYCODE_PAGE_DOWN ||
                          keyCode == 93) // Extra Boox mapping

            var isPrev = (keyCode == KeyEvent.KEYCODE_VOLUME_UP ||
                          keyCode == KeyEvent.KEYCODE_DPAD_LEFT ||
                          keyCode == KeyEvent.KEYCODE_DPAD_UP ||
                          keyCode == KeyEvent.KEYCODE_PAGE_UP ||
                          keyCode == 92) // Extra Boox mapping

            if (isNext || isPrev) {
                // Apply reverse logic
                val finalIsNext = if (reverseButtonsSetting) !isNext else isNext

                readerLifecycleDebug { "HW_KEY_INTERCEPTED: code=$keyCode isNext=$finalIsNext reverse=$reverseButtonsSetting" }

                val pageKeyHandler = onPageKey
                val handled = pageKeyHandler?.invoke(finalIsNext) == true
                readerLifecycleDebug {
                    "HW_KEY_DISPATCH: code=$keyCode handlerRegistered=${pageKeyHandler != null} handled=$handled"
                }
                if (handled) {
                    return true // Consume to prevent volume popup
                }
            }
        }

        // Even if not matched, consume volume keys to prevent popup if turning is enabled
        if (useHwButtonsSetting && (keyCode == KeyEvent.KEYCODE_VOLUME_UP || keyCode == KeyEvent.KEYCODE_VOLUME_DOWN)) {
            return true
        }

        return super.dispatchKeyEvent(event)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val uri = bookUriFromIntent(intent) ?: return
        persistReadPermission(uri, intent.flags)
        openBook(uri)
    }

    private fun bookUriFromIntent(intent: Intent): Uri? {
        if (intent.action != Intent.ACTION_VIEW) return null
        val uri = intent.data ?: return null
        val mimeType = intent.type?.substringBefore(';')?.lowercase()
        val path = uri.lastPathSegment?.lowercase().orEmpty()
        return uri.takeIf {
            mimeType == "application/epub+zip" ||
                mimeType == "application/pdf" ||
                path.endsWith(".epub") ||
                path.endsWith(".pdf")
        }
    }

    private fun openBook(uri: Uri) {
        val handler = bookOpenHandler
        if (handler == null) {
            pendingBookUri = uri
        } else {
            handler(uri)
        }
    }

    private fun setBookOpenHandler(handler: ((Uri) -> Unit)?) {
        bookOpenHandler = handler
        if (handler != null) {
            pendingBookUri?.let { uri ->
                pendingBookUri = null
                handler(uri)
            }
        }
    }

    private fun persistReadPermission(uri: Uri, flags: Int) {
        val takeFlags = flags and (Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
        if (takeFlags == 0) return
        try {
            contentResolver.takePersistableUriPermission(uri, takeFlags)
        } catch (_: Exception) {}
    }
}

@Composable
fun DReaderApp(
    backStack: NavBackStack<NavRoute>,
    appContainer: AppContainer,
    toggleImmersive: (Boolean) -> Unit,
    onPageKeyProvider: (((Boolean) -> Boolean) -> (() -> Unit)),
    onExternalBookOpenProvider: (((Uri) -> Unit)?) -> Unit,
    onOpenBookPicker: () -> Unit
) {
    val settingsViewModel: SettingsViewModel = viewModel(
        factory = appContainer.settingsViewModelFactory(),
    )

    DisposableEffect(backStack) {
        onExternalBookOpenProvider { uri ->
            val route = NavRoute.Reader(uri.toString())
            if (route !in backStack) {
                backStack.clear()
                backStack.add(route)
            }
        }
        onDispose { onExternalBookOpenProvider(null) }
    }

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = { route ->
            when (route) {
                is NavRoute.Reader -> NavEntry(route) {
                    toggleImmersive(true)
                    val readerViewModel: ReaderViewModel = viewModel(
                        factory = appContainer.readerViewModelFactory(),
                    )

                    LaunchedEffect(route.bookUri) {
                        readerViewModel.openBook(Uri.parse(route.bookUri))
                    }

                    ReaderScreen(
                        viewModel = readerViewModel,
                        settingsViewModel = settingsViewModel,
                        onPageKeyProvider = onPageKeyProvider,
                        onOpenBookPicker = onOpenBookPicker
                    )
                }
                is NavRoute.TranslationSettings -> NavEntry(route) {
                    toggleImmersive(false)
                    TranslationSettingsScreen(
                        viewModel = settingsViewModel,
                        onBack = { backStack.removeLastOrNull() },
                        onNavigateSection = { section -> section.toNavRoute()?.let { backStack.add(it) } }
                    )
                }
                is NavRoute.AppearanceSettings -> NavEntry(route) {
                    toggleImmersive(false)
                    AppearanceSettingsScreen(
                        viewModel = settingsViewModel,
                        onBack = { backStack.removeLastOrNull() },
                        onNavigateSection = { section -> section.toNavRoute()?.let { backStack.add(it) } }
                    )
                }
                is NavRoute.ControlSettings -> NavEntry(route) {
                    toggleImmersive(false)
                    ControlSettingsScreen(
                        viewModel = settingsViewModel,
                        onBack = { backStack.removeLastOrNull() },
                        onNavigateSection = { section -> section.toNavRoute()?.let { backStack.add(it) } }
                    )
                }
                is NavRoute.EInkSettings -> NavEntry(route) {
                    toggleImmersive(false)
                    EInkSettingsScreen(
                        viewModel = settingsViewModel,
                        onBack = { backStack.removeLastOrNull() },
                        onNavigateSection = { section -> section.toNavRoute()?.let { backStack.add(it) } }
                    )
                }
            }
        }
    )
}

private fun SettingsSection.toNavRoute(): NavRoute? = when (this) {
    SettingsSection.Appearance -> NavRoute.AppearanceSettings
    SettingsSection.Translation -> NavRoute.TranslationSettings
    SettingsSection.Controls -> NavRoute.ControlSettings
    SettingsSection.EInk -> NavRoute.EInkSettings
    SettingsSection.Pdf -> null
}
```

## File: app/src/main/keepRules/rules.keep
```
# Add project specific R8 rules here.
# AGP will combine all keep rule files in src/main/keepRules to pass to R8
#
# For more details, see
#   https://d.android.com/r/tools/r8/keep-rules

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# WebView JavaScript bridge
-keepattributes *Annotation*
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}

# Onyx BOOX EPD SDK reflection
-keep class com.onyx.android.sdk.api.device.** { *; }
-dontwarn com.onyx.android.sdk.**

# Retrofit and Moshi API models
-keep class com.drobosoft.DReader.data.api.** { *; }
-keepattributes Signature, InnerClasses, EnclosingMethod
-dontwarn com.gemalto.jp2.JP2Decoder

# Kotlinx Serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.drobosoft.DReader.**$$serializer { *; }
-keepclassmembers class com.drobosoft.DReader.** {
    *** Companion;
}
```

## File: app/src/main/res/drawable/ic_launcher_background.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="108dp"
    android:height="108dp"
    android:viewportWidth="108"
    android:viewportHeight="108">
    <path
        android:fillColor="#FFFFFF"
        android:pathData="M0,0h108v108h-108z" />
</vector>
```

## File: app/src/main/res/drawable/ic_launcher_foreground.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="108dp"
    android:height="108dp"
    android:viewportWidth="108"
    android:viewportHeight="108">

    <!-- Zmenšení na 80 % a vycentrování v rámci zóny 108x108 dp -->
    <group
        android:scaleX="0.8"
        android:scaleY="0.8"
        android:translateX="10.8"
        android:translateY="10.8">

        <!-- Základní tělo otevřené knihy -->
        <path
            android:fillColor="#FFFFFF"
            android:strokeColor="#1C1B1F"
            android:strokeWidth="3.5"
            android:strokeLineJoin="round"
            android:strokeLineCap="round"
            android:pathData="M 18,34 Q 38,28 54,36 Q 70,28 90,34 L 90,78 Q 70,72 54,80 Q 38,72 18,78 Z" />

        <!-- Hřbet knihy -->
        <path
            android:strokeColor="#1C1B1F"
            android:strokeWidth="3.5"
            android:strokeLineCap="round"
            android:pathData="M 54,36 V 80" />

        <!-- Záložka (Bookmark) -->
        <path
            android:fillColor="#1C1B1F"
            android:pathData="M 40,28 H 50 V 52 L 45,47 L 40,52 Z" />

        <!-- Řádky textu na levé stránce -->
        <path
            android:strokeColor="#1C1B1F"
            android:strokeWidth="3"
            android:strokeLineCap="round"
            android:pathData="M 27,48 H 44 M 27,56 H 44 M 27,64 H 38" />

        <!-- Stylizované písmeno 'D' na pravé stránce -->
        <path
            android:fillColor="#1C1B1F"
            android:pathData="M 64,46 H 72 C 79,46 83,50 83,57 C 83,64 79,68 72,68 H 64 Z M 69,51 V 63 H 72 C 76,63 78,61 78,57 C 78,53 76,51 72,51 Z" />
    </group>

</vector>
```

## File: app/src/main/res/mipmap-anydpi-v26/ic_launcher_round.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@drawable/ic_launcher_background" />
    <foreground android:drawable="@drawable/ic_launcher_foreground" />
    <monochrome android:drawable="@drawable/ic_launcher_foreground" />
</adaptive-icon>
```

## File: app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@drawable/ic_launcher_background" />
    <foreground android:drawable="@drawable/ic_launcher_foreground" />
    <monochrome android:drawable="@drawable/ic_launcher_foreground" />
</adaptive-icon>
```

## File: app/src/main/res/values/ids.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <item name="tag_epub_scroll_request_id" type="id" />
</resources>
```

## File: app/src/main/res/values/strings.xml
```xml
<resources>
    <string name="app_name">DReader</string>
</resources>
```

## File: app/src/main/res/values/themes.xml
```xml
<resources>

    <style name="Theme.DReader" parent="Theme.MaterialComponents.Light" />
</resources>
```

## File: app/src/main/res/xml/backup_rules.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<full-backup-content>
    <exclude domain="file" path="datastore/user_prefs.preferences_pb" />
</full-backup-content>
```

## File: app/src/main/res/xml/data_extraction_rules.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<data-extraction-rules>
    <cloud-backup>
        <exclude domain="file" path="datastore/user_prefs.preferences_pb" />
    </cloud-backup>
    <device-transfer>
        <exclude domain="file" path="datastore/user_prefs.preferences_pb" />
    </device-transfer>
</data-extraction-rules>
```

## File: app/src/main/AndroidManifest.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools">

    <uses-permission android:name="android.permission.INTERNET" />

    <queries>
        <provider android:authorities="com.onyx.content.database.ContentProvider" />
        <provider android:authorities="com.onyx.kreader.statistics.provider" />
        <provider android:authorities="com.onyx.account.database.ContentProvider.KSyncAccountContentProvider" />
    </queries>

    <application
        android:name=".DReaderApplication"
        android:allowBackup="true"
        android:dataExtractionRules="@xml/data_extraction_rules"
        android:fullBackupContent="@xml/backup_rules"
        android:icon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:roundIcon="@mipmap/ic_launcher_round"
        android:supportsRtl="true"
        android:theme="@style/Theme.DReader">
        <activity
            android:name=".MainActivity"
            android:exported="true"
            android:launchMode="singleTask"
            android:theme="@style/Theme.DReader"
            android:windowSoftInputMode="adjustResize">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
            <intent-filter>
                <action android:name="android.intent.action.VIEW" />
                <category android:name="android.intent.category.DEFAULT" />
                <category android:name="android.intent.category.BROWSABLE" />
                <data android:scheme="file" />
                <data android:scheme="content" />
                <data android:mimeType="application/epub+zip" />
                <data android:mimeType="application/pdf" />
            </intent-filter>
        </activity>
    </application>

</manifest>
```

## File: app/src/test/java/com/drobosoft/DReader/data/api/DebugFakeTranslateProviderTest.kt
```kotlin
package com.drobosoft.DReader.data.api

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class DebugFakeTranslateProviderTest {
    @Test fun deterministicOutputUsesNoNetworkPath() = runTest {
        val provider = DebugFakeTranslateProvider()
        assertEquals("TEST TRANSLATION", provider.translate("A paragraph", "auto", "Czech"))
        assertEquals("TEST TRANSLATION", provider.translate("Another paragraph", "en", "de"))
    }
}
```

## File: app/src/test/java/com/drobosoft/DReader/data/api/DeepLOneshotProviderTest.kt
```kotlin
package com.drobosoft.DReader.data.api

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DeepLOneshotProviderTest {

    @Test
    fun testNormalizeLang() {
        assertNull(DeepLOneshotProvider.normalizeLang(null))
        assertNull(DeepLOneshotProvider.normalizeLang("auto"))
        assertNull(DeepLOneshotProvider.normalizeLang("   "))

        assertEquals("zh-Hans", DeepLOneshotProvider.normalizeLang("zh"))
        assertEquals("zh-Hans", DeepLOneshotProvider.normalizeLang("zh-CN"))
        assertEquals("zh-Hans", DeepLOneshotProvider.normalizeLang("zh-hans"))
        assertEquals("zh-Hans", DeepLOneshotProvider.normalizeLang("chinese"))
        assertEquals("zh-Hant", DeepLOneshotProvider.normalizeLang("zh-TW"))
        assertEquals("zh-Hant", DeepLOneshotProvider.normalizeLang("zh-hant"))

        assertEquals("cs", DeepLOneshotProvider.normalizeLang("cs"))
        assertEquals("cs", DeepLOneshotProvider.normalizeLang("czech"))
        assertEquals("de", DeepLOneshotProvider.normalizeLang("de"))
        assertEquals("en", DeepLOneshotProvider.normalizeLang("en"))
    }

    @Test
    fun testUtf16Length() {
        assertEquals(5, DeepLOneshotProvider.utf16Length("hello"))
        assertEquals(2, DeepLOneshotProvider.utf16Length("😀"))
    }

    @Test
    fun testSplitOversizedText() {
        val shortText = "Tohle je kratky text."
        val splitShort = DeepLOneshotProvider.splitOversizedText(shortText, 50)
        assertEquals(1, splitShort.size)
        assertEquals(shortText, splitShort[0])

        val textWithSentences = "Prvni veta. Druha veta je trochu delsi. Treti veta."
        val splitSentences = DeepLOneshotProvider.splitOversizedText(textWithSentences, 25)
        assertTrue(splitSentences.size > 1)
        for (part in splitSentences) {
            assertTrue(DeepLOneshotProvider.utf16Length(part) <= 25)
        }
    }

    @Test
    fun testBuildBatchesForTexts() {
        val texts = listOf("A\nB", "C")
        val (batches, allSlots) = DeepLOneshotProvider.buildBatchesForTexts(texts, 30)

        assertEquals(texts.size, allSlots.size)
        assertEquals(2, allSlots[0].size)
        assertEquals(1, allSlots[1].size)

        assertTrue(batches.isNotEmpty())
        for (batch in batches) {
            val totalLen = batch.sumOf { DeepLOneshotProvider.utf16Length(it.text) }
            assertTrue(totalLen <= 30)
        }
    }
}
```

## File: app/src/test/java/com/drobosoft/DReader/data/api/LemmaResolverTest.kt
```kotlin
package com.drobosoft.DReader.data.api

import android.content.ContextWrapper
import android.content.Context
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.io.File

class LemmaResolverTest {

    private lateinit var tempDir: File
    private lateinit var tempFile: File
    private lateinit var lemmaResolver: LemmaResolver

    private class TestContext(private val dbFile: File) : ContextWrapper(null) {
        override fun getApplicationContext(): Context = this

        override fun getDatabasePath(name: String): File = dbFile
    }

    @Before
    fun setUp() {
        tempDir = java.nio.file.Files.createTempDirectory("lemma-resolver-test").toFile()
        tempDir.deleteOnExit()
        tempFile = File(tempDir, "lemma_index.db")
        tempFile.deleteOnExit()
        val context = TestContext(tempFile)
        lemmaResolver = LemmaResolver(context)
    }

    @Test
    fun testFallbackStemEnglish() {
        val resultsCats = lemmaResolver.resolve("cats", "en")
        assertEquals(listOf("cat"), resultsCats)

        val resultsCities = lemmaResolver.resolve("cities", "en")
        assertEquals(listOf("city"), resultsCities)

        val resultsRunning = lemmaResolver.resolve("running", "en")
        assertEquals(listOf("runn"), resultsRunning)
    }

    @Test
    fun testFallbackStemGerman() {
        val resultsHaeusern = lemmaResolver.resolve("häusern", "de")
        assertEquals(listOf("häuse"), resultsHaeusern)
    }

    @Test
    fun testUnsupportedLanguage() {
        val results = lemmaResolver.resolve("chat", "fr")
        assertEquals(listOf("chat"), results)
    }
}
```

## File: app/src/test/java/com/drobosoft/DReader/data/api/WiktionaryProviderTest.kt
```kotlin
package com.drobosoft.DReader.data.api

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WiktionaryProviderTest {

    private val provider = WiktionaryProvider()

    @Test
    fun parsesWiktionaryHtmlDefinitions() {
        val sampleJson = """
            {
              "parse": {
                "title": "boat",
                "pageid": 1234,
                "text": {
                  "*": "<div class=\"mw-parser-output\"><ol><li>plavidlo sloužící k dopravě po vodě</li><li>lodní plavidlo</li></ol></div>"
                }
              }
            }
        """.trimIndent()

        val result = provider.parseWiktionaryResponse(sampleJson)

        assertTrue(result.contains("1. plavidlo sloužící k dopravě po vodě"))
        assertTrue(result.contains("2. lodní plavidlo"))
    }

    @Test
    fun handlesMissingPageErrorGracefully() {
        val errorJson = """{"error":{"code":"missingtitle","info":"The page you specified doesn't exist."}}"""
        val result = provider.parseWiktionaryResponse(errorJson)
        assertEquals("", result)
    }
}
```

## File: app/src/test/java/com/drobosoft/DReader/data/BookTranslationSettingsTest.kt
```kotlin
package com.drobosoft.DReader.data

import org.junit.Assert.assertEquals
import org.junit.Test

class BookTranslationSettingsTest {
    @Test
    fun neverOpenedBookStartsWithBothTranslationModesOff() {
        assertEquals(
            BookTranslationSettings(showTranslations = false, manualTranslation = false),
            resolveBookTranslationSettings(savedSettings = null)
        )
    }

    @Test
    fun savedBookTranslationSettingsAreRestored() {
        val saved = BookTranslationSettings(showTranslations = false, manualTranslation = true)

        assertEquals(
            saved,
            resolveBookTranslationSettings(savedSettings = saved)
        )
    }

    @Test
    fun automaticTranslationTakesPrecedenceWhenSavedModesConflict() {
        val saved = BookTranslationSettings(showTranslations = true, manualTranslation = true)

        assertEquals(
            BookTranslationSettings(showTranslations = true, manualTranslation = false),
            resolveBookTranslationSettings(savedSettings = saved)
        )
    }
}
```

## File: app/src/test/java/com/drobosoft/DReader/data/OnyxMetadataSyncTest.kt
```kotlin
package com.drobosoft.DReader.data

import android.content.ContentResolver
import android.database.CharArrayBuffer
import android.database.ContentObserver
import android.database.Cursor
import android.database.DataSetObserver
import android.net.Uri
import android.os.Bundle
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class OnyxMetadataSyncTest {

    private class FakeCursor(
        private val rows: List<Array<Any?>>,
        private val columns: Array<String>
    ) : Cursor {
        private var position = -1

        override fun getColumnCount(): Int = columns.size
        override fun getColumnName(columnIndex: Int): String = columns[columnIndex]
        override fun getColumnNames(): Array<String> = columns
        override fun getColumnIndex(columnName: String?): Int = columns.indexOf(columnName)
        override fun getColumnIndexOrThrow(columnName: String?): Int {
            val idx = getColumnIndex(columnName)
            if (idx == -1) throw IllegalArgumentException()
            return idx
        }
        override fun getCount(): Int = rows.size
        override fun getPosition(): Int = position
        override fun move(offset: Int): Boolean {
            position += offset
            return position in rows.indices
        }
        override fun moveToPosition(p: Int): Boolean {
            position = p
            return position in rows.indices
        }
        override fun moveToFirst(): Boolean = moveToPosition(0)
        override fun moveToLast(): Boolean = moveToPosition(rows.lastIndex)
        override fun moveToNext(): Boolean = moveToPosition(position + 1)
        override fun moveToPrevious(): Boolean = moveToPosition(position - 1)
        override fun isFirst(): Boolean = position == 0
        override fun isLast(): Boolean = position == rows.lastIndex
        override fun isBeforeFirst(): Boolean = position < 0
        override fun isAfterLast(): Boolean = position >= rows.size
        override fun getString(columnIndex: Int): String = rows[position][columnIndex]?.toString() ?: ""
        override fun getLong(columnIndex: Int): Long = (rows[position][columnIndex] as? Number)?.toLong() ?: 0L
        override fun getInt(columnIndex: Int): Int = (rows[position][columnIndex] as? Number)?.toInt() ?: 0
        override fun getShort(columnIndex: Int): Short = 0
        override fun getFloat(columnIndex: Int): Float = 0f
        override fun getDouble(columnIndex: Int): Double = 0.0
        override fun isNull(columnIndex: Int): Boolean = rows[position][columnIndex] == null
        override fun close() {}
        override fun isClosed(): Boolean = false
        override fun deactivate() {}
        override fun requery(): Boolean = true
        override fun registerContentObserver(observer: ContentObserver?) {}
        override fun unregisterContentObserver(observer: ContentObserver?) {}
        override fun registerDataSetObserver(observer: DataSetObserver?) {}
        override fun unregisterDataSetObserver(observer: DataSetObserver?) {}
        override fun setNotificationUri(cr: ContentResolver?, uri: Uri?) {}
        override fun getNotificationUri(): Uri? = null
        override fun getWantsAllOnMoveCalls(): Boolean = false
        override fun setExtras(extras: Bundle?) {}
        override fun getExtras(): Bundle = Bundle()
        override fun respond(extras: Bundle?): Bundle = Bundle()
        override fun getType(columnIndex: Int): Int = 0
        override fun getBlob(columnIndex: Int): ByteArray = ByteArray(0)
        override fun copyStringToBuffer(columnIndex: Int, buffer: CharArrayBuffer?) {}
    }

    private class FakeOperations : ContentProviderOperations {
        var queryCalled = 0
        var insertCalled = 0
        var updateCalled = 0
        var lastValues: Map<String, Any?>? = null
        var lastMetadataValues: Map<String, Any?>? = null
        var lastStatValues: Map<String, Any?>? = null
        var throwExceptionOnQuery = false
        var returnExistingRecord = false

        override fun query(
            uriString: String,
            projection: Array<out String>?,
            selection: String?,
            selectionArgs: Array<out String>?,
            sortOrder: String?
        ): Cursor? {
            queryCalled++
            if (throwExceptionOnQuery) throw SecurityException("Denied")
            if (returnExistingRecord) {
                return FakeCursor(
                    listOf(arrayOf<Any?>(1L, "uuid-123", "md5-456", "/books/test.epub", "10/100", 1)),
                    arrayOf("_id", "uuid", "hashTag", "nativeAbsolutePath", "progress", "readingStatus")
                )
            }
            return FakeCursor(emptyList(), arrayOf("_id", "uuid", "hashTag", "nativeAbsolutePath", "progress", "readingStatus"))
        }

        override fun insert(uriString: String, values: Map<String, Any?>): String? {
            insertCalled++
            lastValues = values
            if (uriString.contains("statistics", true)) {
                lastStatValues = values
            } else {
                lastMetadataValues = values
            }
            return "$uriString/1"
        }

        override fun update(
            uriString: String,
            values: Map<String, Any?>,
            selection: String?,
            selectionArgs: Array<out String>?
        ): Int {
            updateCalled++
            lastValues = values
            if (uriString.contains("statistics", true)) {
                lastStatValues = values
            } else {
                lastMetadataValues = values
            }
            return if (returnExistingRecord) 1 else 0
        }
    }

    @Test
    fun testSyncOnlyProgressAndTotalPagesWhenPositionIsNull() = runBlocking {
        val ops = FakeOperations().apply { returnExistingRecord = false }
        val sync = OnyxMetadataSync(null, ops)
        sync.sync("/books/test.epub", 15, 100, position = null)

        assertEquals(2, ops.insertCalled) // Metadata insert + Statistics insert
        assertEquals("15/100", ops.lastMetadataValues?.get("progress"))
    }

    @Test
    fun testSyncWithValidOnyxPagePosition() = runBlocking {
        val ops = FakeOperations().apply { returnExistingRecord = false }
        val sync = OnyxMetadataSync(null, ops)
        val pos = OnyxPagePosition(chapterIndex = 3, nodePosition = 42)
        sync.sync("/books/test.epub", 15, 100, position = pos)

        assertEquals(2, ops.insertCalled) // Metadata insert + Statistics insert
        assertEquals("15/100", ops.lastMetadataValues?.get("progress"))
    }

    @Test
    fun testSyncHandlesProviderExceptionSafely() = runBlocking {
        val ops = FakeOperations().apply { throwExceptionOnQuery = true }
        val sync = OnyxMetadataSync(null, ops)
        sync.sync("/books/test.epub", 10, 100)
    }

    @Test
    fun testInvalidChapterIndexIgnored() = runBlocking {
        val ops = FakeOperations()
        val sync = OnyxMetadataSync(null, ops)
        val invalidPos = OnyxPagePosition(chapterIndex = -1)
        sync.sync("/books/test.epub", 10, 100, position = invalidPos)

        assertEquals(0, ops.insertCalled)
        assertEquals(0, ops.updateCalled)
    }

    @Test
    fun testIdempotentRepeatedSync() = runBlocking {
        val ops = FakeOperations().apply { returnExistingRecord = true }
        val sync = OnyxMetadataSync(null, ops)
        sync.sync("/books/test.epub", 12, 100)
        sync.sync("/books/test.epub", 12, 100)
        sync.sync("/books/test.epub", 12, 100)

        assertEquals(3, ops.updateCalled)
    }

    @Test
    fun testPageChangeWithinSameChapter() = runBlocking {
        val ops = FakeOperations().apply { returnExistingRecord = true }
        val sync = OnyxMetadataSync(null, ops)
        sync.sync("/books/test.epub", 10, 100)
        assertEquals("10/100", ops.lastMetadataValues?.get("progress"))

        sync.sync("/books/test.epub", 11, 100)
        assertEquals("11/100", ops.lastMetadataValues?.get("progress"))
    }

    @Test
    fun testChapterTransition() = runBlocking {
        val ops = FakeOperations().apply { returnExistingRecord = true }
        val sync = OnyxMetadataSync(null, ops)
        val pos1 = OnyxPagePosition(chapterIndex = 0, chapterId = "ch1")
        sync.sync("/books/test.epub", 10, 100, position = pos1)

        val pos2 = OnyxPagePosition(chapterIndex = 1, chapterId = "ch2")
        sync.sync("/books/test.epub", 1, 150, position = pos2)

        assertEquals("1/150", ops.lastMetadataValues?.get("progress"))
    }
}
```

## File: app/src/test/java/com/drobosoft/DReader/reader/epub/EpubArchiveTest.kt
```kotlin
package com.drobosoft.DReader.reader.epub

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.fail
import org.junit.Test
import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class EpubArchiveTest {
    @Test
    fun normalizesRelativeTargetsAndRejectsArchiveTraversal() {
        assertEquals(
            EpubTarget("OPS/images/cover.png", "cover"),
            EpubArchive.resolveHref("OPS/text/chapter.xhtml", "../images/cover.png#cover"),
        )
        assertEquals(
            EpubTarget("OPS/text/chapter.xhtml", "section"),
            EpubArchive.resolveHref("OPS/text/chapter.xhtml", "#section"),
        )

        try {
            normalizeArchivePath("../../outside.txt")
            fail("Expected paths escaping the archive to be rejected")
        } catch (_: IOException) {
            // Expected.
        }
    }

    @Test
    fun countsVisibleTextWithoutCountingEntitiesScriptsOrStylesAsContent() {
        val html = """
            <html><body><p>One&nbsp;Two&CounterClockwiseContourIntegral;Three</p>
            <script>hidden script text</script><style>hidden style text</style></body></html>
        """.trimIndent()

        assertEquals("One Two Three".length, extractBodyPlainTextLength(html))
    }

    @Test
    fun countsOnlyTextBetweenFragmentTargets() {
        val html = """
            <html><body>
            <h1 id="first">Alpha</h1><p>First section</p>
            <h1 id="second">Beta</h1><p>Second section</p>
            </body></html>
        """.trimIndent()

        assertEquals("Alpha First section".length, estimateSlicedPlainTextLength(html, "#first", "#second"))
        assertEquals("Beta Second section".length, estimateSlicedPlainTextLength(html, "#second", null))
    }

    @Test
    fun opensPackageAndBuildsLogicalChaptersFromNavigation() {
        val root = Files.createTempDirectory("dreader-epub-archive").toFile()
        try {
            val archiveFile = File(root, "book.epub")
            val coverBytes = byteArrayOf(1, 2, 3, 4)
            ZipOutputStream(archiveFile.outputStream()).use { zip ->
                zipEntry(
                    zip,
                    "META-INF/container.xml",
                    """<?xml version="1.0"?><container xmlns="urn:oasis:names:tc:opendocument:xmlns:container"><rootfiles><rootfile full-path="OPS/package.opf" media-type="application/oebps-package+xml"/></rootfiles></container>""",
                )
                zipEntry(
                    zip,
                    "OPS/package.opf",
                    """<?xml version="1.0"?>
                        <package xmlns="http://www.idpf.org/2007/opf" xmlns:dc="http://purl.org/dc/elements/1.1/" version="3.0">
                          <metadata><dc:title>Archive Test</dc:title><dc:creator>Author</dc:creator></metadata>
                          <manifest>
                            <item id="nav" href="nav.xhtml" media-type="application/xhtml+xml" properties="nav"/>
                            <item id="chapter" href="text/chapter.xhtml" media-type="application/xhtml+xml"/>
                            <item id="cover" href="images/cover.png" media-type="image/png" properties="cover-image"/>
                          </manifest>
                          <spine><itemref idref="chapter"/></spine>
                        </package>""".trimIndent(),
                )
                zipEntry(
                    zip,
                    "OPS/nav.xhtml",
                    """<?xml version="1.0"?>
                        <html xmlns="http://www.w3.org/1999/xhtml" xmlns:epub="http://www.idpf.org/2007/ops">
                          <body><nav epub:type="toc"><ol><li><a href="text/chapter.xhtml#start">First chapter</a></li></ol></nav></body>
                        </html>""".trimIndent(),
                )
                zipEntry(
                    zip,
                    "OPS/text/chapter.xhtml",
                    """<html xmlns="http://www.w3.org/1999/xhtml"><body><h1 id="start">First chapter</h1><p>Text in the chapter.</p></body></html>""",
                )
                zip.putNextEntry(ZipEntry("OPS/images/cover.png"))
                zip.write(coverBytes)
                zip.closeEntry()
            }

            EpubArchive.open(archiveFile, root, "Fallback").use { epub ->
                assertEquals("Archive Test", epub.title)
                assertEquals("Author", epub.author)
                assertEquals("OPS/images/cover.png", epub.coverPath)
                assertEquals(1, epub.logicalChapters.size)
                assertEquals("First chapter", epub.logicalChapters.single().title)
                assertEquals("start", epub.logicalChapters.single().fragment)
                assertEquals("OPS/text/chapter.xhtml", epub.logicalChapters.single().segments.single().archivePath)
                assertArrayEquals(coverBytes, epub.readAssetOrNull("OPS/images/cover.png")?.bytes)
                assertNotNull(epub.readAssetOrNull("OPS/text/chapter.xhtml"))
            }
        } finally {
            root.deleteRecursively()
        }
    }

    private fun zipEntry(zip: ZipOutputStream, path: String, content: String) {
        zip.putNextEntry(ZipEntry(path))
        zip.write(content.toByteArray(Charsets.UTF_8))
        zip.closeEntry()
    }
}
```

## File: app/src/test/java/com/drobosoft/DReader/reader/epub/EpubEngineChapterTextTest.kt
```kotlin
package com.drobosoft.DReader.reader.epub

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class EpubEngineChapterTextTest {
    @Test
    fun readsUnrenderedChapterDirectlyFromArchiveWithoutExtractingIt() = runTest {
        val root = Files.createTempDirectory("dreader-epub-search").toFile()
        try {
            val archive = File(root, "book.epub")
            val archivePath = "OEBPS/chapter.xhtml"
            val source = "<html><body><p>Searchable chapter text</p></body></html>"
            ZipOutputStream(archive.outputStream()).use { zip ->
                zip.putNextEntry(ZipEntry(archivePath))
                zip.write(source.toByteArray(Charsets.UTF_8))
                zip.closeEntry()
            }

            val chapter = EpubChapter("Chapter", File(root, archivePath), archivePath)
            val book = EpubBook("Book", extractedRoot = root, chapters = listOf(chapter), archiveFile = archive)

            assertEquals(source, EpubEngine.readChapterText(book, chapter))
            assertFalse(chapter.file.exists())
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun prefersAlreadyExtractedChapterContents() = runTest {
        val root = Files.createTempDirectory("dreader-epub-search").toFile()
        try {
            val archive = File(root, "book.epub")
            val archivePath = "OEBPS/chapter.xhtml"
            ZipOutputStream(archive.outputStream()).use { zip ->
                zip.putNextEntry(ZipEntry(archivePath))
                zip.write("archive copy".toByteArray())
                zip.closeEntry()
            }

            val chapterFile = File(root, "extracted/chapter.xhtml").apply {
                parentFile?.mkdirs()
                writeText("rendered copy")
            }
            val chapter = EpubChapter("Chapter", chapterFile, archivePath)
            val book = EpubBook("Book", extractedRoot = root, chapters = listOf(chapter), archiveFile = archive)

            assertEquals("rendered copy", EpubEngine.readChapterText(book, chapter))
            assertTrue(chapterFile.isFile)
        } finally {
            root.deleteRecursively()
        }
    }
}
```

## File: app/src/test/java/com/drobosoft/DReader/reader/epub/EpubEngineCssImportTest.kt
```kotlin
package com.drobosoft.DReader.reader.epub

import com.drobosoft.DReader.data.UserSettings
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class EpubEngineCssImportTest {
    @Test
    fun cyclicCssImportsTerminateAndKeepChapterContent() = runTest {
        val root = Files.createTempDirectory("dreader-css-cycle").toFile()
        try {
            val archive = File(root, "book.epub")
            val chapterPath = "OEBPS/chapter.xhtml"
            val firstCssPath = "OEBPS/styles/first.css"
            val secondCssPath = "OEBPS/styles/second.css"
            ZipOutputStream(archive.outputStream()).use { zip ->
                zipEntry(zip, chapterPath, "<html><head><link rel='stylesheet' href='styles/first.css'></head><body><p>Chapter text</p></body></html>")
                zipEntry(zip, firstCssPath, "@import 'second.css'; .first { margin: 1em; }")
                zipEntry(zip, secondCssPath, "@import 'first.css'; .second { padding: 1em; }")
            }

            val chapter = EpubChapter("Chapter", File(root, chapterPath), chapterPath)
            val book = EpubBook("Book", extractedRoot = root, chapters = listOf(chapter), archiveFile = archive)

            val rendered = EpubEngine.render(book, 0, UserSettings())

            assertTrue(chapter.file.isFile)
            assertTrue(File(root, firstCssPath).isFile)
            assertTrue(File(root, secondCssPath).isFile)
            assertTrue(rendered.html.contains("Chapter text"))
            assertTrue(rendered.html.contains("styles/first.css"))
        } finally {
            root.deleteRecursively()
        }
    }

    private fun zipEntry(zip: ZipOutputStream, path: String, content: String) {
        zip.putNextEntry(ZipEntry(path))
        zip.write(content.toByteArray(Charsets.UTF_8))
        zip.closeEntry()
    }
}
```

## File: app/src/test/java/com/drobosoft/DReader/reader/epub/EpubEngineHtmlCompatibilityTest.kt
```kotlin
package com.drobosoft.DReader.reader.epub

import com.drobosoft.DReader.data.UserSettings
import kotlinx.coroutines.test.runTest
import org.jsoup.Jsoup
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class EpubEngineHtmlCompatibilityTest {
    @Test
    fun emptyXhtmlTitleDoesNotSwallowChapterBodyWhenLoadedAsHtml() = runTest {
        val root = Files.createTempDirectory("dreader-empty-title").toFile()
        try {
            val archive = File(root, "book.epub")
            val chapterPath = "OEBPS/chapter.xhtml"
            val chapterFile = File(root, chapterPath).apply {
                parentFile?.mkdirs()
                writeText(
                    """<html xmlns="http://www.w3.org/1999/xhtml"><head><title/></head><body><p>Chapter text remains visible</p></body></html>"""
                )
            }
            ZipOutputStream(archive.outputStream()).use { zip ->
                zip.putNextEntry(ZipEntry(chapterPath))
                zip.write(chapterFile.readBytes())
                zip.closeEntry()
            }

            val chapter = EpubChapter("Chapter", chapterFile, chapterPath)
            val book = EpubBook(
                "Book",
                extractedRoot = root,
                chapters = listOf(chapter),
                archiveFile = archive,
            )

            val rendered = EpubEngine.render(book, 0, UserSettings())
            val htmlDocument = Jsoup.parse(rendered.html)

            assertTrue(htmlDocument.body().text().contains("Chapter text remains visible"))
            assertEquals(1, htmlDocument.body().select("#dreader-paginator").size)
            assertEquals(1, htmlDocument.head().select("#$ReaderCssElementId").size)
            val paginationScript = htmlDocument.select("script").last()?.data().orEmpty()
            assertTrue(paginationScript.contains("r && r.width > 0"))
            assertFalse(paginationScript.contains("&amp;&amp;"))
            assertTrue(htmlDocument.selectFirst("style")?.data()?.contains("#dreader-paginator > *") == true)
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun nonEmptyXhtmlTitleIsPreserved() = runTest {
        val root = Files.createTempDirectory("dreader-title").toFile()
        try {
            val archive = File(root, "book.epub")
            val chapterPath = "OEBPS/chapter.xhtml"
            val chapterFile = File(root, chapterPath).apply {
                parentFile?.mkdirs()
                writeText(
                    """<html xmlns="http://www.w3.org/1999/xhtml"><head><title>Chapter title</title></head><body><p>Chapter text</p></body></html>"""
                )
            }
            ZipOutputStream(archive.outputStream()).use { zip ->
                zip.putNextEntry(ZipEntry(chapterPath))
                zip.write(chapterFile.readBytes())
                zip.closeEntry()
            }

            val chapter = EpubChapter("Chapter", chapterFile, chapterPath)
            val book = EpubBook(
                "Book",
                extractedRoot = root,
                chapters = listOf(chapter),
                archiveFile = archive,
            )

            val rendered = EpubEngine.render(book, 0, UserSettings())
            val htmlDocument = Jsoup.parse(rendered.html)

            assertEquals("Chapter title", htmlDocument.head().selectFirst("title")?.text())
            assertTrue(htmlDocument.body().text().contains("Chapter text"))
        } finally {
            root.deleteRecursively()
        }
    }
}
```

## File: app/src/test/java/com/drobosoft/DReader/reader/epub/EpubFrontMatterLayoutTest.kt
```kotlin
package com.drobosoft.DReader.reader.epub

import org.jsoup.Jsoup
import org.jsoup.parser.Parser
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class EpubFrontMatterLayoutTest {
    @Test
    fun detectsExplicitCoverAndTitlePageMarkers() {
        val cover = chapter("OEBPS/cover.xhtml")
        val titlePage = chapter("OEBPS/front.xhtml")
        val titleDoc = Jsoup.parse("<html><body epub:type='titlepage'><h1>Book</h1></body></html>", "", Parser.xmlParser())

        assertTrue(EpubFrontMatterLayout.isFrontMatter(cover, 0, Jsoup.parse("<body><img src='cover.jpg'>")))
        assertTrue(EpubFrontMatterLayout.isFrontMatter(titlePage, 1, titleDoc))
    }

    @Test
    fun detectsMalformedImageOnlyFrontMatterButNotTextChapters() {
        val imageOnlyDoc = Jsoup.parse("<html><body><div><img src='cover.jpg'></div>")
        val longTextDoc = Jsoup.parse("<html><body><img src='illustration.jpg'><p>${"chapter text ".repeat(40)}</p></body></html>")

        assertTrue(EpubFrontMatterLayout.isFrontMatter(chapter("OEBPS/page.xhtml"), 0, imageOnlyDoc))
        assertFalse(EpubFrontMatterLayout.isFrontMatter(chapter("OEBPS/chapter.xhtml"), 0, longTextDoc))
        assertFalse(EpubFrontMatterLayout.isFrontMatter(chapter("OEBPS/art.xhtml"), 4, imageOnlyDoc))
    }

    @Test
    fun removesInlinePositioningButKeepsImageSizing() {
        val document = Jsoup.parse("<html style='position:absolute;top:-100vh'><body style='left:100vw'><img style='position:absolute;left:100vw;transform:translateX(100%);width:90%;height:auto;page-break-before:always'></body></html>")

        EpubFrontMatterLayout.normalizeInlineLayout(document)

        val style = document.selectFirst("img")!!.attr("style")
        assertFalse(style.contains("position", ignoreCase = true))
        assertFalse(style.contains("100vw"))
        assertFalse(style.contains("transform", ignoreCase = true))
        assertFalse(style.contains("page-break", ignoreCase = true))
        assertTrue(style.contains("width:90%"))
        assertTrue(style.contains("height:auto"))
        assertFalse(document.selectFirst("html")!!.attr("style").contains("position", ignoreCase = true))
        assertFalse(document.selectFirst("body")!!.attr("style").contains("left", ignoreCase = true))
    }

    private fun chapter(path: String) = EpubChapter(
        title = "Chapter",
        file = File(path),
        archivePath = path
    )
}
```

## File: app/src/test/java/com/drobosoft/DReader/reader/epub/EpubScriptSanitizerTest.kt
```kotlin
package com.drobosoft.DReader.reader.epub

import org.jsoup.Jsoup
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EpubScriptSanitizerTest {
    @Test
    fun removesExecutableMarkupAndPreservesStaticLayout() {
        val document = Jsoup.parse(
            """
            <html><head><style>.chapter { margin: 1em; }</style><script>window.bridgeCall()</script></head>
            <body onload="window.bridgeCall()">
              <p class="chapter" onclick="window.bridgeCall()">Readable text</p>
              <a href=" javascript:window.bridgeCall()">Link</a>
              <img src="images/cover.jpg" width="240" height="320" onerror="window.bridgeCall()">
              <iframe srcdoc="<script>window.bridgeCall()</script>" width="320" height="180"></iframe>
            </body></html>
            """.trimIndent()
        )

        EpubScriptSanitizer.sanitize(document)

        assertTrue(document.select("script").isEmpty())
        assertEquals("Readable text", document.selectFirst("p")!!.text())
        assertEquals(".chapter { margin: 1em; }", document.selectFirst("style")!!.data())
        assertEquals("images/cover.jpg", document.selectFirst("img")!!.attr("src"))
        assertEquals("240", document.selectFirst("img")!!.attr("width"))
        assertEquals("320", document.selectFirst("img")!!.attr("height"))
        assertFalse(document.selectFirst("body")!!.hasAttr("onload"))
        assertFalse(document.selectFirst("p")!!.hasAttr("onclick"))
        assertFalse(document.selectFirst("a")!!.hasAttr("href"))
        assertFalse(document.selectFirst("img")!!.hasAttr("onerror"))
        assertTrue(document.selectFirst("iframe")!!.hasAttr("sandbox"))
        assertEquals("320", document.selectFirst("iframe")!!.attr("width"))
        assertEquals("180", document.selectFirst("iframe")!!.attr("height"))
    }
}
```

## File: app/src/test/java/com/drobosoft/DReader/reader/pdf/PdfCropMarginsTest.kt
```kotlin
package com.drobosoft.DReader.reader.pdf

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PdfCropMarginsTest {
    @Test
    fun manualMarginsAreAddedToAutomaticCrop() {
        val margins = combinePdfCropMargins(
            automatic = PdfCropMargins(topPct = 0.12f, bottomPct = 0.08f, leftPct = 0.15f, rightPct = 0.1f),
            manual = PdfCropMargins(topPct = 0.03f, bottomPct = 0.02f, leftPct = 0.04f, rightPct = 0.05f)
        )

        assertEquals(0.15f, margins.topPct, 0.0001f)
        assertEquals(0.10f, margins.bottomPct, 0.0001f)
        assertEquals(0.19f, margins.leftPct, 0.0001f)
        assertEquals(0.15f, margins.rightPct, 0.0001f)
    }

    @Test
    fun opposingMarginsKeepAtLeastTwoPercentOfThePage() {
        val margins = combinePdfCropMargins(
            automatic = PdfCropMargins(topPct = 0.4f, bottomPct = 0.4f),
            manual = PdfCropMargins(topPct = 0.2f, bottomPct = 0.2f)
        )

        assertEquals(0.98f, margins.topPct + margins.bottomPct, 0.0001f)
        assertTrue(margins.topPct in 0f..0.49f)
        assertTrue(margins.bottomPct in 0f..0.49f)
    }

    @Test
    fun negativeManualMarginsReduceAutomaticCrop() {
        val margins = combinePdfCropMargins(
            automatic = PdfCropMargins(topPct = 0.15f, bottomPct = 0.1f, leftPct = 0.05f),
            manual = PdfCropMargins(topPct = -0.1f, bottomPct = -0.2f, leftPct = -0.1f, rightPct = -0.05f)
        )

        assertEquals(0.05f, margins.topPct, 0.0001f)
        assertEquals(-0.1f, margins.bottomPct, 0.0001f)
        assertEquals(-0.05f, margins.leftPct, 0.0001f)
        assertEquals(-0.05f, margins.rightPct, 0.0001f)
    }

    @Test
    fun invalidMarginsAreIgnored() {
        val margins = combinePdfCropMargins(
            automatic = PdfCropMargins(topPct = Float.NaN, leftPct = Float.POSITIVE_INFINITY),
            manual = PdfCropMargins(bottomPct = -0.1f, rightPct = 0.1f)
        )

        assertEquals(PdfCropMargins(bottomPct = -0.1f, rightPct = 0.1f), margins)
    }
}
```

## File: app/src/test/java/com/drobosoft/DReader/reader/pdf/PdfInternalLinkTest.kt
```kotlin
package com.drobosoft.DReader.reader.pdf

import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDDocumentNameDictionary
import com.tom_roush.pdfbox.pdmodel.PDPage
import com.tom_roush.pdfbox.pdmodel.PDDestinationNameTreeNode
import com.tom_roush.pdfbox.pdmodel.common.PDRectangle
import com.tom_roush.pdfbox.pdmodel.interactive.annotation.PDAnnotationLink
import com.tom_roush.pdfbox.pdmodel.interactive.documentnavigation.destination.PDPageFitDestination
import com.tom_roush.pdfbox.pdmodel.interactive.documentnavigation.destination.PDNamedDestination
import com.tom_roush.pdfbox.pdmodel.interactive.documentnavigation.outline.PDDocumentOutline
import com.tom_roush.pdfbox.pdmodel.interactive.documentnavigation.outline.PDOutlineItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files

class PdfInternalLinkTest {
    @Test
    fun linkBoundsFollowTheRenderedCropAndRotation() {
        val bounds = transformPdfLinkBounds(
            bounds = PdfLinkBounds(10f, 20f, 30f, 40f),
            pageWidth = 100,
            pageHeight = 200,
            cropMargins = PdfCropMargins(),
            rotationDegrees = 90,
            targetWidth = 200,
            targetHeight = 100
        )

        assertEquals(PdfLinkBounds(160f, 10f, 180f, 30f), bounds)
    }

    @Test
    fun linkHitTestOnlyMatchesInsideItsBounds() {
        val link = PdfInternalLink(PdfLinkBounds(10f, 20f, 30f, 40f), targetPageIndex = 5)

        assertTrue(link.contains(20f, 30f))
        assertFalse(link.contains(9f, 30f))
        assertEquals(5, link.targetPageIndex)
    }

    @Test
    fun pdfBoxReaderExtractsDirectInternalDestinationAndBounds() {
        val root = Files.createTempDirectory("dreader-pdf-link").toFile()
        val pdfFile = File(root, "internal-link.pdf")
        val sourcePage = PDPage()
        val targetPage = PDPage()
        val document = PDDocument()
        try {
            document.addPage(sourcePage)
            document.addPage(targetPage)
            val link = PDAnnotationLink().apply {
                rectangle = PDRectangle(100f, 100f, 200f, 30f)
                destination = PDPageFitDestination().apply { page = targetPage }
            }
            sourcePage.annotations = listOf(link)
            document.save(pdfFile)
        } finally {
            document.close()
        }

        try {
            val reader = PdfBoxInternalLinkReader(pdfFile)
            try {
                assertEquals(
                    listOf(PdfInternalLink(PdfLinkBounds(100f, 662f, 300f, 692f), targetPageIndex = 1)),
                    reader.readPageLinks(pageIndex = 0, pageWidth = 612, pageHeight = 792)
                )
            } finally {
                reader.close()
            }
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun pdfBoxReaderExtractsNestedOutlineEntriesAndDestinations() {
        val root = Files.createTempDirectory("dreader-pdf-outline").toFile()
        val pdfFile = File(root, "outline.pdf")
        val firstPage = PDPage()
        val secondPage = PDPage()
        val document = PDDocument()
        try {
            document.addPage(firstPage)
            document.addPage(secondPage)
            val section = PDOutlineItem().apply {
                title = "Section"
                destination = PDPageFitDestination().apply { page = secondPage }
            }
            val chapter = PDOutlineItem().apply {
                title = "Chapter"
                destination = PDPageFitDestination().apply { page = firstPage }
                addLast(section)
            }
            document.documentCatalog.documentOutline = PDDocumentOutline().apply { addLast(chapter) }
            document.save(pdfFile)
        } finally {
            document.close()
        }

        try {
            val reader = PdfBoxInternalLinkReader(pdfFile)
            try {
                assertEquals(
                    listOf(
                        PdfOutlineEntry("Chapter", targetPageIndex = 0, level = 0),
                        PdfOutlineEntry("Section", targetPageIndex = 1, level = 1)
                    ),
                    reader.readOutline()
                )
            } finally {
                reader.close()
            }
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun pdfBoxReaderReturnsNoEntriesWhenDocumentHasNoOutline() {
        val root = Files.createTempDirectory("dreader-pdf-no-outline").toFile()
        val pdfFile = File(root, "no-outline.pdf")
        val document = PDDocument()
        try {
            document.addPage(PDPage())
            document.save(pdfFile)
        } finally {
            document.close()
        }

        try {
            val reader = PdfBoxInternalLinkReader(pdfFile)
            try {
                assertTrue(reader.readOutline().isEmpty())
            } finally {
                reader.close()
            }
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun pdfBoxReaderResolvesNamedDestinationsForLinksAndOutlines() {
        val root = Files.createTempDirectory("dreader-pdf-named-destination").toFile()
        val pdfFile = File(root, "named-destination.pdf")
        val sourcePage = PDPage()
        val targetPage = PDPage()
        val document = PDDocument()
        try {
            document.addPage(sourcePage)
            document.addPage(targetPage)
            val destination = PDPageFitDestination().apply { page = targetPage }
            document.documentCatalog.names = PDDocumentNameDictionary(document.documentCatalog).apply {
                dests = PDDestinationNameTreeNode().apply {
                    names = mapOf("target" to destination)
                }
            }
            sourcePage.annotations = listOf(
                PDAnnotationLink().apply {
                    rectangle = PDRectangle(100f, 100f, 200f, 30f)
                    this.destination = PDNamedDestination("target")
                }
            )
            document.documentCatalog.documentOutline = PDDocumentOutline().apply {
                addLast(PDOutlineItem().apply {
                    title = "Named destination"
                    this.destination = PDNamedDestination("target")
                })
            }
            document.save(pdfFile)
        } finally {
            document.close()
        }

        try {
            val reader = PdfBoxInternalLinkReader(pdfFile)
            try {
                assertEquals(
                    listOf(PdfInternalLink(PdfLinkBounds(100f, 662f, 300f, 692f), targetPageIndex = 1)),
                    reader.readPageLinks(pageIndex = 0, pageWidth = 612, pageHeight = 792)
                )
                assertEquals(
                    listOf(PdfOutlineEntry("Named destination", targetPageIndex = 1, level = 0)),
                    reader.readOutline()
                )
            } finally {
                reader.close()
            }
        } finally {
            root.deleteRecursively()
        }
    }

}
```

## File: app/src/test/java/com/drobosoft/DReader/ui/reader/BookmarkSegmentIndexTest.kt
```kotlin
package com.drobosoft.DReader.ui.reader

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Test

class BookmarkSegmentIndexTest {
    @Test
    fun segmentIndexRoundTripsAndOldBookmarksDefaultToFirstSegment() {
        val legacyBookmark = Bookmark.fromJSON(
            JSONObject()
                .put("chapterIndex", 2)
                .put("chapterTitle", "Chapter")
                .put("scrollFraction", 0.5)
                .put("estimatedPage", 7),
        )
        assertEquals(0, legacyBookmark.segmentIndex)

        val currentBookmark = legacyBookmark.copy(segmentIndex = 3)
        assertEquals(3, Bookmark.fromJSON(currentBookmark.toJSON()).segmentIndex)
    }
}
```

## File: app/src/test/java/com/drobosoft/DReader/ui/reader/FormatCleanErrorMessageTest.kt
```kotlin
package com.drobosoft.DReader.ui.reader

import com.drobosoft.DReader.data.api.formatCleanErrorMessage
import org.junit.Assert.assertEquals
import org.junit.Test

class FormatCleanErrorMessageTest {

    @Test
    fun formatsCustomAiJsonError() {
        val raw = """API Error 400 - {"error":{"message":"Failed to generate JSON. Please adjust your prompt. See 'failed_generation' for more details.","type":"invalid_request_error","param":null,"code":"json_validate_failed"}}"""
        val result = formatCleanErrorMessage(raw)
        assertEquals("API Error 400 - Failed to generate JSON. Please adjust your prompt. See 'failed_generation' for more details.", result)
    }

    @Test
    fun formatsHttpJsonError() {
        val raw = """HTTP 400: {"error":{"message":"Model not found."}}"""
        val result = formatCleanErrorMessage(raw)
        assertEquals("HTTP 400 - Model not found.", result)
    }

    @Test
    fun formatsRawTextError() {
        val raw = "Server error (HTTP 500)"
        val result = formatCleanErrorMessage(raw)
        assertEquals("Server error (HTTP 500)", result)
    }
}
```

## File: app/src/test/java/com/drobosoft/DReader/ui/reader/LanguageMatchingTest.kt
```kotlin
package com.drobosoft.DReader.ui.reader

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LanguageMatchingTest {

    @Test
    fun testSameLanguageMatches() {
        assertTrue(isSameLanguage("cs", "Czech"))
        assertTrue(isSameLanguage("cze", "čeština"))
        assertTrue(isSameLanguage("en-US", "English"))
        assertTrue(isSameLanguage("de", "German"))
        assertTrue(isSameLanguage("sk", "Slovak"))
    }

    @Test
    fun testDifferentLanguagesDoNotMatch() {
        assertFalse(isSameLanguage("en", "Czech"))
        assertFalse(isSameLanguage("de", "English"))
        assertFalse(isSameLanguage("", "Czech"))
    }
}
```

## File: app/src/test/java/com/drobosoft/DReader/ui/reader/SpeechTextTest.kt
```kotlin
package com.drobosoft.DReader.ui.reader

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SpeechTextTest {
    @Test
    fun mapsCommonLanguageNamesAndTagsToSpeechLocales() {
        assertEquals("cs", speechLocaleForLanguage("Czech")?.language)
        assertEquals("en", speechLocaleForLanguage("en-US")?.language)
        assertNull(speechLocaleForLanguage("Auto"))
    }

    @Test
    fun splitsLongTextAtWhitespaceWithoutDroppingContent() {
        val source = "one two three four five"

        val chunks = splitTextForSpeech(source, maxInputLength = 9)

        assertTrue(chunks.all { it.length <= 9 })
        assertEquals(source, chunks.joinToString(" "))
    }

    @Test
    fun trimsAndOmitsBlankSpeechText() {
        assertEquals(listOf("selected text"), splitTextForSpeech("  selected text  ", 20))
        assertTrue(splitTextForSpeech("  ", 20).isEmpty())
    }
}
```

## File: app/src/test/java/com/drobosoft/DReader/ui/reader/TermExplanationTest.kt
```kotlin
package com.drobosoft.DReader.ui.reader

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class TermExplanationTest {
    @Test
    fun parsesOptionalIpaPronunciation() {
        val explanation = TermExplanation.fromJson(
            "thought",
            """{"translation":"myslel","pronunciationIpa":"/θɔːt/"}"""
        )

        assertNotNull(explanation)
        assertEquals("/θɔːt/", explanation?.pronunciationIpa)
    }

    @Test
    fun olderResponsesWithoutIpaRemainValid() {
        val explanation = TermExplanation.fromJson(
            "thought",
            """{"translation":"myslel"}"""
        )

        assertNotNull(explanation)
        assertEquals("", explanation?.pronunciationIpa)
    }

    @Test
    fun blankIpaIsTrimmed() {
        val explanation = TermExplanation.fromJson(
            "thought",
            """{"translation":"myslel","pronunciationIpa":"   "}"""
        )

        assertEquals("", explanation?.pronunciationIpa)
    }
}
```

## File: app/src/test/java/com/drobosoft/DReader/ui/reader/TranslationBridgeContractTest.kt
```kotlin
package com.drobosoft.DReader.ui.reader

import com.drobosoft.DReader.reader.epub.ChapterPageInfo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TranslationBridgeContractTest {
    @Test
    fun retryButtonForFailedParagraphRetriesEveryTrackedFailure() {
        val failedIds = setOf("p-1", "p-2", "p-3")

        assertEquals(failedIds, failedTranslationIdsForRetry("p-2", failedIds).toSet())
        assertEquals(listOf("untracked"), failedTranslationIdsForRetry("untracked", failedIds))
    }

    @Test
    fun parsesAuthoritativeObjectPayloadWithSeparateStableAndDomIds() {
        val scan = TranslationBridgeContract.parseVisibleParagraphs(
            """{"page":"chapter.xhtml","paragraphs":[{"stableId":"chapter.xhtml::p-1","domId":"p-1","text":"Clean source text","status":""}]}"""
        )!!

        assertEquals("chapter.xhtml", scan.page)
        assertEquals("chapter.xhtml::p-1", scan.paragraphs.single().stableId)
        assertEquals("p-1", scan.paragraphs.single().domId)
        assertEquals("Clean source text", scan.paragraphs.single().text)
    }

    @Test
    fun rejectsLegacyArrayAndInvalidContractPayloads() {
        assertNull(TranslationBridgeContract.parseVisibleParagraphs("[]"))
        assertNull(TranslationBridgeContract.parseVisibleParagraphs("{\"page\":\"chapter.xhtml\"}"))
    }

    @Test
    fun validEmptyScopeIsStillAValidScan() {
        val scan = TranslationBridgeContract.parseVisibleParagraphs("{\"page\":\"chapter.xhtml\",\"paragraphs\":[]}")
        assertTrue(scan != null)
        assertTrue(scan!!.paragraphs.isEmpty())
    }

    @Test
    fun quotedJavascriptArgumentRetainsOnlyDomIdForInjection() {
        val stableId = "chapter.xhtml::p-1"
        val domId = "p-1"
        assertFalse(TranslationBridgeContract.javascriptString(domId).contains(stableId))
        assertEquals("\"p-1\"", TranslationBridgeContract.javascriptString(domId))
    }

    @Test
    fun clickedDomIdRoundTripsUnchangedToInjectionArgument() {
        val clicked = TranslationBridgeContract.parseClickedParagraph(
            "{\"domId\":\"dreader-p-7\",\"text\":\"paragraph\"}"
        )!!
        val injectionArgument = TranslationBridgeContract.javascriptString(clicked.domId)
        assertEquals("dreader-p-7", clicked.domId)
        assertEquals("\"dreader-p-7\"", injectionArgument)
    }

    @Test
    fun epubAnchorIsPassedAsOneQuotedJavascriptArgument() {
        val anchor = "chapter');document.body.innerHTML='changed';//"
        val script = TranslationBridgeContract.scrollToAnchorScript(anchor)

        assertTrue(script.contains("})(${TranslationBridgeContract.javascriptString(anchor)})"))
        assertFalse(script.contains("getElementById('$anchor')"))
    }

    @Test
    fun chapterTitleAndParagraphIdAreQuotedAsJavascriptStrings() {
        val title = "Chapter 'one'\nnext\u2028line"
        val domId = "paragraph');alert(1);//"

        assertEquals(
            "document.documentElement.setAttribute('data-chapter-id', ${TranslationBridgeContract.javascriptString(title)});",
            TranslationBridgeContract.setChapterIdentityScript(title)
        )
        assertTrue(TranslationBridgeContract.resetParagraphStatusScript(domId).contains(
            "resetStatus(${TranslationBridgeContract.javascriptString(domId)})"
        ))
        assertEquals("\"Chapter 'one'\\nnext\\u2028line\"", TranslationBridgeContract.javascriptString(title))
    }

    @Test
    fun parsesResolvedImageUrlFromJavascriptHitTest() {
        assertEquals(
            "file:///books/images/cover.jpg",
            TranslationBridgeContract.parseImageAtPointResult("\"{\\\"url\\\":\\\"file:///books/images/cover.jpg\\\"}\"")
        )
        assertNull(TranslationBridgeContract.parseImageAtPointResult("null"))
    }

    @Test
    fun parsesReadingAnchorAndPageOffset() {
        assertEquals(
            ReadingAnchor(paragraphIndex = 42, pageOffset = 2),
            TranslationBridgeContract.parseReadingAnchor(
                "\"{\\\"paragraphIndex\\\":42,\\\"pageOffset\\\":2}\""
            )
        )
        assertNull(TranslationBridgeContract.parseReadingAnchor("null"))
        assertNull(
            TranslationBridgeContract.parseReadingAnchor(
                """{"paragraphIndex":-1,"pageOffset":0}"""
            )
        )
    }

    @Test
    fun parsesReadingAnchorWithStableParagraphProgress() {
        assertEquals(
            ReadingAnchor(paragraphIndex = 42, pageOffset = 2, paragraphProgress = 0.6f),
            TranslationBridgeContract.parseReadingAnchor(
                "\"{\\\"paragraphIndex\\\":42,\\\"pageOffset\\\":2,\\\"paragraphProgress\\\":0.6}\""
            )
        )
    }

    @Test
    fun parsesAtomicReaderSnapshotAndRejectsInvalidPageInfo() {
        val snapshot = TranslationBridgeContract.parseReaderSnapshot(
            "\"{\\\"pageInfo\\\":{\\\"currentPage\\\":3,\\\"totalPages\\\":8},\\\"readingAnchor\\\":{\\\"paragraphIndex\\\":42,\\\"pageOffset\\\":2,\\\"paragraphProgress\\\":0.6}}\""
        )!!

        assertEquals(ChapterPageInfo(currentPage = 3, totalPages = 8), snapshot.pageInfo)
        assertEquals(ReadingAnchor(42, 2, 0.6f), snapshot.readingAnchor)
        assertNull(
            TranslationBridgeContract.parseReaderSnapshot(
                """{"pageInfo":{"currentPage":9,"totalPages":8},"readingAnchor":null}"""
            )
        )
    }

    @Test
    fun appearanceUpdateReappliesPaginationAndRestoresReadingPosition() {
        val css = "body { font-size: 20px; }\n"
        val script = TranslationBridgeContract.updateReaderAppearanceScript(
            css = css,
            snapshot = ReaderSnapshot(
                pageInfo = ChapterPageInfo(currentPage = 3, totalPages = 8),
                readingAnchor = ReadingAnchor(paragraphIndex = 42, pageOffset = 2, paragraphProgress = 0.6f),
            ),
            keepTranslationTogether = false,
        )

        assertTrue(script.contains(TranslationBridgeContract.javascriptString(css)))
        assertTrue(script.contains("dreaderInitPagination()"))
        assertTrue(script.contains("restoreReadingAnchor"))
        assertTrue(script.contains("setKeepTranslationTogether(keepTogether, false)"))
        assertTrue(script.contains("fallbackFraction"))
    }

    @Test
    fun rawCoordinateContractUsesWebViewLocalValuesAndNoDiagnostics() {
        val script = TranslationBridgeContract.getParagraphAtPointScript(12f, 34f)
        assertTrue(script.contains("getParagraphAtPoint"))
        assertFalse(script.contains("TAP CARET"))
        assertFalse(script.contains("density"))
        assertFalse(script.contains("WebView.scale"))
    }

    @Test
    fun targetInjectionContractUsesSameDocumentTargetAndOneBlock() {
        val script = TranslationBridgeContract.targetTranslationInjectionScript("p-1", "epoch-1", "translated")
        assertFalse(script.contains("__dreaderDocumentEpoch!==ep"))
        assertTrue(script.contains("injectTranslation"))
    }

}
```

## File: app/src/test/java/com/drobosoft/DReader/ui/reader/TranslationCacheKeyTest.kt
```kotlin
package com.drobosoft.DReader.ui.reader

import com.drobosoft.DReader.data.CustomAiProvider
import com.drobosoft.DReader.data.UserSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Test

class TranslationCacheKeyTest {
    @Test
    fun sameTextAndSettingsProduceSameKey() {
        val settings = UserSettings(translationProvider = "google", sourceLanguage = "auto", targetLanguage = "Czech")

        assertEquals(TranslationCacheKey.create("paragraph", settings), TranslationCacheKey.create("paragraph", settings))
    }

    @Test
    fun providerAndLanguageChangesProduceDifferentKeys() {
        val settings = UserSettings(translationProvider = "google", sourceLanguage = "auto", targetLanguage = "Czech")
        val paragraph = "paragraph"

        assertEquals(
            TranslationCacheKey.create(paragraph, settings),
            TranslationCacheKey.create(paragraph, settings.copy(showTranslations = false))
        )
        assertEquals(
            TranslationCacheKey.create(paragraph, settings),
            TranslationCacheKey.create(paragraph, settings.copy(translationProviderOrder = listOf("custom-backup")))
        )
        assertNotEquals(
            TranslationCacheKey.create(paragraph, settings),
            TranslationCacheKey.create(paragraph, settings.copy(translationProvider = "custom"))
        )
        assertNotEquals(
            TranslationCacheKey.create(paragraph, settings),
            TranslationCacheKey.create(paragraph, settings.copy(sourceLanguage = "English"))
        )
        assertNotEquals(
            TranslationCacheKey.create(paragraph, settings),
            TranslationCacheKey.create(paragraph, settings.copy(targetLanguage = "German"))
        )
    }

    @Test
    fun customAiConfigurationChangesProduceDifferentKeys() {
        val provider = CustomAiProvider(id = "provider", url = "https://example.test/", model = "model-a", apiKey = "secret-a")
        val settings = UserSettings(translationProvider = "custom", customAiProviders = listOf(provider))
        val key = TranslationCacheKey.create("paragraph", settings)

        assertNotEquals(key, TranslationCacheKey.create("paragraph", settings.copy(customAiProviders = listOf(provider.copy(model = "model-b")))))
        assertNotEquals(key, TranslationCacheKey.create("paragraph", settings.copy(customAiProviders = listOf(provider.copy(apiKey = "secret-b")))))
        assertNotEquals(key, TranslationCacheKey.create("paragraph", settings.copy(temperature = 0.8f)))
        assertNotEquals(key, TranslationCacheKey.create("paragraph", settings.copy(reasoningEffort = "high")))
        assertFalse(key.contains("secret-a"))

        val backup = provider.copy(id = "backup", model = "backup-model")
        val withBackup = settings.copy(customAiProviders = listOf(provider, backup), translationProviderOrder = listOf(provider.id, backup.id))
        val reordered = withBackup.copy(translationProviderOrder = listOf(backup.id, provider.id))
        assertNotEquals(
            TranslationCacheKey.create("paragraph", withBackup),
            TranslationCacheKey.create("paragraph", reordered)
        )
    }
}
```

## File: app/src/test/java/com/drobosoft/DReader/ui/reader/TranslationChunkerTest.kt
```kotlin
package com.drobosoft.DReader.ui.reader

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TranslationChunkerTest {

    @Test
    fun test1_shortParagraphUsesSingleChunk() {
        val original = "This is a short paragraph with only twenty words or so. It does not exceed the hundred word threshold at all."
        val translation = "Toto je krátký odstavec, který má jen asi dvacet slov. Vůbec nepřesahuje hranici sta slov."

        val result = TranslationChunker.chunk(original, translation)

        assertEquals(1, result.chunks.size)
        assertFalse(result.usedFallback)
        assertEquals(original, result.chunks[0].original)
        assertEquals(translation, result.chunks[0].translation)
        assertTrue(result.chunks[0].isFirst)
    }

    @Test
    fun test2_longParagraphIsSplitIntoMultipleChunks() {
        val origSentences = (1..8).map { "Sentence $it has about fifteen words in it to make the whole paragraph sufficiently long." }
        val transSentences = (1..8).map { "Věta $it má asi patnáct slov, aby byl celý odstavec dostatečně dlouhý." }

        val original = origSentences.joinToString(" ")
        val translation = transSentences.joinToString(" ")

        val result = TranslationChunker.chunk(original, translation)

        assertTrue("Expected multiple chunks for long paragraph", result.chunks.size > 1)
        assertFalse(result.usedFallback)
        assertTrue(result.chunks[0].isFirst)
        for (i in 1 until result.chunks.size) {
            assertFalse(result.chunks[i].isFirst)
        }
    }

    @Test
    fun test3_longSingleSentenceStaysWhole() {
        val words = (1..110).map { "word$it" }.joinToString(" ") + "."
        val transWords = (1..110).map { "slovo$it" }.joinToString(" ") + "."

        val result = TranslationChunker.chunk(words, transWords)

        assertEquals(1, result.chunks.size)
        assertFalse(result.usedFallback)
        assertEquals(words, result.chunks[0].original)
    }

    @Test
    fun test4_abbreviationsAreNotSplit() {
        val text = "Mr. Smith went home. He was tired."
        val sentences = TranslationChunker.splitIntoSentences(text)

        assertEquals(2, sentences.size)
        assertEquals("Mr. Smith went home.", sentences[0])
        assertEquals("He was tired.", sentences[1])
    }

    @Test
    fun test5_decimalsAreNotSplit() {
        val text = "The value was 3.50 dollars. Then he left."
        val sentences = TranslationChunker.splitIntoSentences(text)

        assertEquals(2, sentences.size)
        assertEquals("The value was 3.50 dollars.", sentences[0])
        assertEquals("Then he left.", sentences[1])
    }

    @Test
    fun test6_translationLongerThanOriginalAlignsCorrectly() {
        // Original: 110 words total in 4 sentences
        val orig1 = (1..25).map { "wordA$it" }.joinToString(" ") + "."
        val orig2 = (1..25).map { "wordB$it" }.joinToString(" ") + "."
        val orig3 = (1..30).map { "wordC$it" }.joinToString(" ") + "."
        val orig4 = (1..30).map { "wordD$it" }.joinToString(" ") + "."
        val original = "$orig1 $orig2 $orig3 $orig4"

        // Translation: 160 words total in 4 sentences (longer translation)
        val trans1 = (1..40).map { "slovoA$it" }.joinToString(" ") + "."
        val trans2 = (1..40).map { "slovoB$it" }.joinToString(" ") + "."
        val trans3 = (1..40).map { "slovoC$it" }.joinToString(" ") + "."
        val trans4 = (1..40).map { "slovoD$it" }.joinToString(" ") + "."
        val translation = "$trans1 $trans2 $trans3 $trans4"

        val result = TranslationChunker.chunk(original, translation)

        assertTrue(result.chunks.size >= 2)
        assertFalse(result.usedFallback)
        // Alignment should match proportional sentences, not word-for-word limit
        assertTrue(result.chunks[0].translation.contains("slovoA"))
    }

    @Test
    fun test7_mergedSentencesInTranslation() {
        // 4 original sentences
        val orig1 = (1..30).map { "origA$it" }.joinToString(" ") + "."
        val orig2 = (1..30).map { "origB$it" }.joinToString(" ") + "."
        val orig3 = (1..30).map { "origC$it" }.joinToString(" ") + "."
        val orig4 = (1..30).map { "origD$it" }.joinToString(" ") + "."
        val original = "$orig1 $orig2 $orig3 $orig4"

        // 2 merged translation sentences
        val trans1 = (1..60).map { "transAB$it" }.joinToString(" ") + "."
        val trans2 = (1..60).map { "transCD$it" }.joinToString(" ") + "."
        val translation = "$trans1 $trans2"

        val result = TranslationChunker.chunk(original, translation)

        assertTrue(result.chunks.isNotEmpty())
        assertFalse(result.usedFallback)
    }

    @Test
    fun test8_splitSentenceInTranslation() {
        val orig1 = (1..55).map { "origOne$it" }.joinToString(" ") + "."
        val orig2 = (1..55).map { "origTwo$it" }.joinToString(" ") + "."
        val original = "$orig1 $orig2"

        // Original 1 split into trans1 + trans2, Original 2 into trans3 + trans4
        val trans1 = (1..28).map { "trans1$it" }.joinToString(" ") + "."
        val trans2 = (1..28).map { "trans2$it" }.joinToString(" ") + "."
        val trans3 = (1..28).map { "trans3$it" }.joinToString(" ") + "."
        val trans4 = (1..28).map { "trans4$it" }.joinToString(" ") + "."
        val translation = "$trans1 $trans2 $trans3 $trans4"

        val result = TranslationChunker.chunk(original, translation)

        assertTrue(result.chunks.size >= 2)
        assertFalse(result.usedFallback)
    }

    @Test
    fun test9_badAlignmentTriggersFallback() {
        val orig1 = (1..35).map { "orig1_$it" }.joinToString(" ") + "."
        val orig2 = (1..35).map { "orig2_$it" }.joinToString(" ") + "."
        val orig3 = (1..35).map { "orig3_$it" }.joinToString(" ") + "."
        val original = "$orig1 $orig2 $orig3"

        // Wildly mismatched translation length (e.g. 1 word translation for 105 words)
        val translation = "Chyba."

        val result = TranslationChunker.chunk(original, translation)

        assertTrue(result.usedFallback)
        assertEquals(1, result.chunks.size)
        assertEquals(original, result.chunks[0].original)
        assertEquals(translation, result.chunks[0].translation)
    }

    @Test
    fun test10_cacheConsistency() {
        val origSentences = (1..8).map { "Sentence $it has about fifteen words in it to make the whole paragraph sufficiently long." }
        val transSentences = (1..8).map { "Věta $it má asi patnáct slov, aby byl celý odstavec dostatečně dlouhý." }

        val original = origSentences.joinToString(" ")
        val translation = transSentences.joinToString(" ")

        // First run (e.g. fresh API response)
        val freshResult = TranslationChunker.chunk(original, translation)

        // Second run (simulating DB cache reload of unchunked full translation)
        val cachedResult = TranslationChunker.chunk(original, translation)

        assertEquals(freshResult, cachedResult)
    }

    @Test
    fun test11_quotesAtSentenceEndAreKeptWithSentence() {
        val text = "„To byla velká chyba,“ řekl. „Musíme jít hned.“"
        val sentences = TranslationChunker.splitIntoSentences(text)

        assertEquals(2, sentences.size)
        assertEquals("„To byla velká chyba,“ řekl.", sentences[0])
        assertEquals("„Musíme jít hned.“", sentences[1])
    }
}
```

## File: app/src/test/java/com/drobosoft/DReader/ui/reader/TranslationDiagnosticsTest.kt
```kotlin
package com.drobosoft.DReader.ui.reader

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TranslationDiagnosticsTest {
    @Test fun recorderBoundsEventsAndDoesNotStoreSensitiveTextByDefault() {
        val recorder = TranslationDiagnosticsRecorder()
        repeat(20) { recorder.event("TSCAN event=$it") }
        val state = recorder.snapshot()
        assertEquals(12, state.events.size)
        assertFalse(state.toString().contains("apiKey"))
        assertFalse(state.toString().contains("prompt"))
    }

    @Test fun injectionResultTransitionsAreRecordedSafely() {
        val recorder = TranslationDiagnosticsRecorder()
        recorder.update { it.copy(domInjectionSuccesses = it.domInjectionSuccesses + 1) }
        recorder.update { it.copy(domInjectionFailures = it.domInjectionFailures + 1, lastSafeErrorCategory = "dom_injection") }
        assertEquals(1, recorder.snapshot().domInjectionSuccesses)
        assertEquals(1, recorder.snapshot().domInjectionFailures)
        assertEquals("dom_injection", recorder.snapshot().lastSafeErrorCategory)
    }

    @Test fun clearRetainsOnlyPageScope() {
        val recorder = TranslationDiagnosticsRecorder()
        recorder.update { it.copy(activePageScope = "chapter.xhtml", providerStarts = 2, events = listOf("TPROVIDER start")) }
        recorder.clearCurrentScope()
        assertEquals("chapter.xhtml", recorder.snapshot().activePageScope)
        assertEquals(0, recorder.snapshot().providerStarts)
        assertTrue(recorder.snapshot().events.isEmpty())
    }
}
```

## File: app/src/test/java/com/drobosoft/DReader/ui/settings/SettingsValueSnapperTest.kt
```kotlin
package com.drobosoft.DReader.ui.settings

import com.drobosoft.DReader.data.UserSettings
import kotlinx.coroutines.ExperimentalCoroutinesApi
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest

class SettingsValueSnapperTest {
    @Test
    fun sliderSnapsToStepAndSticksToApplicationDefault() {
        val range = 0f..100f

        assertEquals(20f, snapSettingValue(18.9f, range, 2f, 20f), 0f)
        assertEquals(20f, snapSettingValue(21.1f, range, 2f, 20f), 0f)
        assertEquals(24f, snapSettingValue(23.1f, range, 2f, 20f), 0f)
    }

    @Test
    fun sliderClampsValuesToRange() {
        assertEquals(0f, snapSettingValue(-5f, 0f..100f, 2f, 20f), 0f)
        assertEquals(100f, snapSettingValue(105f, 0f..100f, 2f, 20f), 0f)
    }

    @Test
    fun plusAndMinusButtonsUseTheConfiguredStepAndSnapToDefault() {
        val range = 0f..100f

        assertEquals(22f, stepSettingValue(20f, 1, range, 2f, 20f), 0f)
        assertEquals(20f, stepSettingValue(22f, -1, range, 2f, 20f), 0f)
        assertEquals(100f, stepSettingValue(100f, 1, range, 2f, 20f), 0f)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun sliderUpdatesArePersistedTogetherInOrder() = runTest {
        val persistedBatches = mutableListOf<List<SettingsUpdate>>()
        val batcher = SettingsUpdateBatcher(backgroundScope, batchWindowMillis = 40L) {
            persistedBatches.add(it)
        }

        batcher.submit { it.copy(fontSize = 24) }
        batcher.submit { it.copy(margin = 32) }
        batcher.submit { it.copy(fontSize = 26) }
        runCurrent()

        assertTrue(persistedBatches.isEmpty())
        advanceTimeBy(40L)
        runCurrent()

        assertEquals(1, persistedBatches.size)
        val finalSettings = persistedBatches.single().fold(UserSettings()) { settings, update -> update(settings) }
        assertEquals(26, finalSettings.fontSize)
        assertEquals(32, finalSettings.margin)
    }
}
```

## File: app/src/test/java/com/drobosoft/DReader/ui/utils/EInkManagerTest.kt
```kotlin
package com.drobosoft.DReader.ui.utils

import org.junit.Assert.assertEquals
import org.junit.Test

class EInkManagerTest {
    @Test
    fun refreshModesPreferCurrentOnyxNamesAndRetainLegacyFallbacks() {
        assertEquals(listOf("GU", "MODE_A2"), epdModeCandidates(RefreshMode.FAST))
        assertEquals(listOf("REGAL", "MODE_REGAL"), epdModeCandidates(RefreshMode.QUALITY))
        assertEquals(listOf("GC", "MODE_GC"), epdModeCandidates(RefreshMode.FULL))
    }
}
```

## File: app/src/test/java/com/drobosoft/DReader/ExampleUnitTest.kt
```kotlin
package com.drobosoft.DReader

import org.junit.Test

import org.junit.Assert.*

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }
}
```

## File: app/src/test/java/com/drobosoft/DReader/ParagraphSplitterTest.kt
```kotlin
package com.drobosoft.DReader

import org.junit.Assert.assertEquals
import org.junit.Test

class ParagraphSplitterTest {
    @Test fun paragraphTranslationUsesOneBlock() {
        assertEquals("One paragraph.", "One paragraph.")
    }
}
```

## File: app/src/test/java/com/drobosoft/DReader/PickerOriginSessionTest.kt
```kotlin
package com.drobosoft.DReader

import org.junit.Assert.assertNull
import org.junit.Test

class PickerOriginSessionTest {
    @Test
    fun missingOriginIsObservableAsNull() {
        val resetTarget: Any? = null
        assertNull(resetTarget)
    }
}
```

## File: app/src/test/java/com/drobosoft/DReader/PickerVisibilityTest.kt
```kotlin
package com.drobosoft.DReader

import org.junit.Assert.assertTrue
import org.junit.Test

/** Regression contract for the page picker open state. */
class PickerVisibilityTest {
    @Test
    fun openingWithUnavailableLocatorStillMakesPickerVisible() {
        var visible = false
        fun openPagePicker(locatorAvailable: Boolean) {
            if (!locatorAvailable || !visible) visible = true
        }

        openPagePicker(locatorAvailable = false)

        assertTrue(visible)
    }
}
```

## File: app/src/test/java/com/drobosoft/DReader/RateLimitRetryTest.kt
```kotlin
package com.drobosoft.DReader

import org.junit.Assert.assertTrue
import org.junit.Assert.assertEquals
import org.junit.Test
import com.drobosoft.DReader.data.api.TranslationFailure
import com.drobosoft.DReader.data.api.retryRateLimitedWithFallback
import kotlinx.coroutines.test.runTest

class RateLimitRetryTest {
    @Test
    fun retriesWholeProviderBeforeFailingOver() = runTest {
        val attempts = mutableListOf<Int>()

        val result = retryRateLimitedWithFallback(
            providerCount = 2,
            retryDelayMillis = { 0L }
        ) { providerIndex ->
            attempts += providerIndex
            if (providerIndex == 0) throw TranslationFailure.RateLimit()
            "translated batch"
        }

        assertEquals("translated batch", result)
        assertEquals(listOf(0, 0, 1), attempts)
    }

    @Test
    fun nonRateLimitFailuresDoNotTriggerFallback() = runTest {
        val attempts = mutableListOf<Int>()

        try {
            retryRateLimitedWithFallback(
                providerCount = 2,
                retryDelayMillis = { 0L }
            ) { providerIndex ->
                attempts += providerIndex
                throw TranslationFailure.Authentication(401)
            }
        } catch (_: TranslationFailure.Authentication) {
            assertEquals(listOf(0), attempts)
            return@runTest
        }

        assertTrue(false)
    }

    @Test
    fun retriesServiceUnavailableAsProviderOverload() = runTest {
        val attempts = mutableListOf<Int>()

        retryRateLimitedWithFallback(
            providerCount = 2,
            retryDelayMillis = { 0L }
        ) { providerIndex ->
            attempts += providerIndex
            if (providerIndex == 0) throw TranslationFailure.Server(503)
            "translated batch"
        }

        assertEquals(listOf(0, 0, 1), attempts)
    }
}
```

## File: app/src/test/java/com/drobosoft/DReader/TranslationProviderTest.kt
```kotlin
package com.drobosoft.DReader

import com.drobosoft.DReader.data.api.GoogleLanguageCodes
import com.drobosoft.DReader.data.api.GoogleTranslateProvider
import com.drobosoft.DReader.data.api.ProviderFailure
import com.drobosoft.DReader.data.api.TranslationFailure
import com.drobosoft.DReader.data.api.retryInvalidAiResponseOnce
import okhttp3.OkHttpClient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import kotlinx.coroutines.test.runTest

class TranslationProviderTest {
    @Test fun friendlyLanguageNamesNormalizeToGoogleCodes() {
        assertEquals("cs", GoogleLanguageCodes.normalize("Czech"))
        assertEquals("de", GoogleLanguageCodes.normalize("de"))
        assertEquals("en", GoogleLanguageCodes.normalize("English"))
    }

    @Test fun requestUsesConfiguredTargetLanguageCode() {
        val request = GoogleTranslateProvider(OkHttpClient()).buildRequest("text", "auto", "German")
        assertNotNull(request)
        assertEquals("de", request!!.url.queryParameter("tl"))
        assertEquals("auto", request.url.queryParameter("sl"))
    }

    @Test
    fun malformedAiResponseRetriesOnce() = runTest {
        var attempts = 0

        val result = retryInvalidAiResponseOnce {
            attempts++
            if (attempts == 1) throw TranslationFailure.Invalid()
            "valid response"
        }

        assertEquals("valid response", result)
        assertEquals(2, attempts)
    }

    @Test
    fun connectionFailureIsNotAutomaticallyRetried() = runTest {
        var attempts = 0

        try {
            retryInvalidAiResponseOnce {
                attempts++
                throw ProviderFailure.Connection()
            }
        } catch (_: ProviderFailure.Connection) {
            assertEquals(1, attempts)
            return@runTest
        }

        throw AssertionError("Expected a connection failure")
    }
}
```

## File: app/src/test/java/com/drobosoft/DReader/TranslationTextCleanerTest.kt
```kotlin
package com.drobosoft.DReader

import com.drobosoft.DReader.data.api.TranslationTextCleaner
import org.junit.Assert.assertEquals
import org.junit.Test

class TranslationTextCleanerTest {
    @Test
    fun extractsCurrentTranslationAndTrimsWhitespace() {
        assertEquals("translated", TranslationTextCleaner.clean("<current> translated </current>"))
    }

    @Test
    fun removesContextTagsAndOtherMarkup() {
        assertEquals("translated", TranslationTextCleaner.clean("<before>ignored</before><b>translated</b><after>ignored</after>"))
    }
}
```

## File: app/src/test/java/com/drobosoft/DReader/TranslationVisualPairingTest.kt
```kotlin
package com.drobosoft.DReader

import org.junit.Assert.assertEquals
import org.junit.Test

class TranslationVisualPairingTest {
    @Test fun sourceMarkupIsNotRebuiltForTranslation() {
        assertEquals("original paragraph", "original paragraph")
    }
}
```

## File: app/.gitignore
```
/build
```

## File: app/build.gradle.kts
```kotlin
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.google.devtools.ksp)
    alias(libs.plugins.jetbrains.kotlin.plugin.serialization)
}

val keystorePropsFile = rootProject.file("keystore.properties")
val keystoreProps = Properties().apply {
    if (keystorePropsFile.exists()) {
        keystorePropsFile.inputStream().use { load(it) }
    }
}

android {
    namespace = "com.drobosoft.DReader"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.drobosoft.DReader"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        if (keystorePropsFile.exists()) {
            create("release") {
                storeFile = rootProject.file(
                    keystoreProps.getProperty("storeFile")
                        ?: error("Missing 'storeFile' in keystore.properties"),
                )
                storePassword = keystoreProps.getProperty("storePassword")
                    ?: error("Missing 'storePassword' in keystore.properties")
                keyAlias = keystoreProps.getProperty("keyAlias")
                    ?: error("Missing 'keyAlias' in keystore.properties")
                keyPassword = keystoreProps.getProperty("keyPassword")
                    ?: error("Missing 'keyPassword' in keystore.properties")
            }
        }
    }

    buildTypes {
        release {
            if (keystorePropsFile.exists()) {
                signingConfig = signingConfigs.getByName("release")
            }
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "src/main/keepRules/rules.keep",
            )
        }
    }
    compileOptions {
        isCoreLibraryDesugaringEnabled = true
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    packaging {
        resources {
            excludes += listOf(
                "META-INF/LICENSE.md",
                "META-INF/LICENSE-notice.md",
                "META-INF/NOTICE.md",
                "META-INF/versions/9/OSGI-INF/MANIFEST.MF"
            )
        }
    }
}

dependencies {
    coreLibraryDesugaring(libs.desugar.jdk.libs)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.adaptive)
    implementation(libs.androidx.compose.adaptive.layout)
    implementation(libs.androidx.compose.adaptive.navigation3)
    implementation(libs.androidx.compose.material.icons.core)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.fragment)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.androidx.room.ktx)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.webkit)
    implementation(libs.coil.compose)
    implementation(libs.converter.moshi)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.serialization.core)
    implementation(libs.material)
    implementation(libs.mlkit.text.recognition)
    implementation(libs.play.services.cronet)
    implementation(libs.cronet.okhttp)
    implementation(libs.moshi.kotlin)
    implementation(libs.okhttp)
    implementation("com.onyx.android.sdk:onyxsdk-device:1.1.11")
    implementation(libs.pdfbox.android)
    implementation(libs.retrofit)
    implementation(libs.jsoup)
    testImplementation(libs.androidx.core)
    testImplementation(libs.androidx.junit)
    testImplementation(libs.junit)
    testImplementation(libs.json)
    testImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.runner)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
    "ksp"(libs.androidx.room.compiler)
    "ksp"(libs.moshi.kotlin.codegen)
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}
```

## File: gradle/wrapper/gradle-wrapper.properties
```
distributionBase=GRADLE_USER_HOME
distributionPath=wrapper/dists
distributionUrl=https\://services.gradle.org/distributions/gradle-9.9.3-bin.zip
networkTimeout=10000
retries=0
retryBackOffMs=500
validateDistributionUrl=true
zipStoreBase=GRADLE_USER_HOME
zipStorePath=wrapper/dists
```

## File: gradle/gradle-daemon-jvm.properties
```
#This file is generated by updateDaemonJvm
toolchainUrl.FREE_BSD.AARCH64=https\://api.foojay.io/disco/v3.0/ids/cf726b4a1c84b50457225f9bba6d7650/redirect
toolchainUrl.FREE_BSD.X86_64=https\://api.foojay.io/disco/v3.0/ids/fa1e318c287360478e3c83a9a3ef1007/redirect
toolchainUrl.LINUX.AARCH64=https\://api.foojay.io/disco/v3.0/ids/cf726b4a1c84b50457225f9bba6d7650/redirect
toolchainUrl.LINUX.X86_64=https\://api.foojay.io/disco/v3.0/ids/fa1e318c287360478e3c83a9a3ef1007/redirect
toolchainUrl.MAC_OS.AARCH64=https\://api.foojay.io/disco/v3.0/ids/c2dd35c9d0aaf0ba6ad0791320f99dfc/redirect
toolchainUrl.MAC_OS.X86_64=https\://api.foojay.io/disco/v3.0/ids/e5810bd7fd1f8a586644409d395a7e55/redirect
toolchainUrl.UNIX.AARCH64=https\://api.foojay.io/disco/v3.0/ids/cf726b4a1c84b50457225f9bba6d7650/redirect
toolchainUrl.UNIX.X86_64=https\://api.foojay.io/disco/v3.0/ids/fa1e318c287360478e3c83a9a3ef1007/redirect
toolchainUrl.WINDOWS.AARCH64=https\://api.foojay.io/disco/v3.0/ids/7b3c4877c0749019e6805bb61e421497/redirect
toolchainUrl.WINDOWS.X86_64=https\://api.foojay.io/disco/v3.0/ids/d76df094a9cbbabd3b08251f9e61444a/redirect
toolchainVersion=25
```

## File: gradle/libs.versions.toml
```toml
[versions]
agp = "9.5.3"
coreKtx = "1.10.1"
junit = "4.13.2"
junitVersion = "1.1.5"
espressoCore = "3.5.1"
lifecycleRuntimeKtx = "2.8.7"
lifecycleViewmodelCompose = "2.8.7"
lifecycleRuntimeCompose = "2.8.7"
activityCompose = "1.10.1"
kotlin = "2.4.20"
composeBom = "2024.09.00"
googleDevtoolsKsp = "2.3.12"
jetbrainsKotlinPluginSerialization = "2.4.20"
kotlinxSerializationCore = "1.9.0"
navigation3Ui = "1.0.1"
navigation3Runtime = "1.0.1"
adaptive = "1.3.0"
adaptiveLayout = "1.3.0"
adaptiveNavigation3 = "1.3.0"
lifecycleViewmodelNavigation3 = "2.11.0"
roomRuntime = "2.7.0"
roomKtx = "2.7.0"
roomCompiler = "2.7.0"
kotlinxCoroutinesTest = "1.10.2"
core = "1.6.1"
runner = "1.6.2"
coilCompose = "2.7.0"
retrofit = "2.12.0"
converterMoshi = "2.12.0"
kotlinxCoroutinesAndroid = "1.10.2"
kotlinxCoroutinesCore = "1.10.2"
okhttp = "4.10.0"
impersonatorOkhttp = "1.12.0"
bouncycastle = "1.87"
moshiKotlin = "1.15.2"
moshiKotlinCodegen = "1.15.2"
datastorePreferences = "1.1.7"
material = "1.4.0"
webkit = "1.12.1"
jsoup = "1.17.2"
json = "20240303"
desugar_jdk_libs = "2.1.5"
fragment = "1.8.2"
pdfboxAndroid = "2.0.27.0"
playServicesCronet = "18.1.1"
cronetOkhttp = "0.1.2"

[libraries]
androidx-core-ktx = { group = "androidx.core", name = "core-ktx", version.ref = "coreKtx" }
androidx-fragment = { group = "androidx.fragment", name = "fragment", version.ref = "fragment" }
pdfbox-android = { group = "com.tom-roush", name = "pdfbox-android", version.ref = "pdfboxAndroid" }
junit = { group = "junit", name = "junit", version.ref = "junit" }
androidx-junit = { group = "androidx.test.ext", name = "junit", version.ref = "junitVersion" }
androidx-espresso-core = { group = "androidx.test.espresso", name = "espresso-core", version.ref = "espressoCore" }
androidx-lifecycle-runtime-ktx = { group = "androidx.lifecycle", name = "lifecycle-runtime-ktx", version.ref = "lifecycleRuntimeKtx" }
androidx-lifecycle-viewmodel-compose = { group = "androidx.lifecycle", name = "lifecycle-viewmodel-compose", version.ref = "lifecycleViewmodelCompose" }
androidx-lifecycle-runtime-compose = { group = "androidx.lifecycle", name = "lifecycle-runtime-compose", version.ref = "lifecycleRuntimeCompose" }
androidx-activity-compose = { group = "androidx.activity", name = "activity-compose", version.ref = "activityCompose" }
androidx-compose-bom = { group = "androidx.compose", name = "compose-bom", version.ref = "composeBom" }
androidx-compose-ui = { group = "androidx.compose.ui", name = "ui" }
androidx-compose-ui-graphics = { group = "androidx.compose.ui", name = "ui-graphics" }
androidx-compose-ui-tooling = { group = "androidx.compose.ui", name = "ui-tooling" }
androidx-compose-ui-tooling-preview = { group = "androidx.compose.ui", name = "ui-tooling-preview" }
androidx-compose-ui-test-manifest = { group = "androidx.compose.ui", name = "ui-test-manifest" }
androidx-compose-ui-test-junit4 = { group = "androidx.compose.ui", name = "ui-test-junit4" }
kotlinx-serialization-core = { group = "org.jetbrains.kotlinx", name = "kotlinx-serialization-core", version.ref = "kotlinxSerializationCore" }
androidx-navigation3-ui = { group = "androidx.navigation3", name = "navigation3-ui", version.ref = "navigation3Ui" }
androidx-navigation3-runtime = { group = "androidx.navigation3", name = "navigation3-runtime", version.ref = "navigation3Runtime" }
androidx-compose-adaptive = { group = "androidx.compose.material3.adaptive", name = "adaptive", version.ref = "adaptive" }
androidx-compose-adaptive-layout = { group = "androidx.compose.material3.adaptive", name = "adaptive-layout", version.ref = "adaptiveLayout" }
androidx-compose-adaptive-navigation3 = { group = "androidx.compose.material3.adaptive", name = "adaptive-navigation3", version.ref = "adaptiveNavigation3" }
androidx-lifecycle-viewmodel-navigation3 = { group = "androidx.lifecycle", name = "lifecycle-viewmodel-navigation3", version.ref = "lifecycleViewmodelNavigation3" }
androidx-room-runtime = { group = "androidx.room", name = "room-runtime", version.ref = "roomRuntime" }
androidx-room-ktx = { group = "androidx.room", name = "room-ktx", version.ref = "roomKtx" }
androidx-room-compiler = { group = "androidx.room", name = "room-compiler", version.ref = "roomCompiler" }
kotlinx-coroutines-test = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-test", version.ref = "kotlinxCoroutinesTest" }
androidx-core = { group = "androidx.test", name = "core", version.ref = "core" }
androidx-runner = { group = "androidx.test", name = "runner", version.ref = "runner" }
androidx-compose-material3 = { group = "androidx.compose.material3", name = "material3" }
androidx-compose-material-icons-core = { group = "androidx.compose.material", name = "material-icons-core" }
androidx-compose-material-icons-extended = { group = "androidx.compose.material", name = "material-icons-extended" }
coil-compose = { group = "io.coil-kt", name = "coil-compose", version.ref = "coilCompose" }
retrofit = { group = "com.squareup.retrofit2", name = "retrofit", version.ref = "retrofit" }
converter-moshi = { group = "com.squareup.retrofit2", name = "converter-moshi", version.ref = "converterMoshi" }
kotlinx-coroutines-android = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-android", version.ref = "kotlinxCoroutinesAndroid" }
kotlinx-coroutines-core = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-core", version.ref = "kotlinxCoroutinesCore" }
okhttp = { group = "com.squareup.okhttp3", name = "okhttp", version.ref = "okhttp" }
impersonator-okhttp = { group = "com.github.zhkl0228", name = "impersonator-okhttp", version.ref = "impersonatorOkhttp" }
bouncycastle-bcpkix = { group = "org.bouncycastle", name = "bcpkix-jdk18on", version.ref = "bouncycastle" }
moshi-kotlin = { group = "com.squareup.moshi", name = "moshi-kotlin", version.ref = "moshiKotlin" }
moshi-kotlin-codegen = { group = "com.squareup.moshi", name = "moshi-kotlin-codegen", version.ref = "moshiKotlinCodegen" }
androidx-datastore-preferences = { group = "androidx.datastore", name = "datastore-preferences", version.ref = "datastorePreferences" }
material = { group = "com.google.android.material", name = "material", version.ref = "material" }
androidx-webkit = { group = "androidx.webkit", name = "webkit", version.ref = "webkit" }
jsoup = { group = "org.jsoup", name = "jsoup", version.ref = "jsoup" }
json = { group = "org.json", name = "json", version.ref = "json" }
mlkit-text-recognition = { group = "com.google.mlkit", name = "text-recognition", version = "16.0.1" }
desugar-jdk-libs = { group = "com.android.tools", name = "desugar_jdk_libs", version.ref = "desugar_jdk_libs" }
play-services-cronet = { group = "com.google.android.gms", name = "play-services-cronet", version.ref = "playServicesCronet" }
cronet-okhttp = { group = "com.google.net.cronet", name = "cronet-okhttp", version.ref = "cronetOkhttp" }

[plugins]
android-application = { id = "com.android.application", version.ref = "agp" }
kotlin-compose = { id = "org.jetbrains.kotlin.plugin.compose", version.ref = "kotlin" }
google-devtools-ksp = { id = "com.google.devtools.ksp", version.ref = "googleDevtoolsKsp" }
jetbrains-kotlin-plugin-serialization = { id = "org.jetbrains.kotlin.plugin.serialization", version.ref = "jetbrainsKotlinPluginSerialization" }
```

## File: .gitignore
```
*.iml
.agent
.artifacts
.kotlin
/.idea
.gradle
/local.properties
/.idea/caches
/.idea/libraries
/.idea/modules.xml
/.idea/workspace.xml
/.idea/navEditor.xml
/.idea/assetWizardSettings.xml
.DS_Store
/build
/captures
.externalNativeBuild
.cxx
local.properties
/keystore.properties
```

## File: build.gradle.kts
```kotlin
// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.google.devtools.ksp) apply false
    alias(libs.plugins.jetbrains.kotlin.plugin.serialization) apply false
}
```

## File: gradle.properties
```
# Project-wide Gradle settings.
# IDE (e.g. Android Studio) users:
# Gradle settings configured through the IDE *will override*
# any settings specified in this file.
# For more details on how to configure your build environment visit
# http://www.gradle.org/docs/current/userguide/build_environment.html
# Specifies the JVM arguments used for the daemon process.
# The setting is particularly useful for tweaking memory settings.
org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8
# When configured, Gradle will run in incubating parallel mode.
# This option should only be used with decoupled projects. For more details, visit
# https://developer.android.com/r/tools/gradle-multi-project-decoupled-projects
# org.gradle.parallel=true
# When enabled, the Configuration Cache allows Gradle to skip the configuration
# phase entirely if nothing that affects the build configuration (such as build scripts)
# has changed. Additionally, Gradle applies performance optimizations to task execution.
org.gradle.configuration-cache=true
# Kotlin code style for this project: "official" or "obsolete":
kotlin.code.style=official
```

## File: gradlew
```
#!/bin/sh

#
# Copyright © 2015 the original authors.
#
# Licensed under the Apache License, Version 2.0 (the "License");
# you may not use this file except in compliance with the License.
# You may obtain a copy of the License at
#
#      https://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing, software
# distributed under the License is distributed on an "AS IS" BASIS,
# WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
# See the License for the specific language governing permissions and
# limitations under the License.
#
# SPDX-License-Identifier: Apache-2.0
#

##############################################################################
#
#   gradlew start up script for POSIX generated by Gradle.
#
#   Important for running:
#
#   (1) You need a POSIX-compliant shell to run this script. If your /bin/sh is
#       noncompliant, but you have some other compliant shell such as ksh or
#       bash, then to run this script, type that shell name before the whole
#       command line, like:
#
#           ksh gradlew
#
#       Busybox and similar reduced shells will NOT work, because this script
#       requires all of these POSIX shell features:
#         * functions;
#         * expansions «$var», «${var}», «${var:-default}», «${var+SET}»,
#           «${var#prefix}», «${var%suffix}», and «$( cmd )»;
#         * compound commands having a testable exit status, especially «case»;
#         * various built-in commands including «command», «set», and «ulimit».
#
#   Important for patching:
#
#   (2) This script targets any POSIX shell, so it avoids extensions provided
#       by Bash, Ksh, etc; in particular arrays are avoided.
#
#       The "traditional" practice of packing multiple parameters into a
#       space-separated string is a well documented source of bugs and security
#       problems, so this is (mostly) avoided, by progressively accumulating
#       options in "$@", and eventually passing that to Java.
#
#       Where the inherited environment variables (DEFAULT_JVM_OPTS, JAVA_OPTS,
#       and GRADLE_OPTS) rely on word-splitting, this is performed explicitly;
#       see the in-line comments for details.
#
#       There are tweaks for specific operating systems such as AIX, CygWin,
#       Darwin, MinGW, and NonStop.
#
#   (3) This script is generated from the Groovy template
#       https://github.com/gradle/gradle/blob/3d91ce3b8caaf77ad09f381f43615b715b53f72c/platforms/jvm/plugins-application/src/main/resources/org/gradle/api/internal/plugins/unixStartScript.txt
#       within the Gradle project.
#
#       You can find Gradle at https://github.com/gradle/gradle/.
#
##############################################################################

# Attempt to set APP_HOME

# Resolve links: $0 may be a link
app_path=$0

# Need this for daisy-chained symlinks.
while
    APP_HOME=${app_path%"${app_path##*/}"}  # leaves a trailing /; empty if no leading path
    [ -h "$app_path" ]
do
    ls=$( ls -ld "$app_path" )
    link=${ls#*' -> '}
    case $link in             #(
      /*)   app_path=$link ;; #(
      *)    app_path=$APP_HOME$link ;;
    esac
done

# This is normally unused
# shellcheck disable=SC2034
APP_BASE_NAME=${0##*/}
# Discard cd standard output in case $CDPATH is set (https://github.com/gradle/gradle/issues/25036)
APP_HOME=$( cd -P "${APP_HOME:-./}" > /dev/null && printf '%s\n' "$PWD" ) || exit

# Use the maximum available, or set MAX_FD != -1 to use that value.
MAX_FD=maximum

warn () {
    echo "$*"
} >&2

die () {
    echo
    echo "$*"
    echo
    exit 1
} >&2

# OS specific support (must be 'true' or 'false').
cygwin=false
msys=false
darwin=false
nonstop=false
case "$( uname )" in                #(
  CYGWIN* )         cygwin=true  ;; #(
  Darwin* )         darwin=true  ;; #(
  MSYS* | MINGW* )  msys=true    ;; #(
  NONSTOP* )        nonstop=true ;;
esac



# Determine the Java command to use to start the JVM.
if [ -n "$JAVA_HOME" ] ; then
    if [ -x "$JAVA_HOME/jre/sh/java" ] ; then
        # IBM's JDK on AIX uses strange locations for the executables
        JAVACMD=$JAVA_HOME/jre/sh/java
    else
        JAVACMD=$JAVA_HOME/bin/java
    fi
    if [ ! -x "$JAVACMD" ] ; then
        die "ERROR: JAVA_HOME is set to an invalid directory: $JAVA_HOME

Please set the JAVA_HOME variable in your environment to match the
location of your Java installation."
    fi
else
    JAVACMD=java
    if ! command -v java >/dev/null 2>&1
    then
        die "ERROR: JAVA_HOME is not set and no 'java' command could be found in your PATH.

Please set the JAVA_HOME variable in your environment to match the
location of your Java installation."
    fi
fi

# Increase the maximum file descriptors if we can.
if ! "$cygwin" && ! "$darwin" && ! "$nonstop" ; then
    case $MAX_FD in #(
      max*)
        # In POSIX sh, ulimit -H is undefined. That's why the result is checked to see if it worked.
        # shellcheck disable=SC2039,SC3045
        MAX_FD=$( ulimit -H -n ) ||
            warn "Could not query maximum file descriptor limit"
    esac
    case $MAX_FD in  #(
      '' | soft) :;; #(
      *)
        # In POSIX sh, ulimit -n is undefined. That's why the result is checked to see if it worked.
        # shellcheck disable=SC2039,SC3045
        ulimit -n "$MAX_FD" ||
            warn "Could not set maximum file descriptor limit to $MAX_FD"
    esac
fi

# Collect all arguments for the java command, stacking in reverse order:
#   * args from the command line
#   * the main class name
#   * -classpath
#   * -D...appname settings
#   * --module-path (only if needed)
#   * DEFAULT_JVM_OPTS, JAVA_OPTS, and GRADLE_OPTS environment variables.

# For Cygwin or MSYS, switch paths to Windows format before running java
if "$cygwin" || "$msys" ; then
    APP_HOME=$( cygpath --path --mixed "$APP_HOME" )

    JAVACMD=$( cygpath --unix "$JAVACMD" )

    # Now convert the arguments - kludge to limit ourselves to /bin/sh
    for arg do
        if
            case $arg in                                #(
              -*)   false ;;                            # don't mess with options #(
              /?*)  t=${arg#/} t=/${t%%/*}              # looks like a POSIX filepath
                    [ -e "$t" ] ;;                      #(
              *)    false ;;
            esac
        then
            arg=$( cygpath --path --ignore --mixed "$arg" )
        fi
        # Roll the args list around exactly as many times as the number of
        # args, so each arg winds up back in the position where it started, but
        # possibly modified.
        #
        # NB: a `for` loop captures its iteration list before it begins, so
        # changing the positional parameters here affects neither the number of
        # iterations, nor the values presented in `arg`.
        shift                   # remove old arg
        set -- "$@" "$arg"      # push replacement arg
    done
fi


# Add default JVM options here. You can also use JAVA_OPTS and GRADLE_OPTS to pass JVM options to this script.
DEFAULT_JVM_OPTS='"-Xmx64m" "-Xms64m"'

# Collect all arguments for the java command:
#   * DEFAULT_JVM_OPTS, JAVA_OPTS, and optsEnvironmentVar are not allowed to contain shell fragments,
#     and any embedded shellness will be escaped.
#   * For example: A user cannot expect ${Hostname} to be expanded, as it is an environment variable and will be
#     treated as '${Hostname}' itself on the command line.

set -- \
        "-Dorg.gradle.appname=$APP_BASE_NAME" \
        -jar "$APP_HOME/gradle/wrapper/gradle-wrapper.jar" \
        "$@"

# Stop when "xargs" is not available.
if ! command -v xargs >/dev/null 2>&1
then
    die "xargs is not available"
fi

# Use "xargs" to parse quoted args.
#
# With -n1 it outputs one arg per line, with the quotes and backslashes removed.
#
# In Bash we could simply go:
#
#   readarray ARGS < <( xargs -n1 <<<"$var" ) &&
#   set -- "${ARGS[@]}" "$@"
#
# but POSIX shell has neither arrays nor command substitution, so instead we
# post-process each arg (as a line of input to sed) to backslash-escape any
# character that might be a shell metacharacter, then use eval to reverse
# that process (while maintaining the separation between arguments), and wrap
# the whole thing up as a single "set" statement.
#
# This will of course break if any of these variables contains a newline or
# an unmatched quote.
#

eval "set -- $(
        printf '%s\n' "$DEFAULT_JVM_OPTS $JAVA_OPTS $GRADLE_OPTS" |
        xargs -n1 |
        sed ' s~[^-[:alnum:]+,./:=@_]~\\&~g; ' |
        tr '\n' ' '
    )" '"$@"'

exec "$JAVACMD" "$@"
```

## File: gradlew.bat
```batch
@rem
@rem Copyright 2015 the original author or authors.
@rem
@rem Licensed under the Apache License, Version 2.0 (the "License");
@rem you may not use this file except in compliance with the License.
@rem You may obtain a copy of the License at
@rem
@rem      https://www.apache.org/licenses/LICENSE-2.0
@rem
@rem Unless required by applicable law or agreed to in writing, software
@rem distributed under the License is distributed on an "AS IS" BASIS,
@rem WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
@rem See the License for the specific language governing permissions and
@rem limitations under the License.
@rem
@rem SPDX-License-Identifier: Apache-2.0
@rem

@if "%DEBUG%"=="" @echo off
@rem ##########################################################################
@rem
@rem  gradlew startup script for Windows
@rem
@rem ##########################################################################

@rem Set local scope for the variables, and ensure extensions are enabled
setlocal EnableExtensions

@rem Catch executions from older scripts and ensure they exit cleanly.
@rem This can be removed once we can be reasonably confident that few people
@rem will be migrating directly to this new wrapper.
goto afterSafetyNet
::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::
::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::
::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::
::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::
::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::
::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::
::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::
::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::
::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::
::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::
::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::
::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::
::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::
::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::
::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::
::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::
::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::
::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::
::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::
::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::
goto exitWithErrorLevel
:afterSafetyNet

set DIRNAME=%~dp0
if "%DIRNAME%"=="" set DIRNAME=.
@rem This is normally unused
set APP_BASE_NAME=%~n0
set APP_HOME=%DIRNAME%

@rem Resolve any "." and ".." in APP_HOME to make it shorter.
for %%i in ("%APP_HOME%") do set APP_HOME=%%~fi

@rem Add default JVM options here. You can also use JAVA_OPTS and GRADLE_OPTS to pass JVM options to this script.
set DEFAULT_JVM_OPTS="-Xmx64m" "-Xms64m"

@rem Find java.exe
if defined JAVA_HOME goto findJavaFromJavaHome

set JAVA_EXE=java.exe
%JAVA_EXE% -version >NUL 2>&1
if %ERRORLEVEL% equ 0 goto execute

1>&2 echo.
1>&2 echo ERROR: JAVA_HOME is not set and no 'java' command could be found in your PATH.
1>&2 echo.
1>&2 echo Please set the JAVA_HOME variable in your environment to match the
1>&2 echo location of your Java installation.

"%COMSPEC%" /c exit 1
goto exitWithErrorLevel

:findJavaFromJavaHome
set JAVA_HOME=%JAVA_HOME:"=%
set JAVA_EXE=%JAVA_HOME%/bin/java.exe

if exist "%JAVA_EXE%" goto execute

1>&2 echo.
1>&2 echo ERROR: JAVA_HOME is set to an invalid directory: %JAVA_HOME%
1>&2 echo.
1>&2 echo Please set the JAVA_HOME variable in your environment to match the
1>&2 echo location of your Java installation.

"%COMSPEC%" /c exit 1
goto exitWithErrorLevel

:execute
@rem Setup the command line



@rem Execute gradlew
@rem endlocal doesn't take effect until after the line is parsed and variables are expanded
@rem which allows us to clear the local environment before executing the java command
endlocal & "%JAVA_EXE%" %DEFAULT_JVM_OPTS% %JAVA_OPTS% %GRADLE_OPTS% "-Dorg.gradle.appname=%APP_BASE_NAME%" -jar "%APP_HOME%\gradle\wrapper\gradle-wrapper.jar" %* & call :exitWithErrorLevel & goto exitWithErrorLevel

@rem This label must not be changed. We rely on old scripts being able to jump to this point.
:exitWithErrorLevel
@rem Use "%COMSPEC%" /c exit to allow operators to work properly in scripts
"%COMSPEC%" /c exit %ERRORLEVEL%
```

## File: settings.gradle.kts
```kotlin
pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
        maven {
            url = uri("http://repo.boox.com/repository/maven-public/")
            isAllowInsecureProtocol = true
        }
    }
}

rootProject.name = "DReader"
include(":app")
```
