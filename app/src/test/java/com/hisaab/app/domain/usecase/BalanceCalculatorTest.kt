package com.hisaab.app.domain.usecase

import com.google.common.truth.Truth.assertThat
import org.junit.Test

/** Balance is the one number a shopkeeper trusts with his livelihood. Cover every shape. */
class BalanceCalculatorTest {

    private fun entry(
        amount: Long,
        gave: Boolean = true,
        deleted: Boolean = false,
        id: String = "e",
    ) = com.hisaab.app.domain.model.LedgerEntry(
        id = id,
        partyId = "p1",
        amountPaise = amount,
        type = if (gave) com.hisaab.app.domain.model.EntryType.GAVE
        else com.hisaab.app.domain.model.EntryType.GOT,
        note = null,
        entryDate = 0L,
        photoFile = null,
        createdAt = 0L,
        isDeleted = deleted,
    )

    // region contribution / apply

    @Test
    fun `GAVE is positive and GOT is negative`() {
        assertThat(BalanceCalculator.contribution(com.hisaab.app.domain.model.EntryType.GAVE, 500L))
            .isEqualTo(500L)
        assertThat(BalanceCalculator.contribution(com.hisaab.app.domain.model.EntryType.GOT, 500L))
            .isEqualTo(-500L)
    }

    @Test
    fun `apply moves the balance in the right direction`() {
        assertThat(BalanceCalculator.apply(1_000L, com.hisaab.app.domain.model.EntryType.GAVE, 500L))
            .isEqualTo(1_500L)
        assertThat(BalanceCalculator.apply(1_000L, com.hisaab.app.domain.model.EntryType.GOT, 500L))
            .isEqualTo(500L)
    }

    // endregion

    // region net

    @Test
    fun `empty khata is zero`() {
        assertThat(BalanceCalculator.net(emptyList())).isEqualTo(0L)
    }

    @Test
    fun `single gave entry means the shop is owed money`() {
        assertThat(BalanceCalculator.net(listOf(entry(50_000L)))).isEqualTo(50_000L)
    }

    @Test
    fun `single got entry means the shop owes money`() {
        assertThat(BalanceCalculator.net(listOf(entry(50_000L, gave = false)))).isEqualTo(-50_000L)
    }

    @Test
    fun `mixed entries net correctly`() {
        val entries = listOf(
            entry(12_500_000L), // ₹1,25,000
            entry(2_000_000L, gave = false), // ₹20,000
            entry(500_000L), // ₹5,000
        )
        // 1,25,000 − 20,000 + 5,000 = ₹1,10,000
        assertThat(BalanceCalculator.net(entries)).isEqualTo(11_000_000L)
    }

    @Test
    fun `equal gave and got settle to zero`() {
        assertThat(BalanceCalculator.net(listOf(entry(10_000L), entry(10_000L, gave = false))))
            .isEqualTo(0L)
    }

    @Test
    fun `soft deleted entries never affect the balance`() {
        val entries = listOf(
            entry(10_000L, deleted = true),
            entry(5_000L),
            entry(9_000L, gave = false, deleted = true),
        )
        assertThat(BalanceCalculator.net(entries)).isEqualTo(5_000L)
    }

    @Test
    fun `restoring a deleted entry changes the balance again`() {
        val deleted = listOf(entry(10_000L, deleted = true), entry(5_000L))
        val restored = listOf(entry(10_000L, deleted = false), entry(5_000L))
        assertThat(BalanceCalculator.net(deleted)).isEqualTo(5_000L)
        assertThat(BalanceCalculator.net(restored)).isEqualTo(15_000L)
    }

    // endregion

    // region running balance

    @Test
    fun `running balance follows chronological order`() {
        val entries = listOf(
            entry(10_000L, id = "1"),
            entry(3_000L, gave = false, id = "2"),
            entry(2_000L, id = "3"),
        )
        val lines = BalanceCalculator.runningBalance(entries)
        assertThat(lines.map { it.runningBalancePaise }).containsExactly(10_000L, 7_000L, 9_000L).inOrder()
    }

    @Test
    fun `deleted row keeps the previous balance instead of jumping`() {
        val entries = listOf(
            entry(10_000L, id = "1"),
            entry(99_999L, deleted = true, id = "2"),
            entry(2_000L, id = "3"),
        )
        val lines = BalanceCalculator.runningBalance(entries)
        assertThat(lines.map { it.runningBalancePaise }).containsExactly(10_000L, 10_000L, 12_000L).inOrder()
    }

    @Test
    fun `opening balance is carried into the first row`() {
        val lines = BalanceCalculator.runningBalance(listOf(entry(5_000L)), openingPaise = 1_000L)
        assertThat(lines.single().runningBalancePaise).isEqualTo(6_000L)
    }

    // endregion

    // region kind & magnitude

    @Test
    fun `kind maps the sign to the right Hindi-facing label`() {
        assertThat(BalanceCalculator.kind(1L)).isEqualTo(com.hisaab.app.domain.model.BalanceKind.RECEIVE)
        assertThat(BalanceCalculator.kind(-1L)).isEqualTo(com.hisaab.app.domain.model.BalanceKind.PAY)
        assertThat(BalanceCalculator.kind(0L)).isEqualTo(com.hisaab.app.domain.model.BalanceKind.SETTLED)
    }

    @Test
    fun `magnitude strips the sign but never overflows`() {
        assertThat(BalanceCalculator.magnitude(-50_000L)).isEqualTo(50_000L)
        assertThat(BalanceCalculator.magnitude(Long.MIN_VALUE)).isEqualTo(Long.MAX_VALUE)
    }

    // endregion

    // region totals

    @Test
    fun `totals split gave and got without netting them`() {
        val entries = listOf(entry(10_000L), entry(4_000L, gave = false), entry(1_000L))
        val totals = BalanceCalculator.totals(entries)
        assertThat(totals.lenaPaise).isEqualTo(11_000L)
        assertThat(totals.denaPaise).isEqualTo(4_000L)
    }

    @Test
    fun `totals ignore deleted rows`() {
        val entries = listOf(entry(10_000L), entry(4_000L, gave = false, deleted = true))
        val totals = BalanceCalculator.totals(entries)
        assertThat(totals.lenaPaise).isEqualTo(10_000L)
        assertThat(totals.denaPaise).isEqualTo(0L)
    }
}
