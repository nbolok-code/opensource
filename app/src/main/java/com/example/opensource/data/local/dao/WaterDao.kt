package com.example.opensource.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.opensource.data.local.entity.WaterLog
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface WaterDao {
    @Insert
    suspend fun insert(waterLog: WaterLog): Long

    @Update
    suspend fun update(waterLog: WaterLog)

    @Delete
    suspend fun delete(waterLog: WaterLog)

    @Query("SELECT * FROM water_logs WHERE userId = :userId AND date = :date")
    suspend fun getByDate(userId: Long, date: LocalDate): List<WaterLog>

    @Query("SELECT * FROM water_logs WHERE userId = :userId ORDER BY date DESC, time DESC")
    fun observeAll(userId: Long): Flow<List<WaterLog>>

    @Query("SELECT SUM(amountMl) FROM water_logs WHERE userId = :userId AND date = :date")
    suspend fun getTotalForDay(userId: Long, date: LocalDate): Int?
}
