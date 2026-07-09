package com.example.opensource.ui.water

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.opensource.data.local.entity.Goal
import com.example.opensource.data.local.entity.GoalType
import com.example.opensource.data.local.entity.WaterLog
import com.example.opensource.data.prefs.SessionManager
import com.example.opensource.data.repository.FitTrackRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class WaterState(
    val total: Int = 0,
    val goal: Int = 2000,
    val logs: List<WaterLog> = emptyList()
)

@OptIn(ExperimentalCoroutinesApi::class)
class WaterViewModel(
    private val repository: FitTrackRepository,
    private val session: SessionManager
) : ViewModel() {

    val state = session.currentUserId.flatMapLatest { userId ->
        if (userId == SessionManager.NO_USER) flowOf(WaterState())
        else combine(
            repository.observeWaterTotalToday(userId),
            repository.observeWaterToday(userId),
            repository.observeGoals(userId)
        ) { total, logs, goals ->
            val goal = goals.firstOrNull { it.type == GoalType.WATER }?.target?.toInt() ?: 2000
            WaterState(total, goal, logs)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), WaterState())

    fun addWater(amountMl: Int) {
        viewModelScope.launch {
            val userId = session.currentUserId.first()
            if (userId == SessionManager.NO_USER) return@launch
            repository.addWater(WaterLog(userId = userId, amountMl = amountMl))
        }
    }

    fun deleteWater(log: WaterLog) {
        viewModelScope.launch { repository.deleteWater(log) }
    }

    fun setGoal(goalMl: Int) {
        viewModelScope.launch {
            val userId = session.currentUserId.first()
            if (userId == SessionManager.NO_USER) return@launch
            repository.saveGoal(Goal(userId = userId, type = GoalType.WATER, target = goalMl.toFloat()))
        }
    }
}
