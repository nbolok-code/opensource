package com.example.opensource.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class WorkoutType(val label: String, val met: Float) {
    WALKING("Walking", 3.5f),
    RUNNING("Running", 9.8f),
    CYCLING("Cycling", 7.5f),
    GYM("Gym", 6.0f)
}

@Entity(tableName = "workouts")
data class Workout(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val type: WorkoutType,
    val durationMin: Int,
    val distanceKm: Float = 0f,
    val caloriesBurned: Int,
    val date: Long = System.currentTimeMillis(),
    val notes: String = ""
)
