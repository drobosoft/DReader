package com.drobosoft.DReader.ui.reader

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TranslationChunkerTest {

    @Test
    fun test1_shortParagraphUsesSingleChunk() {
        val original = "This is a short paragraph with only twenty words or so. It does not exceed the hundred word threshold at all."
        val translation = "Toto je krátký odstavec, který má jen asi dvacet slov. Vůbec nepřesahuje hranici sta slov."

        val result = TranslationChunker.chunk(original, translation)

        assertEquals(1, result.chunks.size)
        assertFalse(result.usedFallback)
        assertEquals(original, result.chunks[0].original)
        assertEquals(translation, result.chunks[0].translation)
        assertTrue(result.chunks[0].isFirst)
    }

    @Test
    fun test2_longParagraphIsSplitIntoMultipleChunks() {
        val origSentences = (1..8).map { "Sentence $it has about fifteen words in it to make the whole paragraph sufficiently long." }
        val transSentences = (1..8).map { "Věta $it má asi patnáct slov, aby byl celý odstavec dostatečně dlouhý." }

        val original = origSentences.joinToString(" ")
        val translation = transSentences.joinToString(" ")

        val result = TranslationChunker.chunk(original, translation)

        assertTrue("Expected multiple chunks for long paragraph", result.chunks.size > 1)
        assertFalse(result.usedFallback)
        assertTrue(result.chunks[0].isFirst)
        for (i in 1 until result.chunks.size) {
            assertFalse(result.chunks[i].isFirst)
        }
    }

    @Test
    fun test3_longSingleSentenceStaysWhole() {
        val words = (1..110).map { "word$it" }.joinToString(" ") + "."
        val transWords = (1..110).map { "slovo$it" }.joinToString(" ") + "."

        val result = TranslationChunker.chunk(words, transWords)

        assertEquals(1, result.chunks.size)
        assertFalse(result.usedFallback)
        assertEquals(words, result.chunks[0].original)
    }

    @Test
    fun test4_abbreviationsAreNotSplit() {
        val text = "Mr. Smith went home. He was tired."
        val sentences = TranslationChunker.splitIntoSentences(text)

        assertEquals(2, sentences.size)
        assertEquals("Mr. Smith went home.", sentences[0])
        assertEquals("He was tired.", sentences[1])
    }

    @Test
    fun test5_decimalsAreNotSplit() {
        val text = "The value was 3.50 dollars. Then he left."
        val sentences = TranslationChunker.splitIntoSentences(text)

        assertEquals(2, sentences.size)
        assertEquals("The value was 3.50 dollars.", sentences[0])
        assertEquals("Then he left.", sentences[1])
    }

    @Test
    fun test6_translationLongerThanOriginalAlignsCorrectly() {
        // Original: 110 words total in 4 sentences
        val orig1 = (1..25).map { "wordA$it" }.joinToString(" ") + "."
        val orig2 = (1..25).map { "wordB$it" }.joinToString(" ") + "."
        val orig3 = (1..30).map { "wordC$it" }.joinToString(" ") + "."
        val orig4 = (1..30).map { "wordD$it" }.joinToString(" ") + "."
        val original = "$orig1 $orig2 $orig3 $orig4"

        // Translation: 160 words total in 4 sentences (longer translation)
        val trans1 = (1..40).map { "slovoA$it" }.joinToString(" ") + "."
        val trans2 = (1..40).map { "slovoB$it" }.joinToString(" ") + "."
        val trans3 = (1..40).map { "slovoC$it" }.joinToString(" ") + "."
        val trans4 = (1..40).map { "slovoD$it" }.joinToString(" ") + "."
        val translation = "$trans1 $trans2 $trans3 $trans4"

        val result = TranslationChunker.chunk(original, translation)

        assertTrue(result.chunks.size >= 2)
        assertFalse(result.usedFallback)
        // Alignment should match proportional sentences, not word-for-word limit
        assertTrue(result.chunks[0].translation.contains("slovoA"))
    }

    @Test
    fun test7_mergedSentencesInTranslation() {
        // 4 original sentences
        val orig1 = (1..30).map { "origA$it" }.joinToString(" ") + "."
        val orig2 = (1..30).map { "origB$it" }.joinToString(" ") + "."
        val orig3 = (1..30).map { "origC$it" }.joinToString(" ") + "."
        val orig4 = (1..30).map { "origD$it" }.joinToString(" ") + "."
        val original = "$orig1 $orig2 $orig3 $orig4"

        // 2 merged translation sentences
        val trans1 = (1..60).map { "transAB$it" }.joinToString(" ") + "."
        val trans2 = (1..60).map { "transCD$it" }.joinToString(" ") + "."
        val translation = "$trans1 $trans2"

        val result = TranslationChunker.chunk(original, translation)

        assertTrue(result.chunks.isNotEmpty())
        assertFalse(result.usedFallback)
    }

    @Test
    fun test8_splitSentenceInTranslation() {
        val orig1 = (1..55).map { "origOne$it" }.joinToString(" ") + "."
        val orig2 = (1..55).map { "origTwo$it" }.joinToString(" ") + "."
        val original = "$orig1 $orig2"

        // Original 1 split into trans1 + trans2, Original 2 into trans3 + trans4
        val trans1 = (1..28).map { "trans1$it" }.joinToString(" ") + "."
        val trans2 = (1..28).map { "trans2$it" }.joinToString(" ") + "."
        val trans3 = (1..28).map { "trans3$it" }.joinToString(" ") + "."
        val trans4 = (1..28).map { "trans4$it" }.joinToString(" ") + "."
        val translation = "$trans1 $trans2 $trans3 $trans4"

        val result = TranslationChunker.chunk(original, translation)

        assertTrue(result.chunks.size >= 2)
        assertFalse(result.usedFallback)
    }

    @Test
    fun test9_badAlignmentTriggersFallback() {
        val orig1 = (1..35).map { "orig1_$it" }.joinToString(" ") + "."
        val orig2 = (1..35).map { "orig2_$it" }.joinToString(" ") + "."
        val orig3 = (1..35).map { "orig3_$it" }.joinToString(" ") + "."
        val original = "$orig1 $orig2 $orig3"

        // Wildly mismatched translation length (e.g. 1 word translation for 105 words)
        val translation = "Chyba."

        val result = TranslationChunker.chunk(original, translation)

        assertTrue(result.usedFallback)
        assertEquals(1, result.chunks.size)
        assertEquals(original, result.chunks[0].original)
        assertEquals(translation, result.chunks[0].translation)
    }

    @Test
    fun test10_cacheConsistency() {
        val origSentences = (1..8).map { "Sentence $it has about fifteen words in it to make the whole paragraph sufficiently long." }
        val transSentences = (1..8).map { "Věta $it má asi patnáct slov, aby byl celý odstavec dostatečně dlouhý." }

        val original = origSentences.joinToString(" ")
        val translation = transSentences.joinToString(" ")

        // First run (e.g. fresh API response)
        val freshResult = TranslationChunker.chunk(original, translation)

        // Second run (simulating DB cache reload of unchunked full translation)
        val cachedResult = TranslationChunker.chunk(original, translation)

        assertEquals(freshResult, cachedResult)
    }

    @Test
    fun test11_quotesAtSentenceEndAreKeptWithSentence() {
        val text = "„To byla velká chyba,“ řekl. „Musíme jít hned.“"
        val sentences = TranslationChunker.splitIntoSentences(text)

        assertEquals(2, sentences.size)
        assertEquals("„To byla velká chyba,“ řekl.", sentences[0])
        assertEquals("„Musíme jít hned.“", sentences[1])
    }
}
