package com.hisaab.app.feature.backup

import com.google.common.truth.Truth.assertThat
import com.hisaab.app.data.backup.BackupCrypto
import com.hisaab.app.data.backup.BackupException
import org.junit.Test

/** MASTER §4.6.1 Option A: auto files are sealed with the Keystore passphrase, not a PIN. */
class AutoBackupCryptoTest {

    private val crypto = BackupCrypto()
    private val passphrase = ByteArray(32) { (it * 7).toByte() }
    private val plaintext = "{\"schemaVersion\":2}".toByteArray(Charsets.UTF_8)

    @Test
    fun `passphrase sealed file round trips`() {
        val file = crypto.encryptWithPassphrase(plaintext, passphrase)
        assertThat(crypto.decryptWithPassphrase(file, passphrase)).isEqualTo(plaintext)
    }

    @Test
    fun `a PIN cannot open an auto file`() {
        val file = crypto.encryptWithPassphrase(plaintext, passphrase)
        val result = runCatching { crypto.decrypt(file, "123456") }
        assertThat(result.exceptionOrNull()).isInstanceOf(BackupException.WrongPin::class.java)
    }
}
