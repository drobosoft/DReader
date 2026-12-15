package com.drobosoft.DReader.ui.reader

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BookmarkSnippetExtractorTest {
    @Test
    fun shortTextIsUnchanged() {
        assertEquals("Short text.", BookmarkSnippetExtractor.extractCleanSnippet("  Short   text.  ", 0f))
    }

    @Test
    fun longTextReturnsLimitedSnippet() {
        val text = "A".repeat(100) + ". " + "B".repeat(120)
        val result = BookmarkSnippetExtractor.extractCleanSnippet(text, 0.5f, 50)
        assertTrue(result.length <= 52)
        assertTrue(result.isNotBlank())
    }

    @Test
    fun longTextWithoutPunctuationAlignsAtWordBoundary() {
        val text = "alphabet".repeat(50)
        val result = BookmarkSnippetExtractor.extractCleanSnippet(text, 0.5f, 40)
        assertTrue(result.isNotBlank())
        assertFalse(result.startsWith("…bet"))
    }
}
