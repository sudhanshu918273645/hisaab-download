package com.hisaab.app.feature.profile

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.hisaab.app.core.security.PinHasher
import com.hisaab.app.core.util.LanguagePreference
import com.hisaab.app.data.db.dao.SettingDao
import com.hisaab.app.data.repository.SettingsKeys
import com.hisaab.app.data.repository.ShopRepository
import com.hisaab.app.domain.model.Shop
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val shop: Shop? = null,
    val language: String = "en",
    val theme: String = "system",
)

/**
 * Every Profile row is now live:
 * - language re-writes the authoritative setting and the bootstrap mirror,
 * - theme is stored (the root theme follows it on next launch),
 * - change PIN writes a fresh salted hash,
 * - About opens a real dialog owned by the screen.
 */
@HiltViewModel
class ProfileViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val shopRepository: ShopRepository,
    private val settings: SettingDao,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            shopRepository.observe().collect { shop ->
                _uiState.value = _uiState.value.copy(shop = shop)
            }
        }
        viewModelScope.launch {
            val lang = settings.get(SettingsKeys.LANGUAGE)
            val theme = settings.get(SettingsKeys.THEME)
            _uiState.value = _uiState.value.copy(
                language = if (lang == "hi") "hi" else "en",
                theme = theme ?: "system",
            )
        }
    }

    fun setLanguage(lang: String) {
        val normalized = if (lang == "hi") "hi" else "en"
        viewModelScope.launch {
            settings.put(com.hisaab.app.data.db.entity.SettingEntity(SettingsKeys.LANGUAGE, normalized))
            LanguagePreference.set(context, normalized)
            _uiState.value = _uiState.value.copy(language = normalized)
        }
    }

    fun setTheme(theme: String) {
        val normalized = when (theme) {
            "light", "dark" -> theme
            else -> "system"
        }
        viewModelScope.launch {
            settings.put(com.hisaab.app.data.db.entity.SettingEntity(SettingsKeys.THEME, normalized))
            _uiState.value = _uiState.value.copy(theme = normalized)
        }
    }

    /** Change PIN only after the current PIN verifies; never silently overwrites. */
    suspend fun changePin(current: String, next: String): Boolean {
        if (!PinHasher.isValid(next)) return false
        val hash = settings.get(SettingsKeys.PIN_HASH)
        val salt = settings.get(SettingsKeys.PIN_SALT)?.let { PinHasher.decode(it) }
        if (hash == null || salt == null) return false
        if (!withContext(Dispatchers.Default) { PinHasher.verify(current, salt, hash) }) return false
        val freshSalt = PinHasher.newSalt()
        settings.put(
            com.hisaab.app.data.db.entity.SettingEntity(SettingsKeys.PIN_SALT, PinHasher.encode(freshSalt)),
        )
        settings.put(
            com.hisaab.app.data.db.entity.SettingEntity(SettingsKeys.PIN_HASH, PinHasher.hash(next, freshSalt)),
        )
        return true
    }

    fun saveShop(name: String, owner: String, phone: String) {
        val current = _uiState.value.shop
        viewModelScope.launch {
            shopRepository.save(
                Shop(
                    id = current?.id ?: 1,
                    name = name.trim().ifBlank { current?.name ?: "Hisaab" },
                    ownerName = owner.trim().ifBlank { current?.ownerName.orEmpty() },
                    phone = phone.trim(),
                    createdAt = current?.createdAt ?: System.currentTimeMillis(),
                ),
            )
        }
    }
}
