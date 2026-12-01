package com.hisaab.app.feature.backup

import androidx.room.withTransaction
import com.hisaab.app.data.backup.BACKUP_SCHEMA_VERSION
import com.hisaab.app.data.backup.BackupCrypto
import com.hisaab.app.data.backup.BackupException
import com.hisaab.app.data.backup.BackupPayload
import com.hisaab.app.data.backup.BackupRows
import com.hisaab.app.data.db.HisaabDatabase
import com.hisaab.app.data.repository.SettingsKeys
import com.hisaab.app.domain.model.PartyType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import java.io.InputStream
import javax.inject.Inject
import javax.inject.Singleton

/** Counts shown before the user chooses Merge or Replace (MASTER §4.8 `backup_counts`). */
data class BackupCounts(val customers: Int, val entries: Int)

/** Shared by the importer and the screen so the displayed counts are always the real ones. */
fun backupCounts(payload: BackupPayload): BackupCounts = BackupCounts(
    customers = payload.parties.count { it.type == PartyType.CUSTOMER && !it.isDeleted },
    entries = payload.entries.count { !it.isDeleted },
)

@Singleton
class BackupImporter @Inject constructor(
    private val db: HisaabDatabase,
    private val crypto: BackupCrypto,
    private val json: Json,
) {

    suspend fun inspect(source: InputStream, pin: String): BackupPayload = withContext(Dispatchers.IO) {
        inspect(source.use { it.readBytes() }, pin)
    }

    suspend fun inspect(file: ByteArray, pin: String): BackupPayload = withContext(Dispatchers.IO) {
        val plaintext = crypto.decrypt(file, pin) // NotAHisaabFile / Corrupted / WrongPin
        val payload = try {
            json.decodeFromString(BackupPayload.serializer(), plaintext.toString(Charsets.UTF_8))
        } catch (e: SerializationException) {
            throw BackupException.Corrupted()
        } catch (e: IllegalArgumentException) {
            // e.g. a zero amountPaise rejected by EntryEntity's init block
            throw BackupException.Corrupted()
        }
        when {
            payload.schemaVersion > BACKUP_SCHEMA_VERSION ->
                throw BackupException.NewerSchema(payload.schemaVersion, BACKUP_SCHEMA_VERSION)
            payload.schemaVersion < 1 -> throw BackupException.Corrupted()
            // v1 shipped with this same field layout; the default-valued DTOs read it as-is.
            else -> payload
        }
    }

    fun counts(payload: BackupPayload): BackupCounts = backupCounts(payload)

    /**
     * Merge: id-based upsert. The newer `updatedAt` wins; a party/entry missing from the
     * phone is added, and nothing already here is silently duplicated or rolled back.
     */
    suspend fun importMerge(payload: BackupPayload) = withContext(Dispatchers.IO) {
        db.withTransaction {
            if (db.shopDao().get() == null && payload.shop.id == 1) {
                db.shopDao().save(payload.shop)
            }
            payload.parties.forEach { incoming ->
                val current = db.partyDao().get(incoming.id)
                if (current == null || incoming.updatedAt >= current.updatedAt) {
                    db.partyDao().upsert(incoming)
                }
            }
            payload.entries.forEach { incoming ->
                val current = db.entryDao().get(incoming.id)
                if (current == null || incoming.updatedAt >= current.updatedAt) {
                    db.entryDao().upsert(incoming)
                }
            }
            payload.reminderTemplates.forEach { db.settingDao().putReminderTemplate(it) }
            // Current device settings win; in particular the local PIN hash is never replaced.
            payload.settings.forEach { incoming ->
                if (!isProtected(incoming.key) && db.settingDao().get(incoming.key) == null) {
                    db.settingDao().put(incoming)
                }
            }
        }
    }

    /** Replace: the backup becomes the truth for customers and khata lines. */
    suspend fun importReplace(payload: BackupPayload) = withContext(Dispatchers.IO) {
        db.withTransaction {
            BackupRows.clearBusinessData(db)
            db.shopDao().save(payload.shop)
            payload.parties.forEach { db.partyDao().upsert(it) }
            payload.entries.forEach { db.entryDao().upsert(it) }
            payload.reminderTemplates.forEach { db.settingDao().putReminderTemplate(it) }
            payload.settings.forEach {
                if (!isProtected(it.key)) db.settingDao().put(it)
            }
        }
    }

    private fun isProtected(key: String): Boolean =
        key == SettingsKeys.PIN_HASH ||
            key == SettingsKeys.PIN_SALT ||
            key == SettingsKeys.LOCK_ENABLED ||
            key == SettingsKeys.LOCKOUT_ATTEMPTS ||
            key == SettingsKeys.LOCKOUT_END_ELAPSED ||
            key == SettingsKeys.BIOMETRIC_OPT_IN ||
            key.startsWith("lockout_")
}

/**
 * Detect a passphrase-sealed auto-backup without asking for a PIN. Only the file magic
 * is public; this still needs the Keystore passphrase to open the body.
 */
fun isAutoBackupName(name: String?): Boolean = name?.startsWith("auto-") == true &&
    name.endsWith(".hisaabbkp")
