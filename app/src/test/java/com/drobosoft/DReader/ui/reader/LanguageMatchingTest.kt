package com.drobosoft.DReader.ui.reader

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LanguageMatchingTest {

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
