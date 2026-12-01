package com.hisaab.app.core.util

import kotlin.math.abs
import java.util.Locale

/**
 * The single place in the app that knows about money formatting.
 *
 * Money is always a [Long] count of **paise** (1 rupee = 100 paise). Never `Double`,
 * never `Float` — binary floating point cannot represent 0.10 exactly and balances would
 * drift by a paisa per thousand entries.
 *
 * Display uses a hand-rolled Indian grouper instead of [java.text.NumberFormat] so the
 * output is byte-identical on every OEM and trivially unit-testable:
 * `12500000` paise -> `₹1,25,000`.
 */
object MoneyFormat {

    const val SYMBOL: String = "\u20B9" // ₹
    private const val MINUS: String = "\u2212" // true minus, not hyphen

    /**
     * Groups a digit string in the Indian system: last three digits together, then
     * groups of two. `"125000"` -> `"1,25,000"`.
     */
    fun groupIndian(digits: String): String {
        require(digits.isNotEmpty() && digits.all { it.isDigit() }) {
            "groupIndian expects digits only, got: $digits"
        }
        if (digits.length <= 3) return digits

        val lastThree = digits.takeLast(3)
        var head = digits.dropLast(3)
        val groups = ArrayDeque<String>()
        while (head.length > 2) {
            groups.addFirst(head.takeLast(2))
            head = head.dropLast(2)
        }
        if (head.isNotEmpty()) groups.addFirst(head)
        return groups.joinToString(",") + "," + lastThree
    }

    /**
     * Formats paise for display.
     *
     * @param withSymbol prefix with `₹` (default true)
     * @param showSign render an explicit `+` / `−` (default false)
     * @param alwaysShowPaise keep `.00` even for whole rupees (default false — a khata is
     *   almost always whole rupees, and `.00` is visual noise)
     */
    fun format(
        paise: Long,
        withSymbol: Boolean = true,
        showSign: Boolean = false,
        alwaysShowPaise: Boolean = false,
    ): String {
        val negative = paise < 0
        // abs(Long.MIN_VALUE) overflows, so guard it explicitly.
        val magnitude = if (paise == Long.MIN_VALUE) Long.MAX_VALUE else abs(paise)

        val rupees = magnitude / 100
        val fraction = (magnitude % 100).toInt()

        val body = buildString {
            if (withSymbol) append(SYMBOL)
            append(groupIndian(rupees.toString()))
            if (fraction != 0 || alwaysShowPaise) {
                append('.')
                append(fraction.toString().padStart(2, '0'))
            }
        }

        return when {
            negative -> MINUS + body
            showSign -> "+$body"
            else -> body
        }
    }

    /** `+₹500` / `−₹500` / `₹0`. */
    fun signed(paise: Long): String =
        if (paise == 0L) format(0, withSymbol = true) else format(paise, withSymbol = true, showSign = true)

    /**
     * The design-system spelling of an amount: Indian grouping, a fraction only when the
     * paise are non-zero, and a true minus sign for negative values.
     *
     * `12_500_000L -> "₹1,25,000"`; `50_050L -> "₹500.50"`; `-50_000L -> "−₹500"`.
     * With [withSign] a positive amount gains a leading `+`, which is what the entry
     * arrows and the sign-carrying ledger rows need.
     */
    fun rupees(paise: Long, withSign: Boolean = false): String {
        val magnitude = if (paise == Long.MIN_VALUE) Long.MAX_VALUE else abs(paise)
        val whole = magnitude / 100
        val fraction = (magnitude % 100).toInt()
        val body = buildString {
            append(SYMBOL)
            append(groupIndian(whole.toString()))
            if (fraction != 0) {
                append('.')
                append(fraction.toString().padStart(2, '0'))
            }
        }
        val sign = when {
            paise < 0L -> MINUS
            withSign && paise > 0L -> "+"
            else -> ""
        }
        return sign + body
    }

    /**
     * TalkBack-friendly words for an amount, in the current language.
     *
     * English keeps the grouped digits ("1,250 rupees") because that is how an English
     * screen reader announces money most reliably. Hindi is romanised ("ek hazaar do sau
     * pachaas rupaye") so it reads naturally with either an English or a Hindi voice.
     * Paise are always spoken, never rounded away.
     *
     * Callers inside Compose should pass the locale from `LocalConfiguration.current`
     * so the spoken words follow the app language, not the device default.
     */
    fun spoken(paise: Long, locale: Locale = Locale.getDefault()): String {
        val negative = paise < 0L
        val magnitude = if (paise == Long.MIN_VALUE) Long.MAX_VALUE else abs(paise)
        val whole = magnitude / 100
        val fraction = (magnitude % 100).toInt()
        val hindi = locale.language.equals("hi", ignoreCase = true)

        val body = if (hindi) {
            buildString {
                append(spokenHindiNumber(whole))
                append(if (whole == 1L) " rupaya" else " rupaye")
                if (fraction != 0) {
                    append(" aur ")
                    append(spokenHindiNumber(fraction.toLong()))
                    append(" paise")
                }
            }
        } else {
            buildString {
                append(groupIndian(whole.toString()))
                append(if (whole == 1L) " rupee" else " rupees")
                if (fraction != 0) {
                    append(" and ")
                    append(fraction)
                    append(if (fraction == 1) " paisa" else " paise")
                }
            }
        }
        return (if (negative) "minus " else "") + body
    }

    // region Romanised Hindi number words

    private val HindiOnes = arrayOf(
        "", "ek", "do", "teen", "chaar", "paanch", "chhah", "saat", "aath", "nau",
        "das", "gyarah", "barah", "terah", "chaudah", "pandrah", "solah", "saatrah",
        "atharah", "unnis", "bees",
    )

    private val HindiTens = arrayOf(
        "", "", "bees", "tees", "chaalis", "pachaas", "saath", "sattar", "assi", "naavve",
    )

    /** Common teen numbers are said as one word in Hindi; the rest compose units + tens. */
    private val HindiSpecial = mapOf(
        21 to "ikkees", 22 to "baawis", 23 to "tevees", 24 to "chaubees",
        25 to "pachchees", 26 to "chhabbis", 27 to "sattavees", 28 to "atthaaees",
        29 to "unatees",
    )

    private fun spokenHindiUnder100(n: Int): String = when {
        n == 0 -> ""
        n < HindiOnes.size -> HindiOnes[n]
        n % 10 == 0 -> HindiTens[n / 10]
        else -> HindiSpecial[n] ?: "${HindiOnes[n % 10]} ${HindiTens[n / 10]}"
    }

    private fun spokenHindiNumber(n: Long): String {
        if (n == 0L) return "shoonya"

        val parts = mutableListOf<String>()
        var rest = n
        if (rest >= 10_000_000L) {
            parts += spokenHindiNumber(rest / 10_000_000L) + " crore"
            rest %= 10_000_000L
        }
        val lakh = (rest / 100_000L).toInt()
        if (lakh > 0) {
            parts += "${spokenHindiUnder100(lakh)} lakh"
            rest %= 100_000L
        }
        val hazaar = (rest / 1_000L).toInt()
        if (hazaar > 0) {
            parts += "${spokenHindiUnder100(hazaar)} hazaar"
            rest %= 1_000L
        }
        val last = rest.toInt()
        if (last >= 100) {
            parts += "${HindiOnes[last / 100]} sau"
            val tail = spokenHindiUnder100(last % 100)
            if (tail.isNotEmpty()) parts += tail
        } else if (last > 0) {
            parts += spokenHindiUnder100(last)
        }
        return parts.joinToString(" ")
    }

    // endregion

    /**
     * Parses a user-typed rupee amount into paise.
     *
     * Accepts `1,25,000`, `125000`, `₹125000`, `500.50`, `+500`, `-500`, and a leading or
     * trailing rupee symbol. Returns null for anything ambiguous — callers must show a
     * validation error rather than guessing.
     */
    fun parseRupeesToPaise(raw: String): Long? {
        var text = raw.trim()
        if (text.isEmpty()) return null

        var negative = false
        when (text.first()) {
            '-', '\u2212' -> {
                negative = true
                text = text.substring(1)
            }
            '+' -> text = text.substring(1)
        }

        text = text.filterNot { it == ',' || it == ' ' || it == '\u00A0' || it == SYMBOL.first() }
        if (text.isEmpty()) return null

        if (text.count { it == '.' } > 1) return null
        val dotIndex = text.indexOf('.')
        val wholePart = if (dotIndex >= 0) text.substring(0, dotIndex) else text
        val fractionPart = if (dotIndex >= 0) text.substring(dotIndex + 1) else ""

        if (wholePart.isEmpty() && fractionPart.isEmpty()) return null
        if (!wholePart.all { it.isDigit() }) return null
        if (!fractionPart.all { it.isDigit() }) return null
        if (fractionPart.length > 2) return null

        val whole = (wholePart.ifEmpty { "0" }).toLongOrNull() ?: return null
        // Reject values that would overflow once multiplied into paise.
        if (whole > Long.MAX_VALUE / 100) return null
        val fraction = (fractionPart.padEnd(2, '0')).toLongOrNull() ?: 0L

        val paise = whole * 100 + fraction
        return if (negative) -paise else paise
    }
}
