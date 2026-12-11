package com.drobosoft.DReader.data.api

object TranslationTextCleaner {
    fun clean(text: String): String {
        var result = text
        val currentRegex = Regex("<current>(.*?)</current>", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
        val match = currentRegex.find(result)
        if (match != null) return match.groupValues[1].trim()
        val tagsToStrip = listOf("before", "after", "previous", "context", "current")
        tagsToStrip.forEach { tag ->
            result = result.replace(Regex("<$tag>.*?</$tag>", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE)), "")
        }
        result = result.replace(Regex("<[^>]*>"), "")
        return result.trim()
    }
}