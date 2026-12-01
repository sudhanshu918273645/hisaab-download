package com.hisaab.app.core.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hisaab.app.R
import com.hisaab.app.core.ui.theme.AmountStyles
import com.hisaab.app.core.ui.theme.ListRowMinHeight
import com.hisaab.app.core.ui.theme.LocalHisaabColors
import com.hisaab.app.core.util.MoneyFormat

/**
 * One ledger entry: type badge, note + time, amount + running balance.
 *
 * The whole row is a single TalkBack node so a screen reader says
 * "You gave ₹500, Sharma ji, running balance ₹1,500" instead of reading five fragments.
 */
@Composable
fun EntryRow(
    note: String?,
    timeLabel: String,
    amountPaise: Long,
    runningBalancePaise: Long,
    isGave: Boolean,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val palette = LocalHisaabColors.current
    val visual = entryRowVisual(isGave)
    val badgeBackground = visual.badgeContainer(palette)
    // The glyph sits ON the soft container: onLenaSoft / onDenaSoft clear 12:1 there,
    // while lena / dena would only clear 4.1:1. The amount on paper keeps the money ink.
    val badgeForeground = if (isGave) palette.onLenaSoft else palette.onDenaSoft
    val badgeGlyph = visual.glyph

    val typeLabel = stringResource(if (isGave) R.string.entry_gave else R.string.entry_got)
    val balanceLabel = stringResource(
        R.string.cd_running_balance,
        MoneyFormat.format(runningBalancePaise),
    )
    val description = buildString {
        append(typeLabel)
        append(' ')
        append(MoneyFormat.format(amountPaise))
        if (!note.isNullOrBlank()) {
            append(", ")
            append(note)
        }
        append(", ")
        append(balanceLabel)
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
                .heightIn(min = ListRowMinHeight)
                .padding(vertical = 14.dp, horizontal = 16.dp)
                .clearAndSetSemantics { contentDescription = description },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(badgeBackground),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = badgeGlyph,
                    color = badgeForeground,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = note?.takeIf { it.isNotBlank() } ?: typeLabel,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Clip,
                )
                Text(
                    text = timeLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                AmountText(
                    paise = visual.signedAmount(amountPaise),
                    style = AmountStyles.row,
                    color = visual.amountColor(palette),
                )
                Text(
                    text = MoneyFormat.format(runningBalancePaise),
                    style = AmountStyles.small,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        HorizontalDivider(
            modifier = Modifier.padding(start = 56.dp),
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant,
        )
    }
}
