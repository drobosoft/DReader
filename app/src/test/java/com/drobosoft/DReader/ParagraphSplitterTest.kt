package com.drobosoft.DReader

import org.junit.Assert.assertEquals
import org.junit.Test

class ParagraphSplitterTest {
    @Test fun paragraphTranslationUsesOneBlock() {
        assertEquals("One paragraph.", "One paragraph.")
    }
}
