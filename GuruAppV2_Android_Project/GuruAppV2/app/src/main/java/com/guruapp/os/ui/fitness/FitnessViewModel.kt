package com.guruapp.os.ui.fitness

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.guruapp.os.data.local.UserSettings
import com.guruapp.os.data.local.entities.BodyMetricEntity
import com.guruapp.os.data.local.entities.DailyFitnessSummaryEntity
import com.guruapp.os.data.local.entities.WorkoutLogEntity
import com.guruapp.os.data.repository.GuruRepository
import com.guruapp.os.worker.ReminderScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class FitnessUiState(
    val settings: UserSettings = UserSettings(),
    val workouts: List<WorkoutLogEntity> = emptyList(),
    val bodyMetrics: List<BodyMetricEntity> = emptyList(),
    val todaySummary: DailyFitnessSummaryEntity = DailyFitnessSummaryEntity(LocalDate.now().toEpochDay())
) {
    private val todayEpochDay: Long get() = LocalDate.now().toEpochDay()
    val totalWorkouts: Int get() = workouts.size
    val weeklyWorkouts: Int get() = workouts.count { it.dateEpochDay >= todayEpochDay - 6 }
    val monthlyWorkouts: Int get() = workouts.count { it.dateEpochDay >= todayEpochDay - 29 }
    val workoutStreak: Int get() = GuruRepository.calculateWorkoutStreak(workouts, todayEpochDay)
    val latestMetric: BodyMetricEntity? get() = bodyMetrics.firstOrNull()
    val currentBmi: Double
        get() = latestMetric?.bmi ?: 0.0
    val bmiCategory: String get() = GuruRepository.bmiCategory(currentBmi)
    val weeklyProgressFraction: Float
        get() = if (settings.weeklyWorkoutGoal <= 0) 0f
        else (weeklyWorkouts.toFloat() / settings.weeklyWorkoutGoal.toFloat()).coerceIn(0f, 1f)
}

@HiltViewModel
class FitnessViewModel @Inject constructor(
    private val repository: GuruRepository,
    private val reminderScheduler: ReminderScheduler
) : ViewModel() {

    private val todayEpochDay = LocalDate.now().toEpochDay()

    val uiState: StateFlow<FitnessUiState> = combine(
        repository.userPreferences.settingsFlow,
        repository.fitnessDao.observeWorkouts(),
        repository.fitnessDao.observeBodyMetrics(),
        repository.fitnessDao.observeDailySummary(todayEpochDay)
    ) { settings, workouts, metrics, summary ->
        FitnessUiState(
            settings = settings,
            workouts = workouts,
            bodyMetrics = metrics,
            todaySummary = summary ?: DailyFitnessSummaryEntity(todayEpochDay)
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = FitnessUiState()
    )

    fun saveWorkout(workout: WorkoutLogEntity) {
        viewModelScope.launch { repository.saveWorkout(workout) }
    }

    fun deleteWorkout(workout: WorkoutLogEntity) {
        viewModelScope.launch { repository.deleteWorkout(workout) }
    }

    fun logBodyMetric(weightKg: Double, heightCm: Double, notes: String) {
        viewModelScope.launch { repository.saveBodyMetric(weightKg, heightCm, notes) }
    }

    fun deleteBodyMetric(metric: BodyMetricEntity) {
        viewModelScope.launch { repository.deleteBodyMetric(metric) }
    }

    fun adjustWater(delta: Int) {
        viewModelScope.launch {
            val current = uiState.value.todaySummary
            repository.saveDailyFitnessSummary(
                current.copy(waterGlasses = (current.waterGlasses + delta).coerceAtLeast(0))
            )
        }
    }

    fun updateStepsAndCalories(steps: Int, calories: Int) {
        viewModelScope.launch {
            val current = uiState.value.todaySummary
            repository.saveDailyFitnessSummary(
                current.copy(
                    stepsCount = steps.coerceAtLeast(0),
                    caloriesIntake = calories.coerceAtLeast(0)
                )
            )
        }
    }

    fun saveFitnessGoals(
        heightCm: Double,
        targetWeightKg: Double,
        weeklyWorkoutGoal: Int,
        dailyWaterGoal: Int,
        dailyStepsGoal: Int,
        dailyCaloriesGoal: Int,
        reminderHour: Int,
        reminderMinute: Int
    ) {
        viewModelScope.launch {
            repository.userPreferences.updateFitnessGoals(
                heightCm = heightCm,
                targetWeightKg = targetWeightKg,
                weeklyWorkoutGoal = weeklyWorkoutGoal,
                dailyWaterGoal = dailyWaterGoal,
                dailyStepsGoal = dailyStepsGoal,
                dailyCaloriesGoal = dailyCaloriesGoal
            )
            repository.userPreferences.setWorkoutReminderTime(reminderHour, reminderMinute)
            reminderScheduler.scheduleDailyReminder(
                uniqueName = ReminderScheduler.WORK_WORKOUT,
                hour = reminderHour,
                minute = reminderMinute,
                title = "Workout Reminder",
                message = "Time for your daily workout! Keep your streak alive.",
                notificationId = 3001
            )
        }
    }
}
