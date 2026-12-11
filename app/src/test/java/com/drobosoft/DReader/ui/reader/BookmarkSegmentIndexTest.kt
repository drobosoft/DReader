package com.drobosoft.DReader.ui.reader

import org.json.JSONObject
import org.junit.Assert.assertEquals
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

        val currentBookmark = legacyBookmark.copy(segmentIndex = 3)
        assertEquals(3, Bookmark.fromJSON(currentBookmark.toJSON()).segmentIndex)
    }
}
