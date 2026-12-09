package com.guruapp.os.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

private val Context.guruDataStore: DataStore<Preferences> by preferencesDataStore(name = "guru_app_prefs")

data class UserSettings(
    val userName: String = "Guru",
    val businessName: String = "Solar EPC",
    val motto: String = "Discipline Today, Freedom Tomorrow.",
    val isDarkTheme: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val dailyReminderHour: Int = 6,
    val dailyReminderMinute: Int = 0,
    val workoutReminderHour: Int = 6,
    val workoutReminderMinute: Int = 30,
    val challengeStartEpochDay: Long = LocalDate.now().toEpochDay(),
    val heightCm: Double = 172.0,
    val targetWeightKg: Double = 70.0,
    val weeklyWorkoutGoal: Int = 5,
    val dailyWaterGoalGlasses: Int = 8,
    val dailyStepsGoal: Int = 8000,
    val dailyCaloriesGoal: Int = 2200,
    val youtubeClientId: String = "",
    val youtubeAccessToken: String = "",
    val youtubeChannelTitle: String = "",
    val privacyLocalOnly: Boolean = true
)

@Singleton
class UserPreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val USER_NAME = stringPreferencesKey("user_name")
        val BUSINESS_NAME = stringPreferencesKey("business_name")
        val MOTTO = stringPreferencesKey("motto")
        val IS_DARK_THEME = booleanPreferencesKey("is_dark_theme")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val DAILY_REMINDER_HOUR = intPreferencesKey("daily_reminder_hour")
        val DAILY_REMINDER_MINUTE = intPreferencesKey("daily_reminder_minute")
        val WORKOUT_REMINDER_HOUR = intPreferencesKey("workout_reminder_hour")
        val WORKOUT_REMINDER_MINUTE = intPreferencesKey("workout_reminder_minute")
        val CHALLENGE_START_EPOCH_DAY = longPreferencesKey("challenge_start_epoch_day")
        val HEIGHT_CM = doublePreferencesKey("height_cm")
        val TARGET_WEIGHT_KG = doublePreferencesKey("target_weight_kg")
        val WEEKLY_WORKOUT_GOAL = intPreferencesKey("weekly_workout_goal")
        val DAILY_WATER_GOAL = intPreferencesKey("daily_water_goal")
        val DAILY_STEPS_GOAL = intPreferencesKey("daily_steps_goal")
        val DAILY_CALORIES_GOAL = intPreferencesKey("daily_calories_goal")
        val YOUTUBE_CLIENT_ID = stringPreferencesKey("youtube_client_id")
        val YOUTUBE_ACCESS_TOKEN = stringPreferencesKey("youtube_access_token")
        val YOUTUBE_CHANNEL_TITLE = stringPreferencesKey("youtube_channel_title")
        val PRIVACY_LOCAL_ONLY = booleanPreferencesKey("privacy_local_only")
    }

    val settingsFlow: Flow<UserSettings> = context.guruDataStore.data.map { prefs ->
        UserSettings(
            userName = prefs[Keys.USER_NAME] ?: "Guru",
            businessName = prefs[Keys.BUSINESS_NAME] ?: "Solar EPC",
            motto = prefs[Keys.MOTTO] ?: "Discipline Today, Freedom Tomorrow.",
            isDarkTheme = prefs[Keys.IS_DARK_THEME] ?: true,
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
            dailyReminderHour = prefs[Keys.DAILY_REMINDER_HOUR] ?: 6,
            dailyReminderMinute = prefs[Keys.DAILY_REMINDER_MINUTE] ?: 0,
            workoutReminderHour = prefs[Keys.WORKOUT_REMINDER_HOUR] ?: 6,
            workoutReminderMinute = prefs[Keys.WORKOUT_REMINDER_MINUTE] ?: 30,
            challengeStartEpochDay = prefs[Keys.CHALLENGE_START_EPOCH_DAY] ?: LocalDate.now().toEpochDay(),
            heightCm = prefs[Keys.HEIGHT_CM] ?: 172.0,
            targetWeightKg = prefs[Keys.TARGET_WEIGHT_KG] ?: 70.0,
            weeklyWorkoutGoal = prefs[Keys.WEEKLY_WORKOUT_GOAL] ?: 5,
            dailyWaterGoalGlasses = prefs[Keys.DAILY_WATER_GOAL] ?: 8,
            dailyStepsGoal = prefs[Keys.DAILY_STEPS_GOAL] ?: 8000,
            dailyCaloriesGoal = prefs[Keys.DAILY_CALORIES_GOAL] ?: 2200,
            youtubeClientId = prefs[Keys.YOUTUBE_CLIENT_ID] ?: "",
            youtubeAccessToken = prefs[Keys.YOUTUBE_ACCESS_TOKEN] ?: "",
            youtubeChannelTitle = prefs[Keys.YOUTUBE_CHANNEL_TITLE] ?: "",
            privacyLocalOnly = prefs[Keys.PRIVACY_LOCAL_ONLY] ?: true
        )
    }

    suspend fun updateProfile(userName: String, businessName: String, motto: String) {
        context.guruDataStore.edit {
            it[Keys.USER_NAME] = userName.ifBlank { "Guru" }
            it[Keys.BUSINESS_NAME] = businessName.ifBlank { "Solar EPC" }
            it[Keys.MOTTO] = motto.ifBlank { "Discipline Today, Freedom Tomorrow." }
        }
    }

    suspend fun setDarkTheme(isDark: Boolean) {
        context.guruDataStore.edit { it[Keys.IS_DARK_THEME] = isDark }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.guruDataStore.edit { it[Keys.NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun setDailyReminderTime(hour: Int, minute: Int) {
        context.guruDataStore.edit {
            it[Keys.DAILY_REMINDER_HOUR] = hour
            it[Keys.DAILY_REMINDER_MINUTE] = minute
        }
    }

    suspend fun setWorkoutReminderTime(hour: Int, minute: Int) {
        context.guruDataStore.edit {
            it[Keys.WORKOUT_REMINDER_HOUR] = hour
            it[Keys.WORKOUT_REMINDER_MINUTE] = minute
        }
    }

    suspend fun resetChallengeStartDate(epochDay: Long = LocalDate.now().toEpochDay()) {
        context.guruDataStore.edit { it[Keys.CHALLENGE_START_EPOCH_DAY] = epochDay }
    }

    suspend fun updateFitnessGoals(
        heightCm: Double,
        targetWeightKg: Double,
        weeklyWorkoutGoal: Int,
        dailyWaterGoal: Int,
        dailyStepsGoal: Int,
        dailyCaloriesGoal: Int
    ) {
        context.guruDataStore.edit {
            it[Keys.HEIGHT_CM] = heightCm
            it[Keys.TARGET_WEIGHT_KG] = targetWeightKg
            it[Keys.WEEKLY_WORKOUT_GOAL] = weeklyWorkoutGoal
            it[Keys.DAILY_WATER_GOAL] = dailyWaterGoal
            it[Keys.DAILY_STEPS_GOAL] = dailyStepsGoal
            it[Keys.DAILY_CALORIES_GOAL] = dailyCaloriesGoal
        }
    }

    suspend fun updateYouTubeCredentials(clientId: String, accessToken: String, channelTitle: String) {
        context.guruDataStore.edit {
            it[Keys.YOUTUBE_CLIENT_ID] = clientId.trim()
            it[Keys.YOUTUBE_ACCESS_TOKEN] = accessToken.trim()
            it[Keys.YOUTUBE_CHANNEL_TITLE] = channelTitle.trim()
        }
    }

    suspend fun clearYouTubeSession() {
        context.guruDataStore.edit {
            it[Keys.YOUTUBE_ACCESS_TOKEN] = ""
            it[Keys.YOUTUBE_CHANNEL_TITLE] = ""
        }
    }

    suspend fun setPrivacyLocalOnly(localOnly: Boolean) {
        context.guruDataStore.edit { it[Keys.PRIVACY_LOCAL_ONLY] = localOnly }
    }
}
