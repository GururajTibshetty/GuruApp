package com.guruapp.os.ui.dashboard

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.guruapp.os.R
import com.guruapp.os.data.repository.GuruRepository
import com.guruapp.os.ui.components.GuruCard
import com.guruapp.os.ui.navigation.GuruRoute
import com.guruapp.os.ui.theme.AccentBlue
import com.guruapp.os.ui.theme.AccentOrange
import com.guruapp.os.ui.theme.AccentPurple
import com.guruapp.os.ui.theme.AccentRed
import com.guruapp.os.ui.theme.EmeraldGreen
import com.guruapp.os.ui.theme.GoldPrimary
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Composable
fun DashboardScreen(
    onNavigate: (String) -> Unit,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    var now by remember { mutableStateOf(LocalDateTime.now()) }

    LaunchedEffect(Unit) {
        while (true) {
            now = LocalDateTime.now()
            delay(1_000L)
        }
    }

    val greeting = when (now.hour) {
        in 5..11 -> "Good Morning"
        in 12..16 -> "Good Afternoon"
        in 17..21 -> "Good Evening"
        else -> "Good Night"
    }
    val dateTimeText = remember(now) {
        now.format(DateTimeFormatter.ofPattern("EEE, dd MMM yyyy • hh:mm:ss a"))
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top Identity Bar matching reference Home Dashboard
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_guru_logo),
                        contentDescription = "Guru Logo",
                        modifier = Modifier.size(34.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "GURU APP V2.0",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = GoldPrimary
                        )
                        Text(
                            text = dateTimeText,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = EmeraldGreen.copy(alpha = 0.18f),
                    onClick = { onNavigate(GuruRoute.Planner.route) }
                ) {
                    Text(
                        text = "Day ${state.currentChallengeDay} • ${now.format(DateTimeFormatter.ofPattern("dd MMM"))}",
                        style = MaterialTheme.typography.labelLarge,
                        color = EmeraldGreen,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // Personalized Greeting & Daily Progress Card
        item {
            GuruCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = GoldPrimary.copy(alpha = 0.45f)
            ) {
                Text(
                    text = "$greeting, ${state.settings.userName}",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "\"${state.settings.motto}\"",
                    style = MaterialTheme.typography.bodyMedium,
                    fontStyle = FontStyle.Italic,
                    color = GoldPrimary
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Today's Progress",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${(state.dailyProgressFraction * 100).toInt()}% (${state.todayTasksCompleted}/${state.todayTasksTotal} tasks)",
                        style = MaterialTheme.typography.labelLarge,
                        color = EmeraldGreen
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { state.dailyProgressFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    color = EmeraldGreen,
                    trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                )
            }
        }

        // Quick-Access 2-Column Module Grid (exact 8 cards from reference image)
        item {
            Text(
                text = "Personal Operating System",
                style = MaterialTheme.typography.titleMedium,
                color = GoldPrimary
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ModuleTile(
                        title = "100-Day Plan",
                        subtitle = "${state.completedChallengeDays}/100 done",
                        icon = Icons.Default.CalendarMonth,
                        accent = GoldPrimary,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(GuruRoute.Planner.route) }
                    )
                    ModuleTile(
                        title = "Solar EPC",
                        subtitle = "${state.solarActiveProjects} active • ${GuruRepository.formatInr(state.solarRevenue)}",
                        icon = Icons.Default.WbSunny,
                        accent = AccentOrange,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(GuruRoute.Business.route) }
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ModuleTile(
                        title = "Fitness",
                        subtitle = "${state.weeklyWorkouts}/${state.settings.weeklyWorkoutGoal} this week",
                        icon = Icons.Default.FitnessCenter,
                        accent = EmeraldGreen,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(GuruRoute.Fitness.route) }
                    )
                    ModuleTile(
                        title = "YouTube Studio",
                        subtitle = "${state.youtubeTotalItems} items • ${state.youtubePublishedCount} live",
                        icon = Icons.Default.PlayCircle,
                        accent = AccentRed,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(GuruRoute.YouTube.route) }
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ModuleTile(
                        title = "Farm",
                        subtitle = "${state.farmFieldsCount} fields tracked",
                        icon = Icons.Default.Agriculture,
                        accent = EmeraldGreen,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(GuruRoute.Farm.route) }
                    )
                    ModuleTile(
                        title = "Analytics",
                        subtitle = "Personal & Business",
                        icon = Icons.Default.Analytics,
                        accent = AccentBlue,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(GuruRoute.Analytics.route) }
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ModuleTile(
                        title = "Tasks & Routine",
                        subtitle = "${state.todayTasksCompleted}/${state.todayTasksTotal} today",
                        icon = Icons.Default.CheckCircle,
                        accent = AccentPurple,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(GuruRoute.Routine.route) }
                    )
                    ModuleTile(
                        title = "Settings",
                        subtitle = "Backup, Theme & Alerts",
                        icon = Icons.Default.Settings,
                        accent = GoldPrimary,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(GuruRoute.Settings.route) }
                    )
                }
            }
        }

        // Live Cross-Module Executive Summaries
        item {
            Text(
                text = "Live Module Summaries",
                style = MaterialTheme.typography.titleMedium,
                color = GoldPrimary
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SummaryCardRow(
                    title = "Solar EPC Business",
                    metricLeft = "Leads: ${state.solarLeadsCount}",
                    metricRight = "Net Profit: ${GuruRepository.formatInr(state.solarNetProfit)}",
                    accent = GoldPrimary,
                    onClick = { onNavigate(GuruRoute.Business.route) }
                )
                SummaryCardRow(
                    title = "Fitness Summary",
                    metricLeft = "Streak: ${state.workoutStreak} days",
                    metricRight = "Weight: ${state.latestWeightKg?.let { "${"%.1f".format(it)} kg" } ?: "Not logged"}",
                    accent = EmeraldGreen,
                    onClick = { onNavigate(GuruRoute.Fitness.route) }
                )
                SummaryCardRow(
                    title = "Farm Management",
                    metricLeft = "Income: ${GuruRepository.formatInr(state.farmIncome)}",
                    metricRight = "Expenses: ${GuruRepository.formatInr(state.farmExpenses)}",
                    accent = AccentBlue,
                    onClick = { onNavigate(GuruRoute.Farm.route) }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun ModuleTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    GuruCard(
        modifier = modifier,
        onClick = onClick,
        borderColor = accent.copy(alpha = 0.35f),
        contentPadding = PaddingValues(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(accent.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = accent,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

@Composable
private fun SummaryCardRow(
    title: String,
    metricLeft: String,
    metricRight: String,
    accent: Color,
    onClick: () -> Unit
) {
    GuruCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        borderColor = accent.copy(alpha = 0.3f)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = accent
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = metricLeft,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = metricRight,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
