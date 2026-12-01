package com.hisaab.app.feature.parties

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hisaab.app.data.repository.EntryRepository
import com.hisaab.app.data.repository.PartyRepository
import com.hisaab.app.data.repository.ShopRepository
import com.hisaab.app.domain.model.Party
import com.hisaab.app.domain.model.PartySummary
import com.hisaab.app.domain.model.PartyType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PartiesUiState(
    val items: List<PartySummary> = emptyList(),
    val loading: Boolean = true,
    val query: String = "",
    val tab: PartyType = PartyType.CUSTOMER,
    val sort: PartySortOption = PartySortOption.MOST_DUE,
    /** Both counts come from PartyRepository.observeCount, never from a literal. */
    val customerCount: Int = 0,
    val supplierCount: Int = 0,
    /** Real receivable total from EntryRepository.observeTotals. */
    val receivablePaise: Long = 0L,
    val shopName: String = "",
    val ownerName: String = "",
)

private data class HeaderData(
    val shopName: String,
    val ownerName: String,
    val receivablePaise: Long,
    val customerCount: Int,
    val supplierCount: Int,
)

private data class Selection(
    val type: PartyType,
    val query: String,
    val sort: PartySortOption,
    val header: HeaderData,
)

/** Real Room data only — no mocks. Search is debounced by 250 ms. */
@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
@HiltViewModel
class PartiesViewModel @Inject constructor(
    private val parties: PartyRepository,
    private val entries: EntryRepository,
    private val shops: ShopRepository,
) : ViewModel() {

    private val tab = MutableStateFlow(PartyType.CUSTOMER)
    private val query = MutableStateFlow("")
    private val debouncedQuery = query.debounce(250L).distinctUntilChanged()
    private val sort = MutableStateFlow(PartySortOption.MOST_DUE)
    private val _deleted = Channel<String>(Channel.BUFFERED)

    val deletedEvents = _deleted.receiveAsFlow()

    private val header = combine(
        shops.observe(),
        entries.observeTotals(),
        parties.observeCount(PartyType.CUSTOMER),
        parties.observeCount(PartyType.SUPPLIER),
    ) { shop, totals, customers, suppliers ->
        HeaderData(
            shopName = shop?.name?.trim().orEmpty(),
            ownerName = shop?.ownerName?.trim().orEmpty(),
            receivablePaise = totals.lenaPaise,
            customerCount = customers,
            supplierCount = suppliers,
        )
    }

    val uiState: StateFlow<PartiesUiState> = combine(
        header,
        tab,
        debouncedQuery,
        sort,
    ) { h, t, q, s -> Selection(t, q, s, h) }
        .flatMapLatest { selection ->
            combine(parties.observeAll(selection.type), entries.observeAllBalances()) { list, balances ->
                val byId = balances.associateBy { it.partyId }
                val summaries = list.map { party ->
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
                val filtered = if (selection.query.isBlank()) {
                    summaries
                } else {
                    val needle = selection.query.trim()
                    summaries.filter {
                        it.name.contains(needle, ignoreCase = true) ||
                            it.phone?.contains(needle, ignoreCase = true) == true
                    }
                }
                PartiesUiState(
                    items = PartySorter.sort(filtered, selection.sort),
                    loading = false,
                    query = selection.query,
                    tab = selection.type,
                    sort = selection.sort,
                    customerCount = selection.header.customerCount,
                    supplierCount = selection.header.supplierCount,
                    receivablePaise = selection.header.receivablePaise,
                    shopName = selection.header.shopName,
                    ownerName = selection.header.ownerName,
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PartiesUiState())

    fun setTab(value: PartyType) {
        tab.value = value
    }

    fun setQuery(value: String) {
        query.value = value
    }

    fun setSort(value: PartySortOption) {
        sort.value = value
    }

    suspend fun getParty(id: String): Party? = parties.get(id)

    suspend fun hasDuplicatePhone(phone: String?, excludeId: String?): Boolean {
        val all = parties.observeAll(null).first().map { party ->
            PartySummary(
                partyId = party.id,
                name = party.name,
                phone = party.phone,
                type = party.type,
                netPaise = 0L,
                updatedAt = party.updatedAt,
                createdAt = party.createdAt,
            )
        }
        return DuplicatePhoneDetector.isDuplicate(phone, excludeId, all)
    }

    fun saveParty(
        id: String?,
        name: String,
        phone: String?,
        note: String?,
        type: PartyType,
    ) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            parties.save(
                Party(
                    id = id ?: java.util.UUID.randomUUID().toString(),
                    name = name.trim(),
                    phone = phone?.trim(),
                    type = type,
                    note = note?.trim().takeUnless { it.isNullOrBlank() },
                    createdAt = now,
                    updatedAt = now,
                ),
            )
        }
    }

    fun deleteParty(id: String) {
        viewModelScope.launch {
            parties.softDelete(id)
            _deleted.send(id)
        }
    }

    fun undoDelete(id: String) {
        viewModelScope.launch { parties.restore(id) }
    }
}
