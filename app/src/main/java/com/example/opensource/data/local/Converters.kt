package com.example.opensource.data.local

import androidx.room.TypeConverter
import com.example.opensource.data.local.entity.MealType
import com.example.opensource.data.local.entity.ReminderType
import com.example.opensource.data.local.entity.WorkoutType
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class Converters {
    companion object {
        private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE
        private val timeFormatter = DateTimeFormatter.ISO_LOCAL_TIME
    }

    @TypeConverter
    fun fromLocalDate(date: LocalDate?): String? = date?.format(dateFormatter)

    @TypeConverter
    fun toLocalDate(dateString: String?): LocalDate? = 
        dateString?.let { LocalDate.parse(it, dateFormatter) }

    @TypeConverter
    fun fromLocalTime(time: LocalTime?): String? = time?.format(timeFormatter)

    @TypeConverter
    fun toLocalTime(timeString: String?): LocalTime? = 
        timeString?.let { LocalTime.parse(it, timeFormatter) }

    @TypeConverter
    fun fromWorkoutType(type: WorkoutType?): String? = type?.name

    @TypeConverter
    fun toWorkoutType(typeName: String?): WorkoutType? = 
        typeName?.let { WorkoutType.valueOf(it) }

    @TypeConverter
    fun fromMealType(type: MealType?): String? = type?.name

    @TypeConverter
    fun toMealType(typeName: String?): MealType? = 
        typeName?.let { MealType.valueOf(it) }

    @TypeConverter
    fun fromReminderType(type: ReminderType?): String? = type?.name

    @TypeConverter
    fun toReminderType(typeName: String?): ReminderType? = 
        typeName?.let { ReminderType.valueOf(it) }
}
