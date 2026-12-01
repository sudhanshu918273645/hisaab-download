package com.hisaab.app.core.update

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Guards the throttle that decides when the silent update check may run again.
 *
 * The bug this prevents: the app used to record "checked" even when the request failed, so
 * one launch without internet hid every later release for 24 hours.
 */
class AutoCheckScheduleTest {

    private val minute = 60_000L

    @Test
    fun `never checked before means due immediately`() {
        assertTrue(AutoCheckSchedule.isDue(now = 1_000_000L, lastAttemptAt = 0L, lastSuccessAt = 0L))
    }

    @Test
    fun `right after a success it waits the success interval`() {
        val now = 100 * minute
        assertFalse(
            AutoCheckSchedule.isDue(now, lastAttemptAt = now, lastSuccessAt = now),
        )
        assertTrue(
            AutoCheckSchedule.isDue(
                now + AutoCheckSchedule.SUCCESS_INTERVAL_MS,
                lastAttemptAt = now,
                lastSuccessAt = now,
            ),
        )
    }

    @Test
    fun `a failed check retries in minutes, not tomorrow`() {
        val now = 100 * minute
        // Attempt just happened, but the last real answer was long ago: failure, not success.
        val lastSuccess = now - 5 * 60 * minute
        assertFalse(
            AutoCheckSchedule.isDue(now, lastAttemptAt = now, lastSuccessAt = lastSuccess),
        )
        assertTrue(
            AutoCheckSchedule.isDue(
                now + AutoCheckSchedule.RETRY_INTERVAL_MS,
                lastAttemptAt = now,
                lastSuccessAt = lastSuccess,
            ),
        )
    }

    @Test
    fun `retry wait is much shorter than the success wait`() {
        assertTrue(AutoCheckSchedule.RETRY_INTERVAL_MS < AutoCheckSchedule.SUCCESS_INTERVAL_MS)
        assertTrue(AutoCheckSchedule.SUCCESS_INTERVAL_MS <= 30 * minute)
    }
}
