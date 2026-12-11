package com.drobosoft.DReader.data

import org.junit.Assert.assertEquals
import org.junit.Test

class BookTranslationSettingsTest {
    @Test
    fun neverOpenedBookStartsWithBothTranslationModesOff() {
        assertEquals(
            BookTranslationSettings(showTranslations = false, manualTranslation = false),
            resolveBookTranslationSettings(savedSettings = null)
        )
    }

    @Test
    fun savedBookTranslationSettingsAreRestored() {
        val saved = BookTranslationSettings(showTranslations = false, manualTranslation = true)

        assertEquals(
            saved,
            resolveBookTranslationSettings(savedSettings = saved)
        )
    }

    @Test
    fun automaticTranslationTakesPrecedenceWhenSavedModesConflict() {
        val saved = BookTranslationSettings(showTranslations = true, manualTranslation = true)

        assertEquals(
            BookTranslationSettings(showTranslations = true, manualTranslation = false),
            resolveBookTranslationSettings(savedSettings = saved)
        )
    }
}
