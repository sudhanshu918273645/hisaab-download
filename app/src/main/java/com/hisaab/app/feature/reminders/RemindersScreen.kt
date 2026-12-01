package com.hisaab.app.feature.reminders

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hisaab.app.R
import com.hisaab.app.core.ui.component.EmptyState
import com.hisaab.app.core.ui.component.HisaabFilterChip
import com.hisaab.app.core.ui.component.HisaabScaffold
import com.hisaab.app.core.ui.component.PartyRowSkeleton
import com.hisaab.app.core.ui.preview.HisaabPreviewSurface
import com.hisaab.app.core.ui.preview.PreviewHisaab
import com.hisaab.app.core.ui.theme.LocalHisaabSpacing
import java.time.LocalDate
import kotlinx.coroutines.launch

/**
 * Reminders tab: everyone who still owes the shopkeeper, dated or not. The ALL pill is the
 * default; the other pills filter by saved due date. A card tap opens the editable sheet,
 * while its WhatsApp / SMS buttons hand the composed message straight to the user's own app.
 */
@Composable
fun RemindersScreen(modifier: Modifier = Modifier) {
    val viewModel: RemindersViewModel = hiltViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val language by viewModel.language.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    var sheetRow by remember { mutableStateOf<ReminderRowUi?>(null) }
    val openedMessage = stringResource(R.string.reminder_handoff_opened)
    val failedMessage = stringResource(R.string.reminder_handoff_failed)

    fun handOff(row: ReminderRowUi, channel: ReminderChannel) {
        scope.launch {
            val message = runCatching { viewModel.messageFor(row) }.getOrNull() ?: return@launch
            val ok = viewModel.send(row, channel, message)
            snackbar.showSnackbar(if (ok) openedMessage else failedMessage)
        }
    }

    RemindersContent(
        state = state,
        onSegment = viewModel::setSegment,
        onOpenSheet = { sheetRow = it },
        onSend = { row, channel -> handOff(row, channel) },
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbar) },
    )

    sheetRow?.let { row ->
        ReminderSheet(
            row = row,
            initialLanguage = language,
            messageFor = { r, lang -> viewModel.messageFor(r, lang) },
            onDismiss = { sheetRow = null },
            onSend = { channel, message ->
                scope.launch {
                    val ok = viewModel.send(row, channel, message)
                    snackbar.showSnackbar(if (ok) openedMessage else failedMessage)
                }
            },
            onMarkDone = { r ->
                viewModel.markDone(r)
                sheetRow = null
            },
            onSetDueDate = { r, day ->
                viewModel.setDueDate(r, day)
                sheetRow = null
            },
            onRemoveDueDate = { id ->
                viewModel.removeDueDate(id)
                sheetRow = null
            },
        )
    }
}

/** Stateless body: previews pass temporary state; production flows real Room rows in. */
@Composable
internal fun RemindersContent(
    state: RemindersUiState,
    onSegment: (ReminderSegment) -> Unit,
    onOpenSheet: (ReminderRowUi) -> Unit,
    onSend: (ReminderRowUi, ReminderChannel) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHost: @Composable () -> Unit = {},
) {
    val spacing = LocalHisaabSpacing.current
    val today = remember(state.loading) { LocalDate.now().toEpochDay() }

    HisaabScaffold(modifier = modifier, snackbarHost = snackbarHost) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            Text(
                text = stringResource(R.string.tab_reminders),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(
                    horizontal = spacing.screenH,
                    vertical = spacing.m,
                ),
            )

            when {
                state.loading -> Column(modifier = Modifier.fillMaxSize()) {
                    repeat(5) { PartyRowSkeleton() }
                }

                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = spacing.screenH,
                        top = spacing.xxs,
                        end = spacing.screenH,
                        bottom = spacing.xl,
                    ),
                    verticalArrangement = Arrangement.spacedBy(spacing.m),
                ) {
                    if (state.hasAnyToCollect) {
                        item(key = "summary") {
                            ReminderSummaryCard(
                                paise = state.collectPaise,
                                partyCount = state.collectPartyCount,
                            )
                        }
                    }
                    item(key = "segments") {
                        SegmentRow(state = state, onSegment = onSegment)
                    }
                    if (state.rows.isEmpty()) {
                        item(key = "empty") {
                            if (state.hasAnyToCollect) {
                                Text(
                                    text = stringResource(R.string.reminders_segment_empty),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = spacing.x4),
                                )
                            } else {
                                EmptyState(
                                    title = stringResource(R.string.empty_reminders_title),
                                    body = stringResource(R.string.empty_reminders_body),
                                    modifier = Modifier.padding(top = spacing.x4),
                                )
                            }
                        }
                    } else {
                        items(state.rows, key = { it.reminderId.ifBlank { it.partyId } }) { row ->
                            ReminderCard(
                                row = row,
                                today = today,
                                onOpenSheet = { onOpenSheet(row) },
                                onSend = { channel -> onSend(row, channel) },
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Scrollable pill row: counts are real, selection is local to this tab. */
@Composable
private fun SegmentRow(
    state: RemindersUiState,
    onSegment: (ReminderSegment) -> Unit,
) {
    val spacing = LocalHisaabSpacing.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(spacing.s),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SegmentChip(ReminderSegment.ALL, R.string.reminders_seg_all, state, onSegment)
        SegmentChip(ReminderSegment.OVERDUE, R.string.reminders_seg_overdue, state, onSegment)
        SegmentChip(ReminderSegment.TODAY, R.string.reminders_seg_today, state, onSegment)
        SegmentChip(ReminderSegment.UPCOMING, R.string.reminders_seg_upcoming, state, onSegment)
        SegmentChip(ReminderSegment.DONE, R.string.action_done, state, onSegment)
    }
}

@Composable
private fun SegmentChip(
    segment: ReminderSegment,
    labelRes: Int,
    state: RemindersUiState,
    onSegment: (ReminderSegment) -> Unit,
) {
    val count = state.counts[segment] ?: 0
    HisaabFilterChip(
        label = stringResource(R.string.reminders_seg_count, stringResource(labelRes), count),
        selected = state.segment == segment,
        onClick = { onSegment(segment) },
    )
}

@PreviewHisaab
@Composable
private fun RemindersContentPreview() = HisaabPreviewSurface {
    RemindersContent(state = previewState, onSegment = {}, onOpenSheet = {}, onSend = { _, _ -> })
}

@PreviewHisaab
@Composable
private fun RemindersEmptyPreview() = HisaabPreviewSurface {
    RemindersContent(
        state = RemindersUiState(
            loading = false,
            segment = ReminderSegment.ALL,
            counts = emptyMap(),
            rows = emptyList(),
            hasAnyToCollect = false,
        ),
        onSegment = {},
        onOpenSheet = {},
        onSend = { _, _ -> },
    )
}

private val previewToday: Long = LocalDate.now().toEpochDay()

private val previewState = RemindersUiState(
    loading = false,
    segment = ReminderSegment.ALL,
    counts = mapOf(
        ReminderSegment.ALL to 3,
        ReminderSegment.OVERDUE to 1,
        ReminderSegment.TODAY to 1,
        ReminderSegment.UPCOMING to 1,
        ReminderSegment.DONE to 0,
    ),
    rows = listOf(
        ReminderRowUi(
            reminderId = "r1",
            partyId = "p1",
            name = "Anita Bansal",
            phone = "+91 98204 51209",
            netPaise = 8_450_00L,
            dueDate = previewToday - 2L,
        ),
        ReminderRowUi(
            reminderId = "",
            partyId = "p2",
            name = "Vikram Enterprises",
            phone = "+91 97654 12908",
            netPaise = 1_400_00L,
            dueDate = previewToday,
            hasDueDate = false,
        ),
        ReminderRowUi(
            reminderId = "r3",
            partyId = "p3",
            name = "Suresh Hardware",
            phone = "+91 98450 66210",
            netPaise = 4_800_00L,
            dueDate = previewToday + 3L,
        ),
    ),
    collectPaise = 14_650_00L,
    collectPartyCount = 3,
    hasAnyToCollect = true,
)
