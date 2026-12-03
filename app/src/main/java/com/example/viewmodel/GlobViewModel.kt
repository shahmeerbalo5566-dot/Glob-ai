package com.example.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.GeneratedLearningItem
import com.example.ai.GlobAiService
import com.example.ai.InterviewEvaluation
import com.example.ai.NewsArticle
import com.example.ai.YouTubeGrowthReport
import com.example.data.AiPersonality
import com.example.data.AppBackgroundMode
import com.example.data.AppFontStyle
import com.example.data.AppLanguage
import com.example.data.ChatMessageEntity
import com.example.data.ChatSessionEntity
import com.example.data.EventEntity
import com.example.data.GlobRepository
import com.example.data.LearningTaskEntity
import com.example.data.NewsCategory
import com.example.data.NoteEntity
import com.example.data.UserSettings
import com.example.data.VoiceGender
import com.example.notifications.EventReminderReceiver
import com.example.utils.AttachmentHelper
import com.example.utils.ExportHelper
import com.example.utils.FeedbackHelper
import com.example.utils.GlobTtsController
import com.example.utils.PreparedAttachment
import com.google.firebase.ai.type.QuotaExceededException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout

private const val TAG = "GlobViewModel"

enum class ThinkingPhase {
    NONE, THINKING, COOKING, STREAMING
}

sealed interface YouTubeUiState {
    data object Idle : YouTubeUiState
    data object Loading : YouTubeUiState
    data class Success(val report: YouTubeGrowthReport) : YouTubeUiState
    data class Error(val message: String) : YouTubeUiState
}

sealed interface ImageGenUiState {
    data object Idle : ImageGenUiState
    data object Loading : ImageGenUiState
    data class Success(val bitmap: Bitmap, val savedPath: String?) : ImageGenUiState
    data class Error(val message: String) : ImageGenUiState
}

sealed interface NewsUiState {
    data object Idle : NewsUiState
    data object Loading : NewsUiState
    data class Success(val articles: List<NewsArticle>) : NewsUiState
    data class Error(val message: String) : NewsUiState
}

data class InterviewCallState(
    val isActive: Boolean = false,
    val role: String = "Software Engineer",
    val isThinking: Boolean = false,
    val isSpeaking: Boolean = false,
    val isListening: Boolean = false,
    val elapsedSeconds: Int = 0,
    val transcript: List<Pair<String, String>> = emptyList(),
    val evaluation: InterviewEvaluation? = null,
    val error: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class GlobViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val repository = GlobRepository(appContext)
    private val aiService = GlobAiService()
    val ttsController = GlobTtsController(appContext)

    val settings: StateFlow<UserSettings> = repository.settingsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, UserSettings())

    val isOnline: StateFlow<Boolean> = repository.isOnlineFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    private val _historySearchQuery = MutableStateFlow("")
    val historySearchQuery: StateFlow<String> = _historySearchQuery.asStateFlow()

    val chatSessions: StateFlow<List<ChatSessionEntity>> = _historySearchQuery
        .flatMapLatest { q -> repository.observeSessions(q) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _activeSessionId = MutableStateFlow<Long?>(null)
    val activeSessionId: StateFlow<Long?> = _activeSessionId.asStateFlow()

    val activeMessages: StateFlow<List<ChatMessageEntity>> = _activeSessionId
        .flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else repository.observeMessages(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notes: StateFlow<List<NoteEntity>> = repository.notesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val events: StateFlow<List<EventEntity>> = repository.eventsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val learningTasks: StateFlow<List<LearningTaskEntity>> = repository.learningTasksFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _thinkingPhase = MutableStateFlow(ThinkingPhase.NONE)
    val thinkingPhase: StateFlow<ThinkingPhase> = _thinkingPhase.asStateFlow()

    private val _streamingText = MutableStateFlow("")
    val streamingText: StateFlow<String> = _streamingText.asStateFlow()

    private val _chatError = MutableStateFlow<String?>(null)
    val chatError: StateFlow<String?> = _chatError.asStateFlow()

    private val _pendingAttachment = MutableStateFlow<PreparedAttachment?>(null)
    val pendingAttachment: StateFlow<PreparedAttachment?> = _pendingAttachment.asStateFlow()

    private val _youtubeState = MutableStateFlow<YouTubeUiState>(YouTubeUiState.Idle)
    val youtubeState: StateFlow<YouTubeUiState> = _youtubeState.asStateFlow()

    private val _imageGenState = MutableStateFlow<ImageGenUiState>(ImageGenUiState.Idle)
    val imageGenState: StateFlow<ImageGenUiState> = _imageGenState.asStateFlow()

    private val _newsState = MutableStateFlow<NewsUiState>(NewsUiState.Idle)
    val newsState: StateFlow<NewsUiState> = _newsState.asStateFlow()

    private val _learningLoading = MutableStateFlow(false)
    val learningLoading: StateFlow<Boolean> = _learningLoading.asStateFlow()

    private val _learningError = MutableStateFlow<String?>(null)
    val learningError: StateFlow<String?> = _learningError.asStateFlow()

    private val _interviewState = MutableStateFlow(InterviewCallState())
    val interviewState: StateFlow<InterviewCallState> = _interviewState.asStateFlow()

    private var chatJob: Job? = null
    private var timerJob: Job? = null

    fun setHistorySearchQuery(query: String) {
        _historySearchQuery.value = query
    }

    fun selectChatSession(sessionId: Long) {
        cancelGeneration()
        _activeSessionId.value = sessionId
        _chatError.value = null
    }

    fun startNewChat() {
        cancelGeneration()
        _activeSessionId.value = null
        _pendingAttachment.value = null
        _chatError.value = null
        _streamingText.value = ""
        _thinkingPhase.value = ThinkingPhase.NONE
    }

    fun renameChatSession(id: Long, newTitle: String) {
        viewModelScope.launch {
            repository.renameSession(id, newTitle)
        }
    }

    fun deleteChatSession(id: Long) {
        viewModelScope.launch {
            if (_activeSessionId.value == id) {
                startNewChat()
            }
            repository.deleteSession(id)
        }
    }

    fun clearAllChats() {
        viewModelScope.launch {
            startNewChat()
            repository.clearAllSessions()
        }
    }

    fun attachUri(uri: Uri) {
        viewModelScope.launch {
            val prepared = withContext(Dispatchers.IO) {
                AttachmentHelper.readAttachment(appContext, uri)
            }
            if (prepared != null) {
                _pendingAttachment.value = prepared
            } else {
                _chatError.value = "Could not load selected file or file exceeds 14MB limit."
            }
        }
    }

    fun clearAttachment() {
        _pendingAttachment.value = null
    }

    fun dismissChatError() {
        _chatError.value = null
    }

    fun sendChatMessage(rawPrompt: String, speakReplyAfter: Boolean = false) {
        val prompt = rawPrompt.trim()
        val attachment = _pendingAttachment.value
        if (prompt.isBlank() && attachment == null) return

        cancelGeneration()
        _chatError.value = null
        _pendingAttachment.value = null

        chatJob = viewModelScope.launch {
            val currentSettings = settings.value
            val sessionTitle = when {
                prompt.isNotBlank() -> prompt.take(40)
                attachment != null -> "File: ${attachment.name.take(32)}"
                else -> "New Conversation"
            }

            val sessionId = _activeSessionId.value ?: repository.createSession(
                title = sessionTitle,
                personality = currentSettings.personality.name
            ).also { _activeSessionId.value = it }

            val priorHistory = repository.getMessagesOnce(sessionId)

            // Always persist user message locally immediately (works offline!)
            repository.insertMessage(
                ChatMessageEntity(
                    sessionId = sessionId,
                    role = "user",
                    content = prompt.ifBlank { "Analyze attachment: ${attachment?.name.orEmpty()}" },
                    attachmentName = attachment?.name,
                    attachmentMime = attachment?.mimeType,
                    attachmentUri = attachment?.uri
                )
            )

            if (!isOnline.value) {
                repository.insertMessage(
                    ChatMessageEntity(
                        sessionId = sessionId,
                        role = "model",
                        content = "You are currently offline. Your message has been saved locally and will remain in your chat history."
                    )
                )
                return@launch
            }

            _thinkingPhase.value = ThinkingPhase.THINKING
            _streamingText.value = ""

            // Transition Thinking -> Cooking after 900ms if first token hasn't arrived
            val cookingSwitcher = launch {
                delay(900L)
                if (_thinkingPhase.value == ThinkingPhase.THINKING) {
                    _thinkingPhase.value = ThinkingPhase.COOKING
                }
            }

            val accumulated = StringBuilder()
            try {
                aiService.streamChatReply(
                    settings = currentSettings,
                    history = priorHistory,
                    promptText = prompt,
                    attachment = attachment
                ).collect { chunk ->
                    cookingSwitcher.cancel()
                    _thinkingPhase.value = ThinkingPhase.STREAMING
                    accumulated.append(chunk)
                    _streamingText.value = accumulated.toString()
                }

                val finalReply = accumulated.toString().trim()
                if (finalReply.isNotBlank()) {
                    repository.insertMessage(
                        ChatMessageEntity(
                            sessionId = sessionId,
                            role = "model",
                            content = finalReply
                        )
                    )
                    FeedbackHelper.notifyCompletionFeedback(appContext, currentSettings)
                    if (speakReplyAfter) {
                        ttsController.speak(
                            text = finalReply,
                            language = currentSettings.language,
                            gender = currentSettings.voiceGender,
                            speed = currentSettings.voiceSpeed
                        )
                    }
                } else {
                    _chatError.value = "Model returned an empty response."
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Chat generation timed out", e)
                _chatError.value = "Response timed out after 60 seconds. Please try again."
                savePartialIfPresent(sessionId, accumulated)
            } catch (e: CancellationException) {
                savePartialIfPresent(sessionId, accumulated, stoppedByUser = true)
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Chat generation failed", e)
                _chatError.value = e.localizedMessage ?: "Failed to generate response."
                savePartialIfPresent(sessionId, accumulated)
            } finally {
                cookingSwitcher.cancel()
                _thinkingPhase.value = ThinkingPhase.NONE
                _streamingText.value = ""
            }
        }
    }

    private suspend fun savePartialIfPresent(
        sessionId: Long,
        accumulated: StringBuilder,
        stoppedByUser: Boolean = false
    ) {
        val partial = accumulated.toString().trim()
        if (partial.isNotBlank()) {
            val suffix = if (stoppedByUser) "\n\n[Generation stopped]" else ""
            repository.insertMessage(
                ChatMessageEntity(
                    sessionId = sessionId,
                    role = "model",
                    content = partial + suffix
                )
            )
        }
    }

    fun cancelGeneration() {
        chatJob?.cancel()
        chatJob = null
        _thinkingPhase.value = ThinkingPhase.NONE
        _streamingText.value = ""
    }

    fun regenerateResponse(modelMessage: ChatMessageEntity) {
        viewModelScope.launch {
            val sessionId = _activeSessionId.value ?: return@launch
            val msgs = repository.getMessagesOnce(sessionId)
            val idx = msgs.indexOfFirst { it.id == modelMessage.id }
            if (idx <= 0) return@launch
            val precedingUser = msgs.subList(0, idx).lastOrNull { it.role == "user" } ?: return@launch
            repository.deleteMessage(modelMessage.id)
            sendChatMessage(precedingUser.content)
        }
    }

    fun toggleReaction(message: ChatMessageEntity, like: Boolean) {
        viewModelScope.launch {
            val newLiked = if (like) !message.isLiked else false
            val newDisliked = if (!like) !message.isDisliked else false
            repository.updateMessageReaction(message.id, newLiked, newDisliked)
        }
    }

    fun speakMessage(text: String) {
        val s = settings.value
        ttsController.speak(text, s.language, s.voiceGender, s.voiceSpeed)
    }

    fun stopSpeaking() {
        ttsController.stop()
    }

    // Settings mutations
    fun saveProfile(name: String, bio: String) {
        viewModelScope.launch { repository.settingsStore.updateProfile(name, bio) }
    }

    fun setProfilePhoto(uri: Uri) {
        viewModelScope.launch {
            val path = withContext(Dispatchers.IO) {
                AttachmentHelper.copyAvatarToInternalStorage(appContext, uri)
            }
            if (path != null) {
                repository.settingsStore.updateProfileImage(path)
            }
        }
    }

    fun updateNotifications(enabled: Boolean, sound: Boolean, vibration: Boolean) {
        viewModelScope.launch {
            repository.settingsStore.updateNotifications(enabled, sound, vibration)
        }
    }

    fun updateNewsSettings(enabled: Boolean, category: NewsCategory) {
        viewModelScope.launch {
            repository.settingsStore.updateNews(enabled, category)
        }
    }

    fun updateFontStyle(style: AppFontStyle) {
        viewModelScope.launch { repository.settingsStore.updateFontStyle(style) }
    }

    fun updateBackgroundMode(mode: AppBackgroundMode) {
        viewModelScope.launch { repository.settingsStore.updateBackgroundMode(mode) }
    }

    fun updateLanguage(language: AppLanguage) {
        viewModelScope.launch { repository.settingsStore.updateLanguage(language) }
    }

    fun updateVoice(gender: VoiceGender, speed: Float) {
        viewModelScope.launch { repository.settingsStore.updateVoice(gender, speed) }
    }

    fun updatePersonality(personality: AiPersonality) {
        viewModelScope.launch { repository.settingsStore.updatePersonality(personality) }
    }

    fun resetSessionLogout() {
        viewModelScope.launch {
            startNewChat()
            repository.settingsStore.resetSession()
        }
    }

    // Export
    fun exportActiveOrAllChats(asPdf: Boolean) {
        viewModelScope.launch {
            val sessionId = _activeSessionId.value
            val (title, messages) = if (sessionId != null) {
                val session = repository.getSessionById(sessionId)
                (session?.title ?: "Glob AI Chat") to repository.getMessagesOnce(sessionId)
            } else {
                "All Glob AI Chats" to repository.getAllMessagesOnce()
            }
            if (messages.isEmpty()) {
                _chatError.value = "No chat messages to export yet."
                return@launch
            }
            withContext(Dispatchers.IO) {
                if (asPdf) {
                    ExportHelper.exportChatAsPdfAndShare(appContext, title, messages)
                } else {
                    ExportHelper.exportChatAsTextAndShare(appContext, title, messages)
                }
            }
        }
    }

    // Notes CRUD
    fun saveNote(title: String, content: String, existingId: Long = 0) {
        viewModelScope.launch {
            if (title.isNotBlank() || content.isNotBlank()) {
                repository.saveNote(title, content, existingId)
            }
        }
    }

    fun deleteNote(id: Long) {
        viewModelScope.launch { repository.deleteNote(id) }
    }

    // Events CRUD
    fun createEvent(
        title: String,
        description: String,
        dateTimeLabel: String,
        minutesFromNow: Long,
        reminderEnabled: Boolean
    ) {
        viewModelScope.launch {
            val triggerMillis = System.currentTimeMillis() + (minutesFromNow.coerceAtLeast(1) * 60_000L)
            val id = repository.saveEvent(title, description, dateTimeLabel, triggerMillis, reminderEnabled)
            if (reminderEnabled) {
                EventReminderReceiver.scheduleReminder(
                    appContext,
                    id,
                    title,
                    description.ifBlank { dateTimeLabel },
                    triggerMillis
                )
            }
        }
    }

    fun toggleEventReminder(event: EventEntity) {
        viewModelScope.launch {
            val next = !event.reminderEnabled
            repository.toggleEventReminder(event.id, next)
            if (next) {
                EventReminderReceiver.scheduleReminder(
                    appContext,
                    event.id,
                    event.title,
                    event.description.ifBlank { event.dateTimeLabel },
                    event.triggerAtMillis
                )
            } else {
                EventReminderReceiver.cancelReminder(appContext, event.id)
            }
        }
    }

    fun deleteEvent(event: EventEntity) {
        viewModelScope.launch {
            EventReminderReceiver.cancelReminder(appContext, event.id)
            repository.deleteEvent(event.id)
        }
    }

    // YouTube Growth Checker
    fun analyzeYouTubeVideo(url: String) {
        if (url.isBlank()) {
            _youtubeState.value = YouTubeUiState.Error("Please paste a valid YouTube video URL.")
            return
        }
        viewModelScope.launch {
            _youtubeState.value = YouTubeUiState.Loading
            try {
                val report = aiService.analyzeYouTubeLink(url, settings.value.language.label)
                _youtubeState.value = YouTubeUiState.Success(report)
            } catch (e: TimeoutCancellationException) {
                _youtubeState.value = YouTubeUiState.Error("YouTube analysis timed out. Please retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "YouTube analysis failed", e)
                _youtubeState.value = YouTubeUiState.Error(e.localizedMessage ?: "Analysis failed.")
            }
        }
    }

    // Image Generation
    fun generateAiImage(prompt: String) {
        if (prompt.isBlank()) return
        viewModelScope.launch {
            _imageGenState.value = ImageGenUiState.Loading
            try {
                val bitmap = aiService.generateImageFromPrompt(prompt)
                if (bitmap != null) {
                    val path = withContext(Dispatchers.IO) {
                        AttachmentHelper.saveGeneratedBitmap(appContext, bitmap)
                    }
                    _imageGenState.value = ImageGenUiState.Success(bitmap, path)
                } else {
                    _imageGenState.value = ImageGenUiState.Error("No image was returned by the model.")
                }
            } catch (e: TimeoutCancellationException) {
                _imageGenState.value = ImageGenUiState.Error("Image generation timed out after 60 seconds.")
            } catch (e: QuotaExceededException) {
                _imageGenState.value = ImageGenUiState.Error("Rate limit exceeded. Please try again later.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Image generation failed", e)
                _imageGenState.value = ImageGenUiState.Error(e.localizedMessage ?: "Image generation failed.")
            }
        }
    }

    // Learning Plan
    fun generateLearningPlan(track: String, goal: String) {
        viewModelScope.launch {
            _learningLoading.value = true
            _learningError.value = null
            try {
                val items: List<GeneratedLearningItem> = aiService.generateLearningPlan(
                    track = track,
                    goal = goal,
                    language = settings.value.language.label
                )
                val entities = items.map {
                    LearningTaskEntity(
                        track = track,
                        title = it.title,
                        description = it.description,
                        durationMinutes = it.durationMinutes
                    )
                }
                repository.replaceTrackTasks(track, entities)
            } catch (e: TimeoutCancellationException) {
                _learningError.value = "Learning plan request timed out."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Learning plan failed", e)
                _learningError.value = e.localizedMessage ?: "Failed to generate learning plan."
            } finally {
                _learningLoading.value = false
            }
        }
    }

    fun toggleLearningTask(task: LearningTaskEntity) {
        viewModelScope.launch {
            repository.toggleLearningTask(task.id, !task.isCompleted)
        }
    }

    fun deleteLearningTask(id: Long) {
        viewModelScope.launch { repository.deleteLearningTask(id) }
    }

    // Daily News
    fun refreshNews(category: NewsCategory = settings.value.newsCategory) {
        viewModelScope.launch {
            _newsState.value = NewsUiState.Loading
            try {
                val articles = aiService.fetchLiveNews(category, settings.value.language.label)
                _newsState.value = NewsUiState.Success(articles)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "News fetch failed", e)
                _newsState.value = NewsUiState.Error(e.localizedMessage ?: "Failed to fetch live news.")
            }
        }
    }

    // Live Voice Interview Call
    fun startInterviewCall(role: String) {
        val cleanRole = role.ifBlank { "Software Engineer" }
        timerJob?.cancel()
        _interviewState.value = InterviewCallState(
            isActive = true,
            role = cleanRole,
            isThinking = true,
            elapsedSeconds = 0
        )
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                _interviewState.update { it.copy(elapsedSeconds = it.elapsedSeconds + 1) }
            }
        }
        viewModelScope.launch {
            try {
                val opening = aiService.nextInterviewTurn(
                    role = cleanRole,
                    transcriptHistory = emptyList(),
                    latestCandidateReply = null,
                    language = settings.value.language.label
                )
                val updatedTranscript = listOf("Interviewer" to opening)
                _interviewState.update {
                    it.copy(
                        isThinking = false,
                        isSpeaking = true,
                        transcript = updatedTranscript
                    )
                }
                val s = settings.value
                ttsController.speak(opening, s.language, s.voiceGender, s.voiceSpeed) {
                    _interviewState.update { it.copy(isSpeaking = false) }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _interviewState.update {
                    it.copy(isThinking = false, error = e.localizedMessage ?: "Failed to start interview.")
                }
            }
        }
    }

    fun submitInterviewAnswer(answer: String) {
        val trimmed = answer.trim()
        if (trimmed.isBlank()) return
        val current = _interviewState.value
        val withUser = current.transcript + ("You" to trimmed)
        _interviewState.update {
            it.copy(transcript = withUser, isThinking = true, error = null)
        }
        viewModelScope.launch {
            try {
                val reply = aiService.nextInterviewTurn(
                    role = current.role,
                    transcriptHistory = withUser,
                    latestCandidateReply = trimmed,
                    language = settings.value.language.label
                )
                val updated = withUser + ("Interviewer" to reply)
                _interviewState.update {
                    it.copy(isThinking = false, isSpeaking = true, transcript = updated)
                }
                val s = settings.value
                ttsController.speak(reply, s.language, s.voiceGender, s.voiceSpeed) {
                    _interviewState.update { it.copy(isSpeaking = false) }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _interviewState.update {
                    it.copy(isThinking = false, error = e.localizedMessage ?: "Interview turn failed.")
                }
            }
        }
    }

    fun setInterviewListening(listening: Boolean) {
        _interviewState.update { it.copy(isListening = listening) }
    }

    fun endInterviewAndScore() {
        timerJob?.cancel()
        ttsController.stop()
        val current = _interviewState.value
        if (current.transcript.count { it.first == "You" } == 0) {
            _interviewState.update { it.copy(isActive = false, isSpeaking = false, isListening = false) }
            return
        }
        _interviewState.update { it.copy(isActive = false, isThinking = true, isSpeaking = false, isListening = false) }
        viewModelScope.launch {
            try {
                val eval = aiService.evaluateInterview(
                    role = current.role,
                    transcriptHistory = current.transcript,
                    language = settings.value.language.label
                )
                _interviewState.update { it.copy(isThinking = false, evaluation = eval) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _interviewState.update {
                    it.copy(isThinking = false, error = e.localizedMessage ?: "Could not score interview.")
                }
            }
        }
    }

    fun clearInterviewEvaluation() {
        _interviewState.value = InterviewCallState()
    }

    override fun onCleared() {
        super.onCleared()
        ttsController.shutdown()
    }
}
