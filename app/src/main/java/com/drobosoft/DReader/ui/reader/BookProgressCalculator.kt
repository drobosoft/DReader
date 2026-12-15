package com.drobosoft.DReader.ui.reader

import com.drobosoft.DReader.data.UserSettings
import com.drobosoft.DReader.reader.epub.ChapterPageInfo
import com.drobosoft.DReader.reader.epub.EpubBook
import kotlin.math.ceil
import kotlin.math.pow
import kotlin.math.roundToInt

internal data class SeekTarget(
    val chapterIndex: Int,
    val segmentIndex: Int,
    val scrollFraction: Float,
)

internal object BookProgressCalculator {
    private const val DEFAULT_CHARS_PER_PAGE = 1500.0

    /**
     * Estimates chars per page from typography alone so book pagination stays stable
     * while navigating between chapters.
     */
    fun estimateCharsPerPageFromSettings(settings: UserSettings): Double {
        val safeFontSize = settings.fontSize.coerceIn(10, 48).toDouble()
        val safeLineSpacing = settings.lineSpacing.coerceIn(0.9f, 2.5f).toDouble()

        val fontFactor = (20.0 / safeFontSize).pow(2.0)
        val lineFactor = 1.2 / safeLineSpacing

        val horizMargin = (settings.leftMargin + settings.rightMargin).coerceIn(0, 200).toDouble()
        val vertMargin = (settings.topMargin + settings.bottomMargin).coerceIn(0, 200).toDouble()
        val marginFactor = ((400.0 - horizMargin) / 368.0).coerceIn(0.55, 1.15) *
            ((600.0 - vertMargin) / 600.0).coerceIn(0.7, 1.05)

        return (DEFAULT_CHARS_PER_PAGE * fontFactor * lineFactor * marginFactor)
            .coerceIn(300.0, 5000.0)
    }

    fun progressToFraction(info: ChapterPageInfo): Float {
        if (info.totalPages <= 1) return 0f
        return (info.currentPage - 1).toFloat() / (info.totalPages - 1).toFloat().coerceAtLeast(1f)
    }

    fun estimatedBookPageFromProgress(progress: Double, totalPages: Int): Int {
        if (totalPages <= 1) return 1
        return (progress.coerceIn(0.0, 1.0) * (totalPages - 1)).roundToInt() + 1
    }

    fun computeCalibratedCharsPerPage(
        book: EpubBook,
        measuredChapterPages: Map<Int, Int>,
    ): Double? {
        var measuredChars = 0.0
        var measuredScreens = 0.0
        for ((idx, pages) in measuredChapterPages) {
            val chapter = book.chapters.getOrNull(idx) ?: continue
            if (chapter.segments.size > 1) continue
            if (pages <= 0 || chapter.charCount <= 0) continue
            measuredChars += chapter.charCount.toDouble()
            measuredScreens += (pages - 0.5).coerceAtLeast(0.5)
        }
        if (measuredScreens <= 0.0 || measuredChars <= 0.0) return null
        return (measuredChars / measuredScreens).coerceIn(800.0, 3000.0)
    }

    fun calculateBookProgress(
        book: EpubBook,
        chapterIndex: Int,
        segmentIndex: Int,
        info: ChapterPageInfo,
        estimatedCharsPerPage: Double? = null,
        measuredChapterPages: Map<Int, Int> = emptyMap(),
    ): BookProgress {
        val chapters = book.chapters
        if (chapters.isEmpty()) {
            return BookProgress(1, 1, 0.0, emptyList(), emptyList(), 1, 1)
        }
        val weights = chapters.map { it.charCount.toDouble().coerceAtLeast(1.0) }
        val totalWeight = weights.sum().coerceAtLeast(1.0)
        val charsPerPage = computeCalibratedCharsPerPage(book, measuredChapterPages)
            ?: estimatedCharsPerPage
            ?: DEFAULT_CHARS_PER_PAGE

        val chapterObj = chapters[chapterIndex]
        val isMultiSegment = chapterObj.segments.size > 1
        val chapterProgression = if (isMultiSegment) {
            val segWeights = chapterObj.segments.map { it.charCount.toDouble().coerceAtLeast(1.0) }
            val segTotal = segWeights.sum().coerceAtLeast(1.0)
            val segBefore = segWeights.take(segmentIndex.coerceIn(0, segWeights.size)).sum()
            val curSegWeight = segWeights.getOrElse(segmentIndex) { 1.0 }
            val segProg = if (info.totalPages > 1) {
                (info.currentPage - 1).toDouble() / (info.totalPages - 1).toDouble()
            } else 0.0
            ((segBefore + curSegWeight * segProg) / segTotal).coerceIn(0.0, 1.0)
        } else if (info.totalPages > 1) {
            (info.currentPage - 1).toDouble() / (info.totalPages - 1).toDouble()
        } else 0.0

        val weightBefore = weights.take(chapterIndex).sum()
        val currentLogicalCharacters = weightBefore + weights[chapterIndex] * chapterProgression
        val totalProgression = (currentLogicalCharacters / totalWeight).coerceIn(0.0, 1.0)

        var cumulativeWeight = 0.0
        val markers = weights.map { weight ->
            val position = (cumulativeWeight / totalWeight).toFloat()
            cumulativeWeight += weight
            position.coerceIn(0f, 1f)
        }

        val estimatedTotalBookPages: Int
        val estimatedCurrentBookPage: Int
        if (measuredChapterPages.isNotEmpty()) {
            var total = 0
            var currentStart = 0
            var currentCount = 1
            for (i in chapters.indices) {
                val count = measuredChapterPages[i]
                    ?: (kotlin.math.floor(weights[i] / charsPerPage).toInt() + 1).coerceAtLeast(1)
                if (i == chapterIndex) {
                    currentStart = total
                    currentCount = count
                }
                total += count
            }
            val inChapterOffset = if (isMultiSegment) {
                (chapterProgression * (currentCount - 1))
                    .roundToInt()
                    .coerceIn(0, currentCount - 1)
            } else {
                (info.currentPage - 1).coerceAtLeast(0)
            }
            estimatedCurrentBookPage = currentStart + inChapterOffset + 1
            estimatedTotalBookPages = maxOf(total, estimatedCurrentBookPage)
        } else {
            estimatedTotalBookPages =
                ceil(totalWeight / charsPerPage).toInt().coerceAtLeast(1)
            estimatedCurrentBookPage =
                estimatedBookPageFromProgress(totalProgression, estimatedTotalBookPages)
        }

        return BookProgress(
            currentChapterPage = info.currentPage,
            totalChapterPages = info.totalPages,
            totalProgression = totalProgression,
            chapterMarkers = markers,
            chapterWeights = weights,
            estimatedCurrentBookPage = estimatedCurrentBookPage,
            estimatedTotalBookPages = estimatedTotalBookPages,
        )
    }

    fun resolveSeekTarget(book: EpubBook, fraction: Float): SeekTarget {
        val safeFraction = fraction.coerceIn(0f, 1f)
        val chapters = book.chapters
        if (chapters.isEmpty()) return SeekTarget(0, 0, 0f)
        val weights = chapters.map { it.charCount.toDouble().coerceAtLeast(1.0) }
        val totalWeight = weights.sum().coerceAtLeast(1.0)
        val targetPosition = safeFraction.toDouble() * totalWeight
        var cumulativeWeight = 0.0
        for (i in chapters.indices) {
            val chapterEnd = cumulativeWeight + weights[i]
            if (targetPosition <= chapterEnd || i == chapters.lastIndex) {
                val fractionInChapter = ((targetPosition - cumulativeWeight) / weights[i]).coerceIn(0.0, 1.0)
                val segments = chapters[i].segments
                if (segments.isNotEmpty()) {
                    val segmentWeights = segments.map { it.charCount.toDouble().coerceAtLeast(1.0) }
                    val segmentTotal = segmentWeights.sum().coerceAtLeast(1.0)
                    val segmentPosition = fractionInChapter * segmentTotal
                    var segmentStart = 0.0
                    for (segIdx in segments.indices) {
                        val segmentEnd = segmentStart + segmentWeights[segIdx]
                        if (segmentPosition <= segmentEnd || segIdx == segments.lastIndex) {
                            val segmentFraction = ((segmentPosition - segmentStart) / segmentWeights[segIdx]).coerceIn(0.0, 1.0)
                            return SeekTarget(i, segIdx, segmentFraction.toFloat())
                        }
                        segmentStart = segmentEnd
                    }
                }
                return SeekTarget(i, 0, fractionInChapter.toFloat())
            }
            cumulativeWeight = chapterEnd
        }
        return SeekTarget(0, 0, 0f)
    }

    fun getEstimatedPageForBookmark(state: ReaderState.Success?, bookmark: Bookmark): Int {
        val s = state ?: return bookmark.estimatedPage
        val weights = s.bookProgress.chapterWeights
        if (weights.isEmpty() || bookmark.chapterIndex >= weights.size) return bookmark.estimatedPage
        val totalWeight = weights.sum().coerceAtLeast(1.0)
        val weightBefore = weights.take(bookmark.chapterIndex).sum()
        val chapter = s.book.chapters.getOrNull(bookmark.chapterIndex)
        val chapterProgression = if (chapter != null && chapter.segments.size > 1) {
            val segmentWeights = chapter.segments.map { it.charCount.toDouble().coerceAtLeast(1.0) }
            val segmentTotal = segmentWeights.sum().coerceAtLeast(1.0)
            val segmentIndex = bookmark.segmentIndex.coerceIn(0, segmentWeights.lastIndex)
            val segmentBefore = segmentWeights.take(segmentIndex).sum()
            val fraction = bookmark.scrollFraction.toDouble().coerceIn(0.0, 1.0)
            ((segmentBefore + segmentWeights[segmentIndex] * fraction) / segmentTotal).coerceIn(0.0, 1.0)
        } else bookmark.scrollFraction.toDouble().coerceIn(0.0, 1.0)
        val totalProgression = ((weightBefore + weights[bookmark.chapterIndex] * chapterProgression) / totalWeight).coerceIn(0.0, 1.0)
        return estimatedBookPageFromProgress(totalProgression, s.bookProgress.estimatedTotalBookPages)
    }
}
