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
            Selected Text: "$term"
            Surrounding Context: "$context"
            Source Language: $sourceLanguage
            Target Language: $targetLanguage

            RULES BASED ON INPUT TYPE:
            1. SINGLE WORD OR 2-WORD NOUN WITH ARTICLE (e.g., "apple", "das Pferd", "lief"):
               - inputType: "WORD"
               - translation: Direct contextual translation to $targetLanguage, matching the exact meaning in Surrounding Context.
               - pronunciationIpa: IPA transcription in $sourceLanguage enclosed in slashes, or "" if uncertain.
               - lemma: Base/dictionary form in $sourceLanguage (with article for German nouns, e.g., "das Pferd").
               - grammar: Concise grammatical info in $targetLanguage (part of speech, gender, case/tense in this sentence).
               - explanation: Brief contextual explanation/nuance in $targetLanguage (1-2 sentences).
               - wordBreakdown: []
               - alternatives: Up to 4 alternative translations/synonyms in $targetLanguage.
               - examples: 2 short example sentences with "original" and "translated".

            2. MULTI-WORD PHRASE, IDIOM, OR SHORT SENTENCE:
               - inputType: "PHRASE"
               - translation: Natural idiomatic translation of the whole selection to $targetLanguage.
               - pronunciationIpa: ""
               - lemma: ""
               - grammar: Short label in $targetLanguage (e.g., "idiom", "ustálené spojení", "fráze").
               - explanation: Brief explanation of figurative/contextual meaning in $targetLanguage.
               - wordBreakdown: Array of objects {"word": "...", "translation": "..."} for key words.
               - alternatives: Up to 3 alternative phrasing translations in $targetLanguage.
               - examples: 1-2 short example sentences with "original" and "translated".

            3. PROPER NOUN, FOREIGN EXPRESSION, HISTORICAL/GEOGRAPHICAL/TECHNICAL CONCEPT (e.g., "Am Rio de la Plata", "Sendador", Latin/archaic terms):
               - inputType: "CONCEPT"
               - translation: Natural name/equivalent in $targetLanguage (or original if untranslatable).
               - pronunciationIpa: IPA transcription if helpful, otherwise "".
               - lemma: Canonical name/origin language (e.g., "španělština" or "latina").
               - grammar: Short category in $targetLanguage (e.g., "zeměpisný název", "historický pojem", "cizí výraz").
               - explanation: Concise encyclopedic and contextual explanation in $targetLanguage (2-3 sentences).
               - wordBreakdown: Optional literal breakdown if it's a foreign phrase, otherwise [].
               - alternatives: []
               - examples: []

            OUTPUT FORMAT:
            Return ONLY a valid JSON object with keys:
            "inputType", "translation", "pronunciationIpa", "lemma", "grammar", "explanation", "wordBreakdown", "alternatives", "examples".
            Do not include markdown or meta-commentary.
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
