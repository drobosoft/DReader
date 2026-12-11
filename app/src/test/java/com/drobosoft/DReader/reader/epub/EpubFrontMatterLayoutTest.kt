package com.drobosoft.DReader.reader.epub

import org.jsoup.Jsoup
import org.jsoup.parser.Parser
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class EpubFrontMatterLayoutTest {
    @Test
    fun detectsExplicitCoverAndTitlePageMarkers() {
        val cover = chapter("OEBPS/cover.xhtml")
        val titlePage = chapter("OEBPS/front.xhtml")
        val titleDoc = Jsoup.parse("<html><body epub:type='titlepage'><h1>Book</h1></body></html>", "", Parser.xmlParser())

        assertTrue(EpubFrontMatterLayout.isFrontMatter(cover, 0, Jsoup.parse("<body><img src='cover.jpg'>")))
        assertTrue(EpubFrontMatterLayout.isFrontMatter(titlePage, 1, titleDoc))
    }

    @Test
    fun detectsMalformedImageOnlyFrontMatterButNotTextChapters() {
        val imageOnlyDoc = Jsoup.parse("<html><body><div><img src='cover.jpg'></div>")
        val longTextDoc = Jsoup.parse("<html><body><img src='illustration.jpg'><p>${"chapter text ".repeat(40)}</p></body></html>")

        assertTrue(EpubFrontMatterLayout.isFrontMatter(chapter("OEBPS/page.xhtml"), 0, imageOnlyDoc))
        assertFalse(EpubFrontMatterLayout.isFrontMatter(chapter("OEBPS/chapter.xhtml"), 0, longTextDoc))
        assertFalse(EpubFrontMatterLayout.isFrontMatter(chapter("OEBPS/art.xhtml"), 4, imageOnlyDoc))
    }

    @Test
    fun removesInlinePositioningButKeepsImageSizing() {
        val document = Jsoup.parse("<html style='position:absolute;top:-100vh'><body style='left:100vw'><img style='position:absolute;left:100vw;transform:translateX(100%);width:90%;height:auto;page-break-before:always'></body></html>")

        EpubFrontMatterLayout.normalizeInlineLayout(document)

        val style = document.selectFirst("img")!!.attr("style")
        assertFalse(style.contains("position", ignoreCase = true))
        assertFalse(style.contains("100vw"))
        assertFalse(style.contains("transform", ignoreCase = true))
        assertFalse(style.contains("page-break", ignoreCase = true))
        assertTrue(style.contains("width:90%"))
        assertTrue(style.contains("height:auto"))
        assertFalse(document.selectFirst("html")!!.attr("style").contains("position", ignoreCase = true))
        assertFalse(document.selectFirst("body")!!.attr("style").contains("left", ignoreCase = true))
    }

    private fun chapter(path: String) = EpubChapter(
        title = "Chapter",
        file = File(path),
        archivePath = path
    )
}