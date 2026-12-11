package com.drobosoft.DReader.ui.settings

import com.drobosoft.DReader.data.UserSettings
import kotlinx.coroutines.ExperimentalCoroutinesApi
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest

class SettingsValueSnapperTest {
    @Test
    fun sliderSnapsToStepAndSticksToApplicationDefault() {
        val range = 0f..100f

        assertEquals(20f, snapSettingValue(18.9f, range, 2f, 20f), 0f)
        assertEquals(20f, snapSettingValue(21.1f, range, 2f, 20f), 0f)
        assertEquals(24f, snapSettingValue(23.1f, range, 2f, 20f), 0f)
    }

    @Test
    fun sliderClampsValuesToRange() {
        assertEquals(0f, snapSettingValue(-5f, 0f..100f, 2f, 20f), 0f)
        assertEquals(100f, snapSettingValue(105f, 0f..100f, 2f, 20f), 0f)
    }

    @Test
    fun plusAndMinusButtonsUseTheConfiguredStepAndSnapToDefault() {
        val range = 0f..100f

        assertEquals(22f, stepSettingValue(20f, 1, range, 2f, 20f), 0f)
        assertEquals(20f, stepSettingValue(22f, -1, range, 2f, 20f), 0f)
        assertEquals(100f, stepSettingValue(100f, 1, range, 2f, 20f), 0f)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun sliderUpdatesArePersistedTogetherInOrder() = runTest {
        val persistedBatches = mutableListOf<List<SettingsUpdate>>()
        val batcher = SettingsUpdateBatcher(backgroundScope, batchWindowMillis = 40L) {
            persistedBatches.add(it)
        }

        batcher.submit { it.copy(fontSize = 24) }
        batcher.submit { it.copy(margin = 32) }
        batcher.submit { it.copy(fontSize = 26) }
        runCurrent()

        assertTrue(persistedBatches.isEmpty())
        advanceTimeBy(40L)
        runCurrent()

        assertEquals(1, persistedBatches.size)
        val finalSettings = persistedBatches.single().fold(UserSettings()) { settings, update -> update(settings) }
        assertEquals(26, finalSettings.fontSize)
        assertEquals(32, finalSettings.margin)
    }
}
