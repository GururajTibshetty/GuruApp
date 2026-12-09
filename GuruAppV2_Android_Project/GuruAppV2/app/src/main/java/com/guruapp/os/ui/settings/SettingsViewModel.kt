package com.guruapp.os.ui.settings

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.guruapp.os.data.backup.DataBackupManager
import com.guruapp.os.data.local.UserPreferences
import com.guruapp.os.data.local.UserSettings
import com.guruapp.os.worker.ReminderScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val userPreferences: UserPreferences,
    private val backupManager: DataBackupManager,
    private val reminderScheduler: ReminderScheduler
) : ViewModel() {

    val settings: StateFlow<UserSettings> = userPreferences.settingsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UserSettings()
        )

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage

    fun clearStatus() { _statusMessage.value = null }

    fun updateProfile(name: String, business: String, motto: String) {
        viewModelScope.launch {
            userPreferences.updateProfile(name, business, motto)
            _statusMessage.value = "Profile saved."
        }
    }

    fun setDarkTheme(isDark: Boolean) {
        viewModelScope.launch { userPreferences.setDarkTheme(isDark) }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            userPreferences.setNotificationsEnabled(enabled)
            if (enabled) {
                val s = settings.value
                reminderScheduler.scheduleDailyReminder(
                    uniqueName = ReminderScheduler.WORK_DAILY_PLAN,
                    hour = s.dailyReminderHour,
                    minute = s.dailyReminderMinute,
                    title = "Guru App Daily Plan",
                    message = "Review your 100-Day Challenge and today's priorities.",
                    notificationId = 1001
                )
            } else {
                reminderScheduler.cancelReminder(ReminderScheduler.WORK_DAILY_PLAN)
                reminderScheduler.cancelReminder(ReminderScheduler.WORK_WORKOUT)
            }
        }
    }

    fun updateDailyReminderTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            userPreferences.setDailyReminderTime(hour, minute)
            reminderScheduler.scheduleDailyReminder(
                uniqueName = ReminderScheduler.WORK_DAILY_PLAN,
                hour = hour,
                minute = minute,
                title = "Guru App Daily Plan",
                message = "Review your 100-Day Challenge and today's priorities.",
                notificationId = 1001
            )
            _statusMessage.value = "Daily reminder scheduled for %02d:%02d.".format(hour, minute)
        }
    }

    fun setPrivacyLocalOnly(localOnly: Boolean) {
        viewModelScope.launch { userPreferences.setPrivacyLocalOnly(localOnly) }
    }

    fun exportJsonToUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            runCatching {
                val json = backupManager.exportFullJson()
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    } ?: error("Cannot open destination file.")
                }
            }.onSuccess {
                _statusMessage.value = "Full JSON backup exported successfully."
            }.onFailure { e ->
                _statusMessage.value = "JSON export failed: ${e.localizedMessage}"
            }
        }
    }

    fun exportCsvToUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            runCatching {
                val csv = backupManager.exportSummaryCsv()
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(csv.toByteArray(Charsets.UTF_8))
                    } ?: error("Cannot open destination file.")
                }
            }.onSuccess {
                _statusMessage.value = "CSV report exported successfully."
            }.onFailure { e ->
                _statusMessage.value = "CSV export failed: ${e.localizedMessage}"
            }
        }
    }

    fun restoreJsonFromUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            runCatching {
                val content = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                        ?: error("Cannot read selected backup file.")
                }
                backupManager.restoreFromJson(content).getOrThrow()
            }.onSuccess { count ->
                _statusMessage.value = "Backup restored successfully ($count records imported)."
            }.onFailure { e ->
                _statusMessage.value = "Restore failed: ${e.localizedMessage}"
            }
        }
    }
}
