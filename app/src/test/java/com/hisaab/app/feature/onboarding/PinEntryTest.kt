package com.hisaab.app.feature.onboarding

import com.google.common.truth.Truth.assertThat
import org.junit.Test

/** The PIN pad is a tiny state machine; test it without any Android view. */
class PinEntryTest {

    @Test
    fun `digits append in order`() {
        var s = PinEntryState()
        s = s.press('1').press('2').press('3').press('4').press('5').press('6')
        assertThat(s.digits).isEqualTo("123456")
    }

    @Test
    fun `cap is six digits`() {
        var s = PinEntryState()
        repeat(9) { s = s.press('9') }
        assertThat(s.digits).isEqualTo("999999")
        assertThat(s.digits.length).isEqualTo(6)
    }

    @Test
    fun `backspace removes one digit and survives empty`() {
        val s = PinEntryState("123")
        assertThat(s.backspace().digits).isEqualTo("12")
        assertThat(PinEntryState().backspace().digits).isEmpty()
    }

    @Test
    fun `only six digit pins can be submitted`() {
        assertThat(PinEntryState("123").isSubmittable).isFalse()
        assertThat(PinEntryState("1234").isSubmittable).isFalse()
        assertThat(PinEntryState("12345").isSubmittable).isFalse()
        assertThat(PinEntryState("123456").isSubmittable).isTrue()
        assertThat(PinEntryState("1234567").isSubmittable).isFalse()
    }

    @Test
    fun `confirm matches only the identical six digit pin`() {
        assertThat(PinSetup.confirmMatches("123456", "123456")).isTrue()
        assertThat(PinSetup.confirmMatches("123456", "654321")).isFalse()
        assertThat(PinSetup.confirmMatches("1234", "1234")).isFalse()
        assertThat(PinSetup.confirmMatches("123", "123")).isFalse()
    }
}
