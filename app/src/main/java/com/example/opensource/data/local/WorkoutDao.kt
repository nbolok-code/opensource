package com.example.opensource.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.example.opensource.data.local.entity.Workout
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutDao {
    @Insert
    suspend fun insert(workout: Workout): Long

    @Delete
    suspend fun delete(workout: Workout)

    @Query("SELECT * FROM workouts WHERE userId = :userId ORDER BY date DESC")
    fun observeForUser(userId: Long): Flow<List<Workout>>

    @Query("SELECT * FROM workouts WHERE userId = :userId AND date BETWEEN :start AND :end ORDER BY date DESC")
    fun observeBetween(userId: Long, start: Long, end: Long): Flow<List<Workout>>

    @Query("SELECT COALESCE(SUM(caloriesBurned), 0) FROM workouts WHERE userId = :userId AND date BETWEEN :start AND :end")
    fun observeCaloriesBurned(userId: Long, start: Long, end: Long): Flow<Int>

    @Query("SELECT COALESCE(SUM(distanceKm), 0) FROM workouts WHERE userId = :userId AND date BETWEEN :start AND :end")
    fun observeDistance(userId: Long, start: Long, end: Long): Flow<Float>

    @Query("SELECT COUNT(*) FROM workouts WHERE userId = :userId AND date BETWEEN :start AND :end")
    fun observeCount(userId: Long, start: Long, end: Long): Flow<Int>
}
