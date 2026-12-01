package com.hisaab.app.feature.backup

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Last-backup status is derived from an existing setting key, `SettingsKeys.LAST_BACKUP_DAY`
 * (epoch-day as a string). Both manual and auto backups write it; no new preference store.
 */
object BackupStatus {

    /** Local setting key for the auto-backup switch (default on when absent). */
    const val AUTO_ENABLED_KEY = "auto_backup_enabled"

    enum class Kind { NEVER, TODAY, DAYS, STALE }

    data class Age(val kind: Kind, val days: Long = 0L)

    /** Plain words only: the screen formats this with backup_today / backup_days_ago. */
    fun classify(lastBackupDay: Long?, todayDay: Long = LocalDate.now().toEpochDay()): Age {
        if (lastBackupDay == null) return Age(Kind.NEVER)
        val days = todayDay - lastBackupDay
        return when {
            days <= 0L -> Age(Kind.TODAY)
            days >= 7L -> Age(Kind.STALE, days)
            else -> Age(Kind.DAYS, days)
        }
    }

    fun readDay(stored: String?): Long? = stored?.toLongOrNull()

    /** `hisaab-backup-2026-11-30-1842.hisaabbkp`, in the phone's own timezone. */
    fun suggestedFileName(epochMillis: Long = System.currentTimeMillis()): String {
        val local = LocalDateTime.ofInstant(Instant.ofEpochMilli(epochMillis), ZoneId.systemDefault())
        return "hisaab-backup-" + local.format(NAME_FORMAT) + ".hisaabbkp"
    }

    private val NAME_FORMAT: DateTimeFormatter =
        DateTimeFormatter.ofPattern("yyyy-MM-dd-HHmm", Locale.US)
}
