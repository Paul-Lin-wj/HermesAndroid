package com.hermes.app.data.repository

import com.hermes.app.data.api.ChatApiService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ChatRepository(
    private val sessionId: String? = null,
    private val apiService: ChatApiService = ChatApiService,
    private val scope: CoroutineScope = CoroutineScope(Dispatchers.Default)
) {

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _isStreaming = MutableStateFlow(false)
    val isStreaming: StateFlow<Boolean> = _isStreaming.asStateFlow()

    private val _currentStreamId = MutableStateFlow<String?>(null)
    val currentStreamId: StateFlow<String?> = _currentStreamId.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _activeSessionId = MutableStateFlow<String?>(null)
    val activeSessionId: StateFlow<String?> = _activeSessionId.asStateFlow()

    init {
        _activeSessionId.value = sessionId
    }

    fun sendMessage(
        message: String,
        model: String,
        modelProvider: String,
        profile: String = "default",
        attachments: List<ChatApiService.Attachment> = emptyList(),
        onStreamStart: (String) -> Unit = {},
        onStreamEnd: () -> Unit = {},
        onStreamError: (String) -> Unit = {}
    ) {
        scope.launch {
            try {
                _error.value = null

                // 添加用户消息
                val userMessage = ChatMessage(
                    id = System.currentTimeMillis().toString(),
                    role = "user",
                    content = message,
                    timestamp = System.currentTimeMillis()
                )
                _messages.value = _messages.value + userMessage

                // 添加空的助手消息占位符
                val assistantMessage = ChatMessage(
                    id = (System.currentTimeMillis() + 1).toString(),
                    role = "assistant",
                    content = "",
                    timestamp = System.currentTimeMillis(),
                    isStreaming = true
                )
                _messages.value = _messages.value + assistantMessage

                // 开始聊天流
                val request = ChatApiService.ChatStartRequest(
                    sessionId = _activeSessionId.value,
                    message = message,
                    model = model,
                    modelProvider = modelProvider,
                    profile = profile,
                    attachments = attachments
                )

                val result = apiService.startChat(request)

                result.onSuccess { response ->
                    _currentStreamId.value = response.streamId
                    if (_activeSessionId.value == null) {
                        _activeSessionId.value = response.streamId
                    }
                    onStreamStart(response.streamId)

                    _isStreaming.value = true

                    // 监听流式响应
                    apiService.listenToStream(response.streamId)
                        .catch { e ->
                            _error.value = "Stream error: ${e.message}"
                            onStreamError(e.message ?: "Unknown error")
                            _isStreaming.value = false
                            markLastMessageComplete()
                        }
                        .collect { event ->
                            when (event) {
                                is ChatApiService.StreamEvent.Content -> {
                                    val contentEvent = event as ChatApiService.StreamEvent.Content
                                    updateLastAssistantMessage(contentEvent.content)
                                }
                                is ChatApiService.StreamEvent.Thinking -> {
                                    // 可选：显示思考过程
                                }
                                is ChatApiService.StreamEvent.ToolCall -> {
                                    // 可选：显示工具调用
                                }
                                is ChatApiService.StreamEvent.Error -> {
                                    val errorEvent = event as ChatApiService.StreamEvent.Error
                                    _error.value = errorEvent.message
                                    onStreamError(errorEvent.message)
                                    _isStreaming.value = false
                                    markLastMessageComplete()
                                }
                                is ChatApiService.StreamEvent.Done -> {
                                    _isStreaming.value = false
                                    markLastMessageComplete()
                                    onStreamEnd()
                                }
                                is ChatApiService.StreamEvent.Closed -> {
                                    _isStreaming.value = false
                                    if (_messages.value.lastOrNull()?.isStreaming == true) {
                                        markLastMessageComplete()
                                    }
                                }
                            }
                        }
                }.onFailure { e ->
                    _error.value = e.message ?: "Failed to start chat"
                    onStreamError(e.message ?: "Unknown error")
                    _isStreaming.value = false
                    markLastMessageComplete()
                }

            } catch (e: Exception) {
                _error.value = e.message ?: "Unexpected error"
                onStreamError(e.message ?: "Unknown error")
                _isStreaming.value = false
                markLastMessageComplete()
            }
        }
    }

    fun cancelStream() {
        scope.launch {
            _currentStreamId.value?.let { streamId ->
                apiService.cancelStream(streamId)
                _isStreaming.value = false
                markLastMessageComplete()
            }
        }
    }

    suspend fun loadSessionMessages(sessionId: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val result = apiService.getSession(sessionId)
            result.onSuccess { sessionData ->
                _activeSessionId.value = sessionData.sessionId
                _messages.value = sessionData.messages.map { msg ->
                    ChatMessage(
                        id = (msg.timestamp).toString(),
                        role = msg.role,
                        content = msg.content,
                        timestamp = msg.timestamp
                    )
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun clearMessages() {
        _messages.value = emptyList()
        _activeSessionId.value = null
    }

    private fun updateLastAssistantMessage(content: String) {
        val currentMessages = _messages.value.toMutableList()
        val lastIndex = currentMessages.indexOfLast { it.role == "assistant" && it.isStreaming }
        if (lastIndex >= 0) {
            currentMessages[lastIndex] = currentMessages[lastIndex].copy(
                content = currentMessages[lastIndex].content + content
            )
            _messages.value = currentMessages
        }
    }

    private fun markLastMessageComplete() {
        val currentMessages = _messages.value.toMutableList()
        val lastIndex = currentMessages.indexOfLast { it.isStreaming }
        if (lastIndex >= 0) {
            currentMessages[lastIndex] = currentMessages[lastIndex].copy(
                isStreaming = false
            )
            _messages.value = currentMessages
        }
    }

    data class ChatMessage(
        val id: String,
        val role: String,
        val content: String,
        val timestamp: Long,
        val isStreaming: Boolean = false,
        val attachments: List<String> = emptyList()
    )
}
