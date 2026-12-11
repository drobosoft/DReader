package com.drobosoft.DReader.reader.epub

import org.jsoup.nodes.Document
import java.util.Locale

internal object EpubScriptSanitizer {
    private val eventHandlerAttribute = Regex("^on[a-z]+$", RegexOption.IGNORE_CASE)
    private val scriptUrlAttributes = setOf("href", "src", "xlink:href", "action", "formaction", "data")

    fun sanitize(document: Document) {
        document.select("script").remove()
        document.select("iframe").forEach { it.attr("sandbox", "") }

        document.getAllElements().forEach { element ->
            val unsafeAttributes = element.attributes().asList().filter { attribute ->
                eventHandlerAttribute.matches(attribute.key) ||
                    (attribute.key.lowercase(Locale.ROOT) in scriptUrlAttributes &&
                        attribute.value.trimStart().startsWith("javascript:", ignoreCase = true))
            }
            unsafeAttributes.forEach { element.removeAttr(it.key) }
        }
    }
}