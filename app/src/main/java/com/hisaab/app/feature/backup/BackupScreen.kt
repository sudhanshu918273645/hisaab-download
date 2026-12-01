@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.hisaab.app.feature.backup

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.hisaab.app.R
import com.hisaab.app.core.ui.component.HisaabScaffold
import com.hisaab.app.core.ui.component.button.DangerButton
import com.hisaab.app.core.ui.component.button.GhostButton
import com.hisaab.app.core.ui.component.button.PrimaryButton
import com.hisaab.app.core.ui.component.button.TonalButton
import com.hisaab.app.core.ui.preview.HisaabPreviewSurface
import com.hisaab.app.core.ui.preview.PreviewHisaab
import com.hisaab.app.core.ui.theme.CardShape
import com.hisaab.app.core.ui.theme.Hisaab
import com.hisaab.app.core.ui.theme.LocalHisaabSpacing
import com.hisaab.app.feature.reports.export.FileShare
import java.io.File

/**
 * Backup & Restore (MASTER §4). Everything is local: SAF for the user-chosen file, a
 * Keystore-equivalent encrypted container, and an app-private daily copy. The share
 * sheet is the only way a file leaves the phone — never an automatic "sync".
 */
@Composable
fun BackupScreen(
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
    viewModel: BackupViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val createDocument = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/octet-stream"),
    ) { uri -> viewModel.onExportTargetChosen(uri) }
    val openDocument = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri -> viewModel.onRestoreTargetChosen(uri) }

    HisaabScaffold(
        modifier = modifier,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(R.string.settings_backup)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        BackupContent(
            lastBackupDay = state.lastBackupDay,
            autoEnabled = state.autoEnabled,
            busy = state.busy,
            counts = state.counts,
            shareFile = state.shareFile,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = LocalHisaabSpacing.current.screenH, vertical = LocalHisaabSpacing.current.l),
            onTakeBackup = { createDocument.launch(BackupStatus.suggestedFileName()) },
            onRestore = { openDocument.launch(arrayOf("*/*")) },
            onAutoChanged = viewModel::setAutoEnabled,
            onRequestRestore = viewModel::requestRestore,
            onShare = { file -> FileShare.shareFile(context, file, MIME_BACKUP) },
        )
    }

    if (state.pinPurpose != null) {
        PinDialog(
            pin = state.pin,
            error = state.pinError?.let { stringResource(it) },
            busy = state.busy,
            onPinChanged = viewModel::onPinChanged,
            onDismiss = viewModel::dismissPin,
            onSubmit = viewModel::submitPin,
        )
    }

    state.confirm?.let { choice ->
        ConfirmDialog(
            choice = choice,
            counts = state.counts,
            busy = state.busy,
            onDismiss = viewModel::dismissConfirm,
            onConfirm = viewModel::confirmRestore,
        )
    }

    state.message?.let { message ->
        AlertDialog(
            onDismissRequest = viewModel::dismissMessage,
            text = { Text(stringResource(message)) },
            confirmButton = {
                GhostButton(text = stringResource(R.string.action_done), onClick = viewModel::dismissMessage)
            },
        )
    }
}

private const val MIME_BACKUP = "application/octet-stream"

@Composable
private fun BackupContent(
    lastBackupDay: Long?,
    autoEnabled: Boolean,
    busy: Boolean,
    counts: BackupCounts?,
    shareFile: File?,
    onTakeBackup: () -> Unit,
    onRestore: () -> Unit,
    onAutoChanged: (Boolean) -> Unit,
    onRequestRestore: (RestoreChoice) -> Unit,
    onShare: (File) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalHisaabSpacing.current
    val age = BackupStatus.classify(lastBackupDay)

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(spacing.m)) {
        Surface(
            shape = CardShape,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(spacing.l),
                verticalArrangement = Arrangement.spacedBy(spacing.s),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Rounded.Save,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(spacing.xl),
                    )
                    Text(
                        text = when (age.kind) {
                            BackupStatus.Kind.NEVER -> stringResource(R.string.backup_never)
                            BackupStatus.Kind.TODAY -> stringResource(
                                R.string.backup_last_taken,
                                stringResource(R.string.backup_today),
                            )
                            else -> stringResource(
                                R.string.backup_last_taken,
                                stringResource(R.string.backup_days_ago, age.days),
                            )
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(start = spacing.s),
                    )
                }
                if (age.kind == BackupStatus.Kind.STALE) {
                    Surface(
                        shape = CardShape,
                        color = Hisaab.colors.surfaceSunken,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = stringResource(R.string.backup_stale_warning),
                            style = MaterialTheme.typography.labelLarge,
                            color = Hisaab.colors.overdue,
                            modifier = Modifier.padding(spacing.s),
                        )
                    }
                }
            }
        }

        PrimaryButton(
            text = stringResource(R.string.backup_take),
            onClick = onTakeBackup,
            enabled = !busy,
            loading = busy,
        )
        GhostButton(
            text = stringResource(R.string.backup_restore),
            onClick = onRestore,
            enabled = !busy,
        )

        counts?.let {
            Surface(
                shape = CardShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(spacing.l)) {
                    Text(
                        text = stringResource(R.string.backup_counts, it.customers, it.entries),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    Spacer(Modifier.height(spacing.s))
                    PrimaryButton(
                        text = stringResource(R.string.backup_merge),
                        onClick = { onRequestRestore(RestoreChoice.MERGE) },
                        enabled = !busy,
                    )
                    GhostButton(
                        text = stringResource(R.string.backup_replace),
                        onClick = { onRequestRestore(RestoreChoice.REPLACE) },
                        enabled = !busy,
                    )
                }
            }
        }

        shareFile?.let { file ->
            TonalButton(text = stringResource(R.string.share_hisaab), onClick = { onShare(file) })
        }

        Surface(
            shape = CardShape,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.padding(spacing.l),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.backup_auto_toggle),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Text(
                        text = stringResource(R.string.backup_auto_caption),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(checked = autoEnabled, onCheckedChange = onAutoChanged)
            }
        }

        Text(
            text = stringResource(R.string.backup_trust_line),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun PinDialog(
    pin: String,
    error: String?,
    busy: Boolean,
    onPinChanged: (String) -> Unit,
    onDismiss: () -> Unit,
    onSubmit: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.backup_pin_prompt)) },
        text = {
            OutlinedTextField(
                value = pin,
                onValueChange = onPinChanged,
                label = { Text(stringResource(R.string.field_pin)) },
                singleLine = true,
                enabled = !busy,
                isError = error != null,
                supportingText = error?.let { { Text(it) } },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.NumberPassword,
                    imeAction = ImeAction.Done,
                ),
            )
        },
        confirmButton = {
            GhostButton(text = stringResource(R.string.action_unlock), onClick = onSubmit, enabled = !busy)
        },
        dismissButton = {
            GhostButton(text = stringResource(R.string.action_cancel), onClick = onDismiss)
        },
    )
}

@Composable
private fun ConfirmDialog(
    choice: RestoreChoice,
    counts: BackupCounts?,
    busy: Boolean,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                stringResource(
                    if (choice == RestoreChoice.MERGE) R.string.backup_merge else R.string.backup_replace,
                ),
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(LocalHisaabSpacing.current.s)) {
                counts?.let {
                    Text(stringResource(R.string.backup_counts, it.customers, it.entries))
                }
                if (choice == RestoreChoice.REPLACE) {
                    Text(stringResource(R.string.backup_replace_warning))
                }
            }
        },
        confirmButton = {
            if (choice == RestoreChoice.REPLACE) {
                DangerButton(text = stringResource(R.string.backup_replace), onClick = onConfirm, enabled = !busy)
            } else {
                PrimaryButton(text = stringResource(R.string.backup_merge), onClick = onConfirm, enabled = !busy)
            }
        },
        dismissButton = {
            GhostButton(text = stringResource(R.string.action_cancel), onClick = onDismiss)
        },
    )
}

@PreviewHisaab
@Composable
private fun BackupScreenPreview() = HisaabPreviewSurface {
    BackupContent(
        lastBackupDay = null,
        autoEnabled = true,
        busy = false,
        counts = null,
        shareFile = null,
        onTakeBackup = {},
        onRestore = {},
        onAutoChanged = {},
        onRequestRestore = {},
        onShare = {},
    )
}
