package com.hisaab.app.feature.home

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hisaab.app.R
import com.hisaab.app.core.ui.preview.HisaabPreviewSurface
import com.hisaab.app.core.ui.preview.PreviewHisaab
import com.hisaab.app.core.ui.theme.ChipShape
import com.hisaab.app.core.ui.theme.FullShape
import com.hisaab.app.core.ui.theme.Hisaab
import com.hisaab.app.core.ui.theme.LocalHisaabSpacing
import com.hisaab.app.core.ui.theme.pressScale
import com.hisaab.app.feature.parties.PartySortOption

/*
 * COPY OWNER — new keys needed (do NOT ship fake labels in values/strings.xml yet):
 *  dashboard_active_count = "%1$d active"
 *  cd_search              = "Search"
 *
 * Until a key lands, rememberDashboardString falls back to an existing localised resource,
 * so both locales and every unit test stay green without touching strings.xml.
 */
@Composable
internal fun rememberDashboardString(
    key: String,
    @StringRes fallbackRes: Int,
    vararg formatArgs: Any,
): String {
    val context = LocalContext.current
    val id = remember(key) {
        context.resources.getIdentifier(key, "string", context.packageName)
    }
    return stringResource(if (id == 0) fallbackRes else id, *formatArgs)
}

/** Pill chips: mint when selected with a teal tick, white + hairline otherwise. */
@Composable
private fun DashboardSortChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalHisaabSpacing.current
    val scheme = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        shape = ChipShape,
        color = if (selected) scheme.primaryContainer else scheme.surface,
        contentColor = if (selected) scheme.primary else scheme.onSurfaceVariant,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) Color.Transparent else scheme.outlineVariant,
        ),
        interactionSource = interaction,
        modifier = modifier
            .heightIn(min = spacing.touch)
            .pressScale(interaction)
            .semantics { role = Role.Button },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = spacing.m, vertical = spacing.xs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.xs),
        ) {
            if (selected) {
                Icon(
                    Icons.Rounded.Check,
                    contentDescription = null,
                    modifier = Modifier.size(spacing.xl),
                )
            }
            Text(text = label, style = MaterialTheme.typography.labelLarge, maxLines = 1)
        }
    }
}

@Composable
internal fun DashboardSortRow(
    sort: PartySortOption,
    onSort: (PartySortOption) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalHisaabSpacing.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing.s),
    ) {
        DashboardSortChip(
            label = stringResource(R.string.sort_most_due),
            selected = sort == PartySortOption.MOST_DUE,
            onClick = { onSort(PartySortOption.MOST_DUE) },
        )
        DashboardSortChip(
            label = stringResource(R.string.sort_latest),
            selected = sort == PartySortOption.LATEST,
            onClick = { onSort(PartySortOption.LATEST) },
        )
        DashboardSortChip(
            label = stringResource(R.string.sort_name),
            selected = sort == PartySortOption.NAME,
            onClick = { onSort(PartySortOption.NAME) },
        )
    }
}

@Composable
internal fun DashboardSectionHeader(
    title: String,
    countLabel: String,
    action: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalHisaabSpacing.current
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = scheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
        )
        Spacer(Modifier.width(spacing.xs))
        Surface(
            shape = ChipShape,
            color = scheme.primaryContainer,
            contentColor = scheme.onPrimaryContainer,
        ) {
            Text(
                text = countLabel,
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(horizontal = spacing.xs, vertical = spacing.xxs),
                maxLines = 1,
            )
        }
        TextButton(
            onClick = onAction,
            modifier = Modifier.heightIn(min = spacing.touch),
        ) {
            Text(
                text = action,
                style = MaterialTheme.typography.labelLarge,
                color = scheme.primary,
                maxLines = 1,
            )
            Icon(
                Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = scheme.primary,
                modifier = Modifier.size(spacing.xl),
            )
        }
    }
}

/** The one live action on Home: a 56dp circular + with the shared press and haptic feedback. */
@Composable
internal fun DashboardAddCustomerButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalHisaabSpacing.current
    val haptic = LocalHapticFeedback.current
    val interaction = remember { MutableInteractionSource() }
    val label = stringResource(R.string.add_customer)
    Surface(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
        shape = FullShape,
        color = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        interactionSource = interaction,
        modifier = modifier
            .size(spacing.button + spacing.s)
            .pressScale(interaction)
            .semantics {
                role = Role.Button
                contentDescription = label
            }
            .testTag("dashboard_add_customer"),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(text = "+", style = MaterialTheme.typography.titleLarge, maxLines = 1)
        }
    }
}

/** 64dp raised off-white FAB with a marigold mic; stacked directly above the + button. */
@Composable
internal fun DashboardVoiceButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = Hisaab.colors
    val spacing = LocalHisaabSpacing.current
    val scheme = MaterialTheme.colorScheme
    val haptic = LocalHapticFeedback.current
    val interaction = remember { MutableInteractionSource() }
    val label = stringResource(R.string.voice_action)
    Surface(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            onClick()
        },
        shape = FullShape,
        color = scheme.surface,
        contentColor = c.marigold,
        border = BorderStroke(width = 1.dp, color = scheme.outlineVariant),
        interactionSource = interaction,
        modifier = modifier
            .size(spacing.button + spacing.s)
            .shadow(
                elevation = spacing.xl,
                shape = FullShape,
                ambientColor = c.marigold.copy(alpha = 0.35f),
                spotColor = c.marigold.copy(alpha = 0.35f),
            )
            .pressScale(interaction)
            .semantics {
                role = Role.Button
                contentDescription = label
            }
            .testTag("dashboard_voice"),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                Icons.Rounded.Mic,
                contentDescription = null,
                tint = scheme.onSurface,
                modifier = Modifier.size(spacing.x3),
            )
        }
    }
}

@PreviewHisaab
@Composable
private fun DashboardActionsPreview() = HisaabPreviewSurface {
    Row(
        horizontalArrangement = Arrangement.spacedBy(LocalHisaabSpacing.current.s),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DashboardVoiceButton(onClick = {})
        DashboardAddCustomerButton(onClick = {})
    }
}

@PreviewHisaab
@Composable
private fun DashboardSortRowPreview() = HisaabPreviewSurface {
    DashboardSortRow(sort = PartySortOption.MOST_DUE, onSort = {})
}
