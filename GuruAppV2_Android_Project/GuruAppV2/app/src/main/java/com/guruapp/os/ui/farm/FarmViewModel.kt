package com.guruapp.os.ui.farm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.guruapp.os.data.local.entities.FarmActivityEntity
import com.guruapp.os.data.local.entities.FarmFieldEntity
import com.guruapp.os.data.repository.GuruRepository
import com.guruapp.os.worker.ReminderScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class FarmUiState(
    val fields: List<FarmFieldEntity> = emptyList(),
    val activities: List<FarmActivityEntity> = emptyList()
) {
    val totalAcres: Double get() = fields.sumOf { it.areaAcres }
    val totalExpenses: Double get() = activities.sumOf { it.costAmount }
    val totalIncome: Double get() = activities.sumOf { it.incomeAmount }
    val netFarmProfit: Double get() = totalIncome - totalExpenses
}

@HiltViewModel
class FarmViewModel @Inject constructor(
    private val repository: GuruRepository,
    private val reminderScheduler: ReminderScheduler
) : ViewModel() {

    val uiState: StateFlow<FarmUiState> = combine(
        repository.farmDao.observeFields(),
        repository.farmDao.observeActivities()
    ) { fields, activities ->
        FarmUiState(fields = fields, activities = activities)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = FarmUiState()
    )

    fun saveField(field: FarmFieldEntity) {
        viewModelScope.launch { repository.saveFarmField(field) }
    }

    fun deleteField(field: FarmFieldEntity) {
        viewModelScope.launch { repository.deleteFarmField(field) }
    }

    fun saveActivity(activity: FarmActivityEntity) {
        viewModelScope.launch {
            repository.saveFarmActivity(activity)
            if (activity.isReminderSet) {
                reminderScheduler.scheduleOneTimeReminder(
                    delayMinutes = 24L * 60L,
                    title = "Farm Activity: ${activity.activityType}",
                    message = "${activity.title} (${activity.fieldName.ifBlank { "Farm" }})",
                    notificationId = (4000 + (activity.title.hashCode() and 0x3FF))
                )
            }
        }
    }

    fun deleteActivity(activity: FarmActivityEntity) {
        viewModelScope.launch { repository.deleteFarmActivity(activity) }
    }
}
