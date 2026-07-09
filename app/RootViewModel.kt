package com.example.fittrack.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fittrack.data.prefs.SessionManager
import kotlinx.coroutines.launch

class RootViewModel(private val session: SessionManager) : ViewModel() {
    val currentUserId = session.currentUserId
    val darkMode = session.darkMode

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch { session.setDarkMode(enabled) }
    }
}
