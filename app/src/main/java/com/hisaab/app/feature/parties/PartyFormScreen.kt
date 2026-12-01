package com.hisaab.app.feature.parties

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hisaab.app.R
import com.hisaab.app.core.ui.component.AvatarSize
import com.hisaab.app.core.ui.component.HisaabScaffold
import com.hisaab.app.core.ui.component.HisaabTextField
import com.hisaab.app.core.ui.component.PartyAvatar
import com.hisaab.app.core.ui.component.button.DangerButton
import com.hisaab.app.core.ui.component.button.PrimaryButton
import com.hisaab.app.core.ui.preview.HisaabPreviewSurface
import com.hisaab.app.core.ui.preview.PreviewHisaab
import com.hisaab.app.core.ui.theme.CardShape
import com.hisaab.app.core.ui.theme.HeroShape
import com.hisaab.app.core.ui.theme.Hisaab
import com.hisaab.app.core.ui.theme.LocalHisaabSpacing
import com.hisaab.app.core.ui.theme.pressScale
import com.hisaab.app.domain.model.PartyType

/** Add or edit one party. `type` is the initial value; the loaded party can override it. */
@Composable
fun PartyFormScreen(
    type: PartyType,
    partyId: String? = null,
    onDone: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel = rememberPartyFormViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var confirmDelete by remember { mutableStateOf(false) }

    LaunchedEffect(partyId, type) { viewModel.load(partyId, type) }

    PartyFormContent(
        state = state,
        onBack = onBack,
        onName = viewModel::setName,
        onPhone = viewModel::setPhone,
        onNote = viewModel::setNote,
        onType = viewModel::setType,
        onSave = { viewModel.save(onDone) },
        onDelete = { viewModel.delete(onDone) },
        confirmDelete = confirmDelete,
        onConfirmDelete = { confirmDelete = it },
        modifier = modifier,
    )
}

/** Stateless body — previews render this directly because the route needs a Hilt Application. */
@Composable
private fun PartyFormContent(
    state: PartyFormUiState,
    onBack: () -> Unit,
    onName: (String) -> Unit,
    onPhone: (String) -> Unit,
    onNote: (String) -> Unit,
    onType: (PartyType) -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
    confirmDelete: Boolean,
    onConfirmDelete: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalHisaabSpacing.current
    val scheme = MaterialTheme.colorScheme
    val keyboard = LocalSoftwareKeyboardController.current
    val phoneFocus = remember { FocusRequester() }
    val noteFocus = remember { FocusRequester() }
    val title = stringResource(
        if (state.partyId == null) R.string.add_party_title else R.string.edit_party_title,
    )
    val deleteLabel = stringResource(R.string.action_delete_party)
    val deleteTitle = stringResource(R.string.delete_party_title)
    val deleteBody = stringResource(R.string.delete_party_body)
    val phoneError = if (state.phone.isNotBlank() && !state.phoneValid) {
        stringResource(R.string.phone_invalid)
    } else null

    HisaabScaffold(
        modifier = modifier,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = spacing.button)
                    .padding(end = spacing.m),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.action_back),
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = scheme.onSurface,
                    maxLines = 1,
                )
            }
        },
    ) { innerPadding ->
        if (state.loading) {
            Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = spacing.screenH)
                    .imePadding(),
                verticalArrangement = Arrangement.spacedBy(spacing.m),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                PartySegmented(selected = state.type, onSelect = onType)

                // One white 16dp card with a hairline border and a single soft shadow.
                // The avatar updates live from the name; there is no photo picker in V1.
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(
                            elevation = 2.dp,
                            shape = CardShape,
                            ambientColor = Color(0xFF0F172A).copy(alpha = 0.04f),
                            spotColor = Color(0xFF0F172A).copy(alpha = 0.06f),
                        )
                        .clip(CardShape)
                        .background(scheme.surface)
                        .border(1.dp, scheme.outlineVariant, CardShape),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(spacing.xl),
                        verticalArrangement = Arrangement.spacedBy(spacing.m),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        PartyAvatar(
                            name = state.name,
                            style = AvatarSize.Form,
                            modifier = Modifier.padding(bottom = spacing.xs),
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(spacing.s)) {
                            HisaabTextField(
                                value = state.name,
                                onValueChange = onName,
                                label = stringResource(R.string.field_name),
                                imeAction = ImeAction.Next,
                                onImeAction = { phoneFocus.requestFocus() },
                            )
                            HisaabTextField(
                                value = state.phone,
                                onValueChange = onPhone,
                                label = stringResource(R.string.field_phone),
                                error = phoneError,
                                phone = true,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number,
                                    imeAction = ImeAction.Next,
                                ),
                                imeAction = ImeAction.Next,
                                onImeAction = { noteFocus.requestFocus() },
                                modifier = Modifier.focusRequester(phoneFocus),
                            )
                            HisaabTextField(
                                value = state.note,
                                onValueChange = onNote,
                                label = stringResource(R.string.field_note),
                                imeAction = ImeAction.Done,
                                onImeAction = { keyboard?.hide() },
                                singleLine = false,
                                maxLines = 2,
                                modifier = Modifier.focusRequester(noteFocus),
                            )
                        }
                        if (state.duplicatePhone) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                            ) {
                                Icon(
                                    Icons.Rounded.Info,
                                    contentDescription = null,
                                    tint = Hisaab.colors.overdue,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = stringResource(R.string.duplicate_phone_warning),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Hisaab.colors.overdue,
                                )
                            }
                        }
                    }
                }

                if (state.error) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.party_save_failed),
                            style = MaterialTheme.typography.bodySmall,
                            color = Hisaab.colors.dena,
                            modifier = Modifier.weight(1f),
                        )
                        TextButton(onClick = onSave) {
                            Text(
                                text = stringResource(R.string.action_retry),
                                color = Hisaab.colors.dena,
                            )
                        }
                    }
                }

                PrimaryButton(
                    text = stringResource(R.string.action_save),
                    onClick = onSave,
                    enabled = state.name.isNotBlank() && state.phoneValid,
                    loading = state.saving,
                    modifier = Modifier.padding(top = spacing.s),
                )

                if (state.partyId != null) {
                    val interaction = remember { MutableInteractionSource() }
                    TextButton(
                        onClick = { onConfirmDelete(true) },
                        enabled = !state.deleting,
                        interactionSource = interaction,
                        modifier = Modifier.pressScale(interaction),
                    ) {
                        Icon(
                            Icons.Rounded.DeleteOutline,
                            contentDescription = null,
                            tint = Hisaab.colors.dena,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.size(spacing.xs))
                        Text(text = deleteLabel, color = Hisaab.colors.dena)
                    }
                }
            }
        }
    }

    if (confirmDelete) {
        Dialog(onDismissRequest = { onConfirmDelete(false) }) {
            Surface(
                shape = HeroShape,
                color = scheme.surface,
                tonalElevation = spacing.xs,
                modifier = Modifier.border(1.dp, scheme.outlineVariant, HeroShape),
            ) {
                Column(modifier = Modifier.padding(spacing.x3)) {
                    Text(
                        text = deleteTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = scheme.onSurface,
                    )
                    Text(
                        text = deleteBody,
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = spacing.s),
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = spacing.x3),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TextButton(onClick = { onConfirmDelete(false) }) {
                            Text(stringResource(R.string.action_cancel))
                        }
                        DangerButton(
                            text = deleteLabel,
                            onClick = {
                                onConfirmDelete(false)
                                onDelete()
                            },
                            enabled = !state.deleting,
                        )
                    }
                }
            }
        }
    }
}

@PreviewHisaab
@Composable
private fun PartyFormScreenPreview() = HisaabPreviewSurface {
    PartyFormContent(
        state = PartyFormUiState(
            partyId = "p1",
            loading = false,
            name = "Sharma Kirana",
            phone = "9876543210",
            note = "Udhaar",
            type = PartyType.CUSTOMER,
        ),
        onBack = {},
        onName = {},
        onPhone = {},
        onNote = {},
        onType = {},
        onSave = {},
        onDelete = {},
        confirmDelete = false,
        onConfirmDelete = {},
    )
}

@PreviewHisaab
@Composable
private fun PartyFormDuplicatePreview() = HisaabPreviewSurface {
    PartyFormContent(
        state = PartyFormUiState(
            loading = false,
            name = "Vikram Malhotra",
            phone = "9812044821",
            duplicatePhone = true,
            type = PartyType.CUSTOMER,
        ),
        onBack = {},
        onName = {},
        onPhone = {},
        onNote = {},
        onType = {},
        onSave = {},
        onDelete = {},
        confirmDelete = false,
        onConfirmDelete = {},
    )
}
