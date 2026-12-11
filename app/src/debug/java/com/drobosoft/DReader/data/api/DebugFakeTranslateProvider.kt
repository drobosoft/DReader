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
