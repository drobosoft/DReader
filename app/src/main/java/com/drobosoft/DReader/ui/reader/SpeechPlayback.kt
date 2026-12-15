package com.drobosoft.DReader.ui.reader

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.automirrored.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.os.Handler
import android.os.Looper
import android.view.View
import java.util.*
import java.util.Locale
import androidx.lifecycle.Lifecycle

@Composable
internal fun SelectedTextSpeechButton(
    text: String,
    playback: SelectedTextSpeechPlayback
) {
    Column(horizontalAlignment = Alignment.End) {
        IconButton(
            enabled = text.isNotBlank() && playback.error == null,
            onClick = { playback.toggle(text) },
            modifier = Modifier.size(56.dp)
        ) {
            if (!playback.isReady && playback.error == null) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = Color.Black,
                    strokeWidth = 2.dp
                )
            } else {
                Icon(
                    imageVector = if (playback.isSpeaking) Icons.Default.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = if (playback.isSpeaking) "Stop speech" else "Speak selected text",
                    tint = Color.Black
                )
            }
        }
        if (playback.error != null) {
            Text(
                text = playback.error.orEmpty(),
                color = Color.Black,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
internal fun WiktionaryOrTtsSpeechButton(
    text: String,
    audioUrl: String?,
    playback: SelectedTextSpeechPlayback
) {
    var mediaPlayer by remember { mutableStateOf<android.media.MediaPlayer?>(null) }
    var isPlayingAudio by remember { mutableStateOf(false) }

    DisposableEffect(audioUrl) {
        onDispose {
            mediaPlayer?.release()
            mediaPlayer = null
            isPlayingAudio = false
        }
    }

    if (audioUrl.isNullOrBlank()) {
        SelectedTextSpeechButton(text = text, playback = playback)
        return
    }

    IconButton(
        onClick = {
            if (isPlayingAudio) {
                mediaPlayer?.stop()
                mediaPlayer?.release()
                mediaPlayer = null
                isPlayingAudio = false
            } else {
                try {
                    mediaPlayer?.release()
                    mediaPlayer = android.media.MediaPlayer().apply {
                        setDataSource(audioUrl)
                        setOnPreparedListener {
                            isPlayingAudio = true
                            start()
                        }
                        setOnCompletionListener {
                            isPlayingAudio = false
                            release()
                            mediaPlayer = null
                        }
                        setOnErrorListener { mp, _, _ ->
                            isPlayingAudio = false
                            mp.release()
                            mediaPlayer = null
                            playback.toggle(text) // fallback na TTS
                            true
                        }
                        prepareAsync()
                    }
                } catch (_: Exception) {
                    playback.toggle(text)
                }
            }
        },
        modifier = Modifier.size(56.dp)
    ) {
        Icon(
            imageVector = if (isPlayingAudio) Icons.Default.Stop else Icons.AutoMirrored.Filled.VolumeUp,
            contentDescription = if (isPlayingAudio) "Stop audio" else "Play pronunciation",
            tint = Color.Black
        )
    }
}

@Composable
internal fun rememberSelectedTextSpeechPlayback(language: String?): SelectedTextSpeechPlayback {
    val context = LocalContext.current.applicationContext
    val playback = remember { SelectedTextSpeechPlayback() }

    DisposableEffect(context, language, playback) {
        val engine = playback.initialize(context, language)
        onDispose { playback.dispose(engine) }
    }

    return playback
}

internal class SelectedTextSpeechPlayback {
    var isReady by mutableStateOf(false)
        private set
    var isSpeaking by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    private var engine: TextToSpeech? = null
    private var pendingText: String? = null
    private var finalUtteranceId: String? = null
    private var generation = 0L

    fun initialize(context: android.content.Context, language: String?): TextToSpeech {
        val activeGeneration = ++generation
        isReady = false
        isSpeaking = false
        error = null
        pendingText = null
        val handler = Handler(Looper.getMainLooper())
        lateinit var createdEngine: TextToSpeech
        createdEngine = TextToSpeech(context) { status ->
            handler.post {
                if (activeGeneration != generation || engine !== createdEngine) return@post
                if (status != TextToSpeech.SUCCESS) {
                    error = "Speech is unavailable"
                    return@post
                }

                val requestedLocale = speechLocaleForLanguage(language)
                if (requestedLocale != null) {
                    val languageStatus = createdEngine.setLanguage(requestedLocale)
                    if (languageStatus < TextToSpeech.LANG_AVAILABLE) {
                        error = "No voice available for ${requestedLocale.displayLanguage}"
                        return@post
                    }
                }

                createdEngine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) = Unit

                    override fun onDone(utteranceId: String?) {
                        handler.post {
                            if (activeGeneration == generation && utteranceId == finalUtteranceId) {
                                isSpeaking = false
                            }
                        }
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) = reportError(handler, activeGeneration)

                    override fun onError(utteranceId: String?, errorCode: Int) =
                        reportError(handler, activeGeneration)
                })
                isReady = true
                pendingText?.also {
                    pendingText = null
                    start(it)
                }
            }
        }
        engine = createdEngine
        return createdEngine
    }

    fun dispose(createdEngine: TextToSpeech) {
        generation++
        createdEngine.stop()
        createdEngine.shutdown()
        if (engine === createdEngine) engine = null
        isReady = false
        isSpeaking = false
        pendingText = null
    }

    fun toggle(text: String) {
        if (isSpeaking) {
            engine?.stop()
            isSpeaking = false
            pendingText = null
        } else if (isReady) {
            start(text)
        } else if (error == null) {
            pendingText = text
        }
    }

    private fun start(text: String) {
        val activeEngine = engine ?: return
        val chunks = splitTextForSpeech(text, TextToSpeech.getMaxSpeechInputLength())
        if (chunks.isEmpty()) return

        error = null
        activeEngine.stop()
        val utteranceIds = chunks.indices.map { "selected-text-${System.nanoTime()}-$it" }
        finalUtteranceId = utteranceIds.last()
        chunks.forEachIndexed { index, chunk ->
            val queueMode = if (index == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
            if (activeEngine.speak(chunk, queueMode, null, utteranceIds[index]) == TextToSpeech.ERROR) {
                activeEngine.stop()
                isSpeaking = false
                error = "Speech playback failed"
                return
            }
        }
        isSpeaking = true
    }

    private fun reportError(handler: Handler, activeGeneration: Long) {
        handler.post {
            if (activeGeneration == generation) {
                isSpeaking = false
                error = "Speech playback failed"
            }
        }
    }
}

internal fun speechLocaleForLanguage(language: String?): Locale? {
    val normalized = language?.trim().orEmpty()
    if (normalized.isBlank() || normalized.equals("auto", ignoreCase = true)) return null

    val languageCode = when (normalized.lowercase(Locale.ROOT)) {
        "czech", "čeština", "ces", "cz" -> "cs"
        "slovak", "slovenčina", "slovakian", "slk" -> "sk"
        "english", "eng" -> "en"
        "german", "deutsch", "ger" -> "de"
        "french", "français", "fre" -> "fr"
        "spanish", "español", "spa" -> "es"
        "italian", "italiano", "ita" -> "it"
        "polish", "polski", "pol" -> "pl"
        "russian", "русский", "rus" -> "ru"
        "japanese", "日本語", "jpn" -> "ja"
        "chinese", "中文", "chi", "zho" -> "zh"
        else -> normalized
    }
    val locale = Locale.forLanguageTag(languageCode)
    return locale.takeIf { it.language.length in 2..3 && it.language != "und" }
}

internal fun splitTextForSpeech(text: String, maxInputLength: Int): List<String> {
    val limit = maxInputLength.coerceAtLeast(1)
    val remainingText = text.trim()
    if (remainingText.isEmpty()) return emptyList()
    if (remainingText.length <= limit) return listOf(remainingText)

    val chunks = mutableListOf<String>()
    var start = 0
    while (start < remainingText.length) {
        var end = (start + limit).coerceAtMost(remainingText.length)
        if (end < remainingText.length) {
            val boundary = remainingText.lastIndexOf(' ', end - 1).takeIf { it >= start }
            if (boundary != null) end = boundary
        }
        if (end == start) end = (start + limit).coerceAtMost(remainingText.length)
        chunks += remainingText.substring(start, end).trim()
        start = end
        while (start < remainingText.length && remainingText[start].isWhitespace()) start++
    }
    return chunks.filter(String::isNotEmpty)
}
