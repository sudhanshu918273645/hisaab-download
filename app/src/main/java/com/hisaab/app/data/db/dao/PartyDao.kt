package com.hisaab.app.data.db.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.hisaab.app.data.db.entity.PartyEntity
import com.hisaab.app.domain.model.PartyType
import kotlinx.coroutines.flow.Flow

@Dao
interface PartyDao {

    /** [type] = null means "both tabs" — used by global search. */
    @Query(
        """
        SELECT * FROM party
        WHERE isDeleted = 0 AND (:type IS NULL OR type = :type)
        ORDER BY name COLLATE NOCASE ASC
        """,
    )
    fun observeAll(type: PartyType? = null): Flow<List<PartyEntity>>

    @Query(
        """
        SELECT * FROM party
        WHERE isDeleted = 0
          AND (name LIKE '%' || :query || '%' OR phone LIKE '%' || :query || '%')
        ORDER BY name COLLATE NOCASE ASC
        LIMIT 50
        """,
    )
    fun search(query: String): Flow<List<PartyEntity>>

    @Query("SELECT * FROM party WHERE id = :id")
    suspend fun get(id: String): PartyEntity?

    /**
     * One live party as a flow, for the ledger header. A single-row list keeps the Flow type
     * unambiguous and lets the ledger observe one row instead of re-reading the whole table.
     */
    @Query("SELECT * FROM party WHERE id = :id AND isDeleted = 0 LIMIT 1")
    fun observeById(id: String): Flow<List<PartyEntity>>

    @Upsert
    suspend fun upsert(party: PartyEntity)

    /** Undo-friendly delete: the row stays so its entries still resolve. */
    @Query("UPDATE party SET isDeleted = 1, updatedAt = :now WHERE id = :id")
    suspend fun softDelete(id: String, now: Long)

    @Query("UPDATE party SET isDeleted = 0, updatedAt = :now WHERE id = :id")
    suspend fun restore(id: String, now: Long)

    @Query("SELECT COUNT(*) FROM party WHERE isDeleted = 0 AND type = :type")
    fun observeCount(type: PartyType): Flow<Int>
}
