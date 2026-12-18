package com.drobosoft.DReader.ui.utils

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import java.io.File

data class CustomFontEntry(
    val displayName: String,
    val fileName: String,
    val file: File
)

object CustomFontManager {
    private const val FONTS_DIR = "custom_fonts"
    private val ALLOWED_EXTENSIONS = setOf("ttf", "otf")

    fun getFontsDirectory(context: Context): File {
        val dir = File(context.filesDir, FONTS_DIR)
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun listCustomFonts(context: Context): List<CustomFontEntry> {
        val dir = getFontsDirectory(context)
        return dir.listFiles()
            ?.filter { it.isFile && it.extension.lowercase() in ALLOWED_EXTENSIONS }
            ?.sortedBy { it.nameWithoutExtension.lowercase() }
            ?.map { file ->
                CustomFontEntry(
                    displayName = file.nameWithoutExtension,
                    fileName = file.name,
                    file = file
                )
            }
            ?: emptyList()
    }

    fun findFontFile(context: Context, displayName: String): File? {
        return listCustomFonts(context)
            .firstOrNull { it.displayName.equals(displayName, ignoreCase = true) }
            ?.file
    }

    fun importFont(context: Context, uri: Uri): Result<CustomFontEntry> {
        return runCatching {
            val rawName = resolveDisplayName(context, uri) ?: "CustomFont.ttf"
            val sanitizedName = rawName.replace(Regex("[^A-Za-z0-9._ -]"), "_").trim()
            val ext = sanitizedName.substringAfterLast('.', "").lowercase()
            require(ext in ALLOWED_EXTENSIONS) {
                "Only .ttf and .otf font files are supported."
            }

            val targetFile = File(getFontsDirectory(context), sanitizedName)
            context.contentResolver.openInputStream(uri)?.use { input ->
                targetFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: error("Unable to open selected font file.")

            CustomFontEntry(
                displayName = targetFile.nameWithoutExtension,
                fileName = targetFile.name,
                file = targetFile
            )
        }
    }

    fun deleteFont(context: Context, fileName: String): Boolean {
        val target = File(getFontsDirectory(context), fileName)
        return target.exists() && target.delete()
    }

    private fun resolveDisplayName(context: Context, uri: Uri): String? {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0) return cursor.getString(idx)
            }
        }
        return uri.lastPathSegment?.substringAfterLast('/')
    }
}
