package com.hisaab.app.feature.profile

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hisaab.app.R
import com.hisaab.app.core.ui.component.HisaabScaffold
import com.hisaab.app.core.ui.component.PartyAvatar
import com.hisaab.app.core.ui.preview.HisaabPreviewSurface
import com.hisaab.app.core.ui.preview.PreviewHisaab
import com.hisaab.app.core.ui.theme.CardShape
import com.hisaab.app.core.ui.theme.ChipShape
import com.hisaab.app.core.ui.theme.FieldShape
import com.hisaab.app.core.ui.theme.FullShape
import com.hisaab.app.core.ui.theme.Hisaab
import com.hisaab.app.core.ui.theme.LocalHisaabSpacing
import com.hisaab.app.core.update.CheckOutcome
import com.hisaab.app.core.update.UpdateCenter
import com.hisaab.app.domain.model.Shop
import kotlinx.coroutines.launch

private enum class ProfileDialog { THEME, EDIT, PIN, ABOUT }

@Composable
fun ProfileScreen(
    modifier: Modifier = Modifier,
    onBackup: () -> Unit = {},
) {
    val viewModel: ProfileViewModel = hiltViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var dialog by remember { mutableStateOf<ProfileDialog?>(null) }

    val version = remember(context) { UpdateCenter.installedVersion(context) }
    val upToDate = stringResource(R.string.update_latest)
    val noNetwork = stringResource(R.string.update_no_network)

    ProfileContent(
        shop = state.shop,
        theme = state.theme,
        version = version,
        onBackup = onBackup,
        onTheme = { dialog = ProfileDialog.THEME },
        onEdit = { dialog = ProfileDialog.EDIT },
        onPin = { dialog = ProfileDialog.PIN },
        onAbout = { dialog = ProfileDialog.ABOUT },
        onCheckUpdate = {
            scope.launch {
                val message = when (UpdateCenter.checkNow(context)) {
                    CheckOutcome.UpToDate -> upToDate
                    CheckOutcome.NoNetwork -> noNetwork
                    // The dialog shows the release; a toast on top would be noise.
                    is CheckOutcome.Available -> null
                }
                if (message != null) {
                    android.widget.Toast.makeText(context, message, android.widget.Toast.LENGTH_SHORT)
                        .show()
                }
            }
        },
        modifier = modifier,
    )

    when (dialog) {
        ProfileDialog.THEME -> ChoiceDialog(
            title = stringResource(R.string.settings_theme),
            choices = listOf("system" to stringResource(R.string.settings_value_system),
                "light" to stringResource(R.string.theme_light),
                "dark" to stringResource(R.string.theme_dark)),
            selected = state.theme,
            onPick = { viewModel.setTheme(it); dialog = null },
            onDismiss = { dialog = null },
        )

        ProfileDialog.EDIT -> EditShopDialog(
            shop = state.shop,
            onSave = { name, owner, phone -> viewModel.saveShop(name, owner, phone); dialog = null },
            onDismiss = { dialog = null },
        )

        ProfileDialog.PIN -> ChangePinDialog(
            onChange = { current, next -> viewModel.changePin(current, next) },
            onDismiss = { dialog = null },
        )

        ProfileDialog.ABOUT -> AlertDialog(
            onDismissRequest = { dialog = null },
            title = { Text(stringResource(R.string.settings_about)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.about_app_name))
                    Text(stringResource(R.string.about_offline))
                }
            },
            confirmButton = {
                TextButton(onClick = { dialog = null }) {
                    Text(stringResource(R.string.action_done))
                }
            },
        )

        null -> Unit
    }
}

@Composable
private fun ChoiceDialog(
    title: String,
    choices: List<Pair<String, String>>,
    selected: String,
    onPick: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column {
                choices.forEach { (value, label) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onPick(value) }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = selected == value, onClick = { onPick(value) })
                        Text(label)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}

@Composable
private fun EditShopDialog(
    shop: Shop?,
    onSave: (String, String, String) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by remember { mutableStateOf(shop?.name.orEmpty()) }
    var owner by remember { mutableStateOf(shop?.ownerName.orEmpty()) }
    var phone by remember { mutableStateOf(shop?.phone.orEmpty()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.settings_edit_profile)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it },
                    label = { Text(stringResource(R.string.field_shop_name)) }, singleLine = true)
                OutlinedTextField(value = owner, onValueChange = { owner = it },
                    label = { Text(stringResource(R.string.field_owner_name)) }, singleLine = true)
                OutlinedTextField(value = phone, onValueChange = { phone = it },
                    label = { Text(stringResource(R.string.field_phone)) }, singleLine = true)
            }
        },
        confirmButton = { TextButton(onClick = { onSave(name, owner, phone) }) {
            Text(stringResource(R.string.action_save))
        } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}

@Composable
private fun ChangePinDialog(
    onChange: suspend (String, String) -> Boolean,
    onDismiss: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var current by remember { mutableStateOf("") }
    var next by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }
    val done = stringResource(R.string.settings_pin_changed)
    val wrong = stringResource(R.string.settings_pin_wrong)
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.settings_change_pin)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = current, onValueChange = { current = it.filter(Char::isDigit) },
                    label = { Text(stringResource(R.string.settings_pin_current)) }, singleLine = true,
                    visualTransformation = PasswordVisualTransformation())
                OutlinedTextField(value = next, onValueChange = { next = it.filter(Char::isDigit) },
                    label = { Text(stringResource(R.string.settings_pin_new)) }, singleLine = true,
                    visualTransformation = PasswordVisualTransformation())
                OutlinedTextField(value = confirm, onValueChange = { confirm = it.filter(Char::isDigit) },
                    label = { Text(stringResource(R.string.settings_pin_confirm)) }, singleLine = true,
                    visualTransformation = PasswordVisualTransformation())
                if (error) Text(stringResource(R.string.settings_pin_mismatch), color = MaterialTheme.colorScheme.error)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (next == confirm && next.length == 6 && current.length == 6) {
                    scope.launch {
                        val ok = onChange(current, next)
                        android.widget.Toast.makeText(
                            context,
                            if (ok) done else wrong,
                            android.widget.Toast.LENGTH_SHORT,
                        ).show()
                        if (ok) onDismiss()
                    }
                } else {
                    error = true
                }
            }) { Text(stringResource(R.string.action_save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}

/** Static body: previews pass temporary state; production flows real Room rows in. */
@Composable
private fun ProfileContent(
    shop: Shop?,
    theme: String,
    version: String,
    modifier: Modifier = Modifier,
    onBackup: () -> Unit = {},
    onTheme: () -> Unit = {},
    onEdit: () -> Unit = {},
    onPin: () -> Unit = {},
    onAbout: () -> Unit = {},
    onCheckUpdate: () -> Unit = {},
) {
    val spacing = LocalHisaabSpacing.current
    val scheme = MaterialTheme.colorScheme
    val themeLabel = when (theme) {
        "light" -> stringResource(R.string.theme_light)
        "dark" -> stringResource(R.string.theme_dark)
        else -> stringResource(R.string.settings_value_system)
    }

    HisaabScaffold(modifier = modifier) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentPadding = PaddingValues(horizontal = spacing.screenH, vertical = spacing.l),
            verticalArrangement = Arrangement.spacedBy(spacing.m),
        ) {
            item(key = "profile_title") {
                Text(
                    text = stringResource(R.string.tab_profile),
                    style = MaterialTheme.typography.titleLarge,
                    color = scheme.onSurface,
                    modifier = Modifier.semantics { heading() },
                )
            }

            item(key = "profile_identity") {
                IdentityCard(
                    shopName = shop?.name.orEmpty(),
                    ownerName = shop?.ownerName.orEmpty(),
                    phone = shop?.phone.orEmpty(),
                    onEdit = onEdit,
                )
            }

            item(key = "profile_offline") { OfflineBanner() }

            item(key = "profile_preferences") {
                SettingsCard {
                    ProfileRow(label = stringResource(R.string.settings_change_pin),
                        icon = Icons.Rounded.Lock, value = null, onClick = onPin)
                    ProfileRow(label = stringResource(R.string.settings_theme),
                        icon = Icons.Rounded.Palette, value = themeLabel, onClick = onTheme)
                }
            }


            item(key = "profile_data") {
                SettingsCard {
                    ProfileRow(label = stringResource(R.string.settings_backup),
                        icon = Icons.Rounded.Save, onClick = onBackup)
                    ProfileRow(label = stringResource(R.string.settings_check_update),
                        icon = Icons.Rounded.Refresh, value = version, onClick = onCheckUpdate)
                    ProfileRow(label = stringResource(R.string.settings_about),
                        icon = Icons.Rounded.Info, onClick = onAbout)
                }
            }

        }
    }
}

@Composable
private fun IdentityCard(
    shopName: String,
    ownerName: String,
    phone: String,
    onEdit: () -> Unit,
) {
    val spacing = LocalHisaabSpacing.current
    val scheme = MaterialTheme.colorScheme
    val fallback = stringResource(R.string.app_name)
    val displayName = shopName.ifBlank { fallback }
    val displayOwner = ownerName.ifBlank { fallback }
    val editDescription = stringResource(R.string.settings_edit_profile)

    Surface(
        onClick = onEdit,
        shape = CardShape,
        color = scheme.surface,
        contentColor = scheme.onSurface,
        border = BorderStroke(1.dp, scheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(spacing.l),
            horizontalArrangement = Arrangement.spacedBy(spacing.m),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PartyAvatar(name = displayName, size = spacing.x5)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(spacing.xxs),
            ) {
                Text(text = displayName, style = MaterialTheme.typography.titleMedium,
                    color = scheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(text = displayOwner, style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (phone.isNotBlank()) {
                    Text(text = phone, style = MaterialTheme.typography.labelMedium,
                        color = scheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            Surface(
                shape = ChipShape,
                color = Hisaab.colors.surfaceSunken,
                modifier = Modifier.semantics(mergeDescendants = true) {
                    contentDescription = editDescription
                },
            ) {
                Text(
                    text = stringResource(R.string.action_edit),
                    style = MaterialTheme.typography.labelLarge,
                    color = scheme.onSurfaceVariant,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = spacing.l, vertical = spacing.s),
                )
            }
        }
    }
}

@Composable
private fun OfflineBanner() {
    val spacing = LocalHisaabSpacing.current
    val scheme = MaterialTheme.colorScheme
    Surface(
        shape = CardShape,
        color = scheme.primaryContainer,
        contentColor = scheme.onPrimaryContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(spacing.l),
            horizontalArrangement = Arrangement.spacedBy(spacing.m),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier.size(spacing.x3).clip(FullShape).background(scheme.surface),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.CloudOff, contentDescription = null,
                    tint = scheme.primary, modifier = Modifier.size(spacing.xl))
            }
            Text(text = stringResource(R.string.offline_pill),
                style = MaterialTheme.typography.labelLarge,
                color = scheme.onPrimaryContainer, maxLines = 2, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun SettingsCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        shape = CardShape,
        color = scheme.surface,
        contentColor = scheme.onSurface,
        border = BorderStroke(1.dp, scheme.outlineVariant),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(content = content)
    }
}

/** One live settings row: 48dp touch target, chevron, real click. */
@Composable
private fun ProfileRow(
    label: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    value: String? = null,
    onClick: () -> Unit,
) {
    val spacing = LocalHisaabSpacing.current
    val scheme = MaterialTheme.colorScheme
    val colors = Hisaab.colors

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = spacing.touch)
            .padding(horizontal = spacing.l, vertical = spacing.m)
            .clickable(onClick = onClick)
            .semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(spacing.m),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.size(spacing.x4).clip(FieldShape).background(colors.surfaceSunken),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = scheme.primary,
                modifier = Modifier.size(spacing.xl))
        }
        Text(text = label, style = MaterialTheme.typography.bodyLarge,
            color = scheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f))
        if (value != null) {
            Text(text = value, style = MaterialTheme.typography.bodyMedium,
                color = scheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Icon(Icons.Rounded.ChevronRight, contentDescription = null,
            tint = scheme.onSurfaceVariant, modifier = Modifier.size(spacing.xl))
    }
}

@PreviewHisaab
@Composable
private fun ProfileScreenPreview() = HisaabPreviewSurface {
    ProfileContent(
        shop = Shop(name = "Shri Ganesh Kirana Store", ownerName = "Sudhanshu Ji", phone = "98765 43210", createdAt = 0L),
        theme = "system",
        version = "1.0.0",
    )
}
