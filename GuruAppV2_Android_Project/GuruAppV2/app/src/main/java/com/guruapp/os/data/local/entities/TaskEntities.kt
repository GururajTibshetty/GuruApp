package com.guruapp.os.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_tasks")
data class DailyTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val category: String = "Personal", // Personal, Solar EPC, Fitness, YouTube, Farm, Learning
    val priority: String = "Medium", // High, Medium, Low
    val routineType: String = "Task", // Task, Morning Routine, Evening Routine
    val startTime: String = "09:00 AM",
    val endTime: String = "10:00 AM",
    val isRecurring: Boolean = false,
    val recurrenceRule: String = "Daily", // None, Daily, Weekdays, Weekly
    val dateEpochDay: Long,
    val isCompleted: Boolean = false,
    val reminderEnabled: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
