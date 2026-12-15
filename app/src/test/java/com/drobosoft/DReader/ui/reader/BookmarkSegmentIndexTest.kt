package com.drobosoft.DReader.ui.reader

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BookmarkSegmentIndexTest {
    @Test
    fun segmentIndexRoundTripsAndOldBookmarksDefaultToFirstSegment() {
        val legacyBookmark = Bookmark.fromJSON(
            JSONObject()
                .put("chapterIndex", 2)
                .put("chapterTitle", "Chapter")
                .put("scrollFraction", 0.5)
                .put("estimatedPage", 7),
        )
        assertEquals(0, legacyBookmark.segmentIndex)
        assertNull(legacyBookmark.paragraphIndex)

        val currentBookmark = legacyBookmark.copy(segmentIndex = 3, paragraphIndex = 42)
        val restoredBookmark = Bookmark.fromJSON(currentBookmark.toJSON())
        assertEquals(3, restoredBookmark.segmentIndex)
        assertEquals(42, restoredBookmark.paragraphIndex)
    }

    @Test
    fun invalidParagraphIndexIsIgnored() {
        val bookmark = Bookmark.fromJSON(
            JSONObject()
                .put("chapterIndex", 2)
                .put("chapterTitle", "Chapter")
                .put("scrollFraction", 0.5)
                .put("estimatedPage", 7)
                .put("paragraphIndex", -1),
        )

        assertNull(bookmark.paragraphIndex)
    }
}
