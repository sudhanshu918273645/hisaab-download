package com.hisaab.app.domain.usecase

import com.hisaab.app.domain.model.BalanceKind
import com.hisaab.app.domain.model.EntryType
import com.hisaab.app.domain.model.LedgerEntry
import com.hisaab.app.domain.model.LedgerLine
import com.hisaab.app.domain.model.Totals

/**
 * The ONLY place that decides how an entry changes a balance.
 *
 * Convention (shop's point of view):
 *   `net = Σ GAVE − Σ GOT`
 *   net > 0 -> "Lena hai" (customer owes us)
 *   net < 0 -> "Dena hai" (we owe them)
 *   net = 0 -> "Hisab barabar"
 *
 * Pure Kotlin — no Android, no coroutines, no database. Every rule is unit-tested.
 */
object BalanceCalculator {

    /** Signed contribution of a single entry. Amounts are always positive in storage. */
    fun contribution(type: EntryType, amountPaise: Long): Long = when (type) {
        EntryType.GAVE -> amountPaise
        EntryType.GOT -> -amountPaise
    }

    /** Apply one entry to a running balance. Used by the ledger and by undo tests. */
    fun apply(currentPaise: Long, type: EntryType, amountPaise: Long): Long =
        currentPaise + contribution(type, amountPaise)

    /**
     * Net of a list. Soft-deleted entries are ignored — they are still in the database for
     * undo, but a deleted line must never affect the khata.
     */
    fun net(entries: Iterable<LedgerEntry>): Long =
        entries.fold(0L) { acc, e ->
            if (e.isDeleted) acc else apply(acc, e.type, e.amountPaise)
        }

    /**
     * Running balances in display order. The caller must pass entries already sorted by
     * `entryDate, createdAt, id` (Room's `observeEntries` does exactly that).
     */
    fun runningBalance(
        entries: List<LedgerEntry>,
        openingPaise: Long = 0L,
    ): List<LedgerLine> {
        var balance = openingPaise
        return entries.map { entry ->
            if (!entry.isDeleted) balance = apply(balance, entry.type, entry.amountPaise)
            LedgerLine(entry = entry, runningBalancePaise = balance)
        }
    }

    fun kind(netPaise: Long): BalanceKind = when {
        netPaise > 0L -> BalanceKind.RECEIVE
        netPaise < 0L -> BalanceKind.PAY
        else -> BalanceKind.SETTLED
    }

    /** Magnitude for display — the sign is carried by [kind] and by the word on screen. */
    fun magnitude(netPaise: Long): Long =
        if (netPaise == Long.MIN_VALUE) Long.MAX_VALUE else kotlin.math.abs(netPaise)

    /** Dashboard totals across all parties, from the same entry list. */
    fun totals(entries: Iterable<LedgerEntry>): Totals {
        var lena = 0L
        var dena = 0L
        entries.forEach { e ->
            if (e.isDeleted) return@forEach
            if (e.contribution() > 0L) lena += e.amountPaise else dena += e.amountPaise
        }
        return Totals(lenaPaise = lena, denaPaise = dena)
    }

    private fun LedgerEntry.contribution(): Long = contribution(type, amountPaise)
}
