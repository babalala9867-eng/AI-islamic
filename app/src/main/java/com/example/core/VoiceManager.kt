package com.example.core

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import com.example.data.AppLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.UUID

private const val TAG = "VoiceManager"

class VoiceManager(private val context: Context) : TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var speechRecognizer: SpeechRecognizer? = null

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _speakingMessageId = MutableStateFlow<String?>(null)
    val speakingMessageId: StateFlow<String?> = _speakingMessageId.asStateFlow()

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    private val _partialTranscript = MutableStateFlow("")
    val partialTranscript: StateFlow<String> = _partialTranscript.asStateFlow()

    private val _amplitude = MutableStateFlow(0f)
    val amplitude: StateFlow<Float> = _amplitude.asStateFlow()

    private val _voiceIsFallback = MutableStateFlow(false)
    val voiceIsFallback: StateFlow<Boolean> = _voiceIsFallback.asStateFlow()

    private var onSpeakDoneCallback: (() -> Unit)? = null

    init {
        try {
            tts = TextToSpeech(context.applicationContext, this)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize TextToSpeech", e)
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            ttsReady = true
            tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    _isSpeaking.value = true
                }

                override fun onDone(utteranceId: String?) {
                    _isSpeaking.value = false
                    _speakingMessageId.value = null
                    val cb = onSpeakDoneCallback
                    onSpeakDoneCallback = null
                    cb?.invoke()
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    _isSpeaking.value = false
                    _speakingMessageId.value = null
                    onSpeakDoneCallback = null
                }

                override fun onError(utteranceId: String?, errorCode: Int) {
                    _isSpeaking.value = false
                    _speakingMessageId.value = null
                    onSpeakDoneCallback = null
                }
            })
        } else {
            Log.w(TAG, "TTS init status: $status")
        }
    }

    private fun resolveBestLocale(language: AppLanguage): Pair<Locale, Boolean> {
        val engine = tts ?: return Locale.US to true
        val candidates = when (language) {
            AppLanguage.PASHTO -> listOf(
                Locale("ps", "AF"),
                Locale("ps"),
                Locale("fa", "AF"),
                Locale("fa", "IR"),
                Locale("ur", "PK"),
                Locale("ar", "SA"),
            )
            AppLanguage.DARI -> listOf(
                Locale("fa", "AF"),
                Locale("fa", "IR"),
                Locale("fa"),
                Locale("ur", "PK"),
                Locale("ar", "SA"),
            )
            AppLanguage.URDU -> listOf(
                Locale("ur", "PK"),
                Locale("ur", "IN"),
                Locale("ur"),
                Locale("ar", "SA"),
            )
            AppLanguage.ARABIC -> listOf(
                Locale("ar", "SA"),
                Locale("ar", "EG"),
                Locale("ar"),
            )
            else -> listOf(Locale.forLanguageTag(language.bcp47), Locale.US)
        }

        for ((index, loc) in candidates.withIndex()) {
            val res = engine.isLanguageAvailable(loc)
            if (res == TextToSpeech.LANG_AVAILABLE ||
                res == TextToSpeech.LANG_COUNTRY_AVAILABLE ||
                res == TextToSpeech.LANG_COUNTRY_VAR_AVAILABLE
            ) {
                return loc to (index > 1 && (language == AppLanguage.PASHTO || language == AppLanguage.DARI))
            }
        }
        return Locale.getDefault() to true
    }

    fun checkVoiceSupport(language: AppLanguage): Boolean {
        if (!ttsReady) return false
        val (_, isFallback) = resolveBestLocale(language)
        _voiceIsFallback.value = isFallback
        return !isFallback
    }

    fun speak(
        text: String,
        language: AppLanguage,
        speechRate: Float = 1.0f,
        messageId: String? = null,
        onDone: (() -> Unit)? = null
    ) {
        if (!ttsReady || text.isBlank()) {
            onDone?.invoke()
            return
        }
        val cleanText = stripMarkdownForSpeech(text)
        if (cleanText.isBlank()) {
            onDone?.invoke()
            return
        }

        stopSpeaking()
        val (locale, isFallback) = resolveBestLocale(language)
        _voiceIsFallback.value = isFallback
        tts?.language = locale
        tts?.setSpeechRate(speechRate.coerceIn(0.5f, 2.0f))
        _speakingMessageId.value = messageId
        _isSpeaking.value = true
        onSpeakDoneCallback = onDone

        val utteranceId = UUID.randomUUID().toString()
        // Speak in chunks to avoid Android TTS 4000-character limit
        val maxLen = 3500
        if (cleanText.length <= maxLen) {
            tts?.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
        } else {
            val parts = cleanText.chunked(maxLen)
            parts.forEachIndexed { idx, part ->
                val mode = if (idx == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
                val id = if (idx == parts.lastIndex) utteranceId else "${utteranceId}_$idx"
                tts?.speak(part, mode, null, id)
            }
        }
    }

    fun stopSpeaking() {
        onSpeakDoneCallback = null
        try {
            tts?.stop()
        } catch (_: Exception) {
        }
        _isSpeaking.value = false
        _speakingMessageId.value = null
    }

    fun startListening(
        language: AppLanguage,
        onResult: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        stopSpeaking()
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            onError("Speech recognition service is not available on this device.")
            return
        }
        stopListening()
        _partialTranscript.value = ""
        _amplitude.value = 0.05f

        try {
            val recognizer = SpeechRecognizer.createSpeechRecognizer(context)
            speechRecognizer = recognizer
            recognizer.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    _isListening.value = true
                }

                override fun onBeginningOfSpeech() {
                    _isListening.value = true
                }

                override fun onRmsChanged(rmsdB: Float) {
                    val normalized = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
                    _amplitude.value = normalized
                }

                override fun onBufferReceived(buffer: ByteArray?) = Unit

                override fun onEndOfSpeech() {
                    _amplitude.value = 0f
                }

                override fun onError(error: Int) {
                    _isListening.value = false
                    _amplitude.value = 0f
                    val msg = when (error) {
                        SpeechRecognizer.ERROR_NO_MATCH -> "No speech detected. Please try again."
                        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Listening timed out. Tap to speak again."
                        SpeechRecognizer.ERROR_AUDIO -> "Audio recording error."
                        SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                            "Network error during voice recognition."
                        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ->
                            "Microphone permission is required."
                        else -> "Could not recognize speech. Please try again."
                    }
                    onError(msg)
                }

                override fun onResults(results: Bundle?) {
                    _isListening.value = false
                    _amplitude.value = 0f
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val text = matches?.firstOrNull().orEmpty().trim()
                    _partialTranscript.value = text
                    if (text.isNotEmpty()) {
                        onResult(text)
                    } else {
                        onError("No speech detected. Please try again.")
                    }
                }

                override fun onPartialResults(partialResults: Bundle?) {
                    val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val text = matches?.firstOrNull().orEmpty()
                    if (text.isNotBlank()) {
                        _partialTranscript.value = text
                    }
                }

                override fun onEvent(eventType: Int, params: Bundle?) = Unit
            })

            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, language.bcp47)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, language.bcp47)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
                putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, false)
            }
            _isListening.value = true
            recognizer.startListening(intent)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start SpeechRecognizer", e)
            _isListening.value = false
            onError(e.localizedMessage ?: "Voice input unavailable.")
        }
    }

    fun stopListening() {
        _isListening.value = false
        _amplitude.value = 0f
        try {
            speechRecognizer?.cancel()
            speechRecognizer?.destroy()
        } catch (_: Exception) {
        }
        speechRecognizer = null
    }

    fun release() {
        stopListening()
        stopSpeaking()
        try {
            tts?.shutdown()
        } catch (_: Exception) {
        }
        tts = null
    }

    private fun stripMarkdownForSpeech(raw: String): String =
        raw.replace(Regex("[*#_`~>|]"), " ")
            .replace(Regex("\\[([^]]+)]\\([^)]+\\)"), "$1")
            .replace(Regex("\\s+"), " ")
            .trim()
}
