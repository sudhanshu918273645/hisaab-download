package com.hisaab.app.feature.parties

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hisaab.app.R
import com.hisaab.app.core.ui.component.EmptyState
import com.hisaab.app.core.ui.component.HisaabFilterChip
import com.hisaab.app.core.ui.component.HisaabScaffold
import com.hisaab.app.core.ui.component.PartyRowSkeleton
import com.hisaab.app.core.ui.preview.HisaabPreviewSurface
import com.hisaab.app.core.ui.preview.PreviewHisaab
import com.hisaab.app.core.ui.theme.LocalHisaabSpacing
import com.hisaab.app.domain.model.PartySummary
import com.hisaab.app.domain.model.PartyType
import com.hisaab.app.feature.home.CompactTopBar
import com.hisaab.app.feature.home.ExpandingSearch
import com.hisaab.app.feature.navigation.AppTab
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Customers / Suppliers directory. The bottom nav belongs to [AppNavigation] — this screen
 * only draws its own header, totals, segment, top-bar search, sort row, cards and undo snackbar.
 */
@Composable
fun PartiesListScreen(
    onOpenParty: (String) -> Unit,
    onAddParty: (PartyType) -> Unit,
    onTab: (AppTab) -> Unit,
    currentTab: AppTab = AppTab.PARTIES,
    modifier: Modifier = Modifier,
) {
    val viewModel = rememberPartiesViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var searchText by rememberSaveable { mutableStateOf("") }
    var searchOpen by rememberSaveable { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val deletedMessage = stringResource(R.string.party_deleted)
    val undoLabel = stringResource(R.string.action_undo)

    val dismissSearch = {
        searchText = ""
        viewModel.setQuery("")
        searchOpen = false
    }
    BackHandler(enabled = searchOpen, onBack = dismissSearch)

    LaunchedEffect(Unit) {
        viewModel.deletedEvents.collect { id ->
            // Exactly five seconds to undo. Reduced motion changes nothing here: the
            // timeout is a plain timer, not an animated countdown stroke.
            val timer = launch {
                delay(5_000L)
                snackbarHostState.currentSnackbarData?.dismiss()
            }
            val result = snackbarHostState.showSnackbar(
                message = deletedMessage,
                actionLabel = undoLabel,
                duration = SnackbarDuration.Indefinite,
            )
            timer.cancel()
            if (result == SnackbarResult.ActionPerformed) viewModel.undoDelete(id)
        }
    }

    PartiesListContent(
        state = state,
        searchText = searchText,
        searchOpen = searchOpen,
        onSearchChange = { text ->
            searchText = text
            viewModel.setQuery(text)
        },
        onSearchOpen = { searchOpen = true },
        onSearchDismiss = dismissSearch,
        onTabChange = viewModel::setTab,
        onSortChange = viewModel::setSort,
        onOpenParty = onOpenParty,
        onAddParty = onAddParty,
        onDeleteParty = viewModel::deleteParty,
        snackbarHostState = snackbarHostState,
        modifier = modifier,
    )
}

/** Stateless body — previews render this directly because the route needs a Hilt Application. */
@Composable
private fun PartiesListContent(
    state: PartiesUiState,
    searchText: String,
    searchOpen: Boolean,
    onSearchChange: (String) -> Unit,
    onSearchOpen: () -> Unit,
    onSearchDismiss: () -> Unit,
    onTabChange: (PartyType) -> Unit,
    onSortChange: (PartySortOption) -> Unit,
    onOpenParty: (String) -> Unit,
    onAddParty: (PartyType) -> Unit,
    onDeleteParty: (String) -> Unit,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalHisaabSpacing.current
    val searchLabel = stringResource(R.string.search_parties)

    HisaabScaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            if (!searchOpen) {
                PartiesBottomActions(onAddParty = { onAddParty(state.tab) })
            }
        },
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            // Keep the focusable search field outside the LazyColumn: asking BringIntoViewRequester
            // from a list item before its parent is placed crashes on some devices.
            CompactTopBar(
                shopName = state.shopName,
                ownerName = state.ownerName,
                onSearch = onSearchOpen,
                searchDescription = searchLabel,
                searchTestTag = "parties_header_search",
                modifier = Modifier.padding(horizontal = spacing.screenH),
            )
            if (!searchOpen) {
                PartySegmented(
                    selected = state.tab,
                    onSelect = onTabChange,
                    customerCount = state.customerCount,
                    supplierCount = state.supplierCount,
                    modifier = Modifier.padding(horizontal = spacing.screenH),
                )
            }
            ExpandingSearch(
                expanded = searchOpen,
                query = searchText,
                onQueryChange = onSearchChange,
                onDismiss = onSearchDismiss,
                placeholder = searchLabel,
                modifier = Modifier.padding(horizontal = spacing.screenH),
            )
            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentPadding = PaddingValues(
                    bottom = spacing.x5 + spacing.s,
                ),
                verticalArrangement = Arrangement.spacedBy(spacing.s),
            ) {
            // Results-only while searching: no sort row or result-count banner.
            if (!searchOpen) {
                item(key = "parties_sort") {
                    PartySortRow(
                        sort = state.sort,
                        onSortChange = onSortChange,
                        modifier = Modifier.padding(top = spacing.s),
                    )
                }
            }
            if (state.query.isNotBlank()) {
                item(key = "parties_results") {
                    Text(
                        text = stringResource(R.string.party_results_count, state.items.size),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = spacing.screenH),
                    )
                }
            }

            if (state.loading) {
                items(count = 5, key = { "party_skeleton_$it" }) {
                    PartyRowSkeleton(
                        modifier = Modifier.padding(horizontal = spacing.screenH),
                    )
                }
            } else if (state.items.isEmpty()) {
                if (!searchOpen || searchText.isNotBlank()) {
                    item(key = "parties_empty") {
                        EmptyState(
                            title = stringResource(
                                if (searchText.isNotBlank()) R.string.empty_search_title
                                else R.string.empty_customers_title,
                            ),
                            body = stringResource(
                                if (searchText.isNotBlank()) R.string.empty_search_body
                                else R.string.empty_customers_body,
                            ),
                            illustration = {},
                            modifier = Modifier.padding(bottom = spacing.x6),
                        )
                    }
                }
            } else {
                items(items = state.items, key = { it.partyId }) { party ->
                    PartyCard(
                        party = party,
                        onOpen = { onOpenParty(party.partyId) },
                        onDelete = { onDeleteParty(party.partyId) },
                        modifier = Modifier.padding(horizontal = spacing.screenH),
                    )
                }
                }
            }
        }
    }
}

@Composable
private fun PartySortRow(
    sort: PartySortOption,
    onSortChange: (PartySortOption) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalHisaabSpacing.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = spacing.screenH),
        horizontalArrangement = Arrangement.spacedBy(spacing.s),
    ) {
        HisaabFilterChip(
            label = stringResource(R.string.sort_most_due),
            selected = sort == PartySortOption.MOST_DUE,
            onClick = { onSortChange(PartySortOption.MOST_DUE) },
            modifier = Modifier.heightIn(min = spacing.touch),
        )
        HisaabFilterChip(
            label = stringResource(R.string.sort_latest),
            selected = sort == PartySortOption.LATEST,
            onClick = { onSortChange(PartySortOption.LATEST) },
            modifier = Modifier.heightIn(min = spacing.touch),
        )
        HisaabFilterChip(
            label = stringResource(R.string.sort_name),
            selected = sort == PartySortOption.NAME,
            onClick = { onSortChange(PartySortOption.NAME) },
            modifier = Modifier.heightIn(min = spacing.touch),
        )
    }
}

private val previewParties = listOf(
    PartySummary("p1", "Vikram Malhotra", "+91 98120 44821", PartyType.CUSTOMER, 8_450_00L, System.currentTimeMillis() - 2L * 60L * 60L * 1000L),
    PartySummary("p2", "Sunita Devi", "+91 91360 88210", PartyType.CUSTOMER, -3_200_00L, System.currentTimeMillis() - 40L * 24L * 60L * 60L * 1000L),
    PartySummary("p3", "Kalyan Garments", "+91 97690 12345", PartyType.CUSTOMER, 16_900_00L, System.currentTimeMillis() - 3L * 24L * 60L * 60L * 1000L),
)

@PreviewHisaab
@Composable
private fun PartiesListScreenPreview() = HisaabPreviewSurface {
    PartiesListContent(
        state = PartiesUiState(
            items = previewParties,
            loading = false,
            customerCount = 148,
            supplierCount = 32,
            receivablePaise = 42_850_00L,
            shopName = "Sudhanshu Kirana",
            ownerName = "Sudhanshu",
        ),
        searchText = "",
        searchOpen = false,
        onSearchChange = {},
        onSearchOpen = {},
        onSearchDismiss = {},
        onTabChange = {},
        onSortChange = {},
        onOpenParty = {},
        onAddParty = {},
        onDeleteParty = {},
        snackbarHostState = remember { SnackbarHostState() },
    )
}

@PreviewHisaab
@Composable
private fun PartiesListEmptyPreview() = HisaabPreviewSurface {
    PartiesListContent(
        state = PartiesUiState(
            loading = false,
            customerCount = 0,
            supplierCount = 0,
        ),
        searchText = "",
        searchOpen = false,
        onSearchChange = {},
        onSearchOpen = {},
        onSearchDismiss = {},
        onTabChange = {},
        onSortChange = {},
        onOpenParty = {},
        onAddParty = {},
        onDeleteParty = {},
        snackbarHostState = remember { SnackbarHostState() },
    )
}
