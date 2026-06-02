package com.hermes.app.ui.sessions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hermes.app.data.repository.PortRepository
import com.hermes.app.data.repository.SessionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class SessionsViewModel(
    private val portRepository: PortRepository = PortRepository,
    private val sessionRepository: SessionRepository = SessionRepository
) : ViewModel() {

    private val _dashboardUrl = MutableStateFlow("http://0.0.0.0:9119/sessions")
    val dashboardUrl: StateFlow<String> = _dashboardUrl.asStateFlow()
    val sessions = sessionRepository.sessions

    init {
        viewModelScope.launch {
            combine(portRepository.hostAddress, portRepository.dashboardPort) { host, port ->
                "http://$host:$port/sessions"
            }.collect { url ->
                _dashboardUrl.value = url
            }
        }
    }
}
