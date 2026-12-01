package com.hisaab.app.feature.onboarding

import com.google.common.truth.Truth.assertThat
import org.junit.Test

/**
 * Lockout must survive a process kill. All times here are `elapsedRealtime()`, not wall clock,
 * so changing the phone's date/time cannot shorten the lockout.
 */
class LockoutPersistenceTest {

    @Test
    fun `failed attempts and lockout end round trip through settings strings`() {
        val state = LockoutState(failedAttempts = 5, lockedUntilElapsedMs = 90_000L)
        val (attempts, end) = LockoutStore.encode(state)

        val restored = LockoutStore.decode(attempts, end, nowElapsedMs = 70_000L)

        assertThat(restored.failedAttempts).isEqualTo(5)
        assertThat(restored.lockedUntilElapsedMs).isEqualTo(90_000L)
        assertThat(restored.canAttempt(70_000L)).isFalse()
    }

    @Test
    fun `correct pin stays rejected after an app restart during lockout`() {
        val state = LockoutState(failedAttempts = 5, lockedUntilElapsedMs = 90_000L)
        val (attempts, end) = LockoutStore.encode(state)
        val restored = LockoutStore.decode(attempts, end, nowElapsedMs = 70_000L)

        assertThat(
            LockoutPolicy.allowAttempt(correctPin = true, lockout = restored, nowMs = 70_000L),
        ).isFalse()
    }

    @Test
    fun `expired lockout is cleared when the app comes back later`() {
        val state = LockoutState(failedAttempts = 5, lockedUntilElapsedMs = 90_000L)
        val (attempts, end) = LockoutStore.encode(state)

        val restored = LockoutStore.decode(attempts, end, nowElapsedMs = 120_000L)

        assertThat(restored).isEqualTo(LockoutState())
        assertThat(restored.canAttempt(120_000L)).isTrue()
    }

    @Test
    fun `corrupt settings never lock the user out`() {
        assertThat(LockoutStore.decode("oops", "oops", 1_000L)).isEqualTo(LockoutState())
        assertThat(LockoutStore.decode(null, null, 1_000L)).isEqualTo(LockoutState())
        assertThat(LockoutStore.decode("3", null, 1_000L).failedAttempts).isEqualTo(3)
    }

    @Test
    fun `successful pin clears both persisted values`() {
        val locked = LockoutState(failedAttempts = 5, lockedUntilElapsedMs = 90_000L)
        val (attempts, end) = LockoutStore.encode(locked.recordSuccess())

        assertThat(attempts).isEqualTo("0")
        assertThat(end).isEmpty()
    }

    @Test
    fun `elapsed time is monotonic even if wall clock jumps backwards`() {
        // 100s elapsed, then the user sets the date back by a day: elapsedRealtime is unchanged.
        val locked = LockoutState(failedAttempts = 5, lockedUntilElapsedMs = 130_000L)
        assertThat(locked.canAttempt(100_000L)).isFalse()
        assertThat(locked.canAttempt(130_000L)).isTrue()
        assertThat(locked.remainingSeconds(100_000L)).isEqualTo(30L)
    }
}
