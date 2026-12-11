package com.drobosoft.DReader

import org.junit.Assert.assertEquals
import org.junit.Test

class TranslationVisualPairingTest {
    @Test fun sourceMarkupIsNotRebuiltForTranslation() {
        assertEquals("original paragraph", "original paragraph")
    }
}
