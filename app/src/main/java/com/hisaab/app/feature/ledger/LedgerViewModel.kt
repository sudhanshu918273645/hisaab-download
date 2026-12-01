package com.hisaab.app.feature.ledger

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hisaab.app.data.db.dao.ReminderDao
import com.hisaab.app.data.db.entity.ReminderEntity
import com.hisaab.app.data.repository.EntryRepository
import com.hisaab.app.data.repository.PartyRepository
import com.hisaab.app.domain.model.LedgerEntry
import com.hisaab.app.domain.model.LedgerLine
import com.hisaab.app.domain.model.Party
import com.hisaab.app.domain.model.ReminderStatus
import com.hisaab.app.domain.usecase.BalanceCalculator
import com.hisaab.app.feature.reminders.ReminderChannel
import com.hisaab.app.feature.reminders.ReminderComposer
import com.hisaab.app.feature.reminders.ReminderRowUi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/** One screen state, driven only by Room flows. */
data class LedgerUiState(
    val party: Party? = null,
    val netPaise: Long = 0L,
    val lines: List<LedgerLine> = emptyList(),
    /** Newly inserted ids whose one-shot fade has not been marked played yet. */
    val pendingWriteInIds: Set<String> = emptySet(),
    /** This party's saved reminder, used by the real Message / Remind actions. */
    val reminder: ReminderEntity? = null,
)

/** One emission of the four live flows; Kotlin has no built-in Quadruple. */
private data class LedgerSnapshot(
    val party: Party?,
    val entries: List<LedgerEntry>,
    val balance: Long,
    val reminder: ReminderEntity?,
)

/**
 * Ledger state for one party.
 *
 * The one-shot fade is triggered by *arrival*, not by composition: the first emission only
 * records the ids it already knows, and every later id is a fresh entry. Ids are marked played
 * once the fade has had time to finish, so scrolling an old row can never replay it.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class LedgerViewModel @Inject constructor(
    private val entries: EntryRepository,
    private val parties: PartyRepository,
    private val reminders: ReminderDao,
    private val composer: ReminderComposer,
) : ViewModel() {

    private val partyId = MutableStateFlow("")
    private val _uiState = MutableStateFlow(LedgerUiState())
    val uiState = _uiState.asStateFlow()

    private val _deleted = Channel<String>(Channel.BUFFERED)
    val deletedEvents = _deleted.receiveAsFlow()

    private val knownIds = mutableSetOf<String>()
    private val playedIds = mutableSetOf<String>()
    private val pendingIds = mutableSetOf<String>()
    private var firstEmission = true

    init {
        viewModelScope.launch {
            partyId
                .filter { it.isNotBlank() }
                .distinctUntilChanged()
                .onEach {
                    firstEmission = true
                    knownIds.clear()
                    pendingIds.clear()
                }
                .flatMapLatest { id ->
                    combine(
                        // One row, not the whole directory: a big shop's party list used to be
                        // re-read and linear-scanned on every entry change.
                        parties.observe(id),
                        entries.observeEntries(id),
                        entries.observeBalance(id),
                        reminders.observeForParty(id).map { saved ->
                            saved.firstOrNull { it.status != ReminderStatus.DONE }
                                ?: saved.firstOrNull()
                        },
                    ) { party, list, balance, reminder ->
                        LedgerSnapshot(party, list, balance, reminder)
                    }
                }
                .collect { snapshot ->
                    val (party, list, balance, reminder) = snapshot
                    val ids = list.map { it.id }.toSet()
                    val fresh = if (firstEmission) {
                        firstEmission = false
                        emptySet()
                    } else {
                        ids - knownIds
                    }
                    knownIds.addAll(ids)
                    pendingIds.addAll(fresh)
                    _uiState.value = LedgerUiState(
                        party = party,
                        netPaise = balance,
                        lines = BalanceCalculator.runningBalance(list),
                        pendingWriteInIds = pendingIds.toSet(),
                        reminder = reminder,
                    )
                }
        }
    }

    fun setPartyId(id: String) {
        partyId.value = id
    }

    fun markWriteInPlayed(ids: Set<String>) {
        if (ids.isEmpty()) return
        val newlyPlayed = ids - playedIds
        if (newlyPlayed.isEmpty()) return
        playedIds.addAll(newlyPlayed)
        pendingIds.removeAll(newlyPlayed)
        _uiState.value = _uiState.value.copy(pendingWriteInIds = pendingIds.toSet())
    }

    fun deleteEntry(id: String) {
        viewModelScope.launch {
            entries.softDelete(id)
            _deleted.send(id)
        }
    }

    fun restoreEntry(id: String) {
        viewModelScope.launch { entries.restore(id) }
    }

    /** Drops a wrongly attached bill; the caller deletes the image file itself. */
    fun removeBill(entryId: String) {
        viewModelScope.launch {
            entries.get(entryId)?.let { entry -> entries.save(entry.copy(photoFile = null)) }
        }
    }

    /** Same composer as the Reminders tab, so the two entry points never disagree. */
    suspend fun reminderMessage(name: String, netPaise: Long, lang: String): String =
        composer.message(name, netPaise, lang)

    suspend fun sendReminder(
        row: ReminderRowUi,
        channel: ReminderChannel,
        message: String,
    ): Boolean = composer.send(row, channel, message)

    fun markReminderDone(row: ReminderRowUi) {
        viewModelScope.launch { composer.markDone(row) }
    }

    fun setReminderDueDate(row: ReminderRowUi, day: Long) {
        viewModelScope.launch { composer.saveDueDate(row, day) }
    }

    fun removeReminderDueDate(id: String) {
        viewModelScope.launch { composer.removeDueDate(id) }
    }
}
