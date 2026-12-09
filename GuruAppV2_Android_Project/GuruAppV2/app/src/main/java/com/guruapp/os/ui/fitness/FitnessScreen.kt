package com.guruapp.os.ui.fitness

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.guruapp.os.data.local.entities.WorkoutLogEntity
import com.guruapp.os.ui.components.BarChartPoint
import com.guruapp.os.ui.components.GuruBarChart
import com.guruapp.os.ui.components.GuruCard
import com.guruapp.os.ui.components.GuruEmptyState
import com.guruapp.os.ui.components.GuruSectionBanner
import com.guruapp.os.ui.components.GuruStatTile
import com.guruapp.os.ui.components.GuruTopHeader
import com.guruapp.os.ui.theme.AccentBlue
import com.guruapp.os.ui.theme.AccentOrange
import com.guruapp.os.ui.theme.AccentRed
import com.guruapp.os.ui.theme.DeepBlack
import com.guruapp.os.ui.theme.EmeraldGreen
import com.guruapp.os.ui.theme.GoldPrimary
import java.time.LocalDate

@Composable
fun FitnessScreen(
    viewModel: FitnessViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    var showWorkoutDialog by remember { mutableStateOf(false) }
    var editingWorkout by remember { mutableStateOf<WorkoutLogEntity?>(null) }
    var showBmiDialog by remember { mutableStateOf(false) }
    var showStepsDialog by remember { mutableStateOf(false) }
    var showGoalsDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { editingWorkout = null; showWorkoutDialog = true },
                containerColor = GoldPrimary,
                contentColor = DeepBlack
            ) {
                Icon(Icons.Default.Add, contentDescription = "Log Workout")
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
                    title = "Fitness Tracker",
                    subtitle = "Workouts, Weight, BMI, Hydration & Goals",
                    trailing = {
                        IconButton(onClick = { showGoalsDialog = true }) {
                            Icon(Icons.Default.Tune, contentDescription = "Fitness Goals", tint = GoldPrimary)
                        }
                    }
                )
            }

            item {
                GuruSectionBanner(
                    title = "Strength & Consistency",
                    subtitle = "Monthly Workouts: ${state.monthlyWorkouts} • Goal: ${state.settings.weeklyWorkoutGoal}/week",
                    gradientStart = Color(0xFF142B24),
                    gradientEnd = Color(0xFF1D3557),
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // 3 Top KPIs matching reference Fitness screen (Workouts, Weight, Streak)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GuruStatTile("Workouts", "${state.totalWorkouts}", GoldPrimary, Modifier.weight(1f))
                    GuruStatTile(
                        "Weight",
                        state.latestMetric?.let { "${"%.1f".format(it.weightKg)} kg" } ?: "--",
                        AccentBlue,
                        Modifier.weight(1f)
                    )
                    GuruStatTile("Streak", "${state.workoutStreak} days", EmeraldGreen, Modifier.weight(1f))
                }
            }

            // Weekly Progress Bar matching reference "This Week 4/5 Workouts"
            item {
                GuruCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("This Week", style = MaterialTheme.typography.titleMedium, color = GoldPrimary)
                        Text(
                            "${state.weeklyWorkouts} / ${state.settings.weeklyWorkoutGoal} Workouts",
                            style = MaterialTheme.typography.labelLarge,
                            color = EmeraldGreen
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { state.weeklyProgressFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        color = EmeraldGreen,
                        trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                    )
                }
            }

            // Daily Water, Steps, Calories & BMI Tracker Card
            item {
                GuruCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                    Text("Daily Health Metrics", style = MaterialTheme.typography.titleMedium, color = GoldPrimary)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Water Intake", style = MaterialTheme.typography.labelLarge)
                            Text(
                                "${state.todaySummary.waterGlasses} / ${state.settings.dailyWaterGoalGlasses} glasses",
                                style = MaterialTheme.typography.bodyMedium,
                                color = AccentBlue
                            )
                        }
                        Row {
                            IconButton(onClick = { viewModel.adjustWater(-1) }) {
                                Icon(Icons.Default.Remove, contentDescription = "Decrease Water", tint = AccentRed)
                            }
                            IconButton(onClick = { viewModel.adjustWater(1) }) {
                                Icon(Icons.Default.Add, contentDescription = "Add Water", tint = EmeraldGreen)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Steps: ${state.todaySummary.stepsCount} / ${state.settings.dailyStepsGoal}", style = MaterialTheme.typography.bodyMedium)
                            Text("Calories: ${state.todaySummary.caloriesIntake} / ${state.settings.dailyCaloriesGoal} kcal", style = MaterialTheme.typography.bodyMedium, color = AccentOrange)
                        }
                        OutlinedButton(onClick = { showStepsDialog = true }) {
                            Text("Log")
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                "Body BMI: ${if (state.currentBmi > 0) "${"%.1f".format(state.currentBmi)} (${state.bmiCategory})" else "Not calculated"}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldGreen
                            )
                            Text("Height: ${"%.0f".format(state.settings.heightCm)} cm • Target: ${"%.1f".format(state.settings.targetWeightKg)} kg", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        OutlinedButton(onClick = { showBmiDialog = true }) {
                            Text("Log Weight")
                        }
                    }
                }
            }

            // Progress Chart (Last 4 Weeks Workouts from Room DB)
            item {
                val today = LocalDate.now().toEpochDay()
                val weekPoints = (3 downTo 0).map { weeksAgo ->
                    val end = today - (weeksAgo * 7L)
                    val start = end - 6L
                    val count = state.workouts.count { it.dateEpochDay in start..end }
                    BarChartPoint(if (weeksAgo == 0) "This Wk" else "-${weeksAgo}w", count.toFloat(), EmeraldGreen)
                }
                GuruCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                    Text("Monthly Fitness Analytics (Workouts / Week)", style = MaterialTheme.typography.titleMedium, color = GoldPrimary)
                    Spacer(modifier = Modifier.height(12.dp))
                    GuruBarChart(points = weekPoints)
                }
            }

            item {
                Text(
                    "Workout History",
                    style = MaterialTheme.typography.titleMedium,
                    color = GoldPrimary,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            if (state.workouts.isEmpty()) {
                item {
                    GuruEmptyState(
                        icon = Icons.Default.FitnessCenter,
                        title = "No Workouts Logged Yet",
                        subtitle = "Tap + to log your first workout session.",
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            } else {
                items(state.workouts, key = { it.id }) { workout ->
                    GuruCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(workout.title, style = MaterialTheme.typography.titleMedium, color = GoldPrimary)
                                Text(
                                    "${workout.workoutType} • ${workout.durationMinutes} min • ${workout.caloriesBurned} kcal",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    LocalDate.ofEpochDay(workout.dateEpochDay).toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { editingWorkout = workout; showWorkoutDialog = true }) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit Workout", tint = GoldPrimary)
                            }
                            IconButton(onClick = { viewModel.deleteWorkout(workout) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete Workout", tint = AccentRed)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showWorkoutDialog) {
        WorkoutDialog(
            initial = editingWorkout,
            onDismiss = { showWorkoutDialog = false },
            onSave = { w ->
                viewModel.saveWorkout(w)
                showWorkoutDialog = false
            }
        )
    }

    if (showBmiDialog) {
        BmiDialog(
            defaultHeight = state.settings.heightCm,
            onDismiss = { showBmiDialog = false },
            onSave = { w, h, notes ->
                viewModel.logBodyMetric(w, h, notes)
                showBmiDialog = false
            }
        )
    }

    if (showStepsDialog) {
        StepsCaloriesDialog(
            currentSteps = state.todaySummary.stepsCount,
            currentCalories = state.todaySummary.caloriesIntake,
            onDismiss = { showStepsDialog = false },
            onSave = { s, c ->
                viewModel.updateStepsAndCalories(s, c)
                showStepsDialog = false
            }
        )
    }

    if (showGoalsDialog) {
        FitnessGoalsDialog(
            state = state,
            onDismiss = { showGoalsDialog = false },
            onSave = { h, tw, wk, water, steps, cal, hr, min ->
                viewModel.saveFitnessGoals(h, tw, wk, water, steps, cal, hr, min)
                showGoalsDialog = false
            }
        )
    }
}

@Composable
private fun WorkoutDialog(
    initial: WorkoutLogEntity?,
    onDismiss: () -> Unit,
    onSave: (WorkoutLogEntity) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var type by remember { mutableStateOf(initial?.workoutType ?: "Strength") }
    var duration by remember { mutableStateOf(initial?.durationMinutes?.toString() ?: "45") }
    var calories by remember { mutableStateOf(initial?.caloriesBurned?.toString() ?: "320") }
    var notes by remember { mutableStateOf(initial?.notes ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Log Workout" else "Edit Workout") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("Workout Name") }, singleLine = true)
                OutlinedTextField(type, { type = it }, label = { Text("Type (Strength/Cardio/HIIT/Yoga)") }, singleLine = true)
                OutlinedTextField(duration, { duration = it }, label = { Text("Duration (minutes)") }, singleLine = true)
                OutlinedTextField(calories, { calories = it }, label = { Text("Calories Burned") }, singleLine = true)
                OutlinedTextField(notes, { notes = it }, label = { Text("Notes") })
            }
        },
        confirmButton = {
            Button(
                enabled = title.isNotBlank(),
                onClick = {
                    onSave(
                        WorkoutLogEntity(
                            id = initial?.id ?: 0L,
                            title = title.trim(),
                            workoutType = type.trim().ifBlank { "Strength" },
                            durationMinutes = duration.toIntOrNull() ?: 30,
                            caloriesBurned = calories.toIntOrNull() ?: 200,
                            notes = notes.trim(),
                            dateEpochDay = initial?.dateEpochDay ?: LocalDate.now().toEpochDay()
                        )
                    )
                }
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun BmiDialog(
    defaultHeight: Double,
    onDismiss: () -> Unit,
    onSave: (Double, Double, String) -> Unit
) {
    var weight by remember { mutableStateOf("") }
    var height by remember { mutableStateOf(defaultHeight.toString()) }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Weight & Calculate BMI") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(weight, { weight = it }, label = { Text("Weight (kg)") }, singleLine = true)
                OutlinedTextField(height, { height = it }, label = { Text("Height (cm)") }, singleLine = true)
                OutlinedTextField(notes, { notes = it }, label = { Text("Notes") })
            }
        },
        confirmButton = {
            Button(
                enabled = (weight.toDoubleOrNull() ?: 0.0) > 0.0 && (height.toDoubleOrNull() ?: 0.0) > 0.0,
                onClick = { onSave(weight.toDouble(), height.toDouble(), notes.trim()) }
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun StepsCaloriesDialog(
    currentSteps: Int,
    currentCalories: Int,
    onDismiss: () -> Unit,
    onSave: (Int, Int) -> Unit
) {
    var steps by remember { mutableStateOf(currentSteps.toString()) }
    var calories by remember { mutableStateOf(currentCalories.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Update Daily Steps & Calories") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(steps, { steps = it }, label = { Text("Steps Count") }, singleLine = true)
                OutlinedTextField(calories, { calories = it }, label = { Text("Calories Intake (kcal)") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(onClick = { onSave(steps.toIntOrNull() ?: 0, calories.toIntOrNull() ?: 0) }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun FitnessGoalsDialog(
    state: FitnessUiState,
    onDismiss: () -> Unit,
    onSave: (Double, Double, Int, Int, Int, Int, Int, Int) -> Unit
) {
    var height by remember { mutableStateOf(state.settings.heightCm.toString()) }
    var targetWeight by remember { mutableStateOf(state.settings.targetWeightKg.toString()) }
    var weeklyWorkouts by remember { mutableStateOf(state.settings.weeklyWorkoutGoal.toString()) }
    var waterGoal by remember { mutableStateOf(state.settings.dailyWaterGoalGlasses.toString()) }
    var stepsGoal by remember { mutableStateOf(state.settings.dailyStepsGoal.toString()) }
    var calGoal by remember { mutableStateOf(state.settings.dailyCaloriesGoal.toString()) }
    var remHour by remember { mutableStateOf(state.settings.workoutReminderHour.toString()) }
    var remMin by remember { mutableStateOf(state.settings.workoutReminderMinute.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Personal Fitness Goals & Reminder") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(height, { height = it }, label = { Text("Height (cm)") }, singleLine = true)
                OutlinedTextField(targetWeight, { targetWeight = it }, label = { Text("Target Weight (kg)") }, singleLine = true)
                OutlinedTextField(weeklyWorkouts, { weeklyWorkouts = it }, label = { Text("Weekly Workout Goal") }, singleLine = true)
                OutlinedTextField(waterGoal, { waterGoal = it }, label = { Text("Daily Water Goal (glasses)") }, singleLine = true)
                OutlinedTextField(stepsGoal, { stepsGoal = it }, label = { Text("Daily Steps Goal") }, singleLine = true)
                OutlinedTextField(calGoal, { calGoal = it }, label = { Text("Daily Calories Goal") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(remHour, { remHour = it }, label = { Text("Rem Hour (0-23)") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(remMin, { remMin = it }, label = { Text("Min (0-59)") }, modifier = Modifier.weight(1f), singleLine = true)
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(
                    height.toDoubleOrNull() ?: 172.0,
                    targetWeight.toDoubleOrNull() ?: 70.0,
                    weeklyWorkouts.toIntOrNull() ?: 5,
                    waterGoal.toIntOrNull() ?: 8,
                    stepsGoal.toIntOrNull() ?: 8000,
                    calGoal.toIntOrNull() ?: 2200,
                    remHour.toIntOrNull() ?: 6,
                    remMin.toIntOrNull() ?: 30
                )
            }) { Text("Save Goals") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
