package com.hisaab.app.core.ui.component

import com.google.common.truth.Truth.assertThat
import org.junit.Test

/**
 * [applyKey] is the whole brain of the amount pad, so it is tested without Compose.
 */
class NumpadKeyTest {

    @Test
    fun `typing digits appends`() {
        assertThat(applyKey("", "1")).isEqualTo("1")
        assertThat(applyKey("1", "2")).isEqualTo("12")
        assertThat(applyKey("12", "5")).isEqualTo("125")
    }

    @Test
    fun `leading zero collapses`() {
        assertThat(applyKey("0", "5")).isEqualTo("5")
        assertThat(applyKey("0", "0")).isEqualTo("0")
    }

    @Test
    fun `double zero is ignored on an empty or zero amount`() {
        assertThat(applyKey("", "00")).isEqualTo("")
        assertThat(applyKey("0", "00")).isEqualTo("0")
    }

    @Test
    fun `double zero appends two digits`() {
        assertThat(applyKey("5", "00")).isEqualTo("500")
        assertThat(applyKey("12", "00")).isEqualTo("1200")
    }

    @Test
    fun `backspace removes the last digit and survives empty`() {
        assertThat(applyKey("125", "\u232B")).isEqualTo("12")
        assertThat(applyKey("1", "\u232B")).isEqualTo("")
        assertThat(applyKey("", "\u232B")).isEqualTo("")
    }

    @Test
    fun `amount is capped at nine digits`() {
        var value = ""
        repeat(12) { value = applyKey(value, "9") }
        assertThat(value).isEqualTo("999999999")
        assertThat(value.length).isEqualTo(9)
    }

    @Test
    fun `cap also applies to double zero`() {
        assertThat(applyKey("99999999", "00")).isEqualTo("999999990")
        assertThat(applyKey("999999999", "00")).isEqualTo("999999999")
    }
}
