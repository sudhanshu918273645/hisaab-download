package com.hisaab.app.core.media

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

/**
 * Bill photos live in app-private `filesDir/bills/` and are addressed by their path relative to
 * `filesDir` (see `EntryEntity.photoFile`) — never by a content URI, which breaks after a restore.
 * The camera app writes through the existing [FileProvider], so no storage permission is needed.
 */
object BillPhotos {

    private const val DIR = "bills"

    /** A fresh, empty file for the camera to fill; the caller deletes it if the user cancels. */
    fun newCaptureFile(context: Context): File {
        val dir = File(context.filesDir, DIR).apply { mkdirs() }
        return File(dir, "bill_${System.currentTimeMillis()}.jpg")
    }

    /** Value stored on the entry, e.g. "bills/bill_1712345678901.jpg". */
    fun relativeName(file: File): String = "$DIR/${file.name}"

    fun existing(context: Context, name: String?): File? {
        if (name.isNullOrBlank()) return null
        val file = File(context.filesDir, name)
        return file.takeIf { it.isFile && it.length() > 0L }
    }

    fun uriFor(context: Context, file: File): Uri =
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)

    fun delete(context: Context, name: String?) {
        if (name.isNullOrBlank()) return
        runCatching { File(context.filesDir, name).delete() }
    }
}
