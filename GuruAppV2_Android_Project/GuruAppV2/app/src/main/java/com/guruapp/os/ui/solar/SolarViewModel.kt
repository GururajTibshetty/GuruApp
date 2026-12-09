package com.guruapp.os.ui.solar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.guruapp.os.data.local.entities.SolarInventoryEntity
import com.guruapp.os.data.local.entities.SolarLeadEntity
import com.guruapp.os.data.local.entities.SolarProjectEntity
import com.guruapp.os.data.local.entities.SolarQuotationEntity
import com.guruapp.os.data.local.entities.SolarTransactionEntity
import com.guruapp.os.data.repository.GuruRepository
import com.guruapp.os.worker.ReminderScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SolarUiState(
    val leads: List<SolarLeadEntity> = emptyList(),
    val projects: List<SolarProjectEntity> = emptyList(),
    val quotations: List<SolarQuotationEntity> = emptyList(),
    val transactions: List<SolarTransactionEntity> = emptyList(),
    val inventory: List<SolarInventoryEntity> = emptyList()
) {
    val totalLeads: Int get() = leads.size
    val activeProjects: Int get() = projects.count { it.status == "Active" }
    val completedProjects: Int get() = projects.count { it.status == "Completed" }
    val pendingQuotations: Int get() = quotations.count { it.status == "Pending" || it.status == "Sent" }
    val totalRevenue: Double get() = transactions.filter { it.type == "INCOME" }.sumOf { it.amount }
    val totalExpenses: Double get() = transactions.filter { it.type == "EXPENSE" }.sumOf { it.amount }
    val netProfit: Double get() = totalRevenue - totalExpenses
}

@HiltViewModel
class SolarViewModel @Inject constructor(
    private val repository: GuruRepository,
    private val reminderScheduler: ReminderScheduler
) : ViewModel() {

    val uiState: StateFlow<SolarUiState> = combine(
        repository.solarDao.observeLeads(),
        repository.solarDao.observeProjects(),
        repository.solarDao.observeQuotations(),
        repository.solarDao.observeTransactions(),
        repository.solarDao.observeInventory()
    ) { leads, projects, quotations, transactions, inventory ->
        SolarUiState(
            leads = leads,
            projects = projects,
            quotations = quotations,
            transactions = transactions,
            inventory = inventory
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SolarUiState()
    )

    fun saveLead(lead: SolarLeadEntity, scheduleFollowUpMinutes: Long? = null) {
        viewModelScope.launch {
            repository.saveLead(lead)
            if (scheduleFollowUpMinutes != null && scheduleFollowUpMinutes > 0) {
                reminderScheduler.scheduleOneTimeReminder(
                    delayMinutes = scheduleFollowUpMinutes,
                    title = "Solar Lead Follow-up: ${lead.customerName}",
                    message = "Call ${lead.phone} regarding ${lead.systemSizeKw} kW solar inquiry.",
                    notificationId = (2000 + (lead.customerName.hashCode() and 0x3FF))
                )
            }
        }
    }

    fun deleteLead(lead: SolarLeadEntity) = viewModelScope.launch { repository.deleteLead(lead) }

    fun saveProject(project: SolarProjectEntity) = viewModelScope.launch { repository.saveProject(project) }
    fun deleteProject(project: SolarProjectEntity) = viewModelScope.launch { repository.deleteProject(project) }

    fun saveQuotation(quotation: SolarQuotationEntity) = viewModelScope.launch { repository.saveQuotation(quotation) }
    fun deleteQuotation(quotation: SolarQuotationEntity) = viewModelScope.launch { repository.deleteQuotation(quotation) }

    fun saveTransaction(tx: SolarTransactionEntity) = viewModelScope.launch { repository.saveTransaction(tx) }
    fun deleteTransaction(tx: SolarTransactionEntity) = viewModelScope.launch { repository.deleteTransaction(tx) }

    fun saveInventory(item: SolarInventoryEntity) = viewModelScope.launch { repository.saveInventoryItem(item) }
    fun deleteInventory(item: SolarInventoryEntity) = viewModelScope.launch { repository.deleteInventoryItem(item) }
}
