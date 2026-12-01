package com.hisaab.app.feature.parties

import com.hisaab.app.domain.model.PartySummary

/**
 * Warns before saving a second party with the same phone number — a very common mistake when
 * a shopkeeper re-adds a customer who already has a khata.
 */
object DuplicatePhoneDetector {

    fun isDuplicate(
        candidatePhone: String?,
        candidateId: String?,
        existing: List<PartySummary>,
    ): Boolean {
        val normalized = normalize(candidatePhone) ?: return false
        return existing.any { party ->
            party.partyId != candidateId && normalize(party.phone) == normalized
        }
    }

    /** Digits only; keeps the last 10 so `+91 98765-43210` and `9876543210` match. */
    private fun normalize(phone: String?): String? {
        val digits = phone?.filter { it.isDigit() }?.trimStart('0') ?: return null
        if (digits.isBlank()) return null
        return if (digits.length > 10) digits.takeLast(10) else digits
    }
}
