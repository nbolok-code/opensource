package com.example.opensource.ui.reminders

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.opensource.data.local.entity.Reminder
import com.example.opensource.data.local.entity.ReminderType
import com.example.opensource.data.prefs.SessionManager
import com.example.opensource.data.repository.FitTrackRepository
import com.example.opensource.notifications.ReminderScheduler
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class RemindersViewModel(
    private val repository: FitTrackRepository,
    private val session: SessionManager
) : ViewModel() {

    val reminders = session.currentUserId.flatMapLatest { userId ->
        if (userId == SessionManager.NO_USER) flowOf(emptyList())
        else repository.observeReminders(userId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addReminder(context: Context, type: ReminderType, title: String, hour: Int, minute: Int) {
        viewModelScope.launch {
            val userId = session.currentUserId.first()
            if (userId == SessionManager.NO_USER) return@launch
            val reminder = Reminder(
                userId = userId,
                type = type,
                title = title,
                hour = hour,
                minute = minute,
                enabled = true
            )
            val id = repository.addReminder(reminder)
            ReminderScheduler.schedule(context, reminder.copy(id = id))
        }
    }

    fun toggle(context: Context, reminder: Reminder, enabled: Boolean) {
        viewModelScope.launch {
            val updated = reminder.copy(enabled = enabled)
            repository.updateReminder(updated)
            if (enabled) ReminderScheduler.schedule(context, updated)
            else ReminderScheduler.cancel(context, updated)
        }
    }

    fun delete(context: Context, reminder: Reminder) {
        viewModelScope.launch {
            ReminderScheduler.cancel(context, reminder)
            repository.deleteReminder(reminder)
        }
    }
}
