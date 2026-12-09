package com.guruapp.os.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "workout_logs")
data class WorkoutLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val workoutType: String = "Strength", // Strength, Cardio, HIIT, Yoga, Walking, Mobility
    val durationMinutes: Int = 30,
    val caloriesBurned: Int = 200,
    val notes: String = "",
    val dateEpochDay: Long,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "body_metrics")
data class BodyMetricEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val weightKg: Double,
    val heightCm: Double,
    val bmi: Double,
    val dateEpochDay: Long,
    val notes: String = ""
)

@Entity(tableName = "daily_fitness_summary")
data class DailyFitnessSummaryEntity(
    @PrimaryKey val dateEpochDay: Long,
    val waterGlasses: Int = 0,
    val stepsCount: Int = 0,
    val caloriesIntake: Int = 0,
    val workoutDone: Boolean = false
)
