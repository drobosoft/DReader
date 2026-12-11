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