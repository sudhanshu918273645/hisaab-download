package com.hisaab.app.core.ui.component.button

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.hisaab.app.core.ui.preview.HisaabPreviewSurface
import com.hisaab.app.core.ui.preview.PreviewHisaab
import com.hisaab.app.core.ui.theme.FullShape
import com.hisaab.app.core.ui.theme.Hisaab
import com.hisaab.app.core.ui.theme.LocalHisaabMotion
import com.hisaab.app.core.ui.theme.LocalHisaabSpacing
import com.hisaab.app.core.ui.theme.rememberReduceMotion
import com.hisaab.app.core.ui.theme.pressScale

/**
 * The marigold voice action, used only on Home.
 *
 * Circular, 64dp, with a paper-coloured cut-out ring when it overlaps the bottom bar.
 * The caller must supply [contentDescription] from a string resource: there is no
 * hard-coded user-facing text inside the component.
 */
@Composable
fun AccentButton(
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    ring: Boolean = false,
    content: @Composable () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val hapticFeedback = LocalHapticFeedback.current
    val reduceMotion = rememberReduceMotion()
    val motion = LocalHisaabMotion.current
    val spacing = LocalHisaabSpacing.current
    val size = spacing.button + spacing.s // 64dp from the 56dp base

    val ringModifier = if (ring) {
        Modifier
            .clip(FullShape)
            .size(size + spacing.xs * 3) // 6dp paper cut-out ring
            .background(MaterialTheme.colorScheme.background)
    } else Modifier

    Surface(
        onClick = {
            if (!loading) {
                hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                onClick()
            }
        },
        enabled = enabled && !loading,
        shape = FullShape,
        color = Hisaab.colors.marigold,
        contentColor = MaterialTheme.colorScheme.onTertiary,
        interactionSource = interaction,
        modifier = ringModifier.then(
            modifier
                .size(size)
                .pressScale(interaction)
                .semantics {
                    role = Role.Button
                    this.contentDescription = contentDescription
                },
        ),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Crossfade(
                targetState = loading,
                animationSpec = if (reduceMotion) snap() else tween(motion.fadeMs),
                label = "accent_button",
            ) { busy ->
                if (busy) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = LocalContentColor.current,
                    )
                } else {
                    content()
                }
            }
        }
    }
}

/** Secondary action: peacock-soft fill, peacock label. */
@Composable
fun TonalButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    leading: (@Composable () -> Unit)? = null,
) {
    HisaabButton(
        onClick = onClick,
        text = text,
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = modifier,
        enabled = enabled,
        loading = loading,
        leading = leading,
    )
}

/** Low-emphasis action (Skip, Cancel): no fill, 48dp tall. */
@Composable
fun GhostButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    leading: (@Composable () -> Unit)? = null,
) {
    HisaabButton(
        onClick = onClick,
        text = text,
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.primary,
        modifier = modifier,
        enabled = enabled,
        loading = loading,
        minHeight = LocalHisaabSpacing.current.touch,
        leading = leading,
    )
}

/** Destructive confirmation only. */
@Composable
fun DangerButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    leading: (@Composable () -> Unit)? = null,
) {
    HisaabButton(
        onClick = onClick,
        text = text,
        containerColor = Hisaab.colors.dena,
        contentColor = MaterialTheme.colorScheme.onError,
        modifier = modifier,
        enabled = enabled,
        loading = loading,
        haptic = HapticFeedbackType.LongPress,
        leading = leading,
    )
}

@PreviewHisaab
@Composable
private fun OtherButtonsPreview() = HisaabPreviewSurface {
    Column {
        TonalButton(text = "Filter", onClick = {})
        GhostButton(text = "Skip", onClick = {})
        DangerButton(text = "Delete karo", onClick = {})
        AccentButton(
            onClick = {},
            contentDescription = "Voice entry",
            ring = true,
        ) {
            androidx.compose.material3.Icon(
                imageVector = Icons.Rounded.Mic,
                contentDescription = null,
            )
        }
    }
}
