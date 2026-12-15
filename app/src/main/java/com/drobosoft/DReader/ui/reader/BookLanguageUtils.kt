package com.drobosoft.DReader.ui.reader

internal fun normalizeLanguageCode(lang: String): String {
    val clean = lang.trim().lowercase()
    return when {
        clean.startsWith("cs") || clean.startsWith("cz") || clean.contains("czech") || clean.contains("čeština") || clean == "ces" -> "cs"
        clean.startsWith("sk") || clean.contains("slovak") || clean.contains("slovenčina") || clean == "slk" -> "sk"
        clean.startsWith("en") || clean.contains("english") || clean == "eng" -> "en"
        clean.startsWith("de") || clean.contains("german") || clean.contains("deutsch") || clean == "ger" -> "de"
        clean.startsWith("es") || clean.contains("spanish") || clean.contains("español") || clean == "spa" -> "es"
        clean.startsWith("fr") || clean.contains("french") || clean.contains("français") || clean == "fra" -> "fr"
        clean.startsWith("it") || clean.contains("italian") || clean.contains("italiano") || clean == "ita" -> "it"
        clean.startsWith("pl") || clean.contains("polish") || clean.contains("polski") || clean == "pol" -> "pl"
        clean.startsWith("ru") || clean.contains("russian") || clean.contains("русский") || clean == "rus" -> "ru"
        clean.length >= 2 -> clean.take(2)
        else -> clean
    }
}

internal fun isSameLanguage(bookLanguage: String, targetLanguage: String): Boolean {
    if (bookLanguage.isBlank() || targetLanguage.isBlank()) return false
    return normalizeLanguageCode(bookLanguage) == normalizeLanguageCode(targetLanguage)
}
