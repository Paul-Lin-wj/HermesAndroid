package com.hermes.app.ui.portconfig

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hermes.app.data.repository.PortRepository
import com.hermes.app.util.PortChecker
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import javax.inject.Inject

@HiltViewModel
class PortViewModel @Inject constructor(
    private val portRepository: PortRepository,
    private val portChecker: PortChecker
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
            
            val results = mapOf(
                "main" to portChecker.checkPort("http://$host:$main/"),
                "dashboard" to portChecker.checkPort("http://$host:$dashboard/sessions")
            )
            _connectionStatus.value = results
            
            _isChecking.value = false
        }
    }

    fun updatePorts(main: Int, dashboard: Int) {
        viewModelScope.launch {
            portRepository.setMainPort(main)
            portRepository.setDashboardPort(dashboard)
        }
    }

    fun updateHostAddress(address: String) {
        viewModelScope.launch {
            // Store in DataStore - for simplicity skip for now
        }
    }

    fun resetToDefaults() {
        viewModelScope.launch {
            portRepository.resetToDefaults()
        }
    }
}
