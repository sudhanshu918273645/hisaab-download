package com.hisaab.app.data.backup

import android.database.Cursor
import com.hisaab.app.data.db.HisaabDatabase
import com.hisaab.app.data.db.entity.EntryEntity
import com.hisaab.app.data.db.entity.PartyEntity
import com.hisaab.app.data.db.entity.ReminderTemplateEntity
import com.hisaab.app.data.db.entity.SettingEntity
import com.hisaab.app.data.db.entity.ShopEntity
import com.hisaab.app.domain.model.EntryType
import com.hisaab.app.domain.model.PartyType

/**
 * Whole-table reads for backup, kept out of the DAO files the owner still owns.
 *
 * Room's generated DAOs here only expose `isDeleted = 0` flows (and per-key settings), so
 * they cannot produce a complete backup by themselves. `RoomDatabase.query(String, args)`
 * is public Room API and reads the same SQLCipher-opened database, which lets a backup
 * include soft-deleted rows — exactly what MASTER §4.2/4.4 asks for — without editing a
 * single DAO. All callers run on `Dispatchers.IO`.
 *
 * Missing DAO methods (reported to the owner, not edited here):
 * `getAllIncludingDeleted()` on PartyDao/EntryDao, `getAll()` on EntryDao/SettingDao,
 * `getAllTemplates()` on SettingDao, and `deleteAll()` on EntryDao/PartyDao.
 */
internal object BackupRows {

    fun shop(db: HisaabDatabase): ShopEntity? = db.query("SELECT * FROM shop WHERE id = 1", emptyArray()).use { rows ->
        if (!rows.moveToFirst()) return null
        ShopEntity(
            id = rows.int("id"),
            name = rows.string("name"),
            ownerName = rows.string("ownerName"),
            phone = rows.string("phone"),
            createdAt = rows.long("createdAt"),
        )
    }

    fun parties(db: HisaabDatabase): List<PartyEntity> =
        db.query("SELECT * FROM party ORDER BY id", emptyArray()).use { rows ->
            buildList {
                while (rows.moveToNext()) {
                    add(
                        PartyEntity(
                            id = rows.string("id"),
                            name = rows.string("name"),
                            phone = rows.stringOrNull("phone"),
                            type = runCatching { PartyType.valueOf(rows.string("type")) }
                                .getOrDefault(PartyType.CUSTOMER),
                            note = rows.stringOrNull("note"),
                            isDeleted = rows.bool("isDeleted"),
                            createdAt = rows.long("createdAt"),
                            updatedAt = rows.long("updatedAt"),
                            syncState = rows.int("syncState"),
                        ),
                    )
                }
            }
        }

    fun entries(db: HisaabDatabase): List<EntryEntity> =
        db.query("SELECT * FROM entry ORDER BY id", emptyArray()).use { rows ->
            buildList {
                while (rows.moveToNext()) {
                    add(
                        EntryEntity(
                            id = rows.string("id"),
                            partyId = rows.string("partyId"),
                            amountPaise = rows.long("amountPaise"),
                            type = runCatching { EntryType.valueOf(rows.string("type")) }
                                .getOrDefault(EntryType.GAVE),
                            note = rows.stringOrNull("note"),
                            entryDate = rows.long("entryDate"),
                            photoFile = rows.stringOrNull("photoFile"),
                            isDeleted = rows.bool("isDeleted"),
                            createdAt = rows.long("createdAt"),
                            updatedAt = rows.long("updatedAt"),
                            syncState = rows.int("syncState"),
                        ),
                    )
                }
            }
        }

    fun templates(db: HisaabDatabase): List<ReminderTemplateEntity> =
        db.query("SELECT * FROM reminder_template ORDER BY id", emptyArray()).use { rows ->
            buildList {
                while (rows.moveToNext()) {
                    add(
                        ReminderTemplateEntity(
                            id = rows.string("id"),
                            lang = rows.string("lang"),
                            body = rows.string("body"),
                        ),
                    )
                }
            }
        }

    fun settings(db: HisaabDatabase): List<SettingEntity> =
        db.query("SELECT * FROM app_settings ORDER BY key", emptyArray()).use { rows ->
            buildList {
                while (rows.moveToNext()) {
                    add(SettingEntity(key = rows.string("key"), value = rows.string("value")))
                }
            }
        }

    /**
     * Replace only: wipe the two business tables inside the same transaction as the
     * re-insert. PIN hash/salt, lock state and language live in `app_settings` and MUST
     * survive a restore — deleting them would lock the shopkeeper out of their own phone.
     * This mirrors MASTER §4.5: only entry and party are cleared.
     */
    fun clearBusinessData(db: HisaabDatabase) {
        val sql = db.openHelper.writableDatabase
        sql.execSQL("DELETE FROM entry")
        sql.execSQL("DELETE FROM party")
    }

    private fun Cursor.string(column: String): String = getString(getColumnIndexOrThrow(column))
    private fun Cursor.stringOrNull(column: String): String? {
        val index = getColumnIndexOrThrow(column)
        return if (isNull(index)) null else getString(index)
    }

    private fun Cursor.long(column: String): Long = getLong(getColumnIndexOrThrow(column))
    private fun Cursor.int(column: String): Int = getInt(getColumnIndexOrThrow(column))
    private fun Cursor.bool(column: String): Boolean = int(column) != 0
}
