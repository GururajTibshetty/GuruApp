package com.guruapp.os.ui.analytics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.guruapp.os.data.repository.GuruRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import javax.inject.Inject

data class AnalyticsUiState(
    val period: String = "Week", // Today, Week, Month, Year, 100-Day
    val taskCompletionPercent: Int = 0,
    val fitnessGoalPercent: Int = 0,
    val challengeCompletedDays: Int = 0,
    val solarRevenue: Double = 0.0,
    val solarExpenses: Double = 0.0,
    val farmIncome: Double = 0.0,
    val farmExpenses: Double = 0.0,
    val youtubeTotalVideos: Int = 0,
    val youtubePublishedVideos: Int = 0,
    val phaseCompletionSeries: List<Float> = listOf(0f, 0f, 0f, 0f)
) {
    val totalIncome: Double get() = solarRevenue + farmIncome
    val totalExpenses: Double get() = solarExpenses + farmExpenses
    val netCombinedProfit: Double get() = totalIncome - totalExpenses
}

@HiltViewModel
class AnalyticsViewModel @Inject constructor(
    private val repository: GuruRepository
) : ViewModel() {

    private val periodFlow = MutableStateFlow("Week")

    private val personalFlow = combine(
        periodFlow,
        repository.challengeDao.observeAllDays(),
        repository.taskDao.observeAllTasks(),
        repository.fitnessDao.observeWorkouts(),
        repository.userPreferences.settingsFlow
    ) { period, days, tasks, workouts, settings ->
        val today = LocalDate.now().toEpochDay()
        val windowDays = when (period) {
            "Today" -> 1L
            "Week" -> 7L
            "Month" -> 30L
            "Year" -> 365L
            else -> 100L
        }
        val minEpoch = today - (windowDays - 1)
        val scopedTasks = tasks.filter { it.dateEpochDay >= minEpoch || it.isRecurring }
        val taskPct = if (scopedTasks.isEmpty()) 0 else (scopedTasks.count { it.isCompleted } * 100) / scopedTasks.size

        val scopedWorkouts = workouts.count { it.dateEpochDay >= minEpoch }
        val expectedWorkouts = ((settings.weeklyWorkoutGoal.coerceAtLeast(1) * windowDays) / 7.0).coerceAtLeast(1.0)
        val fitPct = ((scopedWorkouts / expectedWorkouts) * 100.0).toInt().coerceIn(0, 100)

        val dayMap = days.associateBy { it.dayNumber }
        val phases = (1..4).map { p ->
            val s = (p - 1) * 25 + 1
            val e = p * 25
            (s..e).count { dayMap[it]?.isCompleted == true }.toFloat()
        }

        PersonalStats(
            period = period,
            minMillis = System.currentTimeMillis() - windowDays * 86_400_000L,
            taskPct = taskPct,
            fitPct = fitPct,
            completedChallengeDays = days.count { it.isCompleted },
            phaseSeries = phases
        )
    }

    val uiState: StateFlow<AnalyticsUiState> = combine(
        personalFlow,
        repository.solarDao.observeTransactions(),
        repository.farmDao.observeActivities(),
        repository.youTubeDao.observeAllContent()
    ) { personal, solarTx, farmActs, ytItems ->
        val scopedSolar = solarTx.filter { it.dateMillis >= personal.minMillis }
        val scopedFarm = farmActs.filter { it.dateMillis >= personal.minMillis }
        AnalyticsUiState(
            period = personal.period,
            taskCompletionPercent = personal.taskPct,
            fitnessGoalPercent = personal.fitPct,
            challengeCompletedDays = personal.completedChallengeDays,
            solarRevenue = scopedSolar.filter { it.type == "INCOME" }.sumOf { it.amount },
            solarExpenses = scopedSolar.filter { it.type == "EXPENSE" }.sumOf { it.amount },
            farmIncome = scopedFarm.sumOf { it.incomeAmount },
            farmExpenses = scopedFarm.sumOf { it.costAmount },
            youtubeTotalVideos = ytItems.size,
            youtubePublishedVideos = ytItems.count { it.stage == "Published" },
            phaseCompletionSeries = personal.phaseSeries
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AnalyticsUiState()
    )

    fun selectPeriod(period: String) {
        periodFlow.value = period
    }

    private data class PersonalStats(
        val period: String,
        val minMillis: Long,
        val taskPct: Int,
        val fitPct: Int,
        val completedChallengeDays: Int,
        val phaseSeries: List<Float>
    )
}
