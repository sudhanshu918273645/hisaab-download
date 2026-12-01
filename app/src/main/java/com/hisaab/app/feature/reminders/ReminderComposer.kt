package com.hisaab.app.feature.reminders

import com.hisaab.app.data.db.dao.ReminderDao
import com.hisaab.app.data.db.dao.SettingDao
import com.hisaab.app.data.db.entity.ReminderEntity
import com.hisaab.app.data.db.entity.ReminderTemplateEntity
import com.hisaab.app.data.repository.ShopRepository
import com.hisaab.app.domain.model.ReminderStatus
import com.hisaab.app.domain.reminder.ReminderMessageBuilder
import java.util.UUID
import javax.inject.Inject

/**
 * The real work behind both reminder entry points (Reminders tab and a party's ledger).
 *
 * Keeping it in one place means the WhatsApp/SMS text, the due date and the "done" flag behave
 * identically no matter which button the shopkeeper pressed. Every method that touches a
 * message refuses a settled or money-we-owe balance — nobody gets chased for zero.
 */
class ReminderComposer @Inject constructor(
    private val settings: SettingDao,
    private val shop: ShopRepository,
    private val sender: ReminderSender,
    private val reminders: ReminderDao,
    private val scheduler: ReminderScheduler,
) {

    /** Renders the saved template (seeded on first use) into a ready-to-review message. */
    suspend fun message(partyName: String, netPaise: Long, lang: String): String {
        require(ReminderMessageBuilder.shouldRemind(netPaise)) {
            "A settled or negative balance has nothing to collect"
        }
        val normalized = if (lang == "hi") "hi" else "en"
        val body = settings.reminderTemplate(normalized)?.body ?: defaultTemplate(normalized).also {
            settings.putReminderTemplate(
                ReminderTemplateEntity(id = templateId(normalized), lang = normalized, body = it),
            )
        }
        return ReminderMessageBuilder.render(
            template = body,
            partyName = partyName,
            netPaise = netPaise,
            shopName = shop.get()?.name.orEmpty(),
        )
    }

    /**
     * Hands the message to the shopkeeper's own app. Returns only "an app opened for review" —
     * never a delivery claim, and it never marks a reminder done by itself.
     */
    suspend fun send(row: ReminderRowUi, channel: ReminderChannel, message: String): Boolean {
        if (!ReminderMessageBuilder.shouldRemind(row.netPaise)) return false
        // Digits only: an imported comma-separated value must never create extra recipients.
        val phone = row.phone?.takeIf { it.isNotBlank() }
            ?.let { ReminderSender.whatsappPhone(it) }
            ?: return false
        return when (channel) {
            ReminderChannel.WHATSAPP -> sender.sendWhatsApp(phone, message)
            ReminderChannel.SMS -> sender.sendSms(phone, message)
        }
    }

    /** Saves the date, seeds the message and schedules the 10:00 local notification. */
    suspend fun saveDueDate(row: ReminderRowUi, dueEpochDay: Long) {
        val id = row.reminderId.takeIf { it.isNotBlank() } ?: UUID.randomUUID().toString()
        val seed = runCatching { message(row.name, row.netPaise, "en") }.getOrDefault("")
        reminders.upsert(
            ReminderEntity(
                id = id,
                partyId = row.partyId,
                dueDate = dueEpochDay,
                message = seed,
                status = ReminderStatus.PENDING,
                createdAt = System.currentTimeMillis(),
            ),
        )
        scheduler.scheduleFor(row.partyId, dueEpochDay)
    }

    /**
     * An explicit "done" tap. A party with no saved date has no row to update, so we create a
     * dated, done reminder instead of silently doing nothing.
     */
    suspend fun markDone(row: ReminderRowUi) {
        if (row.reminderId.isNotBlank()) {
            reminders.updateStatus(row.reminderId, ReminderStatus.DONE)
            scheduler.cancelFor(row.partyId)
            return
        }
        reminders.upsert(
            ReminderEntity(
                id = UUID.randomUUID().toString(),
                partyId = row.partyId,
                dueDate = row.dueDate,
                message = null,
                status = ReminderStatus.DONE,
                createdAt = System.currentTimeMillis(),
            ),
        )
        scheduler.cancelFor(row.partyId)
    }

    suspend fun removeDueDate(reminderId: String) {
        if (reminderId.isBlank()) return
        val existing = reminders.get(reminderId)
        reminders.delete(reminderId)
        existing?.let { scheduler.cancelFor(it.partyId) }
    }

    companion object {
        fun templateId(lang: String): String = "default_$lang"

        fun defaultTemplate(lang: String): String =
            if (lang == "hi") ReminderMessageBuilder.DEFAULT_HI else ReminderMessageBuilder.DEFAULT_EN
    }
}
