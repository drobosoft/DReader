package com.drobosoft.DReader.ui.reader

import android.graphics.Bitmap
import com.drobosoft.DReader.reader.epub.ChapterPageInfo
import com.drobosoft.DReader.reader.epub.EpubBook
import com.drobosoft.DReader.reader.epub.RenderedChapter
import com.drobosoft.DReader.reader.pdf.PdfBook
import com.drobosoft.DReader.reader.pdf.PdfInternalLink
import com.drobosoft.DReader.reader.pdf.PdfOutlineEntry
import com.drobosoft.DReader.reader.pdf.PdfSettings
import org.json.JSONObject

data class BookProgress(
    val currentChapterPage: Int,
    val totalChapterPages: Int,
    val totalProgression: Double,
    val chapterMarkers: List<Float>,
    val chapterWeights: List<Double>,
    val estimatedCurrentBookPage: Int,
    val estimatedTotalBookPages: Int,
)

sealed class ReaderState {
    object Idle : ReaderState()
    object Loading : ReaderState()
    data class Success(
        val book: EpubBook,
        val currentChapterIndex: Int,
        val currentSegmentIndex: Int = 0,
        val currentChapter: RenderedChapter,
        val initialScrollFraction: Float,
        val pageInfo: ChapterPageInfo = ChapterPageInfo(1, 1),
        val requestPage: Int? = null,
        val pageRequestId: Long = 0L,
        val initialParagraphIndex: Int? = null,
        val initialParagraphPageOffset: Int = 0,
        val initialParagraphProgress: Float? = null,
        val positionRequestId: Long = 0L,
        val bookProgress: BookProgress = BookProgress(1, 1, 0.0, emptyList(), emptyList(), 1, 1),
        val isPaginationStable: Boolean = false,
    ) : ReaderState()
    data class PdfSuccess(
        val pdfBook: PdfBook,
        val currentPage: Int,
        val totalPages: Int,
        val pdfSettings: PdfSettings,
        val currentBitmap: Bitmap? = null,
        val outline: List<PdfOutlineEntry> = emptyList(),
        val internalLinks: List<PdfInternalLink> = emptyList(),
        val isRendering: Boolean = false,
        val renderError: String? = null,
    ) : ReaderState()
    data class Error(val message: String) : ReaderState()
}

data class FootnoteData(val title: String, val content: String)

data class BookSearchResult(
    val chapterIndex: Int,
    val chapterTitle: String,
    val context: String,
    val queryMatch: String,
    val scrollFraction: Float,
    val estimatedPage: Int,
    val segmentIndex: Int = 0,
)

data class Bookmark(
    val chapterIndex: Int,
    val chapterTitle: String,
    val scrollFraction: Float,
    val estimatedPage: Int,
    val snippet: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val segmentIndex: Int = 0,
    val paragraphIndex: Int? = null,
) {
    fun toJSON() = JSONObject().apply {
        put("chapterIndex", chapterIndex)
        put("segmentIndex", segmentIndex)
        put("chapterTitle", chapterTitle)
        put("scrollFraction", scrollFraction.toDouble())
        put("estimatedPage", estimatedPage)
        put("snippet", snippet)
        put("timestamp", timestamp)
        paragraphIndex?.let { put("paragraphIndex", it) }
    }
    companion object {
        fun fromJSON(json: JSONObject) = Bookmark(
            chapterIndex = json.getInt("chapterIndex"),
            segmentIndex = json.optInt("segmentIndex", 0).coerceAtLeast(0),
            chapterTitle = json.optString("chapterTitle", "Chapter"),
            scrollFraction = json.getDouble("scrollFraction").toFloat(),
            estimatedPage = json.getInt("estimatedPage"),
            snippet = json.optString("snippet", ""),
            timestamp = json.optLong("timestamp", 0),
            paragraphIndex = if (json.has("paragraphIndex") && !json.isNull("paragraphIndex")) {
                json.optInt("paragraphIndex").takeIf { it >= 0 }
            } else {
                null
            },
        )
    }
}
