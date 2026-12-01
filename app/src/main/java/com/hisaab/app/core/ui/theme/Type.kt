package com.hisaab.app.core.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.hisaab.app.R

/*
 * Type for Hisaab (docs/HISAAB_UI_MASTER_SKILL.md §5).
 *
 * Two bundled families, both OFL, both offline:
 *  - Mukta   carries Latin and Devanagari in one harmonised family, so "Sharma ji" and
 *            "लेना है" sit on the same line without a fallback jump.
 *  - Manrope sets money. Tabular figures keep columns from jittering while a balance
 *            counts up, and ExtraBold makes the hero total feel firm.
 *
 * Manrope is never used for Hindi words; Mukta is never used for amounts.
 */

val Mukta = FontFamily(
    Font(R.font.mukta_regular, FontWeight.Normal),
    Font(R.font.mukta_medium, FontWeight.Medium),
    Font(R.font.mukta_semibold, FontWeight.SemiBold),
    Font(R.font.mukta_bold, FontWeight.Bold),
)

val Manrope = FontFamily(
    Font(R.font.manrope_semibold, FontWeight.SemiBold),
    Font(R.font.manrope_bold, FontWeight.Bold),
    Font(R.font.manrope_extrabold, FontWeight.ExtraBold),
)

/** Tabular figures: every digit is the same width, so amounts line up and never shimmer. */
private const val TNUM = "tnum"

/**
 * The five numeric styles Material's [Typography] has no slot for.
 *
 * These are deliberately separate from [Typography] because an amount is not a headline:
 * it needs Manrope, tabular figures and a tighter tracking than interface text.
 */
@Immutable
data class HisaabTextStyles(
    /** Home hero total. 44sp ExtraBold. */
    val heroAmount: TextStyle,
    /** Ledger header balance. 36sp Bold. */
    val displayAmount: TextStyle,
    /** The amount currently being typed. 48sp Bold. */
    val numpadAmount: TextStyle,
    /** Amount inside a list row. 18sp SemiBold. */
    val amountRow: TextStyle,
    /** Running balance under a row amount. 13sp SemiBold. */
    val amountSmall: TextStyle,
)

fun hisaabTextStyles(): HisaabTextStyles = HisaabTextStyles(
    heroAmount = TextStyle(
        fontFamily = Manrope,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 44.sp,
        lineHeight = 52.sp,
        letterSpacing = (-0.5).sp,
        fontFeatureSettings = TNUM,
    ),
    displayAmount = TextStyle(
        fontFamily = Manrope,
        fontWeight = FontWeight.Bold,
        fontSize = 36.sp,
        lineHeight = 44.sp,
        letterSpacing = (-0.3).sp,
        fontFeatureSettings = TNUM,
    ),
    numpadAmount = TextStyle(
        fontFamily = Manrope,
        fontWeight = FontWeight.Bold,
        fontSize = 48.sp,
        lineHeight = 56.sp,
        letterSpacing = (-0.5).sp,
        fontFeatureSettings = TNUM,
    ),
    amountRow = TextStyle(
        fontFamily = Manrope,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        fontFeatureSettings = TNUM,
    ),
    amountSmall = TextStyle(
        fontFamily = Manrope,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        fontFeatureSettings = TNUM,
    ),
)

val LocalHisaabText = staticCompositionLocalOf { hisaabTextStyles() }

/**
 * Interface typography in Mukta.
 *
 * Hindi gets +3sp line height because matras above and below the baseline collide at the
 * Latin leading. This is the one place that is handled, so no screen has to hack a Text.
 */
fun hisaabTypography(hindi: Boolean): Typography {
    // +3sp line height for Devanagari: matras above and below the baseline need the room.
    val extra = if (hindi) 3f else 0f

    fun s(size: Float, line: Float, weight: FontWeight, letterSpacing: Float = 0f) = TextStyle(
        fontFamily = Mukta,
        fontWeight = weight,
        fontSize = size.sp,
        lineHeight = (line + extra).sp,
        letterSpacing = letterSpacing.sp,
    )

    return Typography(
        titleLarge = s(26f, 34f, FontWeight.SemiBold),
        titleMedium = s(20f, 28f, FontWeight.SemiBold),
        bodyLarge = s(17f, 26f, FontWeight.Normal),
        bodyMedium = s(15f, 22f, FontWeight.Normal),
        labelLarge = s(14f, 20f, FontWeight.Medium, 0.1f),
        labelMedium = s(13f, 18f, FontWeight.Medium, 0.1f),
        bodySmall = s(12.5f, 18f, FontWeight.Normal, 0.1f),
    )
}

/** English interface typography. Kept for the pre-redesign screens; Hindi is locale-aware. */
val HisaabTypography: Typography = hisaabTypography(hindi = false)

// region Deprecated compatibility aliases (Slice 1 only)
/**
 * Holder for the money styles the old components expect. Slice 2 deletes this and reads
 * `LocalHisaabText.current` directly.
 */
@Deprecated("Use HisaabTextStyles from LocalHisaabText")
@Immutable
data class AmountStyleSet(
    val display: TextStyle,
    val row: TextStyle,
    val small: TextStyle,
)

@Deprecated("Use LocalHisaabText.current", ReplaceWith("LocalHisaabText.current"))
val AmountStyles: AmountStyleSet = hisaabTextStyles().let {
    AmountStyleSet(display = it.displayAmount, row = it.amountRow, small = it.amountSmall)
}
// endregion
