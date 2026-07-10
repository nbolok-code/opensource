package com.example.opensource.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateUtils {
    private val dayKeyFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val timeFormat = SimpleDateFormat("HH:mm", Locale.US)
    private val dateFormat = SimpleDateFormat("MMM d, yyyy", Locale.US)
    private val dateTimeFormat = SimpleDateFormat("MMM d, HH:mm", Locale.US)
    private val weekdayFormat = SimpleDateFormat("EEE", Locale.US)

    fun dayKey(time: Long = System.currentTimeMillis()): String = dayKeyFormat.format(Date(time))

    fun formatTime(hour: Int, minute: Int): String =
        String.format(Locale.US, "%02d:%02d", hour, minute)

    fun formatDate(time: Long): String = dateFormat.format(Date(time))

    fun formatDateTime(time: Long): String = dateTimeFormat.format(Date(time))

    fun weekday(time: Long): String = weekdayFormat.format(Date(time))

    fun startOfToday(): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    fun endOfToday(): Long = startOfToday() + DAY_MS - 1

    fun startOfDayBefore(daysAgo: Int): Long = startOfToday() - daysAgo * DAY_MS

    fun startOfWeek(): Long {
        val cal = Calendar.getInstance()
        cal.timeInMillis = startOfToday()
        cal.firstDayOfWeek = Calendar.MONDAY
        cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        return cal.timeInMillis
    }

    const val DAY_MS = 24L * 60 * 60 * 1000
}