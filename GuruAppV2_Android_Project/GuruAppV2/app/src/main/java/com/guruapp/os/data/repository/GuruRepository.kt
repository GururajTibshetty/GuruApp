package com.guruapp.os.data.repository

import com.guruapp.os.data.local.UserPreferences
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
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

@Singleton
class GuruRepository @Inject constructor(
    val challengeDao: ChallengeDao,
    val solarDao: SolarDao,
    val fitnessDao: FitnessDao,
    val youTubeDao: YouTubeDao,
    val farmDao: FarmDao,
    val taskDao: TaskDao,
    val userPreferences: UserPreferences
) {
    // --- 100-Day Challenge ---
    suspend fun ensureChallengeDayInitialized(dayNumber: Int) {
        val existingDays = challengeDao.getAllDaysOnce()
        if (existingDays.none { it.dayNumber == dayNumber }) {
            challengeDao.upsertDay(
                ChallengeDayEntity(
                    dayNumber = dayNumber,
                    isCompleted = false,
                    dateEpochDay = LocalDate.now().toEpochDay()
                )
            )
        }
    }

    suspend fun toggleChallengeDayCompleted(dayNumber: Int, completed: Boolean, notes: String) {
        challengeDao.upsertDay(
            ChallengeDayEntity(
                dayNumber = dayNumber,
                isCompleted = completed,
                notes = notes,
                completedAt = if (completed) System.currentTimeMillis() else null,
                dateEpochDay = LocalDate.now().toEpochDay()
            )
        )
    }

    suspend fun saveChallengeDayNotes(dayNumber: Int, currentCompleted: Boolean, notes: String) {
        challengeDao.upsertDay(
            ChallengeDayEntity(
                dayNumber = dayNumber,
                isCompleted = currentCompleted,
                notes = notes,
                completedAt = if (currentCompleted) System.currentTimeMillis() else null,
                dateEpochDay = LocalDate.now().toEpochDay()
            )
        )
    }

    suspend fun saveChallengeTask(task: ChallengeTaskEntity) {
        if (task.id == 0L) challengeDao.insertTask(task) else challengeDao.updateTask(task)
    }

    suspend fun deleteChallengeTask(task: ChallengeTaskEntity) = challengeDao.deleteTask(task)

    suspend fun resetChallenge() {
        challengeDao.clearTasks()
        challengeDao.clearDays()
        userPreferences.resetChallengeStartDate(LocalDate.now().toEpochDay())
    }

    // --- Solar EPC ---
    suspend fun saveLead(lead: SolarLeadEntity) = solarDao.upsertLead(lead)
    suspend fun deleteLead(lead: SolarLeadEntity) = solarDao.deleteLead(lead)
    suspend fun saveProject(project: SolarProjectEntity) = solarDao.upsertProject(project)
    suspend fun deleteProject(project: SolarProjectEntity) = solarDao.deleteProject(project)
    suspend fun saveQuotation(quotation: SolarQuotationEntity) = solarDao.upsertQuotation(quotation)
    suspend fun deleteQuotation(quotation: SolarQuotationEntity) = solarDao.deleteQuotation(quotation)
    suspend fun saveTransaction(tx: SolarTransactionEntity) = solarDao.upsertTransaction(tx)
    suspend fun deleteTransaction(tx: SolarTransactionEntity) = solarDao.deleteTransaction(tx)
    suspend fun saveInventoryItem(item: SolarInventoryEntity) = solarDao.upsertInventory(item)
    suspend fun deleteInventoryItem(item: SolarInventoryEntity) = solarDao.deleteInventory(item)

    // --- Fitness ---
    suspend fun saveWorkout(workout: WorkoutLogEntity) {
        fitnessDao.upsertWorkout(workout)
        val existing = fitnessDao.getAllDailySummariesOnce().firstOrNull { it.dateEpochDay == workout.dateEpochDay }
        fitnessDao.upsertDailySummary(
            (existing ?: DailyFitnessSummaryEntity(dateEpochDay = workout.dateEpochDay)).copy(workoutDone = true)
        )
    }

    suspend fun deleteWorkout(workout: WorkoutLogEntity) = fitnessDao.deleteWorkout(workout)

    suspend fun saveBodyMetric(weightKg: Double, heightCm: Double, notes: String) {
        val bmi = calculateBmi(weightKg, heightCm)
        fitnessDao.upsertBodyMetric(
            BodyMetricEntity(
                weightKg = weightKg,
                heightCm = heightCm,
                bmi = bmi,
                dateEpochDay = LocalDate.now().toEpochDay(),
                notes = notes
            )
        )
    }

    suspend fun deleteBodyMetric(metric: BodyMetricEntity) = fitnessDao.deleteBodyMetric(metric)

    suspend fun saveDailyFitnessSummary(summary: DailyFitnessSummaryEntity) =
        fitnessDao.upsertDailySummary(summary)

    // --- YouTube Studio ---
    suspend fun saveYouTubeContent(item: YouTubeContentEntity) =
        youTubeDao.upsertContent(item.copy(updatedAt = System.currentTimeMillis()))

    suspend fun deleteYouTubeContent(item: YouTubeContentEntity) = youTubeDao.deleteContent(item)

    // --- Farm Management ---
    suspend fun saveFarmField(field: FarmFieldEntity) = farmDao.upsertField(field)
    suspend fun deleteFarmField(field: FarmFieldEntity) = farmDao.deleteField(field)
    suspend fun saveFarmActivity(activity: FarmActivityEntity) = farmDao.upsertActivity(activity)
    suspend fun deleteFarmActivity(activity: FarmActivityEntity) = farmDao.deleteActivity(activity)

    // --- Daily Routine & Tasks ---
    suspend fun saveDailyTask(task: DailyTaskEntity) = taskDao.upsertTask(task)
    suspend fun deleteDailyTask(task: DailyTaskEntity) = taskDao.deleteTask(task)

    companion object {
        fun calculateBmi(weightKg: Double, heightCm: Double): Double {
            if (weightKg <= 0.0 || heightCm <= 0.0) return 0.0
            val heightM = heightCm / 100.0
            return weightKg / heightM.pow(2)
        }

        fun bmiCategory(bmi: Double): String = when {
            bmi <= 0.0 -> "Not Set"
            bmi < 18.5 -> "Underweight"
            bmi < 25.0 -> "Healthy"
            bmi < 30.0 -> "Overweight"
            else -> "Obese"
        }

        fun currentChallengeDay(startEpochDay: Long, todayEpochDay: Long = LocalDate.now().toEpochDay()): Int {
            val diff = (todayEpochDay - startEpochDay).toInt() + 1
            return min(100, max(1, diff))
        }

        fun calculateWorkoutStreak(workouts: List<WorkoutLogEntity>, todayEpochDay: Long = LocalDate.now().toEpochDay()): Int {
            val days = workouts.map { it.dateEpochDay }.toSet()
            if (days.isEmpty()) return 0
            var streak = 0
            var cursor = if (days.contains(todayEpochDay)) todayEpochDay else todayEpochDay - 1
            while (days.contains(cursor)) {
                streak++
                cursor--
            }
            return streak
        }

        fun formatInr(amount: Double): String {
            val absVal = kotlin.math.abs(amount)
            val sign = if (amount < 0) "-" else ""
            return when {
                absVal >= 10_000_000 -> "${sign}₹${"%.2f".format(absVal / 10_000_000)}Cr"
                absVal >= 100_000 -> "${sign}₹${"%.2f".format(absVal / 100_000)}L"
                absVal >= 1_000 -> "${sign}₹${"%.1f".format(absVal / 1_000)}K"
                else -> "${sign}₹${"%.0f".format(absVal)}"
            }
        }
    }
}
