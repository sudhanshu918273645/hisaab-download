package com.hisaab.app.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.hisaab.app.data.db.dao.EntryDao
import com.hisaab.app.data.db.dao.PartyDao
import com.hisaab.app.data.db.dao.ReminderDao
import com.hisaab.app.data.db.dao.SettingDao
import com.hisaab.app.data.db.dao.ShopDao
import com.hisaab.app.data.db.entity.EntryEntity
import com.hisaab.app.data.db.entity.PartyEntity
import com.hisaab.app.data.db.entity.ReminderEntity
import com.hisaab.app.data.db.entity.ReminderTemplateEntity
import com.hisaab.app.data.db.entity.SettingEntity
import com.hisaab.app.data.db.entity.ShopEntity

/**
 * V1 database. Schema JSON is exported to `app/schemas/` and committed so every future
 * migration is reviewable. Destructive migrations are forbidden once real data exists.
 *
 * The factory is supplied by Hilt (`di.DatabaseModule`) and is SQLCipher's, never Room's
 * default — that module owns the passphrase lifecycle.
 */
@Database(
    entities = [
        ShopEntity::class,
        PartyEntity::class,
        EntryEntity::class,
        ReminderEntity::class,
        ReminderTemplateEntity::class,
        SettingEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
@TypeConverters(Converters::class)
abstract class HisaabDatabase : RoomDatabase() {

    abstract fun shopDao(): ShopDao
    abstract fun partyDao(): PartyDao
    abstract fun entryDao(): EntryDao
    abstract fun reminderDao(): ReminderDao
    abstract fun settingDao(): SettingDao

    companion object {
        const val DATABASE_NAME = "hisaab.db"
    }
}
