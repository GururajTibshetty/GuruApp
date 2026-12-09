package com.guruapp.os.ui.more

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.guruapp.os.ui.components.GuruActionRow
import com.guruapp.os.ui.components.GuruTopHeader
import com.guruapp.os.ui.navigation.GuruRoute
import com.guruapp.os.ui.theme.AccentBlue
import com.guruapp.os.ui.theme.AccentPurple
import com.guruapp.os.ui.theme.AccentRed
import com.guruapp.os.ui.theme.EmeraldGreen
import com.guruapp.os.ui.theme.GoldPrimary

@Composable
fun MoreScreen(
    onNavigate: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            GuruTopHeader(
                title = "More Modules",
                subtitle = "Content, Agriculture, Routine, Analytics & Settings"
            )
        }
        item {
            GuruActionRow(
                icon = Icons.Default.PlayCircle,
                title = "YouTube Studio",
                subtitle = "Kannada, Hindi & English content pipeline & OAuth analytics",
                iconTint = AccentRed,
                onClick = { onNavigate(GuruRoute.YouTube.route) }
            )
        }
        item {
            GuruActionRow(
                icon = Icons.Default.Agriculture,
                title = "Farm Management",
                subtitle = "Fields, crops, irrigation, fertilizers, labour & harvest",
                iconTint = EmeraldGreen,
                onClick = { onNavigate(GuruRoute.Farm.route) }
            )
        }
        item {
            GuruActionRow(
                icon = Icons.Default.Checklist,
                title = "Daily Routine & Task Manager",
                subtitle = "Morning/Evening routines, priorities, reminders & calendar",
                iconTint = AccentPurple,
                onClick = { onNavigate(GuruRoute.Routine.route) }
            )
        }
        item {
            GuruActionRow(
                icon = Icons.Default.Analytics,
                title = "Analytics & Reports",
                subtitle = "Productivity, fitness, business, farm & YouTube charts",
                iconTint = AccentBlue,
                onClick = { onNavigate(GuruRoute.Analytics.route) }
            )
        }
        item {
            GuruActionRow(
                icon = Icons.Default.Settings,
                title = "Settings & Data Backup",
                subtitle = "Profile, Dark/Light theme, reminders, JSON/CSV backup",
                iconTint = GoldPrimary,
                onClick = { onNavigate(GuruRoute.Settings.route) }
            )
        }
    }
}
