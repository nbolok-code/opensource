<<<<<<< HEAD
package com.example.opensource.ui.goals
=======
package com.example.fittrack.ui.goals
>>>>>>> main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fittrack.data.local.entity.Goal
import com.example.fittrack.data.local.entity.GoalPeriod
import com.example.fittrack.data.local.entity.GoalType
import com.example.fittrack.data.prefs.SessionManager
import com.example.fittrack.data.repository.FitTrackRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class GoalsViewModel(
<<<<<<< HEAD
    private val repository: opensourceRepository,
=======
    private val repository: FitTrackRepository,
>>>>>>> main
    private val session: SessionManager
) : ViewModel() {

    val goals = session.currentUserId.flatMapLatest { userId ->
        if (userId == SessionManager.NO_USER) flowOf(emptyList())
        else repository.observeGoals(userId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun saveGoal(type: GoalType, target: Float, period: GoalPeriod) {
        viewModelScope.launch {
            val userId = session.currentUserId.first()
            if (userId == SessionManager.NO_USER) return@launch
            repository.saveGoal(Goal(userId = userId, type = type, target = target, period = period))
        }
    }

    fun deleteGoal(goal: Goal) {
        viewModelScope.launch { repository.deleteGoal(goal) }
    }
}
