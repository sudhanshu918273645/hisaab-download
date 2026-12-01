package com.hisaab.app.feature.parties

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import com.hisaab.app.R
import com.hisaab.app.core.ui.preview.HisaabPreviewSurface
import com.hisaab.app.core.ui.preview.PreviewHisaab
import com.hisaab.app.core.ui.theme.FullShape
import com.hisaab.app.core.ui.theme.LocalHisaabSpacing
import com.hisaab.app.core.ui.theme.pressScale

/**
 * Parties has exactly one action: the 56dp circular + in the thumb zone. No mic FAB and no
 * body CTA — the marigold element belongs to Home only.
 */
@Composable
internal fun PartiesBottomActions(
    onAddParty: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalHisaabSpacing.current
    val scheme = MaterialTheme.colorScheme
    val haptic = LocalHapticFeedback.current
    val interaction = remember { MutableInteractionSource() }
    val label = stringResource(R.string.add_party_title)

    Surface(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onAddParty()
        },
        shape = FullShape,
        color = scheme.primary,
        contentColor = scheme.onPrimary,
        interactionSource = interaction,
        modifier = modifier
            .size(spacing.button + spacing.s)
            .pressScale(interaction)
            .semantics {
                role = Role.Button
                contentDescription = label
            }
            .testTag("parties_add_party"),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(text = "+", style = MaterialTheme.typography.titleLarge, maxLines = 1)
        }
    }
}

@PreviewHisaab
@Composable
private fun PartiesBottomActionsPreview() = HisaabPreviewSurface {
    PartiesBottomActions(onAddParty = {})
}
