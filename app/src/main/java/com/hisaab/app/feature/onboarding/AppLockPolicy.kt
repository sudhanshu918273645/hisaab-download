package com.hisaab.app.feature.onboarding

/**
 * Five wrong PINs trigger a 30-second lockout. During it, even the correct PIN is refused —
 * otherwise brute force would still be possible by trying the right PIN repeatedly.
 */
object LockoutPolicy {
    const val MAX_ATTEMPTS = 5
    const val LOCKOUT_MS = 30_000L

    fun allowAttempt(correctPin: Boolean, lockout: LockoutState, nowMs: Long): Boolean =
        lockout.canAttempt(nowMs) && correctPin
}

/**
 * [lockedUntilElapsedMs] is `SystemClock.elapsedRealtime()`, never wall clock, so changing the
 * phone's date or timezone cannot bypass the lockout.
 */
data class LockoutState(
    val failedAttempts: Int = 0,
    val lockedUntilElapsedMs: Long? = null,
) {
    fun canAttempt(nowElapsedMs: Long): Boolean =
        lockedUntilElapsedMs?.let { nowElapsedMs >= it } ?: true

    fun recordFailure(nowElapsedMs: Long): LockoutState {
        val count = failedAttempts + 1
        return if (count >= LockoutPolicy.MAX_ATTEMPTS) {
            copy(failedAttempts = count, lockedUntilElapsedMs = nowElapsedMs + LockoutPolicy.LOCKOUT_MS)
        } else {
            copy(failedAttempts = count)
        }
    }

    fun recordSuccess(): LockoutState = LockoutState()

    fun remainingSeconds(nowElapsedMs: Long): Long =
        lockedUntilElapsedMs?.let { ((it - nowElapsedMs) / 1_000L).coerceAtLeast(0L) } ?: 0L
}

/** Maps the lockout to the two encrypted `app_settings` rows and back. */
object LockoutStore {
    fun encode(state: LockoutState): Pair<String, String> =
        state.failedAttempts.toString() to (state.lockedUntilElapsedMs?.toString() ?: "")

    fun decode(attemptsRaw: String?, endRaw: String?, nowElapsedMs: Long): LockoutState {
        val attempts = attemptsRaw?.toIntOrNull()?.coerceIn(0, LockoutPolicy.MAX_ATTEMPTS) ?: 0
        val end = endRaw?.toLongOrNull()
        return when {
            // Partial failures are kept even if the end timestamp is missing/corrupt.
            end == null -> LockoutState(failedAttempts = attempts)
            // An expired lockout has served its purpose — start clean.
            end <= nowElapsedMs -> LockoutState()
            else -> LockoutState(failedAttempts = attempts, lockedUntilElapsedMs = end)
        }
    }
}

/** Coming back after 30+ seconds in the background requires unlocking again. */
object BackgroundLock {
    const val RELOCK_AFTER_MS = 30_000L

    fun shouldRelock(backgroundedAtMs: Long?, nowMs: Long): Boolean =
        backgroundedAtMs != null &&
            nowMs >= backgroundedAtMs &&
            nowMs - backgroundedAtMs >= RELOCK_AFTER_MS
}

/**
 * The "just onboarded" bypass lives only in composition memory. A cold launch reconstructs
 * this with [justOnboardedThisSession] = false, so the lock always comes back.
 */
data class SessionLockState(
    val onboardingDone: Boolean,
    val justOnboardedThisSession: Boolean,
) {
    val shouldLock: Boolean get() = onboardingDone && !justOnboardedThisSession

    companion object {
        fun afterOnboarding() = SessionLockState(onboardingDone = true, justOnboardedThisSession = true)
        fun afterProcessRestart() = SessionLockState(onboardingDone = true, justOnboardedThisSession = false)
        fun duringOnboarding() = SessionLockState(onboardingDone = false, justOnboardedThisSession = false)
    }
}
