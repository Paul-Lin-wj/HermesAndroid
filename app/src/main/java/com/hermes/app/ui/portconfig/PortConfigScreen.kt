package com.hermes.app.ui.portconfig

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PortConfigScreen(
    viewModel: PortViewModel = viewModel(),
    onBack: () -> Unit
) {
    val mainPort by viewModel.mainPort.collectAsState()
    val dashboardPort by viewModel.dashboardPort.collectAsState()
    val hostAddress by viewModel.hostAddress.collectAsState()
    val isChecking by viewModel.isChecking.collectAsState()
    val connectionStatus by viewModel.connectionStatus.collectAsState()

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
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("检测中...")
                    } else {
                        Icon(Icons.Default.Refresh, null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("检测连接")
                    }
                }
            }

            if (connectionStatus.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("检测结果", style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(8.dp))

                            connectionStatus.forEach { (name, connected) ->
                                val label = when (name) {
                                    "main" -> "主服务 (Main)"
                                    "dashboard" -> "Dashboard"
                                    else -> name
                                }
                                Row(modifier = Modifier.padding(vertical = 4.dp)) {
                                    Text(
                                        text = if (connected) "● " else "○ ",
                                        color = if (connected) Color(0xFF4CAF50) else Color(0xFFF44336)
                                    )
                                    Text(
                                        text = "$label: ${if (connected) "已连接" else "未连接"}",
                                        color = if (connected) Color(0xFF4CAF50) else Color(0xFFF44336)
                                    )
                                }
                            }
                        }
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
