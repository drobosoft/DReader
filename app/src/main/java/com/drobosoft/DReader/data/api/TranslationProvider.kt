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

class DeepLOfficialEndpointProvider(
    private val serverUrl: String,
    private val apiKey: String,
    private val client: Call.Factory = deepLHttpClient
) : TranslationProvider {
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
        if (serverUrl.isBlank()) {
            val provider = DeepLOneshotProvider(proToken = apiKey.takeIf { it.isNotBlank() }, client = client)
            return@withContext provider.translateBatch(texts, sourceLanguage, targetLanguage, reasoningEffort)
        }

        val payload = JSONObject().apply {
            put("text", JSONArray(texts))
            put("target_lang", DeepLOneshotProvider.normalizeLang(targetLanguage) ?: targetLanguage)
            DeepLOneshotProvider.normalizeLang(sourceLanguage)?.let { put("source_lang", it) }
        }
        val body = payload.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
        val reqBuilder = Request.Builder()
            .url(serverUrl)
            .header("Content-Type", "application/json")
            .post(body)
        if (apiKey.isNotBlank()) {
            reqBuilder.header("Authorization", "Bearer $apiKey")
        }
        val request = reqBuilder.build()
        try {
            client.newCall(request).execute().use { response ->
                if (response.code == 429) throw ProviderFailure.RateLimit(response.header("Retry-After"))
                if (response.code in 400..499) throw ProviderFailure.Authentication(response.code)
                if (response.code in 500..599) throw ProviderFailure.Server(response.code)
                if (!response.isSuccessful) throw ProviderFailure.Unknown("DeepL HTTP Error: ${response.code}")

                val respStr = response.body?.string().orEmpty()
                val respJson = JSONObject(respStr)
                val translations = respJson.optJSONArray("translations") ?: run {
                    val single = respJson.optString("data", "").ifBlank { respJson.optString("text", "") }
                    if (single.isNotBlank()) listOf(single) else throw ProviderFailure.Empty()
                }
                if (translations is JSONArray) {
                    List(translations.length()) { i ->
                        translations.getJSONObject(i).optString("text", "")
                    }.takeIf { it.isNotEmpty() && it.all { s -> s.isNotBlank() } } ?: throw ProviderFailure.Empty()
                } else {
                    listOf(translations.toString()).takeIf { it.all { s -> s.isNotBlank() } } ?: throw ProviderFailure.Empty()
                }
            }
        } catch (e: ProviderFailure) {
            throw e
        } catch (e: IOException) {
            throw ProviderFailure.Connection(e.localizedMessage ?: "Network error")
        }
    }
}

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
