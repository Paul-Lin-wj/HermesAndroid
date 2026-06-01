package com.hermes.app.data.repository

import com.hermes.app.data.local.preferences.PortPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PortRepository @Inject constructor(
    private val portPreferences: PortPreferences
) {
    
    val mainPort: Flow<Int> = portPreferences.mainPort
    val dashboardPort: Flow<Int> = portPreferences.dashboardPort
    val useCustomPorts: Flow<Boolean> = portPreferences.useCustomPorts
    val hostAddress: Flow<String> = portPreferences.hostAddress

    suspend fun setMainPort(port: Int) {
        portPreferences.setMainPort(port)
    }

    suspend fun setDashboardPort(port: Int) {
        portPreferences.setDashboardPort(port)
    }

    suspend fun resetToDefaults() {
        portPreferences.resetToDefaults()
    }

    suspend fun getMainUrl(): String {
        val port = mainPort.first()
        val host = hostAddress.first()
        return "http://$host:$port/"
    }

    suspend fun getDashboardUrl(): String {
        val port = dashboardPort.first()
        val host = hostAddress.first()
        return "http://$host:$port/sessions"
    }
}
