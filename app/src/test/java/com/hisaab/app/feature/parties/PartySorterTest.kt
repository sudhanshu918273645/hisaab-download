package com.hisaab.app.feature.parties

import com.google.common.truth.Truth.assertThat
import com.hisaab.app.domain.model.PartySummary
import com.hisaab.app.domain.model.PartyType
import org.junit.Test

class PartySorterTest {

    private fun party(
        id: String,
        name: String,
        net: Long,
        updated: Long = 0L,
    ) = PartySummary(
        partyId = id,
        name = name,
        phone = null,
        type = PartyType.CUSTOMER,
        netPaise = net,
        updatedAt = updated,
    )

    @Test
    fun `most due sorts by the largest outstanding amount first`() {
        val list = listOf(
            party("a", "Amit", 10_000L),
            party("b", "Bhaurao", 50_000L),
            party("c", "Chanda", -20_000L),
            party("d", "Dev", 0L),
        )
        assertThat(PartySorter.sort(list, PartySortOption.MOST_DUE).map { it.partyId })
            .containsExactly("b", "c", "a", "d")
            .inOrder()
    }

    @Test
    fun `latest sorts by last edit descending`() {
        val list = listOf(
            party("a", "Amit", 1L, updated = 100L),
            party("b", "Bhaurao", 2L, updated = 300L),
            party("c", "Chanda", 3L, updated = 200L),
        )
        assertThat(PartySorter.sort(list, PartySortOption.LATEST).map { it.partyId })
            .containsExactly("b", "c", "a")
            .inOrder()
    }

    @Test
    fun `name sorts alphabetically ignoring case`() {
        val list = listOf(
            party("a", "ramesh", 1L),
            party("b", "Anita", 2L),
            party("c", "बबीता", 3L),
        )
        assertThat(PartySorter.sort(list, PartySortOption.NAME).map { it.partyId })
            .containsExactly("b", "a", "c")
            .inOrder()
    }

    @Test
    fun `sorting does not mutate the input list`() {
        val list = listOf(party("a", "A", 1L), party("b", "B", 2L))
        PartySorter.sort(list, PartySortOption.MOST_DUE)
        assertThat(list.map { it.partyId }).containsExactly("a", "b").inOrder()
    }
}
