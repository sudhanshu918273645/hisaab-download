package com.hisaab.app.data.repository

import com.hisaab.app.data.db.dao.PartyDao
import com.hisaab.app.data.mapper.toDomain
import com.hisaab.app.data.mapper.toEntity
import com.hisaab.app.domain.model.Party
import com.hisaab.app.domain.model.PartyType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

interface PartyRepository {
    fun observeAll(type: PartyType? = null): Flow<List<Party>>

    /** One live party, so a detail screen never loads the whole directory. */
    fun observe(id: String): Flow<Party?>
    fun search(query: String): Flow<List<Party>>
    fun observeCount(type: PartyType): Flow<Int>
    suspend fun get(id: String): Party?
    suspend fun save(party: Party)
    suspend fun softDelete(id: String)
    suspend fun restore(id: String)
}

@Singleton
class PartyRepositoryImpl @Inject constructor(
    private val partyDao: PartyDao,
) : PartyRepository {

    override fun observeAll(type: PartyType?): Flow<List<Party>> =
        partyDao.observeAll(type).map { list -> list.map { it.toDomain() } }

    override fun observe(id: String): Flow<Party?> =
        partyDao.observeById(id).map { rows -> rows.firstOrNull()?.toDomain() }

    override fun search(query: String): Flow<List<Party>> =
        partyDao.search(query).map { list -> list.map { it.toDomain() } }

    override fun observeCount(type: PartyType): Flow<Int> = partyDao.observeCount(type)

    override suspend fun get(id: String): Party? = partyDao.get(id)?.toDomain()

    override suspend fun save(party: Party) {
        partyDao.upsert(party.toEntity(updatedAt = System.currentTimeMillis()))
    }

    override suspend fun softDelete(id: String) {
        partyDao.softDelete(id, System.currentTimeMillis())
    }

    override suspend fun restore(id: String) {
        partyDao.restore(id, System.currentTimeMillis())
    }
}
