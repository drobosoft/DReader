package com.drobosoft.DReader.data.api

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.os.Build
import android.util.Log
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.zip.GZIPInputStream

class LemmaResolver(context: Context) {

    private val appContext = context.applicationContext
    private val dbFile: File by lazy {
        val target = appContext.getDatabasePath(DB_FILE_NAME)
        if (!target.exists() || target.length() == 0L) {
            target.parentFile?.mkdirs()
            cleanupOldVersions(target.parentFile)
            extractAssetToTarget(target)
        }
        target
    }

    private val db: SQLiteDatabase? by lazy {
        if (dbFile.exists() && dbFile.length() > 0L) {
            try {
                SQLiteDatabase.openDatabase(
                    dbFile.path,
                    null,
                    SQLiteDatabase.OPEN_READONLY,
                )
            } catch (e: Exception) {
                logWarning(
                    "Failed to open lemma database ${dbFile.name}; deleting corrupt file",
                    e,
                )
                dbFile.delete()
                null
            }
        } else {
            null
        }
    }

    private fun extractAssetToTarget(target: File) {
        val temp = File(target.parentFile, "$DB_FILE_NAME.tmp")
        try {
            val gzipOpened = runCatching { appContext.assets.open(ASSET_GZ_NAME) }.getOrNull()
            if (gzipOpened != null) {
                gzipOpened.use { raw ->
                    GZIPInputStream(raw).use { gzip ->
                        temp.outputStream().use { output -> gzip.copyTo(output) }
                    }
                }
            } else {
                appContext.assets.open(ASSET_PLAIN_NAME).use { input ->
                    temp.outputStream().use { output -> input.copyTo(output) }
                }
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                Files.move(
                    temp.toPath(),
                    target.toPath(),
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE,
                )
            } else {
                check(temp.renameTo(target)) { "Failed to rename $temp to $target" }
            }
        } catch (e: Exception) {
            logWarning("Failed to extract lemma database from assets", e)
            if (temp.exists()) temp.delete()
        }
    }

    private fun logWarning(message: String, error: Exception) {
        try {
            Log.w(TAG, message, error)
        } catch (_: RuntimeException) {
            // Android's Log methods are unavailable in local JVM unit tests.
        }
    }

    private fun cleanupOldVersions(dir: File?) {
        dir?.listFiles { file ->
            file.name.startsWith("lemma_index") && file.name != DB_FILE_NAME
        }?.forEach { it.delete() }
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

    private companion object {
        const val TAG = "LemmaResolver"
        const val DB_VERSION = 1
        const val DB_FILE_NAME = "lemma_index_v$DB_VERSION.db"
        const val ASSET_GZ_NAME = "lemma_index.db.gz"
        const val ASSET_PLAIN_NAME = "lemma_index.db"
    }
}
