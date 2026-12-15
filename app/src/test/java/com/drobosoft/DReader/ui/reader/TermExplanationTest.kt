package com.drobosoft.DReader.ui.reader

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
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

    @Test
    fun parsesInputTypeAliasesAndDefaults() {
        assertEquals(
            ExplanationInputType.PHRASE,
            TermExplanation.fromJson("take off", """{"inputType":"IDIOM"}""")?.inputType,
        )
        assertEquals(
            ExplanationInputType.CONCEPT,
            TermExplanation.fromJson("Sendador", """{"inputType":"foreign"}""")?.inputType,
        )
        assertEquals(
            ExplanationInputType.WORD,
            TermExplanation.fromJson("word", """{}""")?.inputType,
        )
    }

    @Test
    fun mergeWithAiEnrichesWikiAndKeepsDictionaryData() {
        val wiki = TermExplanation(
            term = "word",
            translation = "",
            lemma = "lemma",
            grammar = "noun",
            explanation = "",
            alternatives = emptyList(),
            examples = listOf(
                TermExample("Example one", ""),
                TermExample("Example two", ""),
            ),
            ipa = "/wɜːd/",
            wiktionaryDefinitions = listOf("Definition"),
            isAiEnriching = true,
            aiEnrichmentError = "stale error",
        )
        val ai = TermExplanation(
            term = "word",
            translation = "slovo",
            lemma = "",
            grammar = "",
            explanation = "Contextual explanation",
            alternatives = listOf("výraz"),
            examples = listOf(
                TermExample("Example one", "Příklad jedna"),
                TermExample("Example three", "Příklad tři"),
            ),
            inputType = ExplanationInputType.WORD,
        )

        val merged = wiki.mergeWithAi(ai)

        assertEquals("slovo", merged.translation)
        assertEquals("lemma", merged.lemma)
        assertEquals("/wɜːd/", merged.ipa)
        assertEquals(listOf("Definition"), merged.wiktionaryDefinitions)
        assertEquals(
            listOf("Example one", "Example three", "Example two"),
            merged.examples.map { it.original },
        )
        assertEquals(false, merged.isAiEnriching)
        assertNull(merged.aiEnrichmentError)
    }
}
