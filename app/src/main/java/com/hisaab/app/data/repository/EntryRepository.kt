package com.hisaab.app.data.repository

import com.hisaab.app.data.db.dao.BalanceRow
import com.hisaab.app.data.db.dao.EntryDao
import com.hisaab.app.data.db.dao.TotalsRow
import com.hisaab.app.data.mapper.toDomain
import com.hisaab.app.data.mapper.toEntity
import com.hisaab.app.domain.model.LedgerEntry
import com.hisaab.app.domain.model.Totals
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

interface EntryRepository {
    fun observeEntries(partyId: String): Flow<List<LedgerEntry>>
    fun observeEntriesBetween(partyId: String, fromDay: Long, toDay: Long): Flow<List<LedgerEntry>>
    fun observeBalance(partyId: String): Flow<Long>
    fun observeAllBalances(): Flow<List<BalanceRow>>
    fun observeTotals(): Flow<Totals>
    suspend fun get(id: String): LedgerEntry?
    suspend fun save(entry: LedgerEntry)
    suspend fun softDelete(id: String)
    suspend fun restore(id: String)
}

@Singleton
class EntryRepositoryImpl @Inject constructor(
    private val entryDao: EntryDao,
) : EntryRepository {

    override fun observeEntries(partyId: String): Flow<List<LedgerEntry>> =
        entryDao.observeEntries(partyId).map { list -> list.map { it.toDomain() } }

    override fun observeEntriesBetween(
        partyId: String,
        fromDay: Long,
        toDay: Long,
    ): Flow<List<LedgerEntry>> =
        entryDao.observeEntriesBetween(partyId, fromDay, toDay)
            .map { list -> list.map { it.toDomain() } }

    override fun observeBalance(partyId: String): Flow<Long> = entryDao.observeBalance(partyId)

    override fun observeAllBalances(): Flow<List<BalanceRow>> = entryDao.observeAllBalances()

    // Totals must come from each party's net (Σ GAVE − Σ GOT), never from two independent
    // GAVE/GOT sums: a ₹5,000 payment against a ₹10,000 udhaar leaves ₹5,000 to receive,
    // not ₹10,000 to receive and ₹5,000 to pay.
    override fun observeTotals(): Flow<Totals> = observeAllBalances().map { totalsFromBalances(it) }

    override suspend fun get(id: String): LedgerEntry? = entryDao.get(id)?.toDomain()

    override suspend fun save(entry: LedgerEntry) {
        entryDao.upsert(entry.toEntity(updatedAt = System.currentTimeMillis()))
    }

    override suspend fun softDelete(id: String) {
        entryDao.softDelete(id, System.currentTimeMillis())
    }

    override suspend fun restore(id: String) {
        entryDao.restore(id, System.currentTimeMillis())
    }
}

/** Fold per-party signed balances into the two hero numbers. */
internal fun totalsFromBalances(balances: List<BalanceRow>): Totals {
    var lenaPaise = 0L
    var denaPaise = 0L
    balances.forEach { row ->
        when {
            row.net > 0L -> lenaPaise += row.net
            row.net < 0L -> denaPaise -= row.net
        }
    }
    return Totals(lenaPaise = lenaPaise, denaPaise = denaPaise)
}

private fun TotalsRow.toDomain(): Totals = Totals(
    lenaPaise = lenaPaise,
    denaPaise = denaPaise,
)
