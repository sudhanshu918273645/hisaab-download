package com.hisaab.app.feature.backup

import android.content.Context

/**
 * Tiny mirror of the auto-backup switch, readable before Room/SQLCipher is ready.
 *
 * The Application must never inject a DAO: that would open the encrypted database on every
 * process start (and break tests on a plain JVM). BackupViewModel writes both this flag and
 * the Room setting; the worker scheduler reads this one.
 */
object BackupPrefs {
    private const val NAME = "hisaab_backup_prefs"
    private const val KEY_AUTO = "auto_backup_enabled"

    fun isEnabled(context: Context): Boolean =
        context.getSharedPreferences(NAME, Context.MODE_PRIVATE).getBoolean(KEY_AUTO, true)

    fun setEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_AUTO, enabled)
            .apply()
    }
}
