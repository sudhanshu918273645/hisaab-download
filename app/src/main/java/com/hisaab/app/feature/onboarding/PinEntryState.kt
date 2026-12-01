package com.hisaab.app.feature.onboarding

import com.hisaab.app.core.security.PinHasher

/** Pure state for the PIN keypad. Kept out of Compose so it can be tested on the JVM. */
data class PinEntryState(val digits: String = "") {

    val isSubmittable: Boolean
        get() = digits.length == PinHasher.PIN_LENGTH && digits.all { it.isDigit() }

    fun press(digit: Char): PinEntryState = when {
        !digit.isDigit() -> this
        digits.length >= MAX -> this
        else -> copy(digits = digits + digit)
    }

    fun backspace(): PinEntryState = if (digits.isEmpty()) this else copy(digits = digits.dropLast(1))

    fun clear(): PinEntryState = PinEntryState()

    private companion object {
        const val MAX = PinHasher.PIN_LENGTH
    }
}

object PinSetup {
    fun confirmMatches(pin: String, confirm: String): Boolean =
        pin == confirm && pin.length == PinHasher.PIN_LENGTH && pin.all { it.isDigit() }
}
