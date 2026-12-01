package com.hisaab.app.feature.parties

import com.google.common.truth.Truth.assertThat
import com.hisaab.app.domain.model.PartySummary
import com.hisaab.app.domain.model.PartyType
import org.junit.Test

class DuplicatePhoneTest {

    private fun party(id: String, phone: String?) = PartySummary(
        partyId = id,
        name = id,
        phone = phone,
        type = PartyType.CUSTOMER,
        netPaise = 0L,
        updatedAt = 0L,
    )

    @Test
    fun `exact phone match is a duplicate`() {
        assertThat(
            DuplicatePhoneDetector.isDuplicate("9876543210", null, listOf(party("a", "9876543210"))),
        ).isTrue()
    }

    @Test
    fun `formatting differences are ignored`() {
        assertThat(
            DuplicatePhoneDetector.isDuplicate("+91 98765-43210", null, listOf(party("a", "9876543210"))),
        ).isTrue()
        assertThat(
            DuplicatePhoneDetector.isDuplicate("09876543210", null, listOf(party("a", "9876543210"))),
        ).isTrue()
    }

    @Test
    fun `editing the same party does not flag itself`() {
        assertThat(
            DuplicatePhoneDetector.isDuplicate("9876543210", "a", listOf(party("a", "9876543210"))),
        ).isFalse()
    }

    @Test
    fun `blank phone is never a duplicate`() {
        assertThat(DuplicatePhoneDetector.isDuplicate("", null, listOf(party("a", "")))).isFalse()
        assertThat(DuplicatePhoneDetector.isDuplicate(null, null, listOf(party("a", "9876543210")))).isFalse()
    }

    @Test
    fun `different phone is not a duplicate`() {
        assertThat(
            DuplicatePhoneDetector.isDuplicate("9999999999", null, listOf(party("a", "9876543210"))),
        ).isFalse()
    }
}
