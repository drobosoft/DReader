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
    private val termCoordinator = TermExplanationCoordinator(
        context = context,
        scope = scope,
        aiClient = aiClient,
        currentSettings = currentSettings,
        currentBookLanguage = currentBookLanguage,
        currentChapterTitle = currentChapterTitle,
    )

    val termExplanation get() = termCoordinator.termExplanation
    val isExplainingTerm get() = termCoordinator.isExplainingTerm
    val explanationError get() = termCoordinator.explanationError
    val selectedText get() = termCoordinator.selectedText
    val canGoBackInTermExplanation get() = termCoordinator.canGoBack

    private val diagnosticsRecorder = TranslationDiagnosticsRecorder()
    private val _translationDiagnostics =
        MutableStateFlow(diagnosticsRecorder.snapshot())
    val translationDiagnostics: StateFlow<TranslationDiagnostics> =
        _translationDiagnostics.asStateFlow()

    private val inFlightDomIds =
        Collections.synchronizedSet(mutableSetOf<String>())
    private val failedTranslationDomIds =
        Collections.synchronizedSet(mutableSetOf<String>())
    private val aiRequestMutex = Mutex()
    private var lastAiRequestStartedAtMs = 0L
    private var currentEpoch: String? = null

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

    fun explainTerm(rawInput: String) = termCoordinator.explainTerm(rawInput)

    fun closeTermExplanation() = termCoordinator.closeTermExplanation()

    fun lookupRelatedTerm(term: String) = termCoordinator.lookupRelatedTerm(term)

    fun goBackInTermExplanation() = termCoordinator.goBack()

    fun retryTermExplanation() = termCoordinator.retryExplanation()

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
        termCoordinator.close()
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
            "deepl_custom" -> DeepLOfficialEndpointProvider(
                serverUrl = settings.deepLServerUrl,
                apiKey = settings.deepLApiKey,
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
            "wiktionary" -> WiktionaryProvider(lemmaResolver = LemmaResolver(context))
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
