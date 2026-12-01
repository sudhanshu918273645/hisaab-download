package com.hisaab.app.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Editable WhatsApp/SMS message templates, one per language. `{name} {amount} {shop}`. */
@Entity(tableName = "reminder_template")
data class ReminderTemplateEntity(
    @PrimaryKey val id: String,
    val lang: String, // "hi" | "en"
    val body: String,
)
