package com.hisaab.app.core.util

import com.google.common.truth.Truth.assertThat
import org.junit.Test

/**
 * Money is the one thing in this app that must never be wrong. Every case below is a real
 * shape a shopkeeper will type or read.
 */
class MoneyFormatTest {

    // region groupIndian

    @Test
    fun `groups nothing below a thousand`() {
        assertThat(MoneyFormat.groupIndian("0")).isEqualTo("0")
        assertThat(MoneyFormat.groupIndian("7")).isEqualTo("7")
        assertThat(MoneyFormat.groupIndian("999")).isEqualTo("999")
    }

    @Test
    fun `groups thousands with indian placement`() {
        assertThat(MoneyFormat.groupIndian("1000")).isEqualTo("1,000")
        assertThat(MoneyFormat.groupIndian("15000")).isEqualTo("15,000")
        assertThat(MoneyFormat.groupIndian("99999")).isEqualTo("99,999")
    }

    @Test
    fun `groups lakhs and crores`() {
        assertThat(MoneyFormat.groupIndian("100000")).isEqualTo("1,00,000")
        assertThat(MoneyFormat.groupIndian("125000")).isEqualTo("1,25,000")
        assertThat(MoneyFormat.groupIndian("10000000")).isEqualTo("1,00,00,000")
        assertThat(MoneyFormat.groupIndian("123456789")).isEqualTo("12,34,56,789")
    }

    // endregion

    // region format

    @Test
    fun `formats zero`() {
        assertThat(MoneyFormat.format(0L)).isEqualTo("\u20B90")
    }

    @Test
    fun `formats whole rupees without decimals`() {
        assertThat(MoneyFormat.format(50_000L)).isEqualTo("\u20B9500")
        assertThat(MoneyFormat.format(12_500_000L)).isEqualTo("\u20B91,25,000")
    }

    @Test
    fun `shows paise only when they exist`() {
        assertThat(MoneyFormat.format(50_050L)).isEqualTo("\u20B9500.50")
        assertThat(MoneyFormat.format(50_005L)).isEqualTo("\u20B9500.05")
    }

    @Test
    fun `alwaysShowPaise keeps trailing zeros`() {
        assertThat(MoneyFormat.format(50_000L, alwaysShowPaise = true)).isEqualTo("\u20B9500.00")
    }

    @Test
    fun `negative uses a true minus sign`() {
        assertThat(MoneyFormat.format(-50_000L)).isEqualTo("\u2212\u20B9500")
    }

    @Test
    fun `signed adds plus for positive and keeps zero bare`() {
        assertThat(MoneyFormat.signed(50_000L)).isEqualTo("+\u20B9500")
        assertThat(MoneyFormat.signed(-50_000L)).isEqualTo("\u2212\u20B9500")
        assertThat(MoneyFormat.signed(0L)).isEqualTo("\u20B90")
    }

    @Test
    fun `can omit the rupee symbol`() {
        assertThat(MoneyFormat.format(50_000L, withSymbol = false)).isEqualTo("500")
    }

    // endregion

    // region parse

    @Test
    fun `parses plain digits`() {
        assertThat(MoneyFormat.parseRupeesToPaise("125000")).isEqualTo(12_500_000L)
        assertThat(MoneyFormat.parseRupeesToPaise("500")).isEqualTo(50_000L)
    }

    @Test
    fun `parses indian grouping and symbol`() {
        assertThat(MoneyFormat.parseRupeesToPaise("1,25,000")).isEqualTo(12_500_000L)
        assertThat(MoneyFormat.parseRupeesToPaise("\u20B9125000")).isEqualTo(12_500_000L)
        assertThat(MoneyFormat.parseRupeesToPaise(" \u20B9 1,25,000 ")).isEqualTo(12_500_000L)
    }

    @Test
    fun `parses paise and signs`() {
        assertThat(MoneyFormat.parseRupeesToPaise("500.50")).isEqualTo(50_050L)
        assertThat(MoneyFormat.parseRupeesToPaise("500.5")).isEqualTo(50_050L)
        assertThat(MoneyFormat.parseRupeesToPaise("-500")).isEqualTo(-50_000L)
        assertThat(MoneyFormat.parseRupeesToPaise("+500")).isEqualTo(50_000L)
    }

    @Test
    fun `rejects ambiguous or invalid input`() {
        assertThat(MoneyFormat.parseRupeesToPaise("")).isNull()
        assertThat(MoneyFormat.parseRupeesToPaise("   ")).isNull()
        assertThat(MoneyFormat.parseRupeesToPaise("abc")).isNull()
        assertThat(MoneyFormat.parseRupeesToPaise("12.34.56")).isNull()
        assertThat(MoneyFormat.parseRupeesToPaise("1.234")).isNull()
        assertThat(MoneyFormat.parseRupeesToPaise("12a")).isNull()
    }

    @Test
    fun `rejects values that would overflow paise`() {
        assertThat(MoneyFormat.parseRupeesToPaise("99999999999999999999")).isNull()
    }

    // endregion

    // region round trip

    @Test
    fun `format then parse returns the original amount`() {
        val samples = listOf(0L, 1L, 99L, 100L, 50_000L, 50_050L, 12_500_000L, 999_999_999L)
        samples.forEach { paise ->
            val text = MoneyFormat.format(paise, withSymbol = false)
            assertThat(MoneyFormat.parseRupeesToPaise(text)).isEqualTo(paise)
        }
    }

    // endregion
}
