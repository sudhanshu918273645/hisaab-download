package com.hisaab.app.domain.reminder

import com.hisaab.app.core.util.MoneyFormat
import kotlin.math.abs

/**
 * Renders the pre-written reminder message a shopkeeper sends on WhatsApp / SMS.
 *
 * Pure Kotlin — no Android, no database, no resources. The template is user-editable text
 * that already carries its own `₹`, so the amount is formatted **without** the symbol.
 *
 * Every rule here is unit-tested (see `ReminderMessageBuilderTest`).
 */
object ReminderMessageBuilder {

    /** Placeholders understood by [render]. */
    const val PLACEHOLDER_NAME: String = "{name}"
    const val PLACEHOLDER_AMOUNT: String = "{amount}"
    const val PLACEHOLDER_SHOP: String = "{shop}"

    /**
     * Seed templates (MASTER file §2.3). Inserted into the `reminder_template` table on
     * first database creation by a later slice — this object only holds the text.
     */
    val DEFAULT_HI: String =
        "नमस्ते {name} जी, याद दिलाने के लिए: आपका ₹{amount} बाकी है। " +
            "सुविधा अनुसार भेज दीजिए। धन्यवाद, {shop}"

    val DEFAULT_EN: String =
        "Hello {name}, a gentle reminder that ₹{amount} is pending. " +
            "Kindly pay when convenient. Thank you, {shop}"

    /**
     * Fills `{name}`, `{amount}` and `{shop}` in [template].
     *
     * - A placeholder that is not in the template is simply left alone — no crash, no
     *   error. A template missing `{shop}` still gets name and amount.
     * - The amount is the absolute value of [netPaise], because a reminder is only ever
     *   shown for money to collect (see [shouldRemind]).
     * - Replacements are literal (`String.replace(oldValue, newValue)`), never regex, so a
     *   party name like `₹$1.00 {test}` is inserted exactly as typed.
     */
    fun render(template: String, partyName: String, netPaise: Long, shopName: String): String {
        val amount = amountWithoutSymbol(netPaise)
        return template
            .replace(PLACEHOLDER_NAME, partyName)
            .replace(PLACEHOLDER_AMOUNT, amount)
            .replace(PLACEHOLDER_SHOP, shopName)
    }

    /**
     * Gate for the whole reminder flow: only a positive balance is worth chasing.
     * Settled (`0`) or money-we-owe (`< 0`) parties must not open the reminder sheet.
     */
    fun shouldRemind(netPaise: Long): Boolean = netPaise > 0L

    /**
     * Indian-grouped digits with no `₹`, so the template's own symbol is the only one.
     * `500_000L` -> `"5,000"`.
     *
     * [MoneyFormat.format] has a real `withSymbol` parameter, so no `removePrefix` hack is
     * needed. `abs(Long.MIN_VALUE)` would overflow, hence the explicit guard — the same
     * one [MoneyFormat] uses internally.
     */
    private fun amountWithoutSymbol(netPaise: Long): String {
        val magnitude = if (netPaise == Long.MIN_VALUE) Long.MAX_VALUE else abs(netPaise)
        return MoneyFormat.format(magnitude, withSymbol = false)
    }
}
