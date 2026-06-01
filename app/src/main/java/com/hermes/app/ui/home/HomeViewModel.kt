package com.hermes.app.ui.home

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
class HomeViewModel @Inject constructor(
    private val portRepository: PortRepository
) : ViewModel() {
    
    private val _mainUrl = MutableStateFlow("http://0.0.0.0:8787/")
    val mainUrl: StateFlow<String> = _mainUrl.asStateFlow()

    init {
        viewModelScope.launch {
            portRepository.hostAddress.collect { host ->
                val port = portRepository.mainPort
                kotlinx.coroutines.runBlocking {
                    _mainUrl.value = "http://$host:${port.first()}/"
                }
            }
        }
        
        viewModelScope.launch {
            portRepository.mainPort.collect { port ->
                val host = portRepository.hostAddress
                kotlinx.coroutines.runBlocking {
                    _mainUrl.value = "http://${host.first()}:$port/"
                }
            }
        }
    }
}
