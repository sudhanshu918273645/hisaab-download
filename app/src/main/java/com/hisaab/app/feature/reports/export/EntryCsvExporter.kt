package com.hisaab.app.feature.reports.export

import com.hisaab.app.data.db.entity.EntryEntity
import com.hisaab.app.domain.model.EntryType
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStreamWriter
import java.math.BigDecimal
import java.time.LocalDate
import javax.inject.Inject

/**
 * Exports the selected range as a plain CSV file (SPEC F8).
 *
 * File format, not app state: the Amount column is written in rupees as a plain decimal
 * (paise shifted by two places) exactly as the MASTER CSV spec defines it — money everywhere
 * else in the app stays `Long` paise. BigDecimal keeps large amounts out of scientific
 * notation (`1.0E7`) and keeps floating point out of money entirely.
 *
 * The file is UTF-8 **with a BOM** (`﻿`) so Hindi party names open correctly in
 * Excel on Windows, which otherwise mis-renders BOM-less UTF-8 CSVs.
 */
class EntryCsvExporter @Inject constructor() {

    /**
     * @param entries rows to export (any order — they are sorted by [EntryEntity.entryDate])
     * @param partyNameById partyId -> display name, so this class needs no database access
     */
    fun export(
        entries: List<EntryEntity>,
        partyNameById: Map<String, String>,
        outputFile: File,
    ) {
        outputFile.parentFile?.mkdirs()
        OutputStreamWriter(FileOutputStream(outputFile), Charsets.UTF_8).use { writer ->
            writer.write(BOM)
            writer.write(HEADER)
            writer.write("\n")
            entries.sortedBy { it.entryDate }.forEach { entry ->
                writer.write(csvRowLine(entry, partyNameById[entry.partyId].orEmpty()))
                writer.write("\n")
            }
        }
    }

    companion object {
        const val BOM = "﻿"
        const val HEADER = "Date,Party,Type,Amount,Note"
    }
}

/** One CSV data line: `2026-11-12,Anita Bansal,Udhaar diya,12.5,Groceries`. */
internal fun csvRowLine(entry: EntryEntity, partyName: String): String {
    val date = LocalDate.ofEpochDay(entry.entryDate).toString()
    val type = if (entry.type == EntryType.GAVE) "Udhaar diya" else "Paisa mila"
    val amount = BigDecimal.valueOf(entry.amountPaise)
        .movePointLeft(2)
        .stripTrailingZeros()
        .toPlainString()
    val party = sanitizeCsvField(partyName)
    val note = sanitizeCsvField(entry.note.orEmpty())
    return "$date,$party,$type,$amount,$note"
}

/**
 * Commas become `;`, CR/LF become a space — a row must never break across lines. Double
 * quotes become apostrophes so a stray `"` cannot break the column layout in Excel, and a
 * leading formula character is neutralised so a note is never executed as a spreadsheet
 * formula when the shopkeeper opens the export.
 */
internal fun sanitizeCsvField(raw: String): String {
    val singleLine = raw.replace(",", ";")
        .replace("\r", " ")
        .replace("\n", " ")
        .replace("\"", "'")
    val first = singleLine.trimStart().firstOrNull()
    return if (first != null && FORMULA_PREFIXES.contains(first)) "'$singleLine" else singleLine
}

private val FORMULA_PREFIXES = setOf('=', '+', '-', '@')
