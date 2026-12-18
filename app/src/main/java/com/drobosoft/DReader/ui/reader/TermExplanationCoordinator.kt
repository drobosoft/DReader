package com.drobosoft.DReader.ui.reader

import android.content.Context
import android.util.Log
import com.drobosoft.DReader.data.CustomAiProvider
import com.drobosoft.DReader.data.UserSettings
import com.drobosoft.DReader.data.api.LemmaResolver
import com.drobosoft.DReader.data.api.OpenAiCompatibleClient
import com.drobosoft.DReader.data.api.TranslationFailure
import com.drobosoft.DReader.data.api.WiktionaryProvider
import com.drobosoft.DReader.data.api.formatCleanErrorMessage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.util.Locale

internal class TermExplanationCoordinator(
    private val context: Context,
    private val scope: CoroutineScope,
    private val aiClient: OpenAiCompatibleClient,
    private val currentSettings: () -> UserSettings,
    private val currentBookLanguage: () -> String?,
    private val currentChapterTitle: () -> String,
) {
    private data class ExplanationRequest(
        val term: String,
        val contextText: String,
    )

    private val lemmaResolverLazy = lazy { LemmaResolver(context) }
    private val lemmaResolver: LemmaResolver get() = lemmaResolverLazy.value
    private val wiktionaryProvider by lazy {
        WiktionaryProvider(lemmaResolver = lemmaResolver)
    }

    private val _termExplanation = MutableStateFlow<TermExplanation?>(null)
    val termExplanation: StateFlow<TermExplanation?> = _termExplanation.asStateFlow()

    private val _isExplainingTerm = MutableStateFlow(false)
    val isExplainingTerm: StateFlow<Boolean> = _isExplainingTerm.asStateFlow()

    private val _explanationError = MutableStateFlow<String?>(null)
    val explanationError: StateFlow<String?> = _explanationError.asStateFlow()

    private val _selectedText = MutableStateFlow("")
    val selectedText: StateFlow<String> = _selectedText.asStateFlow()

    private val _canGoBack = MutableStateFlow(false)
    val canGoBack: StateFlow<Boolean> = _canGoBack.asStateFlow()

    private val explanationCache = object : LinkedHashMap<String, TermExplanation>(128, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, TermExplanation>?): Boolean =
            size > MAX_CACHE_ENTRIES
    }
    private val historyStack = ArrayDeque<ExplanationRequest>()
    private var currentRequest: ExplanationRequest? = null

    private val termExplanationMutex = Mutex()
    private var termExplanationJob: Job? = null

    fun closeTermExplanation() {
        termExplanationJob?.cancel()
        termExplanationJob = null
        historyStack.clear()
        currentRequest = null
        _canGoBack.value = false
        _termExplanation.value = null
        _isExplainingTerm.value = false
        _explanationError.value = null
        _selectedText.value = ""
    }

    fun close() {
        closeTermExplanation()
        if (lemmaResolverLazy.isInitialized()) {
            lemmaResolverLazy.value.close()
        }
    }

    fun explainTerm(rawInput: String) {
        val input = unescapeJsResult(rawInput)
        if (input.isBlank()) return
        var termStr = ""
        var contextText = ""
        try {
            val json = JSONObject(input)
            termStr = json.optString("term", "")
            contextText = json.optString("context", "")
        } catch (_: Exception) {
            termStr = input
            contextText = ""
        }
        val normalizedTerm = termStr.trim()
        if (normalizedTerm.isBlank()) return

        historyStack.clear()
        _canGoBack.value = false
        val request = ExplanationRequest(normalizedTerm, contextText)
        currentRequest = request
        executeExplanation(request, forceRefresh = false)
    }

    fun lookupRelatedTerm(term: String) {
        val normalizedTerm = term.trim()
        if (normalizedTerm.isBlank()) return
        currentRequest?.let { previous ->
            if (!previous.term.equals(normalizedTerm, ignoreCase = true)) {
                historyStack.addLast(previous)
                _canGoBack.value = historyStack.isNotEmpty()
            }
        }
        val nextRequest = ExplanationRequest(
            term = normalizedTerm,
            contextText = currentRequest?.contextText.orEmpty(),
        )
        currentRequest = nextRequest
        executeExplanation(nextRequest, forceRefresh = false)
    }

    fun goBack() {
        val previous = historyStack.removeLastOrNull() ?: return
        _canGoBack.value = historyStack.isNotEmpty()
        currentRequest = previous
        executeExplanation(previous, forceRefresh = false)
    }

    fun retryExplanation() {
        val active = currentRequest ?: return
        executeExplanation(active, forceRefresh = true)
    }

    private fun executeExplanation(request: ExplanationRequest, forceRefresh: Boolean) {
        val termStr = request.term
        _selectedText.value = termStr

        val settings = currentSettings()
        val mode = settings.wordExplanationMode.lowercase(Locale.ROOT).ifBlank { "hybrid" }
        val useWiktionary = mode != "ai_only"
        val useAi = mode != "wiktionary_only"

        val sourceLanguage =
            currentBookLanguage()?.ifBlank { null } ?: settings.sourceLanguage
        val targetLanguage = settings.targetLanguage
        val cacheKey = buildCacheKey(termStr, sourceLanguage, targetLanguage, mode)

        if (!forceRefresh) {
            val cached = synchronized(explanationCache) { explanationCache[cacheKey] }
            if (cached != null) {
                termExplanationJob?.cancel()
                termExplanationJob = null
                _termExplanation.value = cached
                _explanationError.value = null
                _isExplainingTerm.value = false
                return
            }
        }

        val aiCandidates = if (useAi) {
            val preferred = settings.termExplanationProvider
            (listOfNotNull(preferred) + settings.orderedCustomAiProviders)
                .distinctBy { it.id }
                .filter { it.apiKey.isNotBlank() }
        } else {
            emptyList()
        }
        val effectiveContext = request.contextText.ifBlank { currentChapterTitle() }.take(1200)
        val wordCount = termStr.split(Regex("\\s+")).size
        val shouldTryWiktionary = useWiktionary && (wordCount <= 2 || aiCandidates.isEmpty())

        termExplanationJob?.cancel()
        termExplanationJob = scope.launch {
            withContext(Dispatchers.Main.immediate) {
                _isExplainingTerm.value = true
                _termExplanation.value = null
                _explanationError.value = null
            }

            supervisorScope {
                val wikiDeferred = if (shouldTryWiktionary) {
                    async(Dispatchers.IO) {
                        try {
                            wiktionaryProvider.lookupEntry(
                                termStr,
                                sourceLanguage,
                                targetLanguage,
                            )
                        } catch (error: CancellationException) {
                            throw error
                        } catch (error: Exception) {
                            Log.w("ReaderDebug", "Wiktionary lookup failed for '$termStr'", error)
                            null
                        }
                    }
                } else {
                    null
                }

                val aiDeferred = if (aiCandidates.isNotEmpty()) {
                    async(Dispatchers.IO) {
                        var lastRes: Result<TermExplanation>? = null
                        for (candidate in aiCandidates) {
                            val res = fetchAiExplanationWithRetry(
                                provider = candidate,
                                termStr = termStr,
                                contextText = effectiveContext,
                                sourceLanguage = sourceLanguage,
                                targetLanguage = targetLanguage,
                                settings = settings,
                            )
                            if (res.isSuccess) return@async res
                            lastRes = res
                        }
                        lastRes ?: Result.failure(Exception("AI lookup failed"))
                    }
                } else {
                    null
                }

                val wikiEntry = wikiDeferred?.await()
                val baseWikiExplanation =
                    wikiEntry?.takeUnless { it.isEmpty() }?.let { entry ->
                        TermExplanation(
                            term = entry.term,
                            translation = "",
                            lemma = entry.lemma.orEmpty(),
                            grammar = entry.partOfSpeech.orEmpty(),
                            explanation = "",
                            alternatives = emptyList(),
                            examples = entry.examples.map { TermExample(it, "") },
                            ipa = entry.ipa,
                            etymology = entry.etymology,
                            inflectionTables = entry.inflectionTables,
                            synonyms = entry.synonyms,
                            antonyms = entry.antonyms,
                            audioUrl = entry.audioUrl,
                            inputType = ExplanationInputType.WORD,
                            wiktionaryDefinitions = entry.definitions,
                            isAiEnriching = aiDeferred != null,
                        )
                    }

                if (baseWikiExplanation != null) {
                    if (aiDeferred == null) {
                        synchronized(explanationCache) { explanationCache[cacheKey] = baseWikiExplanation }
                    }
                    withContext(Dispatchers.Main.immediate) {
                        _termExplanation.value = baseWikiExplanation
                        _isExplainingTerm.value = false
                    }
                }

                if (aiDeferred != null) {
                    val aiResult = aiDeferred.await()
                    val aiExplanation = aiResult.getOrNull()
                    if (aiExplanation != null) {
                        val merged =
                            baseWikiExplanation?.mergeWithAi(aiExplanation) ?: aiExplanation
                        synchronized(explanationCache) { explanationCache[cacheKey] = merged }
                        withContext(Dispatchers.Main.immediate) {
                            _termExplanation.value = merged
                            _explanationError.value = null
                            _isExplainingTerm.value = false
                        }
                    } else {
                        val error = aiResult.exceptionOrNull()
                        withContext(Dispatchers.Main.immediate) {
                            if (baseWikiExplanation != null) {
                                _termExplanation.value = baseWikiExplanation.copy(
                                    isAiEnriching = false,
                                    aiEnrichmentError = formatCleanErrorMessage(
                                        error?.localizedMessage ?: "AI obohacení selhalo",
                                    ),
                                )
                            } else {
                                _explanationError.value =
                                    "Failed to explain \"$termStr\": " +
                                        (error?.localizedMessage ?: "Lookup failed")
                                _isExplainingTerm.value = false
                            }
                        }
                    }
                } else if (baseWikiExplanation == null) {
                    withContext(Dispatchers.Main.immediate) {
                        _explanationError.value =
                            "No Wiktionary definition found for \"$termStr\""
                        _isExplainingTerm.value = false
                    }
                }
            }
        }
    }

    private suspend fun fetchAiExplanationWithRetry(
        provider: CustomAiProvider,
        termStr: String,
        contextText: String,
        sourceLanguage: String,
        targetLanguage: String,
        settings: UserSettings,
    ): Result<TermExplanation> {
        var lastError: Exception? = null
        val maxAttempts = 2
        for (attempt in 1..maxAttempts) {
            try {
                val jsonResult = termExplanationMutex.withLock {
                    aiClient.explainTerm(
                        apiKey = provider.apiKey,
                        term = termStr,
                        context = contextText,
                        sourceLanguage = sourceLanguage,
                        targetLanguage = targetLanguage,
                        model = provider.model,
                        temperature = settings.temperature,
                        reasoningEffort = settings.reasoningEffort,
                        baseUrl = provider.url,
                    )
                }
                val parsed = TermExplanation.fromJson(termStr, jsonResult)
                    ?: throw Exception("No valid JSON explanation from AI provider")
                return Result.success(parsed)
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                lastError = error
                val msg = error.message.orEmpty()
                val isNonRetryable =
                    msg.contains("400") ||
                        msg.contains("401") ||
                        msg.contains("403") ||
                        msg.contains("404")
                if (isNonRetryable || attempt >= maxAttempts) break
                val isRateLimit =
                    msg.contains("429") ||
                        error is TranslationFailure.RateLimit
                delay(if (isRateLimit) 1500L else 600L)
            }
        }
        return Result.failure(lastError ?: Exception("AI lookup failed"))
    }

    private fun buildCacheKey(
        term: String,
        sourceLanguage: String,
        targetLanguage: String,
        mode: String,
    ): String = listOf(
        term.trim().lowercase(Locale.ROOT),
        sourceLanguage.trim().lowercase(Locale.ROOT),
        targetLanguage.trim().lowercase(Locale.ROOT),
        mode.trim().lowercase(Locale.ROOT),
    ).joinToString("|")

    companion object {
        private const val MAX_CACHE_ENTRIES = 100
    }
}

private fun unescapeJsResult(s: String): String =
    s.trim().removeSurrounding("\"").replace("\\\"", "\"").replace("\\\\", "\\")
