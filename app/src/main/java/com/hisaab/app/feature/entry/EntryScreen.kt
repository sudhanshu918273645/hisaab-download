package com.hisaab.app.feature.entry

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.navigation.compose.hiltViewModel
import com.hisaab.app.R
import com.hisaab.app.core.ui.component.HisaabScaffold
import com.hisaab.app.core.ui.component.NumpadContent
import com.hisaab.app.core.media.BillPhotos
import com.hisaab.app.core.ui.component.NumpadSheet
import com.hisaab.app.core.ui.preview.HisaabPreviewSurface
import com.hisaab.app.core.ui.preview.PreviewHisaab
import com.hisaab.app.core.ui.theme.HisaabMotion
import com.hisaab.app.domain.model.EntryType
import com.hisaab.app.domain.model.PartyType
import com.hisaab.app.feature.ledger.LedgerViewModel
import java.io.File
import kotlinx.coroutines.delay

/** Full-screen host for the shared numpad. The sheet owns the keyboard, haptics and loading. */
@Composable
fun EntryScreen(
    partyId: String,
    kind: EntryType,
    onDone: () -> Unit,
    onBack: () -> Unit,
    entryId: String? = null,
    modifier: Modifier = Modifier,
) {
    val viewModel: EntryViewModel = hiltViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    // Real balance for the GOT "full amount" chip — read through the existing ledger VM,
    // no ViewModel/repository logic is changed.
    val ledgerViewModel: LedgerViewModel = hiltViewModel()
    val ledgerState by ledgerViewModel.uiState.collectAsStateWithLifecycle()
    val fullAmountPaise = ledgerState.netPaise.takeIf { it > 0L }
    LaunchedEffect(partyId, entryId) {
        viewModel.start(partyId, entryId)
        ledgerViewModel.setPartyId(partyId)
    }

    // Bill photo: the camera app writes into app-private filesDir/bills via the existing
    // FileProvider, so no storage and no CAMERA permission is involved.
    val context = LocalContext.current
    var billName by remember { mutableStateOf<String?>(null) }
    // Distinguished from "no change" so an editing save can clear the old photo.
    var billRemoved by remember { mutableStateOf(false) }
    var pendingBill by remember { mutableStateOf<File?>(null) }
    val noCameraMessage = stringResource(R.string.bill_no_camera)

    val billLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { saved ->
        val file = pendingBill
        if (saved && file != null) {
            // Replacing an attached photo leaves the old file unreferenced, so drop it.
            if (billName != null) BillPhotos.delete(context, billName)
            billName = BillPhotos.relativeName(file)
            billRemoved = false
        } else {
            file?.delete()
        }
        pendingBill = null
    }
    LaunchedEffect(state.editing?.id) {
        billName = state.editing?.photoFile
        billRemoved = false
    }

    fun captureBill() {
        val file = BillPhotos.newCaptureFile(context)
        pendingBill = file
        val launched = runCatching { billLauncher.launch(BillPhotos.uriFor(context, file)) }.isSuccess
        if (!launched) {
            file.delete()
            pendingBill = null
            Toast.makeText(context, noCameraMessage, Toast.LENGTH_SHORT).show()
        }
    }

    // One navigation only: the sheet holds its spinner while we wait for the pop.
    LaunchedEffect(state.saved) {
        if (state.saved) {
            delay(HisaabMotion.fadeMs.toLong())
            onDone()
        }
    }

    HisaabScaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            val party = state.party
            if (party == null) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = MaterialTheme.colorScheme.primary,
                )
            } else {
                NumpadSheet(
                    partyName = party.name,
                    partyType = party.type,
                    partyPhone = party.phone,
                    fullAmountPaise = fullAmountPaise,
                    initialKind = kind,
                    quickAmounts = state.quickAmountsPaise,
                    onDismiss = {
                        if (state.error) {
                            viewModel.clearError()
                        } else if (!state.saved) {
                            onBack()
                        }
                    },
                    onSave = { amountPaise, note, dateMillis ->
                        viewModel.save(
                            partyId = partyId,
                            kind = kind,
                            amountPaise = amountPaise,
                            note = note,
                            dateMillis = dateMillis,
                            photoFile = billName,
                            clearPhoto = billRemoved,
                        )
                    },
                    billPhotoName = billName,
                    onCaptureBill = { captureBill() },
                    onRemoveBill = {
                        BillPhotos.delete(context, billName)
                        billName = null
                        billRemoved = true
                    },
                    notePlaceholder = stringResource(
                        if (state.error) R.string.action_retry
                        else R.string.numpad_note_placeholder,
                    ),
                    todayLabel = stringResource(R.string.numpad_date_today),
                    yesterdayLabel = stringResource(R.string.numpad_date_yesterday),
                    cameraLabel = stringResource(R.string.cd_attach_bill),
                    saveLabel = stringResource(
                        if (state.editing != null) R.string.action_save_changes
                        else R.string.numpad_save_label,
                    ),
                    saving = state.saving,
                    initialAmountPaise = state.editing?.amountPaise,
                    initialNote = state.editing?.note,
                    initialDateMillis = state.editing?.entryDate?.times(86_400_000L),
                )
            }
        }
    }
}

@PreviewHisaab
@Composable
private fun EntryScreenPreview() = HisaabPreviewSurface {
    NumpadContent(
        partyName = "Sharma ji",
        partyType = PartyType.CUSTOMER,
        onDismiss = {},
        onSave = { _, _, _ -> },
        quickAmounts = listOf(500_00L, 200_00L, 1_000_00L),
        initialKind = EntryType.GAVE,
        notePlaceholder = stringResource(R.string.numpad_note_placeholder),
        todayLabel = stringResource(R.string.numpad_date_today),
        yesterdayLabel = stringResource(R.string.numpad_date_yesterday),
        cameraLabel = stringResource(R.string.cd_attach_bill),
        saveLabel = stringResource(R.string.numpad_save_label),
        showDragHandle = false,
    )
}
