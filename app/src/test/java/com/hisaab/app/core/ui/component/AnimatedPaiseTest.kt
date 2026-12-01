package com.hisaab.app.core.ui.component

import com.google.common.truth.Truth.assertThat
import org.junit.Test

/** The hero must never show a wrong paise because a Float lost a unit. */
class AnimatedPaiseTest {

    @Test
    fun `a value just above the float exact range stays exact`() {
        assertThat(interpolatePaise(0L, 16_777_217L, 1_000_000L)).isEqualTo(16_777_217L)
    }

    @Test
    fun `midpoint of an odd paise amount is exact`() {
        assertThat(interpolatePaise(0L, 1_001L, 500_000L)).isEqualTo(500L)
    }

    @Test
    fun `huge amounts do not overflow`() {
        assertThat(interpolatePaise(0L, Long.MAX_VALUE, 999_999L)).isGreaterThan(0L)
        // Near the start of a downward animation the value is still huge, but not exactly MAX.
        assertThat(interpolatePaise(Long.MAX_VALUE, 0L, 1L)).isLessThan(Long.MAX_VALUE)
        assertThat(interpolatePaise(Long.MAX_VALUE, 0L, 1L)).isGreaterThan(0L)
    }

    @Test
    fun `endpoints snap exactly`() {
        assertThat(interpolatePaise(500L, 900L, 0L)).isEqualTo(500L)
        assertThat(interpolatePaise(500L, 900L, 1_000_000L)).isEqualTo(900L)
    }
}
