package com.hermes.app.ui.sessions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hermes.app.data.repository.PortRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SessionsViewModel @Inject constructor(
    private val portRepository: PortRepository
) : ViewModel() {
    
    private val _dashboardUrl = MutableStateFlow("http://0.0.0.0:9119/sessions")
    val dashboardUrl: StateFlow<String> = _dashboardUrl.asStateFlow()

    init {
        viewModelScope.launch {
            portRepository.hostAddress.collect { host ->
                val port = portRepository.dashboardPort
                kotlinx.coroutines.runBlocking {
                    _dashboardUrl.value = "http://$host:${port.first()}/sessions"
                }
            }
        }
        
        viewModelScope.launch {
            portRepository.dashboardPort.collect { port ->
                val host = portRepository.hostAddress
                kotlinx.coroutines.runBlocking {
                    _dashboardUrl.value = "http://${host.first()}:$port/sessions"
                }
            }
        }
    }
}
