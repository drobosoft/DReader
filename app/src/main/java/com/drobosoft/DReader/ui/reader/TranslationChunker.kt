package com.drobosoft.DReader.ui.reader

import kotlin.math.abs
import kotlin.math.max

data class TranslationChunk(
    val original: String,
    val translation: String,
    val isFirst: Boolean
)

data class ChunkingResult(
    val chunks: List<TranslationChunk>,
    val usedFallback: Boolean
)

object TranslationChunker {

    const val LONG_PARAGRAPH_WORD_THRESHOLD = 100
    const val TARGET_CHUNK_WORDS = 45
    const val MIN_CONFIDENCE_THRESHOLD = 0.70

    private val ABBREVIATIONS = setOf(
        "mr", "mrs", "ms", "dr", "prof", "sr", "jr", "st", "vs", "e.g", "i.e", "etc",
        "vol", "p", "pp", "no", "jan", "feb", "mar", "apr", "jun", "jul", "aug", "sep",
        "oct", "nov", "dec", "cz", "ing", "mgr", "mudr", "judr", "phdr", "doc",
        "např", "tzv", "atd", "apod", "pod", "s.r.o", "a.s"
    )

    fun chunk(
        original: String,
        translation: String,
        targetWords: Int = TARGET_CHUNK_WORDS,
        longParagraphThreshold: Int = LONG_PARAGRAPH_WORD_THRESHOLD
    ): ChunkingResult {
        val origClean = original.trim()
        val transClean = translation.trim()

        if (origClean.isBlank() || transClean.isBlank()) {
            return fallbackResult(origClean, transClean)
        }

        val wordCount = countWords(origClean)
        if (wordCount <= longParagraphThreshold) {
            return singleChunkResult(origClean, transClean)
        }

        val origSentences = splitIntoSentences(origClean)
        val transSentences = splitIntoSentences(transClean)

        if (origSentences.size <= 1 || transSentences.isEmpty()) {
            return singleChunkResult(origClean, transClean)
        }

        val origGroups = groupOriginalSentences(origSentences, targetWords)
        if (origGroups.size <= 1) {
            return singleChunkResult(origClean, transClean)
        }

        val alignment = alignSentences(origGroups, transSentences)
        if (alignment == null || alignment.confidence < MIN_CONFIDENCE_THRESHOLD) {
            return fallbackResult(origClean, transClean)
        }

        val chunks = origGroups.indices.map { i ->
            TranslationChunk(
                original = origGroups[i].joinToString(" "),
                translation = alignment.translationGroups[i],
                isFirst = (i == 0)
            )
        }

        return ChunkingResult(chunks = chunks, usedFallback = false)
    }

    private fun singleChunkResult(original: String, translation: String): ChunkingResult {
        return ChunkingResult(
            chunks = listOf(TranslationChunk(original = original, translation = translation, isFirst = true)),
            usedFallback = false
        )
    }

    private fun fallbackResult(original: String, translation: String): ChunkingResult {
        return ChunkingResult(
            chunks = listOf(TranslationChunk(original = original, translation = translation, isFirst = true)),
            usedFallback = true
        )
    }

    fun countWords(text: String): Int {
        if (text.isBlank()) return 0
        return text.trim().split(Regex("\\s+")).filter { it.isNotBlank() }.size
    }

    fun splitIntoSentences(text: String): List<String> {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return emptyList()

        val sentences = mutableListOf<String>()
        val sb = StringBuilder()
        var i = 0
        val len = trimmed.length

        while (i < len) {
            val c = trimmed[i]
            sb.append(c)

            if (c == '.' || c == '!' || c == '?' || c == '…') {
                // Check if this is part of multi-char punctuation like "?!", "!!", "..."
                while (i + 1 < len && (trimmed[i + 1] == '.' || trimmed[i + 1] == '!' || trimmed[i + 1] == '?' || trimmed[i + 1] == '…')) {
                    i++
                    sb.append(trimmed[i])
                }

                // Consume trailing quotes or parens immediately following sentence punctuation
                while (i + 1 < len && isTrailingPunctuationOrQuote(trimmed[i + 1])) {
                    i++
                    sb.append(trimmed[i])
                }

                // Check for abbreviation or decimal point
                val currentStr = sb.toString().trim()
                if (isSentenceEnd(trimmed, i, currentStr)) {
                    sentences.add(currentStr)
                    sb.clear()
                    // Skip whitespace after sentence boundary
                    while (i + 1 < len && trimmed[i + 1].isWhitespace()) {
                        i++
                    }
                }
            }
            i++
        }

        if (sb.isNotBlank()) {
            sentences.add(sb.toString().trim())
        }

        return sentences.filter { it.isNotBlank() }
    }

    private fun isTrailingPunctuationOrQuote(ch: Char): Boolean {
        return ch == '"' || ch == '\'' || ch == '”' || ch == '“' || ch == '‘' || ch == '’' ||
               ch == '»' || ch == '«' || ch == '›' || ch == '‹' || ch == ')' || ch == ']' || ch == '}' ||
               ch == ',' || ch == ';' || ch == ':'
    }

    private fun isSentenceEnd(fullText: String, currentIndex: Int, currentSbStr: String): Boolean {
        if (currentIndex >= fullText.length - 1) return true

        val nextChar = fullText[currentIndex + 1]
        if (!nextChar.isWhitespace() && nextChar != '\n') {
            // Decimals or attached chars, e.g. "3.50"
            if (fullText[currentIndex] == '.' && currentIndex > 0 && fullText[currentIndex - 1].isDigit() && nextChar.isDigit()) {
                return false
            }
        }

        // Check last word before punctuation
        val lastWord = getLastWordToken(currentSbStr)
        val cleanLastWord = lastWord.lowercase().removeSuffix(".")

        if (ABBREVIATIONS.contains(cleanLastWord)) {
            return false
        }

        // Single letter initials, e.g. "A." or "J. K. Rowling"
        if (cleanLastWord.length == 1 && cleanLastWord[0].isLetter() && fullText[currentIndex] == '.') {
            return false
        }

        return true
    }

    private fun getLastWordToken(text: String): String {
        val tokens = text.trim().split(Regex("\\s+"))
        return tokens.lastOrNull()?.trim('"', '\'', '(', ')', '»', '“', '”') ?: ""
    }

    private fun groupOriginalSentences(sentences: List<String>, targetWords: Int): List<List<String>> {
        val groups = mutableListOf<MutableList<String>>()
        var currentGroup = mutableListOf<String>()
        var currentWords = 0

        for (sentence in sentences) {
            val sWords = countWords(sentence)

            if (currentGroup.isEmpty()) {
                currentGroup.add(sentence)
                currentWords += sWords
            } else {
                val wordsIfAdded = currentWords + sWords
                val currentDiff = abs(currentWords - targetWords)
                val addedDiff = abs(wordsIfAdded - targetWords)

                if (currentWords >= 25 && addedDiff > currentDiff) {
                    groups.add(currentGroup)
                    currentGroup = mutableListOf(sentence)
                    currentWords = sWords
                } else {
                    currentGroup.add(sentence)
                    currentWords += sWords
                }
            }
        }

        if (currentGroup.isNotEmpty()) {
            groups.add(currentGroup)
        }

        return groups
    }

    private data class AlignmentCandidate(
        val translationGroups: List<String>,
        val confidence: Double
    )

    private fun alignSentences(
        origGroups: List<List<String>>,
        transSentences: List<String>
    ): AlignmentCandidate? {
        val K = origGroups.size
        val M = transSentences.size

        if (K == 0 || M == 0) return null

        val origGroupTexts = origGroups.map { it.joinToString(" ") }
        val origGroupWords = origGroupTexts.map { countWords(it) }
        val totalOrigWords = origGroupWords.sum().coerceAtLeast(1)

        val transWords = transSentences.map { countWords(it) }
        val transWordPrefixSums = IntArray(transWords.size + 1)
        transWords.forEachIndexed { index, wordCount ->
            transWordPrefixSums[index + 1] = transWordPrefixSums[index] + wordCount
        }
        val totalTransWords = transWords.sum().coerceAtLeast(1)

        val globalRatio = totalTransWords.toDouble() / totalOrigWords.toDouble()

        // DP state: dp[k][j] = best cost for partitioning first j trans sentences into first k orig groups
        // parent[k][j] = boundary index p in transSentences
        val dp = Array(K + 1) { DoubleArray(M + 1) { Double.MAX_VALUE } }
        val parent = Array(K + 1) { IntArray(M + 1) { -1 } }

        dp[0][0] = 0.0

        for (k in 1..K) {
            val origW = origGroupWords[k - 1]
            val expectedTransW = origW * globalRatio

            for (j in k..M) {
                for (p in (k - 1) until j) {
                    if (dp[k - 1][p] == Double.MAX_VALUE) continue

                    val chunkTransWords = transWordPrefixSums[j] - transWordPrefixSums[p]
                    val dev = abs(chunkTransWords - expectedTransW) / max(expectedTransW, 1.0)
                    val cost = dp[k - 1][p] + dev

                    if (cost < dp[k][j]) {
                        dp[k][j] = cost
                        parent[k][j] = p
                    }
                }
            }
        }

        if (dp[K][M] == Double.MAX_VALUE) return null

        // Reconstruct partition
        val transGroupIndices = IntArray(K + 1)
        transGroupIndices[K] = M
        var curr = M
        for (k in K downTo 1) {
            val p = parent[k][curr]
            if (p < 0) return null
            transGroupIndices[k - 1] = p
            curr = p
        }

        val transGroupTexts = mutableListOf<String>()
        val chunkScores = mutableListOf<Double>()

        for (k in 0 until K) {
            val start = transGroupIndices[k]
            val end = transGroupIndices[k + 1]
            val chunkTransSentences = transSentences.subList(start, end)
            val chunkTransText = chunkTransSentences.joinToString(" ")
            transGroupTexts.add(chunkTransText)

            val origW = origGroupWords[k]
            val transW = countWords(chunkTransText)
            val chunkRatio = transW.toDouble() / origW.toDouble().coerceAtLeast(1.0)
            val relDev = abs(chunkRatio - globalRatio) / globalRatio.coerceAtLeast(0.01)
            val score = max(0.0, 1.0 - relDev)
            chunkScores.add(score)
        }

        val confidence = chunkScores.average()

        return AlignmentCandidate(
            translationGroups = transGroupTexts,
            confidence = confidence
        )
    }
}
