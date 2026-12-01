package com.hisaab.app.core.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.SouthWest
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hisaab.app.R
import com.hisaab.app.core.ui.preview.HisaabPreviewSurface
import com.hisaab.app.core.ui.preview.PreviewHisaab
import com.hisaab.app.core.ui.theme.ButtonShape
import com.hisaab.app.core.ui.theme.Hisaab
import com.hisaab.app.core.ui.theme.LocalHisaabSpacing
import com.hisaab.app.core.ui.theme.pressScale

/**
 * Sticky ledger actions (docs §9.8): 80dp, translucent, a hairline on top, two equal 56dp
 * buttons with a 12dp gap. Order is fixed in Hindi and English so muscle memory forms —
 * money in on the left with ↙, money out on the right with ↗, matching the bubble sides.
 */
@Composable
fun GaveGotBar(
    isSupplier: Boolean,
    onGot: () -> Unit,
    onGave: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = Hisaab.colors
    val scheme = MaterialTheme.colorScheme
    val spacing = LocalHisaabSpacing.current
    val gotInteraction = remember { MutableInteractionSource() }
    val gaveInteraction = remember { MutableInteractionSource() }

    val gotLabel = stringResource(
        if (isSupplier) R.string.maal_liya else R.string.ledger_got_label,
    )
    val gaveLabel = stringResource(
        if (isSupplier) R.string.paise_diye else R.string.ledger_gave_label,
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .height(80.dp)
            .background(scheme.surface.copy(alpha = 0.94f)),
    ) {
        HorizontalDivider(thickness = 1.dp, color = scheme.outlineVariant)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = spacing.xl, vertical = spacing.s),
            horizontalArrangement = Arrangement.spacedBy(spacing.m),
        ) {
            ActionButton(
                label = gotLabel,
                arrow = Icons.Rounded.SouthWest,
                container = c.lena,
                content = scheme.onPrimary,
                onClick = onGot,
                interaction = gotInteraction,
                modifier = Modifier.weight(1f),
            )
            ActionButton(
                label = gaveLabel,
                arrow = Icons.Rounded.NorthEast,
                container = c.dena,
                content = scheme.onError,
                onClick = onGave,
                interaction = gaveInteraction,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun ActionButton(
    label: String,
    arrow: androidx.compose.ui.graphics.vector.ImageVector,
    container: androidx.compose.ui.graphics.Color,
    content: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    interaction: MutableInteractionSource,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    Button(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            onClick()
        },
        modifier = modifier
            .height(LocalHisaabSpacing.current.button)
            .pressScale(interaction)
            .semantics { role = Role.Button },
        shape = ButtonShape,
        colors = ButtonDefaults.buttonColors(containerColor = container, contentColor = content),
        contentPadding = PaddingValues(horizontal = 8.dp),
        interactionSource = interaction,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(LocalHisaabSpacing.current.s),
        ) {
            Icon(arrow, contentDescription = null, modifier = Modifier.size(20.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                maxLines = 1,
            )
        }
    }
}

@PreviewHisaab
@Composable
private fun GaveGotBarPreview() = HisaabPreviewSurface {
    Column {
        GaveGotBar(isSupplier = false, onGot = {}, onGave = {})
        GaveGotBar(isSupplier = true, onGot = {}, onGave = {})
    }
}
