package com.drobosoft.DReader.ui.reader

import com.drobosoft.DReader.reader.epub.ChapterPageInfo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TranslationBridgeContractTest {
    @Test
    fun retryButtonForFailedParagraphRetriesEveryTrackedFailure() {
        val failedIds = setOf("p-1", "p-2", "p-3")

        assertEquals(failedIds, failedTranslationIdsForRetry("p-2", failedIds).toSet())
        assertEquals(listOf("untracked"), failedTranslationIdsForRetry("untracked", failedIds))
    }

    @Test
    fun parsesAuthoritativeObjectPayloadWithSeparateStableAndDomIds() {
        val scan = TranslationBridgeContract.parseVisibleParagraphs(
            """{"page":"chapter.xhtml","paragraphs":[{"stableId":"chapter.xhtml::p-1","domId":"p-1","text":"Clean source text","status":""}]}"""
        )!!

        assertEquals("chapter.xhtml", scan.page)
        assertEquals("chapter.xhtml::p-1", scan.paragraphs.single().stableId)
        assertEquals("p-1", scan.paragraphs.single().domId)
        assertEquals("Clean source text", scan.paragraphs.single().text)
    }

    @Test
    fun rejectsLegacyArrayAndInvalidContractPayloads() {
        assertNull(TranslationBridgeContract.parseVisibleParagraphs("[]"))
        assertNull(TranslationBridgeContract.parseVisibleParagraphs("{\"page\":\"chapter.xhtml\"}"))
    }

    @Test
    fun validEmptyScopeIsStillAValidScan() {
        val scan = TranslationBridgeContract.parseVisibleParagraphs("{\"page\":\"chapter.xhtml\",\"paragraphs\":[]}")
        assertTrue(scan != null)
        assertTrue(scan!!.paragraphs.isEmpty())
    }

    @Test
    fun quotedJavascriptArgumentRetainsOnlyDomIdForInjection() {
        val stableId = "chapter.xhtml::p-1"
        val domId = "p-1"
        assertFalse(TranslationBridgeContract.javascriptString(domId).contains(stableId))
        assertEquals("\"p-1\"", TranslationBridgeContract.javascriptString(domId))
    }

    @Test
    fun clickedDomIdRoundTripsUnchangedToInjectionArgument() {
        val clicked = TranslationBridgeContract.parseClickedParagraph(
            "{\"domId\":\"dreader-p-7\",\"text\":\"paragraph\"}"
        )!!
        val injectionArgument = TranslationBridgeContract.javascriptString(clicked.domId)
        assertEquals("dreader-p-7", clicked.domId)
        assertEquals("\"dreader-p-7\"", injectionArgument)
    }

    @Test
    fun epubAnchorIsPassedAsOneQuotedJavascriptArgument() {
        val anchor = "chapter');document.body.innerHTML='changed';//"
        val script = TranslationBridgeContract.scrollToAnchorScript(anchor)

        assertTrue(script.contains("})(${TranslationBridgeContract.javascriptString(anchor)})"))
        assertFalse(script.contains("getElementById('$anchor')"))
    }

    @Test
    fun chapterTitleAndParagraphIdAreQuotedAsJavascriptStrings() {
        val title = "Chapter 'one'\nnext\u2028line"
        val domId = "paragraph');alert(1);//"

        assertEquals(
            "document.documentElement.setAttribute('data-chapter-id', ${TranslationBridgeContract.javascriptString(title)});",
            TranslationBridgeContract.setChapterIdentityScript(title)
        )
        assertTrue(TranslationBridgeContract.resetParagraphStatusScript(domId).contains(
            "resetStatus(${TranslationBridgeContract.javascriptString(domId)})"
        ))
        assertEquals("\"Chapter 'one'\\nnext\\u2028line\"", TranslationBridgeContract.javascriptString(title))
    }

    @Test
    fun parsesResolvedImageUrlFromJavascriptHitTest() {
        assertEquals(
            "file:///books/images/cover.jpg",
            TranslationBridgeContract.parseImageAtPointResult("\"{\\\"url\\\":\\\"file:///books/images/cover.jpg\\\"}\"")
        )
        assertNull(TranslationBridgeContract.parseImageAtPointResult("null"))
    }

    @Test
    fun parsesReadingAnchorAndPageOffset() {
        assertEquals(
            ReadingAnchor(paragraphIndex = 42, pageOffset = 2),
            TranslationBridgeContract.parseReadingAnchor(
                "\"{\\\"paragraphIndex\\\":42,\\\"pageOffset\\\":2}\""
            )
        )
        assertNull(TranslationBridgeContract.parseReadingAnchor("null"))
        assertNull(
            TranslationBridgeContract.parseReadingAnchor(
                """{"paragraphIndex":-1,"pageOffset":0}"""
            )
        )
    }

    @Test
    fun parsesReadingAnchorWithStableParagraphProgress() {
        assertEquals(
            ReadingAnchor(paragraphIndex = 42, pageOffset = 2, paragraphProgress = 0.6f),
            TranslationBridgeContract.parseReadingAnchor(
                "\"{\\\"paragraphIndex\\\":42,\\\"pageOffset\\\":2,\\\"paragraphProgress\\\":0.6}\""
            )
        )
    }

    @Test
    fun parsesAtomicReaderSnapshotAndRejectsInvalidPageInfo() {
        val snapshot = TranslationBridgeContract.parseReaderSnapshot(
            "\"{\\\"pageInfo\\\":{\\\"currentPage\\\":3,\\\"totalPages\\\":8},\\\"readingAnchor\\\":{\\\"paragraphIndex\\\":42,\\\"pageOffset\\\":2,\\\"paragraphProgress\\\":0.6}}\""
        )!!

        assertEquals(ChapterPageInfo(currentPage = 3, totalPages = 8), snapshot.pageInfo)
        assertEquals(ReadingAnchor(42, 2, 0.6f), snapshot.readingAnchor)
        assertNull(
            TranslationBridgeContract.parseReaderSnapshot(
                """{"pageInfo":{"currentPage":9,"totalPages":8},"readingAnchor":null}"""
            )
        )
    }

    @Test
    fun appearanceUpdateReappliesPaginationAndRestoresReadingPosition() {
        val css = "body { font-size: 20px; }\n"
        val script = TranslationBridgeContract.updateReaderAppearanceScript(
            css = css,
            snapshot = ReaderSnapshot(
                pageInfo = ChapterPageInfo(currentPage = 3, totalPages = 8),
                readingAnchor = ReadingAnchor(paragraphIndex = 42, pageOffset = 2, paragraphProgress = 0.6f),
            ),
            keepTranslationTogether = false,
        )

        assertTrue(script.contains(TranslationBridgeContract.javascriptString(css)))
        assertTrue(script.contains("dreaderInitPagination()"))
        assertTrue(script.contains("restoreReadingAnchor"))
        assertTrue(script.contains("setKeepTranslationTogether(keepTogether, false)"))
        assertTrue(script.contains("fallbackFraction"))
    }

    @Test
    fun rawCoordinateContractUsesWebViewLocalValuesAndNoDiagnostics() {
        val script = TranslationBridgeContract.getParagraphAtPointScript(12f, 34f)
        assertTrue(script.contains("getParagraphAtPoint"))
        assertFalse(script.contains("TAP CARET"))
        assertFalse(script.contains("density"))
        assertFalse(script.contains("WebView.scale"))
    }

    @Test
    fun targetInjectionContractUsesSameDocumentTargetAndOneBlock() {
        val script = TranslationBridgeContract.targetTranslationInjectionScript("p-1", "epoch-1", "translated")
        assertFalse(script.contains("__dreaderDocumentEpoch!==ep"))
        assertTrue(script.contains("injectTranslation"))
    }

}
