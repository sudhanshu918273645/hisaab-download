package com.hisaab.app.core.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.hisaab.app.domain.model.EntryType

/*
 * DECISION D1 — what colour is each money state?  (docs/…MASTER_SKILL.md §4.5)
 *
 * This file is the only place the decision lives. To flip the owner's default:
 *  - Entry rows: "Paisa mila" (GOT) green, "Udhaar diya" (GAVE) red.
 *  - Person balance: lena (net > 0) green, dena (net < 0) red, settled grey.
 *
 * Option B (if shopkeeper testing shows confusion): keep [rowTone] as is, but draw BOTH
 * balance tones in `peacock` (`MaterialTheme.colorScheme.primary`) and let the word and
 * arrow carry the meaning. Only the balance ink changes; entry rows stay green/red.
 *
 * Colour is never the only signal: every call site also renders an arrow or a word.
 */

/** The three money states the app can show. */
enum class MoneyTone { Lena, Dena, Settled }

/**
 * Entry-row tone: what just happened to the drawer.
 *
 * Reuses the domain's [EntryType] — there is exactly one GAVE/GOT enum in the app.
 */
fun EntryType.rowTone(): MoneyTone = when (this) {
    EntryType.GOT -> MoneyTone.Lena // paisa mila: green, arrow in
    EntryType.GAVE -> MoneyTone.Dena // udhaar diya: red, arrow out
}

/**
 * Balance tone for a person, where `net = Σ GAVE − Σ GOT` in paise (see BalanceCalculator).
 *
 * net > 0 -> the shop will receive -> lena. net < 0 -> the shop will pay -> dena.
 */
fun balanceTone(netPaise: Long): MoneyTone = when {
    netPaise > 0L -> MoneyTone.Lena
    netPaise < 0L -> MoneyTone.Dena
    else -> MoneyTone.Settled
}

/** Ink for a tone. Settled is neutral: never a money hue. */
@Composable
fun MoneyTone.color(): Color = when (this) {
    MoneyTone.Lena -> Hisaab.colors.lena
    MoneyTone.Dena -> Hisaab.colors.dena
    MoneyTone.Settled -> MaterialTheme.colorScheme.onSurfaceVariant
}
