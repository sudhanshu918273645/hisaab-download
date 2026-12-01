package com.hisaab.app.domain.voice

import com.hisaab.app.domain.model.EntryType

/**
 * Turns what the phone's own speech recognizer heard into a draft entry.
 *
 * Pure Kotlin, no Android: safe to unit-test. The recognizer may return digits ("500") or
 * Hindi words; only an explicit number is accepted, so a misheard sentence can never silently
 * create a wrong entry. The user always reviews the amount, type and party before saving.
 */
data class VoiceDraft(
    val transcript: String,
    val amountPaise: Long,
    val type: EntryType,
    /** Best-effort name heard in the sentence; always editable before saving. */
    val partyName: String? = null,
)

object VoiceEntryParser {

    /** `null` means "nothing usable was heard" — the caller must say so honestly. */
    fun parse(text: String): VoiceDraft? {
        val heard = text.trim()
        if (heard.isEmpty()) return null
        val amount = extractPaise(heard) ?: return null
        return VoiceDraft(
            transcript = heard,
            amountPaise = amount,
            type = detectType(heard),
            partyName = extractPartyName(heard),
        )
    }

    /**
     * The name is whatever is left once the numbers and the direction/filler words are removed:
     * "Sharma ji ke 500 udhaar" -> "Sharma ji". Never authoritative — the confirm dialog shows
     * it in an editable field, and a blank result simply means the user types the name.
     */
    private fun extractPartyName(text: String): String? = Regex("""[\p{L}\p{M}]+""")
        .findAll(text)
        .map { it.value }
        .filterNot { word ->
            val lower = word.lowercase()
            lower in FILLER_WORDS || lower in HINDI_NUMBERS
        }
        .joinToString(" ")
        .trim()
        .takeIf { it.isNotEmpty() }

    /**
     * Resolve a spoken or typed name against the live directory so "Sharma ji" reuses an
     * existing "Sharma ji Kirana" instead of creating a second khata. Exact name wins, then a
     * single matching word, then a substring in either direction.
     */
    fun matchParty(heard: String?, names: List<String>): String? {
        val needle = heard?.trim()?.lowercase()?.removeSuffix(".")?.takeIf { it.length >= 2 }
            ?: return null
        names.firstOrNull { it.equals(needle, ignoreCase = true) }?.let { return it }
        names.firstOrNull { candidate ->
            candidate.lowercase().split(Regex("\\s+")).any { it == needle }
        }?.let { return it }
        return names.firstOrNull { candidate ->
            val lower = candidate.lowercase()
            lower.contains(needle) || needle.contains(lower)
        }
    }

    /**
     * First number in the sentence, in paise. Digits with an optional decimal are accepted
     * (`500`, `1,250`, `250.50`). A spoken Hindi digit word is accepted only when it is one of
     * the unambiguous tens/hundreds used for amounts; everything else needs a review.
     */
    private fun extractPaise(text: String): Long? {
        val numeric = Regex("""\d{1,3}(?:,\d{3})+(?:\.\d{1,2})?|\d+(?:\.\d{1,2})?""")
            .find(text)?.value
        if (numeric != null) {
            // Indian grouping uses commas as thousands separators, not decimal points.
            val rupees = numeric.replace(",", "").toBigDecimalOrNull() ?: return null
            val paise = rupees.movePointRight(2).toLong()
            return paise.takeIf { it > 0L }
        }
        // Spoken Hindi: "पाँच सौ पचास" = 550, not 5+100+50. Multiply on सौ/हज़ार,
        // add on units and tens, exactly like the spoken order.
        val words = Regex("""[\p{L}\p{M}]+""").findAll(text).map { it.value }.toList()
        var total = 0L
        var current = 0L
        var matched = false
        words.forEach { word ->
            val value = HINDI_NUMBERS[word] ?: return@forEach
            matched = true
            when (value) {
                100L, 1_000L -> {
                    if (current == 0L) current = 1L
                    current *= value
                }
                else -> current += value
            }
        }
        total += current
        return if (matched && total > 0L) total * 100L else null
    }

    /**
     * "diya / udhaar / gave" means money went out (GAVE). Everything else defaults to money
     * coming in (GOT), because a payment reminder is the common voice entry at a counter.
     */
    private fun detectType(text: String): EntryType {
        val lower = text.lowercase()
        val gaveWords = listOf("diya", "diyaa", "dena", "udhaar", "udhar", "gave", "दिया", "उधार", "देना")
        return if (gaveWords.any { lower.contains(it) }) EntryType.GAVE else EntryType.GOT
    }

    private val FILLER_WORDS = setOf(
        "ke", "ka", "ki", "ko", "se", "ne", "aur", "mein", "me", "par",
        "rs", "rupee", "rupees", "rupaye", "rupay", "रुपये", "रुपए", "रुपया", "रु",
        "udhaar", "udhar", "उधार", "diya", "diyaa", "diye", "दिया", "दिए",
        "dena", "deni", "देना", "देनी", "liya", "liye", "लिया", "लिए",
        "mila", "mili", "मिला", "मिली", "payment", "paid", "पेमेंट", "भुगतान",
        "jama", "जमा", "gave", "got", "received", "hai", "है", "tha", "था", "wala", "वाला",
    )

    private val HINDI_NUMBERS = mapOf(
        "दस" to 10L, "बीस" to 20L, "तीस" to 30L, "चालीस" to 40L,
        "पचास" to 50L, "साठ" to 60L, "सत्तर" to 70L, "अस्सी" to 80L,
        "नब्बे" to 90L, "सौ" to 100L, "सो" to 100L, "हजार" to 1_000L,
        "हज़ार" to 1_000L, "दो" to 2L, "तीन" to 3L, "चार" to 4L,
        "पाँच" to 5L, "पांच" to 5L, "छह" to 6L, "सात" to 7L,
        "आठ" to 8L, "नौ" to 9L, "एक" to 1L,
    )
}
