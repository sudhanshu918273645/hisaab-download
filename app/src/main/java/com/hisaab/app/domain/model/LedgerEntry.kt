package com.hisaab.app.domain.model

import androidx.compose.runtime.Immutable

/**
 * UI-facing copy of one khata line. The UI never handles Room entities directly.
 *
 * `@Immutable` is truthful here (every field is a `val` of a primitive or `String`) and lets
 * Compose skip list rows whose entry did not change.
 *
 * @param entryDate epoch-day
 */
@Immutable
data class LedgerEntry(
    val id: String,
    val partyId: String,
    val amountPaise: Long,
    val type: EntryType,
    val note: String?,
    val entryDate: Long,
    val photoFile: String?,
    val createdAt: Long,
    val isDeleted: Boolean = false,
)

/** A ledger row plus the balance after that row was applied. */
@Immutable
data class LedgerLine(
    val entry: LedgerEntry,
    val runningBalancePaise: Long,
)

/** Positive => the shop is owed money; negative => the shop owes money. */
enum class BalanceKind { RECEIVE, PAY, SETTLED }

@Immutable
data class PartySummary(
    val partyId: String,
    val name: String,
    val phone: String?,
    val type: PartyType,
    val netPaise: Long,
    val updatedAt: Long = 0L,
    /** When the party was added, so rows can show a real date instead of "x min ago". */
    val createdAt: Long = 0L,
)

@Immutable
data class Totals(
    val lenaPaise: Long,
    val denaPaise: Long,
)
