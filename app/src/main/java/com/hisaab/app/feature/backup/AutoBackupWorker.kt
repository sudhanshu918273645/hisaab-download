package com.hisaab.app.feature.backup

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.hisaab.app.data.repository.SettingRepository
import com.hisaab.app.data.repository.SettingsKeys
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.io.File
import java.io.IOException
import java.time.LocalDate

/**
 * MASTER §4.6.1 Option A: the auto file is sealed with the Keystore-wrapped SQLCipher
 * passphrase injected by `DatabaseModule`, so no PIN is held in the background at all.
 * The file never leaves `filesDir/backups/`; only the user can share it explicitly.
 */
@HiltWorker
class AutoBackupWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val exporter: BackupExporter,
    private val settings: SettingRepository,
    private val passphrase: ByteArray,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result = try {
        val dir = File(applicationContext.filesDir, "backups").apply { mkdirs() }
        val file = File(dir, "auto-${LocalDate.now()}.hisaabbkp")
        exporter.exportEncryptedWithPassphrase(passphrase, file.outputStream())
        settings.put(SettingsKeys.LAST_BACKUP_DAY, LocalDate.now().toEpochDay().toString())
        pruneOld(dir)
        Result.success()
    } catch (e: IOException) {
        Result.retry() // e.g. very low storage: WorkManager's backoff will try again
    } catch (e: kotlinx.coroutines.CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure()
    }

    companion object {
        const val KEEP_RECENT = 7

        /** Keeps the 7 most recent auto files; called by the worker and unit-tested directly. */
        fun pruneOld(dir: File, keep: Int = KEEP_RECENT) {
            if (!dir.exists()) return
            dir.listFiles()
                ?.filter { it.isFile && it.name.startsWith("auto-") }
                ?.sortedByDescending { it.lastModified() }
                ?.drop(keep)
                ?.forEach { it.delete() }
        }
    }
}
