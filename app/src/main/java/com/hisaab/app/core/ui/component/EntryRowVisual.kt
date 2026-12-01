package com.hisaab.app.core.ui.component

import androidx.compose.ui.graphics.Color
import com.hisaab.app.core.ui.theme.HisaabColors

/**
 * Pure mapping for one ledger row. Kept out of the Composable so the colour rule can be
 * unit-tested: the badge glyph, the amount and the sign MUST all use the same ink.
 *
 * Owner-approved DECISION D1 (docs/HISAAB_UI_MASTER_SKILL.md §4.5), recorded in SPEC.md Q1:
 * GOT "Paisa mila" is CREDIT/lena (money came in, arrow ↙ into the tray);
 * GAVE "Udhaar diya" is DEBIT/dena (money went out, arrow ↗).
 */
internal enum class MoneyRole { CREDIT, DEBIT }

internal data class EntryRowVisual(
    val role: MoneyRole,
    val glyph: String,
) {
    fun badgeContainer(palette: HisaabColors): Color = when (role) {
        MoneyRole.CREDIT -> palette.lenaSoft
        MoneyRole.DEBIT -> palette.denaSoft
    }

    /** Single source of ink for both the badge glyph and the amount text. */
    fun ink(palette: HisaabColors): Color = when (role) {
        MoneyRole.CREDIT -> palette.lena
        MoneyRole.DEBIT -> palette.dena
    }

    fun amountColor(palette: HisaabColors): Color = ink(palette)

    /** Positive for GOT, negative for GAVE — the sign is carried by MoneyFormat. */
    fun signedAmount(amountPaise: Long): Long = when (role) {
        MoneyRole.CREDIT -> amountPaise
        MoneyRole.DEBIT -> -amountPaise
    }
}

internal fun entryRowVisual(isGave: Boolean): EntryRowVisual = EntryRowVisual(
    role = if (isGave) MoneyRole.DEBIT else MoneyRole.CREDIT,
    glyph = if (isGave) "\u2197" else "\u2199",
)
