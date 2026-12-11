package com.drobosoft.DReader.ui.reader

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SpeechTextTest {
    @Test
    fun mapsCommonLanguageNamesAndTagsToSpeechLocales() {
        assertEquals("cs", speechLocaleForLanguage("Czech")?.language)
        assertEquals("en", speechLocaleForLanguage("en-US")?.language)
        assertNull(speechLocaleForLanguage("Auto"))
    }

    @Test
    fun splitsLongTextAtWhitespaceWithoutDroppingContent() {
        val source = "one two three four five"

        val chunks = splitTextForSpeech(source, maxInputLength = 9)

        assertTrue(chunks.all { it.length <= 9 })
        assertEquals(source, chunks.joinToString(" "))
    }

    @Test
    fun trimsAndOmitsBlankSpeechText() {
        assertEquals(listOf("selected text"), splitTextForSpeech("  selected text  ", 20))
        assertTrue(splitTextForSpeech("  ", 20).isEmpty())
    }
}
