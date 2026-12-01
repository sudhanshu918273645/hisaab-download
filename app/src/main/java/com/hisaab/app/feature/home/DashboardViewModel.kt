package com.hisaab.app.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hisaab.app.data.repository.EntryRepository
import com.hisaab.app.data.repository.PartyRepository
import com.hisaab.app.data.repository.ShopRepository
import com.hisaab.app.domain.model.EntryType
import com.hisaab.app.domain.model.LedgerEntry
import com.hisaab.app.domain.model.Party
import com.hisaab.app.domain.model.PartySummary
import com.hisaab.app.domain.model.PartyType
import com.hisaab.app.domain.voice.VoiceEntryParser
import com.hisaab.app.feature.parties.PartySortOption
import com.hisaab.app.feature.parties.PartySorter
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.UUID
import javax.inject.Inject

/**
 * Real Room data only: totals from [EntryRepository.observeTotals], customer rows from
 * [PartyRepository.observeAll] joined once with [EntryRepository.observeAllBalances].
 *
 * There is deliberately no "today" number: no repository exposes a global per-day aggregate,
 * and inventing one from per-party flows would cost one collector per customer.
 */
@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val shops: ShopRepository,
    private val parties: PartyRepository,
    private val entries: EntryRepository,
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val sort = MutableStateFlow(PartySortOption.MOST_DUE)
    private val debouncedQuery = query.debounce(250L).distinctUntilChanged()

    private val shopAndTotals = combine(shops.observe(), entries.observeTotals()) { shop, totals ->
        Pair(shop, totals)
    }

    private val customers = combine(
        parties.observeAll(PartyType.CUSTOMER),
        entries.observeAllBalances(),
    ) { list, balances ->
        val byId = balances.associateBy { it.partyId }
        list.map { party ->
            PartySummary(
                partyId = party.id,
                name = party.name,
                phone = party.phone,
                type = party.type,
                netPaise = byId[party.id]?.net ?: 0L,
                updatedAt = party.updatedAt,
                createdAt = party.createdAt,
            )
        }
    }

    val uiState: StateFlow<DashboardUiState> = combine(
        shopAndTotals,
        customers,
        debouncedQuery,
        sort,
    ) { (shop, totals), allCustomers, text, order ->
        val needle = text.trim()
        val visible = if (needle.isEmpty()) {
            allCustomers
        } else {
            allCustomers.filter { party ->
                party.name.contains(needle, ignoreCase = true) ||
                    party.phone?.contains(needle, ignoreCase = true) == true
            }
        }
        DashboardUiState(
            ownerFirstName = shop?.ownerName
                ?.trim()
                ?.split(Regex("\\s+"))
                ?.firstOrNull()
                .orEmpty(),
            shopName = shop?.name?.trim().orEmpty(),
            totals = totals,
            customers = PartySorter.sort(visible, order),
            sort = order,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardUiState())

    fun setQuery(value: String) {
        query.value = value
    }

    fun setSort(value: PartySortOption) {
        sort.value = value
    }

    /**
     * Called only after the user reviewed the voice draft on screen.
     *
     * The spoken name may be someone the shop never dealt with, so it is resolved against the
     * live directory and, when nothing matches, a new customer is created first — the entry then
     * lands in that brand-new ledger instead of forcing the owner to pick an existing party.
     */
    fun saveVoiceEntry(name: String, amountPaise: Long, type: EntryType) {
        val spoken = name.trim()
        if (spoken.isBlank() || amountPaise <= 0L) return
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val directory = parties.observeAll(null).first()
            val matched = VoiceEntryParser.matchParty(spoken, directory.map { it.name })
            val existing = matched?.let { match ->
                directory.firstOrNull { it.name.equals(match, ignoreCase = true) }
            }
            val party = existing ?: Party(
                id = UUID.randomUUID().toString(),
                name = spoken,
                phone = null,
                type = PartyType.CUSTOMER,
                note = null,
                createdAt = now,
                updatedAt = now,
            ).also { parties.save(it) }
            entries.save(
                LedgerEntry(
                    id = UUID.randomUUID().toString(),
                    partyId = party.id,
                    amountPaise = amountPaise,
                    type = type,
                    note = null,
                    // Local calendar day, the same unit the ledger and date pills use.
                    entryDate = LocalDate.now().toEpochDay(),
                    photoFile = null,
                    createdAt = now,
                ),
            )
        }
    }
}
