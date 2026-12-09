package com.guruapp.os.ui.analytics

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.guruapp.os.data.repository.GuruRepository
import com.guruapp.os.ui.components.BarChartPoint
import com.guruapp.os.ui.components.GuruBarChart
import com.guruapp.os.ui.components.GuruCard
import com.guruapp.os.ui.components.GuruFilterChipRow
import com.guruapp.os.ui.components.GuruLineAreaChart
import com.guruapp.os.ui.components.GuruStatTile
import com.guruapp.os.ui.components.GuruTopHeader
import com.guruapp.os.ui.theme.AccentBlue
import com.guruapp.os.ui.theme.AccentPurple
import com.guruapp.os.ui.theme.AccentRed
import com.guruapp.os.ui.theme.EmeraldGreen
import com.guruapp.os.ui.theme.GoldPrimary

@Composable
fun AnalyticsScreen(
    onBack: () -> Unit,
    viewModel: AnalyticsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GuruTopHeader(
                title = "Analytics & Reports",
                subtitle = "Personal Productivity, Fitness, Solar, Farm & YouTube",
                onBack = onBack
            )
        }

        // Period Filter Tabs matching reference Analytics screen
        item {
            GuruFilterChipRow(
                options = listOf("Today", "Week", "Month", "Year", "100-Day"),
                selected = state.period,
                onSelect = viewModel::selectPeriod
            )
        }

        // 2x2 KPI Summary Grid matching reference image
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GuruStatTile("Tasks Productivity", "${state.taskCompletionPercent}%", EmeraldGreen, Modifier.weight(1f))
                GuruStatTile("Fitness Score", "${state.fitnessGoalPercent}%", AccentPurple, Modifier.weight(1f))
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GuruStatTile("Business Revenue", GuruRepository.formatInr(state.solarRevenue), GoldPrimary, Modifier.weight(1f))
                GuruStatTile("YouTube Published", "${state.youtubePublishedVideos} / ${state.youtubeTotalVideos}", AccentRed, Modifier.weight(1f))
            }
        }

        // 100-Day Progress Bar & Area Chart matching reference bottom card
        item {
            GuruCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("100-Day Challenge Progress", style = MaterialTheme.typography.titleMedium, color = GoldPrimary)
                    Text("${state.challengeCompletedDays}%", style = MaterialTheme.typography.labelLarge, color = EmeraldGreen)
                }
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { (state.challengeCompletedDays / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    color = EmeraldGreen,
                    trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                )
                Spacer(modifier = Modifier.height(14.dp))
                GuruLineAreaChart(
                    values = state.phaseCompletionSeries,
                    labels = listOf("Phase 1", "Phase 2", "Phase 3", "Phase 4"),
                    lineColor = EmeraldGreen
                )
            }
        }

        // Combined Income vs Expense Chart (Solar EPC + Farm)
        item {
            GuruCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                Text("Income vs Expenses (${state.period})", style = MaterialTheme.typography.titleMedium, color = GoldPrimary)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Combined Net: ${GuruRepository.formatInr(state.netCombinedProfit)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (state.netCombinedProfit >= 0) EmeraldGreen else AccentRed
                )
                Spacer(modifier = Modifier.height(12.dp))
                GuruBarChart(
                    points = listOf(
                        BarChartPoint("Solar In", state.solarRevenue.toFloat(), GoldPrimary),
                        BarChartPoint("Solar Out", state.solarExpenses.toFloat(), AccentRed),
                        BarChartPoint("Farm In", state.farmIncome.toFloat(), EmeraldGreen),
                        BarChartPoint("Farm Out", state.farmExpenses.toFloat(), AccentBlue)
                    )
                )
            }
        }
    }
}
