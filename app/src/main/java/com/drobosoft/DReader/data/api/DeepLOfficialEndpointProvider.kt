package com.drobosoft.DReader.data.api

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Call
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.Locale

/**
 * DeepL / DeepLX Official Endpoint provider (`POST /v2/translate`).
 * Compatible with official DeepL API and self-hosted DeepLX servers:
 * https://deeplx.owo.network/endpoints/official.html
 */
class DeepLOfficialEndpointProvider(
    private val serverUrl: String,
    private val apiKey: String = "",
    private val client: Call.Factory = HttpClientProvider.modernTlsClient,
) : TranslationProvider {

    companion object {
        fun resolveEndpointUrl(rawServerUrl: String): String {
            val trimmed = rawServerUrl.trim().trimEnd('/')
            if (trimmed.isBlank()) return ""
            return if (trimmed.endsWith("/v2/translate", ignoreCase = true)) {
                trimmed
            } else {
                "$trimmed/v2/translate"
            }
        }

        fun normalizeOfficialLang(lang: String?): String? {
            if (lang.isNullOrBlank() || lang.trim().equals("auto", ignoreCase = true)) {
                return null
            }
            val normalized = DeepLOneshotProvider.normalizeLang(lang) ?: return null
            return normalized.uppercase(Locale.ROOT)
        }
    }

    override suspend fun translate(
        text: String,
        sourceLanguage: String,
        targetLanguage: String,
        contextBefore: String?,
        contextAfter: String?,
    ): String = translateBatch(listOf(text), sourceLanguage, targetLanguage).firstOrNull()
        ?: throw ProviderFailure.Empty()

    override suspend fun translateBatch(
        texts: List<String>,
        sourceLanguage: String,
        targetLanguage: String,
        reasoningEffort: String?,
    ): List<String> = withContext(Dispatchers.IO) {
        if (texts.isEmpty()) return@withContext emptyList()
        val endpoint = resolveEndpointUrl(serverUrl)
        if (endpoint.isBlank()) {
            throw ProviderFailure.Configuration("DeepL / DeepLX server URL is not configured.")
        }

        val targetLang = normalizeOfficialLang(targetLanguage)
            ?: throw ProviderFailure.Configuration("Invalid target language: $targetLanguage")
        val sourceLang = normalizeOfficialLang(sourceLanguage)

        val payload = JSONObject().apply {
            put("text", JSONArray(texts))
            put("target_lang", targetLang)
            if (!sourceLang.isNullOrBlank()) {
                put("source_lang", sourceLang)
            }
        }

        val body = payload.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
        val requestBuilder = Request.Builder()
            .url(endpoint)
            .header("Content-Type", "application/json")
            .header("Accept", "application/json")
            .post(body)

        if (apiKey.isNotBlank()) {
            requestBuilder.header("Authorization", "DeepL-Auth-Key ${apiKey.trim()}")
        }

        try {
            client.newCall(requestBuilder.build()).execute().use { response ->
                when {
                    response.code == 429 -> throw ProviderFailure.RateLimit(response.header("Retry-After"))
                    response.code == 401 || response.code == 403 -> throw ProviderFailure.Authentication(response.code)
                    response.code in 500..599 -> throw ProviderFailure.Server(response.code)
                    !response.isSuccessful -> throw ProviderFailure.Unknown("DeepL/DeepLX HTTP ${response.code}")
                }
                val raw = response.body?.string().orEmpty()
                val json = JSONObject(raw)
                val translations = json.optJSONArray("translations") ?: throw ProviderFailure.Empty()
                if (translations.length() != texts.size) {
                    throw ProviderFailure.Unknown(
                        "DeepL/DeepLX mismatch: sent ${texts.size}, received ${translations.length()}",
                    )
                }
                val result = List(translations.length()) { i ->
                    translations.optJSONObject(i)?.optString("text", "").orEmpty()
                }
                if (result.any { it.isBlank() }) throw ProviderFailure.Empty()
                result
            }
        } catch (e: ProviderFailure) {
            throw e
        } catch (e: IOException) {
            throw ProviderFailure.Connection(e.localizedMessage ?: "Network error")
        } catch (e: Exception) {
            throw ProviderFailure.Unknown(e.localizedMessage ?: "DeepL/DeepLX parse error")
        }
    }
}
