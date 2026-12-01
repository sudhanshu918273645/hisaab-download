package com.hisaab.app.core.ui.component

import com.google.common.truth.Truth.assertThat
import com.hisaab.app.core.ui.theme.DarkHisaabColors
import com.hisaab.app.core.ui.theme.LightHisaabColors
import org.junit.Test

/**
 * Regression for the entry-row colour bug: the badge glyph, the amount and the sign used to
 * disagree. Owner-approved DECISION D1 (docs/HISAAB_UI_MASTER_SKILL.md §4.5):
 * GOT "Paisa mila" => green/lena, arrow ↙ into the tray, positive sign;
 * GAVE "Udhaar diya" => red/dena, arrow ↗ out of the tray, negative sign.
 */
class EntryRowVisualTest {

    @Test
    fun `GOT uses green for badge glyph, amount and sign in light theme`() {
        val visual = entryRowVisual(isGave = false)
        val palette = LightHisaabColors

        assertThat(visual.role).isEqualTo(MoneyRole.CREDIT)
        assertThat(visual.ink(palette)).isEqualTo(palette.lena)
        assertThat(visual.amountColor(palette)).isEqualTo(visual.ink(palette))
        assertThat(visual.signedAmount(50_000L)).isGreaterThan(0L)
    }

    @Test
    fun `GAVE uses red for badge glyph, amount and sign in light theme`() {
        val visual = entryRowVisual(isGave = true)
        val palette = LightHisaabColors

        assertThat(visual.role).isEqualTo(MoneyRole.DEBIT)
        assertThat(visual.ink(palette)).isEqualTo(palette.dena)
        assertThat(visual.amountColor(palette)).isEqualTo(visual.ink(palette))
        assertThat(visual.signedAmount(50_000L)).isLessThan(0L)
    }

    @Test
    fun `icon colour equals amount colour in dark theme too`() {
        val palette = DarkHisaabColors
        listOf(true, false).forEach { gave ->
            val visual = entryRowVisual(isGave = gave)
            val expected = if (gave) palette.dena else palette.lena
            assertThat(visual.ink(palette)).isEqualTo(expected)
            assertThat(visual.amountColor(palette)).isEqualTo(visual.ink(palette))
        }
    }

    @Test
    fun `badge container matches the direction`() {
        val palette = LightHisaabColors
        assertThat(entryRowVisual(false).badgeContainer(palette)).isEqualTo(palette.lenaSoft)
        assertThat(entryRowVisual(true).badgeContainer(palette)).isEqualTo(palette.denaSoft)
    }

    @Test
    fun `glyph direction is stable`() {
        assertThat(entryRowVisual(false).glyph).isEqualTo("\u2199") // ↙ money in
        assertThat(entryRowVisual(true).glyph).isEqualTo("\u2197") // ↗ money out
    }
}
