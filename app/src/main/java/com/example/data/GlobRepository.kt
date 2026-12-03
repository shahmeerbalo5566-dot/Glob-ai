package com.example.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

class GlobRepository(private val context: Context) {
    private val db = GlobDatabase.getInstance(context)
    private val chatDao = db.chatDao()
    private val noteDao = db.noteDao()
    private val eventDao = db.eventDao()
    private val learningDao = db.learningDao()
    val settingsStore = SettingsDataStore(context)

    val settingsFlow: Flow<UserSettings> = settingsStore.settingsFlow
    val allSessionsFlow: Flow<List<ChatSessionEntity>> = chatDao.observeSessions()
    val notesFlow: Flow<List<NoteEntity>> = noteDao.observeNotes()
    val eventsFlow: Flow<List<EventEntity>> = eventDao.observeEvents()
    val learningTasksFlow: Flow<List<LearningTaskEntity>> = learningDao.observeTasks()

    fun observeSessions(query: String): Flow<List<ChatSessionEntity>> {
        return if (query.isBlank()) chatDao.observeSessions() else chatDao.searchSessions(query.trim())
    }

    fun observeMessages(sessionId: Long): Flow<List<ChatMessageEntity>> {
        return chatDao.observeMessages(sessionId)
    }

    suspend fun getSessionById(id: Long): ChatSessionEntity? = chatDao.getSessionById(id)

    suspend fun createSession(title: String, personality: String): Long {
        val now = System.currentTimeMillis()
        return chatDao.insertSession(
            ChatSessionEntity(
                title = title.take(48),
                personality = personality,
                createdAt = now,
                updatedAt = now
            )
        )
    }

    suspend fun renameSession(id: Long, newTitle: String) {
        if (newTitle.isNotBlank()) {
            chatDao.renameSession(id, newTitle.trim())
        }
    }

    suspend fun deleteSession(id: Long) = chatDao.deleteSession(id)

    suspend fun clearAllSessions() = chatDao.clearAllSessions()

    suspend fun getMessagesOnce(sessionId: Long): List<ChatMessageEntity> =
        chatDao.getMessagesOnce(sessionId)

    suspend fun getAllMessagesOnce(): List<ChatMessageEntity> =
        chatDao.getAllMessagesOnce()

    suspend fun insertMessage(message: ChatMessageEntity): Long {
        chatDao.touchSession(message.sessionId)
        return chatDao.insertMessage(message)
    }

    suspend fun updateMessageContent(id: Long, content: String) =
        chatDao.updateMessageContent(id, content)

    suspend fun updateMessageReaction(id: Long, liked: Boolean, disliked: Boolean) =
        chatDao.updateMessageReaction(id, liked, disliked)

    suspend fun deleteMessage(id: Long) = chatDao.deleteMessage(id)

    suspend fun saveNote(title: String, content: String, existingId: Long = 0): Long {
        return noteDao.insertNote(
            NoteEntity(
                id = existingId,
                title = title.ifBlank { "Untitled Note" },
                content = content,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteNote(id: Long) = noteDao.deleteNote(id)

    suspend fun saveEvent(
        title: String,
        description: String,
        dateTimeLabel: String,
        triggerAtMillis: Long,
        reminderEnabled: Boolean
    ): Long {
        return eventDao.insertEvent(
            EventEntity(
                title = title,
                description = description,
                dateTimeLabel = dateTimeLabel,
                triggerAtMillis = triggerAtMillis,
                reminderEnabled = reminderEnabled
            )
        )
    }

    suspend fun toggleEventReminder(id: Long, enabled: Boolean) =
        eventDao.setReminderEnabled(id, enabled)

    suspend fun deleteEvent(id: Long) = eventDao.deleteEvent(id)

    suspend fun replaceTrackTasks(track: String, tasks: List<LearningTaskEntity>) {
        learningDao.clearTrack(track)
        learningDao.insertTasks(tasks)
    }

    suspend fun toggleLearningTask(id: Long, completed: Boolean) =
        learningDao.setTaskCompleted(id, completed)

    suspend fun deleteLearningTask(id: Long) = learningDao.deleteTask(id)

    val isOnlineFlow: Flow<Boolean> = callbackFlow {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

        fun checkOnline(): Boolean {
            val network = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(network) ?: return false
            return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        }

        trySend(checkOnline())

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                trySend(true)
            }

            override fun onLost(network: Network) {
                trySend(checkOnline())
            }

            override fun onCapabilitiesChanged(
                network: Network,
                networkCapabilities: NetworkCapabilities
            ) {
                trySend(networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET))
            }
        }

        runCatching { cm.registerDefaultNetworkCallback(callback) }
        awaitClose {
            runCatching { cm.unregisterNetworkCallback(callback) }
        }
    }.distinctUntilChanged()
}
