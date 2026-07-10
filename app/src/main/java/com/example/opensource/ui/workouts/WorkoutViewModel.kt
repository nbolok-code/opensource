package com.example.opensource.ui.workouts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.opensource.data.local.entity.Workout
import com.example.opensource.data.local.entity.WorkoutType
import com.example.opensource.data.prefs.SessionManager
import com.example.opensource.data.repository.FitTrackRepository
import com.example.opensource.domain.HealthCalculators
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class WorkoutsViewModel(
    private val repository: FitTrackRepository,
    private val session: SessionManager
) : ViewModel() {

    val workouts = session.currentUserId.flatMapLatest { userId ->
        if (userId == SessionManager.NO_USER) flowOf(emptyList())
        else repository.observeWorkouts(userId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun estimateCalories(type: WorkoutType, durationMin: Int, weightKg: Float): Int =
        HealthCalculators.caloriesBurned(type, durationMin, weightKg)

    fun addWorkout(
        type: WorkoutType,
        durationMin: Int,
        distanceKm: Float,
        notes: String,
        onDone: () -> Unit
    ) {
        viewModelScope.launch {
            val userId = session.currentUserId.first()
            if (userId == SessionManager.NO_USER) return@launch
            val user = repository.getUser(userId)
            val calories = HealthCalculators.caloriesBurned(type, durationMin, user?.weightKg ?: 0f)
            repository.addWorkout(
                Workout(
                    userId = userId,
                    type = type,
                    durationMin = durationMin,
                    distanceKm = distanceKm,
                    caloriesBurned = calories,
                    notes = notes
                )
            )
            onDone()
        }
    }

    fun deleteWorkout(workout: Workout) {
        viewModelScope.launch { repository.deleteWorkout(workout) }
    }
}