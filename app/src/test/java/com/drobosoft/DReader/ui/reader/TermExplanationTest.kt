package com.drobosoft.DReader.ui.reader

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class TermExplanationTest {
    @Test
    fun parsesOptionalIpaPronunciation() {
        val explanation = TermExplanation.fromJson(
            "thought",
            """{"translation":"myslel","pronunciationIpa":"/θɔːt/"}"""
        )

        assertNotNull(explanation)
        assertEquals("/θɔːt/", explanation?.pronunciationIpa)
    }

    @Test
    fun olderResponsesWithoutIpaRemainValid() {
        val explanation = TermExplanation.fromJson(
            "thought",
            """{"translation":"myslel"}"""
        )

        assertNotNull(explanation)
        assertEquals("", explanation?.pronunciationIpa)
    }

    @Test
    fun blankIpaIsTrimmed() {
        val explanation = TermExplanation.fromJson(
            "thought",
            """{"translation":"myslel","pronunciationIpa":"   "}"""
        )

        assertEquals("", explanation?.pronunciationIpa)
    }
}
