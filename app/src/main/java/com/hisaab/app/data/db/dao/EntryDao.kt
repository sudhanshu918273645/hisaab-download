package com.hisaab.app.data.db.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.hisaab.app.data.db.entity.EntryEntity
import kotlinx.coroutines.flow.Flow

/** Per-party signed total. `net > 0` means the shop is owed money ("Lena hai"). */
data class BalanceRow(
    val partyId: String,
    val net: Long,
)

/** Result of the one aggregate query used by both the ledger and the dashboard. */
data class TotalsRow(
    val lenaPaise: Long,
    val denaPaise: Long,
)

@Dao
interface EntryDao {

    @Query(
        """
        SELECT * FROM entry
        WHERE partyId = :partyId AND isDeleted = 0
        ORDER BY entryDate ASC, createdAt ASC, id ASC
        """,
    )
    fun observeEntries(partyId: String): Flow<List<EntryEntity>>

    @Query(
        """
        SELECT * FROM entry
        WHERE partyId = :partyId AND isDeleted = 0 AND entryDate BETWEEN :fromDay AND :toDay
        ORDER BY entryDate ASC, createdAt ASC, id ASC
        """,
    )
    fun observeEntriesBetween(partyId: String, fromDay: Long, toDay: Long): Flow<List<EntryEntity>>

    @Query("SELECT * FROM entry WHERE id = :id")
    suspend fun get(id: String): EntryEntity?

    @Upsert
    suspend fun upsert(entry: EntryEntity)

    @Query("UPDATE entry SET isDeleted = 1, updatedAt = :now WHERE id = :id")
    suspend fun softDelete(id: String, now: Long)

    @Query("UPDATE entry SET isDeleted = 0, updatedAt = :now WHERE id = :id")
    suspend fun restore(id: String, now: Long)

    /** Single-party balance. COALESCE keeps an empty khata at zero instead of null. */
    @Query(
        """
        SELECT COALESCE(SUM(CASE WHEN e.type = 'GAVE' THEN e.amountPaise ELSE -e.amountPaise END), 0)
        FROM entry e JOIN party p ON p.id = e.partyId AND p.isDeleted = 0
        WHERE e.partyId = :partyId AND e.isDeleted = 0
        """,
    )
    fun observeBalance(partyId: String): Flow<Long>

    /** Every party's balance in one pass — the dashboard never loops over parties. */
    @Query(
        """
        SELECT e.partyId,
               COALESCE(SUM(CASE WHEN e.type = 'GAVE' THEN e.amountPaise ELSE -e.amountPaise END), 0) AS net
        FROM entry e JOIN party p ON p.id = e.partyId AND p.isDeleted = 0
        WHERE e.isDeleted = 0
        GROUP BY e.partyId
        """,
    )
    fun observeAllBalances(): Flow<List<BalanceRow>>

    /** Positive totals only, so the dashboard can show "Lena" and "Dena" separately. */
    @Query(
        """
        SELECT
          COALESCE(SUM(CASE WHEN type = 'GAVE' AND amountPaise > 0 THEN amountPaise ELSE 0 END), 0) AS lenaPaise,
          COALESCE(SUM(CASE WHEN type = 'GOT'  AND amountPaise > 0 THEN amountPaise ELSE 0 END), 0) AS denaPaise
        FROM entry WHERE isDeleted = 0
        """,
    )
    fun observeTotals(): Flow<TotalsRow>
}
