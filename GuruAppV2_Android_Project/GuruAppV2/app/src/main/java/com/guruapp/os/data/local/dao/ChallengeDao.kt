package com.guruapp.os.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.guruapp.os.data.local.entities.ChallengeDayEntity
import com.guruapp.os.data.local.entities.ChallengeTaskEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ChallengeDao {
    @Query("SELECT * FROM challenge_days ORDER BY dayNumber ASC")
    fun observeAllDays(): Flow<List<ChallengeDayEntity>>

    @Query("SELECT * FROM challenge_days ORDER BY dayNumber ASC")
    suspend fun getAllDaysOnce(): List<ChallengeDayEntity>

    @Query("SELECT * FROM challenge_days WHERE dayNumber = :dayNumber LIMIT 1")
    fun observeDay(dayNumber: Int): Flow<ChallengeDayEntity?>

    @Query("SELECT COUNT(*) FROM challenge_days WHERE isCompleted = 1")
    fun observeCompletedDayCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDay(day: ChallengeDayEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllDays(days: List<ChallengeDayEntity>)

    @Query("SELECT * FROM challenge_tasks WHERE dayNumber = :dayNumber ORDER BY id ASC")
    fun observeTasksForDay(dayNumber: Int): Flow<List<ChallengeTaskEntity>>

    @Query("SELECT * FROM challenge_tasks ORDER BY dayNumber ASC, id ASC")
    fun observeAllTasks(): Flow<List<ChallengeTaskEntity>>

    @Query("SELECT * FROM challenge_tasks ORDER BY dayNumber ASC, id ASC")
    suspend fun getAllTasksOnce(): List<ChallengeTaskEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: ChallengeTaskEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllTasks(tasks: List<ChallengeTaskEntity>)

    @Update
    suspend fun updateTask(task: ChallengeTaskEntity)

    @Delete
    suspend fun deleteTask(task: ChallengeTaskEntity)

    @Query("DELETE FROM challenge_days")
    suspend fun clearDays()

    @Query("DELETE FROM challenge_tasks")
    suspend fun clearTasks()
}
