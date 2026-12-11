package com.drobosoft.DReader.data.api

data class WiktionaryEntry(
    val term: String,
    val lemma: String? = null,
    val wikiLang: String,
    val ipa: String? = null,
    val partOfSpeech: String? = null,
    val definitions: List<String> = emptyList(),
    val examples: List<String> = emptyList(),
    val etymology: String? = null,
    val inflectionTables: List<List<List<String>>> = emptyList(),
    val synonyms: List<String> = emptyList(),
    val antonyms: List<String> = emptyList(),
    val audioUrl: String? = null
) {
    fun isEmpty(): Boolean = definitions.isEmpty() && ipa == null && etymology == null && inflectionTables.isEmpty() && synonyms.isEmpty() && antonyms.isEmpty() && audioUrl == null

    fun toPlainText(): String = buildString {
        if (!lemma.isNullOrBlank() && !lemma.equals(term, ignoreCase = true)) {
            append("$term → $lemma\n")
        }
        val meta = listOfNotNull(partOfSpeech, ipa).joinToString("  •  ")
        if (meta.isNotBlank()) append("$meta\n\n")
        definitions.forEachIndexed { i, def -> append("${i + 1}. $def\n") }
    }.trim()
}
