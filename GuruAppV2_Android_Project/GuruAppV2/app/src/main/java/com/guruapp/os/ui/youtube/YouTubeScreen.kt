package com.guruapp.os.ui.youtube

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.guruapp.os.data.local.entities.YouTubeContentEntity
import com.guruapp.os.ui.components.GuruCard
import com.guruapp.os.ui.components.GuruEmptyState
import com.guruapp.os.ui.components.GuruFilterChipRow
import com.guruapp.os.ui.components.GuruStatTile
import com.guruapp.os.ui.components.GuruTopHeader
import com.guruapp.os.ui.theme.AccentBlue
import com.guruapp.os.ui.theme.AccentOrange
import com.guruapp.os.ui.theme.AccentRed
import com.guruapp.os.ui.theme.DeepBlack
import com.guruapp.os.ui.theme.EmeraldGreen
import com.guruapp.os.ui.theme.GoldPrimary

@Composable
fun YouTubeScreen(
    onBack: () -> Unit,
    viewModel: YouTubeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    var editingItem by remember { mutableStateOf<YouTubeContentEntity?>(null) }
    var showContentDialog by remember { mutableStateOf(false) }
    var showOAuthDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { editingItem = null; showContentDialog = true },
                containerColor = GoldPrimary,
                contentColor = DeepBlack
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Video Content")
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
                    title = "YouTube Studio",
                    subtitle = "Kannada • Hindi • English Content Pipeline",
                    onBack = onBack
                )
            }

            // 3 Language Pills matching reference image (Kannada, Hindi, English)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Kannada", "Hindi", "English").forEach { lang ->
                        val active = state.selectedLanguage == lang
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { viewModel.selectLanguage(lang) },
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) GoldPrimary else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(
                                1.dp,
                                if (active) GoldPrimary else MaterialTheme.colorScheme.outline
                            )
                        ) {
                            Text(
                                text = lang,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (active) DeepBlack else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp)
                            )
                        }
                    }
                }
            }

            // Pipeline Stage Counters
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GuruStatTile("Ideas", "${state.ideasCount}", GoldPrimary, Modifier.weight(1f))
                    GuruStatTile("Scripts", "${state.scriptsCount}", AccentBlue, Modifier.weight(1f))
                    GuruStatTile("Rec/Edit", "${state.recordingCount + state.editingCount}", AccentOrange, Modifier.weight(1f))
                    GuruStatTile("Published", "${state.publishedCount}", EmeraldGreen, Modifier.weight(1f))
                }
            }

            // Format Filter (All / Shorts / Long-Form)
            item {
                GuruFilterChipRow(
                    options = listOf("All", "Shorts", "Long-Form"),
                    selected = state.selectedFormat,
                    onSelect = viewModel::selectFormat
                )
            }

            // Stage Filter
            item {
                GuruFilterChipRow(
                    options = listOf("All", "Idea", "Scripting", "Recording", "Editing", "Scheduled", "Published"),
                    selected = state.selectedStage,
                    onSelect = viewModel::selectStage
                )
            }

            // Official YouTube Data API & Analytics OAuth Card (Zero Fake Stats)
            item {
                GuruCard(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    borderColor = AccentRed.copy(alpha = 0.45f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Channel Analytics (Official API)", style = MaterialTheme.typography.titleMedium, color = GoldPrimary)
                            Text(
                                text = if (state.settings.youtubeAccessToken.isNotBlank())
                                    "Connected: ${state.settings.youtubeChannelTitle.ifBlank { "OAuth Token Active" }}"
                                else "Not connected — authenticate via Google OAuth 2.0",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (state.settings.youtubeAccessToken.isNotBlank()) {
                            IconButton(onClick = { viewModel.refreshChannelAnalytics() }) {
                                Icon(Icons.Default.Refresh, contentDescription = "Refresh Analytics", tint = EmeraldGreen)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    when {
                        state.isLoadingAnalytics -> {
                            CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                        }
                        state.liveStats != null -> {
                            val stats = state.liveStats!!
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                GuruStatTile("Subscribers", "${stats.subscriberCount}", GoldPrimary, Modifier.weight(1f))
                                GuruStatTile("Total Views", "${stats.viewCount}", EmeraldGreen, Modifier.weight(1f))
                                GuruStatTile("Videos", "${stats.videoCount}", AccentBlue, Modifier.weight(1f))
                            }
                            stats.estimatedMinutesWatched30d?.let { mins ->
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    "30-Day Watch Time: ${mins / 60} hrs • Avg View Duration: ${stats.averageViewDurationSeconds30d ?: 0}s",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            TextButton(onClick = { viewModel.disconnectYouTube() }) {
                                Text("Disconnect Channel", color = AccentRed)
                            }
                        }
                        else -> {
                            if (!state.analyticsError.isNullOrBlank()) {
                                Text(
                                    text = state.analyticsError!!,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = AccentOrange
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                            }
                            OutlinedButton(onClick = { showOAuthDialog = true }) {
                                Text("Configure & Connect YouTube OAuth")
                            }
                        }
                    }
                }
            }

            // Content Pipeline Items
            if (state.filteredItems.isEmpty()) {
                item {
                    GuruEmptyState(
                        icon = Icons.Default.PlayCircle,
                        title = "No ${state.selectedLanguage} videos in this view",
                        subtitle = "Tap + to add a content idea, script, or scheduled upload.",
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            } else {
                items(state.filteredItems, key = { it.id }) { item ->
                    GuruCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.title, style = MaterialTheme.typography.titleMedium, color = GoldPrimary)
                                Text(
                                    "${item.language} • ${item.format} • ${item.stage}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = EmeraldGreen
                                )
                                if (item.scriptText.isNotBlank()) {
                                    Text(
                                        text = item.scriptText.take(90),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2
                                    )
                                }
                            }
                            IconButton(onClick = { editingItem = item; showContentDialog = true }) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit Content", tint = GoldPrimary)
                            }
                            IconButton(onClick = { viewModel.deleteContent(item) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete Content", tint = AccentRed)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showContentDialog) {
        YouTubeContentDialog(
            defaultLanguage = state.selectedLanguage,
            initial = editingItem,
            onDismiss = { showContentDialog = false },
            onSave = { item ->
                viewModel.saveContent(item)
                showContentDialog = false
            }
        )
    }

    if (showOAuthDialog) {
        var clientId by remember { mutableStateOf(state.settings.youtubeClientId) }
        AlertDialog(
            onDismissRequest = { showOAuthDialog = false },
            title = { Text("YouTube OAuth 2.0 Setup") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Enter your Google Cloud OAuth 2.0 Android Client ID (with YouTube Data API v3 & Analytics API enabled). Redirect URI: com.guruapp.os:/oauth2redirect",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OutlinedTextField(
                        value = clientId,
                        onValueChange = { clientId = it },
                        label = { Text("OAuth Client ID") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = clientId.isNotBlank(),
                    onClick = {
                        viewModel.saveClientId(clientId)
                        val authUri = viewModel.buildOAuthUri(clientId)
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, authUri))
                        }
                        showOAuthDialog = false
                    }
                ) { Text("Sign In with Google") }
            },
            dismissButton = {
                TextButton(onClick = { showOAuthDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun YouTubeContentDialog(
    defaultLanguage: String,
    initial: YouTubeContentEntity?,
    onDismiss: () -> Unit,
    onSave: (YouTubeContentEntity) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var language by remember { mutableStateOf(initial?.language ?: defaultLanguage) }
    var format by remember { mutableStateOf(initial?.format ?: "Long-Form") }
    var stage by remember { mutableStateOf(initial?.stage ?: "Idea") }
    var scriptText by remember { mutableStateOf(initial?.scriptText ?: "") }
    var notes by remember { mutableStateOf(initial?.notes ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add YouTube Content" else "Edit Content & Script") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("Video Title / Idea") }, singleLine = true)
                OutlinedTextField(language, { language = it }, label = { Text("Language (Kannada/Hindi/English)") }, singleLine = true)
                OutlinedTextField(format, { format = it }, label = { Text("Format (Long-Form or Shorts)") }, singleLine = true)
                OutlinedTextField(stage, { stage = it }, label = { Text("Stage (Idea/Scripting/Recording/Editing/Scheduled/Published)") }, singleLine = true)
                OutlinedTextField(scriptText, { scriptText = it }, label = { Text("Script / Talking Points") }, minLines = 3)
                OutlinedTextField(notes, { notes = it }, label = { Text("Production Notes / Publish Schedule") })
            }
        },
        confirmButton = {
            Button(
                enabled = title.isNotBlank(),
                onClick = {
                    val normLang = when {
                        language.equals("Hindi", true) -> "Hindi"
                        language.equals("English", true) -> "English"
                        else -> "Kannada"
                    }
                    val normFormat = if (format.contains("Short", ignoreCase = true)) "Shorts" else "Long-Form"
                    onSave(
                        YouTubeContentEntity(
                            id = initial?.id ?: 0L,
                            title = title.trim(),
                            language = normLang,
                            format = normFormat,
                            stage = stage.trim().ifBlank { "Idea" },
                            scriptText = scriptText.trim(),
                            notes = notes.trim()
                        )
                    )
                }
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
