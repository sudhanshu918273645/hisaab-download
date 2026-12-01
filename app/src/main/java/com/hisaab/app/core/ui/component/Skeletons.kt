package com.hisaab.app.core.ui.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.hisaab.app.core.ui.preview.HisaabPreviewSurface
import com.hisaab.app.core.ui.preview.PreviewHisaab
import com.hisaab.app.core.ui.theme.ChipShape
import com.hisaab.app.core.ui.theme.Hisaab
import com.hisaab.app.core.ui.theme.HisaabMotion
import com.hisaab.app.core.ui.theme.LocalHisaabSpacing
import com.hisaab.app.core.ui.theme.LocalHisaabMotion
import com.hisaab.app.core.ui.theme.rememberReduceMotion

/**
 * One `surfaceSunken` block with a single shimmer sweep.
 *
 * The sweep is driven by an [Animatable] that runs once on composition and then stops —
 * no `repeatForever`, no decorative loop. Reduced motion renders a plain block.
 */
@Composable
private fun SkeletonBlock(
    modifier: Modifier = Modifier,
    shape: Shape = ChipShape,
) {
    val reduceMotion = rememberReduceMotion()
    val progress = remember { Animatable(0f) }
    val motion = LocalHisaabMotion.current
    LaunchedEffect(reduceMotion) {
        if (!reduceMotion) progress.animateTo(1f, tween(motion.fadeMs * 4))
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(Hisaab.colors.surfaceSunken),
    ) {
        if (!reduceMotion) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                androidx.compose.ui.graphics.Color.Transparent,
                                androidx.compose.material3.MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                                androidx.compose.ui.graphics.Color.Transparent,
                            ),
                        ),
                    )
                    .graphicsLayer {
                        translationX = (progress.value * 2f - 1f) * size.width
                    },
            )
        }
    }
}

/** Mirrors a party row: avatar circle, two text lines and an amount block. */
@Composable
fun PartyRowSkeleton(modifier: Modifier = Modifier) {
    val spacing = LocalHisaabSpacing.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = spacing.x5 + spacing.xs)
            .padding(horizontal = spacing.screenH, vertical = spacing.m),
        horizontalArrangement = Arrangement.spacedBy(spacing.m),
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
    ) {
        SkeletonBlock(Modifier.size(44.dp), shape = CircleShape)
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
            SkeletonBlock(Modifier.fillMaxWidth(0.62f).height(14.dp))
            SkeletonBlock(Modifier.fillMaxWidth(0.40f).height(12.dp))
        }
        SkeletonBlock(Modifier.width(72.dp).height(18.dp))
    }
}

/** One generic list row skeleton; kept for screens that do not have an avatar. */
@Composable
fun SkeletonRow(modifier: Modifier = Modifier) {
    val spacing = LocalHisaabSpacing.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = spacing.screenH, vertical = spacing.m),
        verticalArrangement = Arrangement.spacedBy(spacing.xs),
    ) {
        SkeletonBlock(Modifier.fillMaxWidth(0.72f).height(14.dp))
        SkeletonBlock(Modifier.fillMaxWidth(0.48f).height(12.dp))
    }
}

@PreviewHisaab
@Composable
private fun SkeletonsPreview() = HisaabPreviewSurface {
    Column {
        PartyRowSkeleton()
        PartyRowSkeleton()
        SkeletonRow()
    }
}
