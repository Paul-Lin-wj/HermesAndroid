package com.hermes.app.data.local.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.portDataStore by preferencesDataStore("port_settings")

@Singleton
class PortPreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val dataStore: DataStore<Preferences> = context.portDataStore

    private val mainPortKey = intPreferencesKey("main_port")
    private val dashboardPortKey = intPreferencesKey("dashboard_port")
    private val useCustomPortsKey = booleanPreferencesKey("use_custom_ports")
    private val hostAddressKey = stringPreferencesKey("host_address")

    val mainPort: Flow<Int> = dataStore.data.map { preferences ->
        preferences[mainPortKey] ?: 8787
    }

    val dashboardPort: Flow<Int> = dataStore.data.map { preferences ->
        preferences[dashboardPortKey] ?: 9119
    }

    val useCustomPorts: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[useCustomPortsKey] ?: false
    }

    val hostAddress: Flow<String> = dataStore.data.map { preferences ->
        preferences[hostAddressKey] ?: "0.0.0.0"
    }

    suspend fun setMainPort(port: Int) {
        dataStore.edit { preferences ->
            preferences[mainPortKey] = port
        }
    }

    suspend fun setDashboardPort(port: Int) {
        dataStore.edit { preferences ->
            preferences[dashboardPortKey] = port
        }
    }

    suspend fun resetToDefaults() {
        dataStore.edit { preferences ->
            preferences[mainPortKey] = 8787
            preferences[dashboardPortKey] = 9119
            preferences[useCustomPortsKey] = false
            preferences[hostAddressKey] = "0.0.0.0"
        }
    }
}
