package com.guruapp.os

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import com.guruapp.os.data.local.UserPreferences
import com.guruapp.os.data.local.UserSettings
import com.guruapp.os.data.remote.YouTubeApiClient
import com.guruapp.os.ui.navigation.GuruAppRoot
import com.guruapp.os.ui.theme.GuruAppTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var userPreferences: UserPreferences

    @Inject
    lateinit var youTubeApiClient: YouTubeApiClient

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* Permission state handled cleanly in Settings & ReminderWorker */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        requestNotificationPermissionIfNeeded()
        handleOAuthIntent(intent)

        setContent {
            val settings by userPreferences.settingsFlow.collectAsState(initial = UserSettings())
            GuruAppTheme(darkTheme = settings.isDarkTheme) {
                GuruAppRoot()
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleOAuthIntent(intent)
    }

    private fun handleOAuthIntent(intent: Intent?) {
        val data = intent?.data ?: return
        if (data.scheme == "com.guruapp.os" && data.host == "oauth2redirect") {
            val token = youTubeApiClient.extractAccessTokenFromRedirect(data)
            if (!token.isNullOrBlank()) {
                lifecycleScope.launch {
                    val current = userPreferences.settingsFlow.first()
                    userPreferences.updateYouTubeCredentials(
                        clientId = current.youtubeClientId,
                        accessToken = token,
                        channelTitle = current.youtubeChannelTitle
                    )
                }
            }
        }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}
