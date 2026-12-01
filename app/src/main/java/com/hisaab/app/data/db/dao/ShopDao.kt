package com.hisaab.app.data.db.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.hisaab.app.data.db.entity.ShopEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ShopDao {

    @Query("SELECT * FROM shop WHERE id = 1")
    fun observe(): Flow<ShopEntity?>

    @Query("SELECT * FROM shop WHERE id = 1")
    suspend fun get(): ShopEntity?

    @Upsert
    suspend fun save(shop: ShopEntity)
}
