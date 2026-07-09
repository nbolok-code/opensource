package com.example.opensource.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.opensource.data.local.entity.StepRecord
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface StepDao {
    @Insert
    suspend fun insert(stepRecord: StepRecord): Long

    @Update
    suspend fun update(stepRecord: StepRecord)

    @Delete
    suspend fun delete(stepRecord: StepRecord)

    @Query("SELECT * FROM step_records WHERE userId = :userId AND date = :date LIMIT 1")
    suspend fun getByDate(userId: Long, date: LocalDate): StepRecord?

    @Query("SELECT * FROM step_records WHERE userId = :userId ORDER BY date DESC")
    fun observeAll(userId: Long): Flow<List<StepRecord>>

    @Query("SELECT * FROM step_records WHERE userId = :userId AND date >= :startDate AND date <= :endDate ORDER BY date")
    suspend fun getRange(userId: Long, startDate: LocalDate, endDate: LocalDate): List<StepRecord>
}
