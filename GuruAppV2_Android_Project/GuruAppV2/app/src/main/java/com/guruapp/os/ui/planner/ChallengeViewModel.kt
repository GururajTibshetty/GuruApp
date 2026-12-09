package com.guruapp.os.ui.planner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.guruapp.os.data.local.entities.ChallengeDayEntity
import com.guruapp.os.data.local.entities.ChallengeTaskEntity
import com.guruapp.os.data.repository.GuruRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ChallengeUiState(
    val selectedDay: Int = 1,
    val startEpochDay: Long = java.time.LocalDate.now().toEpochDay(),
    val autoCurrentDay: Int = 1,
    val selectedPhase: Int = 1,
    val completedDaysCount: Int = 0,
    val allDays: Map<Int, ChallengeDayEntity> = emptyMap(),
    val selectedDayTasks: List<ChallengeTaskEntity> = emptyList(),
    val allTasks: List<ChallengeTaskEntity> = emptyList()
) {
    val overallProgress: Float get() = completedDaysCount / 100f
    val daysRemaining: Int get() = (100 - completedDaysCount).coerceAtLeast(0)
    val selectedDayEntity: ChallengeDayEntity? get() = allDays[selectedDay]
    val dailyTaskCompletionPercent: Int
        get() = if (selectedDayTasks.isEmpty()) 0
        else (selectedDayTasks.count { it.isCompleted } * 100) / selectedDayTasks.size

    val weeklyCompletionPercent: Int
        get() {
            val weekStart = ((selectedDay - 1) / 7) * 7 + 1
            val weekEnd = (weekStart + 6).coerceAtMost(100)
            val total = weekEnd - weekStart + 1
            val done = (weekStart..weekEnd).count { allDays[it]?.isCompleted == true }
            return (done * 100) / total
        }

    val monthlyCompletionPercent: Int
        get() {
            val monthStart = ((selectedDay - 1) / 30) * 30 + 1
            val monthEnd = (monthStart + 29).coerceAtMost(100)
            val total = monthEnd - monthStart + 1
            val done = (monthStart..monthEnd).count { allDays[it]?.isCompleted == true }
            return (done * 100) / total
        }
}

@HiltViewModel
class ChallengeViewModel @Inject constructor(
    private val repository: GuruRepository
) : ViewModel() {

    private val selectedDayFlow = MutableStateFlow(1)

    init {
        viewModelScope.launch {
            val settings = repository.userPreferences.settingsFlow.first()
            val currentDay = GuruRepository.currentChallengeDay(settings.challengeStartEpochDay)
            selectedDayFlow.value = currentDay
            repository.ensureChallengeDayInitialized(currentDay)
        }
    }

    val uiState: StateFlow<ChallengeUiState> = combine(
        selectedDayFlow,
        repository.userPreferences.settingsFlow,
        repository.challengeDao.observeAllDays(),
        repository.challengeDao.observeAllTasks()
    ) { selectedDay, settings, days, tasks ->
        val autoDay = GuruRepository.currentChallengeDay(settings.challengeStartEpochDay)
        val dayMap = days.associateBy { it.dayNumber }
        val phase = ((selectedDay - 1) / 25) + 1
        ChallengeUiState(
            selectedDay = selectedDay,
            startEpochDay = settings.challengeStartEpochDay,
            autoCurrentDay = autoDay,
            selectedPhase = phase,
            completedDaysCount = days.count { it.isCompleted },
            allDays = dayMap,
            selectedDayTasks = tasks.filter { it.dayNumber == selectedDay },
            allTasks = tasks
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ChallengeUiState()
    )

    fun selectDay(day: Int) {
        val clamped = day.coerceIn(1, 100)
        selectedDayFlow.value = clamped
        viewModelScope.launch { repository.ensureChallengeDayInitialized(clamped) }
    }

    fun selectPhase(phase: Int) {
        val firstDayOfPhase = ((phase.coerceIn(1, 4) - 1) * 25) + 1
        selectDay(firstDayOfPhase)
    }

    fun toggleTask(task: ChallengeTaskEntity) {
        viewModelScope.launch {
            repository.saveChallengeTask(task.copy(isCompleted = !task.isCompleted))
        }
    }

    fun saveTask(
        existingId: Long = 0L,
        title: String,
        category: String,
        durationLabel: String,
        isHabit: Boolean
    ) {
        if (title.isBlank()) return
        viewModelScope.launch {
            val day = selectedDayFlow.value
            repository.saveChallengeTask(
                ChallengeTaskEntity(
                    id = existingId,
                    dayNumber = day,
                    title = title.trim(),
                    category = category.trim().ifBlank { "General" },
                    durationLabel = durationLabel.trim().ifBlank { "30m" },
                    isHabit = isHabit
                )
            )
        }
    }

    fun deleteTask(task: ChallengeTaskEntity) {
        viewModelScope.launch { repository.deleteChallengeTask(task) }
    }

    fun saveNotes(notes: String) {
        viewModelScope.launch {
            val day = selectedDayFlow.value
            val currentCompleted = uiState.value.allDays[day]?.isCompleted ?: false
            repository.saveChallengeDayNotes(day, currentCompleted, notes)
        }
    }

    fun markSelectedDayComplete(complete: Boolean) {
        viewModelScope.launch {
            val day = selectedDayFlow.value
            val currentNotes = uiState.value.allDays[day]?.notes ?: ""
            repository.toggleChallengeDayCompleted(day, complete, currentNotes)
            if (complete && day < 100) {
                selectDay(day + 1)
            }
        }
    }

    fun resetChallenge() {
        viewModelScope.launch {
            repository.resetChallenge()
            selectedDayFlow.value = 1
        }
    }
}
