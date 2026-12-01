package com.hisaab.app.feature.reports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import com.hisaab.app.data.repository.EntryRepository
import com.hisaab.app.data.repository.PartyRepository
import com.hisaab.app.domain.model.EntryType
import com.hisaab.app.domain.model.LedgerEntry
import com.hisaab.app.domain.model.Party
import com.hisaab.app.domain.model.PartySummary
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale
import javax.inject.Inject

/** Date presets shown as chips. Custom is a labelled placeholder in V1. */
enum class ReportRange { THIS_MONTH, LAST_MONTH, THIS_YEAR, CUSTOM }

/** One bar of the six-month chart. `netPaise > 0` means money to receive. */
data class MonthlyNet(val label: String, val netPaise: Long)

data class ReportUiState(
    val range: ReportRange = ReportRange.THIS_MONTH,
    val gavePaise: Long = 0L,
    val gotPaise: Long = 0L,
    val gaveCount: Int = 0,
    val gotCount: Int = 0,
    val netPaise: Long = 0L,
    val topDue: List<PartySummary> = emptyList(),
    val monthly: List<MonthlyNet> = emptyList(),
) {
    /** Recovery ratio is pixel geometry for a progress bar only — never money arithmetic. */
    val recoveryFraction: Float
        get() = if (gavePaise <= 0L) 0f else ((gotPaise.toDouble() / gavePaise.toDouble()).coerceIn(0.0, 1.0)).toFloat()

    val recoveryPercent: Int
        get() = (recoveryFraction * 100).toInt()
}

/** Inclusive epoch-day bounds. Every total in Reports comes from real entries in this window. */
internal fun ReportRange.bounds(today: LocalDate = LocalDate.now()): Pair<Long, Long> {
    val from: LocalDate
    val to: LocalDate
    when (this) {
        ReportRange.THIS_MONTH -> {
            val month = YearMonth.from(today)
            from = month.atDay(1)
            to = month.atEndOfMonth()
        }
        ReportRange.LAST_MONTH -> {
            val month = YearMonth.from(today).minusMonths(1)
            from = month.atDay(1)
            to = month.atEndOfMonth()
        }
        ReportRange.THIS_YEAR -> {
            from = today.withDayOfYear(1)
            to = today.withDayOfYear(today.lengthOfYear())
        }
        ReportRange.CUSTOM -> {
            // Not wired in V1; fall back to this month so no fake range is ever shown.
            val month = YearMonth.from(today)
            from = month.atDay(1)
            to = month.atEndOfMonth()
        }
    }
    return from.toEpochDay() to to.toEpochDay()
}

/**
 * Reports state is derived from the same ledger entries the rest of the app uses.
 * No separate report database, no silent "ready to share" claims.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ReportsViewModel @Inject constructor(
    private val entries: EntryRepository,
    partyRepo: PartyRepository,
) : ViewModel() {

    private val range = MutableStateFlow(ReportRange.THIS_MONTH)
    private val parties: Flow<List<Party>> = partyRepo.observeAll()

    fun setRange(value: ReportRange) {
        range.value = value
    }

    private val currentRange: Flow<ReportUiState> =
        range.combine(parties) { selected, all ->
            selected to all.filter { !it.isDeleted }
        }
            .flatMapLatest { (selected, partyList) ->
                if (partyList.isEmpty()) {
                    flowOf(ReportUiState(range = selected))
                } else {
                    val (fromDay, toDay) = selected.bounds()
                    combine(partyList.map { party ->
                        entries.observeEntriesBetween(party.id, fromDay, toDay)
                    }) { perParty: Array<List<LedgerEntry>> ->
                        val rows = perParty.flatMap { it }.filter { !it.isDeleted }
                        var gave = 0L
                        var got = 0L
                        var gaveCount = 0
                        var gotCount = 0
                        val netByParty = mutableMapOf<String, Long>()

                        rows.forEach { entry ->
                            if (entry.type == EntryType.GAVE) {
                                gave += entry.amountPaise
                                gaveCount++
                                netByParty[entry.partyId] =
                                    (netByParty[entry.partyId] ?: 0L) + entry.amountPaise
                            } else {
                                got += entry.amountPaise
                                gotCount++
                                netByParty[entry.partyId] =
                                    (netByParty[entry.partyId] ?: 0L) - entry.amountPaise
                            }
                        }

                        val byId = partyList.associateBy { it.id }
                        val topDue = netByParty
                            .filterValues { it > 0L }
                            .mapNotNull { (id, net) ->
                                byId[id]?.let { party ->
                                    PartySummary(
                                        partyId = party.id,
                                        name = party.name,
                                        phone = party.phone,
                                        type = party.type,
                                        netPaise = net,
                                        updatedAt = party.updatedAt,
                                    )
                                }
                            }
                            .sortedByDescending { it.netPaise }
                            .take(4)

                        ReportUiState(
                            range = selected,
                            gavePaise = gave,
                            gotPaise = got,
                            gaveCount = gaveCount,
                            gotCount = gotCount,
                            netPaise = gave - got,
                            topDue = topDue,
                        )
                    }
                }
            }

    private val sixMonths: Flow<List<MonthlyNet>> =
        parties.flatMapLatest { partyList ->
            val active = partyList.filter { !it.isDeleted }
            if (active.isEmpty()) {
                flowOf(emptyList())
            } else {
                combine(active.map { entries.observeEntries(it.id) }) { perParty: Array<List<LedgerEntry>> ->
                    val rows = perParty.flatMap { it }.filter { !it.isDeleted }
                    val now = YearMonth.now()
                    (5 downTo 0).map { back ->
                        val month = now.minusMonths(back.toLong())
                        val net = rows.fold(0L) { total, entry ->
                            if (YearMonth.from(LocalDate.ofEpochDay(entry.entryDate)) == month) {
                                total + if (entry.type == EntryType.GAVE) entry.amountPaise else -entry.amountPaise
                            } else total
                        }
                        MonthlyNet(
                            label = month.month.getDisplayName(TextStyle.SHORT, Locale.getDefault()),
                            netPaise = net,
                        )
                    }
                }
            }
        }

    val uiState: StateFlow<ReportUiState> = currentRange
        .combine(sixMonths) { state, monthly -> state.copy(monthly = monthly) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ReportUiState())
}
