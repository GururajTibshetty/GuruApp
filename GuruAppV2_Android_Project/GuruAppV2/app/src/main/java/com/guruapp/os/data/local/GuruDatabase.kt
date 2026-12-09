package com.guruapp.os.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.guruapp.os.data.local.dao.ChallengeDao
import com.guruapp.os.data.local.dao.FarmDao
import com.guruapp.os.data.local.dao.FitnessDao
import com.guruapp.os.data.local.dao.SolarDao
import com.guruapp.os.data.local.dao.TaskDao
import com.guruapp.os.data.local.dao.YouTubeDao
import com.guruapp.os.data.local.entities.BodyMetricEntity
import com.guruapp.os.data.local.entities.ChallengeDayEntity
import com.guruapp.os.data.local.entities.ChallengeTaskEntity
import com.guruapp.os.data.local.entities.DailyFitnessSummaryEntity
import com.guruapp.os.data.local.entities.DailyTaskEntity
import com.guruapp.os.data.local.entities.FarmActivityEntity
import com.guruapp.os.data.local.entities.FarmFieldEntity
import com.guruapp.os.data.local.entities.SolarInventoryEntity
import com.guruapp.os.data.local.entities.SolarLeadEntity
import com.guruapp.os.data.local.entities.SolarProjectEntity
import com.guruapp.os.data.local.entities.SolarQuotationEntity
import com.guruapp.os.data.local.entities.SolarTransactionEntity
import com.guruapp.os.data.local.entities.WorkoutLogEntity
import com.guruapp.os.data.local.entities.YouTubeContentEntity

@Database(
    entities = [
        ChallengeDayEntity::class,
        ChallengeTaskEntity::class,
        SolarLeadEntity::class,
        SolarProjectEntity::class,
        SolarQuotationEntity::class,
        SolarTransactionEntity::class,
        SolarInventoryEntity::class,
        WorkoutLogEntity::class,
        BodyMetricEntity::class,
        DailyFitnessSummaryEntity::class,
        YouTubeContentEntity::class,
        FarmFieldEntity::class,
        FarmActivityEntity::class,
        DailyTaskEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class GuruDatabase : RoomDatabase() {
    abstract fun challengeDao(): ChallengeDao
    abstract fun solarDao(): SolarDao
    abstract fun fitnessDao(): FitnessDao
    abstract fun youTubeDao(): YouTubeDao
    abstract fun farmDao(): FarmDao
    abstract fun taskDao(): TaskDao
}
