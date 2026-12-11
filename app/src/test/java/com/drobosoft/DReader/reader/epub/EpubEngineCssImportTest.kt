package com.drobosoft.DReader.reader.epub

import com.drobosoft.DReader.data.UserSettings
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class EpubEngineCssImportTest {
    @Test
    fun cyclicCssImportsTerminateAndKeepChapterContent() = runTest {
        val root = Files.createTempDirectory("dreader-css-cycle").toFile()
        try {
            val archive = File(root, "book.epub")
            val chapterPath = "OEBPS/chapter.xhtml"
            val firstCssPath = "OEBPS/styles/first.css"
            val secondCssPath = "OEBPS/styles/second.css"
            ZipOutputStream(archive.outputStream()).use { zip ->
                zipEntry(zip, chapterPath, "<html><head><link rel='stylesheet' href='styles/first.css'></head><body><p>Chapter text</p></body></html>")
                zipEntry(zip, firstCssPath, "@import 'second.css'; .first { margin: 1em; }")
                zipEntry(zip, secondCssPath, "@import 'first.css'; .second { padding: 1em; }")
            }

            val chapter = EpubChapter("Chapter", File(root, chapterPath), chapterPath)
            val book = EpubBook("Book", extractedRoot = root, chapters = listOf(chapter), archiveFile = archive)

            val rendered = EpubEngine.render(book, 0, UserSettings())

            assertTrue(chapter.file.isFile)
            assertTrue(File(root, firstCssPath).isFile)
            assertTrue(File(root, secondCssPath).isFile)
            assertTrue(rendered.html.contains("Chapter text"))
            assertTrue(rendered.html.contains("styles/first.css"))
        } finally {
            root.deleteRecursively()
        }
    }

    private fun zipEntry(zip: ZipOutputStream, path: String, content: String) {
        zip.putNextEntry(ZipEntry(path))
        zip.write(content.toByteArray(Charsets.UTF_8))
        zip.closeEntry()
    }
}