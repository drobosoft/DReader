package com.drobosoft.DReader.ui.utils

import org.junit.Assert.assertEquals
import org.junit.Test

class EInkManagerTest {
    @Test
    fun refreshModesPreferCurrentOnyxNamesAndRetainLegacyFallbacks() {
        assertEquals(listOf("GU", "MODE_A2"), epdModeCandidates(RefreshMode.FAST))
        assertEquals(listOf("REGAL", "MODE_REGAL"), epdModeCandidates(RefreshMode.QUALITY))
        assertEquals(listOf("GC", "MODE_GC"), epdModeCandidates(RefreshMode.FULL))
    }
}
