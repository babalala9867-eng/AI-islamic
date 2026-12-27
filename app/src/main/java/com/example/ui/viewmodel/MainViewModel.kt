package com.example.ui.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.LocalPreferences
import com.example.core.VoiceManager
import com.example.data.AppLanguage
import com.example.data.ChatMessage
import com.example.data.Conversation
import com.example.data.FirestoreRepository
import com.example.data.IslamicAiRepository
import com.example.data.MessageRole
import com.example.data.UserSettings
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.math.max

private const val TAG = "MainViewModel"

enum class VoiceCallPhase {
    IDLE,
    LISTENING,
    THINKING,
    SPEAKING,
    MUTED
}

sealed interface ConversationsUiState {
    data object Loading : ConversationsUiState
    data class Success(val items: List<Conversation>) : ConversationsUiState
    data class Error(val message: String) : ConversationsUiState
}

class MainViewModel(
    private val appContext: Context,
    private val firestoreRepo: FirestoreRepository,
    private val localPrefs: LocalPreferences,
    private val aiRepo: IslamicAiRepository,
    val voiceManager: VoiceManager
) : ViewModel() {

    private val _settings = MutableStateFlow(UserSettings())
    val settings: StateFlow<UserSettings> = _settings.asStateFlow()

    val conversationsState: StateFlow<ConversationsUiState> = firestoreRepo.observeConversations()
        .map<List<Conversation>, ConversationsUiState> { ConversationsUiState.Success(it) }
        .catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            emit(ConversationsUiState.Error(fsError?.message ?: error.message ?: "Failed to load chats"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = ConversationsUiState.Loading
        )

    private val _activeConversationId = MutableStateFlow<String?>(null)
    val activeConversationId: StateFlow<String?> = _activeConversationId.asStateFlow()

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    private val _streamingText = MutableStateFlow("")
    val streamingText: StateFlow<String> = _streamingText.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _attachedImage = MutableStateFlow<Bitmap?>(null)
    val attachedImage: StateFlow<Bitmap?> = _attachedImage.asStateFlow()

    private val _bookmarks = MutableStateFlow<List<Pair<Conversation, ChatMessage>>>(emptyList())
    val bookmarks: StateFlow<List<Pair<Conversation, ChatMessage>>> = _bookmarks.asStateFlow()

    private val _bookmarksLoading = MutableStateFlow(false)
    val bookmarksLoading: StateFlow<Boolean> = _bookmarksLoading.asStateFlow()

    // Voice Call State
    private val _voiceCallActive = MutableStateFlow(false)
    val voiceCallActive: StateFlow<Boolean> = _voiceCallActive.asStateFlow()

    private val _voiceCallPhase = MutableStateFlow(VoiceCallPhase.IDLE)
    val voiceCallPhase: StateFlow<VoiceCallPhase> = _voiceCallPhase.asStateFlow()

    private val _voiceUserTranscript = MutableStateFlow("")
    val voiceUserTranscript: StateFlow<String> = _voiceUserTranscript.asStateFlow()

    private val _voiceAiTranscript = MutableStateFlow("")
    val voiceAiTranscript: StateFlow<String> = _voiceAiTranscript.asStateFlow()

    private val _voiceCallError = MutableStateFlow<String?>(null)
    val voiceCallError: StateFlow<String?> = _voiceCallError.asStateFlow()

    private var messagesJob: Job? = null
    private var generationJob: Job? = null
    private var lastPromptText: String = ""

    init {
        // Hydrate local preferences immediately, then overlay cloud Firestore settings
        viewModelScope.launch {
            val local = localPrefs.settingsFlow.firstOrNull()
            if (local != null) {
                _settings.value = local
            }
            firestoreRepo.observeSettings()
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    Log.w(TAG, "Settings sync notice: ${error.message}")
                }
                .collect { cloud ->
                    if (cloud != null) {
                        _settings.value = cloud
                        localPrefs.save(cloud)
                    }
                }
        }
    }

    fun updateSettings(transform: (UserSettings) -> UserSettings) {
        val updated = transform(_settings.value)
        _settings.value = updated
        viewModelScope.launch {
            localPrefs.save(updated)
            val result = firestoreRepo.saveSettings(updated)
            if (result.isFailure) {
                Log.w(TAG, "Cloud settings save failed: ${result.exceptionOrNull()?.message}")
            }
        }
    }

    fun startNewChat() {
        stopGeneration()
        voiceManager.stopSpeaking()
        messagesJob?.cancel()
        _activeConversationId.value = null
        _messages.value = emptyList()
        _streamingText.value = ""
        _attachedImage.value = null
        _errorMessage.value = null
    }

    fun selectConversation(conversationId: String) {
        if (_activeConversationId.value == conversationId) return
        stopGeneration()
        voiceManager.stopSpeaking()
        _activeConversationId.value = conversationId
        _streamingText.value = ""
        _errorMessage.value = null
        messagesJob?.cancel()
        messagesJob = viewModelScope.launch {
            firestoreRepo.observeMessages(conversationId)
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    _errorMessage.value = fsError?.message ?: error.message ?: "Failed to load messages."
                }
                .collect { list ->
                    _messages.value = list
                }
        }
    }

    fun attachImageUri(uri: Uri) {
        viewModelScope.launch {
            val bitmap = withContext(Dispatchers.IO) { decodeScaledBitmap(uri) }
            if (bitmap != null) {
                _attachedImage.value = bitmap
            } else {
                _errorMessage.value = "Could not load selected image."
            }
        }
    }

    fun attachBitmap(bitmap: Bitmap) {
        viewModelScope.launch {
            val scaled = withContext(Dispatchers.IO) { scaleBitmap(bitmap, 1280) }
            _attachedImage.value = scaled
        }
    }

    fun clearAttachedImage() {
        _attachedImage.value = null
    }

    fun sendMessage(rawText: String, isVoiceCall: Boolean = false) {
        val text = rawText.trim()
        val image = if (isVoiceCall) null else _attachedImage.value
        if (text.isEmpty() && image == null) return
        if (_isGenerating.value) return

        lastPromptText = text
        _errorMessage.value = null
        _attachedImage.value = null

        generationJob?.cancel()
        generationJob = viewModelScope.launch {
            _isGenerating.value = true
            _streamingText.value = ""
            if (isVoiceCall) {
                _voiceCallPhase.value = VoiceCallPhase.THINKING
                _voiceUserTranscript.value = text
                _voiceAiTranscript.value = ""
                _voiceCallError.value = null
            }

            try {
                // Ensure conversation exists in Firestore
                var convId = _activeConversationId.value
                if (convId == null) {
                    val title = if (text.isNotBlank()) text.take(48) else "Islamic Image Question"
                    val createResult = firestoreRepo.createConversation(
                        title = title,
                        category = guessCategory(text),
                        preview = text.ifBlank { "Image question" }
                    )
                    convId = createResult.getOrElse { err ->
                        _errorMessage.value = err.localizedMessage ?: "Could not create chat."
                        if (isVoiceCall) {
                            _voiceCallError.value = _errorMessage.value
                            _voiceCallPhase.value = VoiceCallPhase.IDLE
                        }
                        return@launch
                    }
                    _activeConversationId.value = convId
                    // Start listening to messages in the new conversation
                    val capturedId = convId
                    messagesJob?.cancel()
                    messagesJob = launch {
                        firestoreRepo.observeMessages(capturedId)
                            .catch { e ->
                                val fsErr = generateSequence(e) { it.cause }
                                    .filterIsInstance<FirebaseFirestoreException>()
                                    .firstOrNull()
                                if (fsErr == null && e is CancellationException) throw e
                            }
                            .collect { list -> _messages.value = list }
                    }
                }

                val historySnapshot = _messages.value.toList()
                val userPrompt = text.ifBlank { "Analyze this Islamic image or text." }

                // Optimistically append if listener hasn't emitted yet
                firestoreRepo.addMessage(
                    conversationId = convId,
                    role = MessageRole.USER,
                    text = userPrompt,
                    attachedImageFlag = image != null
                )

                val currentSettings = _settings.value
                val reply = aiRepo.streamIslamicReply(
                    userPrompt = userPrompt,
                    attachedImage = image,
                    historyMessages = historySnapshot,
                    settings = currentSettings,
                    isVoiceCallMode = isVoiceCall,
                    onChunk = { partial ->
                        _streamingText.value = partial
                        if (isVoiceCall) {
                            _voiceAiTranscript.value = partial
                        }
                    }
                )

                if (reply.text.isBlank()) {
                    _errorMessage.value = "AI returned an empty reply. Please try again."
                    if (isVoiceCall) {
                        _voiceCallPhase.value = VoiceCallPhase.IDLE
                    }
                    return@launch
                }

                firestoreRepo.addMessage(
                    conversationId = convId,
                    role = MessageRole.ASSISTANT,
                    text = reply.text,
                    attachedImageFlag = false,
                    sources = reply.extractedSources,
                    modelUsed = reply.modelUsed
                )

                _streamingText.value = ""
                val lang = AppLanguage.fromCode(currentSettings.languageCode)
                if (isVoiceCall && _voiceCallActive.value) {
                    _voiceCallPhase.value = VoiceCallPhase.SPEAKING
                    _voiceAiTranscript.value = reply.text
                    voiceManager.speak(
                        text = reply.text,
                        language = lang,
                        speechRate = currentSettings.speechRate.toFloat(),
                        onDone = {
                            if (_voiceCallActive.value && _voiceCallPhase.value == VoiceCallPhase.SPEAKING) {
                                viewModelScope.launch { beginVoiceCallListening() }
                            }
                        }
                    )
                } else if (currentSettings.autoSpeakReplies) {
                    voiceManager.speak(
                        text = reply.text,
                        language = lang,
                        speechRate = currentSettings.speechRate.toFloat()
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI generation timed out", e)
                val msg = "Request timed out. Please check your connection and try again."
                _errorMessage.value = msg
                if (isVoiceCall) {
                    _voiceCallError.value = msg
                    _voiceCallPhase.value = VoiceCallPhase.IDLE
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI generation failed", e)
                val msg = e.localizedMessage ?: "Failed to generate Islamic answer."
                _errorMessage.value = msg
                if (isVoiceCall) {
                    _voiceCallError.value = msg
                    _voiceCallPhase.value = VoiceCallPhase.IDLE
                }
            } finally {
                _isGenerating.value = false
                _streamingText.value = ""
            }
        }
    }

    fun regenerateLastReply() {
        val lastUserMsg = _messages.value.lastOrNull { MessageRole.fromId(it.role) == MessageRole.USER }?.text
            ?: lastPromptText
        if (lastUserMsg.isNotBlank()) {
            sendMessage(lastUserMsg)
        }
    }

    fun stopGeneration() {
        generationJob?.cancel()
        generationJob = null
        _isGenerating.value = false
        _streamingText.value = ""
    }

    fun toggleBookmark(message: ChatMessage) {
        val convId = message.conversationId.ifBlank { _activeConversationId.value ?: return }
        val newFlag = !message.bookmarkedFlag
        viewModelScope.launch {
            val res = firestoreRepo.toggleMessageBookmark(convId, message.id, newFlag)
            if (res.isFailure) {
                _errorMessage.value = "Could not update bookmark."
            } else {
                refreshBookmarks()
            }
        }
    }

    fun togglePin(conversation: Conversation) {
        viewModelScope.launch {
            firestoreRepo.togglePinConversation(conversation.id, !conversation.pinnedFlag)
        }
    }

    fun deleteConversation(conversationId: String) {
        viewModelScope.launch {
            if (_activeConversationId.value == conversationId) {
                startNewChat()
            }
            val res = firestoreRepo.deleteConversation(conversationId)
            if (res.isFailure) {
                _errorMessage.value = "Could not delete chat."
            }
        }
    }

    fun clearAllChats() {
        viewModelScope.launch {
            startNewChat()
            val res = firestoreRepo.clearAllConversations()
            if (res.isFailure) {
                _errorMessage.value = "Could not clear chat history."
            }
        }
    }

    fun refreshBookmarks() {
        viewModelScope.launch {
            _bookmarksLoading.value = true
            val res = firestoreRepo.fetchBookmarkedMessages()
            res.onSuccess { _bookmarks.value = it }
            _bookmarksLoading.value = false
        }
    }

    fun speakMessage(message: ChatMessage) {
        val lang = AppLanguage.fromCode(_settings.value.languageCode)
        if (voiceManager.speakingMessageId.value == message.id) {
            voiceManager.stopSpeaking()
        } else {
            voiceManager.speak(
                text = message.text,
                language = lang,
                speechRate = _settings.value.speechRate.toFloat(),
                messageId = message.id
            )
        }
    }

    fun testVoice(sampleText: String) {
        val lang = AppLanguage.fromCode(_settings.value.languageCode)
        voiceManager.speak(
            text = sampleText,
            language = lang,
            speechRate = _settings.value.speechRate.toFloat(),
            messageId = "test_voice"
        )
    }

    fun dismissError() {
        _errorMessage.value = null
    }

    // --- Voice Call Controls ---
    fun startVoiceCall() {
        _voiceCallActive.value = true
        _voiceCallError.value = null
        _voiceAiTranscript.value = ""
        _voiceUserTranscript.value = ""
        beginVoiceCallListening()
    }

    fun beginVoiceCallListening() {
        if (!_voiceCallActive.value) return
        voiceManager.stopSpeaking()
        _voiceCallError.value = null
        _voiceCallPhase.value = VoiceCallPhase.LISTENING
        val lang = AppLanguage.fromCode(_settings.value.languageCode)
        voiceManager.startListening(
            language = lang,
            onResult = { transcript ->
                if (_voiceCallActive.value && transcript.isNotBlank()) {
                    sendMessage(transcript, isVoiceCall = true)
                }
            },
            onError = { err ->
                if (_voiceCallActive.value) {
                    _voiceCallError.value = err
                    _voiceCallPhase.value = VoiceCallPhase.IDLE
                }
            }
        )
    }

    fun toggleVoiceCallMute() {
        if (_voiceCallPhase.value == VoiceCallPhase.MUTED) {
            beginVoiceCallListening()
        } else {
            voiceManager.stopListening()
            voiceManager.stopSpeaking()
            _voiceCallPhase.value = VoiceCallPhase.MUTED
        }
    }

    fun interruptVoiceCall() {
        stopGeneration()
        voiceManager.stopSpeaking()
        beginVoiceCallListening()
    }

    fun endVoiceCall() {
        _voiceCallActive.value = false
        _voiceCallPhase.value = VoiceCallPhase.IDLE
        _voiceCallError.value = null
        voiceManager.stopListening()
        voiceManager.stopSpeaking()
    }

    fun toggleShamelaBook(bookId: String) {
        updateSettings { current ->
            val updated = current.selectedShamelaBooks.toMutableList()
            if (bookId in updated) updated.remove(bookId)
            else if (updated.size < 30) updated.add(bookId)
            current.copy(selectedShamelaBooks = updated)
        }
    }

    private fun decodeScaledBitmap(uri: Uri): Bitmap? = try {
        appContext.contentResolver.openInputStream(uri)?.use { stream ->
            val original = BitmapFactory.decodeStream(stream) ?: return null
            scaleBitmap(original, 1280)
        }
    } catch (e: Exception) {
        Log.e(TAG, "Failed to decode image uri", e)
        null
    }

    private fun scaleBitmap(src: Bitmap, maxDim: Int): Bitmap {
        val largest = max(src.width, src.height)
        val scaled = if (largest > maxDim) {
            val ratio = maxDim.toFloat() / largest.toFloat()
            Bitmap.createScaledBitmap(
                src,
                (src.width * ratio).toInt().coerceAtLeast(1),
                (src.height * ratio).toInt().coerceAtLeast(1),
                true
            )
        } else src
        // Compress slightly to keep inline payloads lightweight & fast
        val baos = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, 82, baos)
        val bytes = baos.toByteArray()
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: scaled
    }

    private fun guessCategory(query: String): String {
        val q = query.lowercase()
        return when {
            q.contains("quran") || q.contains("surah") || q.contains("tafsir") || q.contains("قرآن") || q.contains("سورت") -> "Tafsir"
            q.contains("hadith") || q.contains("bukhari") || q.contains("muslim") || q.contains("حديث") || q.contains("حدیث") -> "Hadith"
            q.contains("zakat") || q.contains("wudu") || q.contains("prayer") || q.contains("salah") || q.contains("fiqh") || q.contains("اودس") || q.contains("زکات") || q.contains("لمانځ") -> "Fiqh"
            q.contains("adhkar") || q.contains("dua") || q.contains("اذکار") || q.contains("دعا") -> "Adhkar"
            q.contains("seerah") || q.contains("سيرت") || q.contains("سيرة") -> "Seerah"
            q.contains("aqeedah") || q.contains("iman") || q.contains("عقید") -> "Aqeedah"
            else -> "General"
        }
    }

    override fun onCleared() {
        super.onCleared()
        voiceManager.release()
    }
}
