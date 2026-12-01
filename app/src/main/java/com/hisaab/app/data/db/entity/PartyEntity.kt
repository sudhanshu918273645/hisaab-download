package com.hisaab.app.data.db.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.hisaab.app.domain.model.PartyType

/**
 * A customer or a supplier. Both live in one table; [type] is the only difference.
 *
 * Deletion is soft so "Undo" is instant and no entry ever loses its parent. Rows with
 * [isDeleted] = true are hidden from every query but kept for backup and undo.
 */
@Entity(
    tableName = "party",
    indices = [Index("type"), Index("name"), Index("phone")],
)
data class PartyEntity(
    @PrimaryKey val id: String,
    val name: String,
    val phone: String?,
    val type: PartyType,
    val note: String?,
    val isDeleted: Boolean = false,
    val createdAt: Long,
    val updatedAt: Long,
    val syncState: Int = 0, // 0 = local only; reserved for a future server
)
