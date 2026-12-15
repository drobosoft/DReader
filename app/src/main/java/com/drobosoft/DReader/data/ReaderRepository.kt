package com.drobosoft.DReader.data

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.drobosoft.DReader.reader.epub.EpubBook
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class ReaderRepository(context: Context) {
	val context: Context = context.applicationContext

	fun isPdfUri(uri: Uri): Boolean {
		val uriStr = uri.toString().lowercase()
		if (uriStr.endsWith(".pdf") || uriStr.contains(".pdf?")) return true
		val mime = try {
			context.contentResolver.getType(uri)
		} catch (_: Exception) {
			null
		}
		return mime != null && mime.equals("application/pdf", ignoreCase = true)
	}

	suspend fun resolveBookPathAndFileName(book: EpubBook?, uriString: String): Pair<String, String> =
		withContext(Dispatchers.IO) {
			val archivePath = book?.archiveFile?.absolutePath

			if (uriString.startsWith("file://")) {
				val path = Uri.parse(uriString).path.orEmpty()
				return@withContext Pair(path, path.substringAfterLast('/'))
			}

			if (uriString.startsWith("content://")) {
				val uri = try {
					Uri.parse(uriString)
				} catch (_: Exception) {
					null
				}
				if (uri != null) {
					try {
						context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
							if (cursor.moveToFirst()) {
								val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME).takeIf { it != -1 }
								val dataIdx = cursor.getColumnIndex("_data").takeIf { it != -1 }
								val name = if (nameIdx != null) cursor.getString(nameIdx) else null
								val data = if (dataIdx != null) cursor.getString(dataIdx) else null
								if (!data.isNullOrBlank() && File(data).isFile) {
									return@withContext Pair(data, name ?: data.substringAfterLast('/'))
								}
								if (!name.isNullOrBlank()) {
									val candidate = File("/storage/emulated/0/Books/$name")
									if (candidate.isFile) return@withContext Pair(candidate.absolutePath, name)
								}
							}
						}
					} catch (_: Throwable) {
					}

					val uriPath = uri.path.orEmpty()
					val fileName = uriPath.substringAfterLast('/').ifBlank { uri.lastPathSegment.orEmpty() }
					val relPath = when {
						uriPath.contains("/external_files/") -> uriPath.substringAfter("/external_files/")
						uriPath.contains("/external/") -> uriPath.substringAfter("/external/")
						else -> uriPath.trimStart('/')
					}
					val candidate1 = File("/storage/emulated/0", relPath)
					if (candidate1.isFile) {
						return@withContext Pair(candidate1.absolutePath, fileName.ifBlank { candidate1.name })
					}

					if (fileName.isNotBlank()) {
						for (dir in listOf(
							"/storage/emulated/0/Books",
							"/storage/emulated/0/Download",
							"/storage/emulated/0/Documents",
							"/storage/emulated/0",
						)) {
							val candidate = File(dir, fileName)
							if (candidate.isFile) return@withContext Pair(candidate.absolutePath, fileName)
						}
					}
				}
			}

			if (!archivePath.isNullOrBlank() && !archivePath.contains("/cache/")) {
				return@withContext Pair(archivePath, archivePath.substringAfterLast('/'))
			}

			val fallbackPath = archivePath ?: uriString
			val fileName = book?.title?.let { "$it.epub" } ?: fallbackPath.substringAfterLast('/')
			Pair(fallbackPath, fileName)
		}
}
