package com.drobosoft.DReader.reader.epub

import org.jsoup.Jsoup
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EpubScriptSanitizerTest {
    @Test
    fun removesExecutableMarkupAndPreservesStaticLayout() {
        val document = Jsoup.parse(
            """
            <html><head><style>.chapter { margin: 1em; }</style><script>window.bridgeCall()</script></head>
            <body onload="window.bridgeCall()">
              <p class="chapter" onclick="window.bridgeCall()">Readable text</p>
              <a href=" javascript:window.bridgeCall()">Link</a>
              <img src="images/cover.jpg" width="240" height="320" onerror="window.bridgeCall()">
              <iframe srcdoc="<script>window.bridgeCall()</script>" width="320" height="180"></iframe>
            </body></html>
            """.trimIndent()
        )

        EpubScriptSanitizer.sanitize(document)

        assertTrue(document.select("script").isEmpty())
        assertEquals("Readable text", document.selectFirst("p")!!.text())
        assertEquals(".chapter { margin: 1em; }", document.selectFirst("style")!!.data())
        assertEquals("images/cover.jpg", document.selectFirst("img")!!.attr("src"))
        assertEquals("240", document.selectFirst("img")!!.attr("width"))
        assertEquals("320", document.selectFirst("img")!!.attr("height"))
        assertFalse(document.selectFirst("body")!!.hasAttr("onload"))
        assertFalse(document.selectFirst("p")!!.hasAttr("onclick"))
        assertFalse(document.selectFirst("a")!!.hasAttr("href"))
        assertFalse(document.selectFirst("img")!!.hasAttr("onerror"))
        assertTrue(document.selectFirst("iframe")!!.hasAttr("sandbox"))
        assertEquals("320", document.selectFirst("iframe")!!.attr("width"))
        assertEquals("180", document.selectFirst("iframe")!!.attr("height"))
    }
}