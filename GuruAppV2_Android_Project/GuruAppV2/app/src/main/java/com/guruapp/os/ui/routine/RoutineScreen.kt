package com.guruapp.os.ui.routine

import android.content.Intent
import android.provider.CalendarContract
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
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.RadioButtonUnchecked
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.guruapp.os.data.local.entities.DailyTaskEntity
import com.guruapp.os.ui.components.GuruCard
import com.guruapp.os.ui.components.GuruEmptyState
import com.guruapp.os.ui.components.GuruFilterChipRow
import com.guruapp.os.ui.components.GuruStatTile
import com.guruapp.os.ui.components.GuruTopHeader
import com.guruapp.os.ui.theme.AccentOrange
import com.guruapp.os.ui.theme.AccentRed
import com.guruapp.os.ui.theme.DeepBlack
import com.guruapp.os.ui.theme.EmeraldGreen
import com.guruapp.os.ui.theme.GoldPrimary
import java.time.LocalDate

@Composable
fun RoutineScreen(
    onBack: () -> Unit,
    viewModel: RoutineViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val tabs = listOf("Today", "Morning Routine", "Evening Routine", "History")
    var selectedTab by remember { mutableStateOf("Today") }
    var editingTask by remember { mutableStateOf<DailyTaskEntity?>(null) }
    var showDialog by remember { mutableStateOf(false) }

    val displayed = when (selectedTab) {
        "Morning Routine" -> state.morningRoutine
        "Evening Routine" -> state.eveningRoutine
        "History" -> state.historyTasks
        else -> state.todayTasks
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { editingTask = null; showDialog = true },
                containerColor = GoldPrimary,
                contentColor = DeepBlack
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Task or Routine")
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
                    title = "Daily Routine & Tasks",
                    subtitle = "Schedule, Priorities, Recurring Habits & Calendar",
                    onBack = onBack
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GuruStatTile("Completed", "${state.completedTodayCount}", EmeraldGreen, Modifier.weight(1f))
                    GuruStatTile("Pending", "${state.pendingTodayCount}", AccentOrange, Modifier.weight(1f))
                    GuruStatTile("Routines", "${state.morningRoutine.size + state.eveningRoutine.size}", GoldPrimary, Modifier.weight(1f))
                }
            }

            item {
                GuruFilterChipRow(
                    options = tabs,
                    selected = selectedTab,
                    onSelect = { selectedTab = it }
                )
            }

            if (displayed.isEmpty()) {
                item {
                    GuruEmptyState(
                        icon = Icons.Default.Checklist,
                        title = "No items in $selectedTab",
                        subtitle = "Tap + to create a custom task, morning routine, or recurring reminder.",
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            } else {
                items(displayed, key = { it.id }) { task ->
                    val priorityColor = when (task.priority) {
                        "High" -> AccentRed
                        "Low" -> EmeraldGreen
                        else -> GoldPrimary
                    }
                    GuruCard(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        borderColor = priorityColor.copy(alpha = 0.45f)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { viewModel.toggleCompleted(task) }) {
                                Icon(
                                    imageVector = if (task.isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                    contentDescription = "Toggle Task",
                                    tint = if (task.isCompleted) EmeraldGreen else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = task.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                                )
                                Text(
                                    text = "${task.startTime} - ${task.endTime} • ${task.category} • ${task.priority}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = priorityColor
                                )
                                if (task.isRecurring) {
                                    Text(
                                        text = "Recurring: ${task.recurrenceRule}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            IconButton(onClick = {
                                val calIntent = Intent(Intent.ACTION_INSERT).apply {
                                    data = CalendarContract.Events.CONTENT_URI
                                    putExtra(CalendarContract.Events.TITLE, task.title)
                                    putExtra(CalendarContract.Events.DESCRIPTION, "${task.description} (${task.category})")
                                }
                                runCatching { context.startActivity(calIntent) }
                            }) {
                                Icon(Icons.Default.CalendarToday, contentDescription = "Add to Calendar", tint = EmeraldGreen)
                            }
                            IconButton(onClick = { editingTask = task; showDialog = true }) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit Task", tint = GoldPrimary)
                            }
                            IconButton(onClick = { viewModel.deleteTask(task) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete Task", tint = AccentRed)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        DailyTaskDialog(
            defaultRoutineType = if (selectedTab == "Morning Routine" || selectedTab == "Evening Routine") selectedTab else "Task",
            initial = editingTask,
            onDismiss = { showDialog = false },
            onSave = { task ->
                viewModel.saveTask(task)
                showDialog = false
            }
        )
    }
}

@Composable
private fun DailyTaskDialog(
    defaultRoutineType: String,
    initial: DailyTaskEntity?,
    onDismiss: () -> Unit,
    onSave: (DailyTaskEntity) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: "Personal") }
    var priority by remember { mutableStateOf(initial?.priority ?: "Medium") }
    var routineType by remember { mutableStateOf(initial?.routineType ?: defaultRoutineType) }
    var startTime by remember { mutableStateOf(initial?.startTime ?: "06:00 AM") }
    var endTime by remember { mutableStateOf(initial?.endTime ?: "06:45 AM") }
    var isRecurring by remember { mutableStateOf(initial?.isRecurring ?: (defaultRoutineType != "Task")) }
    var recurrenceRule by remember { mutableStateOf(initial?.recurrenceRule ?: "Daily") }
    var reminderEnabled by remember { mutableStateOf(initial?.reminderEnabled ?: false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Create Task / Routine" else "Edit Task") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("Task Title") }, singleLine = true)
                OutlinedTextField(routineType, { routineType = it }, label = { Text("Type (Task/Morning Routine/Evening Routine)") }, singleLine = true)
                OutlinedTextField(category, { category = it }, label = { Text("Category (Personal/Solar/Fitness/YouTube/Farm)") }, singleLine = true)
                OutlinedTextField(priority, { priority = it }, label = { Text("Priority (High/Medium/Low)") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(startTime, { startTime = it }, label = { Text("Start") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(endTime, { endTime = it }, label = { Text("End") }, modifier = Modifier.weight(1f), singleLine = true)
                }
                OutlinedTextField(description, { description = it }, label = { Text("Notes / Details") })
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isRecurring, onCheckedChange = { isRecurring = it })
                    Text("Recurring ($recurrenceRule)")
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = reminderEnabled, onCheckedChange = { reminderEnabled = it })
                    Text("Enable Notification Reminder")
                }
            }
        },
        confirmButton = {
            Button(
                enabled = title.isNotBlank(),
                onClick = {
                    onSave(
                        DailyTaskEntity(
                            id = initial?.id ?: 0L,
                            title = title.trim(),
                            description = description.trim(),
                            category = category.trim().ifBlank { "Personal" },
                            priority = when {
                                priority.equals("High", true) -> "High"
                                priority.equals("Low", true) -> "Low"
                                else -> "Medium"
                            },
                            routineType = routineType.trim().ifBlank { "Task" },
                            startTime = startTime.trim(),
                            endTime = endTime.trim(),
                            isRecurring = isRecurring,
                            recurrenceRule = if (isRecurring) recurrenceRule else "None",
                            dateEpochDay = initial?.dateEpochDay ?: LocalDate.now().toEpochDay(),
                            isCompleted = initial?.isCompleted ?: false,
                            reminderEnabled = reminderEnabled
                        )
                    )
                }
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
