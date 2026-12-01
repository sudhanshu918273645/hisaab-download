package com.hisaab.app.feature.reminders

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.LocalDate
import java.time.ZoneId
import java.util.concurrent.TimeUnit
import javax.inject.Inject

/**
 * Schedules one **inexact** local notification per party on the due date (SPEC §9 / F7).
 *
 * WorkManager's persisted work already survives a reboot on the target API range; enqueued
 * work is replayed by the system without a custom BOOT_COMPLETED receiver. The unique-work
 * name makes re-setting a date replace the old job instead of stacking duplicates.
 */
class ReminderScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
) {

    fun scheduleFor(partyId: String, dueEpochDay: Long) {
        val delay = initialDelayMillis(dueEpochDay, System.currentTimeMillis())
        val name = uniqueWorkName(partyId)
        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setInputData(workDataOf(ReminderWorker.KEY_PARTY_ID to partyId))
            .setConstraints(Constraints.NONE) // must fire offline, no charging requirement
            .addTag(name)
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            name,
            ExistingWorkPolicy.REPLACE,
            request,
        )
    }

    /** Called when the due date is removed so a stale notification cannot fire. */
    fun cancelFor(partyId: String) {
        WorkManager.getInstance(context).cancelUniqueWork(uniqueWorkName(partyId))
    }

    companion object {
        const val WORK_NAME_PREFIX = "reminder_"

        fun uniqueWorkName(partyId: String): String = "$WORK_NAME_PREFIX$partyId"

        /** 10:00 in the user's local zone on the due epoch-day. */
        internal fun dueTimeMillis(dueEpochDay: Long): Long =
            LocalDate.ofEpochDay(dueEpochDay)
                .atTime(10, 0)
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()

        /** A past 10:00 on the due day fires on the next work cycle, never with a negative delay. */
        internal fun initialDelayMillis(dueEpochDay: Long, nowMillis: Long): Long =
            (dueTimeMillis(dueEpochDay) - nowMillis).coerceAtLeast(0L)
    }
}
