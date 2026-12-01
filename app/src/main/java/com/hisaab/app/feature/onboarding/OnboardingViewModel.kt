package com.hisaab.app.feature.onboarding

import android.content.Context
import androidx.lifecycle.ViewModel
import com.hisaab.app.core.security.PinHasher
import com.hisaab.app.core.util.LanguagePreference
import com.hisaab.app.data.repository.SettingRepository
import com.hisaab.app.data.repository.SettingsKeys
import com.hisaab.app.data.repository.ShopRepository
import com.hisaab.app.domain.model.Shop
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Persists each onboarding step the moment it completes, so a kill resumes correctly. */
@HiltViewModel
class OnboardingViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settings: SettingRepository,
    private val shops: ShopRepository,
) : ViewModel() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    fun saveLanguage(language: String) {
        require(language == "hi" || language == "en")
        LanguagePreference.set(context, language)
        scope.launch { settings.put(SettingsKeys.LANGUAGE, language) }
    }

    fun saveShop(name: String, owner: String, phone: String) {
        scope.launch {
            shops.save(
                Shop(
                    name = name.trim(),
                    ownerName = owner.trim(),
                    phone = phone.trim(),
                    createdAt = System.currentTimeMillis(),
                ),
            )
        }
    }

    /** PIN is never stored — only its salt and PBKDF2 hash. */
    fun savePin(pin: String, biometricOptIn: Boolean) {
        require(PinHasher.isValid(pin)) { "PIN must be 4 or 6 digits" }
        val salt = PinHasher.newSalt()
        scope.launch {
            settings.put(SettingsKeys.PIN_SALT, PinHasher.encode(salt))
            settings.put(SettingsKeys.PIN_HASH, PinHasher.hash(pin, salt))
            settings.put(SettingsKeys.LOCK_ENABLED, "true")
            settings.put(SettingsKeys.BIOMETRIC_OPT_IN, biometricOptIn.toString())
        }
    }

    override fun onCleared() {
        scope.cancel()
        super.onCleared()
    }
}
