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