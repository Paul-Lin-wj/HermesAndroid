package com.hermes.app.ui.portconfig

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hermes.app.data.repository.PortRepository
import com.hermes.app.util.PortChecker
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PortViewModel(
    private val portRepository: PortRepository = PortRepository,
    private val portChecker: PortChecker = PortChecker
) : ViewModel() {

    val mainPort: StateFlow<Int> = portRepository.mainPort.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        8787
    )

    val dashboardPort: StateFlow<Int> = portRepository.dashboardPort.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        9119
    )

    val hostAddress: StateFlow<String> = portRepository.hostAddress.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        "0.0.0.0"
    )

    private val _isChecking = MutableStateFlow(false)
    val isChecking: StateFlow<Boolean> = _isChecking.asStateFlow()

    private val _connectionStatus = MutableStateFlow<Map<String, Boolean>>(emptyMap())
    val connectionStatus: StateFlow<Map<String, Boolean>> = _connectionStatus.asStateFlow()

    fun checkPorts() {
        viewModelScope.launch {
            _isChecking.value = true

            val host = hostAddress.value
            val main = mainPort.value
            val dashboard = dashboardPort.value

            val mainDeferred = async { portChecker.checkPort("http://$host:$main/") }
            val dashDeferred = async { portChecker.checkPort("http://$host:$dashboard/sessions") }

            val results = mapOf(
                "main" to mainDeferred.await(),
                "dashboard" to dashDeferred.await()
            )
            _connectionStatus.value = results

            _isChecking.value = false
        }
    }

    fun resetToDefaults() {
        viewModelScope.launch {
            portRepository.resetToDefaults()
        }
    }
}
