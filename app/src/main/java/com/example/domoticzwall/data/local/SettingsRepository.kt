package com.example.domoticzwall.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "domoticz_settings")

data class DomoticzConfig(
    val host: String = "",
    val port: String = "8080",
    val username: String = "",
    val password: String = ""
) {
    val isConfigured: Boolean get() = host.isNotBlank() && port.isNotBlank()
}

class SettingsRepository(private val context: Context) {

    private object Keys {
        val HOST = stringPreferencesKey("host")
        val PORT = stringPreferencesKey("port")
        val USERNAME = stringPreferencesKey("username")
        val PASSWORD = stringPreferencesKey("password")
    }

    val configFlow: Flow<DomoticzConfig> = context.dataStore.data.map { prefs ->
        DomoticzConfig(
            host = prefs[Keys.HOST] ?: "",
            port = prefs[Keys.PORT] ?: "8080",
            username = prefs[Keys.USERNAME] ?: "",
            password = prefs[Keys.PASSWORD] ?: ""
        )
    }

    suspend fun saveConfig(config: DomoticzConfig) {
        context.dataStore.edit { prefs ->
            prefs[Keys.HOST] = config.host.trim()
            prefs[Keys.PORT] = config.port.trim()
            prefs[Keys.USERNAME] = config.username.trim()
            prefs[Keys.PASSWORD] = config.password
        }
    }
}
