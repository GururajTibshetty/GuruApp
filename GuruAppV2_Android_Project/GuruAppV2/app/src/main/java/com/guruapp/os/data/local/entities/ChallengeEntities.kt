package com.guruapp.os.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "challenge_days")
data class ChallengeDayEntity(
    @PrimaryKey val dayNumber: Int,
    val isCompleted: Boolean = false,
    val notes: String = "",
    val completedAt: Long? = null,
    val dateEpochDay: Long = 0L
)

@Entity(tableName = "challenge_tasks")
data class ChallengeTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dayNumber: Int,
    val title: String,
    val category: String = "General",
    val durationLabel: String = "30m",
    val isHabit: Boolean = false,
    val isCompleted: Boolean = false
)
