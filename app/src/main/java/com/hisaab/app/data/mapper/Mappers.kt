package com.hisaab.app.data.mapper

import com.hisaab.app.data.db.entity.EntryEntity
import com.hisaab.app.data.db.entity.PartyEntity
import com.hisaab.app.data.db.entity.ShopEntity
import com.hisaab.app.domain.model.LedgerEntry
import com.hisaab.app.domain.model.Party
import com.hisaab.app.domain.model.Shop

fun EntryEntity.toDomain(): LedgerEntry = LedgerEntry(
    id = id,
    partyId = partyId,
    amountPaise = amountPaise,
    type = type,
    note = note,
    entryDate = entryDate,
    photoFile = photoFile,
    createdAt = createdAt,
    isDeleted = isDeleted,
)

fun LedgerEntry.toEntity(updatedAt: Long): EntryEntity = EntryEntity(
    id = id,
    partyId = partyId,
    amountPaise = amountPaise,
    type = type,
    note = note,
    entryDate = entryDate,
    photoFile = photoFile,
    isDeleted = isDeleted,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

fun PartyEntity.toDomain(): Party = Party(
    id = id,
    name = name,
    phone = phone,
    type = type,
    note = note,
    isDeleted = isDeleted,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

fun Party.toEntity(updatedAt: Long): PartyEntity = PartyEntity(
    id = id,
    name = name,
    phone = phone,
    type = type,
    note = note,
    isDeleted = isDeleted,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

fun ShopEntity.toDomain(): Shop = Shop(
    id = id,
    name = name,
    ownerName = ownerName,
    phone = phone,
    createdAt = createdAt,
)

fun Shop.toEntity(): ShopEntity = ShopEntity(
    id = id,
    name = name,
    ownerName = ownerName,
    phone = phone,
    createdAt = createdAt,
)
