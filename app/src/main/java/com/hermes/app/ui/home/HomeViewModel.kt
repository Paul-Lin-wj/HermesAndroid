package com.hermes.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hermes.app.data.repository.PortRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class HomeViewModel(
    private val portRepository: PortRepository = PortRepository
) : ViewModel() {

    private val _mainUrl = MutableStateFlow("http://0.0.0.0:8787/")
    val mainUrl: StateFlow<String> = _mainUrl.asStateFlow()

    init {
        viewModelScope.launch {
            combine(portRepository.hostAddress, portRepository.mainPort) { host, port ->
                "http://$host:$port/"
            }.collect { url ->
                _mainUrl.value = url
            }
        }
    }
}
