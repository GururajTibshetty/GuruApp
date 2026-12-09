package com.guruapp.os.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.guruapp.os.data.local.entities.DailyTaskEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Query("SELECT * FROM daily_tasks ORDER BY dateEpochDay DESC, startTime ASC")
    fun observeAllTasks(): Flow<List<DailyTaskEntity>>

    @Query("SELECT * FROM daily_tasks ORDER BY dateEpochDay DESC, startTime ASC")
    suspend fun getAllTasksOnce(): List<DailyTaskEntity>

    @Query("SELECT * FROM daily_tasks WHERE dateEpochDay = :epochDay OR isRecurring = 1 ORDER BY isCompleted ASC, startTime ASC")
    fun observeTasksForDay(epochDay: Long): Flow<List<DailyTaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTask(task: DailyTaskEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllTasks(tasks: List<DailyTaskEntity>)

    @Delete
    suspend fun deleteTask(task: DailyTaskEntity)

    @Query("DELETE FROM daily_tasks")
    suspend fun clearAll()
}
