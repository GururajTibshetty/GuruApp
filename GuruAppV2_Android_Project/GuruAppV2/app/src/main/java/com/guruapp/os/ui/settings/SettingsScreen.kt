package com.guruapp.os.ui.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.guruapp.os.ui.components.GuruActionRow
import com.guruapp.os.ui.components.GuruCard
import com.guruapp.os.ui.components.GuruTopHeader
import com.guruapp.os.ui.theme.AccentBlue
import com.guruapp.os.ui.theme.EmeraldGreen
import com.guruapp.os.ui.theme.GoldPrimary

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val settings by viewModel.settings.collectAsState()
    val statusMessage by viewModel.statusMessage.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    var showProfileDialog by remember { mutableStateOf(false) }
    var showReminderDialog by remember { mutableStateOf(false) }

    val exportJsonLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri -> uri?.let { viewModel.exportJsonToUri(context, it) } }

    val exportCsvLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri -> uri?.let { viewModel.exportCsvToUri(context, it) } }

    val restoreJsonLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> uri?.let { viewModel.restoreJsonFromUri(context, it) } }

    LaunchedEffect(statusMessage) {
        if (!statusMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(statusMessage!!)
            viewModel.clearStatus()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                GuruTopHeader(
                    title = "Settings & Backup",
                    subtitle = "Profile, Theme, Notifications & Local Data",
                    onBack = onBack
                )
            }

            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GuruActionRow(
                        icon = Icons.Default.Person,
                        title = "User Profile",
                        subtitle = "${settings.userName} • ${settings.businessName}",
                        iconTint = GoldPrimary,
                        onClick = { showProfileDialog = true }
                    )

                    GuruActionRow(
                        icon = Icons.Default.Backup,
                        title = "Export Full Data (JSON Backup)",
                        subtitle = "Save complete offline backup of all 8 modules",
                        iconTint = AccentBlue,
                        onClick = { exportJsonLauncher.launch("guru_app_v2_backup.json") }
                    )

                    GuruActionRow(
                        icon = Icons.Default.Restore,
                        title = "Restore Data from JSON",
                        subtitle = "Import a previously saved Guru App backup file",
                        iconTint = EmeraldGreen,
                        onClick = { restoreJsonLauncher.launch(arrayOf("application/json", "*/*")) }
                    )

                    GuruActionRow(
                        icon = Icons.Default.TableChart,
                        title = "Export CSV Report",
                        subtitle = "Export leads, projects, workouts, farm & tasks to CSV",
                        iconTint = EmeraldGreen,
                        onClick = { exportCsvLauncher.launch("guru_app_v2_export.csv") }
                    )

                    // Dark / Light Theme Switch
                    GuruCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Dark Theme (Gold & Navy)", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    if (settings.isDarkTheme) "Premium Dark Mode Active" else "Light Mode Active",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = settings.isDarkTheme,
                                onCheckedChange = viewModel::setDarkTheme
                            )
                        }
                    }

                    // Notifications & Daily Reminder Switch
                    GuruCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Reminders & Notifications", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "Daily Plan at %02d:%02d".format(settings.dailyReminderHour, settings.dailyReminderMinute),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = settings.notificationsEnabled,
                                onCheckedChange = viewModel::setNotificationsEnabled
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        TextButton(onClick = { showReminderDialog = true }) {
                            Text("Change Daily Reminder Time", color = GoldPrimary)
                        }
                    }

                    // Privacy & Secure Local Storage Card
                    GuruCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Offline-First Local Privacy", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "All records stay encrypted on-device in Room SQLite; external calls only for optional YouTube OAuth.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = settings.privacyLocalOnly,
                                onCheckedChange = viewModel::setPrivacyLocalOnly
                            )
                        }
                    }

                    GuruActionRow(
                        icon = Icons.Default.Info,
                        title = "App Info",
                        subtitle = "Guru App V2.0 • Personal Operating System • Offline-First",
                        badgeText = "v2.0.0",
                        iconTint = GoldPrimary,
                        onClick = {}
                    )
                }
            }
        }
    }

    if (showProfileDialog) {
        var name by remember { mutableStateOf(settings.userName) }
        var biz by remember { mutableStateOf(settings.businessName) }
        var motto by remember { mutableStateOf(settings.motto) }
        AlertDialog(
            onDismissRequest = { showProfileDialog = false },
            title = { Text("Edit User Profile") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(name, { name = it }, label = { Text("Your Name") }, singleLine = true)
                    OutlinedTextField(biz, { biz = it }, label = { Text("Business Name") }, singleLine = true)
                    OutlinedTextField(motto, { motto = it }, label = { Text("Dashboard Motto") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.updateProfile(name, biz, motto)
                    showProfileDialog = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showProfileDialog = false }) { Text("Cancel") } }
        )
    }

    if (showReminderDialog) {
        var hour by remember { mutableStateOf(settings.dailyReminderHour.toString()) }
        var minute by remember { mutableStateOf(settings.dailyReminderMinute.toString()) }
        AlertDialog(
            onDismissRequest = { showReminderDialog = false },
            title = { Text("Daily Reminder Schedule") },
            text = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(hour, { hour = it }, label = { Text("Hour (0-23)") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(minute, { minute = it }, label = { Text("Min (0-59)") }, modifier = Modifier.weight(1f), singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.updateDailyReminderTime(
                        hour.toIntOrNull()?.coerceIn(0, 23) ?: 6,
                        minute.toIntOrNull()?.coerceIn(0, 59) ?: 0
                    )
                    showReminderDialog = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showReminderDialog = false }) { Text("Cancel") } }
        )
    }
}
