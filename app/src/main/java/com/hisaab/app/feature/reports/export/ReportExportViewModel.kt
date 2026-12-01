package com.hisaab.app.feature.reports.export

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hisaab.app.data.mapper.toEntity
import com.hisaab.app.data.repository.EntryRepository
import com.hisaab.app.data.repository.PartyRepository
import com.hisaab.app.data.repository.ShopRepository
import com.hisaab.app.domain.model.LedgerEntry
import com.hisaab.app.domain.model.Party
import com.hisaab.app.feature.reports.export.FileShare.MIME_CSV
import com.hisaab.app.feature.reports.export.FileShare.MIME_PDF
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.io.File
import javax.inject.Inject

/**
 * Bridges the read-only repositories to the file builders used by Reports.
 *
 * The screen owns the coroutine scope and the share sheet; this class only turns real
 * ledger rows into a file in app-private storage. It returns `null` when there is nothing
 * to export so the UI can show `reports_empty` and never create an empty file.
 */
@HiltViewModel
class ReportExportViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val entries: EntryRepository,
    private val parties: PartyRepository,
    private val shopRepo: ShopRepository,
    private val pdfBuilder: StatementPdfBuilder,
    private val csvExporter: EntryCsvExporter,
) : ViewModel() {

    /** Live list for the party picker; soft-deleted parties are never offered. */
    val pickableParties: StateFlow<List<Party>> = parties.observeAll()
        .map { list -> list.filter { !it.isDeleted }.sortedBy { it.name } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    data class GeneratedFile(val file: File, val mime: String)

    /** One party's statement. `null` means "no entries in this range" — no file is written. */
    suspend fun generatePartyStatement(
        party: Party,
        fromDay: Long,
        toDay: Long,
    ): GeneratedFile? {
        val rows = entriesFor(party.id, fromDay, toDay)
        if (rows.isEmpty()) return null
        val shop = shopRepo.get() ?: return null
        val file = reportFile("statement-${party.id}-${System.currentTimeMillis()}.pdf")
        pdfBuilder.buildPartyStatement(
            shop = shop.toEntity(),
            party = party.toEntity(updatedAt = party.updatedAt),
            entries = rows.map { it.toEntity(updatedAt = it.createdAt) },
            fromDay = fromDay,
            toDay = toDay,
            outputFile = file,
        )
        return GeneratedFile(file, MIME_PDF)
    }

    /** Full khata: active parties only; summary page + one section per party. */
    suspend fun generateFullKhata(fromDay: Long, toDay: Long): GeneratedFile? {
        val shop = shopRepo.get() ?: return null
        val sections = activeParties().mapNotNull { party ->
            val rows = entriesFor(party.id, fromDay, toDay)
            if (rows.isEmpty()) {
                null
            } else {
                PartySection(
                    party = party.toEntity(updatedAt = party.updatedAt),
                    entries = rows.map { it.toEntity(updatedAt = it.createdAt) },
                )
            }
        }
        if (sections.isEmpty()) return null
        val file = reportFile("full-khata-${System.currentTimeMillis()}.pdf")
        pdfBuilder.buildFullKhata(
            shop = shop.toEntity(),
            sections = sections,
            fromDay = fromDay,
            toDay = toDay,
            outputFile = file,
        )
        return GeneratedFile(file, MIME_PDF)
    }

    /** Every non-deleted entry in the range, with party names for the Party column. */
    suspend fun generateCsv(fromDay: Long, toDay: Long): GeneratedFile? {
        val partyList = activeParties()
        val rows = partyList.flatMap { party -> entriesFor(party.id, fromDay, toDay) }
        if (rows.isEmpty()) return null
        val file = reportFile("entries-${System.currentTimeMillis()}.csv")
        csvExporter.export(
            entries = rows.map { it.toEntity(updatedAt = it.createdAt) },
            partyNameById = partyList.associateBy({ it.id }, { it.name }),
            outputFile = file,
        )
        return GeneratedFile(file, MIME_CSV)
    }

    private suspend fun activeParties(): List<Party> =
        parties.observeAll().first().filter { !it.isDeleted }

    private suspend fun entriesFor(
        partyId: String,
        fromDay: Long,
        toDay: Long,
    ): List<LedgerEntry> =
        entries.observeEntriesBetween(partyId, fromDay, toDay).first().filter { !it.isDeleted }

    private fun reportFile(name: String): File = File(File(context.filesDir, REPORT_DIR), name)

    companion object {
        const val REPORT_DIR = "reports"
    }
}
