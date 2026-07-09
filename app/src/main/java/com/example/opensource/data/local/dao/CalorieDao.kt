package com.example.opensource.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.opensource.data.local.entity.CalorieEntry
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface CalorieDao {
    @Insert
    suspend fun insert(calorieEntry: CalorieEntry): Long

    @Update
    suspend fun update(calorieEntry: CalorieEntry)

    @Delete
    suspend fun delete(calorieEntry: CalorieEntry)

    @Query("SELECT * FROM calorie_entries WHERE userId = :userId AND date = :date ORDER BY mealType")
    suspend fun getByDate(userId: Long, date: LocalDate): List<CalorieEntry>

    @Query("SELECT * FROM calorie_entries WHERE userId = :userId ORDER BY date DESC")
    fun observeAll(userId: Long): Flow<List<CalorieEntry>>

    @Query("SELECT SUM(calories) FROM calorie_entries WHERE userId = :userId AND date = :date")
    suspend fun getTotalCaloriesForDay(userId: Long, date: LocalDate): Float?

    @Query("SELECT SUM(protein) FROM calorie_entries WHERE userId = :userId AND date = :date")
    suspend fun getTotalProteinForDay(userId: Long, date: LocalDate): Float?
}
