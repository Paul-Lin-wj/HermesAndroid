package com.hermes.app.data.repository

import com.hermes.app.data.local.preferences.PortPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

object PortRepository {

    val mainPort: Flow<Int> = PortPreferences.mainPort
    val dashboardPort: Flow<Int> = PortPreferences.dashboardPort
    val useCustomPorts: Flow<Boolean> = PortPreferences.useCustomPorts
    val hostAddress: Flow<String> = PortPreferences.hostAddress

    suspend fun setMainPort(port: Int) {
        PortPreferences.setMainPort(port)
    }

    suspend fun setDashboardPort(port: Int) {
        PortPreferences.setDashboardPort(port)
    }

    suspend fun resetToDefaults() {
        PortPreferences.resetToDefaults()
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
