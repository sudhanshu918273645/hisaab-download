package com.hisaab.app.core.update

import android.content.Context

/**
 * Remembers when the app last looked for a release and which version the user asked
 * to postpone, so the dialog appears once per release instead of on every launch.
 *
 * Two clocks are kept on purpose:
 *  - [lastCheckAt] is every attempt, success or not,
 *  - [lastSuccessAt] only moves when GitHub actually answered.
 *
 * A failed attempt (no internet, GitHub hiccup) therefore retries in minutes instead of
 * silencing the updater for the rest of the day, which is what made a published release
 * invisible to users who had opened the app once while offline.
 */
class UpdatePrefs(context: Context) {

    private val prefs =
        context.applicationContext.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    var lastCheckAt: Long
        get() = prefs.getLong(KEY_LAST_CHECK, 0L)
        set(value) = prefs.edit().putLong(KEY_LAST_CHECK, value).apply()

    var lastSuccessAt: Long
        get() = prefs.getLong(KEY_LAST_SUCCESS, 0L)
        set(value) = prefs.edit().putLong(KEY_LAST_SUCCESS, value).apply()

    private var snoozedVersion: String?
        get() = prefs.getString(KEY_SNOOZE_VERSION, null)
        set(value) = prefs.edit().putString(KEY_SNOOZE_VERSION, value).apply()

    private var snoozeUntil: Long
        get() = prefs.getLong(KEY_SNOOZE_UNTIL, 0L)
        set(value) = prefs.edit().putLong(KEY_SNOOZE_UNTIL, value).apply()

    /** True when an automatic check should run now. */
    fun isDueForAutoCheck(now: Long = System.currentTimeMillis()): Boolean =
        AutoCheckSchedule.isDue(now, lastCheckAt, lastSuccessAt)

    fun isSnoozed(version: String): Boolean =
        snoozedVersion == version && System.currentTimeMillis() < snoozeUntil

    fun snooze(version: String) {
        snoozedVersion = version
        snoozeUntil = System.currentTimeMillis() + SNOOZE_MS
    }

    fun clearSnooze() {
        snoozedVersion = null
        snoozeUntil = 0L
    }

    companion object {
        private const val FILE_NAME = "update_state"
        private const val KEY_LAST_CHECK = "last_check"
        private const val KEY_LAST_SUCCESS = "last_success"
        private const val KEY_SNOOZE_VERSION = "snooze_version"
        private const val KEY_SNOOZE_UNTIL = "snooze_until"

        /** "Later" buys three quiet days. */
        private const val SNOOZE_MS = 3L * 24 * 60 * 60 * 1000
    }
}

/**
 * When the silent check is allowed to run again.
 *
 * The app checks every time it comes to the foreground, so the only job here is to stop a
 * burst of launches from hammering the GitHub API. After a real answer the wait is short
 * enough that a release published minutes ago is still picked up on the next open.
 */
internal object AutoCheckSchedule {

    /** Minimum gap after a successful check. */
    const val SUCCESS_INTERVAL_MS = 15L * 60 * 1000

    /** Minimum gap after a failed check, so an offline moment is not a lockout. */
    const val RETRY_INTERVAL_MS = 2L * 60 * 1000

    fun isDue(now: Long, lastAttemptAt: Long, lastSuccessAt: Long): Boolean =
        now - lastAttemptAt >= RETRY_INTERVAL_MS &&
            now - lastSuccessAt >= SUCCESS_INTERVAL_MS
}
