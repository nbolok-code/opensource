package com.example.opensource.ui.progress

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.opensource.data.local.entity.Workout
import com.example.opensource.data.prefs.SessionManager
import com.example.opensource.data.repository.FitTrackRepository
import com.example.opensource.ui.components.BarChartItem
import com.example.opensource.util.DateUtils
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn

data class ProgressState(
    val workoutBars: List<BarChartItem> = emptyList(),
    val caloriesBars: List<BarChartItem> = emptyList(),
    val stepBars: List<BarChartItem> = emptyList(),
    val totalWorkouts: Int = 0,
    val totalCalories: Int = 0,
    val totalDistanceKm: Float = 0f,
    val totalMinutes: Int = 0
)

@OptIn(ExperimentalCoroutinesApi::class)
class ProgressViewModel(
    repository: FitTrackRepository,
    session: SessionManager
) : ViewModel() {

    val state = session.currentUserId.flatMapLatest { userId ->
        if (userId == SessionManager.NO_USER) {
            flowOf(ProgressState())
        } else {
            val start = DateUtils.startOfDayBefore(6)
            val end = DateUtils.endOfToday()
            combine(
                repository.observeWorkoutsBetween(userId, start, end),
                repository.observeRecentSteps(userId, 7)
            ) { workouts, steps ->
                buildState(workouts, steps)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ProgressState())

    private fun buildState(
        workouts: List<Workout>,
        steps: List<com.example.opensource.data.local.entity.StepRecord>
    ): ProgressState {
        val days = (6 downTo 0).map { DateUtils.startOfDayBefore(it) }

        val workoutBars = days.map { dayStart ->
            val dayEnd = dayStart + DateUtils.DAY_MS
            val count = workouts.count { it.date in dayStart until dayEnd }
            BarChartItem(DateUtils.weekday(dayStart), count.toFloat())
        }
        val caloriesBars = days.map { dayStart ->
            val dayEnd = dayStart + DateUtils.DAY_MS
            val cals = workouts.filter { it.date in dayStart until dayEnd }.sumOf { it.caloriesBurned }
            BarChartItem(DateUtils.weekday(dayStart), cals.toFloat())
        }
        val stepsByDay = steps.associateBy { it.day }
        val stepBars = days.map { dayStart ->
            val key = DateUtils.dayKey(dayStart)
            BarChartItem(DateUtils.weekday(dayStart), (stepsByDay[key]?.steps ?: 0).toFloat())
        }

        return ProgressState(
            workoutBars = workoutBars,
            caloriesBars = caloriesBars,
            stepBars = stepBars,
            totalWorkouts = workouts.size,
            totalCalories = workouts.sumOf { it.caloriesBurned },
            totalDistanceKm = workouts.fold(0f) { acc, w -> acc + w.distanceKm },
            totalMinutes = workouts.sumOf { it.durationMin }
        )
    }
}
