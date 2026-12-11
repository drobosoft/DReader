package com.drobosoft.DReader.reader.pdf

import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.PDDocumentNameDictionary
import com.tom_roush.pdfbox.pdmodel.PDPage
import com.tom_roush.pdfbox.pdmodel.PDDestinationNameTreeNode
import com.tom_roush.pdfbox.pdmodel.common.PDRectangle
import com.tom_roush.pdfbox.pdmodel.interactive.annotation.PDAnnotationLink
import com.tom_roush.pdfbox.pdmodel.interactive.documentnavigation.destination.PDPageFitDestination
import com.tom_roush.pdfbox.pdmodel.interactive.documentnavigation.destination.PDNamedDestination
import com.tom_roush.pdfbox.pdmodel.interactive.documentnavigation.outline.PDDocumentOutline
import com.tom_roush.pdfbox.pdmodel.interactive.documentnavigation.outline.PDOutlineItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files

class PdfInternalLinkTest {
    @Test
    fun linkBoundsFollowTheRenderedCropAndRotation() {
        val bounds = transformPdfLinkBounds(
            bounds = PdfLinkBounds(10f, 20f, 30f, 40f),
            pageWidth = 100,
            pageHeight = 200,
            cropMargins = PdfCropMargins(),
            rotationDegrees = 90,
            targetWidth = 200,
            targetHeight = 100
        )

        assertEquals(PdfLinkBounds(160f, 10f, 180f, 30f), bounds)
    }

    @Test
    fun linkHitTestOnlyMatchesInsideItsBounds() {
        val link = PdfInternalLink(PdfLinkBounds(10f, 20f, 30f, 40f), targetPageIndex = 5)

        assertTrue(link.contains(20f, 30f))
        assertFalse(link.contains(9f, 30f))
        assertEquals(5, link.targetPageIndex)
    }

    @Test
    fun pdfBoxReaderExtractsDirectInternalDestinationAndBounds() {
        val root = Files.createTempDirectory("dreader-pdf-link").toFile()
        val pdfFile = File(root, "internal-link.pdf")
        val sourcePage = PDPage()
        val targetPage = PDPage()
        val document = PDDocument()
        try {
            document.addPage(sourcePage)
            document.addPage(targetPage)
            val link = PDAnnotationLink().apply {
                rectangle = PDRectangle(100f, 100f, 200f, 30f)
                destination = PDPageFitDestination().apply { page = targetPage }
            }
            sourcePage.annotations = listOf(link)
            document.save(pdfFile)
        } finally {
            document.close()
        }

        try {
            val reader = PdfBoxInternalLinkReader(pdfFile)
            try {
                assertEquals(
                    listOf(PdfInternalLink(PdfLinkBounds(100f, 662f, 300f, 692f), targetPageIndex = 1)),
                    reader.readPageLinks(pageIndex = 0, pageWidth = 612, pageHeight = 792)
                )
            } finally {
                reader.close()
            }
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun pdfBoxReaderExtractsNestedOutlineEntriesAndDestinations() {
        val root = Files.createTempDirectory("dreader-pdf-outline").toFile()
        val pdfFile = File(root, "outline.pdf")
        val firstPage = PDPage()
        val secondPage = PDPage()
        val document = PDDocument()
        try {
            document.addPage(firstPage)
            document.addPage(secondPage)
            val section = PDOutlineItem().apply {
                title = "Section"
                destination = PDPageFitDestination().apply { page = secondPage }
            }
            val chapter = PDOutlineItem().apply {
                title = "Chapter"
                destination = PDPageFitDestination().apply { page = firstPage }
                addLast(section)
            }
            document.documentCatalog.documentOutline = PDDocumentOutline().apply { addLast(chapter) }
            document.save(pdfFile)
        } finally {
            document.close()
        }

        try {
            val reader = PdfBoxInternalLinkReader(pdfFile)
            try {
                assertEquals(
                    listOf(
                        PdfOutlineEntry("Chapter", targetPageIndex = 0, level = 0),
                        PdfOutlineEntry("Section", targetPageIndex = 1, level = 1)
                    ),
                    reader.readOutline()
                )
            } finally {
                reader.close()
            }
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun pdfBoxReaderReturnsNoEntriesWhenDocumentHasNoOutline() {
        val root = Files.createTempDirectory("dreader-pdf-no-outline").toFile()
        val pdfFile = File(root, "no-outline.pdf")
        val document = PDDocument()
        try {
            document.addPage(PDPage())
            document.save(pdfFile)
        } finally {
            document.close()
        }

        try {
            val reader = PdfBoxInternalLinkReader(pdfFile)
            try {
                assertTrue(reader.readOutline().isEmpty())
            } finally {
                reader.close()
            }
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun pdfBoxReaderResolvesNamedDestinationsForLinksAndOutlines() {
        val root = Files.createTempDirectory("dreader-pdf-named-destination").toFile()
        val pdfFile = File(root, "named-destination.pdf")
        val sourcePage = PDPage()
        val targetPage = PDPage()
        val document = PDDocument()
        try {
            document.addPage(sourcePage)
            document.addPage(targetPage)
            val destination = PDPageFitDestination().apply { page = targetPage }
            document.documentCatalog.names = PDDocumentNameDictionary(document.documentCatalog).apply {
                dests = PDDestinationNameTreeNode().apply {
                    names = mapOf("target" to destination)
                }
            }
            sourcePage.annotations = listOf(
                PDAnnotationLink().apply {
                    rectangle = PDRectangle(100f, 100f, 200f, 30f)
                    this.destination = PDNamedDestination("target")
                }
            )
            document.documentCatalog.documentOutline = PDDocumentOutline().apply {
                addLast(PDOutlineItem().apply {
                    title = "Named destination"
                    this.destination = PDNamedDestination("target")
                })
            }
            document.save(pdfFile)
        } finally {
            document.close()
        }

        try {
            val reader = PdfBoxInternalLinkReader(pdfFile)
            try {
                assertEquals(
                    listOf(PdfInternalLink(PdfLinkBounds(100f, 662f, 300f, 692f), targetPageIndex = 1)),
                    reader.readPageLinks(pageIndex = 0, pageWidth = 612, pageHeight = 792)
                )
                assertEquals(
                    listOf(PdfOutlineEntry("Named destination", targetPageIndex = 1, level = 0)),
                    reader.readOutline()
                )
            } finally {
                reader.close()
            }
        } finally {
            root.deleteRecursively()
        }
    }

}
