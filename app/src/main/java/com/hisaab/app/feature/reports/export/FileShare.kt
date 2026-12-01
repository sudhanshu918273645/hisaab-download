package com.hisaab.app.feature.reports.export

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import java.io.File

/**
 * Hands a generated PDF/CSV to another app through the system share sheet.
 *
 * The file must live in an app-private directory that is covered by the `fileprovider`
 * `<provider>` entry and its `file_paths.xml` (this project declares them for backup —
 * reports/ and backups/ are both covered by the same paths file).
 *
 * Returns `false` when no app can open the file; the caller shows an honest message.
 * Opening the chooser is the only claim made — the file is never "sent" by Hisaab.
 */
object FileShare {

    const val MIME_PDF = "application/pdf"
    const val MIME_CSV = "text/csv"

    fun shareFile(context: Context, file: File, mime: String): Boolean {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mime
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, file.name)
            clipData = ClipData.newRawUri(file.name, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        return try {
            context.startActivity(Intent.createChooser(intent, null))
            true
        } catch (_: ActivityNotFoundException) {
            false
        }
    }
}
