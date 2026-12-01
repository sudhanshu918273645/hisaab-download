package com.hisaab.app.feature.reports.export

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.hisaab.app.core.util.MoneyFormat
import com.hisaab.app.data.db.entity.EntryEntity
import com.hisaab.app.data.db.entity.PartyEntity
import com.hisaab.app.data.db.entity.ShopEntity
import com.hisaab.app.domain.model.EntryType
import com.hisaab.app.domain.usecase.BalanceCalculator
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject

/** One party's slice of a full-khata PDF. */
data class PartySection(
    val party: PartyEntity,
    val entries: List<EntryEntity>,
)

/** Cover-page numbers for the full-khata PDF. Pure data so it can be unit-tested. */
data class KhataSummary(
    val lenaPaise: Long,
    val denaPaise: Long,
    val netPaise: Long,
    val partyCount: Int,
)

/**
 * Geometry and arithmetic of the statement layout, deliberately free of any Android class
 * so unit tests can verify pagination and balances on the plain JVM (PdfDocument cannot be
 * constructed outside Robolectric, and the 500-entry pagination criterion is the part most
 * likely to be gotten wrong).
 *
 * Everything is in PDF points (A4 at 72 dpi: 595 x 842).
 */
internal object StatementLayout {
    const val PAGE_W = 595
    const val PAGE_H = 842
    const val MARGIN = 40f
    const val FOOTER_H = 60f
    const val ROW_H = 28f

    /** Block heights the renderer advances by — drawHeader/drawColumnHeaders MUST return
     *  `y + HEADER_H` / `y + COL_HEADER_H` so the render loop and [pageCount] cannot drift. */
    const val HEADER_H = 76f
    const val COL_HEADER_H = 26f

    /** Rows are drawn only while `y + ROW_H <= contentBottom` (the MASTER pagination rule
     *  `y + rowHeight > PAGE_H - FOOTER_H` means "break"). */
    val contentBottom: Float get() = PAGE_H - FOOTER_H
    val firstPageTop: Float get() = MARGIN + HEADER_H + COL_HEADER_H
    val laterPageTop: Float get() = MARGIN + COL_HEADER_H

    fun rowsOnFirstPage(): Int = ((contentBottom - firstPageTop) / ROW_H).toInt()

    fun rowsOnLaterPage(): Int = ((contentBottom - laterPageTop) / ROW_H).toInt()

    /** Total pages for a statement with [rowCount] rows. A header + closing block always
     *  gets at least one page, even for zero entries. */
    fun pageCount(rowCount: Int): Int {
        if (rowCount <= rowsOnFirstPage()) return 1
        val rest = rowCount - rowsOnFirstPage()
        val later = rowsOnLaterPage()
        return 1 + (rest + later - 1) / later
    }

    /** Running balance after each entry: GAVE adds, GOT subtracts (BalanceCalculator sign
     *  convention — the same rule the ledger uses). */
    fun runningBalances(entries: List<EntryEntity>): List<Long> {
        var running = 0L
        return entries.map { entry ->
            running = BalanceCalculator.apply(running, entry.type, entry.amountPaise)
            running
        }
    }

    fun closingBalance(entries: List<EntryEntity>): Long =
        runningBalances(entries).lastOrNull() ?: 0L
}

// Date rendering for PDF/CSV document content (not UI strings). Locale is fixed to English
// so month abbreviations are deterministic on every device and in every test.
private val shortDateFmt: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH)
private val fullDateFmt: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH)

/** `12 Nov` — the date column of a statement row. */
internal fun formatDayShort(epochDay: Long): String =
    shortDateFmt.format(LocalDate.ofEpochDay(epochDay))

/** `30 Nov 2026` — generated-on and period ends. */
internal fun formatDayFull(epochDay: Long): String =
    fullDateFmt.format(LocalDate.ofEpochDay(epochDay))

/** `1 Nov 2026 – 30 Nov 2026` (en dash, as in the MASTER layout). */
internal fun formatPeriod(fromDay: Long, toDay: Long): String =
    "${formatDayFull(fromDay)} – ${formatDayFull(toDay)}"

/** Summary-page totals. Parties with zero entries in the range are skipped. */
internal fun khataSummary(sections: List<PartySection>): KhataSummary {
    var lena = 0L
    var dena = 0L
    var partyCount = 0
    sections.forEach { section ->
        if (section.entries.isEmpty()) return@forEach
        partyCount++
        val net = StatementLayout.closingBalance(section.entries)
        when {
            net > 0L -> lena += net
            net < 0L -> dena -= net
        }
    }
    return KhataSummary(lenaPaise = lena, denaPaise = dena, netPaise = lena - dena, partyCount = partyCount)
}

/**
 * Builds party statements and the full-khata PDF with the platform [PdfDocument] API —
 * no external PDF library (SPEC §12).
 *
 * Runs on Dispatchers.IO (the ViewModel's job); each method writes [outputFile] and closes
 * the document. Money stays `Long` paise everywhere and is formatted only at draw time via
 * [MoneyFormat].
 */
class StatementPdfBuilder @Inject constructor(
    @ApplicationContext private val context: Context,
) {

    // When the Mukta font is bundled at assets/fonts/Mukta-Regular.ttf it is picked up
    // automatically (Devanagari in a PDF Canvas needs a real typeface — see the Step 8
    // acceptance test); until then the system default is used.
    private val bodyTypeface: Typeface = runCatching {
        Typeface.createFromAsset(context.assets, "fonts/Mukta-Regular.ttf")
    }.getOrDefault(Typeface.DEFAULT)

    private val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = INK_ARGB
        textSize = 16f
        typeface = bodyTypeface
    }
    private val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = INK_ARGB
        textSize = 11f
        typeface = bodyTypeface
    }
    private val colPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = INK_ARGB
        textSize = 11f
        typeface = bodyTypeface
    }
    private val rowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = INK_ARGB
        textSize = 11f
        typeface = bodyTypeface
    }
    private val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = PEACOCK_ARGB
        textSize = 11f
        typeface = bodyTypeface
    }
    private val rulePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = PEACOCK_ARGB
        strokeWidth = 1f
    }

    /** Single party's entries across [fromDay]..[toDay] with running + closing balance. */
    fun buildPartyStatement(
        shop: ShopEntity,
        party: PartyEntity,
        entries: List<EntryEntity>,
        fromDay: Long,
        toDay: Long,
        outputFile: File,
    ) {
        val generated = LocalDate.now().toEpochDay()
        val document = PdfDocument()
        var pageNumber = 1
        var page = document.startPage(pageInfo(pageNumber))
        var canvas = page.canvas
        var y = drawHeader(canvas, MARGIN, shop, party, fromDay, toDay, generated)
        y = drawColumnHeaders(canvas, y)

        var running = 0L
        for (entry in entries.sortedBy { it.entryDate }) {
            if (y + StatementLayout.ROW_H > StatementLayout.contentBottom) {
                document.finishPage(page)
                pageNumber++
                page = document.startPage(pageInfo(pageNumber))
                canvas = page.canvas
                y = drawColumnHeaders(canvas, MARGIN)
            }
            running = BalanceCalculator.apply(running, entry.type, entry.amountPaise)
            drawRow(canvas, y, entry, running)
            y += StatementLayout.ROW_H
        }
        drawClosingBalance(canvas, running, includeAuth = true)
        document.finishPage(page)
        write(document, outputFile)
    }

    /**
     * Full khata: one summary page (totals, party count, generated date) then one
     * statement-style section per party, page-broken between parties. Parties with no
     * entries in the range are skipped entirely.
     */
    fun buildFullKhata(
        shop: ShopEntity,
        sections: List<PartySection>,
        fromDay: Long,
        toDay: Long,
        outputFile: File,
    ) {
        val generated = LocalDate.now().toEpochDay()
        val active = sections.filter { it.entries.isNotEmpty() }
        val document = PdfDocument()
        var pageNumber = 1

        // Page 1 — cover/summary.
        var page = document.startPage(pageInfo(pageNumber))
        drawKhataSummary(page.canvas, shop, active, fromDay, toDay, generated)
        document.finishPage(page)

        active.forEachIndexed { index, section ->
            pageNumber++
            page = document.startPage(pageInfo(pageNumber))
            var canvas = page.canvas
            var y = drawHeader(canvas, MARGIN, shop, section.party, fromDay, toDay, generated)
            y = drawColumnHeaders(canvas, y)

            var running = 0L
            for (entry in section.entries.sortedBy { it.entryDate }) {
                if (y + StatementLayout.ROW_H > StatementLayout.contentBottom) {
                    document.finishPage(page)
                    pageNumber++
                    page = document.startPage(pageInfo(pageNumber))
                    canvas = page.canvas
                    y = drawColumnHeaders(canvas, MARGIN)
                }
                running = BalanceCalculator.apply(running, entry.type, entry.amountPaise)
                drawRow(canvas, y, entry, running)
                y += StatementLayout.ROW_H
            }
            drawClosingBalance(canvas, running, includeAuth = index == active.lastIndex)
            document.finishPage(page)
        }
        write(document, outputFile)
    }

    // region drawing

    private fun drawHeader(
        canvas: Canvas,
        y: Float,
        shop: ShopEntity,
        party: PartyEntity,
        fromDay: Long,
        toDay: Long,
        generated: Long,
        rightTitle: String = "Statement",
    ): Float {
        canvas.drawText(shop.name, MARGIN, y + 16f, titlePaint)
        drawRight(canvas, rightTitle, PAGE_W - MARGIN, y + 16f, titlePaint)
        val contact = listOfNotNull(
            shop.ownerName.takeIf { it.isNotBlank() }?.let { "Owner: $it" },
            shop.phone.takeIf { it.isNotBlank() }?.let { "Ph: $it" },
        ).joinToString(" · ")
        if (contact.isNotEmpty()) canvas.drawText(contact, MARGIN, y + 31f, subPaint)
        val partyLine = buildString {
            append("Party: ${party.name}")
            if (!party.phone.isNullOrBlank()) append(" · ${party.phone}")
        }
        // Reserve the right-hand strip for "Generated: …" so a long name cannot overlap it.
        canvas.save()
        canvas.clipRect(MARGIN, y + 32f, PAGE_W - MARGIN - 140f, y + 50f)
        canvas.drawText(partyLine, MARGIN, y + 45f, subPaint)
        canvas.restore()
        canvas.drawText("Period: ${formatPeriod(fromDay, toDay)}", MARGIN, y + 59f, subPaint)
        drawRight(canvas, "Generated: ${formatDayFull(generated)}", PAGE_W - MARGIN, y + 59f, subPaint)
        return y + StatementLayout.HEADER_H
    }

    private fun drawColumnHeaders(canvas: Canvas, y: Float): Float {
        canvas.drawText("Date", COL_DATE_X, y + 14f, colPaint)
        canvas.drawText("Note", COL_NOTE_X, y + 14f, colPaint)
        drawRight(canvas, "Udhaar diya", COL_GAVE_RIGHT, y + 14f, colPaint)
        drawRight(canvas, "Paisa mila", COL_GOT_RIGHT, y + 14f, colPaint)
        drawRight(canvas, "Baaki", COL_BALANCE_RIGHT, y + 14f, colPaint)
        canvas.drawLine(MARGIN, y + 20f, PAGE_W - MARGIN, y + 20f, rulePaint)
        return y + StatementLayout.COL_HEADER_H
    }

    private fun drawRow(canvas: Canvas, y: Float, entry: EntryEntity, running: Long) {
        val baseline = y + 18f
        canvas.drawText(formatDayShort(entry.entryDate), COL_DATE_X, baseline, rowPaint)

        // Notes may be clipped to their column; amounts are never truncated or ellipsised.
        val note = entry.note?.takeIf { it.isNotBlank() } ?: "—"
        canvas.save()
        canvas.clipRect(COL_NOTE_X, y, COL_NOTE_RIGHT, y + StatementLayout.ROW_H)
        canvas.drawText(note, COL_NOTE_X, baseline, rowPaint)
        canvas.restore()

        val amount = MoneyFormat.format(entry.amountPaise)
        if (entry.type == EntryType.GAVE) {
            drawRight(canvas, amount, COL_GAVE_RIGHT, baseline, rowPaint)
        } else {
            drawRight(canvas, amount, COL_GOT_RIGHT, baseline, rowPaint)
        }
        drawRight(canvas, MoneyFormat.format(running), COL_BALANCE_RIGHT, baseline, rowPaint)
    }

    private fun drawClosingBalance(canvas: Canvas, running: Long, includeAuth: Boolean) {
        val top = StatementLayout.contentBottom
        canvas.drawLine(MARGIN, top, PAGE_W - MARGIN, top, rulePaint)
        drawRight(
            canvas,
            "Closing balance: ${MoneyFormat.format(running)}",
            PAGE_W - MARGIN,
            top + 24f,
            accentPaint,
        )
        if (includeAuth) {
            drawRight(canvas, AUTH_LINE, PAGE_W - MARGIN, top + 42f, subPaint)
        }
    }

    private fun drawKhataSummary(
        canvas: Canvas,
        shop: ShopEntity,
        sections: List<PartySection>,
        fromDay: Long,
        toDay: Long,
        generated: Long,
    ) {
        var y = MARGIN
        canvas.drawText(shop.name, MARGIN, y + 16f, titlePaint)
        drawRight(canvas, "Poora khata", PAGE_W - MARGIN, y + 16f, titlePaint)
        y += StatementLayout.HEADER_H
        val contact = listOfNotNull(
            shop.ownerName.takeIf { it.isNotBlank() }?.let { "Owner: $it" },
            shop.phone.takeIf { it.isNotBlank() }?.let { "Ph: $it" },
        ).joinToString(" · ")
        if (contact.isNotEmpty()) {
            canvas.drawText(contact, MARGIN, y + 11f, subPaint)
            y += 20f
        }
        canvas.drawText("Period: ${formatPeriod(fromDay, toDay)}", MARGIN, y + 11f, subPaint)
        y += 24f

        val summary = khataSummary(sections)
        listOf(
            "Total lena hai: ${MoneyFormat.format(summary.lenaPaise)}",
            "Total dena hai: ${MoneyFormat.format(summary.denaPaise)}",
            "Net: ${MoneyFormat.format(summary.netPaise)}",
            "Party count: ${summary.partyCount}",
        ).forEach { line ->
            canvas.drawText(line, MARGIN, y + 14f, subPaint)
            y += 24f
        }
        canvas.drawText("Generated: ${formatDayFull(generated)}", MARGIN, y + 14f, subPaint)
        drawRight(canvas, AUTH_LINE, PAGE_W - MARGIN, StatementLayout.contentBottom + 40f, subPaint)
    }

    private fun drawRight(canvas: Canvas, text: String, rightX: Float, baseline: Float, paint: Paint) {
        canvas.drawText(text, rightX - paint.measureText(text), baseline, paint)
    }

    // endregion

    private fun pageInfo(pageNumber: Int): PdfDocument.PageInfo =
        PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, pageNumber).create()

    private fun write(document: PdfDocument, outputFile: File) {
        outputFile.parentFile?.mkdirs()
        try {
            FileOutputStream(outputFile).use { document.writeTo(it) }
        } finally {
            document.close()
        }
    }

    companion object {
        // PdfDocument's android.graphics.Canvas cannot read Compose theme tokens, so the two
        // closest brand colours are duplicated here as plain ARGB ints and must be kept in
        // sync manually whenever the palette changes — see core/ui/theme/Color.kt
        // (HisaabPalette.Ink900 and HisaabPalette.Peacock).
        private val INK_ARGB: Int = 0xFF0F172A.toInt() // Ink900
        private val PEACOCK_ARGB: Int = 0xFF00796B.toInt() // Peacock

        private const val PAGE_W = 595 // A4 portrait at 72 dpi
        private const val PAGE_H = 842
        private const val MARGIN = 40f
        private const val FOOTER_H = 60f

        private const val AUTH_LINE = "\"Hisaab\" se banaya gaya"

        private const val COL_DATE_X = 40f
        private const val COL_NOTE_X = 118f
        private const val COL_NOTE_RIGHT = 300f
        private const val COL_GAVE_RIGHT = 370f
        private const val COL_GOT_RIGHT = 470f
        private const val COL_BALANCE_RIGHT = 555f // PAGE_W - MARGIN
    }
}
