package com.example.fittrack.ui.bmi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fittrack.data.prefs.SessionManager
import com.example.fittrack.data.repository.FitTrackRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class BmiState(
    val heightCm: Float = 0f,
    val weightKg: Float = 0f
)

@OptIn(ExperimentalCoroutinesApi::class)
class BmiViewModel(
    private val repository: FitTrackRepository,
    private val session: SessionManager
) : ViewModel() {

    val state = session.currentUserId.flatMapLatest { userId ->
        if (userId == SessionManager.NO_USER) flowOf(BmiState())
        else repository.observeUser(userId).map { user ->
            BmiState(user?.heightCm ?: 0f, user?.weightKg ?: 0f)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), BmiState())

    fun save(heightCm: Float, weightKg: Float) {
        viewModelScope.launch {
            val userId = session.currentUserId.first()
            if (userId == SessionManager.NO_USER) return@launch
            val user = repository.getUser(userId) ?: return@launch
            repository.updateUser(user.copy(heightCm = heightCm, weightKg = weightKg))
        }
    }
}
