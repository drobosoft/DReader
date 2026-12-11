package com.drobosoft.DReader.ui.reader

import org.json.JSONObject

data class TermExample(
    val original: String,
    val translated: String
)

data class WordBreakdown(
    val word: String,
    val translation: String
)

data class TermExplanation(
    val term: String,
    val translation: String,
    val lemma: String,
    val grammar: String,
    val explanation: String,
    val alternatives: List<String>,
    val examples: List<TermExample>,
    val wordBreakdown: List<WordBreakdown> = emptyList(),
    val pronunciationIpa: String = "",
    val ipa: String? = null,
    val etymology: String? = null,
    val inflectionTables: List<List<List<String>>> = emptyList(),
    val synonyms: List<String> = emptyList(),
    val antonyms: List<String> = emptyList(),
    val audioUrl: String? = null
) {
    companion object {
        fun fromJson(term: String, json: String): TermExplanation? {
            return try {
                val obj = JSONObject(json)
                
                val examplesArray = obj.optJSONArray("examples")
                val examples = mutableListOf<TermExample>()
                if (examplesArray != null) {
                    for (i in 0 until examplesArray.length()) {
                        val ex = examplesArray.getJSONObject(i)
                        examples.add(TermExample(ex.getString("original"), ex.getString("translated")))
                    }
                }

                val altsArray = obj.optJSONArray("alternatives")
                val alternatives = mutableListOf<String>()
                if (altsArray != null) {
                    for (i in 0 until altsArray.length()) {
                        alternatives.add(altsArray.getString(i))
                    }
                }

                val breakdownArray = obj.optJSONArray("wordBreakdown")
                val breakdown = mutableListOf<WordBreakdown>()
                if (breakdownArray != null) {
                    for (i in 0 until breakdownArray.length()) {
                        val itm = breakdownArray.getJSONObject(i)
                        breakdown.add(WordBreakdown(itm.getString("word"), itm.getString("translation")))
                    }
                }

                TermExplanation(
                    term = term,
                    translation = obj.optString("translation", ""),
                    lemma = obj.optString("lemma", ""),
                    grammar = obj.optString("grammar", ""),
                    explanation = obj.optString("explanation", ""),
                    alternatives = alternatives,
                    examples = examples,
                    wordBreakdown = breakdown,
                    pronunciationIpa = obj.optString("pronunciationIpa", "").trim()
                )
            } catch (e: Exception) {
                null
            }
        }
    }
}
