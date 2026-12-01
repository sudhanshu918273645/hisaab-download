package com.hisaab.app.core.security

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.io.File
import java.security.KeyStore
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Owns the SQLCipher passphrase.
 *
 * A random 32-byte passphrase is created on first launch and encrypted with an AES-256-GCM
 * key held by the **Android Keystore** (non-exportable). Only the IV + ciphertext are written
 * to app-private storage — the passphrase is never present in plain preferences, never in a
 * backup, never in logs.
 *
 * If the Keystore key is lost (e.g. a restored backup on a new device), decryption throws
 * rather than silently creating a new empty database: silently wiping a shopkeeper's khata
 * would be far worse. Backup/restore (Step 11) re-keys explicitly.
 */
class KeystorePassphrase(private val context: Context) {

    private val keyStore: KeyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
    private val encryptedFile: File
        get() = File(context.filesDir, FILE_NAME)

    /** 32 raw bytes, kept in memory for the lifetime of the singleton database. */
    fun load(): ByteArray {
        val file = encryptedFile
        return if (file.exists() && file.length() > IV_LENGTH) {
            decrypt(file.readBytes())
        } else {
            val fresh = ByteArray(KEY_LENGTH).also { SecureRandom().nextBytes(it) }
            writeAtomically(fresh)
            fresh
        }
    }

    private fun secretKey(): SecretKey {
        (keyStore.getEntry(ALIAS, null) as? KeyStore.SecretKeyEntry)?.let { return it.secretKey }

        val spec = KeyGenParameterSpec.Builder(
            ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
            .apply { init(spec) }
            .generateKey()
    }

    private fun cipher(mode: Int, iv: ByteArray? = null): Cipher =
        Cipher.getInstance("${KeyProperties.KEY_ALGORITHM_AES}/${KeyProperties.BLOCK_MODE_GCM}/${KeyProperties.ENCRYPTION_PADDING_NONE}")
            .apply {
                if (mode == Cipher.ENCRYPT_MODE) {
                    init(Cipher.ENCRYPT_MODE, secretKey())
                } else {
                    init(Cipher.DECRYPT_MODE, secretKey(), GCMParameterSpec(TAG_BITS, iv))
                }
            }

    private fun encrypt(plain: ByteArray): ByteArray {
        val enc = cipher(Cipher.ENCRYPT_MODE)
        return enc.iv + enc.doFinal(plain)
    }

    private fun decrypt(blob: ByteArray): ByteArray {
        val iv = blob.copyOfRange(0, IV_LENGTH)
        val payload = blob.copyOfRange(IV_LENGTH, blob.size)
        return try {
            cipher(Cipher.DECRYPT_MODE, iv).doFinal(payload)
        } catch (e: Exception) {
            throw IllegalStateException(
                "Database passphrase could not be decrypted. The Keystore key is missing " +
                    "or the file was tampered with. Restore from a backup — refusing to " +
                    "create a new empty database.",
                e,
            )
        }
    }

    private fun writeAtomically(plain: ByteArray) {
        val blob = encrypt(plain)
        val target = encryptedFile
        val tmp = File(target.parentFile, "$FILE_NAME.tmp")
        tmp.writeBytes(blob)
        if (!tmp.renameTo(target)) {
            tmp.delete()
            throw IllegalStateException("Could not persist the database passphrase")
        }
    }

    private companion object {
        const val ANDROID_KEYSTORE = "AndroidKeyStore"
        const val ALIAS = "hisaab_db_passphrase_v1"
        const val FILE_NAME = "db_passphrase.enc"
        const val KEY_LENGTH = 32
        const val IV_LENGTH = 12
        const val TAG_BITS = 128
    }
}
