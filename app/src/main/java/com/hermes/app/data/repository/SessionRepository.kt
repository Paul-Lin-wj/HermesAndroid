package com.hermes.app.data.repository

import com.hermes.app.data.api.HermesApiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object SessionRepository {
    private val _sessions = MutableStateFlow<List<SessionData>>(emptyList())
    val sessions: StateFlow<List<SessionData>> = _sessions.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    suspend fun loadSessions() {
        _isLoading.value = true
        _error.value = null

        val result = HermesApiService.getSessions()
        result.onSuccess { apiSessions ->
            _sessions.value = apiSessions.map { it.toSessionData() }
        }.onFailure { e ->
            _error.value = e.message ?: "Unknown error"
        }

        _isLoading.value = false
    }

    suspend fun deleteSession(sessionId: String) {
        val result = HermesApiService.deleteSession(sessionId)
        result.onSuccess {
            // 刷新列表
            loadSessions()
        }.onFailure { e ->
            _error.value = e.message ?: "Failed to delete session"
        }
    }

    fun getSessionById(id: String): SessionData? {
        return _sessions.value.find { it.id == id }
    }

    private fun HermesApiService.SessionData.toSessionData() = SessionData(
        id = id,
        title = title.ifEmpty { "Untitled" },
        workspace = workspace,
        model = model,
        messageCount = messageCount,
        createdAt = createdAt,
        updatedAt = updatedAt,
        pinned = pinned,
        archived = archived,
        profile = profile,
        displayDate = formatTimestamp(updatedAt),
        displayModel = formatModel(model, provider = profile)
    )

    private fun formatTimestamp(timestamp: Long): String {
        if (timestamp == 0L) return ""

        val seconds = timestamp.toLong().let {
            if (it > 10000000000) it / 1000000 else it
        }

        val date = Date(seconds * 1000)
        val now = Date()
        val diffMillis = now.time - date.time
        val diffDays = diffMillis / (24 * 60 * 60 * 1000)

        return when {
            diffDays == 0L -> "Today"
            diffDays == 1L -> "Yesterday"
            diffDays < 7L -> "$diffDays days ago"
            else -> SimpleDateFormat("MMM dd", Locale.getDefault()).format(date)
        }
    }

    private fun formatModel(model: String, provider: String): String {
        return if (model.length > 20) "${model.take(20)}..." else model
    }

    data class SessionData(
        val id: String,
        val title: String,
        val workspace: String,
        val model: String,
        val messageCount: Int,
        val createdAt: Long,
        val updatedAt: Long,
        val pinned: Boolean,
        val archived: Boolean,
        val profile: String,
        val displayDate: String,
        val displayModel: String
    )
}
