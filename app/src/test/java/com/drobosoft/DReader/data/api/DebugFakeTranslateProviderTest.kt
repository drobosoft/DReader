package com.drobosoft.DReader.data.api

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class DebugFakeTranslateProviderTest {
    @Test fun deterministicOutputUsesNoNetworkPath() = runTest {
        val provider = DebugFakeTranslateProvider()
        assertEquals("TEST TRANSLATION", provider.translate("A paragraph", "auto", "Czech"))
        assertEquals("TEST TRANSLATION", provider.translate("Another paragraph", "en", "de"))
    }
}
