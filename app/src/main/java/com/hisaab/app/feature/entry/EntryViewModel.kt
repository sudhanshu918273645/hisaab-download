package com.hisaab.app.feature.entry

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hisaab.app.data.repository.EntryRepository
import com.hisaab.app.data.repository.PartyRepository
import com.hisaab.app.domain.model.EntryType
import com.hisaab.app.domain.model.LedgerEntry
import com.hisaab.app.domain.model.Party
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class EntryUiState(
    val party: Party? = null,
    /** Last three amounts from this party, in paise, oldest first. */
    val quickAmountsPaise: List<Long> = emptyList(),
    /** Non-null while editing: the numpad is pre-filled and save keeps the original id. */
    val editing: LedgerEntry? = null,
    val saving: Boolean = false,
    val saved: Boolean = false,
    val error: Boolean = false,
)

/** Hosts the shared numpad: real party, real recent amounts, one real Room write. */
@HiltViewModel
class EntryViewModel @Inject constructor(
    private val parties: PartyRepository,
    private val entries: EntryRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(EntryUiState())
    val uiState = _uiState.asStateFlow()

    /** [entryId] blank means a fresh entry; otherwise the saved row is loaded for editing. */
    fun start(partyId: String, entryId: String? = null) {
        viewModelScope.launch {
            val party = parties.get(partyId)
            val quick = entries.observeEntries(partyId).first()
                .takeLast(3)
                .map { it.amountPaise }
            // A deleted row must never be resurrected by the edit screen.
            val editing = entryId?.takeIf { it.isNotBlank() }
                ?.let { entries.get(it) }
                ?.takeUnless { it.isDeleted }
            _uiState.value = EntryUiState(party = party, quickAmountsPaise = quick, editing = editing)
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = false)
    }

    fun save(
        partyId: String,
        kind: EntryType,
        amountPaise: Long,
        note: String?,
        dateMillis: Long,
        photoFile: String? = null,
        clearPhoto: Boolean = false,
    ) {
        if (amountPaise <= 0L || _uiState.value.saving) return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(saving = true, error = false)
            val original = _uiState.value.editing
            val entry = LedgerEntry(
                id = original?.id ?: UUID.randomUUID().toString(),
                partyId = partyId,
                amountPaise = amountPaise,
                // The user cannot change the sign from the detail sheet, so keep the original.
                type = original?.type ?: kind,
                note = note,
                entryDate = dateMillis / 86_400_000L,
                // clearPhoto is the explicit "user removed the bill" case, so a null new photo
                // never means "keep the old one" on its own.
                photoFile = when {
                    clearPhoto -> null
                    photoFile != null -> photoFile
                    else -> original?.photoFile
                },
                createdAt = original?.createdAt ?: System.currentTimeMillis(),
                isDeleted = original?.isDeleted ?: false,
            )
            val ok = runCatching { entries.save(entry) }.isSuccess
            // On success the ring stays up until the screen is popped, so the sheet never
            // fires its own dismiss on top of navigation.
            _uiState.value = _uiState.value.copy(
                saving = ok,
                saved = ok,
                error = !ok,
            )
        }
    }
}
