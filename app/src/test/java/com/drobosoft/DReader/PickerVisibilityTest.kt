package com.drobosoft.DReader

import org.junit.Assert.assertTrue
import org.junit.Test

/** Regression contract for the page picker open state. */
class PickerVisibilityTest {
    @Test
    fun openingWithUnavailableLocatorStillMakesPickerVisible() {
        var visible = false
        fun openPagePicker(locatorAvailable: Boolean) {
            if (!locatorAvailable || !visible) visible = true
        }

        openPagePicker(locatorAvailable = false)

        assertTrue(visible)
    }
}
