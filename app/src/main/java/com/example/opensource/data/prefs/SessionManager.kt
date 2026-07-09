package com.example.opensource.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "fittrack_prefs")

class SessionManager(context: Context) {
    private val dataStore = context.dataStore

    companion object {
        const val NO_USER = -1L
        private val CURRENT_USER_ID = longPreferencesKey("current_user_id")
        private val DARK_MODE = booleanPreferencesKey("dark_mode")
    }

    val currentUserId: Flow<Long> = dataStore.data.map { preferences ->
        preferences[CURRENT_USER_ID] ?: NO_USER
    }

    val darkMode: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[DARK_MODE] ?: false
    }

    suspend fun setCurrentUserId(userId: Long) {
        dataStore.edit { preferences ->
            preferences[CURRENT_USER_ID] = userId
        }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[DARK_MODE] = enabled
        }
    }

    suspend fun clearSession() {
        dataStore.edit { preferences ->
            preferences.clear()
        }
    }
}
