package com.drobosoft.DReader.ui.reader

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

internal data class ReadingHistoryEntry(
    val chapterIndex: Int,
    val scrollFraction: Float,
    val paragraphIndex: Int? = null,
    val paragraphPageOffset: Int = 0,
    val paragraphProgress: Float? = null,
    val pdfPage: Int? = null,
    val segmentIndex: Int = 0,
)

internal class ReadingHistoryTracker(private val maxSize: Int = 50) {
    private val history = ArrayDeque<ReadingHistoryEntry>()
    private val _canGoBack = MutableStateFlow(false)
    val canGoBack: StateFlow<Boolean> = _canGoBack.asStateFlow()

    fun push(entry: ReadingHistoryEntry) {
        if (history.lastOrNull() == entry) return
        if (history.size == maxSize) history.removeFirst()
        history.addLast(entry)
        _canGoBack.value = true
    }

    fun pop(): ReadingHistoryEntry? {
        val entry = history.removeLastOrNull() ?: return null
        _canGoBack.value = history.isNotEmpty()
        return entry
    }

    fun clear() {
        history.clear()
        _canGoBack.value = false
    }
}
