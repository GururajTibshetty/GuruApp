package com.guruapp.os.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.guruapp.os.data.local.entities.BodyMetricEntity
import com.guruapp.os.data.local.entities.DailyFitnessSummaryEntity
import com.guruapp.os.data.local.entities.WorkoutLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FitnessDao {
    @Query("SELECT * FROM workout_logs ORDER BY dateEpochDay DESC, createdAt DESC")
    fun observeWorkouts(): Flow<List<WorkoutLogEntity>>

    @Query("SELECT * FROM workout_logs ORDER BY dateEpochDay DESC, createdAt DESC")
    suspend fun getAllWorkoutsOnce(): List<WorkoutLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWorkout(workout: WorkoutLogEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllWorkouts(workouts: List<WorkoutLogEntity>)

    @Delete
    suspend fun deleteWorkout(workout: WorkoutLogEntity)

    @Query("DELETE FROM workout_logs")
    suspend fun clearWorkouts()

    @Query("SELECT * FROM body_metrics ORDER BY dateEpochDay DESC, id DESC")
    fun observeBodyMetrics(): Flow<List<BodyMetricEntity>>

    @Query("SELECT * FROM body_metrics ORDER BY dateEpochDay DESC, id DESC")
    suspend fun getAllBodyMetricsOnce(): List<BodyMetricEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBodyMetric(metric: BodyMetricEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllBodyMetrics(metrics: List<BodyMetricEntity>)

    @Delete
    suspend fun deleteBodyMetric(metric: BodyMetricEntity)

    @Query("DELETE FROM body_metrics")
    suspend fun clearBodyMetrics()

    @Query("SELECT * FROM daily_fitness_summary WHERE dateEpochDay = :epochDay LIMIT 1")
    fun observeDailySummary(epochDay: Long): Flow<DailyFitnessSummaryEntity?>

    @Query("SELECT * FROM daily_fitness_summary ORDER BY dateEpochDay DESC")
    fun observeAllDailySummaries(): Flow<List<DailyFitnessSummaryEntity>>

    @Query("SELECT * FROM daily_fitness_summary ORDER BY dateEpochDay DESC")
    suspend fun getAllDailySummariesOnce(): List<DailyFitnessSummaryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailySummary(summary: DailyFitnessSummaryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllDailySummaries(summaries: List<DailyFitnessSummaryEntity>)

    @Query("DELETE FROM daily_fitness_summary")
    suspend fun clearDailySummaries()
}
