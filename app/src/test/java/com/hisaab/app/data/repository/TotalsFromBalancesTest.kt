package com.hisaab.app.data.repository

import com.hisaab.app.data.db.dao.BalanceRow
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class TotalsFromBalancesTest {

    @Test
    fun `a payment reduces the amount still to receive`() {
        // ₹10,000 given, ₹5,000 received in the same party → one net balance of ₹5,000.
        val totals = totalsFromBalances(listOf(BalanceRow("p1", 500_00L)))
        assertThat(totals.lenaPaise).isEqualTo(500_00L)
        assertThat(totals.denaPaise).isEqualTo(0L)
    }

    @Test
    fun `positive and negative party balances are folded separately`() {
        val totals = totalsFromBalances(
            listOf(
                BalanceRow("a", 1_000_00L),
                BalanceRow("b", -300_00L),
                BalanceRow("c", 0L),
            ),
        )
        assertThat(totals.lenaPaise).isEqualTo(1_000_00L)
        assertThat(totals.denaPaise).isEqualTo(300_00L)
    }
}
