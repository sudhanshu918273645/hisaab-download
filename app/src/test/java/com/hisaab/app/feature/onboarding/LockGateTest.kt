package com.hisaab.app.feature.onboarding

import com.google.common.truth.Truth.assertThat
import org.junit.Test

/** The lock must never leave the user stranded: biometric is optional, PIN is not. */
class LockGateTest {

    @Test
    fun `auto prompt needs opt in and a working device`() {
        assertThat(
            LockGate.shouldAutoPrompt(
                LockConfig(salt = byteArrayOf(1), hash = "hash", biometricOptIn = true, biometricAvailable = true),
            ),
        ).isTrue()

        assertThat(
            LockGate.shouldAutoPrompt(
                LockConfig(salt = byteArrayOf(1), hash = "hash", biometricOptIn = true, biometricAvailable = false),
            ),
        ).isFalse()
        assertThat(
            LockGate.shouldAutoPrompt(
                LockConfig(salt = byteArrayOf(1), hash = "hash", biometricOptIn = false, biometricAvailable = true),
            ),
        ).isFalse()
    }

    @Test
    fun `missing pin data never triggers biometric`() {
        assertThat(
            LockGate.shouldAutoPrompt(
                LockConfig(salt = null, hash = null, biometricOptIn = true, biometricAvailable = true),
            ),
        ).isFalse()
    }

    @Test
    fun `pin fallback is always available`() {
        assertThat(LockGate.pinFallbackAlwaysAvailable).isTrue()
    }

    @Test
    fun `pin verification needs both salt and hash`() {
        assertThat(
            LockGate.canVerify(
                LockConfig(salt = byteArrayOf(1), hash = "hash", biometricOptIn = false, biometricAvailable = false),
            ),
        ).isTrue()
        assertThat(
            LockGate.canVerify(
                LockConfig(salt = null, hash = "hash", biometricOptIn = false, biometricAvailable = false),
            ),
        ).isFalse()
        assertThat(
            LockGate.canVerify(
                LockConfig(salt = byteArrayOf(1), hash = null, biometricOptIn = false, biometricAvailable = false),
            ),
        ).isFalse()
    }
}
