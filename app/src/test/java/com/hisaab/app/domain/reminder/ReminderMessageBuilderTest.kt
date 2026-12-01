package com.hisaab.app.domain.reminder

import com.google.common.truth.Truth.assertThat
import org.junit.Test

/**
 * The reminder message is the one thing the shopkeeper actually reads before paying
 * respect to a customer — a wrong amount or a doubled ₹ symbol is a trust break.
 */
class ReminderMessageBuilderTest {

    private val shop = "Sharma Traders"
    private val anita = "Anita"
    private val fiveThousand = 500_000L // ₹5,000

    // region full substitution

    @Test
    fun `substitutes every placeholder in the Hindi default template`() {
        val out = ReminderMessageBuilder.render(
            ReminderMessageBuilder.DEFAULT_HI, anita, fiveThousand, shop,
        )
        assertThat(out).isEqualTo(
            "नमस्ते Anita जी, याद दिलाने के लिए: आपका ₹5,000 बाकी है। " +
                "सुविधा अनुसार भेज दीजिए। धन्यवाद, Sharma Traders",
        )
    }

    @Test
    fun `substitutes every placeholder in the English default template`() {
        val out = ReminderMessageBuilder.render(
            ReminderMessageBuilder.DEFAULT_EN, anita, fiveThousand, shop,
        )
        assertThat(out).isEqualTo(
            "Hello Anita, a gentle reminder that ₹5,000 is pending. " +
                "Kindly pay when convenient. Thank you, Sharma Traders",
        )
    }

    @Test
    fun `default templates ship all three placeholders`() {
        listOf(ReminderMessageBuilder.DEFAULT_HI, ReminderMessageBuilder.DEFAULT_EN).forEach {
            assertThat(it).contains(ReminderMessageBuilder.PLACEHOLDER_NAME)
            assertThat(it).contains(ReminderMessageBuilder.PLACEHOLDER_AMOUNT)
            assertThat(it).contains(ReminderMessageBuilder.PLACEHOLDER_SHOP)
        }
    }

    // endregion

    // region amount

    @Test
    fun `amount is grouped and never carries a double rupee symbol`() {
        val out = ReminderMessageBuilder.render(
            ReminderMessageBuilder.DEFAULT_EN, anita, fiveThousand, shop,
        )
        assertThat(out).contains("₹5,000")
        assertThat(out).doesNotContain("₹₹")
        assertThat(out.count { it == '₹' }).isEqualTo(1)
    }

    @Test
    fun `keeps paise in the message when they exist`() {
        val out = ReminderMessageBuilder.render(
            ReminderMessageBuilder.DEFAULT_EN, anita, 500_50L, shop,
        )
        assertThat(out).contains("₹500.50")
        assertThat(out).doesNotContain("₹₹")
    }

    // endregion

    // region missing / odd placeholders

    @Test
    fun `template missing the shop placeholder still renders name and amount`() {
        val out = ReminderMessageBuilder.render(
            "{name} ji, ₹{amount} baaki hai.", anita, fiveThousand, shop,
        )
        assertThat(out).isEqualTo("Anita ji, ₹5,000 baaki hai.")
        assertThat(out).doesNotContain("{")
    }

    @Test
    fun `template with no placeholders at all is returned untouched`() {
        val out = ReminderMessageBuilder.render(
            "Please pay up.", anita, fiveThousand, shop,
        )
        assertThat(out).isEqualTo("Please pay up.")
    }

    // endregion

    // region literal replacement

    @Test
    fun `party name with regex and dollar characters is inserted literally`() {
        val tricky = "A\$B (x) .*+? ^[]{} | \\ end"
        val out = ReminderMessageBuilder.render(
            "{name} owes ₹{amount} — {shop}", tricky, fiveThousand, shop,
        )
        assertThat(out).isEqualTo("A\$B (x) .*+? ^[]{} | \\ end owes ₹5,000 — Sharma Traders")
        // A regex replace would throw or mangle `$B`, `(x)`, `.*+?` and the backslash.
        assertThat(out).doesNotContain("{name}")
    }

    // endregion

    // region shouldRemind

    @Test
    fun `shouldRemind is false for settled and money-we-owe balances`() {
        assertThat(ReminderMessageBuilder.shouldRemind(0L)).isFalse()
        assertThat(ReminderMessageBuilder.shouldRemind(-1L)).isFalse()
        assertThat(ReminderMessageBuilder.shouldRemind(-500_000L)).isFalse()
        assertThat(ReminderMessageBuilder.shouldRemind(Long.MIN_VALUE)).isFalse()
    }

    @Test
    fun `shouldRemind is true only for a positive balance`() {
        assertThat(ReminderMessageBuilder.shouldRemind(1L)).isTrue()
        assertThat(ReminderMessageBuilder.shouldRemind(fiveThousand)).isTrue()
    }

    // endregion

    // region defensive rendering

    @Test
    fun `render never prints a negative amount even if it is called on a negative balance`() {
        val out = ReminderMessageBuilder.render(
            ReminderMessageBuilder.DEFAULT_EN, anita, -fiveThousand, shop,
        )
        assertThat(out).contains("₹5,000")
        assertThat(out).doesNotContain("-")
        assertThat(out).doesNotContain("\u2212") // true minus
    }

    // endregion
}
