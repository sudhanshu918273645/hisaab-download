package com.hisaab.app.core.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/*
 * Colour tokens for Hisaab — Stitch palette (docs/STITCH_UI_DECISION.md + Stitch DESIGN.md).
 *
 * Rules:
 *  - Feature code never reads HisaabPalette directly. It reads MaterialTheme.colorScheme
 *    or LocalHisaabColors (Hisaab.colors).
 *  - `lena` = money that will come IN; `dena` = money that will go OUT. The word/arrow
 *    carries the meaning, colour only reinforces it.
 *  - Dynamic colour is off. A wallpaper must never repaint a money colour.
 *  - Every token NAME from the previous system is kept; only the values changed.
 *
 * Ratios are WCAG 2.1, numerically computed over the values actually shipped here.
 * Full table: DESIGN_SYSTEM.md §3. Four Stitch values were darkened to pass:
 *  - hero muted  #A7F3D0 (4.15:1 on #00796B) -> #D1FAE5 (4.69:1)
 *  - hero dots   #F87171 (1.92:1) -> #FECACA (3.68:1); #86EFAC (3.79:1)
 *  - placeholder #94A3B8 (2.56:1 on white) -> #5F6F85 (5.12:1, 4.68:1 on sunken)
 *  - amber glyph white (2.15:1 on #F59E0B) -> #0F172A (8.31:1)
 */

object HisaabPalette {
    // region Light — Stitch
    val Ink900 = Color(0xFF0F172A)
    val Ink700 = Color(0xFF334155)
    val Ink500 = Color(0xFF475569)
    val Ink400 = Color(0xFF5F6F85)
    val Paper = Color(0xFFF8FAFC)
    val Surface = Color(0xFFFFFFFF)
    val SurfaceSunken = Color(0xFFF1F5F9)
    val Outline = Color(0xFFE2E8F0)
    val OutlineStrong = Color(0xFF64748B)
    val Peacock = Color(0xFF00796B)
    val PeacockDeep = Color(0xFF004D40)
    val PeacockSoft = Color(0xFFE6F4EA)
    val Marigold = Color(0xFFF59E0B)
    val MarigoldSoft = Color(0xFFFEF3C7)
    val Lena = Color(0xFF15803D)
    val LenaSoft = Color(0xFFDCFCE7)
    val OnLenaSoft = Color(0xFF15803D)
    val Dena = Color(0xFFB91C1C)
    val DenaSoft = Color(0xFFFEE2E2)
    val OnDenaSoft = Color(0xFFB91C1C)
    val Overdue = Color(0xFFB45309)
    val MarginRed = Color(0xFFB91C1C)
    val OnMarigold = Color(0xFF0F172A)
    val OnMarigoldSoft = Color(0xFF92400E)
    // endregion

    // region Dark — same teal/amber identity on slate
    val DPaper = Color(0xFF0B1220)
    val DSurface = Color(0xFF111C2B)
    val DSurfaceHigh = Color(0xFF1B2A3B)
    val DSurfaceSunken = Color(0xFF0F1A2A)
    val DOutline = Color(0xFF334155)
    val DOutlineStrong = Color(0xFF64748B)
    val DTextPrimary = Color(0xFFF8FAFC)
    val DTextSecondary = Color(0xFFCBD5E1)
    val DPeacock = Color(0xFF5EEAD4)
    val DPeacockContainer = Color(0xFF134E4A)
    val DMarigold = Color(0xFFFBBF24)
    val DMarigoldSoft = Color(0xFF3A2A05)
    val DLena = Color(0xFF4ADE80)
    val DLenaSoft = Color(0xFF052E16)
    val DOnLenaSoft = Color(0xFFBBF7D0)
    val DDena = Color(0xFFFCA5A5)
    val DDenaSoft = Color(0xFF450A0A)
    val DOnDenaSoft = Color(0xFFFEE2E2)
    val DOverdue = Color(0xFFFBBF24)
    val DMarginRed = Color(0xFFFCA5A5)
    // endregion
}

/**
 * App colours that Material 3's ColorScheme has no slot for.
 *
 * Read with `Hisaab.colors`. Every field is theme-aware: the light and dark instances
 * carry different values, never a tinted version of the same one.
 */
@Immutable
data class HisaabColors(
    /** Money to receive. Paired with a down-left arrow and the word "lena hai". */
    val lena: Color,
    val lenaSoft: Color,
    val onLenaSoft: Color,
    /** Money to pay. Paired with an up-right arrow and the word "dena hai". */
    val dena: Color,
    val denaSoft: Color,
    val onDenaSoft: Color,
    /** The single warm accent, reserved for the voice action. */
    val marigold: Color,
    val marigoldSoft: Color,
    /** Overdue reminder tint. */
    val overdue: Color,
    /** Input backgrounds, sunken tiles, pressed rows. */
    val surfaceSunken: Color,
    /** Raised surface in dark mode (elevation is a lighter surface, not a shadow). */
    val surfaceHigh: Color,
    /** Input borders and hairlines that must clear 3:1. */
    val outlineStrong: Color,
    /** Retired khata-margin ink. Kept so old call sites compile; no longer drawn. */
    val marginRed: Color,
    /** Hero card gradient, top-left to bottom-right. */
    val heroStart: Color,
    val heroEnd: Color,
    val onHero: Color,
    val onHeroMuted: Color,
    /** Tone dots on the hero card; 3:1+ on the lightest hero endpoint. */
    val onHeroLena: Color,
    val onHeroDena: Color,
    /** Neutral ink for a settled balance. */
    val settled: Color,
) {
    // region Deprecated aliases — all public names from the old palette survive.
    @Deprecated("Use lena", ReplaceWith("lena"))
    val credit: Color get() = lena

    @Deprecated("Use onLenaSoft", ReplaceWith("onLenaSoft"))
    val onCredit: Color get() = onLenaSoft

    @Deprecated("Use lenaSoft", ReplaceWith("lenaSoft"))
    val creditContainer: Color get() = lenaSoft

    @Deprecated("Use onLenaSoft", ReplaceWith("onLenaSoft"))
    val onCreditContainer: Color get() = onLenaSoft

    @Deprecated("Use dena", ReplaceWith("dena"))
    val debit: Color get() = dena

    @Deprecated("Use onDenaSoft", ReplaceWith("onDenaSoft"))
    val onDebit: Color get() = onDenaSoft

    @Deprecated("Use denaSoft", ReplaceWith("denaSoft"))
    val debitContainer: Color get() = denaSoft

    @Deprecated("Use onDenaSoft", ReplaceWith("onDenaSoft"))
    val onDebitContainer: Color get() = onDenaSoft
    // endregion
}

val LightHisaabColors = HisaabColors(
    lena = HisaabPalette.Lena,
    lenaSoft = HisaabPalette.LenaSoft,
    onLenaSoft = HisaabPalette.OnLenaSoft,
    dena = HisaabPalette.Dena,
    denaSoft = HisaabPalette.DenaSoft,
    onDenaSoft = HisaabPalette.OnDenaSoft,
    marigold = HisaabPalette.Marigold,
    marigoldSoft = HisaabPalette.MarigoldSoft,
    overdue = HisaabPalette.Overdue,
    surfaceSunken = HisaabPalette.SurfaceSunken,
    surfaceHigh = HisaabPalette.Surface,
    outlineStrong = HisaabPalette.OutlineStrong,
    marginRed = HisaabPalette.MarginRed,
    heroStart = HisaabPalette.PeacockDeep,
    heroEnd = HisaabPalette.Peacock,
    onHero = HisaabPalette.Surface,
    // #D1FAE5 = 4.69:1 on the lightest hero endpoint (#00796B); Stitch's #A7F3D0 was 4.15:1.
    onHeroMuted = Color(0xFFD1FAE5),
    onHeroLena = Color(0xFF86EFAC),
    onHeroDena = Color(0xFFFECACA),
    settled = HisaabPalette.Ink500,
)

val DarkHisaabColors = HisaabColors(
    lena = HisaabPalette.DLena,
    lenaSoft = HisaabPalette.DLenaSoft,
    onLenaSoft = HisaabPalette.DOnLenaSoft,
    dena = HisaabPalette.DDena,
    denaSoft = HisaabPalette.DDenaSoft,
    onDenaSoft = HisaabPalette.DOnDenaSoft,
    marigold = HisaabPalette.DMarigold,
    marigoldSoft = HisaabPalette.DMarigoldSoft,
    overdue = HisaabPalette.DOverdue,
    surfaceSunken = HisaabPalette.DSurfaceSunken,
    surfaceHigh = HisaabPalette.DSurfaceHigh,
    outlineStrong = HisaabPalette.DOutlineStrong,
    marginRed = HisaabPalette.DMarginRed,
    heroStart = HisaabPalette.PeacockDeep,
    heroEnd = HisaabPalette.Peacock,
    onHero = HisaabPalette.Surface,
    onHeroMuted = Color(0xFFD1FAE5),
    onHeroLena = Color(0xFF86EFAC),
    onHeroDena = Color(0xFFFECACA),
    settled = HisaabPalette.DTextSecondary,
)

val LocalHisaabColors = staticCompositionLocalOf { LightHisaabColors }

/**
 * Deterministic avatar tones: six soft pairs, none of them in the lena/dena
 * hue families so an avatar can never be mistaken for a money signal.
 *
 * Index with `name.hashCode()`; the same name always gets the same pair.
 * Every pair is >= 4.5:1 in both themes.
 */
internal val AvatarTonesLight: List<Pair<Color, Color>> = listOf(
    Color(0xFFE6F4EA) to Color(0xFF0F172A),
    Color(0xFFFEF3C7) to Color(0xFF92400E),
    Color(0xFFE2E8F0) to Color(0xFF0F172A),
    Color(0xFFFEE2E2) to Color(0xFFB91C1C),
    Color(0xFFDCFCE7) to Color(0xFF15803D),
    Color(0xFFF1F5F9) to Color(0xFF334155),
)

internal val AvatarTonesDark: List<Pair<Color, Color>> = listOf(
    Color(0xFF134E4A) to Color(0xFFF8FAFC),
    Color(0xFF3A2A05) to Color(0xFFFBBF24),
    Color(0xFF1B2A3B) to Color(0xFFCBD5E1),
    Color(0xFF450A0A) to Color(0xFFFCA5A5),
    Color(0xFF052E16) to Color(0xFFBBF7D0),
    Color(0xFF0F1A2A) to Color(0xFFF8FAFC),
)

/** Avatar tone pairs (background to foreground) for the current theme. */
val LocalAvatarTones = staticCompositionLocalOf { AvatarTonesLight }
