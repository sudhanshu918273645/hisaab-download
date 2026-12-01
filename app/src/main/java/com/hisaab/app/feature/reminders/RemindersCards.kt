package com.hisaab.app.feature.reminders

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Send
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hisaab.app.R
import com.hisaab.app.core.ui.component.AmountText
import com.hisaab.app.core.ui.component.FitAmountText
import com.hisaab.app.core.ui.component.PartyAvatar
import com.hisaab.app.core.ui.component.StatusTag
import com.hisaab.app.core.ui.component.button.HisaabButton
import com.hisaab.app.core.ui.component.currentLocale
import com.hisaab.app.core.ui.preview.HisaabPreviewSurface
import com.hisaab.app.core.ui.preview.PreviewHisaab
import com.hisaab.app.core.ui.theme.CardShape
import com.hisaab.app.core.ui.theme.ChipShape
import com.hisaab.app.core.ui.theme.FullShape
import com.hisaab.app.core.ui.theme.HeroShape
import com.hisaab.app.core.ui.theme.Hisaab
import com.hisaab.app.core.ui.theme.LocalHisaabSpacing
import com.hisaab.app.core.ui.theme.LocalHisaabText
import com.hisaab.app.core.ui.theme.balanceTone
import com.hisaab.app.core.util.MoneyFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * The two cards the Reminders tab is built from, ported from the Stitch screen with Hisaab
 * tokens only: emerald gradient summary + white reminder cards.
 *
 * The card's send actions now open the real reminder sheet with the tapped row. Only the
 * "send all" shortcut is still a coming-later placeholder, and it says so honestly.
 */

/** "Pending today / ₹14,250 / across 4 parties" plus the disabled send-all control. */
@Composable
internal fun ReminderSummaryCard(
    paise: Long,
    partyCount: Int,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalHisaabSpacing.current
    val c = Hisaab.colors
    val scheme = MaterialTheme.colorScheme
    val label = stringResource(R.string.reminders_summary_label)
    val partiesText = stringResource(R.string.reminders_summary_parties, partyCount)
    val sendAllLabel = stringResource(R.string.reminders_send_all)
    val sendAllDescription = stringResource(R.string.cd_coming_later, sendAllLabel)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(HeroShape)
            .background(Brush.linearGradient(listOf(c.heroStart, c.heroEnd)))
            .padding(spacing.l),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(spacing.m)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(spacing.xxs),
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        color = c.onHeroMuted,
                        maxLines = 1,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(spacing.s),
                    ) {
                        FitAmountText(
                            text = MoneyFormat.rupees(paise),
                            style = LocalHisaabText.current.displayAmount,
                            color = c.onHero,
                            contentDescription = MoneyFormat.spoken(paise, currentLocale()),
                        )
                        Text(
                            text = partiesText,
                            style = MaterialTheme.typography.labelMedium,
                            color = c.onHeroMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                // Stitch's bell badge. Decorative: the tab icon already carries the meaning.
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(FullShape)
                        .background(c.onHero.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        tint = c.onHero,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }

            HisaabButton(
                onClick = { /* V1 placeholder: no intent is ever fired. */ },
                text = sendAllLabel,
                containerColor = scheme.surface,
                contentColor = scheme.primary,
                enabled = false,
                contentDescription = sendAllDescription,
                leading = {
                    Icon(
                        imageVector = Icons.Rounded.Chat,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                },
            )
        }
    }
}

/** One party: avatar, name, phone, balance, due-date pill and two actions that open the sheet. */
@Composable
internal fun ReminderCard(
    row: ReminderRowUi,
    today: Long,
    onOpenSheet: () -> Unit,
    onSend: (ReminderChannel) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalHisaabSpacing.current
    val scheme = MaterialTheme.colorScheme
    val whatsappLabel = stringResource(R.string.cd_whatsapp)
    val smsLabel = stringResource(R.string.reminder_send_sms)
    val due = reminderDueLabel(row = row, today = today)

    Surface(
        onClick = onOpenSheet,
        modifier = modifier.fillMaxWidth(),
        shape = CardShape,
        color = scheme.surface,
        border = BorderStroke(width = 1.dp, color = scheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(spacing.m),
            verticalArrangement = Arrangement.spacedBy(spacing.m),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.m),
                verticalAlignment = Alignment.Top,
            ) {
                PartyAvatar(name = row.name, size = 44.dp)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(spacing.xxs),
                ) {
                    Text(
                        text = row.name,
                        style = MaterialTheme.typography.bodyLarge,
                        color = scheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (!row.phone.isNullOrBlank()) {
                        Text(
                            text = row.phone,
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(spacing.xs),
                ) {
                    AmountText(paise = row.netPaise, tone = balanceTone(row.netPaise))
                    DueTag(row = row, today = today, label = due)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.s),
            ) {
                HisaabButton(
                    onClick = { onSend(ReminderChannel.WHATSAPP) },
                    text = whatsappLabel,
                    containerColor = scheme.primary,
                    contentColor = scheme.onPrimary,
                    contentDescription = whatsappLabel,
                    modifier = Modifier.weight(1f),
                    leading = {
                        Icon(
                            imageVector = Icons.Rounded.Chat,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    },
                )
                HisaabButton(
                    onClick = { onSend(ReminderChannel.SMS) },
                    text = smsLabel,
                    containerColor = scheme.primaryContainer,
                    contentColor = scheme.onPrimaryContainer,
                    contentDescription = smsLabel,
                    modifier = Modifier.weight(1f),
                    leading = {
                        Icon(
                            imageVector = Icons.Rounded.Send,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    },
                )
            }
        }
    }
}

/** The due-date caption, rendered as the pill Stitch puts under the amount. */
@Composable
private fun DueTag(
    row: ReminderRowUi,
    today: Long,
    label: String,
) {
    val scheme = MaterialTheme.colorScheme
    val c = Hisaab.colors
    val overdue = row.hasDueDate && !row.done && row.dueDate < today
    val dueToday = row.hasDueDate && !row.done && row.dueDate == today

    val container = when {
        row.done -> scheme.surfaceVariant
        overdue -> scheme.errorContainer
        dueToday -> c.marigoldSoft
        else -> scheme.surfaceVariant
    }
    val ink = when {
        row.done -> scheme.onSurfaceVariant
        overdue -> scheme.onErrorContainer
        dueToday -> scheme.onSurfaceVariant
        else -> scheme.onSurfaceVariant
    }

    StatusTag(
        label = label,
        containerColor = container,
        contentColor = ink,
        icon = if (overdue || dueToday) {
            {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(ChipShape)
                            .background(if (overdue) scheme.error else c.marigold),
                    )
                }
            }
        } else {
            null
        },
    )
}

/**
 * "Overdue 3 days" / "Due today" / "Due tomorrow" / "Due 5 Dec 2026" / "Done".
 * Every word comes from a string resource; the date is locale-formatted.
 */
@Composable
internal fun reminderDueLabel(row: ReminderRowUi, today: Long): String = when {
    !row.hasDueDate -> stringResource(R.string.reminders_status_no_date)
    row.done -> stringResource(R.string.action_done)
    row.dueDate < today -> stringResource(
        R.string.reminders_status_overdue,
        (today - row.dueDate).toInt(),
    )
    row.dueDate == today -> stringResource(R.string.reminders_status_today)
    row.dueDate == today + 1L -> stringResource(R.string.reminders_status_tomorrow)
    else -> stringResource(
        R.string.reminders_status_due_on,
        DateTimeFormatter
            .ofPattern("d MMM yyyy", currentLocale())
            .format(LocalDate.ofEpochDay(row.dueDate)),
    )
}

@PreviewHisaab
@Composable
private fun ReminderSummaryCardPreview() = HisaabPreviewSurface {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        ReminderSummaryCard(paise = 14_250_00L, partyCount = 4)
    }
}

@PreviewHisaab
@Composable
private fun ReminderCardPreview() = HisaabPreviewSurface {
    val today = LocalDate.now().toEpochDay()
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ReminderCard(
            row = ReminderRowUi(
                reminderId = "r1",
                partyId = "1",
                name = "Anita Bansal",
                phone = "+91 98204 51209",
                netPaise = 8_450_00L,
                dueDate = today,
                done = false,
            ),
            today = today,
            onOpenSheet = {},
            onSend = {},
        )
        ReminderCard(
            row = ReminderRowUi(
                reminderId = "r2",
                partyId = "2",
                name = "Rajesh Sharma",
                phone = "+91 98112 77341",
                netPaise = -3_200_00L,
                dueDate = today - 2L,
                done = false,
            ),
            today = today,
            onOpenSheet = {},
            onSend = {},
        )
        ReminderCard(
            row = ReminderRowUi(
                reminderId = "r3",
                partyId = "3",
                name = "Priya Kirana Store",
                phone = null,
                netPaise = 0L,
                dueDate = today - 5L,
                done = true,
            ),
            today = today,
            onOpenSheet = {},
            onSend = {},
        )
    }
}
