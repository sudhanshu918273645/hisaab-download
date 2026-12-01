package com.hisaab.app.feature.home

import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hisaab.app.R
import com.hisaab.app.core.ui.component.EmptyState
import com.hisaab.app.core.ui.component.HisaabScaffold
import com.hisaab.app.core.ui.component.currentLocale
import com.hisaab.app.core.ui.preview.HisaabPreviewSurface
import com.hisaab.app.core.ui.preview.PreviewHisaab
import com.hisaab.app.core.ui.theme.LocalHisaabSpacing
import com.hisaab.app.core.util.MoneyFormat
import com.hisaab.app.domain.model.EntryType
import com.hisaab.app.domain.model.PartySummary
import com.hisaab.app.domain.model.PartyType
import com.hisaab.app.domain.model.Totals
import com.hisaab.app.domain.voice.VoiceDraft
import com.hisaab.app.domain.voice.VoiceEntryParser
import com.hisaab.app.feature.navigation.AppTab
import com.hisaab.app.feature.parties.PartySortOption

/**
 * Dashboard — the Stitch home screen rebuilt with Hisaab tokens and real Room data.
 *
 * One compact top bar, one money card, one section of real customers and one thumb-zone
 * primary action (the + button). The mic FAB is stacked above it. Search lives in the top bar
 * and expands on tap; the body keeps only the balance, the list and one section header.
 *
 * @param onOpenParty opens the party ledger for this id.
 * @param onAddCustomer opens the new-customer form.
 * @param onTab switches the bottom tab.
 */
@Composable
fun DashboardScreen(
    onOpenParty: (String) -> Unit,
    onAddCustomer: () -> Unit,
    onTab: (AppTab) -> Unit,
    currentTab: AppTab = AppTab.HOME,
    modifier: Modifier = Modifier,
) {
    val viewModel = rememberDashboardViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val spacing = LocalHisaabSpacing.current

    var query by rememberSaveable { mutableStateOf("") }
    var searchOpen by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(query) { viewModel.setQuery(query) }

    // The mic uses the phone's own speech recognizer: no RECORD_AUDIO permission, no
    // transcription sent anywhere by Hisaab. The draft is always reviewed before saving.
    val voicePrompt = stringResource(R.string.voice_prompt)
    val voiceLocale = if (currentLocale().language == "hi") "hi-IN" else "en-IN"
    var voiceDraft by remember { mutableStateOf<VoiceDraft?>(null) }
    var voiceAmount by remember { mutableStateOf("") }
    var voiceType by remember { mutableStateOf(EntryType.GOT) }
    // A name, not an id: the party may not exist yet, and the ViewModel creates it on save.
    var voiceName by remember { mutableStateOf("") }
    var voiceNotice by remember { mutableStateOf<Int?>(null) }
    val speechLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        val heard = result.data
            ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            ?.firstOrNull()
            .orEmpty()
        val draft = VoiceEntryParser.parse(heard)
        if (draft == null) {
            voiceNotice = R.string.voice_not_understood
        } else {
            voiceDraft = draft
            // Keep paise: ₹500.50 must not collapse to ₹500 on the confirm screen.
            voiceAmount = MoneyFormat.format(draft.amountPaise, withSymbol = false)
            voiceType = draft.type
            voiceName = draft.partyName.orEmpty()
        }
    }

    fun startVoice() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_PROMPT, voicePrompt)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, voiceLocale)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }
        val launched = runCatching { speechLauncher.launch(intent) }.isSuccess
        if (!launched) voiceNotice = R.string.voice_no_app
    }

    val dismissSearch = {
        query = ""
        searchOpen = false
    }
    BackHandler(enabled = searchOpen, onBack = dismissSearch)

    DashboardContent(
        state = state,
        query = query,
        searchOpen = searchOpen,
        onQueryChange = { query = it },
        onSearchOpen = { searchOpen = true },
        onSearchDismiss = dismissSearch,
        onSort = viewModel::setSort,
        onOpenParty = onOpenParty,
        onAddCustomer = onAddCustomer,
        onVoice = { startVoice() },
        onTab = onTab,
        modifier = modifier,
    )

    voiceNotice?.let { res ->
        AlertDialog(
            onDismissRequest = { voiceNotice = null },
            title = { Text(stringResource(R.string.voice_title)) },
            text = { Text(stringResource(res)) },
            confirmButton = {
                TextButton(onClick = { voiceNotice = null }) {
                    Text(stringResource(R.string.action_done))
                }
            },
        )
    }

    voiceDraft?.let { draft ->
        val amount = MoneyFormat.parseRupeesToPaise(voiceAmount) ?: 0L
        // Reuses an existing khata when the heard name matches one, otherwise offers a new one.
        val matchedParty = remember(voiceName, state.customers) {
            VoiceEntryParser.matchParty(voiceName, state.customers.map { it.name })
        }
        val canSave = amount > 0L && voiceName.isNotBlank()
        AlertDialog(
            onDismissRequest = { voiceDraft = null },
            title = { Text(stringResource(R.string.voice_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.s)) {
                    Text(stringResource(R.string.voice_heard, draft.transcript))
                    OutlinedTextField(
                        value = voiceAmount,
                        onValueChange = { voiceAmount = voiceAmountInput(it) },
                        label = { Text(stringResource(R.string.voice_amount_label)) },
                        singleLine = true,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(spacing.s)) {
                        FilterChip(
                            selected = voiceType == EntryType.GOT,
                            onClick = { voiceType = EntryType.GOT },
                            label = { Text(stringResource(R.string.voice_got)) },
                        )
                        FilterChip(
                            selected = voiceType == EntryType.GAVE,
                            onClick = { voiceType = EntryType.GAVE },
                            label = { Text(stringResource(R.string.voice_gave)) },
                        )
                    }
                    OutlinedTextField(
                        value = voiceName,
                        onValueChange = { voiceName = it },
                        label = { Text(stringResource(R.string.voice_party_name_label)) },
                        singleLine = true,
                    )
                    if (matchedParty != null) {
                        Text(
                            text = stringResource(R.string.voice_matched_party, matchedParty),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    } else if (voiceName.isNotBlank()) {
                        Text(
                            text = stringResource(R.string.voice_new_party_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(stringResource(R.string.voice_pick_party))
                    LazyColumn(modifier = Modifier.heightIn(max = 140.dp)) {
                        items(state.customers, key = { it.partyId }) { customer ->
                            TextButton(
                                onClick = { voiceName = customer.name },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = customer.name,
                                    color = if (customer.name == matchedParty) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = canSave,
                    onClick = {
                        viewModel.saveVoiceEntry(voiceName, amount, voiceType)
                        voiceDraft = null
                    },
                ) { Text(stringResource(R.string.action_save)) }
            },
            dismissButton = {
                TextButton(onClick = { voiceDraft = null }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }
}

/** Stateless body: previews pass temporary state; production flows real Room rows in. */
@Composable
private fun DashboardContent(
    state: DashboardUiState,
    query: String,
    searchOpen: Boolean,
    onQueryChange: (String) -> Unit,
    onSearchOpen: () -> Unit,
    onSearchDismiss: () -> Unit,
    onSort: (PartySortOption) -> Unit,
    onOpenParty: (String) -> Unit,
    onAddCustomer: () -> Unit,
    onVoice: () -> Unit,
    onTab: (AppTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalHisaabSpacing.current
    val horizontal = if (LocalConfiguration.current.screenWidthDp < 360) spacing.l else spacing.screenH
    val direction = LocalLayoutDirection.current

    val searchPlaceholder = rememberDashboardString(
        "dashboard_search_placeholder",
        R.string.search_parties,
    )
    val sectionTitle = "${stringResource(R.string.tab_customers)} ${stringResource(R.string.app_name)}"
    val activeCount = rememberDashboardString(
        "dashboard_active_count",
        R.string.party_results_count,
        state.customers.size,
    )
    val seeAll = rememberDashboardString("dashboard_see_all", R.string.action_continue)
    val searchCd = rememberDashboardString("cd_search", R.string.search_parties)

    HisaabScaffold(
        modifier = modifier,
        // WhatsApp-style thumb zone: both controls hug the right edge (Scaffold's bottom-end
        // FAB slot, ~16dp margin), mic directly above the +, clear of the bottom nav.
        floatingActionButton = {
            if (!searchOpen) {
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(spacing.s),
                ) {
                    DashboardVoiceButton(onClick = onVoice)
                    DashboardAddCustomerButton(onClick = onAddCustomer)
                }
            }
        },
    ) { innerPadding ->
        // The outer AppNavigation Scaffold already consumed the status-bar inset; only
        // horizontal and bottom insets are applied here (no doubled top gap).
        val contentPadding = PaddingValues(
            start = innerPadding.calculateStartPadding(direction),
            end = innerPadding.calculateEndPadding(direction),
            bottom = innerPadding.calculateBottomPadding(),
        )
        Box(Modifier.fillMaxSize().padding(contentPadding)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 560.dp)
                    .align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Header + search live outside the LazyColumn. Focusing a field inside a list
                // item can ask BringIntoViewRequester to run before the list parent is placed.
                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = horizontal)) {
                    CompactTopBar(
                        shopName = state.shopName,
                        ownerName = state.ownerFirstName,
                        onSearch = onSearchOpen,
                        searchDescription = searchCd,
                        searchTestTag = "dashboard_header_search",
                    )
                    ExpandingSearch(
                        expanded = searchOpen,
                        query = query,
                        onQueryChange = onQueryChange,
                        onDismiss = onSearchDismiss,
                        placeholder = searchPlaceholder,
                    )
                }
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentPadding = PaddingValues(
                        start = horizontal,
                        end = horizontal,
                        bottom = spacing.x5 + spacing.s,
                    ),
                    verticalArrangement = Arrangement.spacedBy(spacing.s),
                ) {
                // Search mode is results-only, like YouTube: no hero, no sort, no section header.
                if (!searchOpen) {
                    item(key = "dashboard_hero") {
                        DashboardHeroCard(
                            receivablePaise = state.totals.lenaPaise,
                            payablePaise = state.totals.denaPaise,
                            modifier = Modifier.testTag("dashboard_hero"),
                        )
                    }
                    item(key = "dashboard_sort") {
                        DashboardSortRow(sort = state.sort, onSort = onSort)
                    }
                    item(key = "dashboard_section") {
                        DashboardSectionHeader(
                            title = sectionTitle,
                            countLabel = activeCount,
                            action = seeAll,
                            onAction = { onTab(AppTab.PARTIES) },
                        )
                    }
                }
                if (state.customers.isEmpty()) {
                    if (!searchOpen || query.isNotBlank()) {
                        item(key = "dashboard_empty") {
                            EmptyState(
                                title = stringResource(
                                    if (query.isBlank()) R.string.empty_customers_title else R.string.empty_search_title,
                                ),
                                body = stringResource(
                                    if (query.isBlank()) R.string.empty_customers_body else R.string.empty_search_body,
                                ),
                                illustration = {},
                                modifier = Modifier.padding(bottom = spacing.x6),
                            )
                        }
                    }
                } else {
                    items(items = state.customers, key = { it.partyId }) { party ->
                        DashboardCustomerCard(
                            party = party,
                            onClick = { onOpenParty(party.partyId) },
                        )
                    }
                }
                }
            }
        }
    }
}

/** Digits with at most one decimal point and at most two paise digits. */
private fun voiceAmountInput(raw: String): String {
    val filtered = raw.filter { it.isDigit() || it == '.' }
    val dot = filtered.indexOf('.')
    if (dot < 0) return filtered
    val whole = filtered.take(dot).filter { it.isDigit() }
    val paise = filtered.drop(dot + 1).filter { it.isDigit() }.take(2)
    return "$whole.$paise"
}

private fun previewState(customers: List<PartySummary>) = DashboardUiState(
    ownerFirstName = "Ramesh",
    shopName = "Sharma Kirana Store",
    totals = Totals(lenaPaise = 12_500_000L, denaPaise = 450_000L),
    customers = customers,
)

private val previewCustomers = listOf(
    PartySummary("p1", "Sharma ji", null, PartyType.CUSTOMER, 180_000L, System.currentTimeMillis()),
    PartySummary("p2", "Verma ji", null, PartyType.CUSTOMER, -20_000L, System.currentTimeMillis()),
)

@Composable
private fun previewDashboardContent(customers: List<PartySummary>) = DashboardContent(
    state = previewState(customers),
    query = "",
    searchOpen = false,
    onQueryChange = {},
    onSearchOpen = {},
    onSearchDismiss = {},
    onSort = {},
    onOpenParty = {},
    onAddCustomer = {},
    onVoice = {},
    onTab = {},
)

@PreviewHisaab
@Composable
private fun DashboardPreview() = HisaabPreviewSurface {
    previewDashboardContent(previewCustomers)
}

@PreviewHisaab
@Composable
private fun DashboardEmptyPreview() = HisaabPreviewSurface {
    previewDashboardContent(emptyList())
}
