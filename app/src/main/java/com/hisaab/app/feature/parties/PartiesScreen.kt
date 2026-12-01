package com.hisaab.app.feature.parties

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hisaab.app.R
import com.hisaab.app.core.ui.component.BalanceChip
import com.hisaab.app.core.ui.component.EmptyState
import com.hisaab.app.core.ui.component.HisaabScaffold
import com.hisaab.app.core.ui.component.PartyAvatar
import com.hisaab.app.domain.model.Party
import com.hisaab.app.domain.model.PartyType
import com.hisaab.app.domain.model.PartySummary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Customers / Suppliers with search, sort, add / edit and a 5-second undo. */
@Composable
fun PartiesScreen() {
    val viewModel: PartiesViewModel = viewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var searchText by rememberSaveable { mutableStateOf("") }
    var showForm by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Party?>(null) }
    val scope = rememberCoroutineScope()
    val deletedMessage = stringResource(R.string.party_deleted)
    val undoLabel = stringResource(R.string.action_undo)

    LaunchedEffect(Unit) {
        viewModel.deletedEvents.collect { id ->
            val result = snackbarHostState.showSnackbar(
                message = deletedMessage,
                actionLabel = undoLabel,
                duration = SnackbarDuration.Indefinite,
            )
            if (result == SnackbarResult.ActionPerformed) viewModel.undoDelete(id)
        }
    }
    LaunchedEffect(snackbarHostState) {
        while (true) {
            delay(5_000L)
            snackbarHostState.currentSnackbarData?.dismiss()
            delay(1_000L)
        }
    }

    HisaabScaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    editing = null
                    showForm = true
                },
                text = {
                    Text(
                        stringResource(
                            if (state.tab == PartyType.CUSTOMER) R.string.add_customer
                            else R.string.add_supplier,
                        ),
                    )
                },
                icon = {},
            )
        },
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            Text(
                text = stringResource(R.string.parties_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            )

            ScrollableTabRow(
                selectedTabIndex = if (state.tab == PartyType.CUSTOMER) 0 else 1,
                edgePadding = 16.dp,
            ) {
                Tab(
                    selected = state.tab == PartyType.CUSTOMER,
                    onClick = { viewModel.setTab(PartyType.CUSTOMER) },
                    text = { Text(stringResource(R.string.tab_customers)) },
                )
                Tab(
                    selected = state.tab == PartyType.SUPPLIER,
                    onClick = { viewModel.setTab(PartyType.SUPPLIER) },
                    text = { Text(stringResource(R.string.tab_suppliers)) },
                )
            }

            OutlinedTextField(
                value = searchText,
                onValueChange = {
                    searchText = it
                    viewModel.setQuery(it)
                },
                label = { Text(stringResource(R.string.search_parties)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            )

            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SortChip(R.string.sort_most_due, PartySortOption.MOST_DUE, state.sort, viewModel)
                SortChip(R.string.sort_latest, PartySortOption.LATEST, state.sort, viewModel)
                SortChip(R.string.sort_name, PartySortOption.NAME, state.sort, viewModel)
            }

            if (state.loading) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    repeat(6) { SkeletonRow() }
                }
            } else if (state.items.isEmpty()) {
                EmptyState(
                    title = stringResource(
                        if (searchText.isNotBlank()) R.string.empty_search_title else R.string.empty_customers_title,
                    ),
                    body = stringResource(
                        if (searchText.isNotBlank()) R.string.empty_search_body else R.string.empty_customers_body,
                    ),
                )
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(state.items, key = { it.partyId }) { party ->
                        PartyRow(
                            party = party,
                            onClick = {
                                scope.launch {
                                    viewModel.getParty(party.partyId)?.let {
                                        editing = it
                                        showForm = true
                                    }
                                }
                            },
                            onDelete = { viewModel.deleteParty(party.partyId) },
                        )
                    }
                }
            }
        }
    }

    if (showForm) {
        PartyFormSheet(
            party = editing,
            type = state.tab,
            hasDuplicate = { phone, id -> viewModel.hasDuplicatePhone(phone, id) },
            onDismiss = { showForm = false },
            onSave = { name, phone, note ->
                viewModel.saveParty(editing?.id, name, phone, note, state.tab)
            },
        )
    }
}

@Composable
private fun SortChip(
    labelRes: Int,
    option: PartySortOption,
    current: PartySortOption,
    viewModel: PartiesViewModel,
) {
    FilterChip(
        selected = current == option,
        onClick = { viewModel.setSort(option) },
        label = { Text(stringResource(labelRes)) },
    )
}

@Composable
private fun PartyRow(
    party: PartySummary,
    onClick: () -> Unit,
    onDelete: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        PartyAvatar(name = party.name, size = 44.dp)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = party.name,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = party.phone ?: "",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        BalanceChip(paise = party.netPaise)
        Text(
            text = "✕",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier
                .clickable(onClick = onDelete)
                .padding(8.dp),
        )
    }
    HorizontalDivider(
        modifier = Modifier.padding(start = 72.dp),
        color = MaterialTheme.colorScheme.outlineVariant,
    )
}

@Composable
private fun SkeletonRow() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        PartyAvatar(name = "?", size = 44.dp)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(
                modifier = Modifier
                    .padding(top = 4.dp)
                    .fillMaxWidth(0.5f)
                    .heightIn(min = 12.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
            )
        }
    }
}
