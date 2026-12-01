@file:OptIn(
    androidx.compose.foundation.ExperimentalFoundationApi::class,
    androidx.compose.material3.ExperimentalMaterial3Api::class,
)

package com.hisaab.app.feature.ledger

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.List
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SouthWest
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hisaab.app.R
import com.hisaab.app.core.media.BillPhotos
import com.hisaab.app.core.ui.component.EmptyState
import com.hisaab.app.core.ui.component.FitAmountText
import com.hisaab.app.core.ui.component.HisaabScaffold
import com.hisaab.app.core.ui.component.PartyAvatar
import com.hisaab.app.core.ui.component.currentLocale
import com.hisaab.app.core.ui.component.dateChipLabel
import com.hisaab.app.core.ui.preview.HisaabPreviewSurface
import com.hisaab.app.core.ui.preview.PreviewHisaab
import com.hisaab.app.core.ui.theme.ButtonShape
import com.hisaab.app.core.ui.theme.CardShape
import com.hisaab.app.core.ui.theme.ChipShape
import com.hisaab.app.core.ui.theme.FullShape
import com.hisaab.app.core.ui.theme.HeroShape
import com.hisaab.app.core.ui.theme.Hisaab
import com.hisaab.app.core.ui.theme.HisaabMotion
import com.hisaab.app.core.ui.theme.LocalHisaabSpacing
import com.hisaab.app.core.ui.theme.LocalHisaabText
import com.hisaab.app.core.ui.theme.pressScale
import com.hisaab.app.core.util.MoneyFormat
import com.hisaab.app.domain.model.EntryType
import com.hisaab.app.domain.model.LedgerEntry
import com.hisaab.app.domain.model.LedgerLine
import com.hisaab.app.domain.model.Party
import com.hisaab.app.domain.model.PartyType
import com.hisaab.app.domain.model.ReminderStatus
import com.hisaab.app.feature.home.ExpandingSearch
import com.hisaab.app.feature.reminders.ReminderChannel
import com.hisaab.app.feature.reminders.ReminderRowUi
import com.hisaab.app.feature.reminders.ReminderSheet
import java.time.LocalDate
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * One person's ledger in the owner's Stitch visual language: identity card, emerald balance
 * hero, quiet filter row and a single entry-history card. No cloud or rating claims, no ruled
 * paper. The ViewModel is scoped to the navigation entry so a trip to the numpad keeps state.
 */
@Composable
fun PartyLedgerScreen(
    partyId: String,
    onBack: () -> Unit,
    onAddEntry: (EntryType) -> Unit,
    onEditEntry: (LedgerEntry) -> Unit,
    onEditParty: (Party) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val viewModel: LedgerViewModel = hiltViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(partyId) { viewModel.setPartyId(partyId) }

    val snackbarHostState = remember { SnackbarHostState() }
    val deletedMessage = stringResource(R.string.entry_deleted)
    val undoLabel = stringResource(R.string.action_undo)
    val reminderOpened = stringResource(R.string.reminder_handoff_opened)
    val reminderFailed = stringResource(R.string.reminder_handoff_failed)
    val context = LocalContext.current
    var selected by remember { mutableStateOf<LedgerLine?>(null) }
    var reminderRow by remember { mutableStateOf<ReminderRowUi?>(null) }
    val scope = rememberCoroutineScope()

    fun openReminderSheet() {
        val party = state.party ?: return
        val saved = state.reminder
        reminderRow = ReminderRowUi(
            reminderId = saved?.id.orEmpty(),
            partyId = party.id,
            name = party.name,
            phone = party.phone,
            netPaise = state.netPaise,
            dueDate = saved?.dueDate ?: LocalDate.now().toEpochDay(),
            done = saved?.status == ReminderStatus.DONE,
            hasDueDate = saved != null,
        )
    }

    var undoDismissJob: Job? = null
    LaunchedEffect(Unit) {
        viewModel.deletedEvents.collect { id ->
            undoDismissJob?.cancel()
            undoDismissJob = launch {
                delay(5_000L)
                snackbarHostState.currentSnackbarData?.dismiss()
            }
            val result = snackbarHostState.showSnackbar(
                message = deletedMessage,
                actionLabel = undoLabel,
                duration = SnackbarDuration.Indefinite,
            )
            if (result == SnackbarResult.ActionPerformed) viewModel.restoreEntry(id)
        }
    }

    LaunchedEffect(state.pendingWriteInIds.hashCode()) {
        val ids = state.pendingWriteInIds
        if (ids.isNotEmpty()) {
            delay((HisaabMotion.fadeMs + 100L).toLong())
            viewModel.markWriteInPlayed(ids)
        }
    }

    LedgerContent(
        state = state,
        onBack = onBack,
        onAddEntry = onAddEntry,
        onBubbleClick = { selected = it },
        onMessage = { openReminderSheet() },
        onRemind = { openReminderSheet() },
        onEditParty = onEditParty,
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
    )

    selected?.let { line ->
        EntryDetailSheet(
            line = line,
            onDismiss = { selected = null },
            onEdit = {
                onEditEntry(line.entry)
                selected = null
            },
            onDelete = {
                viewModel.deleteEntry(line.entry.id)
                selected = null
            },
            billFile = BillPhotos.existing(context, line.entry.photoFile),
            onRemoveBill = {
                viewModel.removeBill(line.entry.id)
                BillPhotos.delete(context, line.entry.photoFile)
                selected = null
            },
        )
    }

    reminderRow?.let { row ->
        ReminderSheet(
            row = row,
            initialLanguage = if (currentLocale().language == "hi") "hi" else "en",
            messageFor = { r, lang -> viewModel.reminderMessage(r.name, r.netPaise, lang) },
            onDismiss = { reminderRow = null },
            onSend = { channel, message ->
                scope.launch {
                    val ok = viewModel.sendReminder(row, channel, message)
                    snackbarHostState.showSnackbar(if (ok) reminderOpened else reminderFailed)
                }
            },
            onMarkDone = { r ->
                viewModel.markReminderDone(r)
                reminderRow = null
            },
            onSetDueDate = { r, day ->
                viewModel.setReminderDueDate(r, day)
                reminderRow = null
            },
            onRemoveDueDate = { id ->
                viewModel.removeReminderDueDate(id)
                reminderRow = null
            },
        )
    }
}

/** Stateless body — also what the previews render, without Hilt. */
@Composable
internal fun LedgerContent(
    state: LedgerUiState,
    onBack: () -> Unit,
    onAddEntry: (EntryType) -> Unit,
    onBubbleClick: (LedgerLine) -> Unit,
    onMessage: () -> Unit,
    onRemind: () -> Unit,
    onEditParty: (Party) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHost: @Composable () -> Unit = {},
) {
    val spacing = LocalHisaabSpacing.current
    val scheme = MaterialTheme.colorScheme
    val context = LocalContext.current
    val locale = currentLocale()

    var filterDay by remember { mutableStateOf<Long?>(null) }
    var searchOpen by rememberSaveable { mutableStateOf(false) }
    var searchText by rememberSaveable { mutableStateOf("") }

    // One filter pass per change: a day chip and a free-text search over note and amount.
    val visible = remember(state.lines, filterDay, searchText) {
        val needle = searchText.trim()
        state.lines.filter { line ->
            val inDay = filterDay == null || line.entry.entryDate == filterDay
            val inText = needle.isEmpty() ||
                line.entry.note?.contains(needle, ignoreCase = true) == true ||
                MoneyFormat.format(line.entry.amountPaise, withSymbol = false).contains(needle)
            inDay && inText
        }
    }
    // Stitch reads newest day first; within a day the latest entry leads.
    // Grouped once per emission, not on every recomposition of the ledger.
    val groups = remember(visible) {
        visible
            .groupBy { it.entry.entryDate }
            .toSortedMap(compareByDescending<Long> { it })
    }

    val searchLabel = stringResource(R.string.cd_search)
    val searchPlaceholder = stringResource(R.string.ledger_search_placeholder)
    val statementLabel = stringResource(R.string.ledger_statement)
    val netLabel = stringResource(R.string.ledger_statement_net, MoneyFormat.signed(state.netPaise))
    val noMatchTitle = stringResource(R.string.ledger_no_match_title)
    val noMatchBody = stringResource(R.string.ledger_no_match_body)
    val partyName = state.party?.name.orEmpty()

    HisaabScaffold(
        modifier = modifier.fillMaxSize(),
        topBar = { LedgerTopBar(name = partyName, onBack = onBack) },
        bottomBar = { LedgerActionBar(onAddEntry = onAddEntry) },
        snackbarHost = snackbarHost,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(scheme.background),
        ) {
            // Outside the list: a focusable field inside a LazyColumn can crash on first frame.
            ExpandingSearch(
                expanded = searchOpen,
                query = searchText,
                onQueryChange = { searchText = it },
                onDismiss = {
                    searchText = ""
                    searchOpen = false
                },
                placeholder = searchPlaceholder,
                modifier = Modifier.padding(horizontal = spacing.screenH, vertical = spacing.xs),
            )
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = spacing.xs, bottom = spacing.s),
            ) {
                item(key = "party_header") {
                    state.party?.let {
                        PartyHeaderCard(
                            party = it,
                            onMessage = onMessage,
                            onEdit = { onEditParty(it) },
                        )
                    }
                }
                item(key = "balance_hero") {
                    LedgerHero(
                        netPaise = state.netPaise,
                        entryCount = state.lines.size,
                        onRemind = onRemind,
                        onSettle = { onAddEntry(EntryType.GOT) },
                    )
                }
                item(key = "filter_row") {
                    LedgerFilterRow(
                        filterDay = filterDay,
                        onDayChange = { filterDay = it },
                        onSearch = { searchOpen = true },
                        onStatement = {
                            val body = buildString {
                                appendLine(partyName)
                                visible.forEach { line ->
                                    append(dateChipLabel(line.entry.entryDate * 86_400_000L, locale))
                                    append("  ")
                                    append(MoneyFormat.signed(line.runningBalancePaise))
                                    line.entry.note?.takeIf { it.isNotBlank() }?.let { note ->
                                        append("  ").append(note)
                                    }
                                    appendLine()
                                }
                                appendLine()
                                append(netLabel)
                            }
                            val send = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, statementLabel)
                                putExtra(Intent.EXTRA_TEXT, body)
                            }
                            runCatching {
                                context.startActivity(Intent.createChooser(send, statementLabel))
                            }
                        },
                    )
                }
                if (state.lines.isEmpty()) {
                    item(key = "history_empty") { EmptyHistoryCard() }
                } else {
                    item(key = "history_header") { EntryHistoryHeader(entryCount = visible.size) }
                    if (visible.isEmpty()) {
                        item(key = "history_no_match") {
                            EmptyState(
                                title = noMatchTitle,
                                body = noMatchBody,
                                illustration = {},
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = spacing.l, vertical = spacing.l),
                            )
                        }
                    }
                    groups.forEach { (day, lines) ->
                        item(key = "day_$day") { DatePill(day = day) }
                        // Room returns the group in ascending (date, createdAt, id) order, so a
                        // reversed view puts the newest entry first without re-sorting.
                        items(lines.asReversed(), key = { it.entry.id }) { line ->
                            LedgerEntryCard(
                                line = line,
                                onClick = { onBubbleClick(line) },
                                modifier = Modifier.padding(
                                    horizontal = spacing.screenH,
                                    vertical = spacing.xs,
                                ),
                                playFade = line.entry.id in state.pendingWriteInIds,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LedgerTopBar(
    name: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val title = name.ifBlank { stringResource(R.string.ledger_title) }
    TopAppBar(
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.action_back),
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = scheme.surface,
            titleContentColor = scheme.onSurface,
            navigationIconContentColor = scheme.onSurface,
        ),
        modifier = modifier.heightIn(min = 56.dp),
    )
}

/** Identity card: initials, name, phone, one real type badge and three circular actions. */
@Composable
private fun PartyHeaderCard(
    party: Party,
    onMessage: () -> Unit,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalHisaabSpacing.current
    val scheme = MaterialTheme.colorScheme
    val colors = Hisaab.colors
    val context = LocalContext.current
    val phone = party.phone.orEmpty()
    val typeLabel = stringResource(
        if (party.type == PartyType.SUPPLIER) R.string.tab_suppliers else R.string.tab_customers,
    )
    val callLabel = stringResource(R.string.cd_call)
    val whatsappLabel = stringResource(R.string.cd_whatsapp)
    val noPhoneReason = stringResource(R.string.reminder_no_phone)

    Surface(
        onClick = onEdit,
        shape = CardShape,
        color = scheme.surface,
        contentColor = scheme.onSurface,
        border = BorderStroke(1.dp, scheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = spacing.screenH)
            .padding(bottom = spacing.s),
    ) {
        Row(
            modifier = Modifier.padding(spacing.l),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.m),
        ) {
            PartyAvatar(name = party.name, size = 52.dp)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(spacing.xs),
            ) {
                Text(
                    text = party.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = scheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (phone.isNotBlank()) {
                    Text(
                        text = phone,
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
                HeaderTag(
                    text = typeLabel,
                    accent = party.type == PartyType.CUSTOMER,
                    modifier = Modifier.padding(top = spacing.xs),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(spacing.s)) {
                HeaderIconButton(
                    icon = Icons.Rounded.Call,
                    label = callLabel,
                    enabled = phone.isNotBlank(),
                    disabledReason = noPhoneReason,
                    onClick = {
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone")))
                        }
                    },
                )
                HeaderIconButton(
                    icon = Icons.AutoMirrored.Rounded.Chat,
                    label = whatsappLabel,
                    enabled = true,
                    disabledReason = noPhoneReason,
                    tint = colors.onLenaSoft,
                    onClick = onMessage,
                )
            }
        }
    }
}

@Composable
private fun HeaderTag(
    text: String,
    modifier: Modifier = Modifier,
    accent: Boolean = false,
) {
    val spacing = LocalHisaabSpacing.current
    val colors = Hisaab.colors
    val scheme = MaterialTheme.colorScheme
    Surface(
        shape = ChipShape,
        color = if (accent) colors.lenaSoft else colors.surfaceSunken,
        contentColor = if (accent) colors.onLenaSoft else scheme.onSurfaceVariant,
        modifier = modifier,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = spacing.s, vertical = spacing.xs),
        )
    }
}

@Composable
private fun HeaderIconButton(
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color? = null,
    disabledReason: String? = null,
) {
    val scheme = MaterialTheme.colorScheme
    val colors = Hisaab.colors
    val interaction = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val haptic = LocalHapticFeedback.current
    val description = if (enabled) label
    else disabledReason ?: stringResource(R.string.cd_coming_later, label)
    Surface(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
        enabled = enabled,
        shape = FullShape,
        color = if (tint != null && enabled) colors.lenaSoft else scheme.surface,
        contentColor = tint ?: scheme.onSurfaceVariant,
        border = BorderStroke(1.dp, if (tint != null && enabled) colors.lena else scheme.outlineVariant),
        interactionSource = interaction,
        modifier = modifier
            .size(48.dp)
            .pressScale(interaction)
            .semantics(mergeDescendants = true) {
                role = Role.Button
                contentDescription = description
            },
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(18.dp))
        }
    }
}

/** Deep emerald hero: status, real count, real balance, honest offline line, two placeholders. */
@Composable
private fun LedgerHero(
    netPaise: Long,
    entryCount: Int,
    onRemind: () -> Unit,
    onSettle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalHisaabSpacing.current
    val colors = Hisaab.colors
    val locale = currentLocale()
    val offlineNote = stringResource(R.string.offline_note)
    val whatsappLabel = stringResource(R.string.ledger_remind_short)
    val settleLabel = stringResource(R.string.ledger_settle)
    val status = when {
        netPaise > 0L -> stringResource(R.string.balance_receive)
        netPaise < 0L -> stringResource(R.string.balance_pay)
        else -> stringResource(R.string.balance_settled)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = spacing.screenH, vertical = spacing.s),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(HeroShape)
                .background(Brush.linearGradient(listOf(colors.heroStart, colors.heroEnd))),
        ) {
            // Cheap, static geometry — no blur, no repeated animation.
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 40.dp, y = (-48).dp)
                    .size(160.dp)
                    .clip(FullShape)
                    .background(colors.onHero.copy(alpha = 0.05f)),
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .offset(x = (-48).dp, y = 40.dp)
                    .size(128.dp)
                    .clip(FullShape)
                    .background(colors.onHeroMuted.copy(alpha = 0.06f)),
            )
            Column(
                modifier = Modifier.padding(spacing.l),
                verticalArrangement = Arrangement.spacedBy(spacing.s),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Surface(
                        shape = ChipShape,
                        color = colors.onHeroMuted.copy(alpha = 0.16f),
                        contentColor = colors.onHeroMuted,
                    ) {
                        Text(
                            text = status,
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = spacing.s, vertical = spacing.xs),
                        )
                    }
                    Surface(
                        shape = ChipShape,
                        color = colors.onHero.copy(alpha = 0.12f),
                        contentColor = colors.onHero,
                    ) {
                        Text(
                            text = entryCountText(entryCount),
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = spacing.s, vertical = spacing.xs),
                        )
                    }
                }

                FitAmountText(
                    text = MoneyFormat.rupees(abs(netPaise)),
                    style = LocalHisaabText.current.displayAmount,
                    color = colors.onHero,
                    contentDescription = MoneyFormat.spoken(abs(netPaise), locale),
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CloudOff,
                        contentDescription = null,
                        tint = colors.onHeroMuted,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = offlineNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onHeroMuted,
                        maxLines = 2,
                    )
                }

                HorizontalDivider(
                    color = colors.onHero.copy(alpha = 0.2f),
                    modifier = Modifier.padding(vertical = spacing.xs),
                )

                Row(horizontalArrangement = Arrangement.spacedBy(spacing.m)) {
                    HeroActionButton(
                        icon = Icons.AutoMirrored.Rounded.Chat,
                        label = whatsappLabel,
                        light = true,
                        enabled = true,
                        onClick = onRemind,
                        modifier = Modifier.weight(1f),
                    )
                    HeroActionButton(
                        icon = Icons.Rounded.CheckCircle,
                        label = settleLabel,
                        light = false,
                        enabled = netPaise > 0L,
                        onClick = onSettle,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

/** Hero CTA. Remind is live; Settle stays an honest coming-later placeholder. */
@Composable
private fun HeroActionButton(
    icon: ImageVector,
    label: String,
    light: Boolean,
    enabled: Boolean = false,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val spacing = LocalHisaabSpacing.current
    val colors = Hisaab.colors
    val description = if (enabled) label else stringResource(R.string.cd_coming_later, label)
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = ButtonShape,
        color = if (light) colors.onHero else colors.onHero.copy(alpha = 0.12f),
        contentColor = if (light) colors.heroStart else colors.onHero,
        border = if (light) null else BorderStroke(1.dp, colors.onHero.copy(alpha = 0.28f)),
        modifier = modifier
            .heightIn(min = 48.dp)
            .semantics(mergeDescendants = true) {
                role = Role.Button
                contentDescription = description
            },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = spacing.s),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(spacing.xs))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** Real day filter, real note/amount search and a shareable statement — no placeholders. */
@Composable
private fun LedgerFilterRow(
    filterDay: Long?,
    onDayChange: (Long?) -> Unit,
    onSearch: () -> Unit,
    onStatement: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalHisaabSpacing.current
    val searchLabel = stringResource(R.string.cd_search)
    val statementLabel = stringResource(R.string.ledger_statement)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = spacing.screenH, vertical = spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(spacing.s)) {
            LedgerDateChip(selectedDay = filterDay, onSelect = onDayChange)
            HeaderIconButton(
                icon = Icons.Rounded.Search,
                label = searchLabel,
                enabled = true,
                onClick = onSearch,
            )
        }
        FilterActionChip(
            icon = Icons.Rounded.ReceiptLong,
            label = statementLabel,
            onClick = onStatement,
            accent = true,
        )
    }
}

/** "All Dates" until a day is picked, then that day; opens a sheet with quick days + picker. */
@Composable
private fun LedgerDateChip(
    selectedDay: Long?,
    onSelect: (Long?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalHisaabSpacing.current
    val scheme = MaterialTheme.colorScheme
    val colors = Hisaab.colors
    val locale = currentLocale()
    val allLabel = stringResource(R.string.ledger_filter_all_dates)
    val todayLabel = stringResource(R.string.numpad_date_today)
    val yesterdayLabel = stringResource(R.string.numpad_date_yesterday)
    val doneLabel = stringResource(R.string.action_done)
    var open by remember { mutableStateOf(false) }
    val today = LocalDate.now().toEpochDay()
    val label = selectedDay?.let { dateChipLabel(it * 86_400_000L, locale) } ?: allLabel

    FilterActionChip(
        icon = Icons.Rounded.CalendarToday,
        label = label,
        onClick = { open = true },
        accent = selectedDay != null,
        modifier = modifier,
    )

    if (open) {
        val notFuture = remember {
            object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                    utcTimeMillis <= today * 86_400_000L

                override fun isSelectableYear(year: Int): Boolean = year <= LocalDate.now().year
            }
        }
        val state = rememberDatePickerState(
            initialSelectedDateMillis = (selectedDay ?: today) * 86_400_000L,
            selectableDates = notFuture,
        )
        ModalBottomSheet(
            onDismissRequest = { open = false },
            containerColor = scheme.surface,
            contentColor = scheme.onSurface,
            scrimColor = scheme.scrim.copy(alpha = 0.4f),
            dragHandle = { BottomSheetDefaults.DragHandle(color = colors.outlineStrong) },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = spacing.l)
                    .padding(bottom = spacing.l),
                verticalArrangement = Arrangement.spacedBy(spacing.s),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(spacing.s),
                ) {
                    DateQuickChip(allLabel, selectedDay == null) {
                        onSelect(null)
                        open = false
                    }
                    DateQuickChip(todayLabel, selectedDay == today) {
                        onSelect(today)
                        open = false
                    }
                    DateQuickChip(yesterdayLabel, selectedDay == today - 1L) {
                        onSelect(today - 1L)
                        open = false
                    }
                }
                DatePicker(state = state)
                Button(
                    onClick = {
                        state.selectedDateMillis?.let { onSelect(it / 86_400_000L) }
                        open = false
                    },
                    shape = ButtonShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = scheme.primary,
                        contentColor = scheme.onPrimary,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                ) {
                    Text(doneLabel, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun DateQuickChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val colors = Hisaab.colors
    val spacing = LocalHisaabSpacing.current
    Surface(
        onClick = onClick,
        shape = ButtonShape,
        color = if (selected) colors.lenaSoft else colors.surfaceSunken,
        contentColor = if (selected) colors.onLenaSoft else scheme.onSurfaceVariant,
        border = BorderStroke(1.dp, if (selected) colors.lena else scheme.outlineVariant),
        modifier = Modifier
            .heightIn(min = 48.dp)
            .semantics(mergeDescendants = true) {
                role = Role.Button
                contentDescription = label
            },
    ) {
        Box(
            Modifier.padding(horizontal = spacing.m, vertical = spacing.s),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = label, style = MaterialTheme.typography.labelLarge, maxLines = 1)
        }
    }
}

@Composable
private fun FilterActionChip(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accent: Boolean = false,
) {
    val spacing = LocalHisaabSpacing.current
    val scheme = MaterialTheme.colorScheme
    val colors = Hisaab.colors
    val haptic = LocalHapticFeedback.current
    Surface(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
        shape = ButtonShape,
        color = if (accent) colors.lenaSoft else scheme.surface,
        contentColor = if (accent) colors.onLenaSoft else scheme.onSurfaceVariant,
        border = BorderStroke(1.dp, if (accent) colors.lena else scheme.outlineVariant),
        modifier = modifier
            .heightIn(min = 48.dp)
            .semantics(mergeDescendants = true) {
                role = Role.Button
                contentDescription = label
            },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = spacing.s),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.xs),
        ) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Text(text = label, style = MaterialTheme.typography.labelLarge, maxLines = 1)
        }
    }
}

@Composable
private fun entryCountText(count: Int): String = if (count == 1) {
    stringResource(R.string.ledger_entry_count_one)
} else {
    stringResource(R.string.ledger_entry_count, count)
}

@Composable
private fun HistoryHeaderRow(
    entryCount: Int,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalHisaabSpacing.current
    val scheme = MaterialTheme.colorScheme
    val colors = Hisaab.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = spacing.l, vertical = spacing.m),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.s),
        ) {
            Text(
                text = stringResource(R.string.ledger_history_title),
                style = MaterialTheme.typography.titleMedium,
                color = scheme.onSurface,
            )
            Surface(shape = ChipShape, color = colors.surfaceSunken) {
                Text(
                    text = entryCountText(entryCount),
                    style = MaterialTheme.typography.labelMedium,
                    color = scheme.onSurfaceVariant,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = spacing.s, vertical = spacing.xs),
                )
            }
        }
        Text(
            text = stringResource(R.string.ledger_auto_calculated),
            style = MaterialTheme.typography.bodySmall,
            color = scheme.onSurfaceVariant,
            maxLines = 1,
        )
    }
}

@Composable
private fun EntryHistoryHeader(
    entryCount: Int,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalHisaabSpacing.current
    val scheme = MaterialTheme.colorScheme
    Surface(
        shape = CardShape,
        color = scheme.surface,
        contentColor = scheme.onSurface,
        border = BorderStroke(1.dp, scheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = spacing.screenH, vertical = spacing.xs),
    ) {
        HistoryHeaderRow(entryCount = entryCount)
    }
}

/** One white card with a calm list glyph and honest guidance. */
@Composable
private fun EmptyHistoryCard(modifier: Modifier = Modifier) {
    val spacing = LocalHisaabSpacing.current
    val scheme = MaterialTheme.colorScheme
    val colors = Hisaab.colors

    Surface(
        shape = CardShape,
        color = scheme.surface,
        contentColor = scheme.onSurface,
        border = BorderStroke(1.dp, scheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = spacing.screenH, vertical = spacing.xs),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HistoryHeaderRow(entryCount = 0)
            HorizontalDivider(color = scheme.outlineVariant)
            EmptyState(
                title = stringResource(R.string.empty_entries_title),
                body = stringResource(R.string.empty_entries_body),
                illustration = {
                    Surface(
                        shape = CardShape,
                        color = colors.lenaSoft,
                        contentColor = colors.onLenaSoft,
                    ) {
                        Box(Modifier.size(72.dp), contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.List,
                                contentDescription = null,
                                modifier = Modifier.size(36.dp),
                            )
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = spacing.l, vertical = spacing.l),
            )
            Spacer(Modifier.height(spacing.s))
        }
    }
}

/** Fixed order in both locales: GAVE on the left, GOT on the right. */
@Composable
private fun LedgerActionBar(
    onAddEntry: (EntryType) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalHisaabSpacing.current
    val colors = Hisaab.colors
    val scheme = MaterialTheme.colorScheme
    val gaveTitle = stringResource(R.string.entry_gave)
    val gotTitle = stringResource(R.string.entry_got)
    val gaveSub = stringResource(R.string.ledger_gave_subtitle)
    val gotSub = stringResource(R.string.ledger_got_subtitle)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(scheme.surface),
    ) {
        HorizontalDivider(thickness = 1.dp, color = scheme.outlineVariant)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = spacing.screenH, vertical = spacing.s),
            horizontalArrangement = Arrangement.spacedBy(spacing.m),
        ) {
            LedgerActionButton(
                icon = Icons.Rounded.NorthEast,
                title = "${MoneyFormat.SYMBOL} $gaveTitle",
                subtitle = gaveSub,
                container = colors.dena,
                content = scheme.onError,
                onClick = { onAddEntry(EntryType.GAVE) },
                modifier = Modifier.weight(1f),
            )
            LedgerActionButton(
                icon = Icons.Rounded.SouthWest,
                title = "${MoneyFormat.SYMBOL} $gotTitle",
                subtitle = gotSub,
                container = colors.lena,
                content = scheme.onPrimary,
                onClick = { onAddEntry(EntryType.GOT) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun LedgerActionButton(
    icon: ImageVector,
    title: String,
    subtitle: String,
    container: Color,
    content: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalHisaabSpacing.current
    val interaction = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val haptic = LocalHapticFeedback.current
    Button(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            onClick()
        },
        modifier = modifier
            .heightIn(min = 56.dp)
            .pressScale(interaction)
            .semantics(mergeDescendants = true) {
                role = Role.Button
                contentDescription = "$title, $subtitle"
            },
        shape = ButtonShape,
        colors = ButtonDefaults.buttonColors(containerColor = container, contentColor = content),
        contentPadding = PaddingValues(horizontal = spacing.s, vertical = spacing.xs),
        interactionSource = interaction,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(spacing.xs),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(spacing.xs))
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@PreviewHisaab
@Composable
private fun LedgerContentPreview() = HisaabPreviewSurface {
    val now = System.currentTimeMillis()
    val day = now / 86_400_000L
    LedgerContent(
        state = LedgerUiState(
            party = Party(
                id = "p", name = "Vikram Malhotra", phone = "+91 98201 44921",
                type = PartyType.CUSTOMER, note = "Kirana", isDeleted = false,
                createdAt = now, updatedAt = now,
            ),
            netPaise = 8_450_00L,
            lines = listOf(
                LedgerLine(
                    LedgerEntry(
                        id = "a", partyId = "p", amountPaise = 2_000_00L,
                        type = EntryType.GOT, note = "UPI payment",
                        entryDate = day - 1L, photoFile = null, createdAt = now - 86_400_000L,
                    ),
                    runningBalancePaise = 2_000_00L,
                ),
                LedgerLine(
                    LedgerEntry(
                        id = "b", partyId = "p", amountPaise = 4_200_00L,
                        type = EntryType.GAVE, note = "50 kg Basmati rice",
                        entryDate = day, photoFile = "Basmati_B891.jpg", createdAt = now,
                    ),
                    runningBalancePaise = 8_450_00L,
                ),
            ),
        ),
        onBack = {},
        onAddEntry = {},
        onBubbleClick = {},
        onMessage = {},
        onRemind = {},
        onEditParty = {},
    )
}

@PreviewHisaab
@Composable
private fun LedgerEmptyPreview() = HisaabPreviewSurface {
    val now = System.currentTimeMillis()
    LedgerContent(
        state = LedgerUiState(
            party = Party(
                id = "p", name = "Anita Bansal", phone = "+91 91666 70322",
                type = PartyType.CUSTOMER, note = "", isDeleted = false,
                createdAt = now, updatedAt = now,
            ),
        ),
        onBack = {},
        onAddEntry = {},
        onBubbleClick = {},
        onMessage = {},
        onRemind = {},
        onEditParty = {},
    )
}
