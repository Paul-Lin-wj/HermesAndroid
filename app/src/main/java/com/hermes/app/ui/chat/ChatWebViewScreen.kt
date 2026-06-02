package com.hermes.app.ui.chat

import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewModelScope
import com.hermes.app.data.repository.PortRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatWebViewScreen(
    sessionId: String? = null,
    onBack: (() -> Unit)? = null
) {
    val viewModel: ChatViewModel = viewModel()
    val webViewState by viewModel.webViewState.collectAsState()

    LaunchedEffect(sessionId) {
        if (sessionId == "new") {
            viewModel.loadMainPage()
        } else if (sessionId != null) {
            viewModel.loadSession(sessionId)
        } else {
            viewModel.loadMainPage()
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
                    if (onBack != null) {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = "Back"
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        AndroidView(
            factory = { context ->
                WebView(context).apply {
                    webViewClient = HermesWebViewClient()
                    settings.apply {
                        javaScriptEnabled = true
                        domStorageEnabled = true
                        databaseEnabled = true
                        cacheMode = android.webkit.WebSettings.LOAD_DEFAULT
                        mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                        setSupportZoom(true)
                        builtInZoomControls = false
                        displayZoomControls = false
                    }
                }
            },
            update = { webView ->
                val targetUrl = webViewState.targetUrl
                val currentUrl = webView.url

                if (targetUrl != null && targetUrl != currentUrl) {
                    webView.loadUrl(targetUrl)
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        )
    }
}

private class HermesWebViewClient : WebViewClient() {
    override fun onPageFinished(view: WebView?, url: String?) {
        super.onPageFinished(view, url)
        view?.evaluateJavascript("""
            (function() {
                try {
                    const hamburger = document.querySelector('.app-titlebar-hamburger');
                    if (hamburger) hamburger.style.display = 'none';

                    const appTitlebar = document.querySelector('.app-titlebar');
                    if (appTitlebar) appTitlebar.style.display = 'none';

                    const layout = document.querySelector('.layout');
                    if (layout) {
                        layout.style.marginTop = '0';
                        layout.style.height = '100vh';
                    }
                } catch(e) {
                    console.log('Style injection error:', e);
                }
            })();
        """) { }
    }
}

class ChatViewModel : ViewModel() {

    private val _webViewState = MutableStateFlow(WebViewState())
    val webViewState: StateFlow<WebViewState> = _webViewState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                PortRepository.hostAddress,
                PortRepository.mainPort
            ) { host, port ->
                "http://$host:$port/"
            }.collect { baseUrl ->
                if (_webViewState.value.targetUrl == null) {
                    _webViewState.value = WebViewState(targetUrl = baseUrl)
                }
            }
        }
    }

    fun loadMainPage() {
        viewModelScope.launch {
            val baseUrl = combine(
                PortRepository.hostAddress,
                PortRepository.mainPort
            ) { host, port ->
                "http://$host:$port/"
            }.first()
            _webViewState.value = WebViewState(targetUrl = baseUrl)
        }
    }

    fun loadSession(sessionId: String) {
        viewModelScope.launch {
            val sessionUrl = combine(
                PortRepository.hostAddress,
                PortRepository.mainPort
            ) { host, port ->
                "http://$host:$port/session/$sessionId"
            }.first()
            _webViewState.value = WebViewState(targetUrl = sessionUrl)
        }
    }
}

data class WebViewState(
    val targetUrl: String? = null
)
