package com.example.opensource.ui.calories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.opensource.data.local.entity.CalorieEntry
import com.example.opensource.data.local.entity.MealType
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

data class CaloriesState(
    val consumed: Int = 0,
    val burned: Int = 0,
    val entries: List<CalorieEntry> = emptyList()
) {
    val net: Int get() = consumed - burned
}

@OptIn(ExperimentalCoroutinesApi::class)
class CaloriesViewModel(
    private val repository: FitTrackRepository,
    private val session: SessionManager
) : ViewModel() {

    val state = session.currentUserId.flatMapLatest { userId ->
        if (userId == SessionManager.NO_USER) flowOf(CaloriesState())
        else combine(
            repository.observeCalorieIntakeToday(userId),
            repository.observeCaloriesBurnedToday(userId),
            repository.observeCaloriesToday(userId)
        ) { consumed, burned, entries ->
            CaloriesState(consumed, burned, entries)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CaloriesState())

    fun addEntry(foodName: String, calories: Int, mealType: MealType) {
        viewModelScope.launch {
            val userId = session.currentUserId.first()
            if (userId == SessionManager.NO_USER) return@launch
            repository.addCalorieEntry(
                CalorieEntry(
                    userId = userId,
                    foodName = foodName,
                    calories = calories,
                    mealType = mealType
                )
            )
        }
    }

    fun deleteEntry(entry: CalorieEntry) {
        viewModelScope.launch { repository.deleteCalorieEntry(entry) }
    }
}
