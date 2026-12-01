@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.hisaab.app.feature.ledger

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import com.hisaab.app.R
import com.hisaab.app.core.ui.component.BillPreviewDialog
import com.hisaab.app.core.ui.component.button.TonalButton
import com.hisaab.app.core.ui.preview.HisaabPreviewSurface
import com.hisaab.app.core.ui.preview.PreviewHisaab
import com.hisaab.app.core.ui.theme.Hisaab
import com.hisaab.app.core.ui.theme.LocalHisaabSpacing
import com.hisaab.app.core.ui.theme.SheetShape
import com.hisaab.app.core.util.MoneyFormat
import com.hisaab.app.domain.model.EntryType
import com.hisaab.app.domain.model.LedgerEntry
import com.hisaab.app.domain.model.LedgerLine
import java.io.File

/**
 * One entry, opened by a card tap. The card is the same one the ledger uses, with the amount
 * promoted to the display style and the running balance made explicit.
 *
 * Edit and Delete are the only actions; Delete closes the sheet and the caller owns the
 * five-second undo snackbar.
 */
@Composable
fun EntryDetailSheet(
    line: LedgerLine,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    editLabel: String? = null,
    deleteLabel: String? = null,
    billFile: File? = null,
    onRemoveBill: (() -> Unit)? = null,
) {
    var showBill by remember { mutableStateOf(false) }
    val spacing = LocalHisaabSpacing.current
    val scheme = MaterialTheme.colorScheme
    val colors = Hisaab.colors
    val running = MoneyFormat.rupees(line.runningBalancePaise, withSign = true)
    val balanceLabel = stringResource(R.string.running_balance_short, running)
    val balanceSpoken = stringResource(R.string.cd_running_balance, running)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier,
        containerColor = scheme.surface,
        contentColor = scheme.onSurface,
        scrimColor = scheme.scrim.copy(alpha = 0.4f),
        shape = SheetShape,
        dragHandle = { BottomSheetDefaults.DragHandle(color = colors.outlineStrong) },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = spacing.xl),
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(spacing.m),
        ) {
            LedgerEntryCard(
                line = line,
                onClick = {},
                interactive = false,
                emphasized = true,
                modifier = Modifier.padding(horizontal = spacing.screenH),
            )

            if (billFile != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spacing.screenH),
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement
                        .spacedBy(spacing.m),
                ) {
                    TonalButton(
                        text = stringResource(R.string.action_open_bill),
                        onClick = { showBill = true },
                        modifier = Modifier.weight(1f),
                    )
                    if (onRemoveBill != null) {
                        TextButton(
                            onClick = onRemoveBill,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = spacing.button),
                            colors = ButtonDefaults.textButtonColors(contentColor = colors.dena),
                        ) {
                            Text(
                                text = stringResource(R.string.action_remove_bill),
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            Text(
                text = balanceLabel,
                style = MaterialTheme.typography.labelLarge,
                color = scheme.onSurfaceVariant,
                modifier = Modifier
                    .padding(horizontal = spacing.screenH)
                    .semantics { contentDescription = balanceSpoken },
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = spacing.screenH),
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(spacing.m),
            ) {
                TonalButton(
                    text = editLabel ?: stringResource(R.string.action_edit),
                    onClick = onEdit,
                    modifier = Modifier.weight(1f),
                )
                TextButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = spacing.button)
                        .semantics { role = Role.Button },
                    colors = ButtonDefaults.textButtonColors(contentColor = colors.dena),
                ) {
                    Text(
                        text = deleteLabel ?: stringResource(R.string.action_delete),
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                    )
                }
            }
        }
    }

    if (showBill && billFile != null) {
        BillPreviewDialog(
            file = billFile,
            onDismiss = { showBill = false },
            onRemove = onRemoveBill?.let { remove ->
                {
                    showBill = false
                    remove()
                }
            },
        )
    }
}

@PreviewHisaab
@Composable
private fun EntryDetailSheetPreview() = HisaabPreviewSurface {
    val now = System.currentTimeMillis()
    EntryDetailSheet(
        line = LedgerLine(
            entry = LedgerEntry(
                id = "preview-entry",
                partyId = "preview-party",
                amountPaise = 500_00L,
                type = EntryType.GOT,
                note = "Cash",
                entryDate = now / 86_400_000L,
                photoFile = "payment.jpg",
                createdAt = now,
            ),
            runningBalancePaise = 1_800_00L,
        ),
        onDismiss = {},
        onEdit = {},
        onDelete = {},
        editLabel = "Edit",
        deleteLabel = "Delete",
    )
}
