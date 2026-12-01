@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)

package com.hisaab.app.core.ui.component

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hisaab.app.R
import com.hisaab.app.core.ui.preview.HisaabPreviewSurface
import com.hisaab.app.core.ui.preview.PreviewHisaab
import com.hisaab.app.core.ui.theme.FieldShape
import com.hisaab.app.core.ui.theme.Hisaab
import com.hisaab.app.core.ui.theme.ListRowMinHeight
import com.hisaab.app.core.ui.theme.LocalHisaabSpacing
import com.hisaab.app.core.ui.theme.LocalHisaabText
import com.hisaab.app.core.ui.theme.MoneyTone
import com.hisaab.app.core.ui.theme.balanceTone
import com.hisaab.app.core.ui.theme.color
import com.hisaab.app.domain.model.PartySummary
import com.hisaab.app.domain.model.PartyType
import com.hisaab.app.core.util.MoneyFormat
import android.text.format.DateFormat
import java.util.Date

private const val ThirtyDaysMs = 30L * 24L * 60L * 60L * 1000L

/**
 * One party in the list (docs §9.6): a hairline row, not a card. The avatar is 44dp, the
 * amount is right-aligned in the tone ink, and the word under it carries the meaning so the
 * colour is never alone. The pressed state uses the field radius and sunken surface; the row
 * itself never casts a shadow, so a 200-row LazyColumn stays at 60 fps.
 */
@Composable
fun PartyRow(
    party: PartySummary,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
) {
    val c = Hisaab.colors
    val scheme = MaterialTheme.colorScheme
    val spacing = LocalHisaabSpacing.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current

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
    val dateLabel = if (party.updatedAt > 0L) {
        DateFormat.getMediumDateFormat(context).format(Date(party.updatedAt))
    } else {
        null
    }
    val overdue = !settled && tone == MoneyTone.Lena &&
        System.currentTimeMillis() - party.updatedAt > ThirtyDaysMs
    val secondary = dateLabel
        ?: stringResource(R.string.cd_running_balance, MoneyFormat.rupees(magnitude))
    val description = buildString {
        append(party.name).append(", ").append(statusWord)
        if (!settled) append(", ").append(MoneyFormat.spoken(magnitude, currentLocale()))
        if (dateLabel != null) append(", ").append(dateLabel)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .testTag("party_row_${party.partyId}")
            .clip(FieldShape)
            .background(if (pressed) c.surfaceSunken else androidx.compose.ui.graphics.Color.Transparent)
            .then(
                if (onClick != null || onLongClick != null) {
                    Modifier.combinedClickable(
                        interactionSource = interaction,
                        indication = LocalIndication.current,
                        onClick = { onClick?.invoke() },
                        onLongClick = if (onLongClick != null) {
                            {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onLongClick()
                            }
                        } else null,
                    )
                } else Modifier,
            )
            .semantics(mergeDescendants = true) {
                contentDescription = description
                if (onClick != null) role = Role.Button
            },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = ListRowMinHeight)
                .padding(horizontal = spacing.m, vertical = spacing.m),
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
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                    color = scheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = secondary,
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (overdue) {
                    Row(
                        modifier = Modifier.padding(top = spacing.xs),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = c.overdue,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = stringResource(R.string.sort_most_due),
                            style = MaterialTheme.typography.bodySmall,
                            color = c.overdue,
                            maxLines = 1,
                        )
                    }
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                if (settled) {
                    Icon(
                        Icons.Rounded.Check,
                        contentDescription = null,
                        tint = scheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                } else {
                    FitAmountText(
                        text = MoneyFormat.rupees(magnitude),
                        style = LocalHisaabText.current.amountRow,
                        color = tone.color(),
                    )
                }
                Text(
                    text = statusWord,
                    style = LocalHisaabText.current.amountSmall,
                    color = if (settled) scheme.onSurfaceVariant else tone.color(),
                    maxLines = 1,
                )
            }
        }
        HorizontalDivider(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 76.dp),
            thickness = 1.dp,
            color = scheme.outlineVariant,
        )
    }
}

@PreviewHisaab
@Composable
private fun PartyRowPreview() = HisaabPreviewSurface {
    Column {
        PartyRow(
            party = PartySummary(
                partyId = "p1",
                name = "Sharma Kirana Store",
                phone = null,
                type = PartyType.CUSTOMER,
                netPaise = 12_500_00L,
                updatedAt = System.currentTimeMillis() - 3L * 24L * 60L * 60L * 1000L,
            ),
            onClick = {},
        )
        PartyRow(
            party = PartySummary(
                partyId = "p2",
                name = "राम किशन",
                phone = null,
                type = PartyType.CUSTOMER,
                netPaise = -450_00L,
                updatedAt = System.currentTimeMillis(),
            ),
            onClick = {},
        )
        PartyRow(
            party = PartySummary(
                partyId = "p3",
                name = "Patel General",
                phone = null,
                type = PartyType.SUPPLIER,
                netPaise = 0L,
            ),
            onClick = {},
        )
    }
}
