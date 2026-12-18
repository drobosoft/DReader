package com.drobosoft.DReader.reader.epub

import org.jsoup.nodes.Document
import java.util.Locale

internal object EpubFrontMatterLayout {
    private val frontMatterPattern = Regex("(^|[^a-z])(cover|title[ _-]?page)([^a-z]|$)", RegexOption.IGNORE_CASE)
    private val layoutProperties = setOf(
        "position", "top", "right", "bottom", "left", "inset", "transform", "translate", "float", "clear",
        "page-break-before", "page-break-after", "page-break-inside",
        "break-before", "break-after", "break-inside",
        "-webkit-column-break-before", "-webkit-column-break-after", "-webkit-column-break-inside"
    )

    fun isFrontMatter(chapter: EpubChapter, chapterIndex: Int, document: Document): Boolean {
        val body = document.body()
        val markers = buildList {
            add(chapter.title)
            add(chapter.archivePath)
            add(body.className())
            add(body.id())
            body.attributes().forEach { attribute ->
                if (attribute.key.lowercase(Locale.ROOT).endsWith(":type")) add(attribute.value)
            }
            body.select("[epub\\:type], [*:type]").forEach { element ->
                element.attributes().forEach { attribute ->
                    if (attribute.key.lowercase(Locale.ROOT).endsWith(":type")) add(attribute.value)
                }
            }
        }
        val textLength = body.text().trim().length
        if (markers.any(frontMatterPattern::containsMatchIn) && textLength <= 500) return true

        val imageCount = body.select("img, image").size
        return chapterIndex <= 1 && imageCount == 1 && textLength <= 240
    }

    fun normalizeInlineLayout(document: Document) {
        document.select("[style]").forEach { element ->
            val declarations = element.attr("style").split(';')
                .filter { declaration -> declaration.substringBefore(':').trim().lowercase(Locale.ROOT) !in layoutProperties }
            val normalized = declarations.joinToString(";").trim().trimEnd(';')
            if (normalized.isEmpty()) element.removeAttr("style") else element.attr("style", normalized)
        }
        document.select("svg").forEach { svg ->
            if (svg.attr("preserveAspectRatio").equals("none", ignoreCase = true)) {
                svg.attr("preserveAspectRatio", "xMidYMid meet")
            }
        }
    }
}