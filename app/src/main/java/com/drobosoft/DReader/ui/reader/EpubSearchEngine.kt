package com.drobosoft.DReader.ui.reader

import android.util.Log
import com.drobosoft.DReader.reader.epub.EpubBook
import com.drobosoft.DReader.reader.epub.EpubEngine
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

internal class EpubSearchEngine(private val scope: CoroutineScope) {
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow<List<BookSearchResult>>(emptyList())
    val searchResults: StateFlow<List<BookSearchResult>> = _searchResults.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    @Volatile private var searchGeneration = 0L
    private var searchJob: Job? = null

    fun clear() {
        cancel()
        _searchQuery.value = ""
        _searchResults.value = emptyList()
    }

    fun cancel() {
        searchGeneration++
        searchJob?.cancel()
        searchJob = null
        _isSearching.value = false
    }

    fun onQueryChanged(query: String, book: EpubBook?, estimatedTotalPages: Int) {
        _searchQuery.value = query
        searchGeneration++
        val generation = searchGeneration
        searchJob?.cancel()
        if (query.length < 2 || book == null) {
            _searchResults.value = emptyList()
            _isSearching.value = false
            return
        }
        searchJob = scope.launch(Dispatchers.Default) {
            try {
                delay(250)
                ensureActive()
                _isSearching.value = true
                val results = mutableListOf<BookSearchResult>()
                val totalWeight = book.chapters.sumOf { it.charCount.toDouble().coerceAtLeast(1.0) }.coerceAtLeast(1.0)
                var cumulativeWeight = 0.0
                for ((index, chapter) in book.chapters.withIndex()) {
                    ensureActive()
                    val segmentTexts = try {
                        EpubEngine.readChapterSegmentTexts(book, index)
                    } catch (e: CancellationException) {
                        throw e
                    } catch (_: Exception) {
                        emptyList()
                    }
                    val segmentWeights = segmentTexts.indices.map { segmentIndex ->
                        chapter.segments.getOrNull(segmentIndex)?.charCount?.toDouble()?.coerceAtLeast(1.0)
                            ?: chapter.charCount.toDouble().coerceAtLeast(1.0)
                    }
                    val chapterWeight = chapter.charCount.toDouble().coerceAtLeast(1.0)
                    val segmentTotal = segmentWeights.sum().coerceAtLeast(1.0)
                    var weightBeforeSegment = 0.0
                    for ((segmentIndex, plainText) in segmentTexts.withIndex()) {
                        var startIndex = 0
                        while (true) {
                            ensureActive()
                            val foundIndex = plainText.indexOf(query, startIndex, ignoreCase = true)
                            if (foundIndex == -1) break
                            val contextStart = (foundIndex - 40).coerceAtLeast(0)
                            val contextEnd = (foundIndex + query.length + 40).coerceAtMost(plainText.length)
                            val segmentFraction = (foundIndex.toDouble() / plainText.length.toDouble()).coerceIn(0.0, 1.0)
                            val chapterFraction = ((weightBeforeSegment + segmentWeights[segmentIndex] * segmentFraction) / segmentTotal)
                                .coerceIn(0.0, 1.0)
                            val globalProgression = (cumulativeWeight + chapterWeight * chapterFraction) / totalWeight
                            results.add(
                                BookSearchResult(
                                    chapterIndex = index,
                                    segmentIndex = segmentIndex,
                                    chapterTitle = chapter.title,
                                    context = plainText.substring(contextStart, contextEnd),
                                    queryMatch = plainText.substring(foundIndex, foundIndex + query.length),
                                    scrollFraction = segmentFraction.toFloat(),
                                    estimatedPage = BookProgressCalculator.estimatedBookPageFromProgress(globalProgression, estimatedTotalPages),
                                )
                            )
                            startIndex = foundIndex + 1
                            if (results.size >= 100) break
                        }
                        weightBeforeSegment += segmentWeights[segmentIndex]
                        if (results.size >= 100) break
                    }
                    cumulativeWeight += chapterWeight
                    if (results.size >= 100) break
                }
                if (generation == searchGeneration) _searchResults.value = results
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (generation == searchGeneration) Log.e("ReaderSearch", "Search failed", e)
            } finally {
                if (generation == searchGeneration) _isSearching.value = false
            }
        }
    }
}
