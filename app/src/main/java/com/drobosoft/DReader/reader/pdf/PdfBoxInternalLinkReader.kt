package com.drobosoft.DReader.reader.pdf

import com.tom_roush.pdfbox.io.MemoryUsageSetting
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.pdmodel.interactive.action.PDActionGoTo
import com.tom_roush.pdfbox.pdmodel.interactive.annotation.PDAnnotationLink
import com.tom_roush.pdfbox.pdmodel.interactive.documentnavigation.destination.PDDestination
import com.tom_roush.pdfbox.pdmodel.interactive.documentnavigation.destination.PDNamedDestination
import com.tom_roush.pdfbox.pdmodel.interactive.documentnavigation.destination.PDPageDestination
import com.tom_roush.pdfbox.pdmodel.interactive.documentnavigation.outline.PDOutlineNode
import java.io.Closeable
import java.io.File

internal class PdfBoxInternalLinkReader(private val pdfFile: File) : Closeable {
    private var document: PDDocument? = null

    fun readOutline(): List<PdfOutlineEntry> {
        val pdf = document ?: PDDocument
            .load(pdfFile, MemoryUsageSetting.setupTempFileOnly())
            .also { document = it }
        val outline = pdf.documentCatalog.documentOutline ?: return emptyList()
        val entries = mutableListOf<PdfOutlineEntry>()

        fun appendChildren(parent: PDOutlineNode, level: Int) {
            var child = parent.firstChild
            while (child != null) {
                val title = child.title?.trim().orEmpty()
                if (title.isNotEmpty()) {
                    val destination = (child.action as? PDActionGoTo)?.destination ?: child.destination
                    val targetPageIndex = resolvePageDestination(pdf, destination)
                        ?.retrievePageNumber()
                        ?.takeIf { it in 0 until pdf.numberOfPages }
                    entries += PdfOutlineEntry(title, targetPageIndex, level)
                }
                appendChildren(child, level + 1)
                child = child.nextSibling
            }
        }

        appendChildren(outline, 0)
        return entries
    }

    private fun resolvePageDestination(pdf: PDDocument, destination: PDDestination?): PDPageDestination? {
        if (destination is PDPageDestination) return destination
        val name = (destination as? PDNamedDestination)?.namedDestination ?: return null
        val catalog = pdf.documentCatalog
        return catalog.names?.dests?.getValue(name)
            ?: (catalog.dests?.getDestination(name) as? PDPageDestination)
    }

    fun readPageLinks(pageIndex: Int, pageWidth: Int, pageHeight: Int): List<PdfInternalLink> {
        val pdf = document ?: PDDocument
            .load(pdfFile, MemoryUsageSetting.setupTempFileOnly())
            .also { document = it }
        val pdfPage = pdf.getPage(pageIndex)
        val cropBox = pdfPage.cropBox
        val cropWidth = cropBox.width
        val cropHeight = cropBox.height
        if (cropWidth <= 0f || cropHeight <= 0f) return emptyList()

        return pdfPage.annotations.mapNotNull { annotation ->
            val link = annotation as? PDAnnotationLink ?: return@mapNotNull null
            val destination = (link.action as? PDActionGoTo)?.destination ?: link.destination
            val targetPageIndex = resolvePageDestination(pdf, destination)?.retrievePageNumber()
                ?: return@mapNotNull null
            if (targetPageIndex !in 0 until pdf.numberOfPages) return@mapNotNull null

            val rect = link.rectangle ?: return@mapNotNull null
            val bounds = toRendererBounds(
                left = rect.lowerLeftX,
                bottom = rect.lowerLeftY,
                right = rect.upperRightX,
                top = rect.upperRightY,
                cropLeft = cropBox.lowerLeftX,
                cropTop = cropBox.upperRightY,
                cropWidth = cropWidth,
                cropHeight = cropHeight,
                pageRotation = pdfPage.rotation,
                pageWidth = pageWidth,
                pageHeight = pageHeight
            ) ?: return@mapNotNull null

            PdfInternalLink(bounds, targetPageIndex)
        }
    }

    private fun toRendererBounds(
        left: Float,
        bottom: Float,
        right: Float,
        top: Float,
        cropLeft: Float,
        cropTop: Float,
        cropWidth: Float,
        cropHeight: Float,
        pageRotation: Int,
        pageWidth: Int,
        pageHeight: Int
    ): PdfLinkBounds? {
        val sourceBounds = listOf(
            (left - cropLeft) to (cropTop - top),
            (right - cropLeft) to (cropTop - top),
            (right - cropLeft) to (cropTop - bottom),
            (left - cropLeft) to (cropTop - bottom)
        )
        val rotation = ((pageRotation % 360) + 360) % 360
        val rotatedWidth = if (rotation == 90 || rotation == 270) cropHeight else cropWidth
        val rotatedHeight = if (rotation == 90 || rotation == 270) cropWidth else cropHeight
        if (rotatedWidth <= 0f || rotatedHeight <= 0f) return null

        val rendererBounds = sourceBounds.map { (x, y) ->
            val rotated = when (rotation) {
                90 -> (cropHeight - y) to x
                180 -> (cropWidth - x) to (cropHeight - y)
                270 -> y to (cropWidth - x)
                else -> x to y
            }
            (rotated.first * pageWidth / rotatedWidth) to (rotated.second * pageHeight / rotatedHeight)
        }

        return PdfLinkBounds(
            left = rendererBounds.minOf { it.first },
            top = rendererBounds.minOf { it.second },
            right = rendererBounds.maxOf { it.first },
            bottom = rendererBounds.maxOf { it.second }
        )
    }

    override fun close() {
        document?.close()
        document = null
    }
}
