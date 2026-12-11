package com.drobosoft.DReader.data

import android.content.ContentResolver
import android.database.CharArrayBuffer
import android.database.ContentObserver
import android.database.Cursor
import android.database.DataSetObserver
import android.net.Uri
import android.os.Bundle
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class OnyxMetadataSyncTest {

    private class FakeCursor(
        private val rows: List<Array<Any?>>,
        private val columns: Array<String>
    ) : Cursor {
        private var position = -1

        override fun getColumnCount(): Int = columns.size
        override fun getColumnName(columnIndex: Int): String = columns[columnIndex]
        override fun getColumnNames(): Array<String> = columns
        override fun getColumnIndex(columnName: String?): Int = columns.indexOf(columnName)
        override fun getColumnIndexOrThrow(columnName: String?): Int {
            val idx = getColumnIndex(columnName)
            if (idx == -1) throw IllegalArgumentException()
            return idx
        }
        override fun getCount(): Int = rows.size
        override fun getPosition(): Int = position
        override fun move(offset: Int): Boolean {
            position += offset
            return position in rows.indices
        }
        override fun moveToPosition(p: Int): Boolean {
            position = p
            return position in rows.indices
        }
        override fun moveToFirst(): Boolean = moveToPosition(0)
        override fun moveToLast(): Boolean = moveToPosition(rows.lastIndex)
        override fun moveToNext(): Boolean = moveToPosition(position + 1)
        override fun moveToPrevious(): Boolean = moveToPosition(position - 1)
        override fun isFirst(): Boolean = position == 0
        override fun isLast(): Boolean = position == rows.lastIndex
        override fun isBeforeFirst(): Boolean = position < 0
        override fun isAfterLast(): Boolean = position >= rows.size
        override fun getString(columnIndex: Int): String = rows[position][columnIndex]?.toString() ?: ""
        override fun getLong(columnIndex: Int): Long = (rows[position][columnIndex] as? Number)?.toLong() ?: 0L
        override fun getInt(columnIndex: Int): Int = (rows[position][columnIndex] as? Number)?.toInt() ?: 0
        override fun getShort(columnIndex: Int): Short = 0
        override fun getFloat(columnIndex: Int): Float = 0f
        override fun getDouble(columnIndex: Int): Double = 0.0
        override fun isNull(columnIndex: Int): Boolean = rows[position][columnIndex] == null
        override fun close() {}
        override fun isClosed(): Boolean = false
        override fun deactivate() {}
        override fun requery(): Boolean = true
        override fun registerContentObserver(observer: ContentObserver?) {}
        override fun unregisterContentObserver(observer: ContentObserver?) {}
        override fun registerDataSetObserver(observer: DataSetObserver?) {}
        override fun unregisterDataSetObserver(observer: DataSetObserver?) {}
        override fun setNotificationUri(cr: ContentResolver?, uri: Uri?) {}
        override fun getNotificationUri(): Uri? = null
        override fun getWantsAllOnMoveCalls(): Boolean = false
        override fun setExtras(extras: Bundle?) {}
        override fun getExtras(): Bundle = Bundle()
        override fun respond(extras: Bundle?): Bundle = Bundle()
        override fun getType(columnIndex: Int): Int = 0
        override fun getBlob(columnIndex: Int): ByteArray = ByteArray(0)
        override fun copyStringToBuffer(columnIndex: Int, buffer: CharArrayBuffer?) {}
    }

    private class FakeOperations : ContentProviderOperations {
        var queryCalled = 0
        var insertCalled = 0
        var updateCalled = 0
        var lastValues: Map<String, Any?>? = null
        var lastMetadataValues: Map<String, Any?>? = null
        var lastStatValues: Map<String, Any?>? = null
        var throwExceptionOnQuery = false
        var returnExistingRecord = false

        override fun query(
            uriString: String,
            projection: Array<out String>?,
            selection: String?,
            selectionArgs: Array<out String>?,
            sortOrder: String?
        ): Cursor? {
            queryCalled++
            if (throwExceptionOnQuery) throw SecurityException("Denied")
            if (returnExistingRecord) {
                return FakeCursor(
                    listOf(arrayOf<Any?>(1L, "uuid-123", "md5-456", "/books/test.epub", "10/100", 1)),
                    arrayOf("_id", "uuid", "hashTag", "nativeAbsolutePath", "progress", "readingStatus")
                )
            }
            return FakeCursor(emptyList(), arrayOf("_id", "uuid", "hashTag", "nativeAbsolutePath", "progress", "readingStatus"))
        }

        override fun insert(uriString: String, values: Map<String, Any?>): String? {
            insertCalled++
            lastValues = values
            if (uriString.contains("statistics", true)) {
                lastStatValues = values
            } else {
                lastMetadataValues = values
            }
            return "$uriString/1"
        }

        override fun update(
            uriString: String,
            values: Map<String, Any?>,
            selection: String?,
            selectionArgs: Array<out String>?
        ): Int {
            updateCalled++
            lastValues = values
            if (uriString.contains("statistics", true)) {
                lastStatValues = values
            } else {
                lastMetadataValues = values
            }
            return if (returnExistingRecord) 1 else 0
        }
    }

    @Test
    fun testSyncOnlyProgressAndTotalPagesWhenPositionIsNull() = runBlocking {
        val ops = FakeOperations().apply { returnExistingRecord = false }
        val sync = OnyxMetadataSync(null, ops)
        sync.sync("/books/test.epub", 15, 100, position = null)

        assertEquals(2, ops.insertCalled) // Metadata insert + Statistics insert
        assertEquals("15/100", ops.lastMetadataValues?.get("progress"))
    }

    @Test
    fun testSyncWithValidOnyxPagePosition() = runBlocking {
        val ops = FakeOperations().apply { returnExistingRecord = false }
        val sync = OnyxMetadataSync(null, ops)
        val pos = OnyxPagePosition(chapterIndex = 3, nodePosition = 42)
        sync.sync("/books/test.epub", 15, 100, position = pos)

        assertEquals(2, ops.insertCalled) // Metadata insert + Statistics insert
        assertEquals("15/100", ops.lastMetadataValues?.get("progress"))
    }

    @Test
    fun testSyncHandlesProviderExceptionSafely() = runBlocking {
        val ops = FakeOperations().apply { throwExceptionOnQuery = true }
        val sync = OnyxMetadataSync(null, ops)
        sync.sync("/books/test.epub", 10, 100)
    }

    @Test
    fun testInvalidChapterIndexIgnored() = runBlocking {
        val ops = FakeOperations()
        val sync = OnyxMetadataSync(null, ops)
        val invalidPos = OnyxPagePosition(chapterIndex = -1)
        sync.sync("/books/test.epub", 10, 100, position = invalidPos)

        assertEquals(0, ops.insertCalled)
        assertEquals(0, ops.updateCalled)
    }

    @Test
    fun testIdempotentRepeatedSync() = runBlocking {
        val ops = FakeOperations().apply { returnExistingRecord = true }
        val sync = OnyxMetadataSync(null, ops)
        sync.sync("/books/test.epub", 12, 100)
        sync.sync("/books/test.epub", 12, 100)
        sync.sync("/books/test.epub", 12, 100)

        assertEquals(3, ops.updateCalled)
    }

    @Test
    fun testPageChangeWithinSameChapter() = runBlocking {
        val ops = FakeOperations().apply { returnExistingRecord = true }
        val sync = OnyxMetadataSync(null, ops)
        sync.sync("/books/test.epub", 10, 100)
        assertEquals("10/100", ops.lastMetadataValues?.get("progress"))

        sync.sync("/books/test.epub", 11, 100)
        assertEquals("11/100", ops.lastMetadataValues?.get("progress"))
    }

    @Test
    fun testChapterTransition() = runBlocking {
        val ops = FakeOperations().apply { returnExistingRecord = true }
        val sync = OnyxMetadataSync(null, ops)
        val pos1 = OnyxPagePosition(chapterIndex = 0, chapterId = "ch1")
        sync.sync("/books/test.epub", 10, 100, position = pos1)

        val pos2 = OnyxPagePosition(chapterIndex = 1, chapterId = "ch2")
        sync.sync("/books/test.epub", 1, 150, position = pos2)

        assertEquals("1/150", ops.lastMetadataValues?.get("progress"))
    }
}
