@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)

package com.hisaab.app.feature.ledger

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.SouthWest
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hisaab.app.R
import com.hisaab.app.core.ui.component.FitAmountText
import com.hisaab.app.core.ui.component.currentLocale
import com.hisaab.app.core.ui.preview.HisaabPreviewSurface
import com.hisaab.app.core.ui.preview.PreviewHisaab
import com.hisaab.app.core.ui.theme.CardShape
import com.hisaab.app.core.ui.theme.ChipShape
import com.hisaab.app.core.ui.theme.FieldShape
import com.hisaab.app.core.ui.theme.FullShape
import com.hisaab.app.core.ui.theme.Hisaab
import com.hisaab.app.core.ui.theme.HisaabMotion
import com.hisaab.app.core.ui.theme.LocalHisaabSpacing
import com.hisaab.app.core.ui.theme.LocalHisaabText
import com.hisaab.app.core.ui.theme.pressScale
import com.hisaab.app.core.ui.theme.rememberReduceMotion
import com.hisaab.app.core.util.MoneyFormat
import com.hisaab.app.domain.model.EntryType
import com.hisaab.app.domain.model.LedgerEntry
import com.hisaab.app.domain.model.LedgerLine

/**
 * One transaction as a quiet white card: direction arrow, title, note, time and a semantic
 * amount. No ruled paper, no tinted bubble, no per-row shadow — the hairline does the work.
 *
 * A freshly saved entry gets a single short fade. Reduced motion snaps to the final state.
 */
@Composable
internal fun LedgerEntryCard(
    line: LedgerLine,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    interactive: Boolean = true,
    emphasized: Boolean = false,
    playFade: Boolean = false,
) {
    val spacing = LocalHisaabSpacing.current
    val scheme = MaterialTheme.colorScheme
    val colors = Hisaab.colors
    val locale = currentLocale()
    val reduce = rememberReduceMotion()
    val entry = line.entry
    val isGot = entry.type == EntryType.GOT
    val soft = if (isGot) colors.lenaSoft else colors.denaSoft
    val ink = if (isGot) colors.onLenaSoft else colors.onDenaSoft
    val tone = if (isGot) colors.lena else colors.dena

    val title = stringResource(if (isGot) R.string.entry_got else R.string.entry_gave)
    val badge = stringResource(if (isGot) R.string.ledger_got_label else R.string.ledger_gave_label)
    val word = stringResource(if (isGot) R.string.entry_got else R.string.entry_gave)
    val time = ledgerTimeLabel(entry.createdAt, locale)
    val spoken = MoneyFormat.spoken(entry.amountPaise, locale)
    val description = buildString {
        append(title).append(", ").append(spoken).append(", ").append(badge)
        if (!entry.note.isNullOrBlank()) append(", ").append(entry.note)
        append(", ").append(time)
    }

    val fade = remember(entry.id) { Animatable(if (playFade && !reduce) 0f else 1f) }
    LaunchedEffect(entry.id) {
        if (fade.value < 1f) {
            fade.animateTo(1f, tween(if (reduce) 0 else HisaabMotion.fadeMs))
        }
    }

    val interaction = remember { MutableInteractionSource() }
    val cardModifier = modifier
        .graphicsLayer { alpha = fade.value }
        .heightIn(min = 72.dp)
        .then(
            if (interactive) Modifier.clickable(
                interactionSource = interaction,
                indication = LocalIndication.current,
                onClick = onClick,
            ).pressScale(interaction) else Modifier,
        )
        .testTag("entry_card_${entry.id}")
        .semantics(mergeDescendants = true) {
            contentDescription = description
            if (interactive) role = Role.Button
        }

    Surface(
        shape = CardShape,
        color = scheme.surface,
        contentColor = scheme.onSurface,
        border = androidx.compose.foundation.BorderStroke(1.dp, scheme.outlineVariant),
        modifier = cardModifier,
    ) {
        Column(modifier = Modifier.padding(spacing.m)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.m),
                verticalAlignment = Alignment.Top,
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(FullShape)
                        .background(soft),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (isGot) Icons.Rounded.SouthWest else Icons.Rounded.NorthEast,
                        contentDescription = null,
                        tint = ink,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(spacing.xs),
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelLarge,
                        color = scheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (!entry.note.isNullOrBlank()) {
                        Text(
                            text = entry.note,
                            style = MaterialTheme.typography.bodyMedium,
                            color = scheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (time.isNotBlank()) {
                        Text(
                            text = time,
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
                Column(
                    modifier = Modifier.widthIn(max = 124.dp),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(spacing.xs),
                ) {
                    Surface(
                        shape = ChipShape,
                        color = soft,
                        contentColor = ink,
                        modifier = Modifier.widthIn(max = 124.dp),
                    ) {
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = spacing.s, vertical = 2.dp),
                        )
                    }
                    FitAmountText(
                        text = MoneyFormat.rupees(entry.amountPaise),
                        style = if (emphasized) LocalHisaabText.current.displayAmount
                        else LocalHisaabText.current.amountRow,
                        color = tone,
                        horizontalAlignment = Alignment.End,
                        contentDescription = spoken,
                    )
                    Text(
                        text = word,
                        style = MaterialTheme.typography.bodySmall,
                        color = tone,
                        maxLines = 1,
                    )
                }
            }
            if (entry.photoFile != null) {
                HorizontalDivider(
                    color = scheme.outlineVariant,
                    modifier = Modifier.padding(top = spacing.m),
                )
                Row(
                    modifier = Modifier.padding(top = spacing.m),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.s),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(FieldShape)
                            .background(colors.surfaceSunken),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ReceiptLong,
                            contentDescription = null,
                            tint = scheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Text(
                        text = stringResource(R.string.bill_photo),
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@PreviewHisaab
@Composable
private fun LedgerEntryCardPreview() = HisaabPreviewSurface {
    val now = System.currentTimeMillis()
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        LedgerEntryCard(
            line = LedgerLine(
                LedgerEntry(
                    id = "p1", partyId = "p", amountPaise = 4_200_00L,
                    type = EntryType.GAVE, note = "50 kg Basmati rice",
                    entryDate = now / 86_400_000L, photoFile = null, createdAt = now,
                ),
                runningBalancePaise = 4_200_00L,
            ),
            onClick = {},
        )
        LedgerEntryCard(
            line = LedgerLine(
                LedgerEntry(
                    id = "p2", partyId = "p", amountPaise = 2_000_00L,
                    type = EntryType.GOT, note = "UPI payment",
                    entryDate = now / 86_400_000L, photoFile = "bill.jpg", createdAt = now,
                ),
                runningBalancePaise = 2_200_00L,
            ),
            onClick = {},
        )
    }
}
