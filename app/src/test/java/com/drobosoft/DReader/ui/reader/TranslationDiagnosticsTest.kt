package com.drobosoft.DReader.ui.reader

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TranslationDiagnosticsTest {
    @Test fun recorderBoundsEventsAndDoesNotStoreSensitiveTextByDefault() {
        val recorder = TranslationDiagnosticsRecorder()
        repeat(20) { recorder.event("TSCAN event=$it") }
        val state = recorder.snapshot()
        assertEquals(12, state.events.size)
        assertFalse(state.toString().contains("apiKey"))
        assertFalse(state.toString().contains("prompt"))
    }

    @Test fun injectionResultTransitionsAreRecordedSafely() {
        val recorder = TranslationDiagnosticsRecorder()
        recorder.update { it.copy(domInjectionSuccesses = it.domInjectionSuccesses + 1) }
        recorder.update { it.copy(domInjectionFailures = it.domInjectionFailures + 1, lastSafeErrorCategory = "dom_injection") }
        assertEquals(1, recorder.snapshot().domInjectionSuccesses)
        assertEquals(1, recorder.snapshot().domInjectionFailures)
        assertEquals("dom_injection", recorder.snapshot().lastSafeErrorCategory)
    }

    @Test fun clearRetainsOnlyPageScope() {
        val recorder = TranslationDiagnosticsRecorder()
        recorder.update { it.copy(activePageScope = "chapter.xhtml", providerStarts = 2, events = listOf("TPROVIDER start")) }
        recorder.clearCurrentScope()
        assertEquals("chapter.xhtml", recorder.snapshot().activePageScope)
        assertEquals(0, recorder.snapshot().providerStarts)
        assertTrue(recorder.snapshot().events.isEmpty())
    }
}
