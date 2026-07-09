package com.example.opensource.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class GoalType(val label: String, val unit: String) {
    STEPS("Steps", "steps"),
    WATER("Water", "ml"),
    CALORIES_BURNED("Calories Burned", "kcal"),
    WORKOUTS("Workouts", "sessions"),
    DISTANCE("Distance", "km")
}

enum class GoalPeriod(val label: String) {
    DAILY("Daily"),
    WEEKLY("Weekly")
}

@Entity(tableName = "goals")
data class Goal(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val type: GoalType,
    val target: Float,
    val period: GoalPeriod = GoalPeriod.DAILY,
    val createdAt: Long = System.currentTimeMillis()
)
