package com.hisaab.app.feature.backup

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.hisaab.app.data.backup.BackupCrypto
import com.hisaab.app.data.backup.BackupException
import com.hisaab.app.data.backup.BackupRows
import com.hisaab.app.data.db.HisaabDatabase
import com.hisaab.app.data.db.entity.EntryEntity
import com.hisaab.app.data.db.entity.PartyEntity
import com.hisaab.app.data.db.entity.ReminderTemplateEntity
import com.hisaab.app.data.db.entity.SettingEntity
import com.hisaab.app.data.db.entity.ShopEntity
import com.hisaab.app.domain.model.EntryType
import com.hisaab.app.domain.model.PartyType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Export → wipe → import against a real in-memory Room database (SPEC F9 acceptance). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class BackupRoundTripTest {

    private val pin = "123456"
    private val crypto = BackupCrypto()
    private val json = Json { ignoreUnknownKeys = true }
    private lateinit var db: HisaabDatabase
    private lateinit var exporter: BackupExporter
    private lateinit var importer: BackupImporter

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext<android.content.Context>(),
            HisaabDatabase::class.java,
        ).allowMainThreadQueries().build()
        exporter = BackupExporter(db, crypto, json)
        importer = BackupImporter(db, crypto, json)
    }

    @After
    fun tearDown() = db.close()

    private suspend fun seed() {
        db.shopDao().save(ShopEntity(1, "Sharma Kirana", "Ramesh", "9876543210", 1L))
        db.partyDao().upsert(party("p1", "Anita", 100L))
        db.partyDao().upsert(party("pdel", "Deleted", 100L, deleted = true))
        db.entryDao().upsert(entry("e1", "p1", 50_000L, EntryType.GAVE, 100L))
        db.entryDao().upsert(entry("edel", "p1", 20_000L, EntryType.GOT, 100L, deleted = true))
        db.settingDao().putReminderTemplate(ReminderTemplateEntity("default_hi", "hi", "Namaste {name}"))
        db.settingDao().put(SettingEntity("language", "hi"))
    }

    /** Raw SQL because DAO observe methods hide soft-deleted rows. */
    private fun allPartyIds(): List<String> =
        db.query("SELECT id FROM party ORDER BY id", emptyArray()).use { rows ->
            buildList { while (rows.moveToNext()) add(rows.getString(0)) }
        }

    private fun party(id: String, name: String, updated: Long, deleted: Boolean = false) = PartyEntity(
        id = id,
        name = name,
        phone = null,
        type = PartyType.CUSTOMER,
        note = null,
        isDeleted = deleted,
        createdAt = 1L,
        updatedAt = updated,
    )

    private fun entry(
        id: String,
        partyId: String,
        paise: Long,
        type: EntryType,
        updated: Long,
        deleted: Boolean = false,
    ) = EntryEntity(
        id = id,
        partyId = partyId,
        amountPaise = paise,
        type = type,
        note = null,
        entryDate = 20_700L,
        photoFile = null,
        isDeleted = deleted,
        createdAt = 1L,
        updatedAt = updated,
    )

    @Test
    fun `export wipe replace restores balances and soft deleted rows`() = runTest {
        seed()
        val file = exporter.encryptedBytes(pin)

        val payload = importer.inspect(file, pin)
        assertThat(importer.counts(payload)).isEqualTo(BackupCounts(customers = 1, entries = 1))
        BackupRows.clearBusinessData(db)
        importer.importReplace(payload)

        assertThat(allPartyIds()).containsExactly("p1", "pdel")
        db.entryDao().observeBalance("p1").test {
            assertThat(awaitItem()).isEqualTo(50_000L)
            cancel()
        }
        db.query("SELECT isDeleted FROM party WHERE id = 'pdel'", emptyArray()).use { rows ->
            assertThat(rows.moveToFirst()).isTrue()
            assertThat(rows.getInt(0)).isEqualTo(1)
        }
    }

    @Test
    fun `export to a real file and restore from its input stream`() = runTest {
        seed()
        val file = kotlin.io.createTempFile("hisaab-backup-", ".hisaabbkp")
        try {
            exporter.exportEncrypted(pin, file.outputStream())
            assertThat(file.readBytes()).isNotEmpty()

            BackupRows.clearBusinessData(db)
            val payload = file.inputStream().use { importer.inspect(it, pin) }
            importer.importReplace(payload)

            assertThat(allPartyIds()).containsExactly("p1", "pdel")
        } finally {
            file.delete()
        }
    }

    @Test
    fun `wrong pin is reported and never crashes`() = runTest {
        seed()
        val file = exporter.encryptedBytes(pin)

        val result = runCatching { importer.inspect(file, "000000") }

        assertThat(result.exceptionOrNull()).isInstanceOf(BackupException.WrongPin::class.java)
        assertThat(allPartyIds()).hasSize(2)
    }

    @Test
    fun `non hisaab bytes and tampered bytes are rejected`() = runTest {
        seed()
        val file = exporter.encryptedBytes(pin)
        val badMagic = file.copyOf()
        badMagic[0] = 'X'.toByte()
        val tampered = file.copyOf()
        tampered[tampered.lastIndex] = (tampered[tampered.lastIndex].toInt() xor 1).toByte()

        assertThat(runCatching { importer.inspect(badMagic, pin) }.exceptionOrNull())
            .isInstanceOf(BackupException.NotAHisaabFile::class.java)
        assertThat(runCatching { importer.inspect(tampered, pin) }.exceptionOrNull())
            .isInstanceOf(BackupException.WrongPin::class.java)
    }

    @Test
    fun `merge does not duplicate parties and preserves newer local rows`() = runTest {
        seed()
        val backup = importer.inspect(exporter.encryptedBytes(pin), pin)

        // A customer added after the backup, plus a newer local edit to an existing one.
        db.partyDao().upsert(party("pNew", "New customer", 200L))
        db.partyDao().upsert(party("p1", "Anita edited", 500L))
        importer.importMerge(backup)

        assertThat(allPartyIds()).containsExactly("p1", "pNew", "pdel")
        val parties = db.partyDao().observeAll(null).first().associateBy { it.id }
        assertThat(parties["p1"]!!.name).isEqualTo("Anita edited")
        assertThat(parties["p1"]!!.updatedAt).isEqualTo(500L)
        assertThat(db.entryDao().observeBalance("p1").first()).isEqualTo(50_000L)
    }

    @Test
    fun `merge takes the backup row when it is newer`() = runTest {
        seed()
        db.partyDao().upsert(party("p1", "Anita from backup", 900L))
        val backup = importer.inspect(exporter.encryptedBytes(pin), pin)

        db.partyDao().upsert(party("p1", "Older local edit", 100L))
        importer.importMerge(backup)

        assertThat(db.partyDao().get("p1")!!.name).isEqualTo("Anita from backup")
    }
}
