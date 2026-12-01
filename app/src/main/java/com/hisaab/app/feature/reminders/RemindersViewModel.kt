package com.hisaab.app.feature.reminders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hisaab.app.data.db.dao.BalanceRow
import com.hisaab.app.data.db.dao.ReminderDao
import com.hisaab.app.data.db.dao.SettingDao
import com.hisaab.app.data.db.entity.ReminderEntity
import com.hisaab.app.data.db.entity.ReminderTemplateEntity
import com.hisaab.app.data.repository.EntryRepository
import com.hisaab.app.data.repository.PartyRepository
import com.hisaab.app.data.repository.SettingsKeys
import com.hisaab.app.domain.model.Party
import com.hisaab.app.domain.model.ReminderStatus
import com.hisaab.app.domain.reminder.ReminderMessageBuilder
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

/** ALL is the default: every party we still have to collect from, dated or not. */
enum class ReminderSegment { ALL, OVERDUE, TODAY, UPCOMING, DONE }

/** The two real hand-off channels offered in the reminder sheet. */
enum class ReminderChannel { WHATSAPP, SMS }

/**
 * One party row as the screen needs it: name and phone come from [Party], the money from
 * [EntryRepository.observeAllBalances], the due date from [ReminderDao]. Paise only, never
 * a floating point number.
 */
data class ReminderRowUi(
    /** `ReminderEntity.id`; empty when this party has no saved reminder date yet. */
    val reminderId: String = "",
    val partyId: String,
    val name: String,
    val phone: String?,
    val netPaise: Long,
    /** Epoch-day, straight from `ReminderEntity.dueDate`. Equals today when there is no date. */
    val dueDate: Long,
    val done: Boolean = false,
    /** False means "no due date saved" — the row then belongs only to the ALL segment. */
    val hasDueDate: Boolean = true,
)

data class RemindersUiState(
    val loading: Boolean = true,
    val segment: ReminderSegment = ReminderSegment.ALL,
    /** Row count per segment, so every pill can show a real number. */
    val counts: Map<ReminderSegment, Int> = emptyMap(),
    /** Rows of the selected segment only. */
    val rows: List<ReminderRowUi> = emptyList(),
    /** Sum of money still owed to the shopkeeper, over distinct parties. */
    val collectPaise: Long = 0L,
    /** Distinct parties we still have to collect from. */
    val collectPartyCount: Int = 0,
    /** False when there is nobody to collect from — not "this segment is empty". */
    val hasAnyToCollect: Boolean = false,
)

/**
 * Only money **to collect** belongs here: a positive balance from [balances]. A settled or
 * negative party is deliberately absent, and a soft-deleted party can never reappear as a
 * mystery row. A collectible party with no due date is still listed (in ALL) so the owner can
 * send a reminder without first inventing a date.
 */
internal fun buildRemindersState(
    parties: List<Party>,
    balances: List<BalanceRow>,
    reminders: List<ReminderEntity>,
    selected: ReminderSegment,
    today: Long,
): RemindersUiState {
    val partyById = parties.filter { !it.isDeleted }.associateBy { it.id }
    val netByParty = balances.associate { it.partyId to it.net }

    val rows = partyById.values.mapNotNull { party ->
        val net = netByParty[party.id] ?: 0L
        if (!ReminderMessageBuilder.shouldRemind(net)) return@mapNotNull null
        // One row per party: prefer a pending date, otherwise show its last saved date.
        val saved = reminders.filter { it.partyId == party.id }
            .let { list -> list.firstOrNull { it.status != ReminderStatus.DONE } ?: list.firstOrNull() }
        ReminderRowUi(
            reminderId = saved?.id.orEmpty(),
            partyId = party.id,
            name = party.name,
            phone = party.phone,
            netPaise = net,
            dueDate = saved?.dueDate ?: today,
            done = saved?.status == ReminderStatus.DONE,
            hasDueDate = saved != null,
        )
    }

    fun segmentOf(row: ReminderRowUi): ReminderSegment = when {
        !row.hasDueDate -> ReminderSegment.ALL
        row.done -> ReminderSegment.DONE
        row.dueDate < today -> ReminderSegment.OVERDUE
        row.dueDate == today -> ReminderSegment.TODAY
        else -> ReminderSegment.UPCOMING
    }

    // ALL is the union of every segment, not just the rows without a date.
    val counts = rows.groupingBy(::segmentOf).eachCount().toMutableMap()
    counts[ReminderSegment.ALL] = rows.size
    val selectedRows = if (selected == ReminderSegment.ALL) {
        // Biggest dues first: the shopkeeper sees who needs chasing most.
        rows.sortedWith(compareByDescending<ReminderRowUi> { it.netPaise }.thenBy { it.name })
    } else {
        rows.filter { segmentOf(it) == selected }
            .sortedWith(
                if (selected == ReminderSegment.DONE) {
                    compareByDescending<ReminderRowUi> { it.dueDate }.thenBy { it.name }
                } else {
                    compareBy<ReminderRowUi> { it.dueDate }.thenByDescending { it.netPaise }
                },
            )
    }

    return RemindersUiState(
        loading = false,
        segment = selected,
        counts = counts,
        rows = selectedRows,
        collectPaise = rows.sumOf { it.netPaise },
        collectPartyCount = rows.size,
        hasAnyToCollect = rows.isNotEmpty(),
    )
}

/**
 * One flow per table, folded into a single UI state. The selected segment is local
 * navigation state; "today" is read fresh on every emission so a long-lived tab does not
 * keep classifying rows against yesterday.
 */
@HiltViewModel
class RemindersViewModel @Inject constructor(
    parties: PartyRepository,
    entries: EntryRepository,
    private val reminders: ReminderDao,
    private val settings: SettingDao,
    private val composer: ReminderComposer,
) : ViewModel() {

    private val segment = MutableStateFlow(ReminderSegment.ALL)

    /** App language drives the default template; the sheet may still switch it per message. */
    val language: StateFlow<String> = settings.observe(SettingsKeys.LANGUAGE)
        .map { if (it == "hi") "hi" else "en" }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "en")

    val uiState: StateFlow<RemindersUiState> = combine(
        parties.observeAll(),
        entries.observeAllBalances(),
        reminders.observeAll(),
        segment,
    ) { partyList, balanceList, reminderList, selected ->
        buildRemindersState(
            parties = partyList,
            balances = balanceList,
            reminders = reminderList,
            selected = selected,
            today = LocalDate.now().toEpochDay(),
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = RemindersUiState(),
    )

    fun setSegment(value: ReminderSegment) {
        if (value != segment.value) segment.value = value
    }

    suspend fun messageFor(row: ReminderRowUi): String = messageFor(row, language.value)

    /** Renders with an explicit language (the sheet's language chip). */
    suspend fun messageFor(row: ReminderRowUi, lang: String): String =
        composer.message(row.name, row.netPaise, lang)

    /** Hand-off only; never marks done and never claims the message was delivered. */
    suspend fun send(row: ReminderRowUi, channel: ReminderChannel, message: String): Boolean =
        composer.send(row, channel, message)

    /** Explicit user action only: sending a message never marks a reminder done by itself. */
    fun markDone(row: ReminderRowUi) {
        viewModelScope.launch { composer.markDone(row) }
    }

    fun setDueDate(row: ReminderRowUi, dueEpochDay: Long) {
        viewModelScope.launch { composer.saveDueDate(row, dueEpochDay) }
    }

    fun removeDueDate(reminderId: String) {
        viewModelScope.launch { composer.removeDueDate(reminderId) }
    }

    fun saveTemplate(lang: String, body: String) {
        viewModelScope.launch {
            val normalized = if (lang == "hi") "hi" else "en"
            settings.putReminderTemplate(
                ReminderTemplateEntity(
                    id = ReminderComposer.templateId(normalized),
                    lang = normalized,
                    body = body,
                ),
            )
        }
    }

    fun resetTemplate(lang: String) {
        viewModelScope.launch {
            val normalized = if (lang == "hi") "hi" else "en"
            settings.putReminderTemplate(
                ReminderTemplateEntity(
                    id = ReminderComposer.templateId(normalized),
                    lang = normalized,
                    body = ReminderComposer.defaultTemplate(normalized),
                ),
            )
        }
    }
}
