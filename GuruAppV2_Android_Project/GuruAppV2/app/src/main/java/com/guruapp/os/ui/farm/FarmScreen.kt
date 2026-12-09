package com.guruapp.os.ui.farm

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
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Eco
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
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.guruapp.os.data.local.entities.FarmActivityEntity
import com.guruapp.os.data.local.entities.FarmFieldEntity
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
import com.guruapp.os.ui.theme.AccentRed
import com.guruapp.os.ui.theme.DeepBlack
import com.guruapp.os.ui.theme.EmeraldGreen
import com.guruapp.os.ui.theme.GoldPrimary

@Composable
fun FarmScreen(
    onBack: () -> Unit,
    viewModel: FarmViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val tabs = listOf("Fields & Crops", "Irrigation", "Fertilizer", "Labour & Cost", "Harvest", "Seasonal Plan", "Reports")
    var selectedTab by remember { mutableStateOf("Fields & Crops") }

    var editingField by remember { mutableStateOf<FarmFieldEntity?>(null) }
    var showFieldDialog by remember { mutableStateOf(false) }

    var editingActivity by remember { mutableStateOf<FarmActivityEntity?>(null) }
    var showActivityDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            if (selectedTab != "Reports") {
                FloatingActionButton(
                    onClick = {
                        if (selectedTab == "Fields & Crops") {
                            editingField = null
                            showFieldDialog = true
                        } else {
                            editingActivity = null
                            showActivityDialog = true
                        }
                    },
                    containerColor = EmeraldGreen,
                    contentColor = DeepBlack
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Farm Record")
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
                    title = "Farm Management",
                    subtitle = "Fields, Crops, Irrigation, Fertilizers & Harvest",
                    onBack = onBack
                )
            }

            item {
                GuruSectionBanner(
                    title = "Farm Operations Dashboard",
                    subtitle = "${state.fields.size} Fields (${"%.1f".format(state.totalAcres)} acres) • Net: ${GuruRepository.formatInr(state.netFarmProfit)}",
                    gradientStart = Color(0xFF0E3A24),
                    gradientEnd = Color(0xFF1B4332),
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GuruStatTile("Acres", "${"%.1f".format(state.totalAcres)}", EmeraldGreen, Modifier.weight(1f))
                    GuruStatTile("Income", GuruRepository.formatInr(state.totalIncome), GoldPrimary, Modifier.weight(1f))
                    GuruStatTile("Expenses", GuruRepository.formatInr(state.totalExpenses), AccentRed, Modifier.weight(1f))
                }
            }

            item {
                GuruFilterChipRow(
                    options = tabs,
                    selected = selectedTab,
                    onSelect = { selectedTab = it }
                )
            }

            when (selectedTab) {
                "Fields & Crops" -> {
                    if (state.fields.isEmpty()) {
                        item {
                            GuruEmptyState(
                                icon = Icons.Default.Agriculture,
                                title = "No Farm Fields Added",
                                subtitle = "Tap + to add your land parcels, soil type, crop, and growth stage.",
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    } else {
                        items(state.fields, key = { it.id }) { field ->
                            GuruCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(field.fieldName, style = MaterialTheme.typography.titleMedium, color = EmeraldGreen)
                                        Text(
                                            "${field.currentCrop} • ${field.growthStage} • ${field.areaAcres} acres",
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                        Text(
                                            "Soil: ${field.soilType}${if (field.location.isNotBlank()) " • ${field.location}" else ""}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(onClick = { editingField = field; showFieldDialog = true }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit Field", tint = GoldPrimary)
                                    }
                                    IconButton(onClick = { viewModel.deleteField(field) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete Field", tint = AccentRed)
                                    }
                                }
                            }
                        }
                    }
                }

                "Reports" -> {
                    item {
                        GuruCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                            Text("Farm Financial Summary", style = MaterialTheme.typography.titleMedium, color = GoldPrimary)
                            Spacer(modifier = Modifier.height(12.dp))
                            GuruBarChart(
                                points = listOf(
                                    BarChartPoint("Income", state.totalIncome.toFloat(), EmeraldGreen),
                                    BarChartPoint("Expense", state.totalExpenses.toFloat(), AccentRed),
                                    BarChartPoint("Profit", state.netFarmProfit.coerceAtLeast(0.0).toFloat(), GoldPrimary)
                                )
                            )
                        }
                    }
                    item {
                        GuruCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                            Text("Activity Breakdown", style = MaterialTheme.typography.titleMedium, color = GoldPrimary)
                            Spacer(modifier = Modifier.height(6.dp))
                            val grouped = state.activities.groupBy { it.activityType }
                            if (grouped.isEmpty()) {
                                Text("No farm activity records logged yet.", style = MaterialTheme.typography.bodyMedium)
                            } else {
                                grouped.forEach { (type, list) ->
                                    Text(
                                        "$type: ${list.size} records • Cost ${GuruRepository.formatInr(list.sumOf { it.costAmount })}",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                    }
                }

                else -> {
                    val activityTypeFilter = when (selectedTab) {
                        "Irrigation" -> "Irrigation"
                        "Fertilizer" -> "Fertilizer & Pesticide"
                        "Labour & Cost" -> "Labour"
                        "Harvest" -> "Harvest"
                        else -> "Seasonal Plan"
                    }
                    val matching = state.activities.filter { it.activityType == activityTypeFilter }
                    if (matching.isEmpty()) {
                        item {
                            GuruEmptyState(
                                icon = Icons.Default.Eco,
                                title = "No $activityTypeFilter Records",
                                subtitle = "Tap + to log $activityTypeFilter details, costs, or reminders.",
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    } else {
                        items(matching, key = { it.id }) { act ->
                            GuruCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(act.title, style = MaterialTheme.typography.titleMedium, color = GoldPrimary)
                                        Text(
                                            "${act.fieldName.ifBlank { "All Fields" }} • ${act.productOrMethod.ifBlank { act.activityType }} ${act.quantityLabel}",
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                        Text(
                                            "Cost: ${GuruRepository.formatInr(act.costAmount)} • Income: ${GuruRepository.formatInr(act.incomeAmount)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = AccentBlue
                                        )
                                    }
                                    IconButton(onClick = { editingActivity = act; showActivityDialog = true }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit Activity", tint = GoldPrimary)
                                    }
                                    IconButton(onClick = { viewModel.deleteActivity(act) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete Activity", tint = AccentRed)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showFieldDialog) {
        FarmFieldDialog(
            initial = editingField,
            onDismiss = { showFieldDialog = false },
            onSave = { field ->
                viewModel.saveField(field)
                showFieldDialog = false
            }
        )
    }

    if (showActivityDialog) {
        val defaultType = when (selectedTab) {
            "Irrigation" -> "Irrigation"
            "Fertilizer" -> "Fertilizer & Pesticide"
            "Labour & Cost" -> "Labour"
            "Harvest" -> "Harvest"
            else -> "Seasonal Plan"
        }
        FarmActivityDialog(
            defaultType = defaultType,
            initial = editingActivity,
            onDismiss = { showActivityDialog = false },
            onSave = { act ->
                viewModel.saveActivity(act)
                showActivityDialog = false
            }
        )
    }
}

@Composable
private fun FarmFieldDialog(
    initial: FarmFieldEntity?,
    onDismiss: () -> Unit,
    onSave: (FarmFieldEntity) -> Unit
) {
    var name by remember { mutableStateOf(initial?.fieldName ?: "") }
    var acres by remember { mutableStateOf(initial?.areaAcres?.toString() ?: "2.0") }
    var soil by remember { mutableStateOf(initial?.soilType ?: "Black Soil") }
    var location by remember { mutableStateOf(initial?.location ?: "") }
    var crop by remember { mutableStateOf(initial?.currentCrop ?: "Sugarcane") }
    var stage by remember { mutableStateOf(initial?.growthStage ?: "Vegetative") }
    var notes by remember { mutableStateOf(initial?.notes ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Farm Field / Crop" else "Edit Farm Field") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Field Name") }, singleLine = true)
                OutlinedTextField(acres, { acres = it }, label = { Text("Area (acres)") }, singleLine = true)
                OutlinedTextField(crop, { crop = it }, label = { Text("Crop Name") }, singleLine = true)
                OutlinedTextField(stage, { stage = it }, label = { Text("Growth Stage") }, singleLine = true)
                OutlinedTextField(soil, { soil = it }, label = { Text("Soil Type") }, singleLine = true)
                OutlinedTextField(location, { location = it }, label = { Text("Location") }, singleLine = true)
                OutlinedTextField(notes, { notes = it }, label = { Text("Observations / Notes") })
            }
        },
        confirmButton = {
            Button(
                enabled = name.isNotBlank(),
                onClick = {
                    onSave(
                        FarmFieldEntity(
                            id = initial?.id ?: 0L,
                            fieldName = name.trim(),
                            areaAcres = acres.toDoubleOrNull() ?: 1.0,
                            soilType = soil.trim(),
                            location = location.trim(),
                            currentCrop = crop.trim(),
                            growthStage = stage.trim(),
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
private fun FarmActivityDialog(
    defaultType: String,
    initial: FarmActivityEntity?,
    onDismiss: () -> Unit,
    onSave: (FarmActivityEntity) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var fieldName by remember { mutableStateOf(initial?.fieldName ?: "") }
    var method by remember { mutableStateOf(initial?.productOrMethod ?: "") }
    var qty by remember { mutableStateOf(initial?.quantityLabel ?: "") }
    var cost by remember { mutableStateOf(initial?.costAmount?.toString() ?: "0") }
    var income by remember { mutableStateOf(initial?.incomeAmount?.toString() ?: "0") }
    var notes by remember { mutableStateOf(initial?.notes ?: "") }
    var reminder by remember { mutableStateOf(initial?.isReminderSet ?: false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Log $defaultType" else "Edit $defaultType") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("Activity Title") }, singleLine = true)
                OutlinedTextField(fieldName, { fieldName = it }, label = { Text("Field Name") }, singleLine = true)
                OutlinedTextField(method, { method = it }, label = { Text("Product / Method (e.g. Drip, Urea)") }, singleLine = true)
                OutlinedTextField(qty, { qty = it }, label = { Text("Quantity / Duration") }, singleLine = true)
                OutlinedTextField(cost, { cost = it }, label = { Text("Expense / Cost (₹)") }, singleLine = true)
                OutlinedTextField(income, { income = it }, label = { Text("Harvest Income (₹)") }, singleLine = true)
                OutlinedTextField(notes, { notes = it }, label = { Text("Notes") })
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = reminder, onCheckedChange = { reminder = it })
                    Text("Set follow-up reminder (24h)")
                }
            }
        },
        confirmButton = {
            Button(
                enabled = title.isNotBlank(),
                onClick = {
                    onSave(
                        FarmActivityEntity(
                            id = initial?.id ?: 0L,
                            fieldName = fieldName.trim(),
                            activityType = initial?.activityType ?: defaultType,
                            title = title.trim(),
                            productOrMethod = method.trim(),
                            quantityLabel = qty.trim(),
                            costAmount = cost.toDoubleOrNull() ?: 0.0,
                            incomeAmount = income.toDoubleOrNull() ?: 0.0,
                            isReminderSet = reminder,
                            notes = notes.trim()
                        )
                    )
                }
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
