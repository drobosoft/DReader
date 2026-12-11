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
                extractedRoot = root,
                chapters = listOf(chapter),
                archiveFile = archive,
            )

            val rendered = EpubEngine.render(book, 0, UserSettings())
            val htmlDocument = Jsoup.parse(rendered.html)

            assertTrue(htmlDocument.body().text().contains("Chapter text remains visible"))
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
                    """<html xmlns="http://www.w3.org/1999/xhtml"><head><title>Chapter title</title></head><body><p>Chapter text</p></body></html>"""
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
                extractedRoot = root,
                chapters = listOf(chapter),
                archiveFile = archive,
            )

            val rendered = EpubEngine.render(book, 0, UserSettings())
            val htmlDocument = Jsoup.parse(rendered.html)

            assertEquals("Chapter title", htmlDocument.head().selectFirst("title")?.text())
            assertTrue(htmlDocument.body().text().contains("Chapter text"))
        } finally {
            root.deleteRecursively()
        }
    }
}
