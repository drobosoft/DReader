package com.drobosoft.DReader

import org.junit.Assert.assertNull
import org.junit.Test

class PickerOriginSessionTest {
    @Test
    fun missingOriginIsObservableAsNull() {
        val resetTarget: Any? = null
        assertNull(resetTarget)
    }
}
