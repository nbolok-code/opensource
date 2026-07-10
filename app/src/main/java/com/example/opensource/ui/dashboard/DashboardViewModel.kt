package com.example.opensource.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.opensource.data.local.entity.GoalType
import com.example.opensource.data.prefs.SessionManager
import com.example.opensource.data.repository.FitTrackRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn

data class DashboardState(
    val userName: String = "",
    val steps: Int = 0,
    val stepGoal: Int = 10000,
    val waterMl: Int = 0,
    val waterGoalMl: Int = 2000,
    val caloriesBurned: Int = 0,
    val caloriesConsumed: Int = 0,
    val workoutsThisWeek: Int = 0
)

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModel(
    repository: FitTrackRepository,
    session: SessionManager
) : ViewModel() {

    val state = session.currentUserId.flatMapLatest { userId ->
        if (userId == SessionManager.NO_USER) {
            flowOf(DashboardState())
        } else {
            combine(
                repository.observeUser(userId),
                repository.observeStepsToday(userId),
                repository.observeWaterTotalToday(userId),
                repository.observeCaloriesBurnedToday(userId),
                repository.observeCalorieIntakeToday(userId)
            ) { user, steps, water, burned, consumed ->
                DashboardPartial(user?.name ?: "", steps?.steps ?: 0, water, burned, consumed)
            }.combine(repository.observeWorkoutCountThisWeek(userId)) { partial, workouts ->
                partial to workouts
            }.combine(repository.observeGoals(userId)) { (partial, workouts), goals ->
                val stepGoal = goals.firstOrNull { it.type == GoalType.STEPS }?.target?.toInt() ?: 10000
                val waterGoal = goals.firstOrNull { it.type == GoalType.WATER }?.target?.toInt() ?: 2000
                DashboardState(
                    userName = partial.name,
                    steps = partial.steps,
                    stepGoal = stepGoal,
                    waterMl = partial.water,
                    waterGoalMl = waterGoal,
                    caloriesBurned = partial.burned,
                    caloriesConsumed = partial.consumed,
                    workoutsThisWeek = workouts
                )
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardState())

    private data class DashboardPartial(
        val name: String,
        val steps: Int,
        val water: Int,
        val burned: Int,
        val consumed: Int
    )
}