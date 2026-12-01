package com.hisaab.app.core.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/*
 * Compose colour scheme — Stitch mapping (docs/STITCH_UI_DECISION.md + Stitch DESIGN.md).
 *
 * Dynamic colour (Material You) is off on purpose: a wallpaper must never be able to
 * repaint "green means lena". Brand colours stay constant.
 */

private val LightScheme = lightColorScheme(
    primary = HisaabPalette.Peacock,
    onPrimary = Color.White,
    primaryContainer = HisaabPalette.PeacockSoft,
    onPrimaryContainer = HisaabPalette.Ink900,
    inversePrimary = HisaabPalette.PeacockDeep,
    secondary = HisaabPalette.Ink700,
    onSecondary = Color.White,
    secondaryContainer = HisaabPalette.PeacockSoft,
    onSecondaryContainer = HisaabPalette.Ink900,
    tertiary = HisaabPalette.Marigold,
    onTertiary = HisaabPalette.OnMarigold,
    tertiaryContainer = HisaabPalette.MarigoldSoft,
    onTertiaryContainer = HisaabPalette.OnMarigoldSoft,
    background = HisaabPalette.Paper,
    onBackground = HisaabPalette.Ink900,
    surface = HisaabPalette.Surface,
    onSurface = HisaabPalette.Ink900,
    surfaceVariant = HisaabPalette.SurfaceSunken,
    onSurfaceVariant = HisaabPalette.Ink500,
    surfaceTint = HisaabPalette.Peacock,
    surfaceBright = HisaabPalette.Surface,
    surfaceDim = HisaabPalette.SurfaceSunken,
    surfaceContainerLowest = HisaabPalette.Surface,
    surfaceContainerLow = Color(0xFFF8FAFC),
    surfaceContainer = HisaabPalette.SurfaceSunken,
    surfaceContainerHigh = HisaabPalette.Outline,
    surfaceContainerHighest = HisaabPalette.Outline,
    inverseSurface = HisaabPalette.Ink900,
    inverseOnSurface = HisaabPalette.Paper,
    error = HisaabPalette.Dena,
    onError = Color.White,
    errorContainer = HisaabPalette.DenaSoft,
    onErrorContainer = HisaabPalette.OnDenaSoft,
    outline = HisaabPalette.OutlineStrong,
    outlineVariant = HisaabPalette.Outline,
    scrim = Color(0xFF000000),
)

private val DarkScheme = darkColorScheme(
    primary = HisaabPalette.DPeacock,
    onPrimary = Color(0xFF042F2E),
    primaryContainer = HisaabPalette.DPeacockContainer,
    onPrimaryContainer = HisaabPalette.DTextPrimary,
    inversePrimary = HisaabPalette.Peacock,
    secondary = HisaabPalette.DTextSecondary,
    onSecondary = HisaabPalette.DPaper,
    secondaryContainer = HisaabPalette.DSurfaceHigh,
    onSecondaryContainer = HisaabPalette.DTextPrimary,
    tertiary = HisaabPalette.DMarigold,
    onTertiary = HisaabPalette.OnMarigold,
    tertiaryContainer = HisaabPalette.DMarigoldSoft,
    onTertiaryContainer = Color(0xFFFFD98A),
    background = HisaabPalette.DPaper,
    onBackground = HisaabPalette.DTextPrimary,
    surface = HisaabPalette.DSurface,
    onSurface = HisaabPalette.DTextPrimary,
    surfaceVariant = HisaabPalette.DSurfaceSunken,
    onSurfaceVariant = HisaabPalette.DTextSecondary,
    surfaceTint = HisaabPalette.DPeacock,
    surfaceBright = HisaabPalette.DSurfaceHigh,
    surfaceDim = HisaabPalette.DPaper,
    surfaceContainerLowest = Color(0xFF070D18),
    surfaceContainerLow = HisaabPalette.DPaper,
    surfaceContainer = HisaabPalette.DSurfaceSunken,
    surfaceContainerHigh = HisaabPalette.DSurfaceHigh,
    surfaceContainerHighest = HisaabPalette.DSurfaceHigh,
    inverseSurface = HisaabPalette.DTextPrimary,
    inverseOnSurface = HisaabPalette.DPaper,
    error = HisaabPalette.DDena,
    onError = Color(0xFF3A0A0A),
    errorContainer = HisaabPalette.DDenaSoft,
    onErrorContainer = HisaabPalette.DOnDenaSoft,
    outline = HisaabPalette.DOutlineStrong,
    outlineVariant = HisaabPalette.DOutline,
    scrim = Color(0xFF000000),
)

/**
 * Root theme for Hisaab.
 *
 * Provides, in one place:
 *  - Material colour scheme + shape ladder
 *  - [LocalHisaabColors] for money, hero and overdue colours
 *  - [LocalHisaabText] for the five Manrope amount styles
 *  - [LocalHisaabSpacing] and [LocalHisaabMotion]
 *  - [LocalAvatarTones] for deterministic avatar pairs
 *  - Hindi-aware typography: +3sp line height when the locale is `hi`
 *
 * The app opens in English; `values-hi/` remains for a future explicit language choice.
 *
 * @param darkTheme follows the system by default; Settings can force light or dark.
 */
@Composable
fun HisaabTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkScheme else LightScheme
    val hisaabColors = if (darkTheme) DarkHisaabColors else LightHisaabColors
    val avatarTones = if (darkTheme) AvatarTonesDark else AvatarTonesLight

    val configuration = LocalConfiguration.current
    val hindi = configuration.locales.size() > 0 &&
        configuration.locales[0].language == "hi"
    val typography = remember(hindi) { hisaabTypography(hindi) }
    val textStyles = remember { hisaabTextStyles() }

    val view = LocalView.current
    if (!view.isInEditMode) {
        val context = LocalContext.current
        SideEffect {
            val window = (context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view)
                .isAppearanceLightStatusBars = !darkTheme
        }
    }

    CompositionLocalProvider(
        LocalHisaabColors provides hisaabColors,
        LocalHisaabText provides textStyles,
        LocalHisaabSpacing provides HisaabSpacing,
        LocalHisaabMotion provides HisaabMotion,
        LocalAvatarTones provides avatarTones,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = HisaabShapes,
            content = content,
        )
    }
}

/** Typed access to the app-specific palette: `Hisaab.colors.lena`. */
object Hisaab {
    val colors: HisaabColors
        @Composable get() = LocalHisaabColors.current
}
