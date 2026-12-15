package com.drobosoft.DReader.data

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.database.Cursor
import android.net.Uri
import android.util.Log
import com.drobosoft.DReader.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

data class OnyxPagePosition(
    val chapterIndex: Int,
    val nodePosition: Int = 0,
    val textStartOffset: Int = 0,
    val textEndOffset: Int = 0,
    val chapterStartPosition: Int = 0,
    val chapterEndPosition: Int = 0,
    val chapterId: String? = null,
    val xpath: List<Int> = emptyList()
)

interface ContentProviderOperations {
    fun query(uriString: String, projection: Array<out String>?, selection: String?, selectionArgs: Array<out String>?, sortOrder: String?): Cursor?
    fun insert(uriString: String, values: Map<String, Any?>): String?
    fun update(uriString: String, values: Map<String, Any?>, selection: String?, selectionArgs: Array<out String>?): Int
}

class DefaultContentProviderOperations(private val context: Context) : ContentProviderOperations {
    private fun parseUri(uriString: String): Uri {
        return try {
            Uri.parse(uriString)
        } catch (_: Exception) {
            Uri.EMPTY
        }
    }

    override fun query(uriString: String, projection: Array<out String>?, selection: String?, selectionArgs: Array<out String>?, sortOrder: String?): Cursor? {
        return context.contentResolver?.query(parseUri(uriString), projection, selection, selectionArgs, sortOrder)
    }

    private fun mapToContentValues(map: Map<String, Any?>): ContentValues {
        return ContentValues().apply {
            for ((k, v) in map) {
                when (v) {
                    is String -> put(k, v)
                    is Int -> put(k, v)
                    is Long -> put(k, v)
                    is Float -> put(k, v)
                    is Double -> put(k, v)
                    is Boolean -> put(k, v)
                    is ByteArray -> put(k, v)
                    else -> put(k, v?.toString())
                }
            }
        }
    }

    override fun insert(uriString: String, values: Map<String, Any?>): String? {
        val uri = parseUri(uriString)
        val resultUri = context.contentResolver?.insert(uri, mapToContentValues(values))
        return resultUri?.toString()
    }

    override fun update(uriString: String, values: Map<String, Any?>, selection: String?, selectionArgs: Array<out String>?): Int {
        val uri = parseUri(uriString)
        return context.contentResolver?.update(uri, mapToContentValues(values), selection, selectionArgs) ?: 0
    }
}

class OnyxMetadataSync(
    private val context: Context? = null,
    private val ops: ContentProviderOperations = context?.let { DefaultContentProviderOperations(it) } 
        ?: object : ContentProviderOperations {
            override fun query(uriString: String, projection: Array<out String>?, selection: String?, selectionArgs: Array<out String>?, sortOrder: String?): Cursor? = null
            override fun insert(uriString: String, values: Map<String, Any?>): String? = null
            override fun update(uriString: String, values: Map<String, Any?>, selection: String?, selectionArgs: Array<out String>?): Int = 0
        },
    private val logger: (String, String) -> Unit = { tag, msg ->
            if (BuildConfig.DEBUG) {
                try {
                    Log.d(tag, msg)
                } catch (_: RuntimeException) {}
            }
    }
) {

    companion object {
        private const val TAG = "OnyxMetadataSync"
        private const val METADATA_URI_STRING = "content://com.onyx.content.database.ContentProvider/Metadata"
        private const val STATISTICS_URI_STRING = "content://com.onyx.kreader.statistics.provider/OnyxStatisticsModel"
        private var columnsLogged = false
    }

    private val hasMetadataProvider: Boolean by lazy {
        context == null || context.packageManager.resolveContentProvider(
            "com.onyx.content.database.ContentProvider",
            0,
        ) != null
    }

    private val hasStatisticsProvider: Boolean by lazy {
        context == null || context.packageManager.resolveContentProvider(
            "com.onyx.kreader.statistics.provider",
            0,
        ) != null
    }

    suspend fun readMetadata(bookPath: String): String = withContext(Dispatchers.IO) {
        if (!hasMetadataProvider) return@withContext "Metadata provider unavailable"
        if (bookPath.isBlank()) return@withContext "Empty bookPath"

        val searchFileName = bookPath.substringAfterLast('/')

        val selection = "nativeAbsolutePath = ? OR location = ? OR nocasePath = ? OR name = ? OR nativeAbsolutePath LIKE ?"
        val selectionArgs = arrayOf(bookPath, bookPath, bookPath, searchFileName, "%$searchFileName%")

        val reqLog = StringBuilder()
        reqLog.appendLine("=== ONYX METADATA READ REQUEST ===")
        reqLog.appendLine("URI: $METADATA_URI_STRING")
        reqLog.appendLine("Selection: $selection")
        reqLog.appendLine("SelectionArgs: [${selectionArgs.joinToString(", ")}]")
        logger(TAG, reqLog.toString())

        val resultSummary = StringBuilder()

        try {
            ops.query(METADATA_URI_STRING, null, selection, selectionArgs, null)?.use { cursor ->
                val rowCount = cursor.count
                val colCount = cursor.columnCount
                logger(TAG, "=== ONYX METADATA READ RESPONSE: Found $rowCount row(s), $colCount column(s) ===")
                resultSummary.appendLine("Found $rowCount row(s)")

                var rowIndex = 0
                while (cursor.moveToNext()) {
                    rowIndex++
                    logger(TAG, "--- Row $rowIndex ---")
                    resultSummary.appendLine("--- Row $rowIndex ---")

                    for (i in 0 until colCount) {
                        val colName = cursor.getColumnName(i)
                        val value = try {
                            cursor.getString(i) ?: "null"
                        } catch (e: Exception) {
                            "<error: ${e.message}>"
                        }
                        val line = "  $colName = $value"
                        logger(TAG, line)
                        resultSummary.appendLine(line)
                    }
                }
            } ?: run {
                logger(TAG, "=== ONYX METADATA READ RESPONSE: Query returned null cursor ===")
                resultSummary.appendLine("Query returned null cursor")
            }
        } catch (e: Exception) {
            val errLine = "=== ONYX METADATA READ ERROR: ${e.message} ==="
            logger(TAG, errLine)
            resultSummary.appendLine(errLine)
        }

        resultSummary.toString()
    }

    suspend fun ensureMetadataPopulated(
        bookPath: String,
        title: String,
        author: String,
        publisher: String,
        language: String,
        isbn: String,
        description: String
    ) = withContext(Dispatchers.IO) {
        if (!hasMetadataProvider) return@withContext
        if (bookPath.isBlank()) return@withContext

        try {
            val searchFileName = bookPath.substringAfterLast('/')
            val selection = "nativeAbsolutePath = ? OR location = ? OR nocasePath = ? OR name = ?"
            val selectionArgs = arrayOf(bookPath, bookPath, bookPath, searchFileName)

            var existingTitle: String? = null
            var existingAuthor: String? = null

            try {
                ops.query(METADATA_URI_STRING, arrayOf("title", "authors", "nativeAbsolutePath"), selection, selectionArgs, null)?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val titleIdx = cursor.getColumnIndex("title").takeIf { it != -1 }
                        val authorsIdx = cursor.getColumnIndex("authors").takeIf { it != -1 }
                        if (titleIdx != null) existingTitle = cursor.getString(titleIdx)
                        if (authorsIdx != null) existingAuthor = cursor.getString(authorsIdx)
                    }
                }
            } catch (e: Exception) {
                logger(TAG, "Metadata query for checking empty fields failed: ${e.message}")
            }

            if (existingTitle.isNullOrBlank() || existingAuthor.isNullOrBlank()) {
                val now = System.currentTimeMillis()
                val values = mutableMapOf<String, Any?>(
                    "title" to title,
                    "authors" to author,
                    "publisher" to publisher,
                    "language" to language,
                    "ISBN" to isbn,
                    "description" to description,
                    "nativeAbsolutePath" to bookPath,
                    "nocasePath" to bookPath,
                    "location" to bookPath,
                    "name" to searchFileName,
                    "lastAccess" to now,
                    "updatedAt" to now
                )

                val rowsUpdated = ops.update(METADATA_URI_STRING, values, selection, selectionArgs)
                if (rowsUpdated > 0) {
                    logger(TAG, "Successfully populated missing book metadata for $searchFileName")
                } else {
                    try {
                        ops.insert(METADATA_URI_STRING, values)
                        logger(TAG, "Successfully inserted book metadata for $searchFileName")
                    } catch (e: Exception) {
                        logger(TAG, "Metadata population insert failed: ${e.message}")
                    }
                }
            }
        } catch (e: Exception) {
            logger(TAG, "ensureMetadataPopulated failed safely: ${e.message}")
        }
    }

    suspend fun sync(
        bookPath: String,
        currentPage: Int,
        totalPages: Int,
        fileName: String = "",
        bookTitle: String = "",
        position: OnyxPagePosition? = null
    ) = withContext(Dispatchers.IO) {
        if (!hasMetadataProvider && !hasStatisticsProvider) return@withContext
        if (bookPath.isBlank()) return@withContext

        if (position != null && position.chapterIndex < 0) {
            logger(TAG, "Invalid chapter index in OnyxPagePosition: ${position.chapterIndex}")
            return@withContext
        }

        try {
            val searchFileName = fileName.ifBlank { bookPath.substringAfterLast('/') }

            var docId: String? = null
            var md5: String? = null

            if (hasMetadataProvider) {
                // Inspect columns once for diagnostics if needed
                if (!columnsLogged) {
                    try {
                        ops.query(METADATA_URI_STRING, null, null, null, null)?.use { cursor ->
                            logger(TAG, "Available Metadata columns: ${cursor.columnNames.joinToString(", ")}")
                            columnsLogged = true
                        }
                    } catch (e: Exception) {
                        logger(TAG, "Column inspection query failed: ${e.message}")
                    }
                }

                val progressStr = "$currentPage/$totalPages"
                val now = System.currentTimeMillis()
                val readingStatus = if (currentPage >= totalPages && totalPages > 1) 2 else 1

                val selection = "nativeAbsolutePath = ? OR location = ? OR nocasePath = ? OR name = ?"
                val selectionArgs = arrayOf(bookPath, bookPath, bookPath, searchFileName)

                // Query provider values used to associate BOOX reading statistics.
                try {
                    ops.query(METADATA_URI_STRING, arrayOf("uuid", "hashTag", "nativeAbsolutePath", "progress", "readingStatus"), selection, selectionArgs, null)?.use { cursor ->
                        if (cursor.moveToFirst()) {
                            val uuidIdx = cursor.getColumnIndex("uuid").takeIf { it != -1 }
                            val md5Idx = cursor.getColumnIndex("hashTag").takeIf { it != -1 }
                            if (uuidIdx != null) docId = cursor.getString(uuidIdx)
                            if (md5Idx != null) md5 = cursor.getString(md5Idx)
                        }
                    }
                } catch (e: Exception) {
                    logger(TAG, "Metadata query for docId/md5 failed: ${e.message}")
                }

                // Only update reading progress and timestamps, never scanned book metadata.
                val values = mutableMapOf<String, Any?>(
                    "progress" to progressStr,
                    "readingStatus" to readingStatus,
                    "lastAccess" to now,
                    "updatedAt" to now,
                    "type" to "epub"
                )

                val writeLog = StringBuilder()
                writeLog.appendLine("=== ONYX METADATA WRITE REQUEST ===")
                writeLog.appendLine("URI: $METADATA_URI_STRING")
                writeLog.appendLine("Selection: $selection")
                writeLog.appendLine("SelectionArgs: [${selectionArgs.joinToString(", ")}]")
                writeLog.appendLine("Values Payload:")
                for ((k, v) in values) {
                    writeLog.appendLine("  $k = $v")
                }
                logger(TAG, writeLog.toString())

                try {
                    val rowsUpdated = ops.update(METADATA_URI_STRING, values, selection, selectionArgs)
                    logger(TAG, "=== ONYX METADATA WRITE RESPONSE: Primary update returned rowsUpdated=$rowsUpdated ===")

                    if (rowsUpdated > 0) {
                        logger(TAG, "SUCCESS: Updated $rowsUpdated record(s) in Metadata for $searchFileName ($progressStr)")
                    } else {
                        val altSelection = "nativeAbsolutePath LIKE ? OR nocasePath LIKE ? OR location LIKE ?"
                        val altArgs = arrayOf("%$searchFileName%", "%$searchFileName%", "%$searchFileName%")
                        logger(TAG, "Primary update affected 0 rows. Trying LIKE update with selection: $altSelection, args: [${altArgs.joinToString(", ")}]")

                        val altUpdated = ops.update(METADATA_URI_STRING, values, altSelection, altArgs)
                        logger(TAG, "=== ONYX METADATA WRITE RESPONSE: LIKE update returned rowsUpdated=$altUpdated ===")

                        if (altUpdated > 0) {
                            logger(TAG, "SUCCESS: Updated $altUpdated record(s) via LIKE for $searchFileName ($progressStr)")
                        } else {
                            logger(TAG, "LIKE update also affected 0 rows. Inserting fallback row for $searchFileName")
                            val insertValues = values.toMutableMap()
                            insertValues["nativeAbsolutePath"] = bookPath
                            insertValues["location"] = bookPath
                            insertValues["nocasePath"] = bookPath
                            insertValues["name"] = searchFileName
                            try {
                                val insertResult = ops.insert(METADATA_URI_STRING, insertValues)
                                logger(TAG, "=== ONYX METADATA WRITE RESPONSE: Fallback insert returned URI=$insertResult ===")
                            } catch (insertEx: Exception) {
                                logger(TAG, "Insert fallback skipped/failed safely: ${insertEx.message}")
                            }
                        }
                    }
                } catch (e: Exception) {
                    logger(TAG, "=== ONYX METADATA WRITE ERROR: ${e.message} ===")
                }
            }

            if (hasStatisticsProvider) {
                val titleName = bookTitle.ifBlank { searchFileName }
                val relProgress = if (totalPages > 0) (currentPage.toFloat() / totalPages.toFloat()).coerceIn(0f, 1f) else 0f

                val statValues = mutableMapOf<String, Any?>(
                    "type" to 1, // TYPE_READ_TIME = 1
                    "status" to 0, // STATUS_LOCAL = 0
                    "eventTime" to System.currentTimeMillis(),
                    "durationTime" to 5000L,
                    "readingProgress" to relProgress,
                    "hideRecord" to 0,
                    "currPage" to currentPage,
                    "lastPage" to totalPages,
                    "docId" to docId,
                    "md5" to md5,
                    "name" to titleName,
                    "title" to titleName,
                    "path" to bookPath,
                    "sid" to UUID.randomUUID().toString(),
                    "action" to "add"
                )

                try {
                    val statResult = ops.insert(STATISTICS_URI_STRING, statValues)
                    logger(TAG, "=== ONYX STATISTICS INSERT: $STATISTICS_URI_STRING -> $statResult (page $currentPage/$totalPages) ===")
                } catch (statEx: Exception) {
                    logger(TAG, "Onyx Statistics insert skipped/failed: ${statEx.message}")
                }
            }

            // 4. Broadcast BOOX Widget Update
            try {
                context?.let { ctx ->
                    val intent = Intent("com.onyx.statisticswidget.action.UPDATE")
                    ctx.sendBroadcast(intent)
                    logger(TAG, "Onyx Widget update broadcast sent successfully")
                }
            } catch (broadcastEx: Exception) {
                logger(TAG, "Onyx Widget broadcast failed: ${broadcastEx.message}")
            }

        } catch (e: Exception) {
            logger(TAG, "Onyx metadata sync skipped or failed safely: ${e.message}")
        }
    }
}
