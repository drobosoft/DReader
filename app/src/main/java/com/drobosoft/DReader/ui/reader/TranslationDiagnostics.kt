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
