package com.hisaab.app.core.update

import android.content.Context

/**
 * Remembers when the app last looked for a release and which version the user asked
 * to postpone, so the dialog appears once per release instead of on every launch.
 */
class UpdatePrefs(context: Context) {

    private val prefs =
        context.applicationContext.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    var lastCheckAt: Long
        get() = prefs.getLong(KEY_LAST_CHECK, 0L)
        set(value) = prefs.edit().putLong(KEY_LAST_CHECK, value).apply()

    private var snoozedVersion: String?
        get() = prefs.getString(KEY_SNOOZE_VERSION, null)
        set(value) = prefs.edit().putString(KEY_SNOOZE_VERSION, value).apply()

    private var snoozeUntil: Long
        get() = prefs.getLong(KEY_SNOOZE_UNTIL, 0L)
        set(value) = prefs.edit().putLong(KEY_SNOOZE_UNTIL, value).apply()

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
        private const val KEY_SNOOZE_VERSION = "snooze_version"
        private const val KEY_SNOOZE_UNTIL = "snooze_until"

        /** "Later" buys three quiet days. */
        private const val SNOOZE_MS = 3L * 24 * 60 * 60 * 1000

        /** At most one automatic check per day. */
        const val CHECK_INTERVAL_MS = 24L * 60 * 60 * 1000
    }
}
