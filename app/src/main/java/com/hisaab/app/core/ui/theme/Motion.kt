package com.hisaab.app.core.ui.theme

import android.provider.Settings
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext

/*
 * Motion tokens (docs/HISAAB_UI_MASTER_SKILL.md §7).
 *
 * All movement is spring based so it stays interruptible and feels physical. Fixed
 * durations exist only where a spring would be wrong: counters, ink write-in, screens.
 * Nothing loops by itself.
 */
object HisaabMotion {
    // Things that move or resize: position, scale, size.
    val spatialFast = spring<Float>(dampingRatio = 0.8f, stiffness = 900f)
    val spatial = spring<Float>(dampingRatio = 0.8f, stiffness = 380f)
    val spatialSlow = spring<Float>(dampingRatio = 0.85f, stiffness = 200f)

    // Things that change colour or opacity. No overshoot, ever.
    val effectsFast = spring<Float>(dampingRatio = 1f, stiffness = 1600f)
    val effects = spring<Float>(dampingRatio = 1f, stiffness = 800f)

    // Fixed durations, only where a spring is the wrong tool.
    const val countUpMs = 400
    /** Retired likhai write-in. Kept as a 150ms alias of [fadeMs] for old call sites. */
    const val inkWriteMs = 150
    const val screenMs = 260
    const val fadeMs = 150
    const val snackbarMs = 150

    /** Emphasised decelerate. */
    val standardEasing = CubicBezierEasing(0.2f, 0f, 0f, 1f)
}

val LocalHisaabMotion = staticCompositionLocalOf { HisaabMotion }

/**
 * True when the user has turned system animations off (Animator duration scale = 0).
 *
 * Every animated component routes its spec through [orSnap] so this flag is honoured in
 * one place instead of in each composable.
 */
@Composable
fun rememberReduceMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f,
            ) == 0f
        }.getOrDefault(false)
    }
}

/** Returns [this] spec, or a snap when the user has reduced motion on. */
fun <T> AnimationSpec<T>.orSnap(reduceMotion: Boolean): AnimationSpec<T> =
    if (reduceMotion) snap() else this

/**
 * Press feedback for every tappable thing: scale to 0.97 on press, back to 1 on release.
 *
 * Pass the same [MutableInteractionSource] the clickable/surface already uses so the scale
 * and the ripple stay in sync. Springs are replaced by a snap under reduced motion.
 */
fun Modifier.pressScale(
    interaction: MutableInteractionSource,
    pressed: Float = 0.97f,
): Modifier = composed {
    val isPressed by interaction.collectIsPressedAsState()
    val motion = LocalHisaabMotion.current
    val reduceMotion = rememberReduceMotion()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressed else 1f,
        animationSpec = motion.spatialFast.orSnap(reduceMotion),
        label = "pressScale",
    )
    graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}
