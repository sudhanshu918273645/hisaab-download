package com.hisaab.app.feature.onboarding

import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.hisaab.app.core.ui.component.ruledPaper
import com.hisaab.app.core.ui.preview.HisaabPreviewSurface
import com.hisaab.app.core.ui.preview.PreviewHisaab
import com.hisaab.app.core.ui.theme.Hisaab
import com.hisaab.app.core.ui.theme.HisaabMotion
import com.hisaab.app.core.ui.theme.HisaabPalette
import com.hisaab.app.core.ui.theme.LocalHisaabMotion
import com.hisaab.app.core.ui.theme.LocalHisaabSpacing
import com.hisaab.app.core.ui.theme.rememberReduceMotion
import kotlinx.coroutines.delay

private const val SPLASH_ENTER_MS = 300
private const val SPLASH_EXIT_AT_MS = 430L
private const val SPLASH_EXIT_MS = 180
private const val SPLASH_REDUCED_MS = 300L

/**
 * Every launch: a flat peacock-ink bridge under 650 ms.
 *
 * One object only — the ruled-page glyph with its marigold tick. No text, no spinner, no loop.
 * The glyph writes in over 300 ms (0.92 -> 1.0 with the spatial spring), then the whole frame
 * fades out into the next screen. Reduced motion snaps to the still mark and bridges for 300 ms.
 */
@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val reduce = rememberReduceMotion()
    val motion = LocalHisaabMotion.current
    val onFinishedState = rememberUpdatedState(onFinished)

    var started by remember { mutableStateOf(false) }
    var exiting by remember { mutableStateOf(false) }

    val enter by animateFloatAsState(
        targetValue = if (started) 1f else 0f,
        animationSpec = if (reduce) snap() else tween(SPLASH_ENTER_MS, easing = motion.standardEasing),
        label = "splash-fade-in",
    )
    val scale by animateFloatAsState(
        targetValue = if (started) 1f else 0.92f,
        animationSpec = if (reduce) snap() else motion.spatial,
        label = "splash-scale",
    )
    val leave by animateFloatAsState(
        targetValue = if (exiting) 0f else 1f,
        animationSpec = if (reduce) snap() else tween(SPLASH_EXIT_MS, easing = motion.standardEasing),
        label = "splash-fade-out",
    )

    LaunchedEffect(Unit) {
        started = true
        if (reduce) {
            delay(SPLASH_REDUCED_MS)
        } else {
            delay(SPLASH_EXIT_AT_MS)
            exiting = true
            delay(SPLASH_EXIT_MS.toLong())
        }
        onFinishedState.value()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(HisaabPalette.PeacockDeep)
            .graphicsLayer {
                alpha = enter * leave
                scaleX = scale
                scaleY = scale
            },
        contentAlignment = Alignment.Center,
    ) {
        HisaabMark()
    }
}

/**
 * The original Hisaab mark: a small ruled page with a red margin and one marigold tick.
 * Drawn from tokens so splash and Get Started stay pixel-identical without a raster asset.
 */
@Composable
internal fun HisaabMark(modifier: Modifier = Modifier) {
    val spacing = LocalHisaabSpacing.current
    val colors = Hisaab.colors
    Box(
        modifier = modifier
            .size(72.dp, 88.dp)
            .background(colors.onHero, RoundedCornerShape(spacing.m))
            .ruledPaper(
                lineColor = HisaabPalette.Peacock.copy(alpha = 0.22f),
                marginColor = colors.marginRed,
                lineSpacing = spacing.m + spacing.xs,
                marginX = spacing.l,
            ),
        contentAlignment = Alignment.BottomEnd,
    ) {
        Icon(
            imageVector = Icons.Rounded.Check,
            contentDescription = null,
            tint = colors.marigold,
            modifier = Modifier
                .size(spacing.x4)
                .offset(x = (-spacing.s), y = (-spacing.s)),
        )
    }
}

@PreviewHisaab
@Composable
private fun SplashScreenPreview() = HisaabPreviewSurface {
    SplashScreen(onFinished = {})
}
