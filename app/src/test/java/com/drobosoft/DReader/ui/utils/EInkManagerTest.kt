package com.drobosoft.DReader.ui.utils

import org.junit.Assert.assertEquals
import org.junit.Test

class EInkManagerTest {
    @Test
    fun refreshModesMapToOnyxModeNames() {
        assertEquals("MODE_A2", epdModeName(RefreshMode.FAST))
        assertEquals("MODE_REGAL", epdModeName(RefreshMode.QUALITY))
        assertEquals("MODE_GC", epdModeName(RefreshMode.FULL))
    }
}
