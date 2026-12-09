package com.guruapp.os.di

import android.content.Context
import androidx.room.Room
import com.guruapp.os.data.local.GuruDatabase
import com.guruapp.os.data.local.dao.ChallengeDao
import com.guruapp.os.data.local.dao.FarmDao
import com.guruapp.os.data.local.dao.FitnessDao
import com.guruapp.os.data.local.dao.SolarDao
import com.guruapp.os.data.local.dao.TaskDao
import com.guruapp.os.data.local.dao.YouTubeDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideGuruDatabase(@ApplicationContext context: Context): GuruDatabase {
        return Room.databaseBuilder(
            context,
            GuruDatabase::class.java,
            "guru_app_v2.db"
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    fun provideChallengeDao(db: GuruDatabase): ChallengeDao = db.challengeDao()

    @Provides
    fun provideSolarDao(db: GuruDatabase): SolarDao = db.solarDao()

    @Provides
    fun provideFitnessDao(db: GuruDatabase): FitnessDao = db.fitnessDao()

    @Provides
    fun provideYouTubeDao(db: GuruDatabase): YouTubeDao = db.youTubeDao()

    @Provides
    fun provideFarmDao(db: GuruDatabase): FarmDao = db.farmDao()

    @Provides
    fun provideTaskDao(db: GuruDatabase): TaskDao = db.taskDao()
}
