package com.drobosoft.DReader.ui.reader

import org.json.JSONArray
import org.json.JSONObject
import com.drobosoft.DReader.reader.epub.ChapterPageInfo
import com.drobosoft.DReader.reader.epub.ReaderCssElementId

/** Explicit Kotlin/selection.js contract for paragraph translation scanning. */
internal data class VisibleParagraph(
    val stableId: String,
    val domId: String,
    val text: String,
    val status: String,
    val before: String?,
    val after: String?,
)

internal data class VisibleParagraphScan(
    val page: String,
    val paragraphs: List<VisibleParagraph>,
)

internal data class ClickedParagraph(val domId: String, val text: String)

internal data class ReadingAnchor(
    val paragraphIndex: Int,
    val pageOffset: Int,
    val paragraphProgress: Float? = null
)

internal data class ReaderSnapshot(
    val pageInfo: ChapterPageInfo,
    val readingAnchor: ReadingAnchor?
)

internal object TranslationBridgeContract {
    fun parseVisibleParagraphs(rawResult: String): VisibleParagraphScan? {
        if (rawResult.isBlank() || rawResult == "null" || rawResult == "undefined") return null
        try {
            val decoded = decodeJavascriptResult(rawResult)
            if (decoded.isBlank() || decoded == "null" || decoded == "no-bridge") return null
            val json = JSONObject(decoded)
            val page = json.optString("page").takeIf { it.isNotBlank() } ?: return null
            val paragraphsArray = json.optJSONArray("paragraphs") ?: return null
            val paragraphs = mutableListOf<VisibleParagraph>()
            for (i in 0 until paragraphsArray.length()) {
                val item = paragraphsArray.optJSONObject(i) ?: continue
                val stableId = item.optString("stableId", "")
                val domId = item.optString("domId", "")
                val text = item.optString("text", "").trim()
                if (stableId.isBlank() || domId.isBlank() || text.isBlank()) continue
                paragraphs.add(
                    VisibleParagraph(
                        stableId = stableId,
                        domId = domId,
                        text = text,
                        status = item.optString("status", ""),
                        before = item.optString("prevText", "").trim().ifBlank { null },
                        after = item.optString("nextText", "").trim().ifBlank { null }
                    )
                )
            }
            return VisibleParagraphScan(page, paragraphs)
        } catch (e: Exception) {
            return null
        }
    }

    fun parseClickedParagraph(rawResult: String): ClickedParagraph? {
        if (rawResult.isBlank() || rawResult == "null" || rawResult == "undefined") return null
        return try {
            val json = JSONObject(decodeJavascriptResult(rawResult))
            val domId = json.optString("domId").trim()
            val text = json.optString("text").trim()
            if (domId.isBlank() || text.isBlank()) null else ClickedParagraph(domId, text)
        } catch (_: Exception) { null }
    }

    fun parseReadingAnchor(rawResult: String): ReadingAnchor? = try {
        val json = JSONObject(decodeJavascriptResult(rawResult))
        val paragraphIndex = json.optInt("paragraphIndex", -1)
        val pageOffset = json.optInt("pageOffset", -1)
        val paragraphProgress = if (json.has("paragraphProgress") && !json.isNull("paragraphProgress")) {
            json.optDouble("paragraphProgress").toFloat().takeIf { it.isFinite() }?.coerceIn(0f, 1f)
        } else {
            null
        }
        if (paragraphIndex < 0 || pageOffset < 0) null else {
            ReadingAnchor(paragraphIndex, pageOffset, paragraphProgress)
        }
    } catch (_: Exception) {
        null
    }

    fun readerSnapshotScript(): String = """
        (function() {
          var info = typeof dreaderGetPageInfo === 'function' ? dreaderGetPageInfo() : {currentPage:1,totalPages:1};
          var rawAnchor = window.dreaderSelection && window.dreaderSelection.getReadingAnchor
            ? window.dreaderSelection.getReadingAnchor()
            : null;
          var anchor = null;
          try { anchor = rawAnchor ? JSON.parse(rawAnchor) : null; } catch (_) {}
          return JSON.stringify({pageInfo:info,readingAnchor:anchor});
        })()
    """.trimIndent()

    fun updateReaderAppearanceScript(
        css: String,
        snapshot: ReaderSnapshot?,
        keepTranslationTogether: Boolean,
    ): String {
        val anchor = snapshot?.readingAnchor?.let {
            JSONObject()
                .put("paragraphIndex", it.paragraphIndex)
                .put("pageOffset", it.pageOffset)
                .put("paragraphProgress", it.paragraphProgress ?: JSONObject.NULL)
                .toString()
        } ?: "null"
        val fallbackFraction = snapshot?.pageInfo?.let { pageInfo ->
            if (pageInfo.totalPages <= 1) 0f
            else (pageInfo.currentPage - 1).toFloat() / (pageInfo.totalPages - 1).toFloat()
        } ?: 0f

        return """
            (function(css, anchor, fallbackFraction, keepTogether) {
              var style = document.getElementById(${javascriptString(ReaderCssElementId)});
              if (style && style.tagName.toLowerCase() === 'link') {
                var replacement = document.createElement('style');
                replacement.id = ${javascriptString(ReaderCssElementId)};
                style.parentNode.replaceChild(replacement, style);
                style = replacement;
              } else if (!style) {
                style = document.createElement('style');
                style.id = ${javascriptString(ReaderCssElementId)};
                document.head.appendChild(style);
              }
              style.textContent = css;
              if (typeof dreaderInitPagination === 'function') dreaderInitPagination();
              if (window.dreaderSelection && window.dreaderSelection.setKeepTranslationTogether) {
                window.dreaderSelection.setKeepTranslationTogether(keepTogether, false);
              }
              var restored = anchor && window.dreaderSelection &&
                window.dreaderSelection.restoreReadingAnchor
                  ? window.dreaderSelection.restoreReadingAnchor(
                      anchor.paragraphIndex,
                      anchor.pageOffset,
                      anchor.paragraphProgress
                    )
                  : false;
              if (!restored && typeof dreaderGetPageInfo === 'function' &&
                  typeof dreaderGoToPage === 'function') {
                var info = dreaderGetPageInfo();
                var targetPage = Math.max(
                  1,
                  Math.min(info.totalPages, Math.round(fallbackFraction * (info.totalPages - 1)) + 1)
                );
                dreaderGoToPage(targetPage);
              }
              return true;
            })(
              ${javascriptString(css)},
              $anchor,
              $fallbackFraction,
              $keepTranslationTogether
            )
        """.trimIndent()
    }

    fun parseReaderSnapshot(rawResult: String): ReaderSnapshot? {
        return try {
            val root = JSONObject(decodeJavascriptResult(rawResult))
            val page = root.optJSONObject("pageInfo") ?: return null
            val currentPage = page.optInt("currentPage", -1)
            val totalPages = page.optInt("totalPages", -1)
            if (currentPage < 1 || totalPages < 1 || currentPage > totalPages) return null
            val anchor = root.optJSONObject("readingAnchor")?.let {
                parseReadingAnchor(it.toString())
            }
            ReaderSnapshot(
                pageInfo = ChapterPageInfo(currentPage, totalPages),
                readingAnchor = anchor
            )
        } catch (_: Exception) {
            null
        }
    }

    fun parseImageAtPointResult(rawResult: String): String? = try {
        val json = JSONObject(decodeJavascriptResult(rawResult))
        json.optString("url").trim().takeIf { it.isNotBlank() && it != "null" }
    } catch (_: Exception) {
        null
    }

    fun documentEpochScript(): String = """
        (function(){return JSON.stringify(window.__dreaderDocumentEpoch||(window.__dreaderDocumentEpoch=String(Date.now())+'-'+String(Math.random())));})()
    """.trimIndent()

    fun parseDocumentEpoch(rawResult: String): String? = try {
        decodeJavascriptResult(rawResult).trim().takeIf { it.isNotBlank() && it != "null" }
    } catch (_: Exception) { null }

    fun targetTranslationInjectionScript(
        domId: String,
        _epoch: String,
        translation: String,
        chunkResult: ChunkingResult? = null
    ): String {
        val chunksJson = if (chunkResult != null && !chunkResult.usedFallback && chunkResult.chunks.size > 1) {
            val array = JSONArray()
            chunkResult.chunks.forEach { chunk ->
                array.put(JSONObject().apply {
                    put("original", chunk.original)
                    put("translation", chunk.translation)
                    put("isFirst", chunk.isFirst)
                })
            }
            array.toString()
        } else null

        return """
            (function(id,text,chunks){
              if(window.dreaderSelection && window.dreaderSelection.injectTranslation) {
                return JSON.stringify({status: window.dreaderSelection.injectTranslation(id, text, chunks) ? 'injected' : 'missing'});
              }
              return JSON.stringify({status:'no-bridge'});
            })(${javascriptString(domId)},${javascriptString(translation)},${if (chunksJson != null) javascriptString(chunksJson) else "null"})
        """.trimIndent()
    }

    fun targetTranslationErrorInjectionScript(domId: String, message: String, retryInSeconds: Int = 0): String = """
        (function(id,msg,sec){
          if(window.dreaderSelection && window.dreaderSelection.injectTranslationError) {
            return JSON.stringify({status: window.dreaderSelection.injectTranslationError(id, msg, sec) ? 'error-injected' : 'missing'});
          }
          return JSON.stringify({status:'no-bridge'});
        })(${javascriptString(domId)},${javascriptString(message)},$retryInSeconds)
    """.trimIndent()

    fun setPendingTranslationScript(domId: String): String = """
        (function(id){
          if(window.dreaderSelection && window.dreaderSelection.setPending) {
            return JSON.stringify({status: window.dreaderSelection.setPending(id) ? 'pending-set' : 'missing'});
          }
          return JSON.stringify({status:'no-bridge'});
        })(${javascriptString(domId)})
    """.trimIndent()

    fun clearTranslationsScript(): String = """
        (function(){
          if(window.dreaderSelection && window.dreaderSelection.clearTranslations) {
            return JSON.stringify({status: window.dreaderSelection.clearTranslations() ? 'cleared' : 'failed'});
          }
          return JSON.stringify({status:'no-bridge'});
        })()
    """.trimIndent()

    fun resetParagraphStatusScript(domId: String): String = """
        (function(){
          if(window.dreaderSelection && window.dreaderSelection.resetStatus) {
            window.dreaderSelection.resetStatus(${javascriptString(domId)});
          }
        })()
    """.trimIndent()

    fun setChapterIdentityScript(title: String): String =
        "document.documentElement.setAttribute('data-chapter-id', ${javascriptString(title)});"

    fun scrollToAnchorScript(anchor: String): String = """
        (function(anchor) {
            if (typeof dreaderScrollToFragment === 'function' && dreaderScrollToFragment(anchor)) {
                return true;
            }
            var target = document.getElementById(anchor) || document.getElementsByName(anchor)[0];
            if (!target) {
                var all = document.querySelectorAll('[id], [name]');
                for (var i = 0; i < all.length; i++) {
                    if (all[i].id === anchor || all[i].getAttribute('name') === anchor) {
                        target = all[i];
                        break;
                    }
                }
            }
            if (target) {
                var p = document.getElementById('dreader-paginator');
                if (p) {
                    var w = typeof dreaderStride === 'function' ? dreaderStride() : window.innerWidth;
                    var page = Math.floor(target.offsetLeft / w) + 1;
                    if (typeof dreaderGoToPage === 'function') dreaderGoToPage(page);
                    else p.scrollLeft = (page - 1) * w;
                    return true;
                }
            }
            return false;
        })(${javascriptString(anchor)})
    """.trimIndent()

    fun getParagraphAtPointScript(x: Float, y: Float): String = """
        (function(x,y){
          if(window.dreaderSelection && window.dreaderSelection.getParagraphAtPoint) {
            return window.dreaderSelection.getParagraphAtPoint(x, y);
          }
          return null;
        })($x,$y)
    """.trimIndent()

    data class ParagraphAtPointResult(val domId: String, val text: String)

    fun parseParagraphAtPointResult(rawResult: String): ParagraphAtPointResult? = try {
        val clean = decodeJavascriptResult(rawResult).trim()
        if (clean.isBlank() || clean == "null") null else {
            val json = JSONObject(clean)
            val domId = json.optString("domId", "")
            val text = json.optString("text", "")
            if (domId.isBlank() || text.isBlank()) null else ParagraphAtPointResult(domId, text)
        }
    } catch (_: Exception) { null }

    fun isInteractiveAtPointScript(x: Float, y: Float): String = """
        (function(x,y){
          var el = document.elementFromPoint(x, y);
          if (!el) return false;
          var current = el;
          while(current && current !== document.body && current !== document.documentElement) {
            var tag = current.tagName ? current.tagName.toUpperCase() : '';
            if (tag === 'BUTTON' || tag === 'INPUT') {
              return true;
            }
            if (tag === 'A' && current.hasAttribute('href') && current.getAttribute('href').length > 0) {
              return true;
            }
            current = current.parentElement;
          }
          return false;
        })($x,$y)
    """.trimIndent()

    private fun decodeJavascriptResult(result: String): String =
        if (result.length >= 2 && result.startsWith("\"") && result.endsWith("\"")) {
            result.substring(1, result.length - 1)
                .replace("\\\"", "\"")
                .replace("\\\\", "\\")
                .replace("\\n", "\n")
                .replace("\\r", "\r")
                .replace("\\t", "\t")
        } else result

    fun javascriptString(value: String): String = buildString {
        append('"')
        value.forEach { character ->
            when (character) {
                '\\' -> append("\\\\")
                '"' -> append("\\\"")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                '\t' -> append("\\t")
                else -> if (character.code < 0x20 || character == '\u2028' || character == '\u2029') {
                    append("\\u").append(character.code.toString(16).padStart(4, '0'))
                } else {
                    append(character)
                }
            }
        }
        append('"')
    }
}
