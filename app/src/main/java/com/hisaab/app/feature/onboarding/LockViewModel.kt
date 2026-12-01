package com.hisaab.app.feature.onboarding

import android.content.Context
import android.os.SystemClock
import androidx.lifecycle.ViewModel
import com.hisaab.app.core.security.BiometricAvailability
import com.hisaab.app.core.security.PinHasher
import com.hisaab.app.data.repository.SettingRepository
import com.hisaab.app.data.repository.SettingsKeys
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class LockViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settings: SettingRepository,
) : ViewModel() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val _config = MutableStateFlow<LockConfig?>(null)
    val config = _config.asStateFlow()

    private val _lockout = MutableStateFlow(LockoutState())
    val lockout = _lockout.asStateFlow()

    init {
        scope.launch {
            val rawSalt = settings.get(SettingsKeys.PIN_SALT)
            val rawHash = settings.get(SettingsKeys.PIN_HASH)
            val optIn = settings.get(SettingsKeys.BIOMETRIC_OPT_IN) == "true"
            _config.value = LockConfig(
                salt = PinHasher.decode(rawSalt),
                hash = rawHash,
                biometricOptIn = optIn,
                biometricAvailable = BiometricAvailability.isAvailable(context),
            )
            _lockout.value = LockoutStore.decode(
                attemptsRaw = settings.get(SettingsKeys.LOCKOUT_ATTEMPTS),
                endRaw = settings.get(SettingsKeys.LOCKOUT_END_ELAPSED),
                nowElapsedMs = SystemClock.elapsedRealtime(),
            )
            persist(_lockout.value)
        }
    }

    private suspend fun persist(state: LockoutState) {
        val (attempts, end) = LockoutStore.encode(state)
        settings.put(SettingsKeys.LOCKOUT_ATTEMPTS, attempts)
        settings.put(SettingsKeys.LOCKOUT_END_ELAPSED, end)
    }

    fun verify(pin: String, onResult: (Boolean) -> Unit) {
        val config = _config.value ?: run {
            onResult(false)
            return
        }
        val salt = config.salt
        val hash = config.hash
        if (salt == null || hash == null) {
            onResult(false)
            return
        }
        val now = SystemClock.elapsedRealtime()
        if (!_lockout.value.canAttempt(now)) {
            // Inside lockout even a correct PIN is refused, and the timer is not extended.
            onResult(false)
            return
        }
        scope.launch {
            val correct = withContext(Dispatchers.Default) { PinHasher.verify(pin, salt, hash) }
            val nowElapsed = SystemClock.elapsedRealtime()
            val allowed = LockoutPolicy.allowAttempt(correct, _lockout.value, nowElapsed)
            val next = if (correct) _lockout.value.recordSuccess()
            else _lockout.value.recordFailure(nowElapsed)
            _lockout.value = next
            persist(next)
            onResult(allowed)
        }
    }

    override fun onCleared() {
        scope.cancel()
        super.onCleared()
    }
}
