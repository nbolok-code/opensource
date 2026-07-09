package com.example.fittrack.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.fittrack.data.local.dao.CalorieDao
import com.example.fittrack.data.local.dao.GoalDao
import com.example.fittrack.data.local.dao.ReminderDao
import com.example.fittrack.data.local.dao.StepDao
import com.example.fittrack.data.local.dao.UserDao
import com.example.fittrack.data.local.dao.WaterDao
import com.example.fittrack.data.local.dao.WorkoutDao
import com.example.fittrack.data.local.entity.CalorieEntry
import com.example.fittrack.data.local.entity.Goal
import com.example.fittrack.data.local.entity.Reminder
import com.example.fittrack.data.local.entity.StepRecord
import com.example.fittrack.data.local.entity.User
import com.example.fittrack.data.local.entity.WaterLog
import com.example.fittrack.data.local.entity.Workout

@Database(
    entities = [
        User::class,
        Workout::class,
        WaterLog::class,
        CalorieEntry::class,
        Goal::class,
        StepRecord::class,
        Reminder::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class FitTrackDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun workoutDao(): WorkoutDao
    abstract fun waterDao(): WaterDao
    abstract fun calorieDao(): CalorieDao
    abstract fun goalDao(): GoalDao
    abstract fun stepDao(): StepDao
    abstract fun reminderDao(): ReminderDao

    companion object {
        @Volatile
        private var INSTANCE: FitTrackDatabase? = null

        fun getInstance(context: Context): FitTrackDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    FitTrackDatabase::class.java,
                    "fittrack.db"
                ).fallbackToDestructiveMigration().build().also { INSTANCE = it }
            }
        }
    }
}
