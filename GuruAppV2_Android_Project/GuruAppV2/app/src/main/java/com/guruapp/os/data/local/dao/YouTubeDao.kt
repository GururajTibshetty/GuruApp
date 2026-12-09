package com.guruapp.os.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.guruapp.os.data.local.entities.YouTubeContentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface YouTubeDao {
    @Query("SELECT * FROM youtube_content ORDER BY updatedAt DESC")
    fun observeAllContent(): Flow<List<YouTubeContentEntity>>

    @Query("SELECT * FROM youtube_content ORDER BY updatedAt DESC")
    suspend fun getAllContentOnce(): List<YouTubeContentEntity>

    @Query("SELECT * FROM youtube_content WHERE language = :language ORDER BY updatedAt DESC")
    fun observeByLanguage(language: String): Flow<List<YouTubeContentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertContent(item: YouTubeContentEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllContent(items: List<YouTubeContentEntity>)

    @Delete
    suspend fun deleteContent(item: YouTubeContentEntity)

    @Query("DELETE FROM youtube_content")
    suspend fun clearAll()
}
