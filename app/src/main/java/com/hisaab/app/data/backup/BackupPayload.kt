package com.hisaab.app.data.backup

import com.hisaab.app.data.db.entity.EntryEntity
import com.hisaab.app.data.db.entity.PartyEntity
import com.hisaab.app.data.db.entity.ReminderTemplateEntity
import com.hisaab.app.data.db.entity.SettingEntity
import com.hisaab.app.data.db.entity.ShopEntity
import kotlinx.serialization.Serializable

/**
 * The plaintext body of a backup file (MASTER §4.3): the existing Room entities exactly
 * as they are — every field taken from `data/db/entity/`, nothing invented, nothing
 * dropped. Serialised to JSON, then encrypted whole by [BackupCrypto].
 *
 * Room entities are deliberately left untouched (they belong to the database owner), so
 * their JSON form is supplied by the custom serializers in `BackupSerializers.kt`. Those
 * serializers mirror every real entity field by name — including [isDeleted] rows — and
 * the payload itself keeps the entity types below, so callers never deal with DTOs.
 */
@Serializable
data class BackupPayload(
    val schemaVersion: Int = BACKUP_SCHEMA_VERSION,
    val exportedAtEpochMillis: Long,
    @Serializable(with = ShopEntitySerializer::class)
    val shop: ShopEntity,
    @Serializable(with = PartyListSerializer::class)
    val parties: List<PartyEntity>,
    @Serializable(with = EntryListSerializer::class)
    val entries: List<EntryEntity>,
    @Serializable(with = ReminderTemplateListSerializer::class)
    val reminderTemplates: List<ReminderTemplateEntity>,
    @Serializable(with = SettingListSerializer::class)
    val settings: List<SettingEntity>,
)

/**
 * Independent counter for the JSON shape (MASTER §4.3): bump it whenever [BackupPayload]
 * changes shape. MASTER fixes it at 2. It is deliberately its own counter — it tracks the
 * payload's JSON shape, not Room's table version (which is 1 in this tree today).
 */
const val BACKUP_SCHEMA_VERSION: Int = 2
