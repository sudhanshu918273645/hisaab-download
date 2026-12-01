@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.hisaab.app.core.ui.component

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.SouthWest
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.hisaab.app.R
import com.hisaab.app.core.ui.component.button.HisaabButton
import com.hisaab.app.core.ui.preview.HisaabPreviewSurface
import com.hisaab.app.core.ui.preview.PreviewHisaab
import com.hisaab.app.core.ui.theme.ButtonShape
import com.hisaab.app.core.ui.theme.CardShape
import com.hisaab.app.core.ui.theme.ChipShape
import com.hisaab.app.core.ui.theme.FieldShape
import com.hisaab.app.core.ui.theme.FullShape
import com.hisaab.app.core.ui.theme.Hisaab
import com.hisaab.app.core.ui.theme.HisaabMotion
import com.hisaab.app.core.ui.theme.LocalHisaabSpacing
import com.hisaab.app.core.ui.theme.LocalHisaabText
import com.hisaab.app.core.ui.theme.orSnap
import com.hisaab.app.core.ui.theme.rememberReduceMotion
import com.hisaab.app.core.util.MoneyFormat
import com.hisaab.app.domain.model.EntryType
import com.hisaab.app.domain.model.PartyType
import kotlinx.coroutines.delay

internal const val BACKSPACE_KEY = "\u232B"

/** Kept for the pure key tests, which pin the old nine-digit cap. */
private const val MAX_DIGITS_LEGACY = 9

/** Entry itself allows ten whole rupees; ×100 still fits in a Long with room to spare. */
private const val MAX_DIGITS_ENTRY = 10

/** Stitch's bottom sheet corner, kept local so the shared theme ladder is untouched. */
private val EntrySheetShape = RoundedCornerShape(topStart = 34.dp, topEnd = 34.dp)

/**
 * The amount-entry sheet in the owner's Stitch visual language: white 34dp sheet, one drag
 * handle, identity card, large amount, quick add, note and date, pad and a coloured save CTA.
 *
 * GOT is emerald ("Payment received / Jama"), GAVE is rose ("Udhaar Diya (Gave)"). Every
 * payment-mode is a live note tag (no gateway involved); the bill and SMS controls stay
 * honest placeholders because the app never uploads a bill or sends an SMS itself.
 *
 * @param onSave receives whole-rupee digits converted to paise (Long), the note and the
 *   UTC-midnight date millis. Contract unchanged.
 */
@Composable
fun NumpadSheet(
    partyName: String,
    partyType: PartyType,
    onDismiss: () -> Unit,
    onSave: (amountPaise: Long, note: String?, dateMillis: Long) -> Unit,
    modifier: Modifier = Modifier,
    quickAmounts: List<Long> = emptyList(),
    initialKind: EntryType = EntryType.GOT,
    notePlaceholder: String? = null,
    todayLabel: String? = null,
    yesterdayLabel: String? = null,
    cameraLabel: String? = null,
    saveLabel: String? = null,
    saving: Boolean = false,
    partyPhone: String? = null,
    fullAmountPaise: Long? = null,
    initialAmountPaise: Long? = null,
    initialNote: String? = null,
    initialDateMillis: Long? = null,
    billPhotoName: String? = null,
    onCaptureBill: (() -> Unit)? = null,
    onRemoveBill: (() -> Unit)? = null,
) {
    val reduce = rememberReduceMotion()

    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }
    val entrance by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = HisaabMotion.spatial.orSnap(reduce),
        label = "numpad_entrance",
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        scrimColor = MaterialTheme.colorScheme.scrim.copy(alpha = 0.4f),
        shape = EntrySheetShape,
        dragHandle = {},
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight(0.92f)
                .graphicsLayer {
                    translationY = (1f - entrance) * 24.dp.toPx()
                    alpha = entrance
                },
        ) {
            NumpadContent(
                partyName = partyName,
                partyType = partyType,
                partyPhone = partyPhone,
                fullAmountPaise = fullAmountPaise,
                onDismiss = onDismiss,
                onSave = onSave,
                quickAmounts = quickAmounts,
                initialKind = initialKind,
                notePlaceholder = notePlaceholder,
                todayLabel = todayLabel,
                yesterdayLabel = yesterdayLabel,
                cameraLabel = cameraLabel,
                saveLabel = saveLabel,
                saving = saving,
                initialAmountPaise = initialAmountPaise,
                initialNote = initialNote,
                initialDateMillis = initialDateMillis,
                billPhotoName = billPhotoName,
                onCaptureBill = onCaptureBill,
                onRemoveBill = onRemoveBill,
            )
        }
    }
}

/** Sheet body, reused by [NumpadSheet] and by the design-system specimen. */
@Composable
internal fun NumpadContent(
    partyName: String,
    partyType: PartyType,
    onDismiss: () -> Unit,
    onSave: (amountPaise: Long, note: String?, dateMillis: Long) -> Unit,
    modifier: Modifier = Modifier,
    quickAmounts: List<Long> = emptyList(),
    initialKind: EntryType = EntryType.GOT,
    notePlaceholder: String? = null,
    todayLabel: String? = null,
    yesterdayLabel: String? = null,
    cameraLabel: String? = null,
    saveLabel: String? = null,
    saving: Boolean = false,
    showDragHandle: Boolean = true,
    partyPhone: String? = null,
    fullAmountPaise: Long? = null,
    initialAmountPaise: Long? = null,
    initialNote: String? = null,
    initialDateMillis: Long? = null,
    billPhotoName: String? = null,
    onCaptureBill: (() -> Unit)? = null,
    onRemoveBill: (() -> Unit)? = null,
) {
    val scheme = MaterialTheme.colorScheme
    val c = Hisaab.colors
    val spacing = LocalHisaabSpacing.current
    val reduce = rememberReduceMotion()
    val saveHaptic = LocalHapticFeedback.current

    // Editing pre-fills the exact saved values; adding a new entry starts empty.
    var digits by rememberSaveable {
        mutableStateOf(initialAmountPaise?.takeIf { it > 0L }?.let { (it / 100L).toString() }.orEmpty())
    }
    var note by rememberSaveable { mutableStateOf(initialNote.orEmpty()) }
    var dateMillis by rememberSaveable {
        mutableStateOf(initialDateMillis ?: todayUtcMillis())
    }
    var pendingSave by remember { mutableStateOf(false) }

    val amountPaise = digitsToPaise(digits)
    val canSave = amountPaise > 0L && !saving && !pendingSave
    val spoken = MoneyFormat.spoken(amountPaise, currentLocale())
    val toneFill = if (initialKind == EntryType.GOT) c.lena else c.dena

    LaunchedEffect(pendingSave, saving) {
        if (pendingSave && !saving) {
            delay(if (reduce) 0L else HisaabMotion.fadeMs.toLong())
            onDismiss()
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(scheme.surface)
            .verticalScroll(rememberScrollState()),
    ) {
        if (showDragHandle) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(spacing.s),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp, 5.dp)
                        .clip(FullShape)
                        .background(c.outlineStrong),
                )
            }
        }

        NumpadHeader(
            partyName = partyName,
            partyType = partyType,
            partyPhone = partyPhone,
            kind = initialKind,
        )

        AmountPanel(
            amountPaise = amountPaise,
            spoken = spoken,
            kind = initialKind,
            empty = digits.isEmpty(),
        )

        QuickAmountRow(
            amounts = quickAmounts,
            kind = initialKind,
            fullAmountPaise = fullAmountPaise,
            onPick = { paise ->
                digits = (paise / 100L).coerceAtLeast(0L).toString().take(MAX_DIGITS_ENTRY)
            },
        )

        if (initialKind == EntryType.GOT) {
            val modes = listOf(
                stringResource(R.string.numpad_mode_cash),
                stringResource(R.string.numpad_mode_upi),
                stringResource(R.string.numpad_mode_bank),
                stringResource(R.string.numpad_mode_cheque),
            )
            PaymentModeRow(
                modes = modes,
                selected = modes.firstOrNull { note.contains(it, ignoreCase = true) },
                onSelect = { label -> note = togglePaymentMode(note, label, modes) },
            )
        }

        NoteDateRow(
            note = note,
            onNoteChange = { note = it },
            dateMillis = dateMillis,
            onDateChange = { dateMillis = it },
            notePlaceholder = notePlaceholder,
            todayLabel = todayLabel,
            yesterdayLabel = yesterdayLabel,
            cameraLabel = cameraLabel,
            kind = initialKind,
            billPhotoName = billPhotoName,
            onCaptureBill = onCaptureBill,
            onRemoveBill = onRemoveBill,
        )

        QuickNoteRow(kind = initialKind, onPick = { tag ->
            note = if (note.isBlank()) tag else "$note, $tag"
        })

        SmsComingLater()

        NumpadGrid(
            onDigit = { key -> digits = appendKey(digits, key, MAX_DIGITS_ENTRY) },
            onClear = { digits = "" },
        )

        HisaabButton(
            onClick = {
                saveHaptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                pendingSave = true
                onSave(amountPaise, note.trim().takeIf { it.isNotBlank() }, dateMillis)
            },
            text = saveLabel ?: if (initialKind == EntryType.GAVE) {
                stringResource(R.string.numpad_save_credit)
            } else {
                stringResource(R.string.action_save)
            },
            containerColor = toneFill,
            contentColor = scheme.onPrimary,
            enabled = canSave,
            loading = saving || pendingSave,
            minHeight = spacing.x5,
            modifier = Modifier.padding(horizontal = spacing.l, vertical = spacing.m),
        )
    }
}

/** Real party identity and a static, kind-coloured badge. No fake rating or verified claim. */
@Composable
private fun NumpadHeader(
    partyName: String,
    partyType: PartyType,
    partyPhone: String?,
    kind: EntryType,
    modifier: Modifier = Modifier,
) {
    val c = Hisaab.colors
    val scheme = MaterialTheme.colorScheme
    val spacing = LocalHisaabSpacing.current
    val tone = if (kind == EntryType.GOT) c.lena else c.dena
    val soft = if (kind == EntryType.GOT) c.lenaSoft else c.denaSoft
    val ink = if (kind == EntryType.GOT) c.onLenaSoft else c.onDenaSoft
    val kindLabel = stringResource(
        if (kind == EntryType.GOT) R.string.entry_got_pill_short else R.string.entry_udhaar_gave_pill,
    )
    val partyTag = stringResource(
        if (partyType == PartyType.SUPPLIER) R.string.tab_suppliers else R.string.tab_customers,
    )

    Surface(
        shape = CardShape,
        color = scheme.surface,
        contentColor = scheme.onSurface,
        border = BorderStroke(1.dp, scheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = spacing.screenH, vertical = spacing.s),
    ) {
        Column {
            Row(
                modifier = Modifier.padding(spacing.m),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(spacing.s),
            ) {
                PartyAvatar(name = partyName, size = 44.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = partyName,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold),
                        color = scheme.onSurface,
                        maxLines = 2,
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(spacing.s),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (!partyPhone.isNullOrBlank()) {
                            Text(
                                text = partyPhone,
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onSurfaceVariant,
                                maxLines = 1,
                            )
                        }
                        Text(
                            text = partyTag,
                            style = MaterialTheme.typography.labelMedium,
                            color = scheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
                Surface(
                    shape = ChipShape,
                    color = soft,
                    contentColor = ink,
                    border = BorderStroke(1.dp, tone.copy(alpha = 0.35f)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = spacing.s, vertical = spacing.xs),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                    ) {
                        Icon(
                            imageVector = if (kind == EntryType.GOT) Icons.Rounded.SouthWest else Icons.Rounded.NorthEast,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(text = kindLabel, style = MaterialTheme.typography.labelMedium, maxLines = 1)
                    }
                }
            }
        }
    }
}

/** GOT: centred amount on white. GAVE: rose-tinted panel with a "credit amount" label. */
@Composable
private fun AmountPanel(
    amountPaise: Long,
    spoken: String,
    kind: EntryType,
    empty: Boolean,
    modifier: Modifier = Modifier,
) {
    val c = Hisaab.colors
    val scheme = MaterialTheme.colorScheme
    val spacing = LocalHisaabSpacing.current
    val accent = if (kind == EntryType.GOT) c.lena else c.dena
    val digits = MoneyFormat.format(amountPaise, withSymbol = false)

    if (kind == EntryType.GOT) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = spacing.l, vertical = spacing.s)
                .semantics(mergeDescendants = true) { contentDescription = spoken },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = MoneyFormat.SYMBOL,
                    style = LocalHisaabText.current.numpadAmount.copy(
                        fontSize = LocalHisaabText.current.numpadAmount.fontSize * 0.62f,
                    ),
                    color = scheme.onSurfaceVariant,
                )
                FitAmountText(
                    text = digits,
                    style = LocalHisaabText.current.numpadAmount,
                    color = scheme.onSurface,
                    contentDescription = spoken,
                    modifier = Modifier.widthIn(max = 280.dp),
                )
                if (empty) Caret(color = accent)
            }
            Text(
                text = spoken,
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 2,
            )
        }
    } else {
        Surface(
            shape = CardShape,
            color = c.denaSoft,
            contentColor = c.onDenaSoft,
            border = BorderStroke(1.dp, c.dena.copy(alpha = 0.18f)),
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = spacing.screenH, vertical = spacing.s)
                .semantics(mergeDescendants = true) { contentDescription = spoken },
        ) {
            Column(modifier = Modifier.padding(spacing.m)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stringResource(R.string.numpad_credit_amount_label),
                        style = MaterialTheme.typography.labelMedium,
                        color = c.onDenaSoft,
                        maxLines = 1,
                    )
                    Text(
                        text = spoken,
                        style = MaterialTheme.typography.labelMedium,
                        color = c.onDenaSoft,
                        maxLines = 2,
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End,
                ) {
                    Text(
                        text = MoneyFormat.SYMBOL,
                        style = LocalHisaabText.current.numpadAmount.copy(
                            fontSize = LocalHisaabText.current.numpadAmount.fontSize * 0.72f,
                        ),
                        color = scheme.onSurfaceVariant,
                    )
                    FitAmountText(
                        text = digits,
                        style = LocalHisaabText.current.numpadAmount,
                        color = scheme.onSurface,
                        contentDescription = spoken,
                        horizontalAlignment = Alignment.End,
                        modifier = Modifier.widthIn(max = 280.dp),
                    )
                    if (empty) Caret(color = accent)
                }
            }
        }
    }
}

/** Blinks only while the field is empty; reduced motion makes it a static bar. */
@Composable
private fun Caret(color: Color, modifier: Modifier = Modifier) {
    val reduce = rememberReduceMotion()
    val alpha: androidx.compose.runtime.State<Float> = if (reduce) {
        remember { mutableFloatStateOf(1f) }
    } else {
        androidx.compose.animation.core.rememberInfiniteTransition(label = "numpad_caret")
            .animateFloat(
                initialValue = 1f,
                targetValue = 0f,
                animationSpec = infiniteRepeatable(tween(560), RepeatMode.Reverse),
                label = "caret_blink",
            )
    }
    val shown by alpha
    Box(
        modifier = modifier
            .padding(start = 2.dp)
            .size(width = 3.dp, height = 36.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(color)
            .graphicsLayer { this.alpha = shown }
            .clearAndSetSemantics {},
    )
}

/** Real recent amounts (or the Stitch defaults when the party has none). Never fabricated dues. */
@Composable
private fun QuickAmountRow(
    amounts: List<Long>,
    kind: EntryType,
    onPick: (Long) -> Unit,
    modifier: Modifier = Modifier,
    fullAmountPaise: Long? = null,
) {
    val c = Hisaab.colors
    val scheme = MaterialTheme.colorScheme
    val spacing = LocalHisaabSpacing.current
    val haptic = LocalHapticFeedback.current
    val locale = currentLocale()
    val fallback = if (kind == EntryType.GOT) {
        listOf(500_00L, 1_000_00L, 2_000_00L)
    } else {
        listOf(100_00L, 500_00L, 1_000_00L, 5_000_00L)
    }
    val chips = if (amounts.isEmpty()) fallback else amounts.take(if (kind == EntryType.GOT) 3 else 4)
    val full = fullAmountPaise
    val showFull = kind == EntryType.GOT && full != null && full > 0L
    // Hoisted: stringResource is composable and cannot be called from a click/semantics lambda.
    val fullLabel = if (showFull && full != null) {
        stringResource(R.string.entry_full_amount, MoneyFormat.format(full, withSymbol = false))
    } else {
        null
    }
    val fullSpoken = if (showFull && full != null) MoneyFormat.spoken(full, locale) else null

    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = spacing.screenH, vertical = spacing.xs),
        horizontalArrangement = Arrangement.spacedBy(spacing.s),
    ) {
        chips.forEach { paise ->
            val label = MoneyFormat.signed(paise)
            val spoken = MoneyFormat.spoken(paise, locale)
            Surface(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onPick(paise)
                },
                shape = ButtonShape,
                color = c.surfaceSunken,
                contentColor = scheme.onSurfaceVariant,
                modifier = Modifier
                    .heightIn(min = spacing.touch)
                    .semantics(mergeDescendants = true) {
                        role = Role.Button
                        contentDescription = spoken
                    },
            ) {
                Box(
                    Modifier.padding(horizontal = spacing.m),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(text = label, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                }
            }
        }
        if (showFull && full != null && fullLabel != null && fullSpoken != null) {
            Surface(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onPick(full)
                },
                shape = ButtonShape,
                color = c.lenaSoft,
                contentColor = c.onLenaSoft,
                border = BorderStroke(1.dp, c.lena.copy(alpha = 0.35f)),
                modifier = Modifier
                    .heightIn(min = spacing.touch)
                    .semantics(mergeDescendants = true) {
                        role = Role.Button
                        contentDescription = fullSpoken
                    },
            ) {
                Box(
                    Modifier.padding(horizontal = spacing.m),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(text = fullLabel, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                }
            }
        }
    }
}

/**
 * Payment mode as a one-tap note tag: Cash / UPI / Bank / Cheque is appended to the note, so
 * the entry records how it was settled without pretending a payment gateway is involved.
 */
@Composable
private fun PaymentModeRow(
    modes: List<String>,
    selected: String?,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = Hisaab.colors
    val scheme = MaterialTheme.colorScheme
    val spacing = LocalHisaabSpacing.current
    val haptic = LocalHapticFeedback.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = spacing.screenH, vertical = spacing.xs),
        horizontalArrangement = Arrangement.spacedBy(spacing.s),
    ) {
        modes.forEach { label ->
            val isOn = label == selected
            Surface(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onSelect(label)
                },
                shape = ButtonShape,
                color = if (isOn) scheme.onSurface else c.surfaceSunken,
                contentColor = if (isOn) scheme.surface else scheme.onSurfaceVariant,
                border = BorderStroke(1.dp, if (isOn) scheme.onSurface else scheme.outlineVariant),
                modifier = Modifier
                    .heightIn(min = spacing.touch)
                    .semantics(mergeDescendants = true) {
                        role = Role.Button
                        contentDescription = label
                    },
            ) {
                Box(
                    Modifier.padding(horizontal = spacing.m),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(text = label, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun NoteDateRow(
    note: String,
    onNoteChange: (String) -> Unit,
    dateMillis: Long,
    onDateChange: (Long) -> Unit,
    notePlaceholder: String?,
    todayLabel: String?,
    yesterdayLabel: String?,
    cameraLabel: String?,
    kind: EntryType,
    modifier: Modifier = Modifier,
    billPhotoName: String? = null,
    onCaptureBill: (() -> Unit)? = null,
    onRemoveBill: (() -> Unit)? = null,
) {
    val scheme = MaterialTheme.colorScheme
    val spacing = LocalHisaabSpacing.current
    val colors = Hisaab.colors
    val fallbackPlaceholder = stringResource(R.string.field_note)
    val billLabel = stringResource(R.string.numpad_bill)
    val billAttached = stringResource(R.string.bill_attached)
    val billFallback = stringResource(R.string.cd_attach_bill)
    val billDescription = cameraLabel ?: billFallback
    val billRemoveLabel = stringResource(R.string.action_remove_bill)
    val hasBill = !billPhotoName.isNullOrBlank()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = spacing.screenH, vertical = spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing.s),
    ) {
        TextField(
            value = note,
            onValueChange = onNoteChange,
            singleLine = true,
            shape = FieldShape,
            placeholder = {
                Text(
                    text = notePlaceholder ?: fallbackPlaceholder,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                )
            },
            colors = TextFieldDefaults.colors(
                focusedContainerColor = colors.surfaceSunken,
                unfocusedContainerColor = colors.surfaceSunken,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent,
                errorIndicatorColor = Color.Transparent,
                focusedTextColor = scheme.onSurface,
                unfocusedTextColor = scheme.onSurface,
                cursorColor = if (kind == EntryType.GOT) colors.lena else colors.dena,
            ),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            modifier = Modifier
                .weight(1f)
                .heightIn(min = spacing.touch),
        )
        Surface(
            onClick = { onCaptureBill?.invoke() },
            enabled = onCaptureBill != null,
            shape = ButtonShape,
            color = if (hasBill) colors.lenaSoft else colors.surfaceSunken,
            contentColor = if (hasBill) colors.onLenaSoft else scheme.onSurfaceVariant,
            border = if (hasBill) BorderStroke(1.dp, colors.lena) else null,
            modifier = Modifier
                .heightIn(min = spacing.touch)
                .semantics(mergeDescendants = true) {
                    role = Role.Button
                    contentDescription = if (hasBill) billAttached else billDescription
                },
        ) {
            Row(
                Modifier.padding(horizontal = spacing.s),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(spacing.xs),
            ) {
                Icon(
                    imageVector = if (hasBill) Icons.Rounded.CheckCircle else Icons.Rounded.PhotoCamera,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = if (hasBill) billAttached else billLabel,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                )
                if (hasBill && onRemoveBill != null) {
                    Box(
                        modifier = Modifier
                            .size(spacing.touch - spacing.s)
                            .clip(FullShape)
                            .clickable { onRemoveBill() }
                            .semantics {
                                role = Role.Button
                                contentDescription = billRemoveLabel
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
        }
        EntryDateField(
            millis = dateMillis,
            onMillisChange = onDateChange,
            todayLabel = todayLabel,
            yesterdayLabel = yesterdayLabel,
        )
    }
}

/** Real note shortcuts: they only append plain text to the note, never trigger a service. */
@Composable
private fun QuickNoteRow(
    kind: EntryType,
    onPick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = Hisaab.colors
    val scheme = MaterialTheme.colorScheme
    val spacing = LocalHisaabSpacing.current
    val tags = if (kind == EntryType.GOT) {
        listOf(
            stringResource(R.string.numpad_note_full_payment),
            stringResource(R.string.numpad_note_partial_advance),
            stringResource(R.string.numpad_note_cash_counter),
        )
    } else {
        listOf(
            stringResource(R.string.numpad_tag_groceries),
            stringResource(R.string.numpad_tag_bill),
            stringResource(R.string.numpad_tag_advance_goods),
        )
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = spacing.screenH, vertical = spacing.xs),
        horizontalArrangement = Arrangement.spacedBy(spacing.s),
    ) {
        tags.forEach { tag ->
            Surface(
                onClick = { onPick(tag) },
                shape = ChipShape,
                color = c.surfaceSunken,
                contentColor = scheme.onSurfaceVariant,
                modifier = Modifier
                    .heightIn(min = spacing.touch)
                    .semantics(mergeDescendants = true) {
                        role = Role.Button
                        contentDescription = tag
                    },
            ) {
                Box(
                    Modifier.padding(horizontal = spacing.m),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(text = tag, style = MaterialTheme.typography.labelMedium, maxLines = 1)
                }
            }
        }
    }
}

/** Disabled and subdued: V1 never sends an SMS or WhatsApp message. */
@Composable
private fun SmsComingLater(modifier: Modifier = Modifier) {
    val c = Hisaab.colors
    val scheme = MaterialTheme.colorScheme
    val spacing = LocalHisaabSpacing.current
    val label = stringResource(R.string.cd_coming_later, stringResource(R.string.quick_sms))
    Surface(
        onClick = {},
        enabled = false,
        shape = CardShape,
        color = c.lenaSoft,
        contentColor = scheme.onSurface,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = spacing.screenH, vertical = spacing.xs)
            .heightIn(min = spacing.touch)
            .semantics(mergeDescendants = true) { contentDescription = label },
    ) {
        Row(
            Modifier.padding(horizontal = spacing.m),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.s),
        ) {
            Icon(imageVector = Icons.Rounded.Sms, contentDescription = null, modifier = Modifier.size(18.dp))
            Text(text = label, style = MaterialTheme.typography.labelMedium, maxLines = 1)
        }
    }
}

@Composable
private fun NumpadGrid(
    onDigit: (String) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalHisaabSpacing.current
    val backspaceLabel = stringResource(R.string.numpad_backspace)
    val rows = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf("00", "0", BACKSPACE_KEY),
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = spacing.screenH, vertical = spacing.s),
        verticalArrangement = Arrangement.spacedBy(spacing.s),
    ) {
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.s),
            ) {
                row.forEach { key ->
                    val isBackspace = key == BACKSPACE_KEY
                    NumpadKey(
                        label = if (isBackspace) null else key,
                        icon = if (isBackspace) Icons.AutoMirrored.Rounded.Backspace else null,
                        contentDescription = if (isBackspace) backspaceLabel else null,
                        onLongClick = if (isBackspace) onClear else null,
                        onClick = { onDigit(key) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

/** Pure key handling, kept for the unit tests that drive it without Compose. */
internal fun applyKey(current: String, key: String): String = appendKey(current, key, MAX_DIGITS_LEGACY)

/**
 * Digits append to whole rupees; `00` is ignored on an empty/zero field and the result is
 * capped at [maxDigits] so ×100 cannot overflow a Long.
 */
internal fun appendKey(current: String, key: String, maxDigits: Int): String = when {
    key == BACKSPACE_KEY -> current.dropLast(1)
    key == "00" -> {
        if (current.isEmpty() || current == "0") current else (current + "00").take(maxDigits)
    }

    else -> {
        val appended = if (current == "0") key else current + key
        appended.take(maxDigits)
    }
}

/** Whole rupees → paise, Long all the way. Never a Float or a Double. */
internal fun digitsToPaise(digits: String): Long = (digits.toLongOrNull() ?: 0L) * 100L

/**
 * One mode at a time: tapping the selected mode removes it, tapping another replaces it.
 * Only the note text changes, so the choice is saved, searchable and visible as a tag.
 */
internal fun togglePaymentMode(note: String, label: String, modes: List<String>): String {
    val wasOn = note.contains(label, ignoreCase = true)
    var text = note
    modes.forEach { mode -> text = text.replace(mode, "", ignoreCase = true) }
    text = text.split(',')
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .joinToString(", ")
    return when {
        wasOn -> text
        text.isEmpty() -> label
        else -> "$text, $label"
    }
}

@PreviewHisaab
@Composable
private fun NumpadContentPreview() = HisaabPreviewSurface {
    NumpadContent(
        partyName = "Sharma Kirana Store",
        partyType = PartyType.CUSTOMER,
        partyPhone = "+91 98201 44921",
        onDismiss = {},
        onSave = { _, _, _ -> },
        quickAmounts = listOf(500_00L, 200_00L, 1_000_00L),
        initialKind = EntryType.GOT,
        notePlaceholder = stringResource(R.string.numpad_note_placeholder),
        todayLabel = stringResource(R.string.numpad_date_today),
        yesterdayLabel = stringResource(R.string.numpad_date_yesterday),
        cameraLabel = stringResource(R.string.cd_attach_bill),
        showDragHandle = false,
    )
}

@PreviewHisaab
@Composable
private fun NumpadCreditPreview() = HisaabPreviewSurface {
    NumpadContent(
        partyName = "Anita Bansal",
        partyType = PartyType.CUSTOMER,
        partyPhone = "+91 91666 70322",
        onDismiss = {},
        onSave = { _, _, _ -> },
        initialKind = EntryType.GAVE,
        notePlaceholder = stringResource(R.string.numpad_note_placeholder),
        todayLabel = stringResource(R.string.numpad_date_today),
        yesterdayLabel = stringResource(R.string.numpad_date_yesterday),
        cameraLabel = stringResource(R.string.cd_attach_bill),
        showDragHandle = false,
    )
}
