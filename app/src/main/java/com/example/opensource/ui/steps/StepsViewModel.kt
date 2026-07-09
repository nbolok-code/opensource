package com.example.opensource.ui.steps

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.opensource.data.local.entity.Goal
import com.example.opensource.data.local.entity.GoalType
import com.example.opensource.data.prefs.SessionManager
import com.example.opensource.data.repository.FitTrackRepository
import com.example.opensource.sensor.StepCounter
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class StepsState(
    val steps: Int = 0,
    val goal: Int = 10000,
    val sensorAvailable: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
class StepsViewModel(
    private val repository: FitTrackRepository,
    private val session: SessionManager,
    private val stepCounter: StepCounter
) : ViewModel() {

    val state = session.currentUserId.flatMapLatest { userId ->
        if (userId == SessionManager.NO_USER) flowOf(StepsState())
        else combine(
            repository.observeStepsToday(userId),
            repository.observeGoals(userId)
        ) { record, goals ->
            val goal = goals.firstOrNull { it.type == GoalType.STEPS }?.target?.toInt() ?: 10000
            StepsState(record?.steps ?: 0, goal, stepCounter.isAvailable)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StepsState())

    init {
        observeSensor()
    }

    private fun observeSensor() {
        if (!stepCounter.isAvailable) return
        viewModelScope.launch {
            val userId = session.currentUserId.first()
            if (userId == SessionManager.NO_USER) return@launch
            val base = repository.getStepsForDay(userId, com.example.opensource.utils.DateUtils.dayKey())?.steps ?: 0
            stepCounter.stepsSinceStart().collect { delta ->
                repository.setSteps(userId, base + delta)
            }
        }
    }

    fun addSteps(delta: Int) {
        viewModelScope.launch {
            val userId = session.currentUserId.first()
            if (userId == SessionManager.NO_USER) return@launch
            repository.addSteps(userId, delta)
        }
    }

    fun setGoal(goal: Int) {
        viewModelScope.launch {
            val userId = session.currentUserId.first()
            if (userId == SessionManager.NO_USER) return@launch
            repository.saveGoal(Goal(userId = userId, type = GoalType.STEPS, target = goal.toFloat()))
        }
    }
}
