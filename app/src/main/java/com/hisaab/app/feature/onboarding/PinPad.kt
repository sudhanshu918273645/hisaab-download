package com.hisaab.app.feature.onboarding

import androidx.annotation.StringRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hisaab.app.R
import com.hisaab.app.core.security.PinHasher
import com.hisaab.app.core.ui.preview.HisaabPreviewSurface
import com.hisaab.app.core.ui.preview.PreviewHisaab
import com.hisaab.app.core.ui.theme.Hisaab
import com.hisaab.app.core.ui.theme.HisaabMotion
import com.hisaab.app.core.ui.theme.LocalHisaabMotion
import com.hisaab.app.core.ui.theme.LocalHisaabSpacing
import com.hisaab.app.core.ui.theme.LocalHisaabText
import com.hisaab.app.core.ui.theme.NumpadKeyHeight
import com.hisaab.app.core.ui.theme.PinKeyShape
import com.hisaab.app.core.ui.theme.pressScale
import com.hisaab.app.core.ui.theme.rememberReduceMotion

/**
 * Extra state the lock screen supplies without changing [PinPad]'s public signature.
 * Onboarding keeps the defaults: visible dots, no biometric key, no error signal.
 */
internal data class PinPadEnvironment(
    val errorSignal: Int = 0,
    val enabled: Boolean = true,
    val onBiometric: (() -> Unit)? = null,
)

internal val LocalPinPadEnvironment = compositionLocalOf { PinPadEnvironment() }

/**
 * Resolves a copy key that the copywriter has not added yet, falling back to an existing
 * string so every build stays green. Once `values/strings.xml` and `values-hi/strings.xml`
 * contain [name], the correct localised copy is picked up with no code change.
 */
@Composable
internal fun optionalStringResource(
    name: String,
    @StringRes fallbackRes: Int,
    vararg formatArgs: Any,
): String {
    val context = LocalContext.current
    val id = remember(context, name) {
        context.resources.getIdentifier(name, "string", context.packageName)
    }
    return if (id != 0) {
        stringResource(id, *formatArgs)
    } else {
        stringResource(fallbackRes, *formatArgs)
    }
}

/**
 * PIN pad for lock and onboarding: [PinHasher.PIN_LENGTH] dots, then four rows of three keys.
 *
 * Stitch keys: white 56dp tiles, 14dp radius, 1dp hairline border, large dark digit with a
 * small phone-pad caption. Touch ID occupies the bottom-left tile only when the caller
 * supplies a biometric action; backspace is bottom-right. Every tap is 0.97 scale + one
 * light haptic, and reduced motion turns the wrong-PIN shake into a fade.
 */
@Composable
fun PinPad(
    state: PinEntryState,
    onStateChange: (PinEntryState) -> Unit,
) {
    val spacing = LocalHisaabSpacing.current
    val env = LocalPinPadEnvironment.current
    val haptic = LocalHapticFeedback.current
    val motion = LocalHisaabMotion.current
    val reduceMotion = rememberReduceMotion()
    val shake = remember { Animatable(0f) }
    val dotAlpha = remember { Animatable(1f) }
    val touchIdLabel = optionalStringResource(
        name = "touch_id",
        fallbackRes = R.string.cd_fingerprint_unlock,
    )

    LaunchedEffect(env.errorSignal) {
        if (env.errorSignal == 0) return@LaunchedEffect
        if (reduceMotion) {
            dotAlpha.animateTo(0.55f, tween(HisaabMotion.fadeMs))
            dotAlpha.animateTo(1f, tween(HisaabMotion.fadeMs))
        } else {
            shake.animateTo(8f, motion.spatial)
            shake.animateTo(-8f, motion.spatial)
            shake.animateTo(0f, motion.spatial)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (env.enabled) 1f else 0.38f),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing.m),
    ) {
        Row(
            modifier = Modifier
                .graphicsLayer {
                    translationX = shake.value
                    alpha = dotAlpha.value
                }
                .semantics(mergeDescendants = true) {},
            horizontalArrangement = Arrangement.spacedBy(spacing.m),
        ) {
            repeat(PinHasher.PIN_LENGTH) { index ->
                Box(
                    modifier = Modifier
                        .size(spacing.s + spacing.xxs) // 10dp, Stitch PIN dot
                        .clip(CircleShape)
                        .background(
                            if (index < state.digits.length) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                Hisaab.colors.outlineStrong
                            },
                        ),
                )
            }
        }

        val rows = listOf(
            listOf('1', '2', '3'),
            listOf('4', '5', '6'),
            listOf('7', '8', '9'),
            listOf(null, '0', '⌫'),
        )
        rows.forEachIndexed { rowIndex, row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.m),
            ) {
                row.forEachIndexed { columnIndex, key ->
                    when {
                        key == '⌫' -> PinKey(
                            icon = Icons.AutoMirrored.Rounded.Backspace,
                            contentDescription = stringResource(R.string.numpad_backspace),
                            enabled = env.enabled && state.digits.isNotEmpty(),
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onStateChange(state.backspace())
                            },
                            modifier = Modifier.weight(1f).height(NumpadKeyHeight),
                            background = Hisaab.colors.surfaceSunken,
                            testTag = "pin_key_backspace",
                        )

                        key != null -> PinKey(
                            digit = key,
                            contentDescription = key.toString(),
                            enabled = env.enabled && state.digits.length < 6,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onStateChange(state.press(key))
                            },
                            modifier = Modifier.weight(1f).height(NumpadKeyHeight),
                            testTag = "pin_key_$key",
                        )

                        rowIndex == 3 && columnIndex == 0 && env.onBiometric != null -> PinKey(
                            icon = Icons.Rounded.Fingerprint,
                            caption = touchIdLabel,
                            contentDescription = stringResource(R.string.cd_fingerprint_unlock),
                            enabled = env.enabled,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                env.onBiometric?.invoke()
                            },
                            modifier = Modifier.weight(1f).height(NumpadKeyHeight),
                            background = Hisaab.colors.lenaSoft,
                            border = Hisaab.colors.lenaSoft,
                            iconTint = Hisaab.colors.onLenaSoft,
                            captionColor = Hisaab.colors.onLenaSoft,
                            testTag = "pin_key_fingerprint",
                        )

                        else -> Box(modifier = Modifier.weight(1f).height(NumpadKeyHeight))
                    }
                }
            }
        }
    }
}

/** One Stitch key: white 56dp tile, 14dp radius, large digit + small caption, 0.97 press. */
@Composable
private fun PinKey(
    digit: Char? = null,
    caption: String = "",
    icon: ImageVector? = null,
    contentDescription: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    background: Color = MaterialTheme.colorScheme.surface,
    border: Color = MaterialTheme.colorScheme.outlineVariant,
    iconTint: Color = MaterialTheme.colorScheme.onSurface,
    captionColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    testTag: String = "pin_key",
) {
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .testTag(testTag)
            .clip(PinKeyShape)
            .background(background)
            .border(1.dp, border, PinKeyShape)
            .clickable(
                enabled = enabled,
                interactionSource = interaction,
                indication = LocalIndication.current,
                onClick = onClick,
            )
            .pressScale(interaction)
            .alpha(if (enabled) 1f else 0.5f)
            .semantics(mergeDescendants = true) {
                role = Role.Button
                this.contentDescription = contentDescription
            },
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(24.dp),
                )
            } else if (digit != null) {
                Text(
                    text = digit.toString(),
                    style = LocalHisaabText.current.numpadAmount.copy(
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    softWrap = false,
                )
            }
            if (caption.isNotEmpty()) {
                Text(
                    text = caption,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 10.sp,
                        letterSpacing = 0.4.sp,
                    ),
                    color = captionColor,
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
    }
}

@PreviewHisaab
@Composable
private fun PinPadPreview() = HisaabPreviewSurface {
    PinPad(state = PinEntryState("12"), onStateChange = {})
}

@PreviewHisaab
@Composable
private fun PinPadBiometricPreview() = HisaabPreviewSurface {
    androidx.compose.runtime.CompositionLocalProvider(
        LocalPinPadEnvironment provides PinPadEnvironment(onBiometric = {}),
    ) {
        PinPad(state = PinEntryState(""), onStateChange = {})
    }
}
