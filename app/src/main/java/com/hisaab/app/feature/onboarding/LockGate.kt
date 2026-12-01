package com.hisaab.app.feature.onboarding

/** Everything the lock screen needs to decide what to show. Read from `app_settings`. */
data class LockConfig(
    val salt: ByteArray?,
    val hash: String?,
    val biometricOptIn: Boolean,
    val biometricAvailable: Boolean,
)

/**
 * Pure lock policy. Biometric is convenience; PIN is always the fallback, so a user with a
 * broken sensor is never locked out of his own khata.
 */
object LockGate {
    const val pinFallbackAlwaysAvailable: Boolean = true

    fun canVerify(config: LockConfig): Boolean = config.salt != null && config.hash != null

    fun shouldAutoPrompt(config: LockConfig): Boolean =
        canVerify(config) && config.biometricOptIn && config.biometricAvailable
}
