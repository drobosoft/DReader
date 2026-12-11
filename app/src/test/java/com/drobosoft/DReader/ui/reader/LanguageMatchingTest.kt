package com.drobosoft.DReader.ui.reader

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LanguageMatchingTest {

    private fun normalizeLanguageCode(lang: String): String {
        val clean = lang.trim().lowercase()
        return when {
            clean.startsWith("cs") || clean.startsWith("cz") || clean.contains("czech") || clean.contains("čeština") || clean == "ces" -> "cs"
            clean.startsWith("sk") || clean.contains("slovak") || clean.contains("slovenčina") || clean == "slk" -> "sk"
            clean.startsWith("en") || clean.contains("english") || clean == "eng" -> "en"
            clean.startsWith("de") || clean.contains("german") || clean.contains("deutsch") || clean == "ger" -> "de"
            clean.startsWith("es") || clean.contains("spanish") || clean.contains("español") || clean == "spa" -> "es"
            clean.startsWith("fr") || clean.contains("french") || clean.contains("français") || clean == "fra" -> "fr"
            clean.startsWith("it") || clean.contains("italian") || clean.contains("italiano") || clean == "ita" -> "it"
            clean.startsWith("pl") || clean.contains("polish") || clean.contains("polski") || clean == "pol" -> "pl"
            clean.startsWith("ru") || clean.contains("russian") || clean.contains("русский") || clean == "rus" -> "ru"
            clean.length >= 2 -> clean.take(2)
            else -> clean
        }
    }

    private fun isSameLanguage(bookLanguage: String, targetLanguage: String): Boolean {
        if (bookLanguage.isBlank() || targetLanguage.isBlank()) return false
        val code1 = normalizeLanguageCode(bookLanguage)
        val code2 = normalizeLanguageCode(targetLanguage)
        return code1 == code2
    }

    @Test
    fun testSameLanguageMatches() {
        assertTrue(isSameLanguage("cs", "Czech"))
        assertTrue(isSameLanguage("cze", "čeština"))
        assertTrue(isSameLanguage("en-US", "English"))
        assertTrue(isSameLanguage("de", "German"))
        assertTrue(isSameLanguage("sk", "Slovak"))
    }

    @Test
    fun testDifferentLanguagesDoNotMatch() {
        assertFalse(isSameLanguage("en", "Czech"))
        assertFalse(isSameLanguage("de", "English"))
        assertFalse(isSameLanguage("", "Czech"))
    }
}
