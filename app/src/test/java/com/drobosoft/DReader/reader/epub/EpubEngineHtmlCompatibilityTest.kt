package com.drobosoft.DReader.reader.epub

import com.drobosoft.DReader.data.UserSettings
import kotlinx.coroutines.test.runTest
import org.jsoup.Jsoup
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class EpubEngineHtmlCompatibilityTest {
    @Test
    fun emptyXhtmlTitleDoesNotSwallowChapterBodyWhenLoadedAsHtml() = runTest {
        val root = Files.createTempDirectory("dreader-empty-title").toFile()
        try {
            val archive = File(root, "book.epub")
            val chapterPath = "OEBPS/chapter.xhtml"
            val chapterFile = File(root, chapterPath).apply {
                parentFile?.mkdirs()
                writeText(
                    """<html xmlns="http://www.w3.org/1999/xhtml"><head><title/></head><body><p>Chapter text remains visible</p></body></html>"""
                )
            }
            ZipOutputStream(archive.outputStream()).use { zip ->
                zip.putNextEntry(ZipEntry(chapterPath))
                zip.write(chapterFile.readBytes())
                zip.closeEntry()
            }

            val chapter = EpubChapter("Chapter", chapterFile, chapterPath)
            val book = EpubBook(
                "Book",
                language = "cs",
                extractedRoot = root,
                chapters = listOf(chapter),
                archiveFile = archive,
            )

            val rendered = EpubEngine.render(book, 0, UserSettings())
            val htmlDocument = Jsoup.parse(rendered.html)

            assertTrue(htmlDocument.body().text().contains("Chapter text remains visible"))
            assertEquals("cs", htmlDocument.selectFirst("html")?.attr("lang"))
            assertEquals(1, htmlDocument.body().select("#dreader-paginator").size)
            assertEquals(1, htmlDocument.head().select("#$ReaderCssElementId").size)
            val paginationScript = htmlDocument.select("script").last()?.data().orEmpty()
            assertTrue(paginationScript.contains("r && r.width > 0"))
            assertFalse(paginationScript.contains("&amp;&amp;"))
            assertTrue(htmlDocument.selectFirst("style")?.data()?.contains("#dreader-paginator > *") == true)
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun nonEmptyXhtmlTitleIsPreserved() = runTest {
        val root = Files.createTempDirectory("dreader-title").toFile()
        try {
            val archive = File(root, "book.epub")
            val chapterPath = "OEBPS/chapter.xhtml"
            val chapterFile = File(root, chapterPath).apply {
                parentFile?.mkdirs()
                writeText(
                    """<html xmlns="http://www.w3.org/1999/xhtml" lang="en"><head><title>Chapter title</title></head><body><p>Chapter text</p></body></html>"""
                )
            }
            ZipOutputStream(archive.outputStream()).use { zip ->
                zip.putNextEntry(ZipEntry(chapterPath))
                zip.write(chapterFile.readBytes())
                zip.closeEntry()
            }

            val chapter = EpubChapter("Chapter", chapterFile, chapterPath)
            val book = EpubBook(
                "Book",
                language = "cs",
                extractedRoot = root,
                chapters = listOf(chapter),
                archiveFile = archive,
            )

            val rendered = EpubEngine.render(book, 0, UserSettings())
            val htmlDocument = Jsoup.parse(rendered.html)

            assertEquals("Chapter title", htmlDocument.head().selectFirst("title")?.text())
            assertEquals("en", htmlDocument.selectFirst("html")?.attr("lang"))
            assertTrue(htmlDocument.body().text().contains("Chapter text"))
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun autoHyphenationTargetsParagraphsInsidePaginator() {
        val css = EpubEngine.buildReaderCss(UserSettings(hyphenation = "auto"))
        val paragraphRule = Regex("""#dreader-paginator p\s*\{[^}]*hyphens: auto !important;[^}]*}""")

        assertTrue(paragraphRule.containsMatchIn(css))
    }

    @Test
    fun customSpacingCssIsOnlyAppliedWhenEnabled() {
        val enabledCss = EpubEngine.buildReaderCss(
            UserSettings(customSpacing = true, characterSpacing = 12, wordSpacing = -5)
        )
        val disabledCss = EpubEngine.buildReaderCss(
            UserSettings(customSpacing = false, characterSpacing = 12, wordSpacing = -5)
        )

        assertTrue(enabledCss.contains("#dreader-paginator, #dreader-paginator p"))
        assertTrue(enabledCss.contains("letter-spacing: 0.12em !important;"))
        assertTrue(enabledCss.contains("word-spacing: -0.05em !important;"))
        assertFalse(disabledCss.contains("letter-spacing:"))
        assertFalse(disabledCss.contains("word-spacing:"))
    }

    @Test
    fun fontContrastCssIsOnlyAppliedWhenEnabledAndIsClamped() {
        val enabledCss = EpubEngine.buildReaderCss(UserSettings(fontContrast = 7))
        val clampedCss = EpubEngine.buildReaderCss(UserSettings(fontContrast = 100))
        val disabledCss = EpubEngine.buildReaderCss(UserSettings(fontContrast = 0))

        assertTrue(enabledCss.contains("-webkit-text-stroke: 0.35px #000000 !important;"))
        assertTrue(enabledCss.contains("text-rendering: optimizeLegibility !important;"))
        assertTrue(clampedCss.contains("-webkit-text-stroke: 0.50px #000000 !important;"))
        assertFalse(disabledCss.contains("-webkit-text-stroke:"))
    }
}
