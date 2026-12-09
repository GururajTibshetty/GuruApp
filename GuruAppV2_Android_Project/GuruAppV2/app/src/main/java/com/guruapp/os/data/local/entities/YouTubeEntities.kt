package com.guruapp.os.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "youtube_content")
data class YouTubeContentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val language: String = "Kannada", // Kannada, Hindi, English
    val format: String = "Long-Form", // Long-Form, Shorts
    val stage: String = "Idea", // Idea, Scripting, Recording, Editing, Scheduled, Published
    val scriptText: String = "",
    val scheduledDate: Long? = null,
    val uploadDate: Long? = null,
    val videoId: String = "",
    val views: Long = 0L,
    val likes: Long = 0L,
    val notes: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)
