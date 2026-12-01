package com.hisaab.app.core.update

import android.content.Context
import android.content.pm.PackageManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Single source of truth for "is there a newer Hisaab?".
 *
 * The automatic check runs at most once a day (see [UpdatePrefs]). The Profile row calls
 * [checkNow] so a user (or the owner testing a release) never has to wait for that window.
 * Any update that is found is published through [info], which the root dialog observes.
 */
object UpdateCenter {

    private val checker = UpdateChecker()

    private val _info = MutableStateFlow<UpdateInfo?>(null)

    /** The release the user still has to act on, or null when there is nothing to show. */
    val info: StateFlow<UpdateInfo?> = _info.asStateFlow()

    /** Installed versionName, read from the package manager so it always matches the APK. */
    fun installedVersion(context: Context): String = runCatching {
        context.packageManager
            .getPackageInfo(context.packageName, 0)
            .versionName
            ?: FALLBACK_VERSION
    }.getOrDefault(FALLBACK_VERSION)

    /** Silent daily check. Never shows anything when offline or already current. */
    suspend fun autoCheck(context: Context) {
        val prefs = UpdatePrefs(context)
        val now = System.currentTimeMillis()
        if (now - prefs.lastCheckAt < UpdatePrefs.CHECK_INTERVAL_MS) return

        val outcome = checker.check(installedVersion(context))
        prefs.lastCheckAt = System.currentTimeMillis()
        if (outcome is CheckOutcome.Available && !prefs.isSnoozed(outcome.info.version)) {
            _info.value = outcome.info
        }
    }

    /**
     * User-initiated check: ignores the daily window and any earlier "Later".
     * Returns the outcome so the caller can explain the result.
     */
    suspend fun checkNow(context: Context): CheckOutcome {
        val outcome = checker.check(installedVersion(context))
        val prefs = UpdatePrefs(context)
        prefs.lastCheckAt = System.currentTimeMillis()
        when (outcome) {
            is CheckOutcome.Available -> {
                prefs.clearSnooze()
                _info.value = outcome.info
            }
            else -> Unit
        }
        return outcome
    }

    /** The user chose "Later": hide this version for three days. */
    fun dismiss(context: Context, version: String) {
        UpdatePrefs(context).snooze(version)
        _info.value = null
    }

    /** The installer took over: stop showing this release. */
    fun clear() {
        _info.value = null
    }

    private const val FALLBACK_VERSION = "0"
}
