package com.hermes.app.ui.portconfig

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PortConfigScreen(
    viewModel: PortViewModel = hiltViewModel(),
    onBack: () -> Unit
) {
    val mainPort by viewModel.mainPort.collectAsState()
    val dashboardPort by viewModel.dashboardPort.collectAsState()
    val hostAddress by viewModel.hostAddress.collectAsState()
    val isChecking by viewModel.isChecking.collectAsState()
    val connectionStatus by viewModel.connectionStatus.collectAsState()

    var showEditDialog by remember { mutableStateOf(false) }
    var tempMainPort by remember { mutableIntStateOf(mainPort) }
    var tempDashboardPort by remember { mutableIntStateOf(dashboardPort) }
    var tempHostAddress by remember { mutableStateOf(hostAddress) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("端口配置") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, "返回")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp)
        ) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("当前配置", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("主机: $hostAddress")
                        Text("主端口: $mainPort")
                        Text("Dashboard 端口: $dashboardPort")
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { viewModel.checkPorts() },
                    enabled = !isChecking,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (isChecking) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp))
                        Text("检测中...")
                    } else {
                        Icon(Icons.Default.Refresh, null)
                        Text("检测连接")
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedButton(
                    onClick = { viewModel.resetToDefaults() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("重置为默认值")
                }
            }
        }
    }
}
