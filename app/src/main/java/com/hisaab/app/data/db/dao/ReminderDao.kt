package com.hisaab.app.data.db.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.hisaab.app.data.db.entity.ReminderEntity
import com.hisaab.app.domain.model.ReminderStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface ReminderDao {

    @Query(
        """
        SELECT * FROM reminder
        WHERE status = 'PENDING' AND dueDate <= :throughDay
        ORDER BY dueDate ASC
        """,
    )
    fun observeDue(throughDay: Long): Flow<List<ReminderEntity>>

    @Query("SELECT * FROM reminder ORDER BY dueDate ASC")
    fun observeAll(): Flow<List<ReminderEntity>>

    @Query("SELECT * FROM reminder WHERE partyId = :partyId ORDER BY dueDate ASC")
    fun observeForParty(partyId: String): Flow<List<ReminderEntity>>

    @Query("SELECT * FROM reminder WHERE id = :id")
    suspend fun get(id: String): ReminderEntity?

    @Upsert
    suspend fun upsert(reminder: ReminderEntity)

    @Query("UPDATE reminder SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: String, status: ReminderStatus)

    @Query("DELETE FROM reminder WHERE id = :id")
    suspend fun delete(id: String)
}
