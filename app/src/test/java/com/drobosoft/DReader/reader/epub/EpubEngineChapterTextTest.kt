package com.drobosoft.DReader.reader.epub

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class EpubEngineChapterTextTest {
    @Test
    fun readsUnrenderedChapterDirectlyFromArchiveWithoutExtractingIt() = runTest {
        val root = Files.createTempDirectory("dreader-epub-search").toFile()
        try {
            val archive = File(root, "book.epub")
            val archivePath = "OEBPS/chapter.xhtml"
            val source = "<html><body><p>Searchable chapter text</p></body></html>"
            ZipOutputStream(archive.outputStream()).use { zip ->
                zip.putNextEntry(ZipEntry(archivePath))
                zip.write(source.toByteArray(Charsets.UTF_8))
                zip.closeEntry()
            }

            val chapter = EpubChapter("Chapter", File(root, archivePath), archivePath)
            val book = EpubBook("Book", extractedRoot = root, chapters = listOf(chapter), archiveFile = archive)

            assertEquals(source, EpubEngine.readChapterText(book, chapter))
            assertFalse(chapter.file.exists())
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun prefersAlreadyExtractedChapterContents() = runTest {
        val root = Files.createTempDirectory("dreader-epub-search").toFile()
        try {
            val archive = File(root, "book.epub")
            val archivePath = "OEBPS/chapter.xhtml"
            ZipOutputStream(archive.outputStream()).use { zip ->
                zip.putNextEntry(ZipEntry(archivePath))
                zip.write("archive copy".toByteArray())
                zip.closeEntry()
            }

            val chapterFile = File(root, "extracted/chapter.xhtml").apply {
                parentFile?.mkdirs()
                writeText("rendered copy")
            }
            val chapter = EpubChapter("Chapter", chapterFile, archivePath)
            val book = EpubBook("Book", extractedRoot = root, chapters = listOf(chapter), archiveFile = archive)

            assertEquals("rendered copy", EpubEngine.readChapterText(book, chapter))
            assertTrue(chapterFile.isFile)
        } finally {
            root.deleteRecursively()
        }
    }
}