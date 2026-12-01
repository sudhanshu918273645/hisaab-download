package com.hisaab.app.feature.backup

import com.hisaab.app.data.backup.BackupCrypto
import com.hisaab.app.data.backup.BackupPayload
import com.hisaab.app.data.backup.BackupRows
import com.hisaab.app.data.db.HisaabDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.OutputStream
import javax.inject.Inject
import javax.inject.Singleton

/**
 * MASTER §4.4: reads every row — soft-deleted ones included — into [BackupPayload] and
 * seals the whole JSON with [BackupCrypto]. Nothing ever leaves the phone on its own.
 */
@Singleton
class BackupExporter @Inject constructor(
    private val db: HisaabDatabase,
    private val crypto: BackupCrypto,
    private val json: Json,
) {

    suspend fun buildPayload(nowEpochMillis: Long = System.currentTimeMillis()): BackupPayload =
        withContext(Dispatchers.IO) {
            val shop = BackupRows.shop(db)
                ?: error("No shop row to back up; finish onboarding first")
            BackupPayload(
                exportedAtEpochMillis = nowEpochMillis,
                shop = shop,
                parties = BackupRows.parties(db),
                entries = BackupRows.entries(db),
                reminderTemplates = BackupRows.templates(db),
                settings = BackupRows.settings(db),
            )
        }

    /** PIN-sealed file that the user can safely share outside the phone. */
    suspend fun encryptedBytes(pin: String): ByteArray = withContext(Dispatchers.IO) {
        crypto.encrypt(plainJson(buildPayload()), pin)
    }

    suspend fun exportEncrypted(pin: String, destination: OutputStream) = withContext(Dispatchers.IO) {
        destination.use { it.write(encryptedBytes(pin)) }
    }

    /** Auto-backup only: sealed with the Keystore-wrapped SQLCipher passphrase, never a PIN. */
    suspend fun encryptedBytesWithPassphrase(passphrase: ByteArray): ByteArray =
        withContext(Dispatchers.IO) {
            crypto.encryptWithPassphrase(plainJson(buildPayload()), passphrase)
        }

    suspend fun exportEncryptedWithPassphrase(passphrase: ByteArray, destination: OutputStream) =
        withContext(Dispatchers.IO) {
            destination.use { it.write(encryptedBytesWithPassphrase(passphrase)) }
        }

    private fun plainJson(payload: BackupPayload): ByteArray =
        json.encodeToString(BackupPayload.serializer(), payload).toByteArray(Charsets.UTF_8)
}
