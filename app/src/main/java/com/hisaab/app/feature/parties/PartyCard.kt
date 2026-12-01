@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)

package com.hisaab.app.feature.parties

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hisaab.app.R
import com.hisaab.app.core.ui.component.FitAmountText
import com.hisaab.app.core.ui.component.PartyAvatar
import com.hisaab.app.core.ui.component.addedOnLabel
import com.hisaab.app.core.ui.preview.HisaabPreviewSurface
import com.hisaab.app.core.ui.preview.PreviewHisaab
import com.hisaab.app.core.ui.theme.Hisaab
import com.hisaab.app.core.ui.theme.LocalHisaabSpacing
import com.hisaab.app.core.ui.theme.LocalHisaabText
import com.hisaab.app.core.ui.theme.MoneyTone
import com.hisaab.app.core.ui.theme.balanceTone
import com.hisaab.app.core.ui.theme.color
import com.hisaab.app.core.ui.theme.pressScale
import com.hisaab.app.core.util.MoneyFormat
import com.hisaab.app.domain.model.PartySummary

private const val DayMs = 24L * 60L * 60L * 1000L

/**
 * One party, one flat 72dp row: larger name and phone, Manrope balance with a status word,
 * one hairline below. The old card shadow, due chip and three disabled placeholder chips
 * cost ~70dp per row and hid the directory, so they are gone. Long press still deletes.
 */
@Composable
internal fun PartyCard(
    party: PartySummary,
    onOpen: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalHisaabSpacing.current
    val scheme = MaterialTheme.colorScheme
    val c = Hisaab.colors
    val haptic = LocalHapticFeedback.current
    val interaction = remember { MutableInteractionSource() }
    var menuOpen by remember { mutableStateOf(false) }

    val tone = balanceTone(party.netPaise)
    val settled = tone == MoneyTone.Settled
    val magnitude = kotlin.math.abs(party.netPaise)
    val statusWord = stringResource(
        when (tone) {
            MoneyTone.Lena -> R.string.balance_receive
            MoneyTone.Dena -> R.string.balance_pay
            MoneyTone.Settled -> R.string.balance_settled
        },
    )
    val statusCaption = when (tone) {
        MoneyTone.Lena -> stringResource(R.string.party_will_receive)
        MoneyTone.Dena -> stringResource(R.string.party_will_pay)
        MoneyTone.Settled -> stringResource(R.string.balance_settled)
    }
    val time = addedOnLabel(party.createdAt.takeIf { it > 0L } ?: party.updatedAt)
    val description = buildString {
        append(party.name).append(", ").append(statusWord)
        if (!settled) append(", ").append(MoneyFormat.spoken(magnitude))
        if (time.isNotBlank()) append(", ").append(time)
    }
    val deleteLabel = "${stringResource(R.string.action_delete)} ${party.name}"

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = spacing.x6)
                .combinedClickable(
                    interactionSource = interaction,
                    indication = LocalIndication.current,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpen()
                    },
                    onLongClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        menuOpen = true
                    },
                )
                .pressScale(interaction)
                .semantics(mergeDescendants = true) {
                    contentDescription = description
                    role = Role.Button
                }
                .padding(horizontal = spacing.s, vertical = spacing.m)
                .testTag("party_row_${party.partyId}"),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PartyAvatar(name = party.name, size = spacing.x5 - spacing.xs)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = spacing.m, end = spacing.s),
            ) {
                Text(
                    text = party.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = scheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = listOfNotNull(party.phone, time.ifBlank { null })
                        .joinToString("  ·  "),
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                FitAmountText(
                    text = MoneyFormat.rupees(magnitude),
                    style = LocalHisaabText.current.amountRow,
                    color = tone.color(),
                    contentDescription = MoneyFormat.spoken(magnitude),
                )
                Text(
                    text = statusCaption,
                    style = LocalHisaabText.current.amountSmall,
                    color = if (settled) scheme.onSurfaceVariant else tone.color(),
                    maxLines = 1,
                )
            }
        }
        HorizontalDivider(
            modifier = Modifier.padding(start = spacing.x5),
            color = scheme.outlineVariant,
        )
    }

    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
        DropdownMenuItem(
            text = { Text(deleteLabel) },
            leadingIcon = {
                Icon(
                    Icons.Rounded.DeleteOutline,
                    contentDescription = null,
                    tint = c.dena,
                )
            },
            onClick = {
                menuOpen = false
                onDelete()
            },
        )
    }
}

@PreviewHisaab
@Composable
private fun PartyCardPreview() = HisaabPreviewSurface {
    Column(verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(12.dp)) {
        PartyCard(
            party = PartySummary(
                "p1",
                "Vikram Malhotra",
                "+91 98120 44821",
                com.hisaab.app.domain.model.PartyType.CUSTOMER,
                8_450_00L,
                System.currentTimeMillis() - 2L * 60L * 60L * 1000L,
            ),
            onOpen = {},
            onDelete = {},
        )
        PartyCard(
            party = PartySummary(
                "p2",
                "Sunita Devi",
                "+91 91360 88210",
                com.hisaab.app.domain.model.PartyType.CUSTOMER,
                -3_200_00L,
                System.currentTimeMillis() - 40L * DayMs,
            ),
            onOpen = {},
            onDelete = {},
        )
    }
}
