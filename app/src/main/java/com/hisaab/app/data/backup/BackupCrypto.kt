package com.hisaab.app.data.backup

import com.hisaab.app.core.security.PinHasher
import java.security.SecureRandom
import javax.crypto.AEADBadTagException
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec
import javax.inject.Inject

/**
 * Backup file encryption exactly as the MASTER file (§4.3) defines it.
 *
 * Container layout — an unencrypted header so a non-Hisaab or damaged file is rejected
 * early with a clear message, then the sealed body:
 *
 * ```
 * "HISAABBKP" (9 bytes magic) | 1 byte format version | 4 bytes salt length (big-endian)
 * | salt | 12 bytes IV | ciphertext+tag
 * ```
 *
 * Key derivation is PBKDF2-HMAC-SHA256 over the user's PIN with a fresh 16-byte salt and a
 * 256-bit output, routed through [PinHasher.hash] so the iteration cost factor stays
 * defined in exactly one place in the codebase (PinHasher's own constant) instead of
 * being re-declared here as a second magic number. The result is byte-identical to
 * `PBEKeySpec(pin, salt, 120_000, 256)` + `PBKDF2WithHmacSHA256` + `SecretKeySpec(raw, "AES")`.
 *
 * Encryption is AES-256-GCM with a fresh 12-byte IV per call, so encrypting the same
 * plaintext twice never produces the same file, and any tampering with the ciphertext or
 * header fails the GCM tag check.
 *
 * No Android APIs are used — the whole class unit-tests on the JVM.
 */
class BackupCrypto @Inject constructor() {

    private val secureRandom = SecureRandom()

    /** Seals [plaintext] under [pin] into a self-describing Hisaab backup container. */
    fun encrypt(plaintext: ByteArray, pin: String): ByteArray = encryptContainer(plaintext, pin)

    /**
     * Auto-backup variant (MASTER §4.6.1 Option A): sealed with the same Keystore-wrapped
     * SQLCipher passphrase instead of the PIN. No PIN is ever held by a background worker.
     * ISO-8859-1 maps every passphrase byte to exactly one char, so PBKDF2 sees the raw bytes.
     */
    fun encryptWithPassphrase(plaintext: ByteArray, passphrase: ByteArray): ByteArray =
        encryptContainer(plaintext, String(passphrase, Charsets.ISO_8859_1))

    /** Counterpart of [encryptWithPassphrase], used for restoring an app-private auto file. */
    fun decryptWithPassphrase(file: ByteArray, passphrase: ByteArray): ByteArray =
        decryptContainer(file, String(passphrase, Charsets.ISO_8859_1))

    private fun encryptContainer(plaintext: ByteArray, secret: String): ByteArray {
        val salt = ByteArray(SALT_BYTES).also { secureRandom.nextBytes(it) }
        val key = deriveKey(secret, salt)
        val iv = ByteArray(IV_BYTES).also { secureRandom.nextBytes(it) }
        val cipher = Cipher.getInstance("AES/GCM/NoPadding").apply {
            init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(TAG_BITS, iv))
        }
        val ciphertext = cipher.doFinal(plaintext)
        return MAGIC + byteArrayOf(FORMAT_VERSION) + intToBytes(salt.size) + salt + iv + ciphertext
    }

    /**
     * Opens a container written by [encrypt] and returns the original plaintext bytes.
     *
     * @throws BackupException.NotAHisaabFile the magic is missing or wrong (not a Hisaab file)
     * @throws BackupException.Corrupted the header is malformed, truncated, or an
     *   unsupported format version — the file is damaged, not merely locked
     * @throws BackupException.WrongPin the GCM tag did not verify. A wrong PIN and a
     *   tampered file are indistinguishable to the AEAD, so MASTER §4.3 maps this single
     *   path to `WrongPin`
     */
    fun decrypt(file: ByteArray, pin: String): ByteArray = decryptContainer(file, pin)

    private fun decryptContainer(file: ByteArray, secret: String): ByteArray {
        if (file.size < MAGIC.size || !file.copyOfRange(0, MAGIC.size).contentEquals(MAGIC)) {
            throw BackupException.NotAHisaabFile()
        }
        // Magic matched: from here on, anything structurally wrong means a damaged file.
        if (file.size < MAGIC.size + 1 + 4) throw BackupException.Corrupted()
        var offset = MAGIC.size
        val formatVersion = file[offset]; offset += 1
        if (formatVersion != FORMAT_VERSION) throw BackupException.Corrupted()
        val saltLen = bytesToInt(file, offset); offset += 4
        // Sanity bound so a corrupt length field can never ask for an absurd slice.
        if (saltLen < 1 || saltLen > MAX_SALT_BYTES) throw BackupException.Corrupted()
        // salt + 12-byte IV + at least one full 16-byte GCM tag must still be present.
        if (file.size - offset < saltLen + IV_BYTES + TAG_BYTES) throw BackupException.Corrupted()
        val salt = file.copyOfRange(offset, offset + saltLen); offset += saltLen
        val iv = file.copyOfRange(offset, offset + IV_BYTES); offset += IV_BYTES
        val ciphertext = file.copyOfRange(offset, file.size)
        val key = deriveKey(secret, salt)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding").apply {
            init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(TAG_BITS, iv))
        }
        return try {
            cipher.doFinal(ciphertext)
        } catch (e: AEADBadTagException) {
            throw BackupException.WrongPin()
        }
    }

    /**
     * PBKDF2-HMAC-SHA256, 256-bit AES key, cost factor owned by [PinHasher] — never
     * re-declared here. The hex round-trip is PinHasher's own storage format and costs
     * nothing next to the 120 000 PBKDF2 iterations it wraps.
     */
    private fun deriveKey(pin: String, salt: ByteArray): SecretKeySpec {
        val hex = PinHasher.hash(pin, salt)
        val raw = requireNotNull(PinHasher.decode(hex)) { "PinHasher produced an undecodable key" }
        return SecretKeySpec(raw, "AES")
    }

    private fun intToBytes(value: Int): ByteArray = byteArrayOf(
        (value ushr 24).toByte(),
        (value ushr 16).toByte(),
        (value ushr 8).toByte(),
        value.toByte(),
    )

    private fun bytesToInt(bytes: ByteArray, offset: Int): Int =
        ((bytes[offset].toInt() and 0xFF) shl 24) or
            ((bytes[offset + 1].toInt() and 0xFF) shl 16) or
            ((bytes[offset + 2].toInt() and 0xFF) shl 8) or
            (bytes[offset + 3].toInt() and 0xFF)

    companion object {
        private val MAGIC = "HISAABBKP".toByteArray()
        private const val FORMAT_VERSION: Byte = 1
        private const val SALT_BYTES = 16
        private const val IV_BYTES = 12
        private const val TAG_BITS = 128
        private const val TAG_BYTES = 16
        private const val MAX_SALT_BYTES = 64
    }
}
