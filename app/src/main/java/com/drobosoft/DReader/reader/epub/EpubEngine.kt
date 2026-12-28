package com.drobosoft.DReader.reader.epub

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.drobosoft.DReader.data.UserSettings
import com.drobosoft.DReader.ui.utils.EInkManager
import com.drobosoft.DReader.ui.utils.CustomFontManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jsoup.Jsoup
import org.jsoup.nodes.DataNode
import org.jsoup.nodes.Document
import org.jsoup.nodes.Document.OutputSettings.Syntax
import org.jsoup.nodes.Entities
import org.jsoup.parser.Parser
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import java.util.zip.ZipFile

private const val EpubArchiveFileName = "book.epub"
private const val EpubMetaFileName = ".dreader_epub_meta"
internal const val VirtualEpubHost = "epub.local"
internal const val VirtualEpubOrigin = "https://$VirtualEpubHost/"
internal const val VirtualReaderCssPath = "__dreader_style.css"
internal const val ReaderCssElementId = "__dreader_reader_css"
internal const val VirtualSelectionJsPath = "__dreader_selection.js"

private val CssUrlRegex = Regex("""url\(\s*(['"]?)(.*?)\1\s*\)""", RegexOption.IGNORE_CASE)
private val CssImportRegex = Regex("""@import\s+(?:url\(\s*)?['"](.*?)['"](?:\s*\))?\s*;?""", RegexOption.IGNORE_CASE)

object EpubEngine {
    private val cacheMutex = Any()

    suspend fun parse(context: Context, uri: Uri, fallbackTitle: String): EpubBook =
        withContext(Dispatchers.IO) {
            parseBlocking(context, uri, fallbackTitle)
        }

    /**
     * Prepares a logical chapter segment for WebView via https://epub.local/ without
     * extracting chapters, CSS, fonts or images to disk.
     */
    suspend fun renderSegmentForWeb(
        book: EpubBook,
        chapterIndex: Int,
        segmentIndex: Int,
        settings: UserSettings,
        initialNavJson: String? = null,
    ): RenderedChapter = withContext(Dispatchers.IO) {
        val archive = book.archive ?: error("EPUB archive is unavailable.")
        val chapter = book.chapters.getOrNull(chapterIndex) ?: error("Chapter not found.")
        val segment = chapter.segments.getOrNull(segmentIndex)
            ?: EpubChapterSegment(
                segmentIndex = 0,
                spineIndex = chapterIndex,
                archivePath = chapter.archivePath,
                mediaType = "application/xhtml+xml",
                fixedLayout = book.fixedLayout,
                startFragment = chapter.fragment,
                endFragment = null,
                charCount = chapter.charCount,
            )

        val encodedPath = segment.archivePath.split('/').joinToString("/") { Uri.encode(it) }
        val baseUrl = "$VirtualEpubOrigin$encodedPath"
        val rawHtml = archive.readEntryText(segment.archivePath)
        val preparedHtml = buildPreparedHtml(
            rawHtml = rawHtml,
            baseUrl = baseUrl,
            book = book,
            chapter = chapter,
            chapterIndex = chapterIndex,
            segment = segment,
            settings = settings,
            includeExternalCssLink = true,
            initialNavJson = initialNavJson,
        )

        RenderedChapter(
            title = chapter.title,
            baseUrl = baseUrl,
            html = preparedHtml,
            chapterIndex = chapterIndex,
            segmentIndex = segment.segmentIndex,
            archivePath = segment.archivePath,
            mediaType = segment.mediaType,
            fixedLayout = segment.fixedLayout,
            startFragment = segment.startFragment,
            endFragment = segment.endFragment,
        )
    }

    /**
     * Kept compatible for existing unit tests and legacy direct rendering.
     */
    suspend fun render(
        book: EpubBook,
        chapterIndex: Int,
        settings: UserSettings,
        scrollToEnd: Boolean = false,
    ): RenderedChapter = withContext(Dispatchers.IO) {
        val chapter = book.chapters.getOrNull(chapterIndex) ?: error("Chapter not found.")
        synchronized(cacheMutex) {
            ensureChapterExtracted(book, chapter)
        }
        val parentDir = chapter.file.parentFile ?: book.extractedRoot
        val baseUrl = "file://" + parentDir.absolutePath.replace('\\', '/') + "/"
        val rawHtml = chapter.file.readText(Charsets.UTF_8)
        val sourceDoc = Jsoup.parse(rawHtml, baseUrl, Parser.xmlParser())
        synchronized(cacheMutex) {
            ensureReferencedAssets(book, chapter, sourceDoc)
        }

        val segment = chapter.segments.firstOrNull() ?: EpubChapterSegment(
            segmentIndex = 0,
            spineIndex = chapterIndex,
            archivePath = chapter.archivePath,
            mediaType = "text/html",
            fixedLayout = book.fixedLayout,
        )
        val preparedHtml = buildPreparedHtmlFromDoc(
            sourceDoc = sourceDoc,
            book = book,
            chapter = chapter,
            chapterIndex = chapterIndex,
            segment = segment,
            settings = settings,
            includeExternalCssLink = false,
            initialNavJson = null,
        )

        RenderedChapter(
            title = chapter.title,
            baseUrl = baseUrl,
            html = preparedHtml,
            chapterIndex = chapterIndex,
            segmentIndex = 0,
            archivePath = chapter.archivePath,
        )
    }

    suspend fun readChapterText(book: EpubBook, chapter: EpubChapter): String =
        withContext(Dispatchers.IO) {
            if (chapter.file.isFile) return@withContext chapter.file.readText(Charsets.UTF_8)
            book.archive?.let { archive ->
                return@withContext archive.readEntryText(chapter.archivePath)
            }
            val archiveFile = book.archiveFile ?: error("EPUB archive is unavailable.")
            ZipFile(archiveFile).use { zip ->
                val chapterEntry = zip.getEntry(chapter.archivePath)
                    ?: error("EPUB chapter not found: ${chapter.archivePath}")
                zip.getInputStream(chapterEntry).bufferedReader(Charsets.UTF_8).use { it.readText() }
            }
        }

    suspend fun readChapterSegmentTexts(book: EpubBook, chapterIndex: Int): List<String> =
        withContext(Dispatchers.IO) {
            val chapter = book.chapters.getOrNull(chapterIndex) ?: return@withContext emptyList()
            val archive = book.archive
            if (archive == null) {
                return@withContext listOf(runCatching { Jsoup.parse(readChapterText(book, chapter)).text() }.getOrDefault(""))
            }
            val segments = chapter.segments.ifEmpty {
                listOf(EpubChapterSegment(0, chapterIndex, chapter.archivePath, "text/html", false, chapter.fragment))
            }
            segments.map { seg ->
                val raw = runCatching { archive.readEntryText(seg.archivePath) }.getOrDefault("")
                if (seg.startFragment != null || seg.endFragment != null) {
                    val doc = Jsoup.parse(raw, "", Parser.htmlParser())
                    extractSegmentText(doc, seg.startFragment, seg.endFragment)
                } else {
                    Jsoup.parse(raw).text()
                }
            }
        }

    suspend fun readChapterPlainText(book: EpubBook, chapterIndex: Int): String =
        readChapterSegmentTexts(book, chapterIndex).joinToString(" ")

    fun buildReaderCss(
        settings: UserSettings,
        fixedLayout: Boolean = false,
        context: Context? = null,
    ): String {
        val effectiveTheme = if (EInkManager.isEInkDevice()) "light" else settings.readingTheme.lowercase()
        val (bgColor, textColor, linkColor) = when (effectiveTheme) {
            "sepia" -> Triple("#F4ECD8", "#3B2E1E", "#5B4636")
            "dark" -> Triple("#121212", "#E0E0E0", "#8AB4F8")
            else -> Triple("white", "black", "blue")
        }
        val customFontFile = context?.let { CustomFontManager.findFontFile(it, settings.fontFamily) }
        val customFontFaceCss = customFontFile?.let {
            """
                @font-face {
                    font-family: '${settings.fontFamily}';
                    src: url('file://${it.absolutePath}');
                }
            """.trimIndent()
        }.orEmpty()

        if (fixedLayout) {
            return """
                $customFontFaceCss
                html, body { margin: 0; padding: 0; background-color: $bgColor; }
                img, svg { max-width: 100%; height: auto; }
            """.trimIndent()
        }

        val minFontSize = settings.minFontSize.coerceIn(6, 36)
        val fontSize = settings.fontSize.coerceIn(minFontSize, 72)
        val lineSpacing = settings.lineSpacing.coerceIn(0.8f, 3.0f)
        val fontWeight = settings.fontWeight.coerceIn(100, 900)
        val fontFamilyName = when {
            customFontFile != null -> settings.fontFamily
            settings.fontFamily == "Serif Font" -> settings.serifFont
            settings.fontFamily == "Monospace Font" -> settings.monospaceFont
            settings.fontFamily == "Original Book Font" -> "inherit"
            else -> settings.sansSerifFont
        }
        val translationFontFamilyName = when (settings.translationFontFamily) {
            "Serif Font" -> settings.serifFont
            "Monospace Font" -> settings.monospaceFont
            "Original Book Font" -> "inherit"
            else -> settings.sansSerifFont
        }
        val leftMargin = settings.leftMargin.coerceIn(8, 100)
        val rightMargin = settings.rightMargin.coerceIn(8, 100)
        val topMargin = settings.topMargin.coerceIn(0, 200) + 8
        val bottomMargin = settings.bottomMargin.coerceIn(0, 200) + 12

        val alignCss = when (settings.textAlignment) {
            "justify" -> "#dreader-paginator, #dreader-paginator p { text-align: justify !important; }"
            "left" -> "#dreader-paginator, #dreader-paginator p { text-align: left !important; }"
            else -> ""
        }
        val hyphenCss = when (settings.hyphenation) {
            "auto" -> "-webkit-hyphens: auto !important; hyphens: auto !important;"
            "none" -> "-webkit-hyphens: none !important; hyphens: none !important;"
            else -> ""
        }
        val indentCss = if (settings.customParagraphIndent) {
            "#dreader-paginator p:not(.dreader-chunk-orig) { text-indent: ${settings.paragraphIndent.coerceIn(0, 48)}px !important; }"
        } else {
            ""
        }
        val spacingCss = "#dreader-paginator p { margin-bottom: ${settings.paragraphSpacing.coerceIn(0, 48)}px !important; }"
        val customSpacingCss = if (settings.customSpacing) {
            """
                #dreader-paginator, #dreader-paginator p {
                    letter-spacing: ${settings.characterSpacing / 100f}em !important;
                    word-spacing: ${settings.wordSpacing / 100f}em !important;
                }
            """.trimIndent()
        } else {
            ""
        }
        val fontContrastCss = if (settings.fontContrast > 0) {
            """
                body, p, div, span, li, h1, h2, h3, h4, h5, h6 {
                    -webkit-text-stroke: ${"%.2f".format(Locale.US, settings.fontContrast.coerceIn(0, 10) * 0.05f)}px #000000 !important;
                    text-rendering: optimizeLegibility !important;
                }
            """.trimIndent()
        } else {
            ""
        }

        return """
            $customFontFaceCss
            :root {
                --dreader-font-size: ${fontSize}px;
                --dreader-translation-font-size: ${settings.translationFontSize}px;
                --dreader-translation-font-family: ${if (translationFontFamilyName != "inherit") "'$translationFontFamilyName', sans-serif" else "inherit"};
                --dreader-line-height: $lineSpacing;
                --dreader-font-weight: $fontWeight;
                --dreader-font-family: '$fontFamilyName', sans-serif;
                --dreader-margin-left: ${leftMargin}px;
                --dreader-margin-right: ${rightMargin}px;
                --dreader-margin-top: ${topMargin}px;
                --dreader-margin-bottom: ${bottomMargin}px;
                --dreader-bg-color: $bgColor;
                --dreader-text-color: $textColor;
                --dreader-link-color: $linkColor;
            }
            *, *::before, *::after {
                box-sizing: border-box !important;
            }
            html, body {
                margin: 0 !important;
                padding: 0 !important;
                height: 100vh !important;
                width: 100vw !important;
                overflow: hidden !important;
                background-color: var(--dreader-bg-color) !important;
                color: var(--dreader-text-color) !important;
                -webkit-text-size-adjust: none !important;
                -webkit-touch-callout: none !important;
                -webkit-user-select: text !important;
                user-select: text !important;
            }
            body, p, div, span, li, h1, h2, h3, h4, h5, h6 {
                color: var(--dreader-text-color) !important;
                font-weight: var(--dreader-font-weight) !important;
                ${if (settings.overrideBookFont && fontFamilyName != "inherit") "font-family: var(--dreader-font-family) !important;" else ""}
            }
            $fontContrastCss
            #dreader-paginator {
                box-sizing: border-box !important;
                position: absolute !important;
                top: 0 !important;
                left: 0 !important;
                -webkit-column-fill: auto !important;
                column-fill: auto !important;
                overflow: hidden !important;
                background-color: var(--dreader-bg-color) !important;
                box-shadow: 200px 0 0 0 var(--dreader-bg-color) !important;
                color: var(--dreader-text-color) !important;
                font-size: var(--dreader-font-size) !important;
                line-height: var(--dreader-line-height) !important;
                overflow-wrap: break-word !important;
                word-wrap: break-word !important;
                $hyphenCss
            }
            #dreader-paginator p {
                $hyphenCss
            }
            $alignCss
            $indentCss
            $spacingCss
            $customSpacingCss
            #dreader-paginator > *, #dreader-paginator p, #dreader-paginator div, #dreader-paginator section, #dreader-paginator blockquote, #dreader-paginator pre, #dreader-paginator table, #dreader-paginator figure {
                max-width: 100% !important;
            }
            #dreader-paginator pre {
                white-space: pre-wrap !important;
                overflow-wrap: anywhere !important;
            }
            #dreader-paginator table {
                max-width: 100% !important;
                word-break: break-word !important;
                overflow-wrap: anywhere !important;
            }
            img, svg {
                max-width: 100% !important;
                max-height: calc(var(--dreader-page-height, 100vh) - var(--dreader-margin-top) - var(--dreader-margin-bottom) - 4px) !important;
                height: auto !important;
                object-fit: contain !important;
                break-inside: avoid !important;
                -webkit-column-break-inside: avoid !important;
            }
            html.dreader-front-matter,
            body.dreader-front-matter,
            #dreader-paginator.dreader-front-matter * {
                position: static !important;
                top: auto !important;
                right: auto !important;
                bottom: auto !important;
                left: auto !important;
                inset: auto !important;
                transform: none !important;
                translate: none !important;
                float: none !important;
                clear: none !important;
            }
            #dreader-paginator.dreader-front-matter,
            #dreader-paginator.dreader-front-matter * {
                break-before: auto !important;
                page-break-before: auto !important;
                break-after: auto !important;
                page-break-after: auto !important;
                break-inside: auto !important;
                page-break-inside: auto !important;
            }
            #dreader-paginator.dreader-front-matter figure {
                margin: 0 !important;
                padding: 0 !important;
            }
            #dreader-paginator.dreader-front-matter object {
                display: block !important;
                width: auto !important;
                max-width: 100% !important;
                max-height: calc(var(--dreader-page-height, 100vh) - var(--dreader-margin-top) - var(--dreader-margin-bottom) - 4px) !important;
                margin-left: auto !important;
                margin-right: auto !important;
                object-fit: contain !important;
                break-inside: auto !important;
                -webkit-column-break-inside: auto !important;
            }
            #dreader-paginator.dreader-front-matter svg {
                display: block !important;
                max-width: 100% !important;
                max-height: calc(var(--dreader-page-height, 100vh) - var(--dreader-margin-top) - var(--dreader-margin-bottom) - 4px) !important;
                margin-left: auto !important;
                margin-right: auto !important;
                break-inside: auto !important;
                -webkit-column-break-inside: auto !important;
            }
            #dreader-paginator.dreader-front-matter svg[height="100%"] {
                width: 100% !important;
                height: calc(var(--dreader-page-height, 100vh) - var(--dreader-margin-top) - var(--dreader-margin-bottom) - 4px) !important;
            }
            h1, h2, h3, h4, h5, h6 {
                break-after: avoid !important;
            }
            .dreader-translation, .dreader-chunk-orig {
                color: var(--dreader-text-color) !important;
                border-left-color: var(--dreader-text-color) !important;
            }
            a { color: var(--dreader-link-color); text-decoration: none; }
            a[epub\:type*="noteref"],
            a[epub\:type*="footnote"],
            a[class*="footnote"],
            a[class*="fn"],
            a[href*="#fn"],
            a[href*="#note"],
            a[href*="#ref"],
            a[href*="#ann"],
            a[href*="#N"] {
                text-decoration: underline !important;
                text-decoration-thickness: 1.5px !important;
                text-underline-offset: 2px !important;
                padding: 4px 6px !important;
                margin: -2px 0 !important;
                display: inline-block !important;
                line-height: 1.2 !important;
            }
        """.trimIndent()
    }

    private fun buildPreparedHtml(
        rawHtml: String,
        baseUrl: String,
        book: EpubBook,
        chapter: EpubChapter,
        chapterIndex: Int,
        segment: EpubChapterSegment,
        settings: UserSettings,
        includeExternalCssLink: Boolean,
        initialNavJson: String?,
    ): String {
        val sourceDoc = Jsoup.parse(rawHtml, baseUrl, Parser.xmlParser())
        return buildPreparedHtmlFromDoc(
            sourceDoc = sourceDoc,
            book = book,
            chapter = chapter,
            chapterIndex = chapterIndex,
            segment = segment,
            settings = settings,
            includeExternalCssLink = includeExternalCssLink,
            initialNavJson = initialNavJson,
        )
    }

    private fun buildPreparedHtmlFromDoc(
        sourceDoc: Document,
        book: EpubBook,
        chapter: EpubChapter,
        chapterIndex: Int,
        segment: EpubChapterSegment,
        settings: UserSettings,
        includeExternalCssLink: Boolean,
        initialNavJson: String?,
    ): String {
        val htmlEl = sourceDoc.selectFirst("html")
        if (htmlEl != null && htmlEl.attr("lang").isBlank() && !book.language.isNullOrBlank()) {
            htmlEl.attr("lang", book.language)
        }

        val isFrontMatter = EpubFrontMatterLayout.isFrontMatter(chapter, chapterIndex, sourceDoc)
        if (isFrontMatter) {
            EpubFrontMatterLayout.normalizeInlineLayout(sourceDoc)
            sourceDoc.select("html, body").addClass("dreader-front-matter")
        }

        EpubScriptSanitizer.sanitize(sourceDoc)
        val head = sourceDoc.head()
        head.select("title").filter { it.text().isBlank() }.forEach { it.remove() }
        head.select("meta[name=viewport]").remove()
        head.select("meta[name=__dreader_segment]").remove()
        head.select("meta[name=__dreader_initial_nav]").remove()

        head.prependElement("meta")
            .attr("name", "viewport")
            .attr("content", "width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no")

        head.appendElement("meta")
            .attr("name", "__dreader_segment")
            .attr("content", if (segment.fixedLayout) "1" else "0")
            .attr("data-start", segment.startFragment.orEmpty())
            .attr("data-end", segment.endFragment.orEmpty())

        if (!initialNavJson.isNullOrBlank()) {
            head.appendElement("meta")
                .attr("name", "__dreader_initial_nav")
                .attr("content", initialNavJson)
        }

        if (includeExternalCssLink) {
            head.appendElement("link")
                .attr("id", ReaderCssElementId)
                .attr("rel", "stylesheet")
                .attr("type", "text/css")
                .attr("href", "$VirtualEpubOrigin$VirtualReaderCssPath")
        } else {
            head.appendElement("style")
                .attr("id", ReaderCssElementId)
                .appendChild(DataNode(buildReaderCss(settings, segment.fixedLayout)))
        }

        if (includeExternalCssLink) {
            head.appendElement("script")
                .attr("type", "text/javascript")
                .attr("src", "$VirtualEpubOrigin$VirtualSelectionJsPath")
        }

        val body = sourceDoc.body()
        val originalContent = body.childNodes().toList()
        body.empty()
        val paginator = body.appendElement("div").attr("id", "dreader-paginator")
        if (isFrontMatter) paginator.addClass("dreader-front-matter")
        originalContent.forEach { paginator.appendChild(it) }

        head.appendElement("script").appendChild(DataNode(buildPaginationScript()))

        sourceDoc.outputSettings()
            .prettyPrint(false)
            .syntax(Syntax.html)
            .escapeMode(Entities.EscapeMode.base)
            .charset(Charsets.UTF_8)

        return sourceDoc.outerHtml()
    }

    private fun buildPaginationScript(): String = """
        function dreaderStride() {
            var p = document.getElementById('dreader-paginator');
            if (p && p.clientWidth > 0) return p.clientWidth;
            var docEl = document.documentElement;
            if (docEl) {
                var r = docEl.getBoundingClientRect();
                if (r && r.width > 0) return Math.floor(r.width);
            }
            return Math.max(1, Math.floor(window.innerWidth || 1));
        }

        function dreaderApplySegmentBounds() {
            var meta = document.querySelector('meta[name="__dreader_segment"]');
            if (!meta || !document.body) return;
            var startId = meta.getAttribute('data-start') || '';
            var endId = meta.getAttribute('data-end') || '';
            if (!startId && !endId) return;
            var startEl = startId ? (document.getElementById(startId) || document.getElementsByName(startId)[0]) : null;
            var endEl = endId ? (document.getElementById(endId) || document.getElementsByName(endId)[0]) : null;
            if (!startEl && !endEl) return;

            function hideOutside(root) {
                var child = root.firstChild;
                while (child) {
                    var next = child.nextSibling;
                    if (child.nodeType === 1) {
                        var isAfterEnd = endEl && (child === endEl || (((endEl.compareDocumentPosition(child) & 4) !== 0) && !child.contains(endEl)));
                        var isBeforeStart = startEl && (((startEl.compareDocumentPosition(child) & 2) !== 0) && !child.contains(startEl));
                        if (isAfterEnd || isBeforeStart) {
                            child.style.setProperty('display', 'none', 'important');
                        } else if ((startEl && child.contains(startEl) && child !== startEl) ||
                                   (endEl && child.contains(endEl) && child !== endEl)) {
                            hideOutside(child);
                        }
                    } else if (child.nodeType === 3) {
                        var textBefore = startEl && ((startEl.compareDocumentPosition(child) & 2) !== 0);
                        var textAfter = endEl && ((endEl.compareDocumentPosition(child) & 4) !== 0);
                        if (textBefore || textAfter) {
                            child.nodeValue = '';
                        }
                    }
                    child = next;
                }
            }
            hideOutside(document.body);
        }

        function dreaderInitPagination() {
            var segMeta = document.querySelector('meta[name="__dreader_segment"]');
            if (segMeta && segMeta.getAttribute('content') === '1') return;

            dreaderApplySegmentBounds();
            var p = document.getElementById('dreader-paginator');
            if (!p) return;

            var docEl = document.documentElement;
            var w = (docEl && docEl.getBoundingClientRect().width > 0) ? Math.floor(docEl.getBoundingClientRect().width) : Math.max(1, Math.floor(window.innerWidth || 1));
            var h = window.innerHeight || document.documentElement.clientHeight;
            var style = getComputedStyle(document.documentElement);
            var ml = parseInt(style.getPropertyValue('--dreader-margin-left'));
            var mr = parseInt(style.getPropertyValue('--dreader-margin-right'));
            var mt = parseInt(style.getPropertyValue('--dreader-margin-top'));
            var mb = parseInt(style.getPropertyValue('--dreader-margin-bottom'));
            if (isNaN(ml)) ml = 8;
            if (isNaN(mr)) mr = 8;
            if (isNaN(mt)) mt = 8;
            if (isNaN(mb)) mb = 12;

            var colWidth = Math.max(100, w - ml - mr);
            var colGap = ml + mr;
            p.style.left = '0px';
            p.style.width = w + 'px';
            p.style.height = h + 'px';
            p.style.setProperty('--dreader-page-height', h + 'px');
            p.style.padding = mt + 'px ' + mr + 'px ' + mb + 'px ' + ml + 'px';

            p.style.columnWidth = colWidth + 'px';
            p.style.webkitColumnWidth = colWidth + 'px';
            p.style.columnGap = colGap + 'px';
            p.style.webkitColumnGap = colGap + 'px';
        }

        function dreaderGetPageInfo() {
            var p = document.getElementById('dreader-paginator');
            if (!p) return {currentPage: 1, totalPages: 1};
            var segMeta = document.querySelector('meta[name="__dreader_segment"]');
            if (segMeta && segMeta.getAttribute('content') === '1') {
                return {currentPage: 1, totalPages: 1};
            }
            var w = dreaderStride();
            var s = p.scrollWidth;
            var total = Math.max(1, Math.ceil((s - 2) / w));
            var transformMatch = p.style.transform && p.style.transform.match(/translateX\((-?[\d.]+)px\)/);
            var extraShift = transformMatch ? -parseFloat(transformMatch[1]) : 0;
            var x = p.scrollLeft + extraShift;
            var current = Math.min(total, Math.max(1, Math.round(x / w) + 1));
            return {currentPage: current, totalPages: total};
        }

        function dreaderGoToPage(page) {
            var p = document.getElementById('dreader-paginator');
            if (!p) return;
            var w = dreaderStride();
            var total = Math.max(1, Math.ceil((p.scrollWidth - 2) / w));
            var clamped = Math.max(1, Math.min(page, total));
            var targetX = (clamped - 1) * w;
            if (p.style.transform) p.style.transform = '';
            p.scrollLeft = targetX;
            var remainder = targetX - p.scrollLeft;
            if (remainder > 1) {
                p.style.transform = 'translateX(-' + remainder + 'px)';
            }
        }

        function dreaderScrollToFragment(fragmentId) {
            if (!fragmentId) return false;
            var el = document.getElementById(fragmentId) || document.getElementsByName(fragmentId)[0];
            if (!el) return false;
            var p = document.getElementById('dreader-paginator');
            if (!p) return false;
            var rect = el.getBoundingClientRect();
            var pRect = p.getBoundingClientRect();
            var transformMatch = p.style.transform && p.style.transform.match(/translateX\((-?[\d.]+)px\)/);
            var extraShift = transformMatch ? -parseFloat(transformMatch[1]) : 0;
            var absLeft = (rect.left - pRect.left) + p.scrollLeft + extraShift;
            var page = Math.max(1, Math.floor((absLeft + 2) / dreaderStride()) + 1);
            dreaderGoToPage(page);
            return true;
        }

        function dreaderRunInitialNavigation() {
            var meta = document.querySelector('meta[name="__dreader_initial_nav"]');
            if (!meta) return;
            try {
                var nav = JSON.parse(meta.getAttribute('content') || '{}');
                if (nav.type === 'anchor' && typeof nav.paragraphIndex === 'number' &&
                    window.dreaderSelection && window.dreaderSelection.restoreReadingAnchor) {
                    window.dreaderSelection.restoreReadingAnchor(
                        nav.paragraphIndex,
                        nav.pageOffset || 0,
                        typeof nav.paragraphProgress === 'number' ? nav.paragraphProgress : null
                    );
                } else if (nav.type === 'fragment' && nav.id) {
                    dreaderScrollToFragment(nav.id);
                } else if (nav.type === 'lastPage') {
                    dreaderGoToPage(dreaderGetPageInfo().totalPages);
                } else if (nav.type === 'fraction') {
                    var info = dreaderGetPageInfo();
                    var f = Math.max(0, Math.min(1, Number(nav.fraction) || 0));
                    var target = Math.max(1, Math.min(info.totalPages, Math.round(f * (info.totalPages - 1)) + 1));
                    dreaderGoToPage(target);
                } else if (nav.type === 'page' && typeof nav.page === 'number') {
                    dreaderGoToPage(nav.page);
                }
            } catch (_) {}
        }

        function dreaderNotifyInitialReady() {
            dreaderInitPagination();
            dreaderRunInitialNavigation();
            var imgTimer = null;
            var scheduleImgPaginationUpdate = function() {
                if (imgTimer) clearTimeout(imgTimer);
                imgTimer = setTimeout(function() {
                    if (window.AndroidBridge && typeof window.AndroidBridge.onPaginationUpdated === 'function') {
                        window.AndroidBridge.onPaginationUpdated();
                    }
                }, 80);
            };
            document.querySelectorAll('#dreader-paginator img').forEach(function(img) {
                if (!img.complete) {
                    img.addEventListener('load', scheduleImgPaginationUpdate, { once: true });
                    img.addEventListener('error', scheduleImgPaginationUpdate, { once: true });
                }
            });
            requestAnimationFrame(function() {
                if (window.AndroidBridge && typeof window.AndroidBridge.onInitialLayoutReady === 'function') {
                    var info = dreaderGetPageInfo();
                    var rawAnchor = window.dreaderSelection && window.dreaderSelection.getReadingAnchor
                        ? window.dreaderSelection.getReadingAnchor()
                        : null;
                    var anchor = null;
                    try { anchor = rawAnchor ? JSON.parse(rawAnchor) : null; } catch (_) {}
                    window.AndroidBridge.onInitialLayoutReady(JSON.stringify({ pageInfo: info, readingAnchor: anchor }));
                }
            });
        }

        function dreaderHandleResize() {
            var prevPage = dreaderGetPageInfo().currentPage;
            dreaderInitPagination();
            dreaderGoToPage(prevPage);
        }

        window.addEventListener('DOMContentLoaded', dreaderInitPagination);
        window.addEventListener('resize', dreaderHandleResize);
        window.addEventListener('load', function() {
            if (document.fonts && document.fonts.ready) {
                document.fonts.ready.then(function() {
                    requestAnimationFrame(dreaderNotifyInitialReady);
                });
            } else {
                requestAnimationFrame(dreaderNotifyInitialReady);
            }
        });
    """.trimIndent()

    private fun extractSegmentText(doc: Document, startFragment: String?, endFragment: String?): String {
        val body = doc.body() ?: return doc.text()
        val startId = startFragment?.removePrefix("#")?.trim()?.ifBlank { null }
        val endId = endFragment?.removePrefix("#")?.trim()?.ifBlank { null }
        val startEl = startId?.let { doc.getElementById(it) ?: doc.selectFirst("[name=$it]") }
        val endEl = endId?.let { doc.getElementById(it) ?: doc.selectFirst("[name=$it]") }
        if (startEl == null && endEl == null) return body.text()
        var started = startEl == null
        var ended = false
        val sb = StringBuilder()
        body.traverse(object : org.jsoup.select.NodeVisitor {
            override fun head(node: org.jsoup.nodes.Node, depth: Int) {
                if (ended) return
                if (node === startEl) started = true
                if (node === endEl) {
                    ended = true
                    return
                }
                if (started && node is org.jsoup.nodes.TextNode) {
                    val t = node.text().trim()
                    if (t.isNotEmpty()) {
                        if (sb.isNotEmpty()) sb.append(' ')
                        sb.append(t)
                    }
                }
            }

            override fun tail(node: org.jsoup.nodes.Node, depth: Int) = Unit
        })
        return sb.toString()
    }

    private fun parseBlocking(context: Context, uri: Uri, fallbackTitle: String): EpubBook {
        val root = File(
            context.cacheDir,
            "dreader/epub/${uri.toString().hashCode().toUInt().toString(16)}",
        )
        return synchronized(cacheMutex) {
            val archiveFile = File(root, EpubArchiveFileName)
            val metaFile = File(root, EpubMetaFileName)
            val sourceSig = sourceSignature(context, uri)
            val cachedSig = if (metaFile.isFile) runCatching { metaFile.readText() }.getOrNull() else null

            if (!archiveFile.isFile || archiveFile.length() == 0L ||
                (sourceSig != null && cachedSig != null && sourceSig != cachedSig)
            ) {
                root.deleteRecursively()
                root.mkdirs()
                copyArchive(context, uri, archiveFile)
                if (sourceSig != null) metaFile.writeText(sourceSig)
            }

            val archive = EpubArchive.open(archiveFile, root, fallbackTitle)
            // Extract only the cover file (1 file) so ReaderTOC and BookInfoContent AsyncImage work out of the box
            archive.coverPath?.let { cover ->
                val target = File(root, cover.replace('/', File.separatorChar))
                if (!target.isFile) archive.extractSingleFile(cover, target)
            }

            EpubBook(
                title = archive.title,
                author = archive.author,
                description = archive.description,
                publisher = archive.publisher,
                language = archive.language,
                date = archive.date,
                extractedRoot = root,
                chapters = archive.logicalChapters,
                archiveFile = archiveFile,
                coverPath = archive.coverPath,
                tags = archive.tags,
                series = archive.series,
                seriesIndex = archive.seriesIndex,
                identifier = archive.identifier,
                bookId = archive.bookId,
                toc = archive.toc,
                pageProgressionDirection = archive.pageProgressionDirection,
                fixedLayout = archive.fixedLayout,
            ).also { it.archive = archive }
        }
    }

    private fun sourceSignature(context: Context, uri: Uri): String? {
        if (uri.scheme == "file") {
            val f = uri.path?.let(::File)?.takeIf(File::isFile) ?: return null
            return "${f.length()}:${f.lastModified()}"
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

    private fun copyArchive(context: Context, uri: Uri, archiveFile: File) {
        val tmp = File(archiveFile.parentFile, "${archiveFile.name}.tmp")
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(tmp).use { output -> input.copyTo(output) }
        } ?: throw IllegalArgumentException("Unable to read EPUB stream.")
        if (archiveFile.exists()) archiveFile.delete()
        check(tmp.renameTo(archiveFile)) { "Could not finalize EPUB cache." }
    }

    // Legacy extraction helpers kept only for direct unit tests of render()
    private fun ensureChapterExtracted(book: EpubBook, chapter: EpubChapter) {
        if (chapter.file.isFile) return
        val archiveFile = book.archiveFile ?: return
        ZipFile(archiveFile).use { zip -> extractEntry(zip, book.extractedRoot, chapter.archivePath) }
    }

    private fun ensureReferencedAssets(book: EpubBook, chapter: EpubChapter, document: Document) {
        val archiveFile = book.archiveFile ?: return
        val chapterDirectory = chapter.archivePath.substringBeforeLast('/', "")
        val visitedCssPaths = mutableSetOf<String>()
        ZipFile(archiveFile).use { zip ->
            document.select("img, image, link[rel=stylesheet]").forEach { element ->
                val attr = when {
                    element.hasAttr("src") -> "src"
                    element.hasAttr("xlink:href") -> "xlink:href"
                    element.hasAttr("href") -> "href"
                    else -> ""
                }
                if (attr.isNotBlank()) {
                    val rawRef = element.attr(attr)
                    if (rawRef.isNotBlank() && !rawRef.startsWith("http") && !rawRef.startsWith("file:")) {
                        val archivePath = normalizeRelativePath(chapterDirectory, rawRef)
                        val extracted = extractEntry(zip, book.extractedRoot, archivePath)
                        if (extracted != null && element.tagName() == "link") {
                            ensureCssAssets(zip, book.extractedRoot, archivePath, extracted, visitedCssPaths)
                        }
                    }
                }
            }
            document.select("style").forEach { style ->
                ensureCssAssetsFromString(zip, book.extractedRoot, chapterDirectory, style.data(), visitedCssPaths)
            }
        }
    }

    private fun ensureCssAssets(
        zip: ZipFile,
        root: File,
        cssArchivePath: String,
        cssFile: File,
        visitedCssPaths: MutableSet<String>,
    ) {
        if (!visitedCssPaths.add(cssArchivePath)) return
        ensureCssAssetsFromString(
            zip,
            root,
            cssArchivePath.substringBeforeLast('/', ""),
            cssFile.readText(),
            visitedCssPaths,
        )
    }

    private fun ensureCssAssetsFromString(
        zip: ZipFile,
        root: File,
        archiveDir: String,
        css: String,
        visitedCssPaths: MutableSet<String>,
    ) {
        CssUrlRegex.findAll(css).forEach { match ->
            val path = match.groupValues[2]
            if (!path.startsWith("http") && !path.startsWith("data:") && !path.startsWith("file:")) {
                extractEntry(zip, root, normalizeRelativePath(archiveDir, path))
            }
        }
        CssImportRegex.findAll(css).forEach { match ->
            val path = match.groupValues[1]
            if (!path.startsWith("http") && !path.startsWith("file:")) {
                val assetPath = normalizeRelativePath(archiveDir, path)
                extractEntry(zip, root, assetPath)?.let {
                    ensureCssAssets(zip, root, assetPath, it, visitedCssPaths)
                }
            }
        }
    }

    private fun extractEntry(zip: ZipFile, root: File, archivePath: String): File? {
        val entry = zip.getEntry(archivePath) ?: return null
        val target = File(root, archivePath.replace('/', File.separatorChar)).canonicalFile
        if (target.exists()) return target
        target.parentFile?.mkdirs()
        zip.getInputStream(entry).use { input ->
            FileOutputStream(target).use { output -> input.copyTo(output) }
        }
        return target
    }

    private fun normalizeRelativePath(basePath: String, relativePath: String): String {
        val cleanRelative = relativePath.substringBefore('#')
        if (cleanRelative.isEmpty()) return ""
        val combined = if (basePath.isEmpty()) cleanRelative else "$basePath/$cleanRelative"
        return runCatching { normalizeArchivePath(combined) }.getOrDefault(cleanRelative)
    }
}
