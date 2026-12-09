package com.guruapp.os.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.guruapp.os.data.local.entities.FarmActivityEntity
import com.guruapp.os.data.local.entities.FarmFieldEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FarmDao {
    @Query("SELECT * FROM farm_fields ORDER BY fieldName ASC")
    fun observeFields(): Flow<List<FarmFieldEntity>>

    @Query("SELECT * FROM farm_fields ORDER BY fieldName ASC")
    suspend fun getAllFieldsOnce(): List<FarmFieldEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertField(field: FarmFieldEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllFields(fields: List<FarmFieldEntity>)

    @Delete
    suspend fun deleteField(field: FarmFieldEntity)

    @Query("DELETE FROM farm_fields")
    suspend fun clearFields()

    @Query("SELECT * FROM farm_activities ORDER BY dateMillis DESC")
    fun observeActivities(): Flow<List<FarmActivityEntity>>

    @Query("SELECT * FROM farm_activities ORDER BY dateMillis DESC")
    suspend fun getAllActivitiesOnce(): List<FarmActivityEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertActivity(activity: FarmActivityEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllActivities(activities: List<FarmActivityEntity>)

    @Delete
    suspend fun deleteActivity(activity: FarmActivityEntity)

    @Query("DELETE FROM farm_activities")
    suspend fun clearActivities()
}
