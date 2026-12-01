package com.hisaab.app.data.backup

import com.google.common.truth.Truth.assertThat
import com.hisaab.app.data.db.entity.EntryEntity
import com.hisaab.app.data.db.entity.PartyEntity
import com.hisaab.app.data.db.entity.ReminderTemplateEntity
import com.hisaab.app.data.db.entity.SettingEntity
import com.hisaab.app.data.db.entity.ShopEntity
import com.hisaab.app.domain.model.EntryType
import com.hisaab.app.domain.model.PartyType
import kotlinx.serialization.json.Json
import org.junit.Test

/** JSON is the plaintext body of the container; the entity classes themselves stay untouched. */
class BackupPayloadSerializationTest {

    private val json = Json { prettyPrint = false }
    private val crypto = BackupCrypto()

    private fun payload() = BackupPayload(
        exportedAtEpochMillis = 1_700_000_300_000L,
        shop = ShopEntity(1, "Sharma Kirana", "Ramesh", "9876543210", 1_700_000_000_000L),
        parties = listOf(
            PartyEntity(
                id = "p1",
                name = "Anita",
                phone = "9166670322",
                type = PartyType.SUPPLIER,
                note = null,
                isDeleted = false,
                createdAt = 10L,
                updatedAt = 20L,
                syncState = 3,
            ),
            PartyEntity(
                id = "p2",
                name = "Deleted customer",
                phone = null,
                type = PartyType.CUSTOMER,
                note = "gone",
                isDeleted = true,
                createdAt = 30L,
                updatedAt = 40L,
            ),
        ),
        entries = listOf(
            EntryEntity(
                id = "e1",
                partyId = "p1",
                amountPaise = 50_000L,
                type = EntryType.GOT,
                note = "Payment",
                entryDate = 20_700L,
                photoFile = "bill.jpg",
                isDeleted = true,
                createdAt = 50L,
                updatedAt = 60L,
                syncState = 2,
            ),
        ),
        reminderTemplates = listOf(ReminderTemplateEntity("default_hi", "hi", "Namaste {name}")),
        settings = listOf(SettingEntity("language", "hi")),
    )

    @Test
    fun `json round trip keeps every real entity field`() {
        val original = payload()
        val encoded = json.encodeToString(BackupPayload.serializer(), original)

        assertThat(encoded).contains("\"amountPaise\":50000")
        assertThat(encoded).contains("\"isDeleted\":true")
        assertThat(encoded).contains("\"type\":\"GOT\"")
        assertThat(json.decodeFromString(BackupPayload.serializer(), encoded)).isEqualTo(original)
    }

    @Test
    fun `encrypted json decrypts and decodes back to the same payload`() {
        val original = payload()
        val plaintext = json.encodeToString(BackupPayload.serializer(), original).toByteArray(Charsets.UTF_8)
        val container = crypto.encrypt(plaintext, "123456")

        val decoded = json.decodeFromString(
            BackupPayload.serializer(),
            crypto.decrypt(container, "123456").toString(Charsets.UTF_8),
        )

        assertThat(decoded).isEqualTo(original)
    }

    @Test
    fun `unknown enum values fall back instead of crashing a restore`() {
        val encoded = json.encodeToString(BackupPayload.serializer(), payload())
            .replace("\"type\":\"GOT\"", "\"type\":\"FUTURE_KIND\"")

        val decoded = json.decodeFromString(BackupPayload.serializer(), encoded)

        assertThat(decoded.entries.single().type).isEqualTo(EntryType.GAVE)
    }
}
