package com.hisaab.app.data.backup

import com.google.common.truth.Truth.assertThat
import org.junit.Assert.assertThrows
import org.junit.Test

class BackupCryptoTest {

    private val crypto = BackupCrypto()
    private val pin = "123456"
    private val plaintext = """{"shop":"शर्मा किराना","entries":42}""".toByteArray()

    // Fixed offsets for the header this implementation always writes:
    // magic(9) + version(1) + salt length(4) | salt(16) | IV(12) | ciphertext+tag
    private val saltStart = 9 + 1 + 4
    private val ivStart = saltStart + 16
    private val bodyStart = ivStart + 12

    @Test
    fun `encrypt then decrypt round trips the original bytes`() {
        val file = crypto.encrypt(plaintext, pin)
        assertThat(crypto.decrypt(file, pin)).isEqualTo(plaintext)
    }

    @Test
    fun `container follows the master 4 3 header layout`() {
        val file = crypto.encrypt(plaintext, pin)
        assertThat(file.copyOfRange(0, 9)).isEqualTo("HISAABBKP".toByteArray())
        assertThat(file[9].toInt()).isEqualTo(1) // format version
        val saltLen =
            ((file[10].toInt() and 0xFF) shl 24) or
                ((file[11].toInt() and 0xFF) shl 16) or
                ((file[12].toInt() and 0xFF) shl 8) or
                (file[13].toInt() and 0xFF)
        assertThat(saltLen).isEqualTo(16)
        // magic + version + salt length + salt + IV + plaintext + 16-byte GCM tag
        assertThat(file.size).isEqualTo(9 + 1 + 4 + 16 + 12 + plaintext.size + 16)
    }

    @Test
    fun `wrong pin throws WrongPin`() {
        val file = crypto.encrypt(plaintext, pin)
        assertThrows(BackupException.WrongPin::class.java) {
            crypto.decrypt(file, "000000")
        }
    }

    @Test
    fun `corrupted magic throws NotAHisaabFile`() {
        val file = crypto.encrypt(plaintext, pin)
        file[0] = 'X'.toByte()
        assertThrows(BackupException.NotAHisaabFile::class.java) {
            crypto.decrypt(file, pin)
        }
    }

    @Test
    fun `a file that is not hisaab at all throws NotAHisaabFile`() {
        val garbage = ByteArray(64) { (it * 7).toByte() }
        assertThrows(BackupException.NotAHisaabFile::class.java) {
            crypto.decrypt(garbage, pin)
        }
    }

    @Test
    fun `flipping one ciphertext byte fails the gcm tag`() {
        val file = crypto.encrypt(plaintext, pin)
        file[file.size - 1] = (file[file.size - 1].toInt() xor 0x01).toByte()
        assertThrows(BackupException.WrongPin::class.java) {
            crypto.decrypt(file, pin)
        }
    }

    @Test
    fun `flipping one iv byte fails the gcm tag too`() {
        val file = crypto.encrypt(plaintext, pin)
        file[ivStart] = (file[ivStart].toInt() xor 0x01).toByte()
        assertThrows(BackupException.WrongPin::class.java) {
            crypto.decrypt(file, pin)
        }
    }

    @Test
    fun `salt and iv are fresh for every encryption`() {
        val a = crypto.encrypt(plaintext, pin)
        val b = crypto.encrypt(plaintext, pin)
        assertThat(a).isNotEqualTo(b) // the whole file differs…
        assertThat(a.copyOfRange(saltStart, ivStart))
            .isNotEqualTo(b.copyOfRange(saltStart, ivStart)) // …because the salt differs…
        assertThat(a.copyOfRange(ivStart, bodyStart))
            .isNotEqualTo(b.copyOfRange(ivStart, bodyStart)) // …and the IV differs
        assertThat(a.size).isEqualTo(b.size) // but the shape is identical
    }

    @Test
    fun `a truncated file throws Corrupted instead of crashing`() {
        val file = crypto.encrypt(plaintext, pin)
        val truncated = file.copyOfRange(0, saltStart + 4) // header promises more than is there
        assertThrows(BackupException.Corrupted::class.java) {
            crypto.decrypt(truncated, pin)
        }
    }

    @Test
    fun `an unsupported format version throws Corrupted`() {
        val file = crypto.encrypt(plaintext, pin)
        file[9] = 99.toByte()
        assertThrows(BackupException.Corrupted::class.java) {
            crypto.decrypt(file, pin)
        }
    }

    @Test
    fun `empty plaintext round trips`() {
        val file = crypto.encrypt(ByteArray(0), pin)
        assertThat(crypto.decrypt(file, pin).size).isEqualTo(0)
    }
}
