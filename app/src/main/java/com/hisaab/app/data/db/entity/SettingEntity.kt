package com.hisaab.app.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Small key/value bag: language, theme, PIN hash, last backup time, locked state. */
@Entity(tableName = "app_settings")
data class SettingEntity(
    @PrimaryKey val key: String,
    val value: String,
)
