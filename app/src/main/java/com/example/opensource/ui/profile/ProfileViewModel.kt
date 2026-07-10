<<<<<<< HEAD
package com.example.opensource.ui.profile
=======
package com.example.fittrack.ui.profile
>>>>>>> main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fittrack.data.local.entity.User
import com.example.fittrack.data.prefs.SessionManager
import com.example.fittrack.data.repository.FitTrackRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileViewModel(
<<<<<<< HEAD
    private val repository: opensourceRepository,
=======
    private val repository: FitTrackRepository,
>>>>>>> main
    private val session: SessionManager
) : ViewModel() {

    val user = session.currentUserId.flatMapLatest { userId ->
        if (userId == SessionManager.NO_USER) flowOf(null)
        else repository.observeUser(userId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val darkMode = session.darkMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    fun saveProfile(name: String, age: Int, gender: String, heightCm: Float, weightKg: Float) {
        viewModelScope.launch {
            val userId = session.currentUserId.first()
            if (userId == SessionManager.NO_USER) return@launch
            val current = repository.getUser(userId) ?: return@launch
            repository.updateUser(
                current.copy(
                    name = name,
                    age = age,
                    gender = gender,
                    heightCm = heightCm,
                    weightKg = weightKg
                )
            )
        }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch { session.setDarkMode(enabled) }
    }

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            repository.logout()
            onDone()
        }
    }
}
