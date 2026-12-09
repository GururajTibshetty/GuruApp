package com.guruapp.os.ui.youtube

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.guruapp.os.data.local.UserSettings
import com.guruapp.os.data.local.entities.YouTubeContentEntity
import com.guruapp.os.data.remote.YouTubeApiClient
import com.guruapp.os.data.remote.YouTubeApiResult
import com.guruapp.os.data.remote.YouTubeChannelStats
import com.guruapp.os.data.repository.GuruRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class YouTubeUiState(
    val selectedLanguage: String = "Kannada",
    val selectedFormat: String = "All",
    val selectedStage: String = "All",
    val allItems: List<YouTubeContentEntity> = emptyList(),
    val filteredItems: List<YouTubeContentEntity> = emptyList(),
    val settings: UserSettings = UserSettings(),
    val liveStats: YouTubeChannelStats? = null,
    val analyticsError: String? = null,
    val isLoadingAnalytics: Boolean = false
) {
    val languageItems: List<YouTubeContentEntity>
        get() = allItems.filter { it.language == selectedLanguage }
    val ideasCount: Int get() = languageItems.count { it.stage == "Idea" }
    val scriptsCount: Int get() = languageItems.count { it.stage == "Scripting" }
    val recordingCount: Int get() = languageItems.count { it.stage == "Recording" }
    val editingCount: Int get() = languageItems.count { it.stage == "Editing" }
    val scheduledCount: Int get() = languageItems.count { it.stage == "Scheduled" }
    val publishedCount: Int get() = languageItems.count { it.stage == "Published" }
}

@HiltViewModel
class YouTubeViewModel @Inject constructor(
    private val repository: GuruRepository,
    private val youTubeApiClient: YouTubeApiClient
) : ViewModel() {

    private val selectedLanguage = MutableStateFlow("Kannada")
    private val selectedFormat = MutableStateFlow("All")
    private val selectedStage = MutableStateFlow("All")
    private val liveStats = MutableStateFlow<YouTubeChannelStats?>(null)
    private val analyticsError = MutableStateFlow<String?>(null)
    private val isLoadingAnalytics = MutableStateFlow(false)

    private val filtersFlow = combine(
        selectedLanguage,
        selectedFormat,
        selectedStage
    ) { lang, format, stage -> Triple(lang, format, stage) }

    private val analyticsFlow = combine(
        liveStats,
        analyticsError,
        isLoadingAnalytics
    ) { stats, err, loading -> Triple(stats, err, loading) }

    val uiState: StateFlow<YouTubeUiState> = combine(
        filtersFlow,
        repository.youTubeDao.observeAllContent(),
        repository.userPreferences.settingsFlow,
        analyticsFlow
    ) { filters, allItems, settings, analytics ->
        val (lang, format, stage) = filters
        val filtered = allItems.filter { item ->
            item.language == lang &&
                (format == "All" || item.format == format) &&
                (stage == "All" || item.stage == stage)
        }
        YouTubeUiState(
            selectedLanguage = lang,
            selectedFormat = format,
            selectedStage = stage,
            allItems = allItems,
            filteredItems = filtered,
            settings = settings,
            liveStats = analytics.first,
            analyticsError = analytics.second,
            isLoadingAnalytics = analytics.third
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = YouTubeUiState()
    )

    fun selectLanguage(lang: String) { selectedLanguage.value = lang }
    fun selectFormat(format: String) { selectedFormat.value = format }
    fun selectStage(stage: String) { selectedStage.value = stage }

    fun saveContent(item: YouTubeContentEntity) {
        viewModelScope.launch { repository.saveYouTubeContent(item) }
    }

    fun deleteContent(item: YouTubeContentEntity) {
        viewModelScope.launch { repository.deleteYouTubeContent(item) }
    }

    fun saveClientId(clientId: String) {
        viewModelScope.launch {
            val current = repository.userPreferences.settingsFlow.first()
            repository.userPreferences.updateYouTubeCredentials(
                clientId = clientId,
                accessToken = current.youtubeAccessToken,
                channelTitle = current.youtubeChannelTitle
            )
        }
    }

    fun buildOAuthUri(clientId: String): Uri = youTubeApiClient.buildOAuthAuthorizationUri(clientId)

    fun refreshChannelAnalytics() {
        viewModelScope.launch {
            val settings = repository.userPreferences.settingsFlow.first()
            if (settings.youtubeAccessToken.isBlank()) {
                analyticsError.value = "Connect your YouTube channel via Google OAuth to view real live analytics."
                liveStats.value = null
                return@launch
            }
            isLoadingAnalytics.value = true
            analyticsError.value = null
            when (val result = youTubeApiClient.fetchChannelAnalytics(settings.youtubeAccessToken)) {
                is YouTubeApiResult.Success -> {
                    liveStats.value = result.stats
                    repository.userPreferences.updateYouTubeCredentials(
                        clientId = settings.youtubeClientId,
                        accessToken = settings.youtubeAccessToken,
                        channelTitle = result.stats.channelTitle
                    )
                }
                is YouTubeApiResult.Error -> {
                    liveStats.value = null
                    analyticsError.value = result.message
                }
            }
            isLoadingAnalytics.value = false
        }
    }

    fun disconnectYouTube() {
        viewModelScope.launch {
            repository.userPreferences.clearYouTubeSession()
            liveStats.value = null
            analyticsError.value = null
        }
    }
}
