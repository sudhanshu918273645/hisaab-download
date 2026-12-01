package com.hisaab.app.feature.parties

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.hisaab.app.R
import com.hisaab.app.core.ui.preview.HisaabPreviewSurface
import com.hisaab.app.core.ui.preview.PreviewHisaab
import com.hisaab.app.core.ui.theme.CardShape
import com.hisaab.app.core.ui.theme.Hisaab
import com.hisaab.app.core.ui.theme.LocalHisaabMotion
import com.hisaab.app.core.ui.theme.LocalHisaabSpacing
import com.hisaab.app.core.ui.theme.orSnap
import com.hisaab.app.core.ui.theme.rememberReduceMotion
import com.hisaab.app.domain.model.PartyType

/**
 * Customers / Suppliers switch: a slate track with one white pill that slides. Each count
 * is a small badge beside its own label, centred inside that half — never a pill floating
 * on the middle boundary where it overlapped both halves. Under reduced motion the pill snaps.
 */
@Composable
internal fun PartySegmented(
    selected: PartyType,
    onSelect: (PartyType) -> Unit,
    modifier: Modifier = Modifier,
    customerCount: Int? = null,
    supplierCount: Int? = null,
) {
    val spacing = LocalHisaabSpacing.current
    val motion = LocalHisaabMotion.current
    val reduceMotion = rememberReduceMotion()
    val haptic = LocalHapticFeedback.current
    val fraction by animateFloatAsState(
        targetValue = if (selected == PartyType.SUPPLIER) 1f else 0f,
        animationSpec = motion.spatial.orSnap(reduceMotion),
        label = "partySegment",
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(spacing.touch)
            .clip(CardShape)
            .background(Hisaab.colors.surfaceSunken),
    ) {
        val inset = spacing.xxs
        val pillWidth = (maxWidth - inset * 2) / 2
        val pillWidthPx = with(LocalDensity.current) { pillWidth.toPx() }

        Box(
            modifier = Modifier
                .padding(inset)
                .width(pillWidth)
                .fillMaxHeight()
                .offset { IntOffset((fraction * pillWidthPx).toInt(), 0) }
                .clip(CardShape)
                .background(MaterialTheme.colorScheme.surface),
        )

        Row(modifier = Modifier.fillMaxSize()) {
            SegmentHalf(
                title = stringResource(R.string.tab_customers),
                count = customerCount,
                active = selected == PartyType.CUSTOMER,
                modifier = Modifier.weight(1f),
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSelect(PartyType.CUSTOMER)
                },
            )
            SegmentHalf(
                title = stringResource(R.string.tab_suppliers),
                count = supplierCount,
                active = selected == PartyType.SUPPLIER,
                modifier = Modifier.weight(1f),
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSelect(PartyType.SUPPLIER)
                },
            )
        }
    }
}

@Composable
private fun SegmentHalf(
    title: String,
    count: Int?,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalHisaabSpacing.current
    val scheme = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .fillMaxHeight()
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .semantics(mergeDescendants = true) {
                role = Role.Tab
                selected = active
            },
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.xs),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = if (active) scheme.primary else scheme.onSurfaceVariant,
                maxLines = 1,
            )
            if (count != null) {
                Box(
                    modifier = Modifier
                        .heightIn(min = spacing.l)
                        .clip(CardShape)
                        .background(
                            if (active) scheme.primaryContainer
                            else Hisaab.colors.surfaceSunken,
                        )
                        .padding(horizontal = spacing.xs),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = count.toString(),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (active) scheme.onPrimaryContainer
                        else scheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@PreviewHisaab
@Composable
private fun PartySegmentedPreview() = HisaabPreviewSurface {
    Column {
        PartySegmented(selected = PartyType.CUSTOMER, onSelect = {})
        PartySegmented(
            selected = PartyType.CUSTOMER,
            onSelect = {},
            customerCount = 148,
            supplierCount = 32,
        )
    }
}
