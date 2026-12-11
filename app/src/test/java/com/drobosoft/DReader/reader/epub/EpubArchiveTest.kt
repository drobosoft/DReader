package com.drobosoft.DReader.reader.epub

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.fail
import org.junit.Test
import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class EpubArchiveTest {
    @Test
    fun normalizesRelativeTargetsAndRejectsArchiveTraversal() {
        assertEquals(
            EpubTarget("OPS/images/cover.png", "cover"),
            EpubArchive.resolveHref("OPS/text/chapter.xhtml", "../images/cover.png#cover"),
        )
        assertEquals(
            EpubTarget("OPS/text/chapter.xhtml", "section"),
            EpubArchive.resolveHref("OPS/text/chapter.xhtml", "#section"),
        )

        try {
            normalizeArchivePath("../../outside.txt")
            fail("Expected paths escaping the archive to be rejected")
        } catch (_: IOException) {
            // Expected.
        }
    }

    @Test
    fun countsVisibleTextWithoutCountingEntitiesScriptsOrStylesAsContent() {
        val html = """
            <html><body><p>One&nbsp;Two&CounterClockwiseContourIntegral;Three</p>
            <script>hidden script text</script><style>hidden style text</style></body></html>
        """.trimIndent()

        assertEquals("One Two Three".length, extractBodyPlainTextLength(html))
    }

    @Test
    fun countsOnlyTextBetweenFragmentTargets() {
        val html = """
            <html><body>
            <h1 id="first">Alpha</h1><p>First section</p>
            <h1 id="second">Beta</h1><p>Second section</p>
            </body></html>
        """.trimIndent()

        assertEquals("Alpha First section".length, estimateSlicedPlainTextLength(html, "#first", "#second"))
        assertEquals("Beta Second section".length, estimateSlicedPlainTextLength(html, "#second", null))
    }

    @Test
    fun opensPackageAndBuildsLogicalChaptersFromNavigation() {
        val root = Files.createTempDirectory("dreader-epub-archive").toFile()
        try {
            val archiveFile = File(root, "book.epub")
            val coverBytes = byteArrayOf(1, 2, 3, 4)
            ZipOutputStream(archiveFile.outputStream()).use { zip ->
                zipEntry(
                    zip,
                    "META-INF/container.xml",
                    """<?xml version="1.0"?><container xmlns="urn:oasis:names:tc:opendocument:xmlns:container"><rootfiles><rootfile full-path="OPS/package.opf" media-type="application/oebps-package+xml"/></rootfiles></container>""",
                )
                zipEntry(
                    zip,
                    "OPS/package.opf",
                    """<?xml version="1.0"?>
                        <package xmlns="http://www.idpf.org/2007/opf" xmlns:dc="http://purl.org/dc/elements/1.1/" version="3.0">
                          <metadata><dc:title>Archive Test</dc:title><dc:creator>Author</dc:creator></metadata>
                          <manifest>
                            <item id="nav" href="nav.xhtml" media-type="application/xhtml+xml" properties="nav"/>
                            <item id="chapter" href="text/chapter.xhtml" media-type="application/xhtml+xml"/>
                            <item id="cover" href="images/cover.png" media-type="image/png" properties="cover-image"/>
                          </manifest>
                          <spine><itemref idref="chapter"/></spine>
                        </package>""".trimIndent(),
                )
                zipEntry(
                    zip,
                    "OPS/nav.xhtml",
                    """<?xml version="1.0"?>
                        <html xmlns="http://www.w3.org/1999/xhtml" xmlns:epub="http://www.idpf.org/2007/ops">
                          <body><nav epub:type="toc"><ol><li><a href="text/chapter.xhtml#start">First chapter</a></li></ol></nav></body>
                        </html>""".trimIndent(),
                )
                zipEntry(
                    zip,
                    "OPS/text/chapter.xhtml",
                    """<html xmlns="http://www.w3.org/1999/xhtml"><body><h1 id="start">First chapter</h1><p>Text in the chapter.</p></body></html>""",
                )
                zip.putNextEntry(ZipEntry("OPS/images/cover.png"))
                zip.write(coverBytes)
                zip.closeEntry()
            }

            EpubArchive.open(archiveFile, root, "Fallback").use { epub ->
                assertEquals("Archive Test", epub.title)
                assertEquals("Author", epub.author)
                assertEquals("OPS/images/cover.png", epub.coverPath)
                assertEquals(1, epub.logicalChapters.size)
                assertEquals("First chapter", epub.logicalChapters.single().title)
                assertEquals("start", epub.logicalChapters.single().fragment)
                assertEquals("OPS/text/chapter.xhtml", epub.logicalChapters.single().segments.single().archivePath)
                assertArrayEquals(coverBytes, epub.readAssetOrNull("OPS/images/cover.png")?.bytes)
                assertNotNull(epub.readAssetOrNull("OPS/text/chapter.xhtml"))
            }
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
