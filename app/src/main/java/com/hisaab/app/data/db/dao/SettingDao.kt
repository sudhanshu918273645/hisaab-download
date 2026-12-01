package com.hisaab.app.data.db.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.hisaab.app.data.db.entity.ReminderTemplateEntity
import com.hisaab.app.data.db.entity.SettingEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SettingDao {

    @Query("SELECT value FROM app_settings WHERE key = :key")
    fun observe(key: String): Flow<String?>

    @Query("SELECT value FROM app_settings WHERE key = :key")
    suspend fun get(key: String): String?

    @Upsert
    suspend fun put(setting: SettingEntity)

    @Query("DELETE FROM app_settings WHERE key = :key")
    suspend fun delete(key: String)

    @Query("SELECT * FROM reminder_template WHERE lang = :lang LIMIT 1")
    suspend fun reminderTemplate(lang: String): ReminderTemplateEntity?

    @Upsert
    suspend fun putReminderTemplate(template: ReminderTemplateEntity)
}
