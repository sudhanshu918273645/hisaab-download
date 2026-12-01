package com.hisaab.app.domain.model

import androidx.compose.runtime.Immutable

/** Immutable value model, so Compose can skip rows built from an unchanged party. */
@Immutable
data class Party(
    val id: String,
    val name: String,
    val phone: String?,
    val type: PartyType,
    val note: String?,
    val isDeleted: Boolean = false,
    val createdAt: Long,
    val updatedAt: Long,
)

@Immutable
data class Shop(
    val id: Int = 1,
    val name: String,
    val ownerName: String,
    val phone: String,
    val createdAt: Long,
)
