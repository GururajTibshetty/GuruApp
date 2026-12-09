package com.guruapp.os.data.remote

import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

data class YouTubeChannelStats(
    val channelId: String,
    val channelTitle: String,
    val subscriberCount: Long,
    val viewCount: Long,
    val videoCount: Long,
    val estimatedMinutesWatched30d: Long?,
    val averageViewDurationSeconds30d: Long?
)

sealed class YouTubeApiResult {
    data class Success(val stats: YouTubeChannelStats) : YouTubeApiResult()
    data class Error(val message: String) : YouTubeApiResult()
}

/**
 * Integrates with the official YouTube Data API v3 and YouTube Analytics API v2
 * using OAuth 2.0 Bearer tokens. Never returns simulated or placeholder live metrics.
 */
@Singleton
class YouTubeApiClient @Inject constructor() {

    companion object {
        const val REDIRECT_URI = "com.guruapp.os:/oauth2redirect"
        const val SCOPE_READONLY =
            "https://www.googleapis.com/auth/youtube.readonly https://www.googleapis.com/auth/yt-analytics.readonly"
    }

    fun buildOAuthAuthorizationUri(clientId: String): Uri {
        return Uri.parse("https://accounts.google.com/o/oauth2/v2/auth")
            .buildUpon()
            .appendQueryParameter("client_id", clientId.trim())
            .appendQueryParameter("redirect_uri", REDIRECT_URI)
            .appendQueryParameter("response_type", "token")
            .appendQueryParameter("scope", SCOPE_READONLY)
            .appendQueryParameter("include_granted_scopes", "true")
            .build()
    }

    fun extractAccessTokenFromRedirect(uri: Uri): String? {
        val fragment = uri.fragment ?: return null
        val params = fragment.split("&").associate { pair ->
            val parts = pair.split("=", limit = 2)
            parts[0] to (parts.getOrNull(1) ?: "")
        }
        return params["access_token"]?.takeIf { it.isNotBlank() }
    }

    suspend fun fetchChannelAnalytics(accessToken: String): YouTubeApiResult = withContext(Dispatchers.IO) {
        if (accessToken.isBlank()) {
            return@withContext YouTubeApiResult.Error("Not connected. Sign in with Google OAuth to load live channel analytics.")
        }
        try {
            val channelJson = httpGet(
                urlStr = "https://www.googleapis.com/youtube/v3/channels?part=snippet,statistics&mine=true",
                accessToken = accessToken
            ) ?: return@withContext YouTubeApiResult.Error("Unable to reach YouTube Data API. Check connection or re-authenticate.")

            val root = JSONObject(channelJson)
            val items = root.optJSONArray("items")
            if (items == null || items.length() == 0) {
                return@withContext YouTubeApiResult.Error("No YouTube channel found for the authenticated Google account.")
            }
            val channel = items.getJSONObject(0)
            val channelId = channel.optString("id", "")
            val snippet = channel.optJSONObject("snippet")
            val statistics = channel.optJSONObject("statistics")

            val title = snippet?.optString("title", "Connected Channel") ?: "Connected Channel"
            val subs = statistics?.optString("subscriberCount", "0")?.toLongOrNull() ?: 0L
            val views = statistics?.optString("viewCount", "0")?.toLongOrNull() ?: 0L
            val videos = statistics?.optString("videoCount", "0")?.toLongOrNull() ?: 0L

            // Fetch 30-day watch time from YouTube Analytics API v2
            val endDate = LocalDate.now().toString()
            val startDate = LocalDate.now().minusDays(30).toString()
            var watchMinutes: Long? = null
            var avgDuration: Long? = null
            val analyticsUrl =
                "https://youtubeanalytics.googleapis.com/v2/reports?ids=channel==MINE&startDate=$startDate&endDate=$endDate&metrics=estimatedMinutesWatched,averageViewDuration"
            val analyticsJson = httpGet(analyticsUrl, accessToken)
            if (analyticsJson != null) {
                val aRoot = JSONObject(analyticsJson)
                val rows = aRoot.optJSONArray("rows")
                if (rows != null && rows.length() > 0) {
                    val row = rows.getJSONArray(0)
                    watchMinutes = row.optLong(0)
                    avgDuration = row.optLong(1)
                }
            }

            YouTubeApiResult.Success(
                YouTubeChannelStats(
                    channelId = channelId,
                    channelTitle = title,
                    subscriberCount = subs,
                    viewCount = views,
                    videoCount = videos,
                    estimatedMinutesWatched30d = watchMinutes,
                    averageViewDurationSeconds30d = avgDuration
                )
            )
        } catch (e: Exception) {
            YouTubeApiResult.Error(e.localizedMessage ?: "Failed to fetch YouTube analytics.")
        }
    }

    private fun httpGet(urlStr: String, accessToken: String): String? {
        val connection = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 10_000
            readTimeout = 10_000
            setRequestProperty("Authorization", "Bearer $accessToken")
            setRequestProperty("Accept", "application/json")
        }
        return try {
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else return null
            BufferedReader(InputStreamReader(stream)).use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }
}
