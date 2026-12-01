package com.hisaab.app.core.update

import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.hisaab.app.R
import kotlinx.coroutines.launch
import java.util.Locale

/**
 * Wraps the app with a silent update check and a single, non-blocking dialog.
 *
 * Rules:
 *  - at most one automatic check per day,
 *  - "Later" hides this release for three days,
 *  - a missing network never shows anything,
 *  - the user always confirms the install in the system installer.
 */
@Composable
fun UpdateHost(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = remember { UpdatePrefs(context) }
    val checker = remember { UpdateChecker() }
    val currentVersion = remember(context) { installedVersion(context) }

    var info by remember { mutableStateOf<UpdateInfo?>(null) }
    var downloading by remember { mutableStateOf(false) }
    var percent by remember { mutableStateOf(0) }
    var messageRes by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(Unit) {
        val now = System.currentTimeMillis()
        if (now - prefs.lastCheckAt < UpdatePrefs.CHECK_INTERVAL_MS) return@LaunchedEffect
        val found = checker.latest(currentVersion)
        prefs.lastCheckAt = System.currentTimeMillis()
        if (found == null || prefs.isSnoozed(found.version)) return@LaunchedEffect
        info = found
    }

    content()

    val release = info ?: return
    val dismiss = {
        prefs.snooze(release.version)
        info = null
        messageRes = null
    }

    AlertDialog(
        onDismissRequest = { /* explicit choice only */ },
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
        ),
        title = { Text(stringResource(R.string.update_title)) },
        text = {
            Column {
                Text(
                    text = stringResource(
                        R.string.update_version_line,
                        release.version,
                        sizeLabel(release.sizeBytes),
                    ),
                    style = MaterialTheme.typography.labelLarge,
                )
                if (release.notes.isNotBlank() && !downloading) {
                    Text(
                        text = release.notes,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
                if (!downloading) {
                    Text(
                        text = stringResource(R.string.update_data_safe),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
                messageRes?.let { error ->
                    Text(
                        text = stringResource(error),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
                if (downloading) {
                    LinearProgressIndicator(
                        progress = percent / 100f,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp),
                    )
                    Text(
                        text = stringResource(R.string.update_downloading, percent),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            }
        },
        confirmButton = {
            if (!downloading) {
                TextButton(
                    onClick = {
                        if (!UpdateInstaller.canInstall(context)) {
                            messageRes = R.string.update_install_blocked
                            UpdateInstaller.openInstallPermissionSettings(context)
                        } else {
                            messageRes = null
                            downloading = true
                            percent = 0
                            scope.launch {
                                val apk = UpdateInstaller.download(context, release) { percent = it }
                                downloading = false
                                if (apk == null) {
                                    messageRes = R.string.update_download_failed
                                } else if (UpdateInstaller.install(context, apk)) {
                                    info = null
                                } else {
                                    messageRes = R.string.update_install_blocked
                                }
                            }
                        }
                    },
                ) {
                    Text(stringResource(R.string.update_now))
                }
            }
        },
        dismissButton = {
            if (!downloading) {
                TextButton(onClick = dismiss) {
                    Text(stringResource(R.string.update_later))
                }
            }
        },
    )
}

@Composable
private fun sizeLabel(bytes: Long): String {
    val mb = bytes / (1024.0 * 1024.0)
    return if (mb >= 1.0) {
        stringResource(R.string.update_size_mb, String.format(Locale.getDefault(), "%.1f", mb))
    } else {
        stringResource(
            R.string.update_size_kb,
            String.format(Locale.getDefault(), "%.0f", bytes / 1024.0),
        )
    }
}

private fun installedVersion(context: Context): String = runCatching {
    context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "0"
}.getOrDefault("0")
