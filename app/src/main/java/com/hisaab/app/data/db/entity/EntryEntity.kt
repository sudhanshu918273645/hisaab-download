package com.hisaab.app.data.db.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.hisaab.app.domain.model.EntryType

/**
 * One khata line.
 *
 * [amountPaise] is always positive — direction lives in [type]. money is a `Long` in paise,
 * never a floating point number. [entryDate] is an epoch **day**, so every entry made on the
 * same day groups together regardless of timezone. [photoFile] is a filename relative to the
 * app-private files dir, never a content URI (URIs break after restore).
 *
 * @see com.hisaab.app.domain.usecase.BalanceCalculator for the sign convention.
 */
@Entity(
    tableName = "entry",
    indices = [Index("partyId", "entryDate"), Index("isDeleted")],
)
data class EntryEntity(
    @PrimaryKey val id: String,
    val partyId: String,
    val amountPaise: Long,
    val type: EntryType,
    val note: String?,
    val entryDate: Long,
    val photoFile: String?,
    val isDeleted: Boolean = false,
    val createdAt: Long,
    val updatedAt: Long,
    val syncState: Int = 0,
) {
    init {
        require(amountPaise > 0L) { "amountPaise must be positive; direction is in type" }
    }
}
