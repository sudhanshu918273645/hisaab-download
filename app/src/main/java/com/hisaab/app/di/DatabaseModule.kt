package com.hisaab.app.di

import android.content.Context
import androidx.room.Room
import com.hisaab.app.core.security.KeystorePassphrase
import com.hisaab.app.data.db.HisaabDatabase
import com.hisaab.app.data.db.dao.EntryDao
import com.hisaab.app.data.db.dao.PartyDao
import com.hisaab.app.data.db.dao.ReminderDao
import com.hisaab.app.data.db.dao.SettingDao
import com.hisaab.app.data.db.dao.ShopDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    /** 32 bytes, generated once and wrapped by the Android Keystore. */
    @Provides
    @Singleton
    fun providePassphrase(@ApplicationContext context: Context): ByteArray =
        KeystorePassphrase(context).load()

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
        passphrase: ByteArray,
    ): HisaabDatabase {
        // SQLCipher 4.14.1 does not load its JNI library itself; must happen before any
        // SupportOpenHelperFactory call or the first query dies with UnsatisfiedLinkError.
        System.loadLibrary("sqlcipher")
        return Room.databaseBuilder(
            context,
            HisaabDatabase::class.java,
            HisaabDatabase.DATABASE_NAME,
        )
            .openHelperFactory(SupportOpenHelperFactory(passphrase))
            .build()
    }

    @Provides
    fun provideShopDao(db: HisaabDatabase): ShopDao = db.shopDao()

    @Provides
    fun providePartyDao(db: HisaabDatabase): PartyDao = db.partyDao()

    @Provides
    fun provideEntryDao(db: HisaabDatabase): EntryDao = db.entryDao()

    @Provides
    fun provideReminderDao(db: HisaabDatabase): ReminderDao = db.reminderDao()

    @Provides
    fun provideSettingDao(db: HisaabDatabase): SettingDao = db.settingDao()
}
