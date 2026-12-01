package com.hisaab.app.core.security

import android.content.Context
import androidx.biometric.BiometricManager

/** Fingerprint/face availability. Weak biometrics are enough for a shopkeeper's app lock. */
object BiometricAvailability {
    fun isAvailable(context: Context): Boolean =
        BiometricManager.from(context)
            .canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK) ==
            BiometricManager.BIOMETRIC_SUCCESS
}
