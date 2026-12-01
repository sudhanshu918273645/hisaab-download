package com.hisaab.app.feature.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.SouthWest
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.hisaab.app.R
import com.hisaab.app.core.ui.component.AmountText
import com.hisaab.app.core.ui.component.HisaabTextField
import com.hisaab.app.core.ui.component.PartyAvatar
import com.hisaab.app.core.ui.component.StatusTag
import com.hisaab.app.core.ui.component.button.HisaabButton
import com.hisaab.app.core.ui.theme.ButtonShape
import com.hisaab.app.core.ui.theme.CardShape
import com.hisaab.app.core.ui.theme.ChipShape
import com.hisaab.app.core.ui.theme.FieldShape
import com.hisaab.app.core.ui.theme.FullShape
import com.hisaab.app.core.ui.theme.Hisaab
import com.hisaab.app.core.ui.theme.LocalHisaabSpacing
import com.hisaab.app.core.ui.theme.LocalHisaabText
import com.hisaab.app.core.ui.theme.MoneyTone
import com.hisaab.app.core.util.MoneyFormat
import com.hisaab.app.domain.model.EntryType

/**
 * Review sheet for a spoken entry.
 *
 * The top card is the point of the screen: it shows exactly what will be written to the
 * khata, in the money colour of the direction — green when money came in, red when it went
 * out. Every field below edits that card live, so the shopkeeper never has to imagine the
 * result. Colour never works alone: the arrow and the word carry the same meaning.
 */
@Composable
internal fun VoiceConfirmSheet(
    transcript: String,
    amountText: String,
    type: EntryType,
    partyName: String,
    matchedParty: String?,
    customerNames: List<String>,
    onAmountChange: (String) -> Unit,
    onTypeChange: (EntryType) -> Unit,
    onPartyChange: (String) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
) {
    val spacing = LocalHisaabSpacing.current
    val got = type == EntryType.GOT
    val tone = if (got) MoneyTone.Lena else MoneyTone.Dena
    val soft = if (got) Hisaab.colors.lenaSoft else Hisaab.colors.denaSoft
    val ink = if (got) Hisaab.colors.onLenaSoft else Hisaab.colors.onDenaSoft
    val strong = if (got) Hisaab.colors.lena else Hisaab.colors.dena
    val onStrong = if (got) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onError
    val paise = MoneyFormat.parseRupeesToPaise(amountText) ?: 0L
    val canSave = paise > 0L && partyName.isNotBlank()
    val suggestions = remember(customerNames, partyName) {
        val query = partyName.trim()
        val pool = if (query.isEmpty()) {
            customerNames
        } else {
            customerNames.filter { it.contains(query, ignoreCase = true) }
        }
        pool.take(8)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        Box(
            modifier = Modifier.fillMaxSize().imePadding(),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Surface(
                shape = com.hisaab.app.core.ui.theme.SheetShape,
                color = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
                tonalElevation = 3.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(Unit) { detectTapGestures { } },
            ) {
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = spacing.screenH, vertical = spacing.l)
                        .navigationBarsPadding(),
                    verticalArrangement = Arrangement.spacedBy(spacing.m),
                ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .width(spacing.x4)
                            .height(spacing.xs)
                            .clip(FullShape)
                            .background(MaterialTheme.colorScheme.outlineVariant),
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = stringResource(R.string.voice_title),
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.action_close),
                            )
                        }
                    }

                    Surface(
                        shape = FieldShape,
                        color = Hisaab.colors.surfaceSunken,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(
                                horizontal = spacing.m,
                                vertical = spacing.s,
                            ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(spacing.s),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Mic,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(spacing.xl),
                            )
                            Text(
                                text = stringResource(R.string.voice_heard, transcript),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    Surface(
                        shape = CardShape,
                        color = soft,
                        contentColor = ink,
                        border = BorderStroke(1.dp, strong.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(spacing.l),
                            verticalArrangement = Arrangement.spacedBy(spacing.xs),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(spacing.s),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(spacing.x3)
                                        .clip(FullShape)
                                        .background(strong),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = if (got) Icons.Rounded.SouthWest
                                        else Icons.Rounded.NorthEast,
                                        contentDescription = null,
                                        tint = onStrong,
                                        modifier = Modifier.size(spacing.xl),
                                    )
                                }
                                Text(
                                    text = stringResource(
                                        if (got) R.string.voice_got else R.string.voice_gave,
                                    ),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ink,
                                )
                            }
                            AmountText(
                                paise = paise,
                                tone = tone,
                                style = LocalHisaabText.current.displayAmount,
                                color = ink,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(spacing.s),
                            ) {
                                PartyAvatar(
                                    name = partyName.ifBlank { "?" },
                                    size = spacing.x3,
                                )
                                Text(
                                    text = partyName.ifBlank {
                                        stringResource(R.string.voice_party_name_label)
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ink,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(ButtonShape)
                            .background(Hisaab.colors.surfaceSunken)
                            .padding(spacing.xs),
                        horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                    ) {
                        VoiceTypeSegment(
                            got = true,
                            selected = got,
                            onClick = { onTypeChange(EntryType.GOT) },
                            modifier = Modifier.weight(1f),
                        )
                        VoiceTypeSegment(
                            got = false,
                            selected = !got,
                            onClick = { onTypeChange(EntryType.GAVE) },
                            modifier = Modifier.weight(1f),
                        )
                    }

                    HisaabTextField(
                        value = amountText,
                        onValueChange = onAmountChange,
                        label = stringResource(R.string.voice_amount_label),
                        prefix = "₹",
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Next,
                        ),
                    )

                    HisaabTextField(
                        value = partyName,
                        onValueChange = onPartyChange,
                        label = stringResource(R.string.voice_party_name_label),
                    )

                    when {
                        matchedParty != null -> StatusTag(
                            label = stringResource(R.string.voice_matched_party, matchedParty),
                            containerColor = Hisaab.colors.lenaSoft,
                            contentColor = Hisaab.colors.onLenaSoft,
                            icon = {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = Hisaab.colors.lena,
                                    modifier = Modifier.size(16.dp),
                                )
                            },
                        )

                        partyName.isNotBlank() -> StatusTag(
                            label = stringResource(R.string.voice_new_party_hint),
                            containerColor = Hisaab.colors.marigoldSoft,
                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                        )
                    }

                    if (suggestions.isNotEmpty()) {
                        Text(
                            text = stringResource(R.string.voice_pick_party),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(spacing.s),
                        ) {
                            suggestions.forEach { name ->
                                val picked = name.equals(partyName, ignoreCase = true)
                                Surface(
                                    onClick = { onPartyChange(name) },
                                    shape = ChipShape,
                                    color = if (picked) Hisaab.colors.lenaSoft
                                    else Hisaab.colors.surfaceSunken,
                                    contentColor = if (picked) Hisaab.colors.onLenaSoft
                                    else MaterialTheme.colorScheme.onSurface,
                                    border = BorderStroke(
                                        width = 1.dp,
                                        color = if (picked) Hisaab.colors.lena.copy(alpha = 0.45f)
                                        else MaterialTheme.colorScheme.outline,
                                    ),
                                ) {
                                    Text(
                                        text = name,
                                        style = MaterialTheme.typography.labelLarge,
                                        maxLines = 1,
                                        modifier = Modifier.padding(
                                            horizontal = spacing.m,
                                            vertical = spacing.s,
                                        ),
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(spacing.s),
                    ) {
                        HisaabButton(
                            onClick = onDismiss,
                            text = stringResource(R.string.action_cancel),
                            containerColor = Hisaab.colors.surfaceSunken,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                            minHeight = spacing.button,
                        )
                        HisaabButton(
                            onClick = onSave,
                            text = stringResource(R.string.action_save),
                            containerColor = strong,
                            contentColor = onStrong,
                            modifier = Modifier.weight(1.6f),
                            enabled = canSave,
                            minHeight = spacing.button,
                            leading = {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                )
                            },
                        )
                    }

                    Spacer(modifier = Modifier.height(spacing.xxs))
                }
            }
        }
    }
}

/** One half of the direction switch: filled in the money colour only when selected. */
@Composable
private fun VoiceTypeSegment(
    got: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalHisaabSpacing.current
    val soft = if (got) Hisaab.colors.lenaSoft else Hisaab.colors.denaSoft
    val ink = if (got) Hisaab.colors.onLenaSoft else Hisaab.colors.onDenaSoft
    val strong = if (got) Hisaab.colors.lena else Hisaab.colors.dena

    Surface(
        onClick = onClick,
        shape = ButtonShape,
        color = if (selected) soft else Color.Transparent,
        contentColor = if (selected) ink else MaterialTheme.colorScheme.onSurfaceVariant,
        border = if (selected) BorderStroke(1.dp, strong.copy(alpha = 0.45f)) else null,
        modifier = modifier.heightIn(min = spacing.touch),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = spacing.m),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = if (got) Icons.Rounded.SouthWest else Icons.Rounded.NorthEast,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(spacing.s))
            Text(
                text = stringResource(if (got) R.string.voice_got else R.string.voice_gave),
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
