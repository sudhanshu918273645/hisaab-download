package com.hisaab.app.feature.reports

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hisaab.app.R
import com.hisaab.app.core.ui.component.FitAmountText
import com.hisaab.app.core.ui.component.HisaabFilterChip
import com.hisaab.app.core.ui.component.HisaabScaffold
import com.hisaab.app.core.ui.component.PartyAvatar
import com.hisaab.app.core.ui.preview.HisaabPreviewSurface
import com.hisaab.app.core.ui.preview.PreviewHisaab
import com.hisaab.app.core.ui.theme.CardShape
import com.hisaab.app.core.ui.theme.Hisaab
import com.hisaab.app.core.ui.theme.LocalHisaabSpacing
import com.hisaab.app.core.ui.theme.LocalHisaabText
import com.hisaab.app.core.util.MoneyFormat
import com.hisaab.app.feature.reports.export.FileShare
import com.hisaab.app.feature.reports.export.ReportExportViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Reports — Stitch layout rebuilt on real ledger entries.
 *
 * The three export actions build real PDF/CSV files from entries in the selected range and
 * hand them to the system share sheet. Hisaab never claims a file was "sent": the chooser is
 * the only hand-off. Empty ranges never create a file.
 */
@Composable
fun ReportsScreen(
    modifier: Modifier = Modifier,
    onOpenParty: (String) -> Unit = {},
    onViewAll: (() -> Unit)? = null,
) {
    val viewModel: ReportsViewModel = hiltViewModel()
    val exporter: ReportExportViewModel = hiltViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val parties by exporter.pickableParties.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val spacing = LocalHisaabSpacing.current
    var generating by remember { mutableStateOf(false) }
    var showPicker by remember { mutableStateOf(false) }
    val (fromDay, toDay) = state.range.bounds()

    /** File work off the main thread; sharing and snackbars back on it. */
    fun runExport(job: suspend () -> ReportExportViewModel.GeneratedFile?) {
        if (generating) return
        generating = true
        scope.launch {
            val outcome = try {
                Result.success(withContext(Dispatchers.IO) { job() })
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                Result.failure<ReportExportViewModel.GeneratedFile?>(error)
            }
            generating = false
            val generated = outcome.getOrNull()
            when {
                outcome.isFailure ->
                    snackbarHostState.showSnackbar(context.getString(R.string.reports_export_failed))
                generated == null ->
                    snackbarHostState.showSnackbar(context.getString(R.string.reports_empty))
                !FileShare.shareFile(context, generated.file, generated.mime) ->
                    snackbarHostState.showSnackbar(context.getString(R.string.reports_no_app))
                else ->
                    snackbarHostState.showSnackbar(context.getString(R.string.reports_shared))
            }
        }
    }

    ReportsContent(
        state = state,
        onRange = viewModel::setRange,
        onOpenParty = onOpenParty,
        onViewAll = onViewAll,
        onDownloadFull = { runExport { exporter.generateFullKhata(fromDay, toDay) } },
        onPartyStatement = { showPicker = true },
        onCsvExport = { runExport { exporter.generateCsv(fromDay, toDay) } },
        generating = generating,
        snackbarHostState = snackbarHostState,
        modifier = modifier,
    )

    if (showPicker) {
        AlertDialog(
            onDismissRequest = { showPicker = false },
            title = { Text(text = stringResource(R.string.reports_pick_party)) },
            text = {
                if (parties.isEmpty()) {
                    Text(
                        text = stringResource(R.string.reports_empty),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                } else {
                    LazyColumn(modifier = Modifier.heightIn(max = 360.dp)) {
                        items(parties, key = { it.id }) { party ->
                            TextButton(
                                onClick = {
                                    showPicker = false
                                    runExport {
                                        exporter.generatePartyStatement(party, fromDay, toDay)
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = spacing.touch),
                                contentPadding = PaddingValues(
                                    horizontal = spacing.m,
                                    vertical = spacing.s,
                                ),
                            ) {
                                Text(
                                    text = party.name,
                                    style = MaterialTheme.typography.bodyLarge,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(
                    onClick = { showPicker = false },
                    modifier = Modifier.heightIn(min = spacing.touch),
                ) {
                    Text(text = stringResource(R.string.action_cancel))
                }
            },
        )
    }

}

@Composable
private fun ReportsContent(
    state: ReportUiState,
    onRange: (ReportRange) -> Unit,
    onOpenParty: (String) -> Unit,
    onViewAll: (() -> Unit)?,
    onDownloadFull: () -> Unit,
    onPartyStatement: () -> Unit,
    onCsvExport: () -> Unit,
    generating: Boolean,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalHisaabSpacing.current
    val colors = Hisaab.colors
    val text = LocalHisaabText.current
    val net = MoneyFormat.format(state.netPaise, showSign = state.netPaise > 0L)
    val recovery = stringResource(R.string.reports_recovery, state.recoveryPercent)
    val netDescription = stringResource(
        if (state.netPaise >= 0L) R.string.cd_amount_receive else R.string.cd_amount_pay,
        net,
    )
    val fullPdfLabel = stringResource(R.string.reports_full_statement)

    HisaabScaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.padding(innerPadding),
            contentPadding = PaddingValues(
                horizontal = spacing.screenH,
                vertical = spacing.m,
            ),
            verticalArrangement = Arrangement.spacedBy(spacing.m),
        ) {
            item(key = "heading") {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = stringResource(R.string.tab_reports),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Surface(
                            onClick = onDownloadFull,
                            enabled = !generating,
                            shape = RoundedCornerShape(spacing.m),
                            color = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier
                                .heightIn(min = spacing.touch)
                                .semantics { contentDescription = fullPdfLabel },
                        ) {
                            Text(
                                text = stringResource(
                                    if (generating) R.string.reports_generating
                                    else R.string.reports_full_statement,
                                ),
                                style = MaterialTheme.typography.labelLarge,
                                modifier = Modifier.padding(
                                    horizontal = spacing.m,
                                    vertical = spacing.s,
                                ),
                            )
                        }
                    }
                    if (generating) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(spacing.s),
                        ) {
                            LinearProgressIndicator(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(4.dp),
                            )
                            Text(
                                text = stringResource(R.string.reports_generating),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            item(key = "range") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(spacing.s),
                ) {
                    HisaabFilterChip(
                        label = stringResource(R.string.reports_range_this_month),
                        selected = state.range == ReportRange.THIS_MONTH,
                        onClick = { onRange(ReportRange.THIS_MONTH) },
                    )
                    HisaabFilterChip(
                        label = stringResource(R.string.reports_range_last_month),
                        selected = state.range == ReportRange.LAST_MONTH,
                        onClick = { onRange(ReportRange.LAST_MONTH) },
                    )
                    HisaabFilterChip(
                        label = stringResource(R.string.reports_range_this_year),
                        selected = state.range == ReportRange.THIS_YEAR,
                        onClick = { onRange(ReportRange.THIS_YEAR) },
                    )
                    HisaabFilterChip(
                        label = stringResource(R.string.reports_range_custom),
                        selected = false,
                        enabled = false,
                        onClick = {},
                    )
                }
            }

            item(key = "hero") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 196.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Brush.linearGradient(listOf(colors.heroStart, colors.heroEnd)))
                        .padding(spacing.l),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(spacing.s)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = stringResource(R.string.reports_net_balance),
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.onHeroMuted,
                            )
                            Text(
                                text = stringResource(R.string.offline_pill),
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onHeroMuted,
                            )
                        }
                        FitAmountText(
                            text = net,
                            style = text.heroAmount,
                            color = colors.onHero,
                            contentDescription = netDescription,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Text(
                            text = stringResource(R.string.reports_pending_collection),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onHeroMuted,
                        )
                        Text(
                            text = recovery,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onHeroMuted,
                        )
                        LinearProgressIndicator(
                            progress = { state.recoveryFraction },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = colors.onHeroLena,
                            trackColor = colors.onHero.copy(alpha = 0.24f),
                        )
                    }
                }
            }

            item(key = "tiles") {
                Row(horizontalArrangement = Arrangement.spacedBy(spacing.s)) {
                    ReportTile(
                        label = stringResource(R.string.reports_total_gave),
                        chip = stringResource(R.string.reports_gave_chip),
                        amountPaise = state.gavePaise,
                        count = state.gaveCount,
                        countLabel = stringResource(R.string.reports_entries_count, state.gaveCount),
                        color = colors.dena,
                        soft = colors.denaSoft,
                        onSoft = colors.onDenaSoft,
                        icon = Icons.Rounded.ArrowUpward,
                        modifier = Modifier.weight(1f),
                    )
                    ReportTile(
                        label = stringResource(R.string.reports_total_got),
                        chip = stringResource(R.string.reports_got_chip),
                        amountPaise = state.gotPaise,
                        count = state.gotCount,
                        countLabel = stringResource(R.string.reports_receipts_count, state.gotCount),
                        color = colors.lena,
                        soft = colors.lenaSoft,
                        onSoft = colors.onLenaSoft,
                        icon = Icons.Rounded.ArrowDownward,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            item(key = "instant") {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.s)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = stringResource(R.string.reports_instant),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = stringResource(R.string.reports_instant_caption),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(spacing.s)) {
                        ExportCard(
                            title = stringResource(R.string.reports_pdf_card),
                            body = stringResource(R.string.reports_pdf_body),
                            icon = Icons.Rounded.Description,
                            tint = colors.denaSoft,
                            onTint = colors.onDenaSoft,
                            onClick = onPartyStatement,
                            busy = generating,
                            modifier = Modifier.weight(1f),
                        )
                        ExportCard(
                            title = stringResource(R.string.reports_csv_card),
                            body = stringResource(R.string.reports_csv_body),
                            icon = Icons.Rounded.GridOn,
                            tint = colors.lenaSoft,
                            onTint = colors.onLenaSoft,
                            onClick = onCsvExport,
                            busy = generating,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            item(key = "chart") {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.s)) {
                    Text(
                        text = stringResource(R.string.reports_chart_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    if (state.monthly.isEmpty()) {
                        Text(
                            text = stringResource(R.string.reports_empty),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        val max = state.monthly.maxOf { kotlin.math.abs(it.netPaise) }.coerceAtLeast(1L)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp)
                                .semantics {
                                    contentDescription = state.monthly.joinToString {
                                        "${it.label} ${MoneyFormat.rupees(it.netPaise)}"
                                    }
                                },
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.SpaceEvenly,
                        ) {
                            state.monthly.forEach { month ->
                                val heightFraction =
                                    kotlin.math.abs(month.netPaise).toFloat() / max.toFloat()
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(spacing.xs),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(18.dp)
                                            .height((heightFraction * 78f).coerceAtLeast(2f).dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(
                                                if (month.netPaise >= 0L) colors.lena else colors.dena,
                                            ),
                                    )
                                    Text(
                                        text = month.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item(key = "top_due") {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.s)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = stringResource(R.string.reports_top_due),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        if (onViewAll != null) {
                            Text(
                                text = stringResource(R.string.reports_view_all),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .heightIn(min = spacing.touch)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable(onClick = onViewAll)
                                    .padding(horizontal = spacing.s)
                                    .semantics { role = Role.Button },
                            )
                        }
                    }
                    if (state.topDue.isEmpty()) {
                        Text(
                            text = stringResource(R.string.reports_empty),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        Surface(
                            shape = CardShape,
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 0.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CardShape),
                        ) {
                            Column(modifier = Modifier.padding(spacing.s)) {
                                state.topDue.forEachIndexed { index, party ->
                                    if (index > 0) Spacer(Modifier.height(spacing.xs))
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = spacing.touch),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        PartyAvatar(name = party.name, size = 36.dp)
                                        Spacer(Modifier.width(spacing.s))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = party.name,
                                                style = MaterialTheme.typography.bodyMedium,
                                                maxLines = 1,
                                            )
                                            Text(
                                                text = stringResource(
                                                    R.string.cd_amount_receive,
                                                    MoneyFormat.format(party.netPaise),
                                                ),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colors.lena,
                                            )
                                        }
                                        Spacer(Modifier.width(spacing.xs))
                                        Surface(
                                            onClick = { onOpenParty(party.partyId) },
                                            shape = RoundedCornerShape(8.dp),
                                            color = colors.surfaceSunken,
                                            modifier = Modifier.heightIn(min = 40.dp),
                                        ) {
                                            Text(
                                                text = stringResource(R.string.reports_view),
                                                style = MaterialTheme.typography.labelMedium,
                                                modifier = Modifier.padding(horizontal = spacing.s),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item(key = "footer") {
                Text(
                    text = stringResource(R.string.reports_footer),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun ReportTile(
    label: String,
    chip: String,
    amountPaise: Long,
    count: Int,
    countLabel: String,
    color: androidx.compose.ui.graphics.Color,
    soft: androidx.compose.ui.graphics.Color,
    onSoft: androidx.compose.ui.graphics.Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalHisaabSpacing.current
    val text = LocalHisaabText.current
    val amount = MoneyFormat.format(amountPaise)
    Surface(
        shape = CardShape,
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier
            .heightIn(min = 132.dp)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CardShape),
    ) {
        Column(
            modifier = Modifier.padding(spacing.m),
            verticalArrangement = Arrangement.spacedBy(spacing.xs),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Surface(shape = RoundedCornerShape(50), color = soft, modifier = Modifier.height(32.dp).width(32.dp)) {
                    Icon(icon, contentDescription = null, tint = onSoft, modifier = Modifier.padding(6.dp))
                }
                Surface(shape = RoundedCornerShape(50), color = soft) {
                    Text(
                        text = chip,
                        style = MaterialTheme.typography.labelSmall,
                        color = onSoft,
                        modifier = Modifier.padding(horizontal = spacing.s, vertical = spacing.xs),
                    )
                }
            }
            Text(text = label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            FitAmountText(
                text = amount,
                style = text.amountRow,
                color = color,
                modifier = Modifier.fillMaxWidth(),
                contentDescription = amount,
            )
            Text(
                text = countLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ExportCard(
    title: String,
    body: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: androidx.compose.ui.graphics.Color,
    onTint: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    busy: Boolean,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalHisaabSpacing.current
    Surface(
        onClick = onClick,
        enabled = !busy,
        shape = CardShape,
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier
            .heightIn(min = 148.dp)
            .semantics { contentDescription = title }
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CardShape),
    ) {
        Column(
            modifier = Modifier.padding(spacing.m),
            verticalArrangement = Arrangement.spacedBy(spacing.xs),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Surface(shape = RoundedCornerShape(12.dp), color = tint) {
                    Icon(icon, contentDescription = null, tint = onTint, modifier = Modifier.padding(8.dp))
                }
                Icon(
                    Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(text = title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(
                text = body,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (busy) {
                Text(
                    text = stringResource(R.string.reports_generating),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@PreviewHisaab
@Composable
private fun ReportsPreview() = HisaabPreviewSurface {
    ReportsContent(
        state = ReportUiState(
            gavePaise = 4_850_00L,
            gotPaise = 3_425_00L,
            gaveCount = 38,
            gotCount = 42,
            netPaise = 1_425_00L,
            monthly = listOf(
                com.hisaab.app.feature.reports.MonthlyNet("Aug", 800_00L),
                com.hisaab.app.feature.reports.MonthlyNet("Sep", -200_00L),
                com.hisaab.app.feature.reports.MonthlyNet("Oct", 1_100_00L),
                com.hisaab.app.feature.reports.MonthlyNet("Nov", 1_425_00L),
            ),
        ),
        onRange = {},
        onOpenParty = {},
        onViewAll = {},
        onDownloadFull = {},
        onPartyStatement = {},
        onCsvExport = {},
        generating = false,
        snackbarHostState = remember { SnackbarHostState() },
    )
}
