package com.hermes.app.ui.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hermes.app.data.repository.ChatRepository
import com.hermes.app.data.repository.SessionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.GlobalScope

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NativeChatScreen(
    sessionId: String? = null,
    onBack: () -> Unit = {}
) {
    val viewModel: NativeChatViewModel = viewModel()
    val messages by viewModel.messages.collectAsState()
    val isStreaming by viewModel.isStreaming.collectAsState()
    val error by viewModel.error.collectAsState()
    val currentModel by viewModel.currentModel.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val listState = rememberLazyListState()

    LaunchedEffect(sessionId) {
        if (sessionId != null && sessionId != "new") {
            viewModel.loadSession(sessionId)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Hermes Chat") },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                },
                actions = {
                    var showModelMenu by remember { mutableStateOf(false) }

                    Box {
                        IconButton(onClick = { showModelMenu = true }) {
                            Icon(Icons.Default.Psychology, "Model")
                        }
                        DropdownMenu(
                            expanded = showModelMenu,
                            onDismissRequest = { showModelMenu = false }
                        ) {
                            Text(
                                text = "Current: $currentModel",
                                modifier = Modifier.padding(16.dp),
                                style = MaterialTheme.typography.bodySmall
                            )
                            Divider()
                            DropdownMenuItem(
                                text = { Text("MiniMax-M2.5") },
                                onClick = {
                                    viewModel.setModel("MiniMax-M2.5")
                                    showModelMenu = false
                                }
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            error?.let {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Text(
                        text = it,
                        modifier = Modifier.padding(8.dp),
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }

            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                    Text(
                        text = "Loading...",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(messages) { message ->
                    MessageBubble(
                        message = message,
                        isStreaming = message.isStreaming && isStreaming
                    )
                }
            }

            ChatInputBar(
                onSendMessage = { text ->
                    viewModel.sendMessage(text)
                },
                isStreaming = isStreaming,
                onCancelStream = { viewModel.cancelStream() }
            )
        }
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            launch {
                listState.animateScrollToItem(messages.size - 1)
            }
        }
    }
}

@Composable
private fun MessageBubble(
    message: ChatRepository.ChatMessage,
    isStreaming: Boolean
) {
    val isUser = message.role == "user"

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(
                    if (isUser)
                        MaterialTheme.colorScheme.primaryContainer
                    else
                        MaterialTheme.colorScheme.secondaryContainer
                )
                .padding(12.dp)
                .widthIn(max = 280.dp)
        ) {
            Column {
                Text(
                    text = message.content.ifEmpty { if (isStreaming) "..." else "(empty)" },
                    style = MaterialTheme.typography.bodyMedium
                )

                if (isStreaming && message.content.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Start
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "thinking...",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChatInputBar(
    onSendMessage: (String) -> Unit,
    isStreaming: Boolean,
    onCancelStream: () -> Unit
) {
    var text by remember { mutableStateOf("") }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = { /* TODO: 添加附件 */ },
            modifier = Modifier.size(40.dp)
        ) {
            Icon(Icons.Default.AttachFile, "Attach file")
        }

        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            modifier = Modifier.weight(1f),
            placeholder = { Text("Message Hermes...") },
            maxLines = 4,
            shape = RoundedCornerShape(24.dp)
        )

        if (isStreaming) {
            IconButton(
                onClick = onCancelStream,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(Icons.Default.Stop, "Stop")
            }
        } else {
            IconButton(
                onClick = {
                    if (text.isNotBlank()) {
                        onSendMessage(text.trim())
                        text = ""
                    }
                },
                modifier = Modifier.size(48.dp),
                enabled = text.isNotBlank()
            ) {
                Icon(Icons.Default.Send, "Send")
            }
        }
    }
}

class NativeChatViewModel(
    private val chatRepository: ChatRepository = ChatRepository(),
    private val sessionRepository: SessionRepository = SessionRepository
) : androidx.lifecycle.ViewModel() {

    private val _currentModel = MutableStateFlow("MiniMax-M2.5")
    val currentModel: StateFlow<String> = _currentModel.asStateFlow()

    val messages = chatRepository.messages
    val isStreaming = chatRepository.isStreaming
    val error = chatRepository.error

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun loadSession(sessionId: String) {
        GlobalScope.launch {
            _isLoading.value = true
            val result = chatRepository.loadSessionMessages(sessionId)
            // Error is handled in the repository's error StateFlow
            _isLoading.value = false
        }
    }

    fun sendMessage(message: String) {
        chatRepository.sendMessage(
            message = message,
            model = _currentModel.value,
            modelProvider = "custom:scnet",
            profile = "default"
        )
    }

    fun cancelStream() {
        chatRepository.cancelStream()
    }

    fun setModel(model: String) {
        _currentModel.value = model
    }
}
