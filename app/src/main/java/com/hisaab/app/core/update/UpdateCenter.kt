package com.hisaab.app.core.update

import android.content.Context
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Single source of truth for "is there a newer Hisaab?".
 *
 * The automatic check runs every time the app comes to the foreground, throttled by
 * [AutoCheckSchedule] so a burst of launches does not hammer the API. The Profile row calls
 * [checkNow], which ignores both the throttle and any earlier "Later". Any update that is
 * found is published through [info], which the root dialog observes.
 */
object UpdateCenter {

    private val checker = UpdateChecker()

    /** One check at a time: foreground and the Profile button must never race. */
    private val mutex = Mutex()

    /**
     * True once this process has checked. A brand new process is a real new session (the OS
     * killed the app, or the user closed it), so it always gets a fresh look; only warm
     * foreground returns are throttled.
     */
    private var checkedInThisProcess = false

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

    /**
     * Silent check, called on every foreground.
     *
     * Never shows anything when offline, already current, or snoozed. A failed attempt only
     * shortens the next wait; it never silences the updater for the rest of the day.
     */
    suspend fun autoCheck(context: Context) {
        if (mutex.isLocked) return
        mutex.withLock {
            val prefs = UpdatePrefs(context)
            val firstInProcess = !checkedInThisProcess
            if (!firstInProcess && !prefs.isDueForAutoCheck()) {
                Log.i(TAG, "autoCheck: throttled, next window not open")
                return
            }
            checkedInThisProcess = true

            val local = installedVersion(context)
            Log.i(TAG, "autoCheck: start, installed=$local")
            prefs.lastCheckAt = System.currentTimeMillis()
            val outcome = checker.check(local)
            if (outcome !is CheckOutcome.NoNetwork) {
                prefs.lastSuccessAt = System.currentTimeMillis()
            }
            Log.i(TAG, "autoCheck: outcome=$outcome")
            if (outcome is CheckOutcome.Available && !prefs.isSnoozed(outcome.info.version)) {
                _info.value = outcome.info
            }
        }
    }

    /**
     * User-initiated check: ignores the throttle and any earlier "Later".
     * Returns the outcome so the caller can explain the result.
     */
    suspend fun checkNow(context: Context): CheckOutcome = mutex.withLock {
        val prefs = UpdatePrefs(context)
        val now = System.currentTimeMillis()
        val local = installedVersion(context)
        Log.i(TAG, "checkNow: start, installed=$local")
        prefs.lastCheckAt = now
        val outcome = checker.check(local)
        if (outcome !is CheckOutcome.NoNetwork) {
            prefs.lastSuccessAt = now
        }
        Log.i(TAG, "checkNow: outcome=$outcome")
        checkedInThisProcess = true
        when (outcome) {
            is CheckOutcome.Available -> {
                prefs.clearSnooze()
                _info.value = outcome.info
            }
            else -> Unit
        }
        outcome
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
    private const val TAG = "HisaabUpdate"
}

