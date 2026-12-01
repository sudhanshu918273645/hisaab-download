package com.hisaab.app.data.backup

import com.hisaab.app.data.db.entity.EntryEntity
import com.hisaab.app.data.db.entity.PartyEntity
import com.hisaab.app.data.db.entity.ReminderTemplateEntity
import com.hisaab.app.data.db.entity.SettingEntity
import com.hisaab.app.data.db.entity.ShopEntity
import com.hisaab.app.domain.model.EntryType
import com.hisaab.app.domain.model.PartyType
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder

/*
 * The entity classes belong to the database owner and carry Room annotations, not
 * kotlinx-serialization ones. These DTOs are the JSON wire shape: every property name is
 * the REAL entity field name, so a backup stays self-describing and no Room file is edited.
 * Defaults keep an older (v1) file readable instead of silently misreading it.
 */
@Serializable
private data class ShopDto(
    val id: Int = 1,
    val name: String = "",
    val ownerName: String = "",
    val phone: String = "",
    val createdAt: Long = 0L,
)

@Serializable
private data class PartyDto(
    val id: String = "",
    val name: String = "",
    val phone: String? = null,
    val type: String = "CUSTOMER",
    val note: String? = null,
    val isDeleted: Boolean = false,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L,
    val syncState: Int = 0,
)

@Serializable
private data class EntryDto(
    val id: String = "",
    val partyId: String = "",
    val amountPaise: Long = 0L,
    val type: String = "GAVE",
    val note: String? = null,
    val entryDate: Long = 0L,
    val photoFile: String? = null,
    val isDeleted: Boolean = false,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L,
    val syncState: Int = 0,
)

@Serializable
private data class ReminderTemplateDto(
    val id: String = "",
    val lang: String = "",
    val body: String = "",
)

@Serializable
private data class SettingDto(
    val key: String = "",
    val value: String = "",
)

/** Same fallback rule as `Converters`: an unknown enum never crashes a restore. */
private fun partyType(name: String): PartyType =
    runCatching { PartyType.valueOf(name) }.getOrDefault(PartyType.CUSTOMER)

private fun entryType(name: String): EntryType =
    runCatching { EntryType.valueOf(name) }.getOrDefault(EntryType.GAVE)

private fun ShopEntity.toDto() = ShopDto(id, name, ownerName, phone, createdAt)
private fun PartyEntity.toDto() = PartyDto(
    id = id,
    name = name,
    phone = phone,
    type = type.name,
    note = note,
    isDeleted = isDeleted,
    createdAt = createdAt,
    updatedAt = updatedAt,
    syncState = syncState,
)

private fun EntryEntity.toDto() = EntryDto(
    id = id,
    partyId = partyId,
    amountPaise = amountPaise,
    type = type.name,
    note = note,
    entryDate = entryDate,
    photoFile = photoFile,
    isDeleted = isDeleted,
    createdAt = createdAt,
    updatedAt = updatedAt,
    syncState = syncState,
)

private fun ReminderTemplateEntity.toDto() = ReminderTemplateDto(id, lang, body)
private fun SettingEntity.toDto() = SettingDto(key, value)

private fun ShopDto.toEntity() = ShopEntity(
    id = id,
    name = name,
    ownerName = ownerName,
    phone = phone,
    createdAt = createdAt,
)

private fun PartyDto.toEntity() = PartyEntity(
    id = id,
    name = name,
    phone = phone,
    type = partyType(type),
    note = note,
    isDeleted = isDeleted,
    createdAt = createdAt,
    updatedAt = updatedAt,
    syncState = syncState,
)

private fun EntryDto.toEntity() = EntryEntity(
    id = id,
    partyId = partyId,
    amountPaise = amountPaise,
    type = entryType(type),
    note = note,
    entryDate = entryDate,
    photoFile = photoFile,
    isDeleted = isDeleted,
    createdAt = createdAt,
    updatedAt = updatedAt,
    syncState = syncState,
)

private fun ReminderTemplateDto.toEntity() = ReminderTemplateEntity(id = id, lang = lang, body = body)
private fun SettingDto.toEntity() = SettingEntity(key = key, value = value)

/** Delegating serializers keep the payload typed as real entities (MASTER §4.3). */
object ShopEntitySerializer : KSerializer<ShopEntity> {
    private val delegate = ShopDto.serializer()
    override val descriptor: SerialDescriptor get() = delegate.descriptor
    override fun serialize(encoder: Encoder, value: ShopEntity) = delegate.serialize(encoder, value.toDto())
    override fun deserialize(decoder: Decoder): ShopEntity = delegate.deserialize(decoder).toEntity()
}

object PartyEntitySerializer : KSerializer<PartyEntity> {
    private val delegate = PartyDto.serializer()
    override val descriptor: SerialDescriptor get() = delegate.descriptor
    override fun serialize(encoder: Encoder, value: PartyEntity) = delegate.serialize(encoder, value.toDto())
    override fun deserialize(decoder: Decoder): PartyEntity = delegate.deserialize(decoder).toEntity()
}

object EntryEntitySerializer : KSerializer<EntryEntity> {
    private val delegate = EntryDto.serializer()
    override val descriptor: SerialDescriptor get() = delegate.descriptor
    override fun serialize(encoder: Encoder, value: EntryEntity) = delegate.serialize(encoder, value.toDto())
    override fun deserialize(decoder: Decoder): EntryEntity = delegate.deserialize(decoder).toEntity()
}

object ReminderTemplateEntitySerializer : KSerializer<ReminderTemplateEntity> {
    private val delegate = ReminderTemplateDto.serializer()
    override val descriptor: SerialDescriptor get() = delegate.descriptor
    override fun serialize(encoder: Encoder, value: ReminderTemplateEntity) =
        delegate.serialize(encoder, value.toDto())

    override fun deserialize(decoder: Decoder): ReminderTemplateEntity = delegate.deserialize(decoder).toEntity()
}

object SettingEntitySerializer : KSerializer<SettingEntity> {
    private val delegate = SettingDto.serializer()
    override val descriptor: SerialDescriptor get() = delegate.descriptor
    override fun serialize(encoder: Encoder, value: SettingEntity) = delegate.serialize(encoder, value.toDto())
    override fun deserialize(decoder: Decoder): SettingEntity = delegate.deserialize(decoder).toEntity()
}

/** One list wrapper per entity so `@Serializable(with = …)` can sit on the payload fields. */
open class EntityListSerializer<T>(
    elementSerializer: KSerializer<T>,
) : KSerializer<List<T>> {
    private val delegate = ListSerializer(elementSerializer)
    override val descriptor: SerialDescriptor get() = delegate.descriptor
    override fun serialize(encoder: Encoder, value: List<T>) = delegate.serialize(encoder, value)
    override fun deserialize(decoder: Decoder): List<T> = delegate.deserialize(decoder)
}

object PartyListSerializer : EntityListSerializer<PartyEntity>(PartyEntitySerializer)
object EntryListSerializer : EntityListSerializer<EntryEntity>(EntryEntitySerializer)
object ReminderTemplateListSerializer :
    EntityListSerializer<ReminderTemplateEntity>(ReminderTemplateEntitySerializer)

object SettingListSerializer : EntityListSerializer<SettingEntity>(SettingEntitySerializer)
