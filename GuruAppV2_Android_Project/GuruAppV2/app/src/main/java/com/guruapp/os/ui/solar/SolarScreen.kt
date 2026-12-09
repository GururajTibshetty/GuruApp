package com.guruapp.os.ui.solar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.SolarPower
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.guruapp.os.data.local.entities.SolarInventoryEntity
import com.guruapp.os.data.local.entities.SolarLeadEntity
import com.guruapp.os.data.local.entities.SolarProjectEntity
import com.guruapp.os.data.local.entities.SolarQuotationEntity
import com.guruapp.os.data.local.entities.SolarTransactionEntity
import com.guruapp.os.data.repository.GuruRepository
import com.guruapp.os.ui.components.BarChartPoint
import com.guruapp.os.ui.components.GuruBarChart
import com.guruapp.os.ui.components.GuruCard
import com.guruapp.os.ui.components.GuruEmptyState
import com.guruapp.os.ui.components.GuruFilterChipRow
import com.guruapp.os.ui.components.GuruSectionBanner
import com.guruapp.os.ui.components.GuruStatTile
import com.guruapp.os.ui.components.GuruTopHeader
import com.guruapp.os.ui.theme.AccentBlue
import com.guruapp.os.ui.theme.AccentOrange
import com.guruapp.os.ui.theme.AccentRed
import com.guruapp.os.ui.theme.DeepBlack
import com.guruapp.os.ui.theme.EmeraldGreen
import com.guruapp.os.ui.theme.GoldPrimary

@Composable
fun SolarScreen(
    viewModel: SolarViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val sections = listOf("Leads", "Projects", "Quotations", "Finance", "Inventory", "Reports")
    var selectedSection by remember { mutableStateOf("Leads") }

    var editingLead by remember { mutableStateOf<SolarLeadEntity?>(null) }
    var showLeadDialog by remember { mutableStateOf(false) }

    var editingProject by remember { mutableStateOf<SolarProjectEntity?>(null) }
    var showProjectDialog by remember { mutableStateOf(false) }

    var editingQuotation by remember { mutableStateOf<SolarQuotationEntity?>(null) }
    var showQuotationDialog by remember { mutableStateOf(false) }

    var editingTx by remember { mutableStateOf<SolarTransactionEntity?>(null) }
    var showTxDialog by remember { mutableStateOf(false) }

    var editingInv by remember { mutableStateOf<SolarInventoryEntity?>(null) }
    var showInvDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            if (selectedSection != "Reports") {
                FloatingActionButton(
                    onClick = {
                        when (selectedSection) {
                            "Leads" -> { editingLead = null; showLeadDialog = true }
                            "Projects" -> { editingProject = null; showProjectDialog = true }
                            "Quotations" -> { editingQuotation = null; showQuotationDialog = true }
                            "Finance" -> { editingTx = null; showTxDialog = true }
                            "Inventory" -> { editingInv = null; showInvDialog = true }
                        }
                    },
                    containerColor = GoldPrimary,
                    contentColor = DeepBlack
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Record")
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                GuruTopHeader(
                    title = "Solar EPC Business",
                    subtitle = "Leads, Installations, Inventory & Profit Analytics"
                )
            }

            item {
                GuruSectionBanner(
                    title = "Solar EPC Command Center",
                    subtitle = "Net Profit: ${GuruRepository.formatInr(state.netProfit)} • Active: ${state.activeProjects} • Completed: ${state.completedProjects}",
                    gradientStart = Color(0xFF1E3A5F),
                    gradientEnd = Color(0xFF8A5A0A),
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // Dashboard Statistics Row 1
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GuruStatTile("Total Leads", "${state.totalLeads}", GoldPrimary, Modifier.weight(1f))
                    GuruStatTile("Active Proj", "${state.activeProjects}", AccentBlue, Modifier.weight(1f))
                    GuruStatTile("Completed", "${state.completedProjects}", EmeraldGreen, Modifier.weight(1f))
                    GuruStatTile("Pending Q", "${state.pendingQuotations}", AccentOrange, Modifier.weight(1f))
                }
            }

            // Dashboard Statistics Row 2
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GuruStatTile("Revenue", GuruRepository.formatInr(state.totalRevenue), EmeraldGreen, Modifier.weight(1f))
                    GuruStatTile("Expenses", GuruRepository.formatInr(state.totalExpenses), AccentRed, Modifier.weight(1f))
                    GuruStatTile("Net Profit", GuruRepository.formatInr(state.netProfit), GoldPrimary, Modifier.weight(1f))
                }
            }

            item {
                GuruFilterChipRow(
                    options = sections,
                    selected = selectedSection,
                    onSelect = { selectedSection = it }
                )
            }

            when (selectedSection) {
                "Leads" -> {
                    if (state.leads.isEmpty()) {
                        item {
                            GuruEmptyState(
                                icon = Icons.Default.PersonAdd,
                                title = "No Solar Leads Yet",
                                subtitle = "Tap + to add a customer inquiry and set follow-up reminders.",
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    } else {
                        items(state.leads, key = { it.id }) { lead ->
                            GuruCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(lead.customerName, style = MaterialTheme.typography.titleMedium, color = GoldPrimary)
                                        Text("${lead.phone} • ${lead.systemSizeKw} kW • ${lead.status}", style = MaterialTheme.typography.bodyMedium)
                                        if (lead.address.isNotBlank()) {
                                            Text(lead.address, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        if (lead.notes.isNotBlank()) {
                                            Text(lead.notes, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                    IconButton(onClick = { editingLead = lead; showLeadDialog = true }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit Lead", tint = GoldPrimary)
                                    }
                                    IconButton(onClick = { viewModel.deleteLead(lead) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete Lead", tint = AccentRed)
                                    }
                                }
                            }
                        }
                    }
                }

                "Projects" -> {
                    if (state.projects.isEmpty()) {
                        item {
                            GuruEmptyState(
                                icon = Icons.Default.SolarPower,
                                title = "No Solar Projects",
                                subtitle = "Tap + to track rooftop/ground-mount installations, panels, inverters & payments.",
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    } else {
                        items(state.projects, key = { it.id }) { project ->
                            GuruCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(project.projectName, style = MaterialTheme.typography.titleMedium, color = GoldPrimary)
                                        Text("${project.customerName} • ${project.capacityKw} kW • ${project.status} (${project.installationStage})", style = MaterialTheme.typography.bodyMedium)
                                        Text("Panel: ${project.panelDetails.ifBlank { "-" }} | Inverter: ${project.inverterDetails.ifBlank { "-" }}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("Value: ${GuruRepository.formatInr(project.totalValue)} • Paid: ${GuruRepository.formatInr(project.amountPaid)}", style = MaterialTheme.typography.labelSmall, color = EmeraldGreen)
                                    }
                                    IconButton(onClick = { editingProject = project; showProjectDialog = true }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit Project", tint = GoldPrimary)
                                    }
                                    IconButton(onClick = { viewModel.deleteProject(project) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete Project", tint = AccentRed)
                                    }
                                }
                            }
                        }
                    }
                }

                "Quotations" -> {
                    if (state.quotations.isEmpty()) {
                        item {
                            GuruEmptyState(
                                icon = Icons.Default.ReceiptLong,
                                title = "No Quotations Created",
                                subtitle = "Tap + to create a solar EPC quotation and track approval status.",
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    } else {
                        items(state.quotations, key = { it.id }) { q ->
                            GuruCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(q.customerName, style = MaterialTheme.typography.titleMedium, color = GoldPrimary)
                                        Text("${q.systemSizeKw} kW • ${GuruRepository.formatInr(q.quotedAmount)} • ${q.status}", style = MaterialTheme.typography.bodyMedium)
                                        if (q.notes.isNotBlank()) {
                                            Text(q.notes, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                    IconButton(onClick = { editingQuotation = q; showQuotationDialog = true }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit Quotation", tint = GoldPrimary)
                                    }
                                    IconButton(onClick = { viewModel.deleteQuotation(q) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete Quotation", tint = AccentRed)
                                    }
                                }
                            }
                        }
                    }
                }

                "Finance" -> {
                    if (state.transactions.isEmpty()) {
                        item {
                            GuruEmptyState(
                                icon = Icons.Default.WbSunny,
                                title = "No Income or Expense Records",
                                subtitle = "Tap + to record customer payments, panel purchases, or installation expenses.",
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    } else {
                        items(state.transactions, key = { it.id }) { tx ->
                            val isIncome = tx.type == "INCOME"
                            GuruCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(tx.title, style = MaterialTheme.typography.titleMedium)
                                        Text("${tx.category} • ${tx.type}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Text(
                                        text = "${if (isIncome) "+" else "-"}${GuruRepository.formatInr(tx.amount)}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isIncome) EmeraldGreen else AccentRed
                                    )
                                    IconButton(onClick = { editingTx = tx; showTxDialog = true }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit Transaction", tint = GoldPrimary)
                                    }
                                    IconButton(onClick = { viewModel.deleteTransaction(tx) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete Transaction", tint = AccentRed)
                                    }
                                }
                            }
                        }
                    }
                }

                "Inventory" -> {
                    if (state.inventory.isEmpty()) {
                        item {
                            GuruEmptyState(
                                icon = Icons.Default.Inventory2,
                                title = "No Inventory Items",
                                subtitle = "Tap + to track solar panels, inverters, structures, ACDB/DCDB & cables.",
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    } else {
                        items(state.inventory, key = { it.id }) { item ->
                            val lowStock = item.quantity <= item.reorderLevel
                            GuruCard(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                                borderColor = if (lowStock) AccentRed.copy(alpha = 0.7f) else MaterialTheme.colorScheme.outline
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(item.itemName, style = MaterialTheme.typography.titleMedium, color = GoldPrimary)
                                        Text("${item.category} • ${item.brandModel.ifBlank { "Standard" }}", style = MaterialTheme.typography.bodyMedium)
                                        Text(
                                            text = "Stock: ${item.quantity} ${item.unit}${if (lowStock) " (LOW STOCK)" else ""} • Unit: ${GuruRepository.formatInr(item.unitPrice)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (lowStock) AccentRed else EmeraldGreen
                                        )
                                    }
                                    IconButton(onClick = { editingInv = item; showInvDialog = true }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit Item", tint = GoldPrimary)
                                    }
                                    IconButton(onClick = { viewModel.deleteInventory(item) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete Item", tint = AccentRed)
                                    }
                                }
                            }
                        }
                    }
                }

                "Reports" -> {
                    item {
                        GuruCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                            Text("Sales & Profit Analytics", style = MaterialTheme.typography.titleMedium, color = GoldPrimary)
                            Spacer(modifier = Modifier.height(12.dp))
                            GuruBarChart(
                                points = listOf(
                                    BarChartPoint("Revenue", state.totalRevenue.toFloat(), EmeraldGreen),
                                    BarChartPoint("Expenses", state.totalExpenses.toFloat(), AccentRed),
                                    BarChartPoint("Profit", state.netProfit.coerceAtLeast(0.0).toFloat(), GoldPrimary)
                                )
                            )
                        }
                    }
                    item {
                        GuruCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                            Text("Pipeline Conversion Summary", style = MaterialTheme.typography.titleMedium, color = GoldPrimary)
                            Spacer(modifier = Modifier.height(8.dp))
                            val totalCapacityKw = state.projects.sumOf { it.capacityKw }
                            val totalReceivable = state.projects.sumOf { (it.totalValue - it.amountPaid).coerceAtLeast(0.0) }
                            Text("Total Installed / Active Capacity: ${"%.1f".format(totalCapacityKw)} kW", style = MaterialTheme.typography.bodyMedium)
                            Text("Pending Project Receivables: ${GuruRepository.formatInr(totalReceivable)}", style = MaterialTheme.typography.bodyMedium, color = AccentOrange)
                            Text("Low Stock Inventory Alerts: ${state.inventory.count { it.quantity <= it.reorderLevel }}", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }

    if (showLeadDialog) {
        LeadDialog(
            initial = editingLead,
            onDismiss = { showLeadDialog = false },
            onSave = { lead, reminderMinutes ->
                viewModel.saveLead(lead, reminderMinutes)
                showLeadDialog = false
            }
        )
    }

    if (showProjectDialog) {
        ProjectDialog(
            initial = editingProject,
            onDismiss = { showProjectDialog = false },
            onSave = { project ->
                viewModel.saveProject(project)
                showProjectDialog = false
            }
        )
    }

    if (showQuotationDialog) {
        QuotationDialog(
            initial = editingQuotation,
            onDismiss = { showQuotationDialog = false },
            onSave = { q ->
                viewModel.saveQuotation(q)
                showQuotationDialog = false
            }
        )
    }

    if (showTxDialog) {
        TransactionDialog(
            initial = editingTx,
            onDismiss = { showTxDialog = false },
            onSave = { tx ->
                viewModel.saveTransaction(tx)
                showTxDialog = false
            }
        )
    }

    if (showInvDialog) {
        InventoryDialog(
            initial = editingInv,
            onDismiss = { showInvDialog = false },
            onSave = { inv ->
                viewModel.saveInventory(inv)
                showInvDialog = false
            }
        )
    }
}

@Composable
private fun LeadDialog(
    initial: SolarLeadEntity?,
    onDismiss: () -> Unit,
    onSave: (SolarLeadEntity, Long?) -> Unit
) {
    var name by remember { mutableStateOf(initial?.customerName ?: "") }
    var phone by remember { mutableStateOf(initial?.phone ?: "") }
    var email by remember { mutableStateOf(initial?.email ?: "") }
    var address by remember { mutableStateOf(initial?.address ?: "") }
    var sizeKw by remember { mutableStateOf(initial?.systemSizeKw?.toString() ?: "3.0") }
    var status by remember { mutableStateOf(initial?.status ?: "New") }
    var notes by remember { mutableStateOf(initial?.notes ?: "") }
    var setFollowUp by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Solar Lead" else "Edit Solar Lead") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Customer Name") }, singleLine = true)
                OutlinedTextField(phone, { phone = it }, label = { Text("Phone") }, singleLine = true)
                OutlinedTextField(email, { email = it }, label = { Text("Email") }, singleLine = true)
                OutlinedTextField(address, { address = it }, label = { Text("Site Address") }, singleLine = true)
                OutlinedTextField(sizeKw, { sizeKw = it }, label = { Text("System Size (kW)") }, singleLine = true)
                OutlinedTextField(status, { status = it }, label = { Text("Status (New/Quoted/Converted)") }, singleLine = true)
                OutlinedTextField(notes, { notes = it }, label = { Text("Notes") })
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = setFollowUp, onCheckedChange = { setFollowUp = it })
                    Text("Remind me to follow up in 24h")
                }
            }
        },
        confirmButton = {
            Button(
                enabled = name.isNotBlank(),
                onClick = {
                    onSave(
                        SolarLeadEntity(
                            id = initial?.id ?: 0L,
                            customerName = name.trim(),
                            phone = phone.trim(),
                            email = email.trim(),
                            address = address.trim(),
                            systemSizeKw = sizeKw.toDoubleOrNull() ?: 3.0,
                            status = status.trim().ifBlank { "New" },
                            notes = notes.trim()
                        ),
                        if (setFollowUp) 24L * 60L else null
                    )
                }
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun ProjectDialog(
    initial: SolarProjectEntity?,
    onDismiss: () -> Unit,
    onSave: (SolarProjectEntity) -> Unit
) {
    var projectName by remember { mutableStateOf(initial?.projectName ?: "") }
    var customer by remember { mutableStateOf(initial?.customerName ?: "") }
    var capacity by remember { mutableStateOf(initial?.capacityKw?.toString() ?: "5.0") }
    var panels by remember { mutableStateOf(initial?.panelDetails ?: "") }
    var inverter by remember { mutableStateOf(initial?.inverterDetails ?: "") }
    var status by remember { mutableStateOf(initial?.status ?: "Active") }
    var stage by remember { mutableStateOf(initial?.installationStage ?: "Survey") }
    var totalVal by remember { mutableStateOf(initial?.totalValue?.toString() ?: "0") }
    var paid by remember { mutableStateOf(initial?.amountPaid?.toString() ?: "0") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Solar Project" else "Edit Solar Project") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(projectName, { projectName = it }, label = { Text("Project Name") }, singleLine = true)
                OutlinedTextField(customer, { customer = it }, label = { Text("Customer Name") }, singleLine = true)
                OutlinedTextField(capacity, { capacity = it }, label = { Text("Capacity (kW)") }, singleLine = true)
                OutlinedTextField(panels, { panels = it }, label = { Text("Solar Panel Model & Qty") }, singleLine = true)
                OutlinedTextField(inverter, { inverter = it }, label = { Text("Inverter Brand & kVA") }, singleLine = true)
                OutlinedTextField(status, { status = it }, label = { Text("Status (Active/Completed/On Hold)") }, singleLine = true)
                OutlinedTextField(stage, { stage = it }, label = { Text("Stage (Survey/Install/Commissioned)") }, singleLine = true)
                OutlinedTextField(totalVal, { totalVal = it }, label = { Text("Project Value (₹)") }, singleLine = true)
                OutlinedTextField(paid, { paid = it }, label = { Text("Amount Paid (₹)") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(
                enabled = projectName.isNotBlank(),
                onClick = {
                    onSave(
                        SolarProjectEntity(
                            id = initial?.id ?: 0L,
                            projectName = projectName.trim(),
                            customerName = customer.trim(),
                            capacityKw = capacity.toDoubleOrNull() ?: 5.0,
                            panelDetails = panels.trim(),
                            inverterDetails = inverter.trim(),
                            status = status.trim().ifBlank { "Active" },
                            installationStage = stage.trim().ifBlank { "Survey" },
                            totalValue = totalVal.toDoubleOrNull() ?: 0.0,
                            amountPaid = paid.toDoubleOrNull() ?: 0.0
                        )
                    )
                }
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun QuotationDialog(
    initial: SolarQuotationEntity?,
    onDismiss: () -> Unit,
    onSave: (SolarQuotationEntity) -> Unit
) {
    var customer by remember { mutableStateOf(initial?.customerName ?: "") }
    var sizeKw by remember { mutableStateOf(initial?.systemSizeKw?.toString() ?: "3.0") }
    var amount by remember { mutableStateOf(initial?.quotedAmount?.toString() ?: "0") }
    var status by remember { mutableStateOf(initial?.status ?: "Pending") }
    var notes by remember { mutableStateOf(initial?.notes ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "New Quotation" else "Edit Quotation") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(customer, { customer = it }, label = { Text("Customer Name") }, singleLine = true)
                OutlinedTextField(sizeKw, { sizeKw = it }, label = { Text("System Size (kW)") }, singleLine = true)
                OutlinedTextField(amount, { amount = it }, label = { Text("Quoted Amount (₹)") }, singleLine = true)
                OutlinedTextField(status, { status = it }, label = { Text("Status (Pending/Sent/Approved/Rejected)") }, singleLine = true)
                OutlinedTextField(notes, { notes = it }, label = { Text("Proposal Notes") })
            }
        },
        confirmButton = {
            Button(
                enabled = customer.isNotBlank(),
                onClick = {
                    onSave(
                        SolarQuotationEntity(
                            id = initial?.id ?: 0L,
                            customerName = customer.trim(),
                            systemSizeKw = sizeKw.toDoubleOrNull() ?: 3.0,
                            quotedAmount = amount.toDoubleOrNull() ?: 0.0,
                            status = status.trim().ifBlank { "Pending" },
                            notes = notes.trim()
                        )
                    )
                }
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun TransactionDialog(
    initial: SolarTransactionEntity?,
    onDismiss: () -> Unit,
    onSave: (SolarTransactionEntity) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var type by remember { mutableStateOf(initial?.type ?: "INCOME") }
    var category by remember { mutableStateOf(initial?.category ?: "Project Payment") }
    var amount by remember { mutableStateOf(initial?.amount?.toString() ?: "0") }
    var notes by remember { mutableStateOf(initial?.notes ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Income / Expense" else "Edit Transaction") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("Title") }, singleLine = true)
                OutlinedTextField(type, { type = it.uppercase() }, label = { Text("Type (INCOME or EXPENSE)") }, singleLine = true)
                OutlinedTextField(category, { category = it }, label = { Text("Category") }, singleLine = true)
                OutlinedTextField(amount, { amount = it }, label = { Text("Amount (₹)") }, singleLine = true)
                OutlinedTextField(notes, { notes = it }, label = { Text("Notes") })
            }
        },
        confirmButton = {
            Button(
                enabled = title.isNotBlank(),
                onClick = {
                    onSave(
                        SolarTransactionEntity(
                            id = initial?.id ?: 0L,
                            title = title.trim(),
                            type = if (type.trim().equals("EXPENSE", ignoreCase = true)) "EXPENSE" else "INCOME",
                            category = category.trim().ifBlank { "General" },
                            amount = amount.toDoubleOrNull() ?: 0.0,
                            notes = notes.trim()
                        )
                    )
                }
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun InventoryDialog(
    initial: SolarInventoryEntity?,
    onDismiss: () -> Unit,
    onSave: (SolarInventoryEntity) -> Unit
) {
    var itemName by remember { mutableStateOf(initial?.itemName ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: "Solar Panel") }
    var brand by remember { mutableStateOf(initial?.brandModel ?: "") }
    var qty by remember { mutableStateOf(initial?.quantity?.toString() ?: "0") }
    var unit by remember { mutableStateOf(initial?.unit ?: "pcs") }
    var reorder by remember { mutableStateOf(initial?.reorderLevel?.toString() ?: "5") }
    var price by remember { mutableStateOf(initial?.unitPrice?.toString() ?: "0") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Material / Stock" else "Edit Material") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(itemName, { itemName = it }, label = { Text("Item Name") }, singleLine = true)
                OutlinedTextField(category, { category = it }, label = { Text("Category (Panel/Inverter/Cable)") }, singleLine = true)
                OutlinedTextField(brand, { brand = it }, label = { Text("Brand & Model") }, singleLine = true)
                OutlinedTextField(qty, { qty = it }, label = { Text("Quantity") }, singleLine = true)
                OutlinedTextField(unit, { unit = it }, label = { Text("Unit (pcs/m/set)") }, singleLine = true)
                OutlinedTextField(reorder, { reorder = it }, label = { Text("Reorder Alert Level") }, singleLine = true)
                OutlinedTextField(price, { price = it }, label = { Text("Unit Price (₹)") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(
                enabled = itemName.isNotBlank(),
                onClick = {
                    onSave(
                        SolarInventoryEntity(
                            id = initial?.id ?: 0L,
                            itemName = itemName.trim(),
                            category = category.trim().ifBlank { "Solar Panel" },
                            brandModel = brand.trim(),
                            quantity = qty.toIntOrNull() ?: 0,
                            unit = unit.trim().ifBlank { "pcs" },
                            reorderLevel = reorder.toIntOrNull() ?: 5,
                            unitPrice = price.toDoubleOrNull() ?: 0.0
                        )
                    )
                }
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
