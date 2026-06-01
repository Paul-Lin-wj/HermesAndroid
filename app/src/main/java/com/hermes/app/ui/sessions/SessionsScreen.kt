package com.hermes.app.ui.sessions

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SessionsScreen(
    viewModel: SessionsViewModel = hiltViewModel()
) {
    val dashboardUrl by viewModel.dashboardUrl.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("会话管理") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) {
        Text("Sessions Screen - URL: $dashboardUrl\n将在此处加载 WebView")
    }
}
