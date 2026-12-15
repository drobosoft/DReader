package com.drobosoft.DReader.ui.reader

internal object BookmarkSnippetExtractor {
    fun extractCleanSnippet(
        plainText: String,
        progressFraction: Float,
        targetLength: Int = 180,
    ): String {
        if (plainText.isBlank()) return ""
        val cleanText = plainText.replace("\\s+".toRegex(), " ").trim()
        if (cleanText.length <= targetLength) return cleanText

        val rawStart = (cleanText.length * progressFraction.toDouble()).toInt().coerceIn(0, cleanText.length - 1)
        var start = rawStart
        var foundSentenceStart = -1
        for (i in (start downTo (start - 200).coerceAtLeast(0))) {
            if (i == 0) {
                foundSentenceStart = 0
                break
            }
            if (i >= 2 && (cleanText[i - 2] == '.' || cleanText[i - 2] == '!' || cleanText[i - 2] == '?') &&
                cleanText[i - 1].isWhitespace() &&
                (cleanText[i].isUpperCase() || cleanText[i].isLetter())
            ) {
                foundSentenceStart = i
                break
            }
        }
        if (foundSentenceStart != -1) {
            start = foundSentenceStart
        } else {
            for (i in (start until (start + 100).coerceAtMost(cleanText.length - 1))) {
                if (i >= 2 &&
                    (cleanText[i - 2] == '.' || cleanText[i - 2] == '!' || cleanText[i - 2] == '?') &&
                    cleanText[i - 1].isWhitespace() &&
                    (cleanText[i].isUpperCase() || cleanText[i].isLetter())
                ) {
                    start = i
                    foundSentenceStart = i
                    break
                }
            }
        }
        if (start > 0 && !cleanText[start - 1].isWhitespace() && foundSentenceStart == -1) {
            while (start < cleanText.length && !cleanText[start].isWhitespace()) start++
            while (start < cleanText.length && cleanText[start].isWhitespace()) start++
        }
        if (start >= cleanText.length) start = (cleanText.length - targetLength).coerceAtLeast(0)
        var end = (start + targetLength).coerceAtMost(cleanText.length)
        if (end < cleanText.length && !cleanText[end].isWhitespace()) {
            val lastSpace = cleanText.lastIndexOf(' ', end)
            if (lastSpace > start) end = lastSpace
        }
        val snippet = cleanText.substring(start, end).trim(' ', ',', '.', ';', ':', '-', '—', '“', '”', '"', '\'')
        if (snippet.isBlank()) return ""
        val prefix = if (start > 0 && foundSentenceStart == -1) "…" else ""
        val suffix = if (end < cleanText.length) "…" else ""
        return "$prefix$snippet$suffix"
    }
}
