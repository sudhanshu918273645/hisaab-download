package com.hisaab.app.core.update

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.net.HttpURLConnection
import java.net.URL

/** What the last look at GitHub produced. */
sealed interface CheckOutcome {
    /** The installed build is the newest published one. */
    data object UpToDate : CheckOutcome

    /** Nothing came back: offline, timeout, or an unreadable response. */
    data object NoNetwork : CheckOutcome

    /** A higher version is published and ready to download. */
    data class Available(val info: UpdateInfo) : CheckOutcome
}

/**
 * Reads the newest published release.
 *
 * Every failure is reported as [CheckOutcome.NoNetwork] instead of an exception: a missing
 * network must never crash or block the app.
 */
class UpdateChecker {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    suspend fun check(currentVersion: String): CheckOutcome = withContext(Dispatchers.IO) {
        val connection = try {
            (URL(RELEASES_URL).openConnection() as HttpURLConnection).apply {
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                requestMethod = "GET"
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "Hisaab-Android")
            }
        } catch (t: Throwable) {
            Log.w(TAG, "connect failed", t)
            return@withContext CheckOutcome.NoNetwork
        }

        try {
            val code = connection.responseCode
            Log.i(TAG, "GET $RELEASES_URL -> $code")
            if (code !in 200..299) {
                Log.w(TAG, "unexpected status $code: ${connection.errorStream?.readBytes()?.size ?: 0} bytes")
                return@withContext CheckOutcome.NoNetwork
            }
            val payload = connection.inputStream.bufferedReader().use { it.readText() }
            val release = json.decodeFromString<GitHubRelease>(payload)
            val remote = normalise(release.tagName)
            // Never log the payload: it is remote content, only the fields we compare matter.
            Log.i(TAG, "remote=$remote local=$currentVersion newer=${isNewer(remote, currentVersion)}")
            if (remote.isEmpty() || !isNewer(remote, currentVersion)) {
                return@withContext CheckOutcome.UpToDate
            }
            val apk = release.assets.firstOrNull { it.name.endsWith(".apk", ignoreCase = true) }
                ?: return@withContext CheckOutcome.UpToDate
            CheckOutcome.Available(
                UpdateInfo(
                    version = remote,
                    notes = release.body.trim(),
                    apkUrl = apk.downloadUrl,
                    sizeBytes = apk.size,
                ),
            )
        } catch (t: Throwable) {
            Log.w(TAG, "read failed", t)
            CheckOutcome.NoNetwork
        } finally {
            connection.disconnect()
        }
    }

    companion object {
        /** Public download repository that hosts the signed APK. */
        const val REPO = "sudhanshu918273645/hisaab-download"

        private const val TAG = "HisaabUpdate"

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
