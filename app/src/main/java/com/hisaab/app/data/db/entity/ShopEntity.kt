package com.hisaab.app.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Exactly one row per install — V1 has no multi-shop switcher. */
@Entity(tableName = "shop")
data class ShopEntity(
    @PrimaryKey val id: Int = 1,
    val name: String,
    val ownerName: String,
    val phone: String,
    val createdAt: Long,
)
