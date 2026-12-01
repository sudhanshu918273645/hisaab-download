package com.hisaab.app.core.ui.component.button

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hisaab.app.core.ui.theme.ButtonShape
import com.hisaab.app.core.ui.theme.HisaabMotion
import com.hisaab.app.core.ui.theme.LocalHisaabMotion
import com.hisaab.app.core.ui.theme.LocalHisaabSpacing
import com.hisaab.app.core.ui.theme.pressScale
import com.hisaab.app.core.ui.theme.rememberReduceMotion

/**
 * Shared implementation for every Hisaab button.
 *
 * One press scale (0.97, on `graphicsLayer`), one crossfade, one disabled treatment (38%),
 * one hooking point for haptics and one semantics node. Every variant only supplies colour,
 * height and its label.
 */
@Composable
internal fun HisaabButton(
    onClick: () -> Unit,
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    minHeight: Dp = LocalHisaabSpacing.current.button,
    shape: Shape = ButtonShape,
    haptic: HapticFeedbackType? = null,
    leading: (@Composable () -> Unit)? = null,
    textStyle: TextStyle = MaterialTheme.typography.labelLarge.copy(
        fontSize = 16.sp,
        fontWeight = FontWeight.SemiBold,
    ),
    contentDescription: String? = null,
) {
    val interaction = remember { MutableInteractionSource() }
    val hapticFeedback = LocalHapticFeedback.current
    val reduceMotion = rememberReduceMotion()
    val motion = LocalHisaabMotion.current

    Button(
        onClick = {
            if (!loading) {
                if (haptic != null) hapticFeedback.performHapticFeedback(haptic)
                onClick()
            }
        },
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = minHeight)
            .pressScale(interaction)
            .semantics {
                role = Role.Button
                if (contentDescription != null) this.contentDescription = contentDescription
            },
        enabled = enabled && !loading,
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            // 38% is the token-free disabled treatment used by every variant.
            disabledContainerColor = containerColor.copy(alpha = 0.38f),
            disabledContentColor = contentColor.copy(alpha = 0.38f),
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
        interactionSource = interaction,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Crossfade(
                targetState = loading,
                animationSpec = if (reduceMotion) snap() else tween(motion.fadeMs),
                label = "hisaab_button",
            ) { busy ->
                if (busy) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = LocalContentColor.current,
                    )
                } else {
                    androidx.compose.foundation.layout.Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
                    ) {
                        if (leading != null) leading()
                        androidx.compose.material3.Text(text = text, style = textStyle)
                    }
                }
            }
        }
    }
}
