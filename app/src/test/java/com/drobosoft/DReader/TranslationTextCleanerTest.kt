package com.drobosoft.DReader

import com.drobosoft.DReader.data.api.TranslationTextCleaner
import org.junit.Assert.assertEquals
import org.junit.Test

class TranslationTextCleanerTest {
    @Test
    fun extractsCurrentTranslationAndTrimsWhitespace() {
        assertEquals("translated", TranslationTextCleaner.clean("<current> translated </current>"))
    }

    @Test
    fun removesContextTagsAndOtherMarkup() {
        assertEquals("translated", TranslationTextCleaner.clean("<before>ignored</before><b>translated</b><after>ignored</after>"))
    }
}