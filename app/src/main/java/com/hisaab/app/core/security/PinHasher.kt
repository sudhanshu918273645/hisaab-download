package com.hisaab.app.core.security

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * PIN storage for the app lock.
 *
 * PBKDF2-HMAC-SHA256, 120 000 iterations, 16-byte random salt, 256-bit output stored as hex.
 * No Android APIs so the whole thing is unit-testable on the JVM. The stored values are salt
 * and hash only — the PIN itself is never written anywhere.
 */
object PinHasher {

    /** Single source of truth for PIN length — UI dots, auto-submit and validation all use it. */
    const val PIN_LENGTH = 6

    private const val ITERATIONS = 120_000
    private const val KEY_BITS = 256
    private const val SALT_BYTES = 16

    fun isValid(pin: String): Boolean =
        pin.length == PIN_LENGTH && pin.all { it.isDigit() }

    fun newSalt(): ByteArray = ByteArray(SALT_BYTES).also { SecureRandom().nextBytes(it) }

    /** Settings store bytes as hex; these two are the only bridge. */
    fun encode(bytes: ByteArray): String = toHex(bytes)

    fun decode(text: String?): ByteArray? = text?.let { fromHex(it) }

    fun hash(pin: String, salt: ByteArray): String {
        val spec = PBEKeySpec(pin.toCharArray(), salt, ITERATIONS, KEY_BITS)
        return try {
            val derived = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(spec)
                .encoded
            toHex(derived)
        } finally {
            spec.clearPassword()
        }
    }

    /** Constant-time compare so a wrong PIN cannot be distinguished by timing. */
    fun verify(pin: String, salt: ByteArray, storedHash: String): Boolean {
        val expected = fromHex(storedHash) ?: return false
        val actual = fromHex(hash(pin, salt)) ?: return false
        return MessageDigest.isEqual(expected, actual)
    }

    private fun toHex(bytes: ByteArray): String = buildString(bytes.size * 2) {
        bytes.forEach { append(it.toInt().and(0xFF).toString(16).padStart(2, '0')) }
    }

    private fun fromHex(text: String): ByteArray? {
        if (text.length % 2 != 0 || text.any { it !in '0'..'9' && it !in 'a'..'f' && it !in 'A'..'F' }) {
            return null
        }
        return text.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
    }
}
