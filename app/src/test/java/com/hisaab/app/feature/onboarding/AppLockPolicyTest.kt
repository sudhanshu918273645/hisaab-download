package com.hisaab.app.feature.onboarding

import com.google.common.truth.Truth.assertThat
import org.junit.Test

/** Lockout, background re-lock and session-only bypass — all pure, all device-independent. */
class AppLockPolicyTest {

    // region lockout

    @Test
    fun `four wrong pins still allow another attempt`() {
        var state = LockoutState()
        repeat(4) { state = state.recordFailure(1_000L) }
        assertThat(state.failedAttempts).isEqualTo(4)
        assertThat(state.canAttempt(1_000L)).isTrue()
    }

    @Test
    fun `fifth wrong pin starts a thirty second lockout`() {
        var state = LockoutState()
        repeat(5) { state = state.recordFailure(10_000L) }
        assertThat(state.canAttempt(10_000L)).isFalse()
        assertThat(state.lockedUntilElapsedMs).isEqualTo(40_000L)
        assertThat(state.remainingSeconds(10_000L)).isEqualTo(30L)
    }

    @Test
    fun `a correct pin is rejected while locked out`() {
        val locked = LockoutState(failedAttempts = 5, lockedUntilElapsedMs = 40_000L)
        assertThat(
            LockoutPolicy.allowAttempt(correctPin = true, lockout = locked, nowMs = 10_000L),
        ).isFalse()
        assertThat(
            LockoutPolicy.allowAttempt(correctPin = true, lockout = LockoutState(), nowMs = 10_000L),
        ).isTrue()
        assertThat(
            LockoutPolicy.allowAttempt(correctPin = false, lockout = LockoutState(), nowMs = 10_000L),
        ).isFalse()
    }

    @Test
    fun `lockout expires after thirty seconds`() {
        val locked = LockoutState(failedAttempts = 5, lockedUntilElapsedMs = 40_000L)
        assertThat(locked.canAttempt(39_999L)).isFalse()
        assertThat(locked.canAttempt(40_000L)).isTrue()
        assertThat(locked.remainingSeconds(45_000L)).isEqualTo(0L)
    }

    @Test
    fun `a successful pin clears the failure count`() {
        val locked = LockoutState(failedAttempts = 5, lockedUntilElapsedMs = 40_000L)
        val reset = locked.recordSuccess()
        assertThat(reset.failedAttempts).isEqualTo(0)
        assertThat(reset.lockedUntilElapsedMs).isNull()
        assertThat(reset.canAttempt(10_000L)).isTrue()
    }

    // endregion

    // region background rule

    @Test
    fun `short background pause does not relock`() {
        assertThat(BackgroundLock.shouldRelock(null, nowMs = 60_000L)).isFalse()
        assertThat(BackgroundLock.shouldRelock(30_001L, nowMs = 60_000L)).isFalse()
    }

    @Test
    fun `thirty seconds in the background requires the lock again`() {
        assertThat(BackgroundLock.shouldRelock(30_000L, nowMs = 60_000L)).isTrue()
        assertThat(BackgroundLock.shouldRelock(1_000L, nowMs = 90_000L)).isTrue()
    }

    @Test
    fun `a backwards clock change never relocks`() {
        assertThat(BackgroundLock.shouldRelock(90_000L, nowMs = 60_000L)).isFalse()
    }

    // endregion

    // region justOnboarded is session only

    @Test
    fun `fresh onboarding skips the lock only in that process`() {
        assertThat(SessionLockState.afterOnboarding().shouldLock).isFalse()
        assertThat(SessionLockState.afterProcessRestart().shouldLock).isTrue()
        assertThat(SessionLockState.duringOnboarding().shouldLock).isFalse()
    }

    @Test
    fun `the bypass is never read from persisted settings`() {
        // afterProcessRestart models a cold launch: settings say DONE, in-memory flag is gone.
        val coldLaunch = SessionLockState(onboardingDone = true, justOnboardedThisSession = false)
        assertThat(coldLaunch.shouldLock).isTrue()
    }

    // endregion
}
