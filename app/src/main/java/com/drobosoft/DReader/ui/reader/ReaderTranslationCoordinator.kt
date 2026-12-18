package com.drobosoft.DReader.ui.reader

import android.content.Context
import android.util.Log
import android.webkit.WebView
import com.drobosoft.DReader.data.CustomAiProvider
import com.drobosoft.DReader.data.UserSettings
import com.drobosoft.DReader.data.api.CronetManager
import com.drobosoft.DReader.data.api.CustomAiTranslationProvider
import com.drobosoft.DReader.data.api.DeepLOfficialEndpointProvider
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
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.supervisorScope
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
        if (termStr.isBlank()) return
        _selectedText.value = termStr

        val settings = currentSettings()
        val mode = settings.wordExplanationMode.lowercase()
        val useWiktionary = mode != "ai_only"
        val useAi = mode != "wiktionary_only"

        val aiCandidates = if (useAi) {
            val preferred = settings.termExplanationProvider
            (listOfNotNull(preferred) + settings.orderedCustomAiProviders)
                .distinctBy { it.id }
                .filter { it.apiKey.isNotBlank() }
        } else {
            emptyList()
        }
        val sourceLanguage =
            currentBookLanguage()?.ifBlank { null } ?: settings.sourceLanguage
        val targetLanguage = settings.targetLanguage
        val effectiveContext = contextText.ifBlank { currentChapterTitle() }.take(1200)
        val wordCount = termStr.trim().split(Regex("\\s+")).size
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
        val maxAttempts = 3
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
                if (attempt < maxAttempts) {
                    val isRateLimit =
                        error.message?.contains("429") == true ||
                            error is TranslationFailure.RateLimit
                    delay(if (isRateLimit) 2000L * attempt else 1000L)
                }
            }
        }
        return Result.failure(lastError ?: Exception("AI lookup failed"))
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
                        val results = try {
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
                        } catch (e: Exception) {
                            if (settings.fallbackToGoogleTranslate && !settings.translationProvider.equals("google", true)) {
                                GoogleTranslateProvider().translateBatch(
                                    texts = texts,
                                    sourceLanguage = settings.sourceLanguage,
                                    targetLanguage = settings.targetLanguage,
                                    reasoningEffort = settings.reasoningEffort,
                                )
                            } else {
                                throw e
                            }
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
                val rawTranslated = try {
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
                } catch (e: Exception) {
                    if (settings.fallbackToGoogleTranslate && !settings.translationProvider.equals("google", true)) {
                        GoogleTranslateProvider().translate(
                            text = text,
                            sourceLanguage = settings.sourceLanguage,
                            targetLanguage = settings.targetLanguage,
                        )
                    } else {
                        throw e
                    }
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
            "deepl" -> if (settings.deepLServerUrl.isNotBlank()) {
                DeepLOfficialEndpointProvider(
                    serverUrl = settings.deepLServerUrl,
                    apiKey = settings.deepLApiKey,
                )
            } else {
                DeepLOneshotProvider(
                    client = CronetManager.getCallFactory(context)
                )
            }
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
