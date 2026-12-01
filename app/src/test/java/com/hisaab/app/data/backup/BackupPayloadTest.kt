package com.hisaab.app.data.backup

import com.google.common.truth.Truth.assertThat
import com.hisaab.app.data.db.entity.EntryEntity
import com.hisaab.app.data.db.entity.PartyEntity
import com.hisaab.app.data.db.entity.ReminderTemplateEntity
import com.hisaab.app.data.db.entity.SettingEntity
import com.hisaab.app.data.db.entity.ShopEntity
import com.hisaab.app.domain.model.EntryType
import com.hisaab.app.domain.model.PartyType
import org.junit.Test

/**
 * Pins the payload shape to the EXISTING entity constructors in `data/db/entity/`.
 * If an entity gains or loses a field, this test breaks on construction — exactly when
 * the owner should be re-approving the backup JSON shape (and bumping
 * [BACKUP_SCHEMA_VERSION]).
 */
class BackupPayloadTest {

    private val shop = ShopEntity(
        id = 1,
        name = "Sharma Kirana Store",
        ownerName = "Ramesh Kumar",
        phone = "9876543210",
        createdAt = 1_700_000_000_000L,
    )

    private val party = PartyEntity(
        id = "p1",
        name = "Anita Bansal",
        phone = "9166670322",
        type = PartyType.CUSTOMER,
        note = null,
        createdAt = 1_700_000_000_000L,
        updatedAt = 1_700_000_100_000L,
    )

    private val entry = EntryEntity(
        id = "e1",
        partyId = "p1",
        amountPaise = 50_000L,
        type = EntryType.GAVE,
        note = "Groceries",
        entryDate = 20_700L,
        photoFile = null,
        createdAt = 1_700_000_200_000L,
        updatedAt = 1_700_000_200_000L,
    )

    private val template = ReminderTemplateEntity(id = "default_hi", lang = "hi", body = "Namaste {name}")
    private val setting = SettingEntity(key = "language", value = "hi")

    private fun payload() = BackupPayload(
        exportedAtEpochMillis = 1_700_000_300_000L,
        shop = shop,
        parties = listOf(party),
        entries = listOf(entry),
        reminderTemplates = listOf(template),
        settings = listOf(setting),
    )

    @Test
    fun `payload carries every field master 4 3 lists`() {
        val payload = payload()
        assertThat(payload.schemaVersion).isEqualTo(BACKUP_SCHEMA_VERSION)
        assertThat(payload.exportedAtEpochMillis).isEqualTo(1_700_000_300_000L)
        assertThat(payload.shop).isEqualTo(shop)
        assertThat(payload.parties).containsExactly(party)
        assertThat(payload.entries).containsExactly(entry)
        assertThat(payload.reminderTemplates).containsExactly(template)
        assertThat(payload.settings).containsExactly(setting)
    }

    @Test
    fun `payload defaults schemaVersion to the current backup schema version`() {
        val payload = BackupPayload(
            exportedAtEpochMillis = 0L,
            shop = shop,
            parties = emptyList(),
            entries = emptyList(),
            reminderTemplates = emptyList(),
            settings = emptyList(),
        )
        assertThat(payload.schemaVersion).isEqualTo(BACKUP_SCHEMA_VERSION)
    }

    @Test
    fun `backup schema version matches master 4 3`() {
        assertThat(BACKUP_SCHEMA_VERSION).isEqualTo(2)
    }
}
