package com.hisaab.app.di

import com.hisaab.app.data.repository.EntryRepository
import com.hisaab.app.data.repository.EntryRepositoryImpl
import com.hisaab.app.data.repository.PartyRepository
import com.hisaab.app.data.repository.PartyRepositoryImpl
import com.hisaab.app.data.repository.SettingRepository
import com.hisaab.app.data.repository.SettingRepositoryImpl
import com.hisaab.app.data.repository.ShopRepository
import com.hisaab.app.data.repository.ShopRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindShopRepository(impl: ShopRepositoryImpl): ShopRepository

    @Binds
    @Singleton
    abstract fun bindPartyRepository(impl: PartyRepositoryImpl): PartyRepository

    @Binds
    @Singleton
    abstract fun bindEntryRepository(impl: EntryRepositoryImpl): EntryRepository

    @Binds
    @Singleton
    abstract fun bindSettingRepository(impl: SettingRepositoryImpl): SettingRepository
}
