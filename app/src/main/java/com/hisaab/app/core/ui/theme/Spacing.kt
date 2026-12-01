package com.hisaab.app.core.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Spacing scale on a 4dp base with the Stitch 16dp gutter.
 *
 * `2, 4, 8, 12, 16, 20, 24, 32, 40, 56, 72`
 *
 * Feature code reads `LocalHisaabSpacing.current.l` rather than a literal `16.dp`, so the
 * whole rhythm can be retuned from one place. Control heights follow Stitch: 48dp inputs
 * and primary buttons, 56dp PIN keys, 64dp bottom navigation.
 */
@Immutable
data class Spacing(
    val xxs: Dp = 2.dp,
    val xs: Dp = 4.dp,
    val s: Dp = 8.dp,
    val m: Dp = 12.dp,
    val l: Dp = 16.dp,
    val xl: Dp = 20.dp,
    val xxl: Dp = 24.dp,
    val x3: Dp = 32.dp,
    val x4: Dp = 40.dp,
    val x5: Dp = 56.dp,
    val x6: Dp = 72.dp,
    /** Screen horizontal padding: Stitch's 16dp gutter. */
    val screenH: Dp = 16.dp,
    /** Minimum touch target. Never go below this for anything interactive. */
    val touch: Dp = 48.dp,
    /** Primary button and search/input height. */
    val button: Dp = 48.dp,
    /** Bottom navigation height. */
    val navBar: Dp = 64.dp,
    /** Search field height. */
    val searchHeight: Dp = 48.dp,
    /** PIN key height. */
    val pinKey: Dp = 56.dp,
) {
    // region Deprecated aliases kept for compatibility
    @Deprecated("Use s", ReplaceWith("s"))
    val sm: Dp get() = s

    @Deprecated("Use m", ReplaceWith("m"))
    val md: Dp get() = m

    @Deprecated("Use l", ReplaceWith("l"))
    val lg: Dp get() = l

    @Deprecated("Use x3", ReplaceWith("x3"))
    val xxxl: Dp get() = x3

    @Deprecated("Use screenH", ReplaceWith("screenH"))
    val screenHorizontal: Dp get() = screenH

    @Deprecated("Use m", ReplaceWith("m"))
    val cardEdge: Dp get() = m
    // endregion
}

val HisaabSpacing = Spacing()

val LocalHisaabSpacing = staticCompositionLocalOf { HisaabSpacing }

/** Kept so pre-redesign files keep compiling. */
@Deprecated("Use LocalHisaabSpacing", ReplaceWith("LocalHisaabSpacing"))
val LocalSpacing = LocalHisaabSpacing

/** Minimum accessible touch target. */
val MinTouchTarget: Dp = HisaabSpacing.touch

/** Standard primary-button height. */
val PrimaryButtonHeight: Dp = HisaabSpacing.button

/** Standard list-row minimum height. */
val ListRowMinHeight: Dp = 72.dp

/** Numpad key height (Stitch: 56dp minimum). */
val NumpadKeyHeight: Dp = HisaabSpacing.pinKey

/** Bottom navigation height (Stitch: 64dp). */
val BottomNavHeight: Dp = HisaabSpacing.navBar

/** Search field height (Stitch: 48dp). */
val SearchFieldHeight: Dp = HisaabSpacing.searchHeight
