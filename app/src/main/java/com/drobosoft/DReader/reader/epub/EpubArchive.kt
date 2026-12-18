package com.drobosoft.DReader.reader.epub

import org.w3c.dom.Document
import org.w3c.dom.Element
import org.w3c.dom.Node
import org.xml.sax.EntityResolver
import org.xml.sax.InputSource
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.Closeable
import java.io.File
import java.io.IOException
import java.io.StringReader
import java.net.URLDecoder
import java.nio.charset.Charset
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.util.Locale
import java.util.zip.ZipFile
import javax.xml.XMLConstants
import javax.xml.parsers.DocumentBuilderFactory

internal class EpubArchive private constructor(
    private val zip: ZipFile,
    private val maxEntryBytes: Long,
    val bookId: String,
    val packagePath: String,
    val title: String,
    val author: String,
    val description: String,
    val publisher: String,
    val language: String,
    val date: String,
    val identifier: String,
    val tags: List<String>,
    val series: String?,
    val seriesIndex: String?,
    val coverPath: String?,
    val manifest: Map<String, EpubManifestItem>,
    val spine: List<EpubSpineItem>,
    val toc: List<EpubTocEntry>,
    val pageProgressionDirection: String,
    val fixedLayout: Boolean,
    val logicalChapters: List<EpubChapter>,
) : Closeable {

    private val zipLock = Any()

    @Volatile
    private var closed = false

    fun readEntryText(archivePath: String): String =
        decodeXmlText(readEntryBytes(archivePath))

    fun readAssetOrNull(archivePath: String): EpubAsset? {
        if (closed) return null
        return runCatching {
            val safePath = normalizeArchivePath(archivePath)
            synchronized(zipLock) {
                if (closed) return@runCatching null
                val actualPath = findZipEntryNameLocked(safePath) ?: return@runCatching null
                val bytes = readEntryBytesLocked(actualPath)
                val item = manifest.values.firstOrNull { it.entryPath == actualPath }
                EpubAsset(
                    entryPath = actualPath,
                    mediaType = item?.mediaType?.takeIf { it.isNotBlank() } ?: mediaTypeFor(actualPath),
                    bytes = bytes,
                )
            }
        }.getOrNull()
    }

    fun readEntryBytes(archivePath: String): ByteArray {
        val safePath = normalizeArchivePath(archivePath)
        synchronized(zipLock) {
            check(!closed) { "EPUB archive is closed" }
            val actualPath = findZipEntryNameLocked(safePath)
                ?: throw IOException("EPUB resource not found: $safePath")
            return readEntryBytesLocked(actualPath)
        }
    }

    fun extractSingleFile(archivePath: String, destination: File): Boolean {
        return runCatching {
            val bytes = readEntryBytes(archivePath)
            destination.parentFile?.mkdirs()
            destination.writeBytes(bytes)
            true
        }.getOrDefault(false)
    }

    fun resolveTarget(baseEntryPath: String, href: String): EpubTarget =
        resolveHref(baseEntryPath, href)

    override fun close() {
        synchronized(zipLock) {
            if (!closed) {
                closed = true
                runCatching { zip.close() }
            }
        }
    }

    private fun findZipEntryNameLocked(safePath: String): String? {
        if (zip.getEntry(safePath) != null) return safePath
        val decoded = runCatching { URLDecoder.decode(safePath.replace("+", "%2B"), "UTF-8") }.getOrNull()
        if (decoded != null) {
            val normDecoded = runCatching { normalizeArchivePath(decoded) }.getOrNull()
            if (normDecoded != null && zip.getEntry(normDecoded) != null) return normDecoded
        }
        return null
    }

    private fun readEntryBytesLocked(actualPath: String): ByteArray {
        val entry = zip.getEntry(actualPath) ?: throw IOException("EPUB resource not found: $actualPath")
        if (entry.isDirectory) throw IOException("EPUB resource is a directory: $actualPath")
        if (entry.size > maxEntryBytes) throw IOException("EPUB resource exceeds size limit: $actualPath")
        zip.getInputStream(entry).use { input ->
            val output = ByteArrayOutputStream()
            val buffer = ByteArray(8192)
            var total = 0L
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                total += count
                if (total > maxEntryBytes) throw IOException("EPUB resource exceeds size limit: $actualPath")
                output.write(buffer, 0, count)
            }
            return output.toByteArray()
        }
    }

    companion object {
        private const val DEFAULT_MAX_ENTRY_BYTES = 64L * 1024L * 1024L

        fun open(
            file: File,
            extractedRoot: File,
            fallbackTitle: String,
            maxEntryBytes: Long = DEFAULT_MAX_ENTRY_BYTES,
        ): EpubArchive {
            require(file.isFile) { "EPUB file does not exist: ${file.absolutePath}" }
            val zip = ZipFile(file)
            try {
                val container = parseXml(readZipEntry(zip, "META-INF/container.xml", maxEntryBytes))
                val rootfile = descendants(container.documentElement, "rootfile")
                    .firstOrNull { it.getAttribute("full-path").isNotBlank() }
                    ?: throw IOException("Invalid EPUB: container.xml has no rootfile")
                val packagePath = normalizeArchivePath(rootfile.getAttribute("full-path"))
                val opfBytes = readZipEntry(zip, packagePath, maxEntryBytes)
                val opf = parseXml(opfBytes)
                val packageRoot = opf.documentElement
                val metadata = descendants(packageRoot, "metadata").firstOrNull()
                    ?: throw IOException("Invalid EPUB: OPF has no metadata")

                val title = descendants(metadata, "title").firstOrNull()?.textContent?.trim()
                    ?.ifBlank { null } ?: fallbackTitle
                val creators = descendants(metadata, "creator")
                    .map { it.textContent.trim() }
                    .filter(String::isNotEmpty)
                val author = creators.joinToString(", ").ifBlank { "Unknown Author" }
                val description = descendants(metadata, "description").firstOrNull()?.textContent?.trim().orEmpty()
                val publisher = descendants(metadata, "publisher").firstOrNull()?.textContent?.trim().orEmpty()
                val language = descendants(metadata, "language").firstOrNull()?.textContent?.trim().orEmpty()
                val date = descendants(metadata, "date").firstOrNull()?.textContent?.trim().orEmpty()
                val identifier = descendants(metadata, "identifier").firstOrNull()?.textContent?.trim().orEmpty()
                val tags = descendants(metadata, "subject")
                    .map { it.textContent.trim() }
                    .filter(String::isNotEmpty)

                var series: String? = null
                var seriesIndex: String? = null
                var epub2CoverId: String? = null
                descendants(metadata, "meta").forEach { meta ->
                    val prop = meta.getAttribute("property").trim()
                    val name = meta.getAttribute("name").trim()
                    when {
                        prop == "belongs-to-collection" -> series = meta.textContent?.trim()?.ifBlank { series }
                        prop == "group-position" && seriesIndex == null -> seriesIndex = meta.textContent?.trim()
                        name.equals("calibre:series", true) -> series = meta.getAttribute("content").trim().ifBlank { series }
                        name.equals("calibre:series_index", true) -> seriesIndex = meta.getAttribute("content").trim().ifBlank { seriesIndex }
                        name.equals("cover", true) -> epub2CoverId = meta.getAttribute("content").trim().ifBlank { epub2CoverId }
                    }
                }

                val manifestItems = LinkedHashMap<String, EpubManifestItem>()
                descendants(packageRoot, "item").forEach { element ->
                    val id = element.getAttribute("id").trim()
                    val href = element.getAttribute("href").trim()
                    if (id.isEmpty() || href.isEmpty()) return@forEach
                    val target = resolveHref(packagePath, href)
                    val entryPath = target.entryPath ?: return@forEach
                    manifestItems[id] = EpubManifestItem(
                        id = id,
                        entryPath = entryPath,
                        mediaType = element.getAttribute("media-type").trim(),
                        properties = element.getAttribute("properties")
                            .split(Regex("\\s+"))
                            .filter(String::isNotBlank)
                            .toSet(),
                    )
                }
                if (manifestItems.isEmpty()) {
                    throw IOException("OPF manifest is empty")
                }

                val spineElement = descendants(packageRoot, "spine").firstOrNull()
                    ?: throw IOException("OPF has no spine")
                val globalFixedLayout = findRenditionLayout(metadata) == "pre-paginated" ||
                    descendants(metadata, "meta").any {
                        it.getAttribute("name").equals("fixed-layout", true) &&
                            it.getAttribute("content").equals("true", true)
                    }

                val spine = directChildren(spineElement, "itemref").mapNotNull { itemref ->
                    val id = itemref.getAttribute("idref").trim()
                    val item = manifestItems[id] ?: return@mapNotNull null
                    if (!item.mediaType.contains("html", ignoreCase = true) &&
                        !item.mediaType.contains("xml", ignoreCase = true) &&
                        !item.entryPath.endsWith(".xhtml", true) &&
                        !item.entryPath.endsWith(".html", true) &&
                        !item.entryPath.endsWith(".htm", true)
                    ) {
                        return@mapNotNull null
                    }
                    val props = itemref.getAttribute("properties")
                        .split(Regex("\\s+"))
                        .filter(String::isNotBlank)
                        .toSet()
                    EpubSpineItem(
                        id = id,
                        entryPath = item.entryPath,
                        mediaType = item.mediaType,
                        linear = !itemref.getAttribute("linear").equals("no", true),
                        fixedLayout = globalFixedLayout || props.any { it.contains("layout-pre-paginated") },
                    )
                }
                if (spine.isEmpty()) {
                    throw IOException("EPUB contains no readable chapters")
                }
                val coverPath = resolveCoverPath(
                    zip = zip,
                    maxEntryBytes = maxEntryBytes,
                    packageRoot = packageRoot,
                    packagePath = packagePath,
                    manifestItems = manifestItems,
                    epub2CoverId = epub2CoverId,
                    spine = spine,
                )

                val navItem = manifestItems.values.firstOrNull { "nav" in it.properties }
                val epub3Toc = navItem?.let { runCatching { readEpub3Nav(zip, it, maxEntryBytes) }.getOrNull() }.orEmpty()
                val ncxItem = manifestItems[spineElement.getAttribute("toc").trim()]
                    ?: manifestItems.values.firstOrNull {
                        it.mediaType.equals("application/x-dtbncx+xml", ignoreCase = true)
                    }
                val toc = if (epub3Toc.isNotEmpty()) epub3Toc else {
                    ncxItem?.let { runCatching { readNcx(zip, it, maxEntryBytes) }.getOrNull() }.orEmpty()
                }

                val bookId = MessageDigest.getInstance("SHA-256").run {
                    update(opfBytes)
                    update(file.length().toString().toByteArray(StandardCharsets.UTF_8))
                    digest().joinToString("") { "%02x".format(it) }
                }

                val logicalChapters = buildLogicalChapters(
                    zip = zip,
                    maxEntryBytes = maxEntryBytes,
                    extractedRoot = extractedRoot,
                    toc = toc,
                    spine = spine,
                )

                return EpubArchive(
                    zip = zip,
                    maxEntryBytes = maxEntryBytes,
                    bookId = bookId,
                    packagePath = packagePath,
                    title = title,
                    author = author,
                    description = description,
                    publisher = publisher,
                    language = language,
                    date = date,
                    identifier = identifier,
                    tags = tags,
                    series = series,
                    seriesIndex = seriesIndex,
                    coverPath = coverPath,
                    manifest = manifestItems,
                    spine = spine,
                    toc = toc,
                    pageProgressionDirection = spineElement.getAttribute("page-progression-direction")
                        .ifBlank { "default" },
                    fixedLayout = globalFixedLayout || spine.any { it.fixedLayout },
                    logicalChapters = logicalChapters,
                )
            } catch (e: Exception) {
                runCatching { zip.close() }
                throw e
            }
        }

        private data class MappedTocTarget(
            val label: String,
            val depth: Int,
            val spineIndex: Int,
            val entryPath: String,
            val fragment: String?,
        )

        private fun buildLogicalChapters(
            zip: ZipFile,
            maxEntryBytes: Long,
            extractedRoot: File,
            toc: List<EpubTocEntry>,
            spine: List<EpubSpineItem>,
        ): List<EpubChapter> {
            // Count each spine entry without retaining its decoded contents.
            val spineTextLength = IntArray(spine.size) { idx ->
                val raw = runCatching {
                    decodeXmlText(readZipEntry(zip, spine[idx].entryPath, maxEntryBytes))
                }.getOrDefault("")
                extractBodyPlainTextLength(raw).coerceAtLeast(1)
            }

            var cachedFragmentSpineIdx = -1
            var cachedFragmentHtml: String? = null

            fun segmentCharCount(spineIdx: Int, startFrag: String?, endFrag: String?): Int {
                if (startFrag == null && endFrag == null) return spineTextLength[spineIdx]
                if (cachedFragmentSpineIdx != spineIdx || cachedFragmentHtml == null) {
                    cachedFragmentHtml = runCatching {
                        decodeXmlText(readZipEntry(zip, spine[spineIdx].entryPath, maxEntryBytes))
                    }.getOrDefault("")
                    cachedFragmentSpineIdx = spineIdx
                }
                return estimateSlicedPlainTextLength(cachedFragmentHtml.orEmpty(), startFrag, endFrag)
                    .coerceAtLeast(1)
            }

            val flattened = ArrayList<MappedTocTarget>()
            fun walk(entries: List<EpubTocEntry>, depth: Int) {
                for (entry in entries) {
                    val target = entry.target
                    if (target?.entryPath != null) {
                        val norm = runCatching { normalizeArchivePath(target.entryPath) }
                            .getOrDefault(target.entryPath)
                        val spineIdx = spine.indexOfFirst { it.entryPath.equals(norm, false) }
                            .takeIf { it >= 0 }
                            ?: spine.indexOfFirst { it.entryPath.equals(norm, true) }
                        if (spineIdx >= 0) {
                            val frag = target.fragment?.ifBlank { null }
                            val prev = flattened.lastOrNull()
                            if (prev == null || prev.spineIndex != spineIdx || prev.fragment != frag) {
                                flattened += MappedTocTarget(
                                    label = entry.label,
                                    depth = depth,
                                    spineIndex = spineIdx,
                                    entryPath = spine[spineIdx].entryPath,
                                    fragment = frag,
                                )
                            }
                        }
                    }
                    if (entry.children.isNotEmpty()) walk(entry.children, depth + 1)
                }
            }
            walk(toc, 0)

            val monotonic = flattened.zipWithNext().all { (a, b) -> b.spineIndex >= a.spineIndex }
            val unique = flattened.map { it.spineIndex to it.fragment }.distinct().size == flattened.size

            if (flattened.isEmpty() || !monotonic || !unique) {
                val linear = spine.withIndex().filter { it.value.linear }.ifEmpty { spine.withIndex().toList() }
                return linear.mapIndexed { idx, (spineIdx, item) ->
                    val seg = EpubChapterSegment(
                        segmentIndex = 0,
                        spineIndex = spineIdx,
                        archivePath = item.entryPath,
                        mediaType = item.mediaType,
                        fixedLayout = item.fixedLayout,
                        charCount = spineTextLength[spineIdx],
                    )
                    EpubChapter(
                        title = "Chapter ${idx + 1}",
                        file = File(extractedRoot, item.entryPath.replace('/', File.separatorChar)),
                        archivePath = item.entryPath,
                        charCount = seg.charCount,
                        hasExplicitTitle = idx == 0,
                        chapterIndex = idx,
                        depth = 0,
                        fragment = null,
                        segments = listOf(seg),
                    )
                }
            }

            val chapters = ArrayList<EpubChapter>()
            val usedExtraSpines = HashSet<Int>()

            val firstTocSpine = flattened.first().spineIndex
            for (s in 0 until firstTocSpine) {
                val item = spine[s]
                if (item.linear) {
                    usedExtraSpines += s
                    val idx = chapters.size
                    val seg = EpubChapterSegment(
                        segmentIndex = 0,
                        spineIndex = s,
                        archivePath = item.entryPath,
                        mediaType = item.mediaType,
                        fixedLayout = item.fixedLayout,
                        charCount = spineTextLength[s],
                    )
                    chapters += EpubChapter(
                        title = if (idx == 0) "Cover / Intro" else "Section ${idx + 1}",
                        file = File(extractedRoot, item.entryPath.replace('/', File.separatorChar)),
                        archivePath = item.entryPath,
                        charCount = seg.charCount,
                        hasExplicitTitle = idx == 0,
                        chapterIndex = idx,
                        depth = 0,
                        fragment = null,
                        segments = listOf(seg),
                    )
                }
            }

            for (i in flattened.indices) {
                val cur = flattened[i]
                val next = flattened.getOrNull(i + 1)
                val segments = ArrayList<EpubChapterSegment>()
                val curSpine = spine[cur.spineIndex]
                usedExtraSpines += cur.spineIndex

                val endFrag = if (next != null && next.spineIndex == cur.spineIndex) next.fragment else null
                segments += EpubChapterSegment(
                    segmentIndex = 0,
                    spineIndex = cur.spineIndex,
                    archivePath = curSpine.entryPath,
                    mediaType = curSpine.mediaType,
                    fixedLayout = curSpine.fixedLayout,
                    startFragment = cur.fragment,
                    endFragment = endFrag,
                    charCount = segmentCharCount(cur.spineIndex, cur.fragment, endFrag),
                )

                val extraEndExclusive = next?.spineIndex ?: spine.size
                if (extraEndExclusive > cur.spineIndex + 1) {
                    for (s in (cur.spineIndex + 1) until extraEndExclusive) {
                        val extra = spine[s]
                        if (extra.linear && usedExtraSpines.add(s)) {
                            segments += EpubChapterSegment(
                                segmentIndex = segments.size,
                                spineIndex = s,
                                archivePath = extra.entryPath,
                                mediaType = extra.mediaType,
                                fixedLayout = extra.fixedLayout,
                                charCount = spineTextLength[s],
                            )
                        }
                    }
                }

                val totalChars = segments.sumOf { it.charCount }.coerceAtLeast(1)
                chapters += EpubChapter(
                    title = cur.label,
                    file = File(extractedRoot, cur.entryPath.replace('/', File.separatorChar)),
                    archivePath = cur.entryPath,
                    charCount = totalChars,
                    hasExplicitTitle = true,
                    chapterIndex = chapters.size,
                    depth = cur.depth,
                    fragment = cur.fragment,
                    segments = segments,
                )
            }
            cachedFragmentHtml = null
            return chapters
        }

        private fun readEpub3Nav(zip: ZipFile, item: EpubManifestItem, maxEntryBytes: Long): List<EpubTocEntry> {
            val document = parseXml(readZipEntry(zip, item.entryPath, maxEntryBytes))
            val nav = descendants(document.documentElement, "nav")
                .firstOrNull {
                    attrByLocalName(it, "type").split(Regex("\\s+")).contains("toc") ||
                        it.getAttribute("role").split(Regex("\\s+")).contains("doc-toc")
                } ?: return emptyList()
            val list = directChildren(nav, "ol").firstOrNull()
                ?: descendants(nav, "ol").firstOrNull()
                ?: return emptyList()
            return parseNavList(list, item.entryPath)
        }

        private fun findFirstNonNestedElement(root: Element, localName: String): Element? {
            val children = root.childNodes
            for (i in 0 until children.length) {
                val node = children.item(i)
                if (node.nodeType == Node.ELEMENT_NODE && node is Element) {
                    val name = node.localNameOrTagName()
                    if (name == "ol") continue
                    if (name == localName) return node
                    findFirstNonNestedElement(node, localName)?.let { return it }
                }
            }
            return null
        }

        private fun parseNavList(list: Element, basePath: String): List<EpubTocEntry> =
            directChildren(list, "li").map { li ->
                val anchor = findFirstNonNestedElement(li, "a")
                val labelNode = anchor ?: findFirstNonNestedElement(li, "span")
                val target = anchor?.getAttribute("href")
                    ?.takeIf(String::isNotBlank)
                    ?.let { runCatching { resolveHref(basePath, it) }.getOrNull() }
                val nested = directChildren(li, "ol").firstOrNull()
                    ?.let { parseNavList(it, basePath) }
                    .orEmpty()
                EpubTocEntry(
                    label = labelNode?.textContent?.replace(Regex("\\s+"), " ")?.trim()
                        .orEmpty().ifBlank { "Untitled" },
                    target = target,
                    children = nested,
                )
            }

        private fun readNcx(zip: ZipFile, item: EpubManifestItem, maxEntryBytes: Long): List<EpubTocEntry> {
            val document = parseXml(readZipEntry(zip, item.entryPath, maxEntryBytes))
            val navMap = descendants(document.documentElement, "navMap").firstOrNull() ?: return emptyList()
            return directChildren(navMap, "navPoint").map { parseNavPoint(it, item.entryPath) }
        }

        private fun parseNavPoint(point: Element, basePath: String): EpubTocEntry {
            val label = directChildren(point, "navLabel").firstOrNull()
                ?.let { descendants(it, "text").firstOrNull()?.textContent?.trim() }
                .orEmpty()
            val src = directChildren(point, "content").firstOrNull()?.getAttribute("src")
            val children = directChildren(point, "navPoint").map { parseNavPoint(it, basePath) }
            return EpubTocEntry(
                label = label.ifBlank { "Untitled" },
                target = src?.takeIf(String::isNotBlank)?.let {
                    runCatching { resolveHref(basePath, it) }.getOrNull()
                },
                children = children,
            )
        }

        private fun findRenditionLayout(metadata: Element): String? =
            descendants(metadata, "meta").firstOrNull {
                it.getAttribute("property").trim() == "rendition:layout"
            }?.textContent?.trim()

        internal fun resolveHref(baseEntryPath: String, href: String): EpubTarget {
            val trimmed = href.trim()
            if (trimmed.startsWith("http:", ignoreCase = true) ||
                trimmed.startsWith("https:", ignoreCase = true) ||
                trimmed.startsWith("mailto:", ignoreCase = true) ||
                trimmed.startsWith("tel:", ignoreCase = true)
            ) {
                val frag = trimmed.substringAfter('#', "").ifBlank { null }
                return EpubTarget(null, frag, trimmed)
            }

            val hashIdx = trimmed.indexOf('#')
            val rawPathAndQuery = if (hashIdx >= 0) trimmed.substring(0, hashIdx) else trimmed
            val rawFragment = if (hashIdx >= 0) trimmed.substring(hashIdx + 1).ifBlank { null } else null
            val rawPath = rawPathAndQuery.substringBefore('?')

            if (rawPath.isBlank()) {
                return EpubTarget(normalizeArchivePath(baseEntryPath), rawFragment)
            }

            val sanitizedPath = rawPath.replace('\\', '/')
            val baseDir = baseEntryPath.replace('\\', '/').substringBeforeLast('/', "")
            val combined = if (sanitizedPath.startsWith("/")) {
                sanitizedPath.removePrefix("/")
            } else if (baseDir.isEmpty()) {
                sanitizedPath
            } else {
                "$baseDir/$sanitizedPath"
            }
            val normalized = normalizeArchivePath(combined)
            val decoded = runCatching {
                URLDecoder.decode(normalized.replace("+", "%2B"), "UTF-8")
            }.getOrDefault(normalized)
            return EpubTarget(normalizeArchivePath(decoded), rawFragment)
        }

        private fun isRasterImage(item: EpubManifestItem): Boolean {
            val mt = item.mediaType.lowercase(Locale.ROOT)
            if (mt == "image/jpeg" || mt == "image/jpg" || mt == "image/png" || mt == "image/webp" || mt == "image/gif") {
                return true
            }
            val ext = item.entryPath.substringAfterLast('.', "").lowercase(Locale.ROOT)
            return ext in setOf("jpg", "jpeg", "png", "webp", "gif")
        }

        private fun resolveCoverPath(
            zip: ZipFile,
            maxEntryBytes: Long,
            packageRoot: Element,
            packagePath: String,
            manifestItems: Map<String, EpubManifestItem>,
            epub2CoverId: String?,
            spine: List<EpubSpineItem>,
        ): String? {
            // 1. EPUB 3 cover-image property
            manifestItems.values.firstOrNull { "cover-image" in it.properties && isRasterImage(it) }
                ?.let { return it.entryPath }

            // 2. EPUB 2 <meta name="cover" content="..."/> (by manifest id or href/filename)
            if (!epub2CoverId.isNullOrBlank()) {
                manifestItems[epub2CoverId]?.takeIf(::isRasterImage)?.let { return it.entryPath }
                val normalizedMetaPath = runCatching { resolveHref(packagePath, epub2CoverId).entryPath }.getOrNull()
                manifestItems.values.firstOrNull { item ->
                    isRasterImage(item) && (
                        item.entryPath.equals(normalizedMetaPath, ignoreCase = true) ||
                            item.entryPath.endsWith("/$epub2CoverId", ignoreCase = true) ||
                            item.entryPath.equals(epub2CoverId, ignoreCase = true)
                        )
                }?.let { return it.entryPath }
            }

            // 3. Manifest raster image whose id or path contains "cover"
            manifestItems.values.firstOrNull { item ->
                isRasterImage(item) && (
                    item.id.contains("cover", ignoreCase = true) ||
                        item.entryPath.substringAfterLast('/').contains("cover", ignoreCase = true)
                    )
            }?.let { return it.entryPath }

            // 4. First raster image referenced from <guide type="cover"> or first spine XHTML
            val guideCoverHref = descendants(packageRoot, "reference")
                .firstOrNull { it.getAttribute("type").equals("cover", ignoreCase = true) }
                ?.getAttribute("href")
                ?.takeIf(String::isNotBlank)
            val coverXhtmlPath = guideCoverHref?.let { runCatching { resolveHref(packagePath, it).entryPath }.getOrNull() }
                ?: spine.firstOrNull()?.entryPath

            if (!coverXhtmlPath.isNullOrBlank()) {
                val html = runCatching { decodeXmlText(readZipEntry(zip, coverXhtmlPath, maxEntryBytes)) }.getOrNull()
                if (!html.isNullOrBlank()) {
                    val imgRegex = Regex("""<(?:img|image)\b[^>]*?\b(?:src|xlink:href|href)\s*=\s*["']([^"']+)["']""", RegexOption.IGNORE_CASE)
                    imgRegex.findAll(html).forEach { match ->
                        val rawRef = match.groupValues[1].trim()
                        val resolved = runCatching { resolveHref(coverXhtmlPath, rawRef).entryPath }.getOrNull()
                        if (resolved != null) {
                            val matchedItem = manifestItems.values.firstOrNull { it.entryPath.equals(resolved, ignoreCase = true) }
                            if (matchedItem != null && isRasterImage(matchedItem)) return matchedItem.entryPath
                        }
                    }
                }
            }
            return null
        }

        private fun readZipEntry(zip: ZipFile, path: String, maxBytes: Long): ByteArray {
            val safePath = normalizeArchivePath(path)
            val entry = zip.getEntry(safePath) ?: throw IOException("EPUB resource not found: $safePath")
            if (entry.isDirectory) throw IOException("Expected a file, found directory: $safePath")
            if (entry.size > maxBytes) throw IOException("EPUB entry exceeds size limit: $safePath")
            zip.getInputStream(entry).use { input ->
                val output = ByteArrayOutputStream()
                val buffer = ByteArray(8192)
                var total = 0L
                while (true) {
                    val count = input.read(buffer)
                    if (count < 0) break
                    total += count
                    if (total > maxBytes) throw IOException("EPUB entry exceeds size limit: $safePath")
                    output.write(buffer, 0, count)
                }
                return output.toByteArray()
            }
        }
    }
}

private fun parseXml(bytes: ByteArray): Document {
    val factory = DocumentBuilderFactory.newInstance()
    factory.isNamespaceAware = true
    runCatching { factory.isXIncludeAware = false }
    runCatching { factory.isExpandEntityReferences = false }
    runCatching { factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true) }
    runCatching { factory.setFeature("http://xml.org/sax/features/external-general-entities", false) }
    runCatching { factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false) }
    runCatching { factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false) }
    val builder = factory.newDocumentBuilder()
    builder.setEntityResolver(EntityResolver { _, _ -> InputSource(StringReader("")) })
    return builder.parse(ByteArrayInputStream(bytes))
}

private fun descendants(root: Element, localName: String): List<Element> {
    val result = ArrayList<Element>()
    val nodes = root.getElementsByTagName("*")
    for (index in 0 until nodes.length) {
        val node = nodes.item(index)
        if (node is Element && node.localNameOrTagName() == localName) result += node
    }
    if (root.localNameOrTagName() == localName) result.add(0, root)
    return result
}

private fun directChildren(root: Element, localName: String): List<Element> {
    val result = ArrayList<Element>()
    val nodes = root.childNodes
    for (index in 0 until nodes.length) {
        val node = nodes.item(index)
        if (node.nodeType == Node.ELEMENT_NODE && node is Element &&
            node.localNameOrTagName() == localName
        ) {
            result += node
        }
    }
    return result
}

private fun Element.localNameOrTagName(): String = localName ?: tagName.substringAfter(':')

private fun attrByLocalName(element: Element, name: String): String {
    val attributes = element.attributes
    for (index in 0 until attributes.length) {
        val attribute = attributes.item(index)
        if ((attribute.localName ?: attribute.nodeName.substringAfter(':')) == name) {
            return attribute.nodeValue
        }
    }
    return ""
}

internal fun normalizeArchivePath(path: String): String {
    val parts = ArrayDeque<String>()
    path.replace('\\', '/').split('/').forEach { part ->
        when (part) {
            "", "." -> Unit
            ".." -> {
                if (parts.isEmpty()) throw IOException("Path escapes EPUB archive: $path")
                parts.removeLast()
            }
            else -> parts.addLast(part)
        }
    }
    if (parts.isEmpty()) throw IOException("Empty EPUB archive path")
    return parts.joinToString("/")
}

private fun mediaTypeFor(path: String): String =
    when (path.substringAfterLast('.', "").lowercase(Locale.ROOT)) {
        "xhtml", "html", "htm" -> "application/xhtml+xml"
        "css" -> "text/css"
        "svg" -> "image/svg+xml"
        "png" -> "image/png"
        "jpg", "jpeg" -> "image/jpeg"
        "gif" -> "image/gif"
        "webp" -> "image/webp"
        "woff" -> "font/woff"
        "woff2" -> "font/woff2"
        "ttf" -> "font/ttf"
        "otf" -> "font/otf"
        "js" -> "application/javascript"
        else -> "application/octet-stream"
    }

private fun decodeXmlText(bytes: ByteArray): String {
    if (bytes.size >= 2 && bytes[0] == 0xFF.toByte() && bytes[1] == 0xFE.toByte()) {
        return String(bytes, 2, bytes.size - 2, StandardCharsets.UTF_16LE)
    }
    if (bytes.size >= 2 && bytes[0] == 0xFE.toByte() && bytes[1] == 0xFF.toByte()) {
        return String(bytes, 2, bytes.size - 2, StandardCharsets.UTF_16BE)
    }
    val prefix = String(bytes, 0, minOf(bytes.size, 512), StandardCharsets.ISO_8859_1)
    val charsetName = Regex("""encoding\s*=\s*['"]([^'"]+)['"]""", RegexOption.IGNORE_CASE)
        .find(prefix)?.groupValues?.get(1)
    val charset = try {
        charsetName?.let(Charset::forName) ?: StandardCharsets.UTF_8
    } catch (_: Exception) {
        StandardCharsets.UTF_8
    }
    val offset = if (bytes.size >= 3 &&
        bytes[0] == 0xEF.toByte() && bytes[1] == 0xBB.toByte() && bytes[2] == 0xBF.toByte()
    ) 3 else 0
    return String(bytes, offset, bytes.size - offset, charset)
}

internal fun extractBodyPlainTextLength(html: String): Int {
    val bodyOpen = Regex("""(?is)<body\b[^>]*>""").find(html)
    val start = bodyOpen?.range?.last?.plus(1) ?: 0
    val bodyClose = Regex("""(?is)</body>""").find(html, start)
    val end = bodyClose?.range?.first ?: html.length
    return countPlainTextRange(html, start, end)
}

internal fun estimateSlicedPlainTextLength(
    rawHtml: String,
    startFragment: String?,
    endFragment: String?,
): Int {
    val startId = startFragment?.removePrefix("#")?.trim()?.ifBlank { null }
    val endId = endFragment?.removePrefix("#")?.trim()?.ifBlank { null }
    if (startId == null && endId == null) return extractBodyPlainTextLength(rawHtml)

    val bodyOpen = Regex("""(?is)<body\b[^>]*>""").find(rawHtml)
        ?: return extractBodyPlainTextLength(rawHtml)
    val bodyStart = bodyOpen.range.last + 1
    val bodyClose = Regex("""(?is)</body>""").find(rawHtml, bodyStart)
        ?: return extractBodyPlainTextLength(rawHtml)
    val bodyEnd = bodyClose.range.first

    fun findElementStart(fragmentId: String, searchFrom: Int): Int? {
        val escaped = Regex.escape(fragmentId)
        val regex = Regex("""(?is)<[a-zA-Z][a-zA-Z0-9:_-]*\b[^>]*\b(?:id|name)\s*=\s*["']?$escaped["']?[^>]*>""")
        return regex.find(rawHtml, searchFrom)?.range?.first?.takeIf { it < bodyEnd }
    }

    val sliceStart = if (startId != null) findElementStart(startId, bodyStart) ?: bodyStart else bodyStart
    val sliceEnd = if (endId != null) findElementStart(endId, sliceStart) ?: bodyEnd else bodyEnd
    return countPlainTextRange(rawHtml, sliceStart, sliceEnd)
}

private fun countPlainTextRange(html: String, fromIndex: Int, toIndex: Int): Int {
    val start = fromIndex.coerceIn(0, html.length)
    val end = toIndex.coerceIn(start, html.length)
    var count = 0
    var pendingSpace = false
    var i = start

    while (i < end) {
        val ch = html[i]
        if (ch == '<') {
            if (html.startsWith("<!--", i)) {
                val commentEnd = html.indexOf("-->", i + 4)
                i = if (commentEnd >= 0 && commentEnd + 3 <= end) commentEnd + 3 else end
                if (count > 0) pendingSpace = true
                continue
            }
            if (isTagNamed(html, i, end, "script")) {
                i = findClosingTagEnd(html, i + 7, end, "</script")
                if (count > 0) pendingSpace = true
                continue
            }
            if (isTagNamed(html, i, end, "style")) {
                i = findClosingTagEnd(html, i + 6, end, "</style")
                if (count > 0) pendingSpace = true
                continue
            }
            val tagEnd = html.indexOf('>', i + 1)
            i = if (tagEnd >= 0 && tagEnd < end) tagEnd + 1 else end
            if (count > 0) pendingSpace = true
            continue
        }

        if (ch == '&') {
            var semicolon = -1
            val limit = minOf(i + 64, end)
            for (j in i + 1 until limit) {
                val candidate = html[j]
                if (candidate == ';') {
                    if (j > i + 1) semicolon = j
                    break
                }
                if (!(candidate in 'a'..'z' || candidate in 'A'..'Z' ||
                        candidate in '0'..'9' || candidate == '#')
                ) break
            }
            if (semicolon > 0) {
                if (count > 0) pendingSpace = true
                i = semicolon + 1
                continue
            }
        }

        if (ch.isWhitespace()) {
            if (count > 0) pendingSpace = true
        } else {
            if (pendingSpace) {
                count++
                pendingSpace = false
            }
            count++
        }
        i++
    }
    return count
}

private fun isTagNamed(html: String, ltIndex: Int, end: Int, tagName: String): Boolean {
    val nameStart = ltIndex + 1
    val afterName = nameStart + tagName.length
    if (afterName >= end || !html.regionMatches(nameStart, tagName, 0, tagName.length, ignoreCase = true)) {
        return false
    }
    val next = html[afterName]
    return next.isWhitespace() || next == '>' || next == '/'
}

private fun findClosingTagEnd(html: String, from: Int, end: Int, closingPrefix: String): Int {
    var idx = html.indexOf(closingPrefix, from, ignoreCase = true)
    while (idx >= 0 && idx < end) {
        val afterName = idx + closingPrefix.length
        if (afterName >= end) return end
        val boundary = html[afterName]
        if (boundary.isWhitespace() || boundary == '>' || boundary == '/') {
            val tagEnd = html.indexOf('>', afterName)
            return if (tagEnd >= 0 && tagEnd < end) tagEnd + 1 else end
        }
        idx = html.indexOf(closingPrefix, afterName, ignoreCase = true)
    }
    return end
}
