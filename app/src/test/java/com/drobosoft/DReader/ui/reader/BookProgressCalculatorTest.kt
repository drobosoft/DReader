package com.drobosoft.DReader.ui.reader

import com.drobosoft.DReader.data.UserSettings
import com.drobosoft.DReader.reader.epub.ChapterPageInfo
import com.drobosoft.DReader.reader.epub.EpubBook
import com.drobosoft.DReader.reader.epub.EpubChapter
import com.drobosoft.DReader.reader.epub.EpubChapterSegment
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class BookProgressCalculatorTest {
    private fun book(): EpubBook {
        val firstSegment = EpubChapterSegment(0, 0, "1.xhtml", "application/xhtml+xml", false, charCount = 100)
        val secondSegment = EpubChapterSegment(0, 1, "2.xhtml", "application/xhtml+xml", false, charCount = 100)
        return EpubBook(
            title = "Test",
            extractedRoot = File("."),
            chapters = listOf(
                EpubChapter("One", File("1.xhtml"), "1.xhtml", 100, chapterIndex = 0, segments = listOf(firstSegment)),
                EpubChapter("Two", File("2.xhtml"), "2.xhtml", 100, chapterIndex = 1, segments = listOf(secondSegment)),
            ),
        )
    }

    private fun bookWithChapterSizes(vararg sizes: Int): EpubBook {
        val chapters = sizes.mapIndexed { index, size ->
            val segment = EpubChapterSegment(
                index,
                0,
                "$index.xhtml",
                "application/xhtml+xml",
                false,
                charCount = size,
            )
            EpubChapter(
                "Chapter ${index + 1}",
                File("$index.xhtml"),
                "$index.xhtml",
                size,
                chapterIndex = index,
                segments = listOf(segment),
            )
        }
        return EpubBook(
            title = "Calibration test",
            extractedRoot = File("."),
            chapters = chapters,
        )
    }

    @Test
    fun progressFractionUsesPageRange() {
        assertEquals(0.5f, BookProgressCalculator.progressToFraction(ChapterPageInfo(2, 3)))
        assertEquals(0f, BookProgressCalculator.progressToFraction(ChapterPageInfo(1, 1)))
    }

    @Test
    fun charsPerPageEstimateUsesTypographySettings() {
        val defaultEstimate = BookProgressCalculator.estimateCharsPerPageFromSettings(UserSettings())

        assertEquals(1500.0, defaultEstimate, 0.01)
        assertTrue(
            BookProgressCalculator.estimateCharsPerPageFromSettings(UserSettings(fontSize = 30)) <
                defaultEstimate,
        )
        assertTrue(
            BookProgressCalculator.estimateCharsPerPageFromSettings(UserSettings(fontSize = 14)) >
                defaultEstimate,
        )
        assertTrue(
            BookProgressCalculator.estimateCharsPerPageFromSettings(UserSettings(lineSpacing = 2f)) <
                defaultEstimate,
        )
    }

    @Test
    fun typographyEstimateKeepsBookPageCountStableAcrossChapters() {
        val book = bookWithChapterSizes(2500, 3000)
        val estimate = BookProgressCalculator.estimateCharsPerPageFromSettings(UserSettings())
        val firstChapter = BookProgressCalculator.calculateBookProgress(
            book,
            chapterIndex = 0,
            segmentIndex = 0,
            info = ChapterPageInfo(1, 3),
            estimatedCharsPerPage = estimate,
            measuredChapterPages = emptyMap(),
        )
        val secondChapter = BookProgressCalculator.calculateBookProgress(
            book,
            chapterIndex = 1,
            segmentIndex = 0,
            info = ChapterPageInfo(1, 4),
            estimatedCharsPerPage = estimate,
            measuredChapterPages = emptyMap(),
        )
        val largerFontEstimate = BookProgressCalculator.estimateCharsPerPageFromSettings(
            UserSettings(fontSize = 30),
        )
        val largerFontProgress = BookProgressCalculator.calculateBookProgress(
            book,
            chapterIndex = 1,
            segmentIndex = 0,
            info = ChapterPageInfo(1, 4),
            estimatedCharsPerPage = largerFontEstimate,
            measuredChapterPages = emptyMap(),
        )

        assertEquals(firstChapter.estimatedTotalBookPages, secondChapter.estimatedTotalBookPages)
        assertTrue(largerFontProgress.estimatedTotalBookPages > firstChapter.estimatedTotalBookPages)
    }

    @Test
    fun charsPerPageEstimateClampsInvalidTypographyInputs() {
        assertEquals(
            5000.0,
            BookProgressCalculator.estimateCharsPerPageFromSettings(
                UserSettings(fontSize = 1, lineSpacing = 0.1f),
            ),
            0.0,
        )
        assertEquals(
            300.0,
            BookProgressCalculator.estimateCharsPerPageFromSettings(
                UserSettings(
                    fontSize = 100,
                    lineSpacing = 5f,
                    leftMargin = 100,
                    rightMargin = 100,
                    topMargin = 100,
                    bottomMargin = 100,
                ),
            ),
            0.0,
        )
    }

    @Test
    fun resolveSeekTargetStaysInsideBook() {
        val target = BookProgressCalculator.resolveSeekTarget(book(), 0.75f)
        assertTrue(target.chapterIndex in 0..1)
        assertTrue(target.scrollFraction in 0f..1f)
    }

    @Test
    fun bookmarkPageEstimationReturnsValidPage() {
        val state = ReaderState.Success(
            book = book(),
            currentChapterIndex = 0,
            currentChapter = com.drobosoft.DReader.reader.epub.RenderedChapter("One", "", ""),
            initialScrollFraction = 0f,
        )
        val bookmark = Bookmark(0, "One", 0f, 1)
        assertEquals(1, BookProgressCalculator.getEstimatedPageForBookmark(state, bookmark))
    }

    @Test
    fun measuredPagesCalibrateScreensAndKeepPageTurnsIncremental() {
        val book = bookWithChapterSizes(2500, 3000)
        val measuredPages = mapOf(0 to 3)

        assertEquals(
            1000.0,
            BookProgressCalculator.computeCalibratedCharsPerPage(book, measuredPages)
                ?: error("Expected calibration from the measured chapter"),
            0.0,
        )

        val pageOne = BookProgressCalculator.calculateBookProgress(
            book,
            chapterIndex = 0,
            segmentIndex = 0,
            info = ChapterPageInfo(1, 3),
            measuredChapterPages = measuredPages,
        )
        val pageTwo = BookProgressCalculator.calculateBookProgress(
            book,
            chapterIndex = 0,
            segmentIndex = 0,
            info = ChapterPageInfo(2, 3),
            measuredChapterPages = measuredPages,
        )
        val nextChapterPageOne = BookProgressCalculator.calculateBookProgress(
            book,
            chapterIndex = 1,
            segmentIndex = 0,
            info = ChapterPageInfo(1, 4),
            measuredChapterPages = measuredPages,
        )
        val nextChapterPageTwo = BookProgressCalculator.calculateBookProgress(
            book,
            chapterIndex = 1,
            segmentIndex = 0,
            info = ChapterPageInfo(2, 4),
            measuredChapterPages = measuredPages,
        )

        assertEquals(7, pageOne.estimatedTotalBookPages)
        assertEquals(1, pageOne.estimatedCurrentBookPage)
        assertEquals(pageOne.estimatedCurrentBookPage + 1, pageTwo.estimatedCurrentBookPage)
        assertEquals(4, nextChapterPageOne.estimatedCurrentBookPage)
        assertEquals(
            nextChapterPageOne.estimatedCurrentBookPage + 1,
            nextChapterPageTwo.estimatedCurrentBookPage,
        )
    }

    @Test
    fun calibrationExcludesMultiSegmentChapters() {
        val multiSegmentChapter = EpubChapter(
            "Segmented",
            File("segmented.xhtml"),
            "segmented.xhtml",
            10_000,
            chapterIndex = 0,
            segments = listOf(
                EpubChapterSegment(0, 0, "a.xhtml", "application/xhtml+xml", false, charCount = 5000),
                EpubChapterSegment(0, 1, "b.xhtml", "application/xhtml+xml", false, charCount = 5000),
            ),
        )
        val measurableChapter = bookWithChapterSizes(2500).chapters.single().copy(chapterIndex = 1)
        val book = EpubBook(
            title = "Segment calibration test",
            extractedRoot = File("."),
            chapters = listOf(multiSegmentChapter, measurableChapter),
        )

        assertEquals(
            1000.0,
            BookProgressCalculator.computeCalibratedCharsPerPage(book, mapOf(0 to 10, 1 to 3))
                ?: error("Expected single-segment chapter to provide calibration"),
            0.0,
        )
        assertTrue(
            BookProgressCalculator.computeCalibratedCharsPerPage(book, mapOf(0 to 10)) == null,
        )
    }
}
