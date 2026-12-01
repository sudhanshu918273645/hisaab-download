package com.hisaab.app.feature.parties

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hisaab.app.data.repository.PartyRepository
import com.hisaab.app.domain.model.Party
import com.hisaab.app.domain.model.PartySummary
import com.hisaab.app.domain.model.PartyType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class PartyFormUiState(
    val partyId: String? = null,
    val loading: Boolean = true,
    val name: String = "",
    val phone: String = "",
    val note: String = "",
    val type: PartyType = PartyType.CUSTOMER,
    /** Warning only — a duplicate number never blocks saving. */
    val duplicatePhone: Boolean = false,
    val saving: Boolean = false,
    val deleting: Boolean = false,
    val error: Boolean = false,
) {
    val phoneValid: Boolean get() = phone.isBlank() || phone.length == 10
}

/** Real Room data only. One [uiState] drives the whole add/edit screen. */
@HiltViewModel
class PartyFormViewModel @Inject constructor(
    private val parties: PartyRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(PartyFormUiState())
    val uiState: StateFlow<PartyFormUiState> = _uiState.asStateFlow()

    /** The route's `type` is the initial value; a loaded party overrides it with its own type. */
    fun load(partyId: String?, initialType: PartyType) {
        viewModelScope.launch {
            try {
                val party = if (partyId == null) null else parties.get(partyId)
                _uiState.update { current ->
                    if (party == null) {
                        current.copy(partyId = partyId, loading = false, type = initialType)
                    } else {
                        current.copy(
                            partyId = party.id,
                            loading = false,
                            name = party.name,
                            phone = party.phone.orEmpty(),
                            note = party.note.orEmpty(),
                            type = party.type,
                        )
                    }
                }
                if (party != null) refreshDuplicate(party.phone.orEmpty(), party.id)
            } catch (_: Exception) {
                _uiState.update { it.copy(partyId = partyId, loading = false, error = true) }
            }
        }
    }

    fun setName(value: String) = _uiState.update { it.copy(name = value, error = false) }

    fun setNote(value: String) = _uiState.update { it.copy(note = value, error = false) }

    fun setPhone(value: String) {
        val digits = value.filter { it.isDigit() }.take(10)
        _uiState.update { it.copy(phone = digits, error = false) }
        refreshDuplicate(digits, _uiState.value.partyId)
    }

    fun setType(value: PartyType) = _uiState.update { it.copy(type = value) }

    private fun refreshDuplicate(phone: String, excludeId: String?) {
        if (phone.length < 10) {
            _uiState.update { it.copy(duplicatePhone = false) }
            return
        }
        viewModelScope.launch {
            try {
                val existing = parties.observeAll(null).first().map { party ->
                    PartySummary(
                        partyId = party.id,
                        name = party.name,
                        phone = party.phone,
                        type = party.type,
                        netPaise = 0L,
                        updatedAt = party.updatedAt,
                    )
                }
                _uiState.update {
                    it.copy(duplicatePhone = DuplicatePhoneDetector.isDuplicate(phone, excludeId, existing))
                }
            } catch (_: Exception) {
                _uiState.update { it.copy(duplicatePhone = false) }
            }
        }
    }

    fun save(onDone: () -> Unit) {
        val current = _uiState.value
        if (current.name.isBlank() || !current.phoneValid || current.saving) return
        viewModelScope.launch {
            _uiState.update { it.copy(saving = true, error = false) }
            try {
                val now = System.currentTimeMillis()
                val previous = current.partyId?.let { parties.get(it) }
                parties.save(
                    Party(
                        id = current.partyId ?: UUID.randomUUID().toString(),
                        name = current.name.trim(),
                        phone = current.phone.trim().takeIf { it.isNotBlank() },
                        type = current.type,
                        note = current.note.trim().takeIf { it.isNotBlank() },
                        createdAt = previous?.createdAt ?: now,
                        updatedAt = now,
                    ),
                )
                onDone()
            } catch (_: Exception) {
                _uiState.update { it.copy(saving = false, error = true) }
            }
        }
    }

    fun delete(onDone: () -> Unit) {
        val id = _uiState.value.partyId ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(deleting = true, error = false) }
            try {
                parties.softDelete(id)
                onDone()
            } catch (_: Exception) {
                _uiState.update { it.copy(deleting = false, error = true) }
            }
        }
    }
}
