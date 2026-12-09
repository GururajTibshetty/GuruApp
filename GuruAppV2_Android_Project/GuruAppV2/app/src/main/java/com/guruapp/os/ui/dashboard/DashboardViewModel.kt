package com.guruapp.os.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.guruapp.os.data.local.UserSettings
import com.guruapp.os.data.repository.GuruRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import javax.inject.Inject

data class DashboardUiState(
    val settings: UserSettings = UserSettings(),
    val currentChallengeDay: Int = 1,
    val completedChallengeDays: Int = 0,
    val todayTasksTotal: Int = 0,
    val todayTasksCompleted: Int = 0,
    val weeklyWorkouts: Int = 0,
    val latestWeightKg: Double? = null,
    val workoutStreak: Int = 0,
    val solarLeadsCount: Int = 0,
    val solarActiveProjects: Int = 0,
    val solarRevenue: Double = 0.0,
    val solarNetProfit: Double = 0.0,
    val youtubeTotalItems: Int = 0,
    val youtubePublishedCount: Int = 0,
    val farmFieldsCount: Int = 0,
    val farmExpenses: Double = 0.0,
    val farmIncome: Double = 0.0
) {
    val dailyProgressFraction: Float
        get() = if (todayTasksTotal == 0) 0f else todayTasksCompleted.toFloat() / todayTasksTotal.toFloat()
}

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val repository: GuruRepository
) : ViewModel() {

    private val todayEpochDay = LocalDate.now().toEpochDay()

    private val corePersonalFlow = combine(
        repository.userPreferences.settingsFlow,
        repository.challengeDao.observeCompletedDayCount(),
        repository.taskDao.observeTasksForDay(todayEpochDay),
        repository.fitnessDao.observeWorkouts(),
        repository.fitnessDao.observeBodyMetrics()
    ) { settings, completedDays, todayTasks, workouts, metrics ->
        val weekStart = todayEpochDay - 6
        val weeklyWorkouts = workouts.count { it.dateEpochDay >= weekStart }
        DashboardUiState(
            settings = settings,
            currentChallengeDay = GuruRepository.currentChallengeDay(settings.challengeStartEpochDay, todayEpochDay),
            completedChallengeDays = completedDays,
            todayTasksTotal = todayTasks.size,
            todayTasksCompleted = todayTasks.count { it.isCompleted },
            weeklyWorkouts = weeklyWorkouts,
            latestWeightKg = metrics.firstOrNull()?.weightKg,
            workoutStreak = GuruRepository.calculateWorkoutStreak(workouts, todayEpochDay)
        )
    }

    private val businessAndFarmFlow = combine(
        repository.solarDao.observeLeads(),
        repository.solarDao.observeProjects(),
        repository.solarDao.observeTransactions(),
        repository.youTubeDao.observeAllContent(),
        repository.farmDao.observeFields()
    ) { leads, projects, transactions, youtube, fields ->
        val revenue = transactions.filter { it.type == "INCOME" }.sumOf { it.amount }
        val expense = transactions.filter { it.type == "EXPENSE" }.sumOf { it.amount }
        BusinessSummary(
            leads = leads.size,
            activeProjects = projects.count { it.status == "Active" },
            revenue = revenue,
            netProfit = revenue - expense,
            youtubeTotal = youtube.size,
            youtubePublished = youtube.count { it.stage == "Published" },
            farmFields = fields.size
        )
    }

    val uiState: StateFlow<DashboardUiState> = combine(
        corePersonalFlow,
        businessAndFarmFlow,
        repository.farmDao.observeActivities()
    ) { personal, biz, farmActivities ->
        personal.copy(
            solarLeadsCount = biz.leads,
            solarActiveProjects = biz.activeProjects,
            solarRevenue = biz.revenue,
            solarNetProfit = biz.netProfit,
            youtubeTotalItems = biz.youtubeTotal,
            youtubePublishedCount = biz.youtubePublished,
            farmFieldsCount = biz.farmFields,
            farmExpenses = farmActivities.sumOf { it.costAmount },
            farmIncome = farmActivities.sumOf { it.incomeAmount }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardUiState()
    )

    private data class BusinessSummary(
        val leads: Int,
        val activeProjects: Int,
        val revenue: Double,
        val netProfit: Double,
        val youtubeTotal: Int,
        val youtubePublished: Int,
        val farmFields: Int
    )
}
