package com.example.opensource.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.opensource.data.local.entity.Goal
import com.example.opensource.data.local.entity.GoalType
import kotlinx.coroutines.flow.Flow

@Dao
interface GoalDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(goal: Goal): Long

    @Update
    suspend fun update(goal: Goal)

    @Delete
    suspend fun delete(goal: Goal)

    @Query("SELECT * FROM goals WHERE userId = :userId ORDER BY type")
    fun observeForUser(userId: Long): Flow<List<Goal>>

    @Query("SELECT * FROM goals WHERE userId = :userId AND type = :type LIMIT 1")
    suspend fun findByType(userId: Long, type: GoalType): Goal?
}
