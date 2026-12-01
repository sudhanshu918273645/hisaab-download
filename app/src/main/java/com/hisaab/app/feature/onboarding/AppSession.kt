package com.hisaab.app.feature.onboarding

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Process-level session state. Not persisted: a cold start has `relockRequired = false` and
 * `justOnboarded = false`, so the lock policy in [SessionLockState] applies again.
 */
object AppSession {
    private val _relockRequired = MutableStateFlow(false)
    val relockRequired = _relockRequired.asStateFlow()

    private var backgroundedAtMs: Long? = null

    fun onBackground(nowMs: Long = System.currentTimeMillis()) {
        backgroundedAtMs = nowMs
    }

    fun onForeground(nowMs: Long = System.currentTimeMillis()) {
        if (BackgroundLock.shouldRelock(backgroundedAtMs, nowMs)) {
            _relockRequired.value = true
        }
        backgroundedAtMs = null
    }

    fun markUnlocked() {
        _relockRequired.value = false
    }
}
