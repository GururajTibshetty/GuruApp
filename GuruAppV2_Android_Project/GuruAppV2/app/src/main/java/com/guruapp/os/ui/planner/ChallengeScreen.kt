package com.guruapp.os.ui.planner

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import androidx.hilt.navigation.compose.hiltViewModel
import com.guruapp.os.data.local.entities.ChallengeTaskEntity
import com.guruapp.os.ui.components.BarChartPoint
import com.guruapp.os.ui.components.GuruBarChart
import com.guruapp.os.ui.components.GuruCard
import com.guruapp.os.ui.components.GuruEmptyState
import com.guruapp.os.ui.components.GuruProgressRing
import com.guruapp.os.ui.components.GuruStatTile
import com.guruapp.os.ui.components.GuruTopHeader
import com.guruapp.os.ui.theme.AccentBlue
import com.guruapp.os.ui.theme.DeepBlack
import com.guruapp.os.ui.theme.EmeraldGreen
import com.guruapp.os.ui.theme.GoldPrimary

@Composable
fun ChallengeScreen(
    viewModel: ChallengeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    var showTaskDialog by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<ChallengeTaskEntity?>(null) }
    var showResetDialog by remember { mutableStateOf(false) }
    var notesDraft by remember(state.selectedDay, state.selectedDayEntity?.notes) {
        mutableStateOf(state.selectedDayEntity?.notes ?: "")
    }

    LaunchedEffect(state.selectedDayEntity?.notes) {
        notesDraft = state.selectedDayEntity?.notes ?: ""
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingTask = null
                    showTaskDialog = true
                },
                containerColor = GoldPrimary,
                contentColor = DeepBlack
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Day Goal")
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
                    title = "100-Day Challenge",
                    subtitle = "Auto Day ${state.autoCurrentDay} • Phase ${state.selectedPhase}",
                    trailing = {
                        IconButton(onClick = { showResetDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Reset Challenge",
                                tint = GoldPrimary
                            )
                        }
                    }
                )
            }

            // Progress Ring Header Card matching reference image
            item {
                GuruCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    borderColor = GoldPrimary.copy(alpha = 0.45f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GuruProgressRing(
                            progress = state.overallProgress,
                            centerLabel = "${(state.overallProgress * 100).toInt()}%",
                            subtitle = "Done",
                            size = 96.dp
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Day ${state.selectedDay} • ${LocalDate.ofEpochDay(state.startEpochDay + state.selectedDay - 1).format(DateTimeFormatter.ofPattern("EEE, dd MMM yyyy"))}",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${state.daysRemaining} days remaining",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Today's Tasks: ${state.dailyTaskCompletionPercent}%",
                                style = MaterialTheme.typography.labelLarge,
                                color = EmeraldGreen
                            )
                        }
                    }
                }
            }

            // 4 Phase Pills (1-25, 26-50, 51-75, 76-100)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val phases = listOf(
                        1 to "Phase 1\n1-25",
                        2 to "Phase 2\n26-50",
                        3 to "Phase 3\n51-75",
                        4 to "Phase 4\n76-100"
                    )
                    phases.forEach { (phase, label) ->
                        val active = state.selectedPhase == phase
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { viewModel.selectPhase(phase) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) GoldPrimary else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(
                                1.dp,
                                if (active) GoldPrimary else MaterialTheme.colorScheme.outline
                            )
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (active) DeepBlack else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp)
                            )
                        }
                    }
                }
            }

            // Day Selector Strip for Active Phase
            item {
                val startDay = ((state.selectedPhase - 1) * 25) + 1
                val phaseDays = (startDay..(startDay + 24).coerceAtMost(100)).toList()
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(phaseDays) { dayNum ->
                        val isSelected = dayNum == state.selectedDay
                        val isDone = state.allDays[dayNum]?.isCompleted == true
                        Surface(
                            modifier = Modifier
                                .size(44.dp)
                                .clickable { viewModel.selectDay(dayNum) },
                            shape = CircleShape,
                            color = when {
                                isSelected -> GoldPrimary
                                isDone -> EmeraldGreen.copy(alpha = 0.25f)
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            },
                            border = BorderStroke(
                                1.dp,
                                when {
                                    isSelected -> GoldPrimary
                                    isDone -> EmeraldGreen
                                    else -> MaterialTheme.colorScheme.outline
                                }
                            )
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "D$dayNum\n${LocalDate.ofEpochDay(state.startEpochDay + dayNum - 1).format(DateTimeFormatter.ofPattern("dd MMM"))}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isSelected) DeepBlack else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // Weekly & Monthly Progress Stats
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GuruStatTile(
                        label = "Weekly Progress",
                        value = "${state.weeklyCompletionPercent}%",
                        accentColor = EmeraldGreen,
                        modifier = Modifier.weight(1f)
                    )
                    GuruStatTile(
                        label = "Monthly Progress",
                        value = "${state.monthlyCompletionPercent}%",
                        accentColor = AccentBlue,
                        modifier = Modifier.weight(1f)
                    )
                    GuruStatTile(
                        label = "Completed Days",
                        value = "${state.completedDaysCount}",
                        accentColor = GoldPrimary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Today's Plan Section
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Plan • Day ${state.selectedDay} (${LocalDate.ofEpochDay(state.startEpochDay + state.selectedDay - 1).format(DateTimeFormatter.ofPattern("dd MMM yyyy"))})",
                        style = MaterialTheme.typography.titleMedium,
                        color = GoldPrimary
                    )
                    Text(
                        text = "${state.selectedDayTasks.count { it.isCompleted }}/${state.selectedDayTasks.size} completed",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldGreen
                    )
                }
            }

            if (state.selectedDayTasks.isEmpty()) {
                item {
                    GuruEmptyState(
                        icon = Icons.Default.TaskAlt,
                        title = "No goals or habits for Day ${state.selectedDay}",
                        subtitle = "Tap + to add daily goals, habits, or scheduled blocks.",
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            } else {
                items(state.selectedDayTasks, key = { it.id }) { task ->
                    GuruCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        contentPadding = PaddingValues(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { viewModel.toggleTask(task) }) {
                                Icon(
                                    imageVector = if (task.isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                    contentDescription = "Toggle Complete",
                                    tint = if (task.isCompleted) EmeraldGreen else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = task.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                                    color = if (task.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${task.category} • ${task.durationLabel}${if (task.isHabit) " • Habit" else ""}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = {
                                editingTask = task
                                showTaskDialog = true
                            }) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit", tint = GoldPrimary)
                            }
                            IconButton(onClick = { viewModel.deleteTask(task) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }

            // Mark Day Complete CTA matching reference green button
            item {
                val isCompleted = state.selectedDayEntity?.isCompleted == true
                Button(
                    onClick = { viewModel.markSelectedDayComplete(!isCompleted) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isCompleted) MaterialTheme.colorScheme.surfaceVariant else EmeraldGreen,
                        contentColor = if (isCompleted) MaterialTheme.colorScheme.onSurface else DeepBlack
                    )
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isCompleted) "Day ${state.selectedDay} Completed (Tap to Undo)" else "Mark Day ${state.selectedDay} Complete",
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Day-wise Notes Card
            item {
                GuruCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Text(
                        text = "Day ${state.selectedDay} Reflection & Notes",
                        style = MaterialTheme.typography.titleMedium,
                        color = GoldPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = notesDraft,
                        onValueChange = { notesDraft = it },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        placeholder = { Text("Write key wins, lessons, or journal notes for Day ${state.selectedDay}...") }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { viewModel.saveNotes(notesDraft) },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("Save Notes")
                    }
                }
            }

            // Phase Progress Chart calculated from actual stored days
            item {
                GuruCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Text(
                        text = "Phase Completion Chart (Days Completed)",
                        style = MaterialTheme.typography.titleMedium,
                        color = GoldPrimary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    val phasePoints = (1..4).map { phase ->
                        val start = (phase - 1) * 25 + 1
                        val end = phase * 25
                        val count = (start..end).count { state.allDays[it]?.isCompleted == true }
                        BarChartPoint("P$phase", count.toFloat(), if (phase == state.selectedPhase) GoldPrimary else EmeraldGreen)
                    }
                    GuruBarChart(points = phasePoints)
                }
            }
        }
    }

    if (showTaskDialog) {
        ChallengeTaskDialog(
            initial = editingTask,
            onDismiss = { showTaskDialog = false },
            onSave = { title, category, duration, isHabit ->
                viewModel.saveTask(editingTask?.id ?: 0L, title, category, duration, isHabit)
                showTaskDialog = false
            }
        )
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset 100-Day Challenge?") },
            text = { Text("This clears all 100-day completion records, habits, and notes and restarts from Day 1 today.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.resetChallenge()
                    showResetDialog = false
                }) {
                    Text("Reset & Restart", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun ChallengeTaskDialog(
    initial: ChallengeTaskEntity?,
    onDismiss: () -> Unit,
    onSave: (String, String, String, Boolean) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: "Focus") }
    var duration by remember { mutableStateOf(initial?.durationLabel ?: "30m") }
    var isHabit by remember { mutableStateOf(initial?.isHabit ?: false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Daily Goal / Habit" else "Edit Daily Goal") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Category (e.g. Solar, Fitness, Study)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = duration,
                    onValueChange = { duration = it },
                    label = { Text("Duration (e.g. 45m, 2h)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isHabit, onCheckedChange = { isHabit = it })
                    Text("Mark as Habit")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(title, category, duration, isHabit) },
                enabled = title.isNotBlank()
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
