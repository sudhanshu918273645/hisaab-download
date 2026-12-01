package com.hisaab.app.core.update

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.net.HttpURLConnection
import java.net.URL

/**
 * Reads the newest published release and reports it only when it is strictly newer
 * than the installed version. Every failure is silent: the app must never nag or
 * block on a missing network.
 */
class UpdateChecker {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    suspend fun latest(currentVersion: String): UpdateInfo? = withContext(Dispatchers.IO) {
        val connection = try {
            (URL(RELEASES_URL).openConnection() as HttpURLConnection).apply {
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                requestMethod = "GET"
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "Hisaab-Android")
            }
        } catch (t: Throwable) {
            return@withContext null
        }

        try {
            if (connection.responseCode !in 200..299) return@withContext null
            val payload = connection.inputStream.bufferedReader().use { it.readText() }
            val release = json.decodeFromString<GitHubRelease>(payload)
            val remote = normalise(release.tagName)
            if (remote.isEmpty() || !isNewer(remote, currentVersion)) return@withContext null
            val apk = release.assets.firstOrNull { it.name.endsWith(".apk", ignoreCase = true) }
                ?: return@withContext null
            UpdateInfo(
                version = remote,
                notes = release.body.trim(),
                apkUrl = apk.downloadUrl,
                sizeBytes = apk.size,
            )
        } catch (t: Throwable) {
            null
        } finally {
            connection.disconnect()
        }
    }

    companion object {
        /** Public download repository that hosts the signed APK. */
        const val REPO = "sudhanshu918273645/hisaab-download"

        private const val RELEASES_URL = "https://api.github.com/repos/$REPO/releases/latest"
        private const val CONNECT_TIMEOUT_MS = 5_000
        private const val READ_TIMEOUT_MS = 8_000

        private fun normalise(tag: String): String =
            tag.trim().removePrefix("v").removePrefix("V")

        /** True when [remote] is a higher dotted version than [local]. */
        fun isNewer(remote: String, local: String): Boolean = compare(remote, local) > 0

        private fun compare(remote: String, local: String): Int {
            val a = remote.split('.', '-').mapNotNull { it.toIntOrNull() }
            val b = local.split('.', '-').mapNotNull { it.toIntOrNull() }
            for (index in 0 until maxOf(a.size, b.size)) {
                val left = a.getOrElse(index) { 0 }
                val right = b.getOrElse(index) { 0 }
                if (left != right) return left.compareTo(right)
            }
            return 0
        }
    }
}
