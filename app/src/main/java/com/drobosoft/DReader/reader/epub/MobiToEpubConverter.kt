package com.drobosoft.DReader.reader.epub

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.nodes.Entities
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.charset.Charset
import java.util.zip.CRC32
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/**
 * Converts DRM-free MOBI (PalmDOC / MOBI6 / dual-MOBI) files into a standard cached EPUB
 * so the entire DReader EPUB pipeline (pagination, translations, word explanations, TOC,
 * bookmarks, search, typography, and E-Ink contrast) works identically out of the box.
 */
object MobiToEpubConverter {

    private val PAGEBREAK_REGEX = Regex("""<mbp:pagebreak\b[^>]*/?>""", RegexOption.IGNORE_CASE)
    private val RECINDEX_REGEX = Regex("""recindex\s*=\s*["']?(\d+)["']?""", RegexOption.IGNORE_CASE)

    fun isMobiName(name: String?): Boolean {
        val lower = name?.lowercase()?.trim() ?: return false
        return lower.endsWith(".mobi") || lower.endsWith(".prc")
    }

    suspend fun convertToEpub(
        context: Context,
        uri: Uri,
        fallbackTitle: String
    ): File = withContext(Dispatchers.IO) {
        val storeDir = File(context.filesDir, "dreader_mobi_epub")
        storeDir.mkdirs()

        val uriKey = uri.toString().hashCode().toUInt().toString(16)
        val outFile = File(storeDir, "mobi_$uriKey.epub")
        val sigFile = File(storeDir, "mobi_$uriKey.sig")

        val currentSig = sourceSignature(context, uri)
        if (outFile.isFile && outFile.length() > 0L) {
            val savedSig = runCatching { if (sigFile.isFile) sigFile.readText().trim() else null }.getOrNull()
            // Reuse converted EPUB if source signature matches OR if temporary provider permission
            // (e.g. OnyxFileProvider on Boox) expired after app restart.
            if (currentSig == null || savedSig == null || currentSig == savedSig) {
                return@withContext outFile
            }
        }

        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: throw IllegalArgumentException("Unable to read MOBI file.")

        val parsed = parseMobi(bytes, fallbackTitle)
        val tmpFile = File(storeDir, "mobi_$uriKey.epub.tmp")
        writeEpub(tmpFile, parsed)
        if (outFile.exists()) outFile.delete()
        check(tmpFile.renameTo(outFile)) { "Failed to finalize converted MOBI file." }
        if (currentSig != null) {
            runCatching { sigFile.writeText(currentSig) }
        }
        outFile
    }

    private data class ParsedMobi(
        val title: String,
        val author: String,
        val publisher: String,
        val description: String,
        val language: String,
        val html: String,
        val images: Map<Int, MobiImage>, // 1-based recindex -> image
        val coverRecIndex: Int?
    )

    private data class MobiImage(
        val ext: String,
        val mime: String,
        val bytes: ByteArray
    )

    private fun parseMobi(data: ByteArray, fallbackTitle: String): ParsedMobi {
        if (data.size < 80) throw IllegalArgumentException("Invalid MOBI file (too small).")
        val buf = ByteBuffer.wrap(data).order(ByteOrder.BIG_ENDIAN)

        val numRecords = buf.getShort(76).toInt() and 0xFFFF
        if (numRecords < 2 || 78 + numRecords * 8 > data.size) {
            throw IllegalArgumentException("Invalid MOBI PDB header.")
        }

        val offsets = IntArray(numRecords) { i ->
            buf.getInt(78 + i * 8)
        }

        fun recordBytes(index: Int): ByteArray {
            val start = offsets[index]
            val end = if (index + 1 < numRecords) offsets[index + 1] else data.size
            if (start < 0 || end < start || end > data.size) return ByteArray(0)
            return data.copyOfRange(start, end)
        }

        val header0 = recordBytes(0)
        if (header0.size < 32) throw IllegalArgumentException("Invalid MOBI record 0.")
        val h0 = ByteBuffer.wrap(header0).order(ByteOrder.BIG_ENDIAN)

        val compression = h0.getShort(0).toInt() and 0xFFFF
        val textRecordCount = h0.getShort(8).toInt() and 0xFFFF
        val encryptionType = h0.getShort(12).toInt() and 0xFFFF

        if (encryptionType != 0) {
            throw IllegalArgumentException("This MOBI file is DRM-protected and cannot be opened.")
        }
        if (compression == 17480) {
            throw UnsupportedOperationException("HUFF/CDIC compressed MOBI files are not supported yet.")
        }
        if (compression != 1 && compression != 2) {
            throw UnsupportedOperationException("Unsupported MOBI compression type: $compression")
        }

        val isMobiMagic = header0.size >= 20 &&
            header0[16] == 'M'.code.toByte() &&
            header0[17] == 'O'.code.toByte() &&
            header0[18] == 'B'.code.toByte() &&
            header0[19] == 'I'.code.toByte()

        val mobiHeaderLength = if (isMobiMagic && header0.size >= 24) h0.getInt(20) else 0
        val encodingCode = if (isMobiMagic && header0.size >= 32) h0.getInt(28) else 65001
        val charset = when (encodingCode) {
            65001 -> Charsets.UTF_8
            1252 -> runCatching { Charset.forName("windows-1252") }.getOrDefault(Charsets.ISO_8859_1)
            else -> Charsets.UTF_8
        }

        val fullNameOffset = if (isMobiMagic && header0.size >= 92) h0.getInt(84) else 0
        val fullNameLength = if (isMobiMagic && header0.size >= 92) h0.getInt(88) else 0
        var title = if (fullNameOffset > 0 && fullNameLength > 0 && fullNameOffset + fullNameLength <= header0.size) {
            String(header0, fullNameOffset, fullNameLength, charset).trim()
        } else {
            ""
        }

        val firstImageIndex = if (isMobiMagic && header0.size >= 112) h0.getInt(108) else -1
        val exthFlags = if (isMobiMagic && header0.size >= 132) h0.getInt(128) else 0
        val extraDataFlags = if (isMobiMagic && mobiHeaderLength >= 228 && header0.size >= 244) {
            h0.getShort(242).toInt() and 0xFFFF
        } else {
            0
        }

        var author = ""
        var publisher = ""
        var description = ""
        var language = "en"
        var coverOffset: Int? = null

        if (isMobiMagic && (exthFlags and 0x40) != 0) {
            val exthStart = 16 + mobiHeaderLength
            if (exthStart + 12 <= header0.size &&
                header0[exthStart] == 'E'.code.toByte() &&
                header0[exthStart + 1] == 'X'.code.toByte() &&
                header0[exthStart + 2] == 'T'.code.toByte() &&
                header0[exthStart + 3] == 'H'.code.toByte()
            ) {
                val exthCount = h0.getInt(exthStart + 8)
                var pos = exthStart + 12
                for (i in 0 until exthCount) {
                    if (pos + 8 > header0.size) break
                    val recType = h0.getInt(pos)
                    val recLen = h0.getInt(pos + 4)
                    if (recLen < 8 || pos + recLen > header0.size) break
                    val valueBytes = header0.copyOfRange(pos + 8, pos + recLen)
                    when (recType) {
                        100 -> if (author.isBlank()) author = String(valueBytes, charset).trim()
                        101 -> if (publisher.isBlank()) publisher = String(valueBytes, charset).trim()
                        103 -> if (description.isBlank()) description = String(valueBytes, charset).trim()
                        201 -> if (valueBytes.size >= 4) {
                            coverOffset = ByteBuffer.wrap(valueBytes).order(ByteOrder.BIG_ENDIAN).int
                        }
                        503 -> {
                            val updated = String(valueBytes, charset).trim()
                            if (updated.isNotBlank()) title = updated
                        }
                        524 -> {
                            val lang = String(valueBytes, charset).trim()
                            if (lang.isNotBlank()) language = lang
                        }
                    }
                    pos += recLen
                }
            }
        }

        if (title.isBlank()) title = fallbackTitle.removeSuffix(".mobi").removeSuffix(".prc").ifBlank { "Untitled" }

        // Decompress text records 1..textRecordCount
        val htmlStream = ByteArrayOutputStream()
        val maxTextRec = textRecordCount.coerceAtMost(numRecords - 1)
        for (i in 1..maxTextRec) {
            val raw = recordBytes(i)
            val trimmed = stripTrailingData(raw, extraDataFlags)
            if (compression == 1) {
                htmlStream.write(trimmed)
            } else {
                htmlStream.write(decompressPalmDoc(trimmed))
            }
        }
        val html = String(htmlStream.toByteArray(), charset)

        // Extract images starting at firstImageIndex (1-based recindex)
        val images = linkedMapOf<Int, MobiImage>()
        if (firstImageIndex in 1 until numRecords) {
            var recIdx = 1
            for (i in firstImageIndex until numRecords) {
                val imgBytes = recordBytes(i)
                val detected = detectImageFormat(imgBytes)
                if (detected != null) {
                    images[recIdx] = MobiImage(detected.first, detected.second, imgBytes)
                }
                recIdx++
            }
        }

        val coverRecIndex = coverOffset?.let { it + 1 }?.takeIf { it in images } ?: images.keys.firstOrNull()

        return ParsedMobi(
            title = title,
            author = author,
            publisher = publisher,
            description = description,
            language = language,
            html = html,
            images = images,
            coverRecIndex = coverRecIndex
        )
    }

    private fun stripTrailingData(record: ByteArray, extraDataFlags: Int): ByteArray {
        if (extraDataFlags == 0 || record.isEmpty()) return record
        var size = record.size
        var flags = extraDataFlags shr 1
        while (flags != 0 && size > 0) {
            if ((flags and 1) != 0) {
                val trailingSize = readBackwardVarInt(record, size)
                if (trailingSize in 1..size) {
                    size -= trailingSize
                }
            }
            flags = flags shr 1
        }
        if ((extraDataFlags and 1) != 0 && size > 0) {
            val multibyteOverlap = (record[size - 1].toInt() and 0x03) + 1
            if (multibyteOverlap in 1..size) {
                size -= multibyteOverlap
            }
        }
        return if (size == record.size) record else record.copyOf(size)
    }

    private fun readBackwardVarInt(data: ByteArray, endExclusive: Int): Int {
        var value = 0
        var shift = 0
        var pos = endExclusive - 1
        val minPos = (endExclusive - 4).coerceAtLeast(0)
        while (pos >= minPos) {
            val b = data[pos].toInt() and 0xFF
            value = value or ((b and 0x7F) shl shift)
            shift += 7
            if ((b and 0x80) != 0) break
            pos--
        }
        return value
    }

    private fun decompressPalmDoc(input: ByteArray): ByteArray {
        val out = ByteArrayOutputStream(input.size * 2)
        var i = 0
        while (i < input.size) {
            val c = input[i++].toInt() and 0xFF
            when {
                c == 0 || c in 9..0x7F -> out.write(c)
                c in 1..8 -> {
                    val count = c.coerceAtMost(input.size - i)
                    out.write(input, i, count)
                    i += count
                }
                c in 0x80..0xBF -> {
                    if (i >= input.size) break
                    val next = input[i++].toInt() and 0xFF
                    val pair = ((c shl 8) or next) and 0x3FFF
                    val distance = pair shr 3
                    val length = (pair and 0x07) + 3
                    val current = out.toByteArray()
                    val start = current.size - distance
                    if (distance > 0 && start >= 0) {
                        for (k in 0 until length) {
                            val srcIdx = start + k
                            if (srcIdx < current.size) {
                                out.write(current[srcIdx].toInt())
                            } else {
                                val updated = out.toByteArray()
                                val repeatIdx = updated.size - distance
                                if (repeatIdx in updated.indices) out.write(updated[repeatIdx].toInt())
                            }
                        }
                    }
                }
                else -> {
                    out.write(' '.code)
                    out.write(c xor 0x80)
                }
            }
        }
        return out.toByteArray()
    }

    private fun detectImageFormat(bytes: ByteArray): Pair<String, String>? {
        if (bytes.size < 12) return null
        val b0 = bytes[0].toInt() and 0xFF
        val b1 = bytes[1].toInt() and 0xFF
        val b2 = bytes[2].toInt() and 0xFF
        val b3 = bytes[3].toInt() and 0xFF
        return when {
            b0 == 0xFF && b1 == 0xD8 && b2 == 0xFF -> "jpg" to "image/jpeg"
            b0 == 0x89 && b1 == 0x50 && b2 == 0x4E && b3 == 0x47 -> "png" to "image/png"
            b0 == 0x47 && b1 == 0x49 && b2 == 0x46 -> "gif" to "image/gif"
            b0 == 0x42 && b1 == 0x4D -> "bmp" to "image/bmp"
            b0 == 0x52 && b1 == 0x49 && b2 == 0x46 && b3 == 0x46 &&
                bytes[8] == 'W'.code.toByte() && bytes[9] == 'E'.code.toByte() -> "webp" to "image/webp"
            else -> null
        }
    }

    private fun writeEpub(outFile: File, mobi: ParsedMobi) {
        val rawBody = run {
            val doc = Jsoup.parse(mobi.html)
            doc.body().html()
        }

        val rawSections = PAGEBREAK_REGEX.split(rawBody)
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .ifEmpty { listOf(rawBody) }

        data class ChapterData(val fileName: String, val title: String, val xhtml: String)

        val chapters = rawSections.mapIndexed { idx, sectionHtml ->
            val fragment = Jsoup.parseBodyFragment(sectionHtml)
            fragment.select("img").forEach { img ->
                val rawRec = img.attr("recindex").ifBlank {
                    RECINDEX_REGEX.find(img.outerHtml())?.groupValues?.getOrNull(1).orEmpty()
                }
                val recNum = rawRec.trimStart('0').toIntOrNull() ?: rawRec.toIntOrNull()
                val found = recNum?.let { mobi.images[it] }
                if (found != null) {
                    img.attr("src", "images/img_${recNum}.${found.ext}")
                    img.removeAttr("recindex")
                }
            }
            fragment.outputSettings()
                .syntax(Document.OutputSettings.Syntax.xml)
                .escapeMode(Entities.EscapeMode.xhtml)
                .charset(Charsets.UTF_8)

            val heading = fragment.selectFirst("h1, h2, h3, h4")?.text()?.trim().orEmpty()
            val chapterTitle = heading.ifBlank { "Chapter ${idx + 1}" }.take(80)
            val fileName = "chapter_${"%04d".format(idx + 1)}.xhtml"
            val langEsc = escapeXml(mobi.language.ifBlank { "en" })
            val xhtml = """<?xml version="1.0" encoding="utf-8"?>
<html xmlns="http://www.w3.org/1999/xhtml" xml:lang="$langEsc" lang="$langEsc">
<head>
  <meta charset="utf-8"/>
  <title>${escapeXml(chapterTitle)}</title>
</head>
<body>
${fragment.body().html()}
</body>
</html>"""
            ChapterData(fileName, chapterTitle, xhtml)
        }

        ZipOutputStream(FileOutputStream(outFile)).use { zip ->
            // 1. mimetype (uncompressed, first entry per EPUB spec)
            val mimeBytes = "application/epub+zip".toByteArray(Charsets.US_ASCII)
            val mimeEntry = ZipEntry("mimetype").apply {
                method = ZipEntry.STORED
                size = mimeBytes.size.toLong()
                compressedSize = mimeBytes.size.toLong()
                crc = CRC32().apply { update(mimeBytes) }.value
            }
            zip.putNextEntry(mimeEntry)
            zip.write(mimeBytes)
            zip.closeEntry()

            fun putText(path: String, text: String) {
                zip.putNextEntry(ZipEntry(path))
                zip.write(text.toByteArray(Charsets.UTF_8))
                zip.closeEntry()
            }

            // 2. META-INF/container.xml
            putText(
                "META-INF/container.xml",
                """<?xml version="1.0" encoding="UTF-8"?>
<container version="1.0" xmlns="urn:oasis:names:tc:opendocument:xmlns:container">
  <rootfiles>
    <rootfile full-path="OEBPS/content.opf" media-type="application/oebps-package+xml"/>
  </rootfiles>
</container>"""
            )

            // 3. Images
            mobi.images.forEach { (recNum, img) ->
                zip.putNextEntry(ZipEntry("OEBPS/images/img_${recNum}.${img.ext}"))
                zip.write(img.bytes)
                zip.closeEntry()
            }

            // 4. Chapters
            chapters.forEach { ch ->
                putText("OEBPS/${ch.fileName}", ch.xhtml)
            }

            // 5. OEBPS/toc.ncx
            val navPoints = chapters.mapIndexed { idx, ch ->
                """    <navPoint id="navPoint-${idx + 1}" playOrder="${idx + 1}">
      <navLabel><text>${escapeXml(ch.title)}</text></navLabel>
      <content src="${ch.fileName}"/>
    </navPoint>"""
            }.joinToString("\n")

            putText(
                "OEBPS/toc.ncx",
                """<?xml version="1.0" encoding="UTF-8"?>
<ncx xmlns="http://www.daisy.org/z3986/2005/ncx/" version="2005-1">
  <head><meta name="dtb:uid" content="dreader-mobi"/></head>
  <docTitle><text>${escapeXml(mobi.title)}</text></docTitle>
  <navMap>
$navPoints
  </navMap>
</ncx>"""
            )

            // 6. OEBPS/content.opf
            val manifestItems = buildString {
                appendLine("""    <item id="ncx" href="toc.ncx" media-type="application/x-dtbncx+xml"/>""")
                chapters.forEachIndexed { idx, ch ->
                    appendLine("""    <item id="ch_${idx + 1}" href="${ch.fileName}" media-type="application/xhtml+xml"/>""")
                }
                mobi.images.forEach { (recNum, img) ->
                    val coverProp = if (recNum == mobi.coverRecIndex) """ properties="cover-image"""" else ""
                    appendLine("""    <item id="img_$recNum" href="images/img_${recNum}.${img.ext}" media-type="${img.mime}"$coverProp/>""")
                }
            }
            val spineItems = chapters.indices.joinToString("\n") { idx ->
                """    <itemref idref="ch_${idx + 1}"/>"""
            }
            val coverMeta = mobi.coverRecIndex?.let {
                """    <meta name="cover" content="img_$it"/>"""
            }.orEmpty()

            putText(
                "OEBPS/content.opf",
                """<?xml version="1.0" encoding="UTF-8"?>
<package xmlns="http://www.idpf.org/2007/opf" unique-identifier="BookId" version="2.0">
  <metadata xmlns:dc="http://purl.org/dc/elements/1.1/">
    <dc:title>${escapeXml(mobi.title)}</dc:title>
    <dc:creator>${escapeXml(mobi.author)}</dc:creator>
    <dc:publisher>${escapeXml(mobi.publisher)}</dc:publisher>
    <dc:description>${escapeXml(mobi.description)}</dc:description>
    <dc:language>${escapeXml(mobi.language.ifBlank { "en" })}</dc:language>
    <dc:identifier id="BookId">dreader-mobi</dc:identifier>
$coverMeta
  </metadata>
  <manifest>
$manifestItems
  </manifest>
  <spine toc="ncx">
$spineItems
  </spine>
</package>"""
            )
        }
    }

    private fun escapeXml(s: String): String = s
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
        .replace("'", "&apos;")

    private fun sourceSignature(context: Context, uri: Uri): String? {
        if (uri.scheme == "file") {
            val f = uri.path?.let(::File)?.takeIf(File::isFile) ?: return null
            return "${f.length()}_${f.lastModified()}"
        }
        return runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { c ->
                if (c.moveToFirst()) {
                    val idx = c.getColumnIndex(OpenableColumns.SIZE)
                    if (idx >= 0 && !c.isNull(idx)) c.getLong(idx).toString() else null
                } else null
            }
        }.getOrNull()
    }
}
