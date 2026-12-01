package com.hisaab.app.core.security

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class PinHasherTest {

    private val salt = "00112233445566778899aabbccddeeff".chunked(2).map { it.toInt(16).toByte() }.toByteArray()

    @Test
    fun `six digit pins are accepted`() {
        assertThat(PinHasher.isValid("123456")).isTrue()
        assertThat(PinHasher.isValid("000000")).isTrue()
    }

    @Test
    fun `other pin shapes are rejected`() {
        assertThat(PinHasher.isValid("1234")).isFalse()
        assertThat(PinHasher.isValid("123")).isFalse()
        assertThat(PinHasher.isValid("12345a")).isFalse()
        assertThat(PinHasher.isValid("")).isFalse()
    }

    @Test
    fun `hash never contains the raw pin`() {
        val hash = PinHasher.hash("123456", salt)
        assertThat(hash).doesNotContain("123456")
        assertThat(hash.length).isEqualTo(64) // 32 bytes as hex
    }

    @Test
    fun `same pin and salt give the same hash`() {
        assertThat(PinHasher.hash("123456", salt)).isEqualTo(PinHasher.hash("123456", salt))
    }

    @Test
    fun `different salt gives a different hash`() {
        val other = salt.copyOf().also { it[0] = 99 }
        assertThat(PinHasher.hash("123456", salt)).isNotEqualTo(PinHasher.hash("123456", other))
    }

    @Test
    fun `verify accepts the right pin and rejects a wrong one`() {
        val hash = PinHasher.hash("123456", salt)
        assertThat(PinHasher.verify("123456", salt, hash)).isTrue()
        assertThat(PinHasher.verify("654321", salt, hash)).isFalse()
    }

    @Test
    fun `verify rejects a malformed stored hash instead of crashing`() {
        assertThat(PinHasher.verify("123456", salt, "not-a-hash")).isFalse()
        assertThat(PinHasher.verify("123456", salt, "")).isFalse()
    }

    @Test
    fun `generated salt is sixteen bytes and not constant`() {
        val a = PinHasher.newSalt()
        val b = PinHasher.newSalt()
        assertThat(a.size).isEqualTo(16)
        assertThat(a).isNotEqualTo(b)
    }
}
