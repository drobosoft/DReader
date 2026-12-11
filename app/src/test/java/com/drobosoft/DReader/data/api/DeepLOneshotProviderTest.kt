package com.drobosoft.DReader.data.api

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DeepLOneshotProviderTest {

    @Test
    fun testNormalizeLang() {
        assertNull(DeepLOneshotProvider.normalizeLang(null))
        assertNull(DeepLOneshotProvider.normalizeLang("auto"))
        assertNull(DeepLOneshotProvider.normalizeLang("   "))

        assertEquals("zh-Hans", DeepLOneshotProvider.normalizeLang("zh"))
        assertEquals("zh-Hans", DeepLOneshotProvider.normalizeLang("zh-CN"))
        assertEquals("zh-Hans", DeepLOneshotProvider.normalizeLang("zh-hans"))
        assertEquals("zh-Hans", DeepLOneshotProvider.normalizeLang("chinese"))
        assertEquals("zh-Hant", DeepLOneshotProvider.normalizeLang("zh-TW"))
        assertEquals("zh-Hant", DeepLOneshotProvider.normalizeLang("zh-hant"))

        assertEquals("cs", DeepLOneshotProvider.normalizeLang("cs"))
        assertEquals("cs", DeepLOneshotProvider.normalizeLang("czech"))
        assertEquals("de", DeepLOneshotProvider.normalizeLang("de"))
        assertEquals("en", DeepLOneshotProvider.normalizeLang("en"))
    }

    @Test
    fun testUtf16Length() {
        assertEquals(5, DeepLOneshotProvider.utf16Length("hello"))
        assertEquals(2, DeepLOneshotProvider.utf16Length("😀"))
    }

    @Test
    fun testSplitOversizedText() {
        val shortText = "Tohle je kratky text."
        val splitShort = DeepLOneshotProvider.splitOversizedText(shortText, 50)
        assertEquals(1, splitShort.size)
        assertEquals(shortText, splitShort[0])

        val textWithSentences = "Prvni veta. Druha veta je trochu delsi. Treti veta."
        val splitSentences = DeepLOneshotProvider.splitOversizedText(textWithSentences, 25)
        assertTrue(splitSentences.size > 1)
        for (part in splitSentences) {
            assertTrue(DeepLOneshotProvider.utf16Length(part) <= 25)
        }
    }

    @Test
    fun testBuildBatchesForTexts() {
        val texts = listOf("A\nB", "C")
        val (batches, allSlots) = DeepLOneshotProvider.buildBatchesForTexts(texts, 30)

        assertEquals(texts.size, allSlots.size)
        assertEquals(2, allSlots[0].size)
        assertEquals(1, allSlots[1].size)

        assertTrue(batches.isNotEmpty())
        for (batch in batches) {
            val totalLen = batch.sumOf { DeepLOneshotProvider.utf16Length(it.text) }
            assertTrue(totalLen <= 30)
        }
    }
}
