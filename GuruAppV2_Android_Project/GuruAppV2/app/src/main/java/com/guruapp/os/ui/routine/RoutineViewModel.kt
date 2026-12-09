package com.guruapp.os.ui.routine

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.guruapp.os.data.local.entities.DailyTaskEntity
import com.guruapp.os.data.repository.GuruRepository
import com.guruapp.os.worker.ReminderScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class RoutineUiState(
    val allTasks: List<DailyTaskEntity> = emptyList(),
    val todayTasks: List<DailyTaskEntity> = emptyList(),
    val morningRoutine: List<DailyTaskEntity> = emptyList(),
    val eveningRoutine: List<DailyTaskEntity> = emptyList(),
    val historyTasks: List<DailyTaskEntity> = emptyList()
) {
    val pendingTodayCount: Int get() = todayTasks.count { !it.isCompleted }
    val completedTodayCount: Int get() = todayTasks.count { it.isCompleted }
}

@HiltViewModel
class RoutineViewModel @Inject constructor(
    private val repository: GuruRepository,
    private val reminderScheduler: ReminderScheduler
) : ViewModel() {

    private val todayEpochDay = LocalDate.now().toEpochDay()

    val uiState: StateFlow<RoutineUiState> = repository.taskDao.observeAllTasks()
        .map { tasks ->
            val today = tasks.filter { it.dateEpochDay == todayEpochDay || it.isRecurring }
            RoutineUiState(
                allTasks = tasks,
                todayTasks = today,
                morningRoutine = tasks.filter { it.routineType == "Morning Routine" },
                eveningRoutine = tasks.filter { it.routineType == "Evening Routine" },
                historyTasks = tasks.filter { it.dateEpochDay < todayEpochDay || it.isCompleted }
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = RoutineUiState()
        )

    fun toggleCompleted(task: DailyTaskEntity) {
        viewModelScope.launch {
            repository.saveDailyTask(task.copy(isCompleted = !task.isCompleted))
        }
    }

    fun saveTask(task: DailyTaskEntity) {
        viewModelScope.launch {
            repository.saveDailyTask(task)
            if (task.reminderEnabled) {
                reminderScheduler.scheduleOneTimeReminder(
                    delayMinutes = 30L,
                    title = "Task Reminder: ${task.title}",
                    message = "${task.startTime} - ${task.endTime} • Priority: ${task.priority}",
                    notificationId = (5000 + (task.title.hashCode() and 0x3FF))
                )
            }
        }
    }

    fun deleteTask(task: DailyTaskEntity) {
        viewModelScope.launch { repository.deleteDailyTask(task) }
    }
}
