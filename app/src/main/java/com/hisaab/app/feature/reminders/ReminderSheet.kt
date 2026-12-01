@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.hisaab.app.feature.reminders

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.hisaab.app.R
import com.hisaab.app.core.ui.component.AmountText
import com.hisaab.app.core.ui.component.HisaabFilterChip
import com.hisaab.app.core.ui.component.HisaabTextField
import com.hisaab.app.core.ui.component.PartyAvatar
import com.hisaab.app.core.ui.component.button.GhostButton
import com.hisaab.app.core.ui.component.button.HisaabButton
import com.hisaab.app.core.ui.component.button.TonalButton
import com.hisaab.app.core.ui.preview.HisaabPreviewSurface
import com.hisaab.app.core.ui.preview.PreviewHisaab
import com.hisaab.app.core.ui.theme.Hisaab
import com.hisaab.app.core.ui.theme.LocalHisaabSpacing
import com.hisaab.app.core.ui.theme.SheetShape
import com.hisaab.app.core.ui.theme.balanceTone
import com.hisaab.app.domain.reminder.ReminderMessageBuilder
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/**
 * The one-tap reminder sheet: real identity, real balance, editable message, and two honest
 * hand-off buttons. Nothing here says a message was delivered — the user presses send inside
 * WhatsApp or their SMS app. A settled or negative balance shows only the "all settled" state.
 */
@Composable
internal fun ReminderSheet(
    row: ReminderRowUi,
    initialLanguage: String,
    messageFor: suspend (ReminderRowUi, String) -> String,
    onDismiss: () -> Unit,
    onSend: (ReminderChannel, String) -> Unit,
    onMarkDone: (ReminderRowUi) -> Unit,
    onSetDueDate: (ReminderRowUi, Long) -> Unit,
    onRemoveDueDate: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val spacing = LocalHisaabSpacing.current
    var lang by remember(row.reminderId) {
        mutableStateOf(if (initialLanguage == "hi") "hi" else "en")
    }
    var message by remember(row.reminderId) { mutableStateOf("") }
    var showPicker by remember { mutableStateOf(false) }

    // The permission is asked at the moment of setting a due date. A denial is ignored here:
    // the reminder is still saved and the worker still runs, it just cannot notify.
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { /* result intentionally ignored — no crash, no nagging, no fake success */ }

    LaunchedEffect(row.reminderId, row.netPaise, row.name, lang) {
        message = runCatching { messageFor(row, lang) }.getOrDefault("")
    }

    if (showPicker) {
        val initialMillis = remember(row.dueDate) {
            LocalDate.ofEpochDay(row.dueDate)
                .atStartOfDay(ZoneOffset.UTC)
                .toInstant().toEpochMilli()
        }
        // Same UTC-midnight convention as EntryDateField; unlike entries, future days are
        // selectable because a reminder is about a day that has not happened yet.
        val state = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        state.selectedDateMillis?.let { millis ->
                            val epochDay = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                                .toEpochDay()
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                            onSetDueDate(row, epochDay)
                        }
                        showPicker = false
                    },
                ) { Text(stringResource(R.string.action_done)) }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        ) {
            DatePicker(state = state)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = scheme.surface,
        contentColor = scheme.onSurface,
        scrimColor = scheme.scrim.copy(alpha = 0.4f),
        shape = SheetShape,
        dragHandle = { BottomSheetDefaults.DragHandle(color = Hisaab.colors.outlineStrong) },
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = spacing.xl)
                .padding(bottom = spacing.x3),
            verticalArrangement = Arrangement.spacedBy(spacing.m),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(spacing.m),
            ) {
                PartyAvatar(name = row.name, size = 44.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = row.name,
                        style = MaterialTheme.typography.bodyLarge,
                        color = scheme.onSurface,
                    )
                    AmountText(paise = row.netPaise, tone = balanceTone(row.netPaise))
                }
            }

            if (!ReminderMessageBuilder.shouldRemind(row.netPaise)) {
                Text(
                    text = stringResource(R.string.reminder_settled_title),
                    style = MaterialTheme.typography.bodyLarge,
                    color = scheme.onSurfaceVariant,
                )
                HisaabButton(
                    onClick = onDismiss,
                    text = stringResource(R.string.action_done),
                    containerColor = scheme.primary,
                    contentColor = scheme.onPrimary,
                )
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(spacing.s)) {
                    HisaabFilterChip(
                        label = stringResource(R.string.language_hindi_native),
                        selected = lang == "hi",
                        onClick = { lang = "hi" },
                    )
                    HisaabFilterChip(
                        label = stringResource(R.string.language_english),
                        selected = lang == "en",
                        onClick = { lang = "en" },
                    )
                }

                HisaabTextField(
                    value = message,
                    onValueChange = { typed ->
                        if (typed.length <= 300) message = typed
                    },
                    label = stringResource(R.string.reminder_message_label),
                    singleLine = false,
                    maxLines = 6,
                )

                val canSend = !row.phone.isNullOrBlank()
                val noPhoneReason = stringResource(R.string.reminder_no_phone)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing.s),
                ) {
                    HisaabButton(
                        onClick = { onSend(ReminderChannel.WHATSAPP, message) },
                        text = stringResource(R.string.reminder_send_whatsapp),
                        containerColor = scheme.primary,
                        contentColor = scheme.onPrimary,
                        enabled = canSend,
                        contentDescription = if (canSend) null else noPhoneReason,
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
                        onClick = { onSend(ReminderChannel.SMS, message) },
                        text = stringResource(R.string.reminder_send_sms),
                        containerColor = scheme.primaryContainer,
                        contentColor = scheme.onPrimaryContainer,
                        enabled = canSend,
                        contentDescription = if (canSend) null else noPhoneReason,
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

                Text(
                    text = stringResource(R.string.reminder_trust_line),
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                )

                TonalButton(
                    text = stringResource(R.string.reminder_set_due_date),
                    onClick = { showPicker = true },
                    modifier = Modifier.fillMaxWidth(),
                )

                HisaabButton(
                    onClick = {
                        onMarkDone(row)
                        onDismiss()
                    },
                    text = stringResource(
                        if (row.done) R.string.reminder_already_sent else R.string.action_done,
                    ),
                    containerColor = scheme.surfaceVariant,
                    contentColor = scheme.onSurfaceVariant,
                    enabled = !row.done,
                    minHeight = spacing.touch,
                    modifier = Modifier.fillMaxWidth(),
                )

                if (row.hasDueDate) {
                    GhostButton(
                        text = stringResource(R.string.reminder_remove_due_date),
                        onClick = {
                            onRemoveDueDate(row.reminderId)
                            onDismiss()
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@PreviewHisaab
@Composable
private fun ReminderSheetPreview() = HisaabPreviewSurface {
    ReminderSheet(
        row = ReminderRowUi(
            reminderId = "r1",
            partyId = "p1",
            name = "Anita Bansal",
            phone = "+91 98204 51209",
            netPaise = 845_000L,
            dueDate = LocalDate.now().toEpochDay(),
            done = false,
        ),
        initialLanguage = "hi",
        messageFor = { _: ReminderRowUi, _: String -> "" },
        onDismiss = {},
        onSend = { _, _ -> },
        onMarkDone = {},
        onSetDueDate = { _, _ -> },
        onRemoveDueDate = {},
    )
}
