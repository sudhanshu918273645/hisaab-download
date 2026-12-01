package com.hisaab.app.data.db.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.hisaab.app.domain.model.ReminderStatus

@Entity(tableName = "reminder", indices = [Index("partyId"), Index("dueDate")])
data class ReminderEntity(
    @PrimaryKey val id: String,
    val partyId: String,
    val dueDate: Long, // epoch-day
    val message: String?,
    val status: ReminderStatus,
    val createdAt: Long,
)
