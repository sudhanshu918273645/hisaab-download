@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)

package com.hisaab.app.core.ui.component

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hisaab.app.core.ui.theme.ButtonShape
import com.hisaab.app.core.ui.theme.Hisaab
import com.hisaab.app.core.ui.theme.LocalHisaabText
import com.hisaab.app.core.ui.theme.NumpadKeyHeight
import com.hisaab.app.core.ui.theme.pressScale

/**
 * One amount-pad key (docs §9.9): 64dp tall (up to 80dp at large font scale), `surfaceSunken`
 * fill, 16dp radius, 26sp Manrope SemiBold. Digits have no spoken label of their own so
 * TalkBack reads the numeral; the icon key supplies a content description from resources.
 *
 * Every tap — including the long press that clears the field — fires a light haptic through
 * `LocalHapticFeedback`, which respects the system touch-feedback setting.
 */
@Composable
internal fun NumpadKey(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    icon: ImageVector? = null,
    contentDescription: String? = null,
    onLongClick: (() -> Unit)? = null,
) {
    val c = Hisaab.colors
    val haptic = LocalHapticFeedback.current
    val interaction = remember { MutableInteractionSource() }

    val behaviour = if (onLongClick == null) {
        Modifier.clickable(
            interactionSource = interaction,
            indication = LocalIndication.current,
            onClick = onClick,
        )
    } else {
        Modifier.combinedClickable(
            interactionSource = interaction,
            indication = LocalIndication.current,
            onClick = onClick,
            onLongClick = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onLongClick()
            },
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(NumpadKeyHeight)
            .clip(ButtonShape)
            .background(c.surfaceSunken)
            .then(behaviour)
            .pressScale(interaction)
            .semantics(mergeDescendants = true) {
                role = Role.Button
                if (contentDescription != null) this.contentDescription = contentDescription
            },
        contentAlignment = Alignment.Center,
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(26.dp),
            )
        } else if (label != null) {
            Text(
                text = label,
                style = LocalHisaabText.current.numpadAmount.copy(
                    fontSize = 26.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.padding(horizontal = 2.dp),
            )
        }
    }
}
