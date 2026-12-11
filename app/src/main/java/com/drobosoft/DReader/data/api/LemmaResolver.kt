package com.drobosoft.DReader.data.api

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import java.io.File

class LemmaResolver(private val context: Context) {

    private val dbFile: File by lazy {
        val target = context.getDatabasePath("lemma_index.db")
        if (!target.exists()) {
            target.parentFile?.mkdirs()
            try {
                context.assets.open("lemma_index.db").use { input ->
                    target.outputStream().use { output -> input.copyTo(output) }
                }
            } catch (_: Exception) {
                // Asset might not exist or copy failed
            }
        }
        target
    }

    private val db: SQLiteDatabase? by lazy {
        if (dbFile.exists() && dbFile.length() > 0) {
            try {
                SQLiteDatabase.openDatabase(
                    dbFile.path,
                    null,
                    SQLiteDatabase.OPEN_READONLY
                )
            } catch (_: Exception) {
                null
            }
        } else {
            null
        }
    }

    /**
     * Vrátí seznam kandidátních základních tvarů (lemmat) pro dané slovo.
     * První v pořadí jsou shody z Wiktionary indexu, poté pravidlový fallback.
     */
    fun resolve(word: String, languageCode: String): List<String> {
        val lang = languageCode.lowercase().take(2)
        if (lang != "de" && lang != "en") return listOf(word)

        val cleaned = word.trim().trim { !it.isLetter() && it != '-' && it != '\'' }
        if (cleaned.isEmpty()) return listOf(word)

        val results = linkedSetOf<String>()
        val lower = cleaned.lowercase()

        db?.let { database ->
            if (database.isOpen) {
                try {
                    database.rawQuery(
                        "SELECT lemma FROM lemmas WHERE lang = ? AND form = ? LIMIT 5",
                        arrayOf(lang, lower)
                    ).use { cursor ->
                        while (cursor.moveToNext()) {
                            results.add(cursor.getString(0))
                        }
                    }
                } catch (_: Exception) {
                }
            }
        }

        if (results.isEmpty()) {
            fallbackStem(cleaned, lang)?.let { results.add(it) }
        }

        return results.toList()
    }

    private fun fallbackStem(word: String, lang: String): String? {
        val lower = word.lowercase()
        if (lower.length < 4) return null

        return when (lang) {
            "en" -> when {
                lower.endsWith("ies") && lower.length > 4 -> lower.dropLast(3) + "y"
                lower.endsWith("ing") && lower.length > 5 -> lower.dropLast(3)
                lower.endsWith("ed") && lower.length > 4 -> lower.dropLast(2)
                lower.endsWith("es") && lower.length > 4 -> lower.dropLast(2)
                lower.endsWith("s") && !lower.endsWith("ss") -> lower.dropLast(1)
                else -> null
            }
            "de" -> when {
                lower.endsWith("ern") && lower.length > 5 -> word.dropLast(2)
                lower.endsWith("en") && lower.length > 4 -> word.dropLast(2)
                lower.endsWith("er") || lower.endsWith("es") || lower.endsWith("em") -> word.dropLast(2)
                lower.endsWith("e") || lower.endsWith("n") || lower.endsWith("s") -> word.dropLast(1)
                else -> null
            }
            else -> null
        }
    }

    fun close() {
        db?.let { if (it.isOpen) it.close() }
    }
}
