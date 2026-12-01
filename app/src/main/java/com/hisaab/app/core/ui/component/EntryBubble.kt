@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)

package com.hisaab.app.core.ui.component

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.SouthWest
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import androidx.compose.ui.unit.sp
import com.hisaab.app.R
import com.hisaab.app.core.ui.preview.HisaabPreviewSurface
import com.hisaab.app.core.ui.preview.PreviewHisaab
import com.hisaab.app.core.ui.theme.Hisaab
import com.hisaab.app.core.ui.theme.LocalHisaabSpacing
import com.hisaab.app.core.ui.theme.LocalHisaabText
import com.hisaab.app.core.ui.theme.MoneyTone
import com.hisaab.app.core.ui.theme.rowTone
import com.hisaab.app.core.util.MoneyFormat
import com.hisaab.app.domain.model.EntryType
import kotlin.math.abs

/** UI copy of one ledger line. The feature maps a `LedgerLine` into this before drawing. */
data class EntryUi(
    val type: EntryType,
    val amountPaise: Long,
    val timeLabel: String,
    val runningPaise: Long,
    val id: String = "",
    val note: String? = null,
    val photoAttached: Boolean = false,
)

/**
 * Chat-like ledger line (docs §9.7). GOT sits on the left in `lenaSoft`, GAVE on the right in
 * `denaSoft`; the screen-edge corner drops from 20dp to 6dp to make a tail without a triangle.
 *
 * On a soft container the dark ink of the same hue family (`onLenaSoft` / `onDenaSoft`) is
 * used for the arrow, the word and the amount: `lena` / `dena` on `lenaSoft` / `denaSoft`
 * fails WCAG AA. The arrow and the word are always drawn, so colour is never the only signal.
 */
@Composable
fun EntryBubble(
    entry: EntryUi,
    playWriteIn: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
) {
    val c = Hisaab.colors
    val spacing = LocalHisaabSpacing.current
    val haptic = LocalHapticFeedback.current
    val isGot = entry.type == EntryType.GOT
    val tone = entry.type.rowTone()
    val container = if (tone == MoneyTone.Lena) c.lenaSoft else c.denaSoft
    // onLenaSoft / onDenaSoft are the AA-safe inks on these containers (§4.7 rule 4).
    val ink = if (tone == MoneyTone.Lena) c.onLenaSoft else c.onDenaSoft
    val word = stringResource(if (isGot) R.string.ledger_got_label else R.string.ledger_gave_label)
    val spoken = MoneyFormat.spoken(entry.amountPaise, currentLocale())
    val running = stringResource(
        R.string.cd_running_balance,
        MoneyFormat.rupees(abs(entry.runningPaise)),
    )
    val description = buildString {
        append(word).append(", ").append(spoken)
        if (!entry.note.isNullOrBlank()) append(", ").append(entry.note)
        append(", ").append(running)
    }
    val shape = RoundedCornerShape(
        topStart = 20.dp,
        topEnd = 20.dp,
        bottomStart = if (isGot) 6.dp else 20.dp,
        bottomEnd = if (isGot) 20.dp else 6.dp,
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = spacing.xl, vertical = spacing.xs),
        horizontalAlignment = if (isGot) Alignment.Start else Alignment.End,
    ) {
        BoxWithConstraints {
            Box(
                modifier = Modifier
                    .widthIn(max = minOf(300.dp, maxWidth * 0.78f))
                    .clip(shape)
                    .background(container)
                    .combinedClickable(
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                        indication = LocalIndication.current,
                        onClick = onClick,
                        onLongClick = if (onLongClick != null) {
                            {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onLongClick()
                            }
                        } else null,
                    )
                    .testTag("entry_bubble_${entry.id}")
                    .semantics(mergeDescendants = true) {
                        contentDescription = description
                        role = Role.Button
                    },
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = spacing.l, vertical = spacing.m),
                    verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(spacing.xs),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (isGot) Icons.Rounded.SouthWest else Icons.Rounded.NorthEast,
                            contentDescription = null,
                            tint = ink,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = word,
                            style = MaterialTheme.typography.labelLarge,
                            color = ink,
                            maxLines = 1,
                        )
                    }
                    InkRevealText(
                        text = MoneyFormat.rupees(entry.amountPaise),
                        style = LocalHisaabText.current.amountRow.copy(fontSize = 20.sp),
                        color = ink,
                        play = playWriteIn,
                        onFinished = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        },
                        contentDescription = spoken,
                    )
                    if (!entry.note.isNullOrBlank()) {
                        Text(
                            text = entry.note,
                            style = MaterialTheme.typography.bodyMedium,
                            color = ink,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (entry.timeLabel.isNotBlank()) {
                        Text(
                            text = entry.timeLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
        Text(
            text = running,
            style = LocalHisaabText.current.amountSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = spacing.xs, start = spacing.xs, end = spacing.xs),
        )
    }
}

@PreviewHisaab
@Composable
private fun EntryBubblePreview() = HisaabPreviewSurface {
    Column {
        EntryBubble(
            entry = EntryUi(
                type = EntryType.GOT,
                amountPaise = 500_00L,
                timeLabel = "10:42 AM",
                runningPaise = 1_800_00L,
                note = "Cash",
            ),
            playWriteIn = false,
            onClick = {},
        )
        EntryBubble(
            entry = EntryUi(
                type = EntryType.GAVE,
                amountPaise = 1_250_50L,
                timeLabel = "Kal, 6:10 PM",
                runningPaise = 1_250_50L,
                note = "Atta aur cheeni",
            ),
            playWriteIn = false,
            onClick = {},
        )
    }
}
