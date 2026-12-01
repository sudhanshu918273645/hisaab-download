package com.hisaab.app.data.repository

import com.hisaab.app.data.db.dao.ShopDao
import com.hisaab.app.data.mapper.toDomain
import com.hisaab.app.data.mapper.toEntity
import com.hisaab.app.domain.model.Shop
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

interface ShopRepository {
    fun observe(): Flow<Shop?>
    suspend fun get(): Shop?
    suspend fun save(shop: Shop)
}

@Singleton
class ShopRepositoryImpl @Inject constructor(
    private val shopDao: ShopDao,
) : ShopRepository {

    override fun observe(): Flow<Shop?> = shopDao.observe().map { it?.toDomain() }

    override suspend fun get(): Shop? = shopDao.get()?.toDomain()

    override suspend fun save(shop: Shop) = shopDao.save(shop.toEntity())
}
