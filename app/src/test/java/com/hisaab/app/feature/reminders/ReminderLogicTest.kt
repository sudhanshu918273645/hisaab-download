package com.hisaab.app.feature.reminders

import com.google.common.truth.Truth.assertThat
import com.hisaab.app.data.db.dao.BalanceRow
import com.hisaab.app.data.db.entity.ReminderEntity
import com.hisaab.app.domain.model.Party
import com.hisaab.app.domain.model.PartyType
import com.hisaab.app.domain.model.ReminderStatus
import org.junit.After
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId
import java.util.TimeZone

/** Pure logic behind the reminder feature — no Android, no WorkManager, no database. */
class ReminderLogicTest {

    private val originalZone = TimeZone.getDefault()

    @Before
    fun useFixedZone() {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"))
    }

    @After
    fun restoreZone() {
        TimeZone.setDefault(originalZone)
    }

    @Test
    fun `a bare ten digit number gets the India country code for wa dot me`() {
        assertThat(ReminderSender.whatsappPhone("9820451209")).isEqualTo("919820451209")
    }

    @Test
    fun `a formatted number keeps its existing country code`() {
        assertThat(ReminderSender.whatsappPhone("+91 98204 51209")).isEqualTo("919820451209")
    }

    @Test
    fun `punctuation in a phone number is stripped for the deep link`() {
        assertThat(ReminderSender.whatsappPhone(" 98204-51209 ")).isEqualTo("919820451209")
    }

    @Test
    fun `a due day before ten am waits until ten am`() {
        val now = instant(2026, 11, 30, 9, 0)
        val dueDay = LocalDate.of(2026, 11, 30).toEpochDay()
        assertThat(ReminderScheduler.initialDelayMillis(dueDay, now)).isEqualTo(3_600_000L)
    }

    @Test
    fun `a due day past ten am never produces a negative delay`() {
        val now = instant(2026, 11, 30, 11, 0)
        val dueDay = LocalDate.of(2026, 11, 30).toEpochDay()
        assertThat(ReminderScheduler.initialDelayMillis(dueDay, now)).isEqualTo(0L)
    }

    @Test
    fun `a future due day waits until ten am on that day`() {
        val now = instant(2026, 11, 30, 9, 0)
        val dueDay = LocalDate.of(2026, 12, 1).toEpochDay()
        assertThat(ReminderScheduler.initialDelayMillis(dueDay, now)).isEqualTo(25 * 3_600_000L)
    }

    @Test
    fun `unique work names never collide between parties`() {
        assertThat(ReminderScheduler.uniqueWorkName("p1")).isEqualTo("reminder_p1")
        assertThat(ReminderScheduler.uniqueWorkName("p2")).isNotEqualTo(
            ReminderScheduler.uniqueWorkName("p1"),
        )
    }

    @Test
    fun `state buckets rows by day and totals every party we still collect from`() {
        val today = LocalDate.of(2026, 11, 30).toEpochDay()
        val parties = listOf(
            party("overdue", "Anita"),
            party("today", "Vikram"),
            party("today2", "Vikram Duplicate"),
            party("later", "Suresh"),
            party("done", "Priya"),
            party("gone", "Deleted Party"),
        )
        val balances = listOf(
            BalanceRow("overdue", 100_00L),
            BalanceRow("today", 500_00L),
            BalanceRow("today2", 200_00L),
            BalanceRow("later", 300_00L),
            BalanceRow("done", 400_00L),
            BalanceRow("gone", 900_00L),
        )
        // The deleted party's reminder is dropped, not rendered as a mystery row.
        val reminders = listOf(
            reminder("r0", "overdue", today - 1),
            reminder("r1", "today", today),
            reminder("r2", "today2", today),
            reminder("r3", "later", today + 1),
            reminder("r4", "done", today, ReminderStatus.DONE),
            reminder("r5", "gone", today),
        )

        val todayState = buildRemindersState(parties, balances, reminders, ReminderSegment.TODAY, today)

        assertThat(todayState.loading).isFalse()
        assertThat(todayState.rows.map { it.partyId }).containsExactly("today", "today2")
        assertThat(todayState.counts[ReminderSegment.ALL]).isEqualTo(5)
        assertThat(todayState.counts[ReminderSegment.OVERDUE]).isEqualTo(1)
        assertThat(todayState.counts[ReminderSegment.TODAY]).isEqualTo(2)
        assertThat(todayState.counts[ReminderSegment.UPCOMING]).isEqualTo(1)
        assertThat(todayState.counts[ReminderSegment.DONE]).isEqualTo(1)
        assertThat(todayState.collectPaise).isEqualTo(1_500_00L)
        assertThat(todayState.collectPartyCount).isEqualTo(5)
        assertThat(todayState.hasAnyToCollect).isTrue()

        val doneState = buildRemindersState(parties, balances, reminders, ReminderSegment.DONE, today)
        assertThat(doneState.rows.map { it.partyId }).containsExactly("done")
        assertThat(doneState.rows.single().done).isTrue()
    }

    @Test
    fun `a party with zero balance is never shown as someone to collect from`() {
        val today = LocalDate.of(2026, 11, 30).toEpochDay()
        val state = buildRemindersState(
            parties = listOf(party("p", "Anita")),
            balances = listOf(BalanceRow("p", 0L)),
            reminders = listOf(reminder("r", "p", today)),
            selected = ReminderSegment.ALL,
            today = today,
        )
        assertThat(state.rows).isEmpty()
        assertThat(state.collectPaise).isEqualTo(0L)
        assertThat(state.collectPartyCount).isEqualTo(0)
        assertThat(state.hasAnyToCollect).isFalse()
    }

    @Test
    fun `money we owe is never shown as a reminder to send`() {
        val today = LocalDate.of(2026, 11, 30).toEpochDay()
        val state = buildRemindersState(
            parties = listOf(party("p", "Supplier")),
            balances = listOf(BalanceRow("p", -4_800_00L)),
            reminders = listOf(reminder("r", "p", today)),
            selected = ReminderSegment.ALL,
            today = today,
        )
        assertThat(state.rows).isEmpty()
        assertThat(state.collectPaise).isEqualTo(0L)
    }

    @Test
    fun `a party we collect from appears even with no saved due date`() {
        val today = LocalDate.of(2026, 11, 30).toEpochDay()
        val state = buildRemindersState(
            parties = listOf(party("p", "Anita")),
            balances = listOf(BalanceRow("p", 750_00L)),
            reminders = emptyList(),
            selected = ReminderSegment.ALL,
            today = today,
        )
        val row = state.rows.single()
        assertThat(row.netPaise).isEqualTo(750_00L)
        assertThat(row.reminderId).isEmpty()
        assertThat(row.hasDueDate).isFalse()
        assertThat(row.done).isFalse()
        assertThat(state.collectPaise).isEqualTo(750_00L)
    }

    @Test
    fun `a dateless party stays out of every dated segment but counts in all`() {
        val today = LocalDate.of(2026, 11, 30).toEpochDay()
        val parties = listOf(party("dated", "Ram"), party("free", "Shyam"))
        val balances = listOf(BalanceRow("dated", 100_00L), BalanceRow("free", 200_00L))
        val reminders = listOf(reminder("r", "dated", today))

        val all = buildRemindersState(parties, balances, reminders, ReminderSegment.ALL, today)
        val todaySegment = buildRemindersState(parties, balances, reminders, ReminderSegment.TODAY, today)

        assertThat(all.rows.map { it.partyId }).containsExactly("dated", "free")
        assertThat(all.counts[ReminderSegment.ALL]).isEqualTo(2)
        assertThat(todaySegment.rows.map { it.partyId }).containsExactly("dated")
        assertThat(todaySegment.counts[ReminderSegment.TODAY]).isEqualTo(1)
    }

    @Test
    fun `all segment lists the biggest dues first`() {
        val today = LocalDate.of(2026, 11, 30).toEpochDay()
        val state = buildRemindersState(
            parties = listOf(party("small", "Small"), party("big", "Big"), party("mid", "Mid")),
            balances = listOf(
                BalanceRow("small", 100_00L),
                BalanceRow("big", 900_00L),
                BalanceRow("mid", 500_00L),
            ),
            reminders = emptyList(),
            selected = ReminderSegment.ALL,
            today = today,
        )
        assertThat(state.rows.map { it.name }).containsExactly("Big", "Mid", "Small").inOrder()
    }

    @Test
    fun `a pending date wins over an older done date`() {
        val today = LocalDate.of(2026, 11, 30).toEpochDay()
        val state = buildRemindersState(
            parties = listOf(party("p", "Anita")),
            balances = listOf(BalanceRow("p", 300_00L)),
            reminders = listOf(
                reminder("old", "p", today - 10, ReminderStatus.DONE),
                reminder("fresh", "p", today + 2),
            ),
            selected = ReminderSegment.ALL,
            today = today,
        )
        val row = state.rows.single()
        assertThat(row.reminderId).isEqualTo("fresh")
        assertThat(row.hasDueDate).isTrue()
        assertThat(row.done).isFalse()
    }

    private fun instant(year: Int, month: Int, day: Int, hour: Int, minute: Int): Long =
        LocalDate.of(year, month, day)
            .atTime(hour, minute)
            .atZone(ZoneId.of("UTC"))
            .toInstant().toEpochMilli()

    private fun party(id: String, name: String) = Party(
        id = id,
        name = name,
        phone = "9820451209",
        type = PartyType.CUSTOMER,
        note = null,
        isDeleted = id == "gone",
        createdAt = 0L,
        updatedAt = 0L,
    )

    private fun reminder(
        id: String,
        partyId: String,
        dueDate: Long,
        status: ReminderStatus = ReminderStatus.PENDING,
    ) = ReminderEntity(
        id = id,
        partyId = partyId,
        dueDate = dueDate,
        message = null,
        status = status,
        createdAt = 0L,
    )
}
