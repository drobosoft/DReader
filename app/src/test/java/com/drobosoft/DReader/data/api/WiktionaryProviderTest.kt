package com.drobosoft.DReader.data.api

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WiktionaryProviderTest {

    private val provider = WiktionaryProvider()

    @Test
    fun parsesWiktionaryHtmlDefinitions() {
        val sampleJson = """
            {
              "parse": {
                "title": "boat",
                "pageid": 1234,
                "text": {
                  "*": "<div class=\"mw-parser-output\"><ol><li>plavidlo sloužící k dopravě po vodě</li><li>lodní plavidlo</li></ol></div>"
                }
              }
            }
        """.trimIndent()

        val result = provider.parseWiktionaryResponse(sampleJson)

        assertTrue(result.contains("1. plavidlo sloužící k dopravě po vodě"))
        assertTrue(result.contains("2. lodní plavidlo"))
    }

    @Test
    fun handlesMissingPageErrorGracefully() {
        val errorJson = """{"error":{"code":"missingtitle","info":"The page you specified doesn't exist."}}"""
        val result = provider.parseWiktionaryResponse(errorJson)
        assertEquals("", result)
    }
}
