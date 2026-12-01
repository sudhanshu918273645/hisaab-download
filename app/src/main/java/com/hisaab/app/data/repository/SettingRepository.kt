package com.hisaab.app.data.repository

import com.hisaab.app.data.db.dao.SettingDao
import com.hisaab.app.data.db.entity.SettingEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/** Setting keys live here so feature code never guesses a string literal. */
object SettingsKeys {
    const val LANGUAGE = "language"
    const val THEME = "theme"
    const val PIN_HASH = "pin_hash"
    const val PIN_SALT = "pin_salt"
    const val LOCK_ENABLED = "lock_enabled"
    const val LAST_BACKUP_DAY = "last_backup_day"
    const val ONBOARDING_DONE = "onboarding_done"
    const val INTRO_SEEN = "intro_seen"
    const val ONBOARDING_STEP = "onboarding_step"
    const val ONBOARDING_STARTED = "onboarding_started"
    const val BIOMETRIC_OPT_IN = "biometric_opt_in"
    const val LOCKOUT_ATTEMPTS = "lockout_attempts"
    const val LOCKOUT_END_ELAPSED = "lockout_end_elapsed"
}

interface SettingRepository {
    fun observe(key: String): Flow<String?>
    suspend fun get(key: String): String?
    suspend fun put(key: String, value: String)
    suspend fun delete(key: String)
}

@Singleton
class SettingRepositoryImpl @Inject constructor(
    private val settingDao: SettingDao,
) : SettingRepository {

    override fun observe(key: String): Flow<String?> = settingDao.observe(key)

    override suspend fun get(key: String): String? = settingDao.get(key)

    override suspend fun put(key: String, value: String) {
        settingDao.put(SettingEntity(key = key, value = value))
    }

    override suspend fun delete(key: String) = settingDao.delete(key)
}
