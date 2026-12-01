package com.hisaab.app.feature.home

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hisaab.app.R
import com.hisaab.app.core.ui.component.AvatarSize
import com.hisaab.app.core.ui.component.FitAmountText
import com.hisaab.app.core.ui.component.PartyAvatar
import com.hisaab.app.core.ui.component.currentLocale
import com.hisaab.app.core.ui.component.addedOnLabel
import com.hisaab.app.core.ui.preview.HisaabPreviewSurface
import com.hisaab.app.core.ui.preview.PreviewHisaab
import com.hisaab.app.core.ui.theme.LocalHisaabSpacing
import com.hisaab.app.core.ui.theme.LocalHisaabText
import com.hisaab.app.core.ui.theme.MoneyTone
import com.hisaab.app.core.ui.theme.balanceTone
import com.hisaab.app.core.ui.theme.color
import com.hisaab.app.core.ui.theme.pressScale
import com.hisaab.app.core.util.MoneyFormat
import com.hisaab.app.domain.model.PartySummary
import com.hisaab.app.domain.model.PartyType

/**
 * One customer, one flat 72dp row: bigger name and phone, the amount in Manrope, one
 * hairline below. The old card-in-card shadow plus disabled reminder chip added ~50dp of
 * noise per row and hid the list, so both are gone.
 */
@Composable
internal fun DashboardCustomerCard(
    party: PartySummary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalHisaabSpacing.current
    val scheme = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }

    val tone = balanceTone(party.netPaise)
    val settled = tone == MoneyTone.Settled
    val magnitude = if (party.netPaise == Long.MIN_VALUE) Long.MAX_VALUE else kotlin.math.abs(party.netPaise)
    val statusWord = stringResource(
        when (tone) {
            MoneyTone.Lena -> R.string.balance_receive
            MoneyTone.Dena -> R.string.balance_pay
            MoneyTone.Settled -> R.string.balance_settled
        },
    )
    val activity = addedOnLabel(party.createdAt.takeIf { it > 0L } ?: party.updatedAt)
        .ifBlank { party.phone.orEmpty() }
    val spoken = MoneyFormat.spoken(magnitude, currentLocale())
    val description = buildString {
        append(party.name).append(", ").append(statusWord)
        if (!settled) append(", ").append(spoken)
        if (activity.isNotBlank()) append(", ").append(activity)
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = spacing.x6)
                .clickable(
                    interactionSource = interaction,
                    indication = LocalIndication.current,
                    onClick = onClick,
                )
                .pressScale(interaction)
                .semantics(mergeDescendants = true) {
                    role = Role.Button
                    contentDescription = description
                }
                .padding(horizontal = spacing.m, vertical = spacing.m)
                .testTag("party_row_${party.partyId}"),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PartyAvatar(name = party.name, size = AvatarSize.Default.size)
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
                if (activity.isNotBlank()) {
                    Text(
                        text = activity,
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                FitAmountText(
                    text = MoneyFormat.rupees(magnitude),
                    style = LocalHisaabText.current.amountRow,
                    color = tone.color(),
                    horizontalAlignment = Alignment.End,
                )
                Text(
                    text = statusWord,
                    style = LocalHisaabText.current.amountSmall,
                    color = if (settled) scheme.onSurfaceVariant else tone.color(),
                    maxLines = 1,
                )
            }
        }
        HorizontalDivider(
            modifier = Modifier.padding(start = spacing.x5 + spacing.s),
            color = scheme.outlineVariant,
        )
    }
}

private val previewParties = listOf(
    PartySummary("p1", "Sharma Kirana Store", null, PartyType.CUSTOMER, 450_000L, System.currentTimeMillis()),
    PartySummary("p2", "Verma Provision", null, PartyType.CUSTOMER, -320_000L, System.currentTimeMillis()),
)

@PreviewHisaab
@Composable
private fun DashboardCustomerCardPreview() = HisaabPreviewSurface {
    Column(verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)) {
        previewParties.forEach { party ->
            DashboardCustomerCard(
                party = party,
                onClick = {},
            )
        }
    }
}
