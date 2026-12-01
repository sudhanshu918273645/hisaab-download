package com.hisaab.app.feature.backup

import android.content.Context
import android.net.Uri
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hisaab.app.R
import com.hisaab.app.core.security.PinHasher
import com.hisaab.app.data.backup.BackupException
import com.hisaab.app.data.backup.BackupPayload
import com.hisaab.app.data.repository.SettingRepository
import com.hisaab.app.data.repository.SettingsKeys
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.time.LocalDate
import javax.inject.Inject

enum class PinPurpose { EXPORT, IMPORT }

enum class RestoreChoice { MERGE, REPLACE }

data class BackupUiState(
    val lastBackupDay: Long? = null,
    val autoEnabled: Boolean = true,
    val busy: Boolean = false,
    val pinPurpose: PinPurpose? = null,
    val pin: String = "",
    @StringRes val pinError: Int? = null,
    val exportUri: Uri? = null,
    val importBytes: ByteArray? = null,
    val inspected: BackupPayload? = null,
    val confirm: RestoreChoice? = null,
    @StringRes val message: Int? = null,
    val shareFile: File? = null,
) {
    val counts: BackupCounts? get() = inspected?.let { backupCounts(it) }
}

/** All file work is SAF-based; no storage permission and no network are ever requested. */
@HiltViewModel
class BackupViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val exporter: BackupExporter,
    private val importer: BackupImporter,
    private val settings: SettingRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(BackupUiState())
    val uiState: StateFlow<BackupUiState> = _uiState

    init {
        viewModelScope.launch {
            settings.observe(SettingsKeys.LAST_BACKUP_DAY).collect { stored ->
                val day = BackupStatus.readDay(stored)
                _uiState.update { it.copy(lastBackupDay = day) }
            }
        }
        viewModelScope.launch {
            settings.observe(BackupStatus.AUTO_ENABLED_KEY).collect { stored ->
                _uiState.update { it.copy(autoEnabled = stored != "false") }
            }
        }
    }

    // ---- export -----------------------------------------------------------------

    /** Called with the Uri returned by ActivityResultContracts.CreateDocument. */
    fun onExportTargetChosen(uri: Uri?) {
        if (uri == null) return
        _uiState.update {
            it.copy(
                exportUri = uri,
                pinPurpose = PinPurpose.EXPORT,
                pin = "",
                pinError = null,
                message = null,
                shareFile = null,
            )
        }
    }

    // ---- restore ----------------------------------------------------------------

    /** Called with the Uri returned by ActivityResultContracts.OpenDocument. */
    fun onRestoreTargetChosen(uri: Uri?) {
        if (uri == null) return
        viewModelScope.launch(Dispatchers.IO) {
            val bytes = try {
                context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            } catch (e: IOException) {
                null
            }
            if (bytes == null) {
                _uiState.update { it.copy(message = R.string.party_save_failed) }
            } else {
                _uiState.update {
                    it.copy(
                        importBytes = bytes,
                        pinPurpose = PinPurpose.IMPORT,
                        pin = "",
                        pinError = null,
                        inspected = null,
                        message = null,
                    )
                }
            }
        }
    }

    fun onPinChanged(value: String) {
        _uiState.update {
            it.copy(
                pin = value.filter { char -> char.isDigit() }.take(PinHasher.PIN_LENGTH),
                pinError = null,
            )
        }
    }

    fun dismissPin() {
        _uiState.update {
            it.copy(
                pinPurpose = null,
                pin = "",
                pinError = null,
                exportUri = if (it.pinPurpose == PinPurpose.EXPORT) null else it.exportUri,
                importBytes = if (it.pinPurpose == PinPurpose.IMPORT) null else it.importBytes,
            )
        }
    }

    fun submitPin() {
        val current = _uiState.value
        val purpose = current.pinPurpose ?: return
        if (!PinHasher.isValid(current.pin)) {
            _uiState.update { it.copy(pinError = R.string.pin_invalid) }
            return
        }
        viewModelScope.launch {
            when (purpose) {
                PinPurpose.EXPORT -> exportIfPinMatches(current.pin)
                PinPurpose.IMPORT -> inspectImport(current.pin)
            }
        }
    }

    private suspend fun exportIfPinMatches(pin: String) {
        // Re-auth against the phone's own PIN: an export is a sensitive action.
        val hash = settings.get(SettingsKeys.PIN_HASH)
        val salt = settings.get(SettingsKeys.PIN_SALT)?.let { PinHasher.decode(it) }
        val matches = hash != null && salt != null && PinHasher.verify(pin, salt, hash)
        if (!matches) {
            _uiState.update { it.copy(pinError = R.string.backup_wrong_pin, pin = "") }
            return
        }
        val uri = _uiState.value.exportUri ?: return
        try {
            _uiState.update { it.copy(busy = true, pinError = null) }
            val bytes = exporter.encryptedBytes(pin)
            withContext(Dispatchers.IO) {
                val out = context.contentResolver.openOutputStream(uri)
                    ?: throw IOException("SAF Uri is no longer writable")
                out.use { it.write(bytes) }

                // A cached copy is what makes the system share sheet work reliably with
                // third-party apps; FileProvider covers cacheDir/share in file_paths.xml.
                val shareDir = File(context.cacheDir, "share").apply { mkdirs() }
                shareDir.listFiles()?.forEach { it.delete() }
                val cached = File(shareDir, BackupStatus.suggestedFileName())
                cached.writeBytes(bytes)
                settings.put(SettingsKeys.LAST_BACKUP_DAY, LocalDate.now().toEpochDay().toString())
                _uiState.update {
                    it.copy(
                        busy = false,
                        pinPurpose = null,
                        pin = "",
                        exportUri = null,
                        message = R.string.backup_saved,
                        shareFile = cached,
                    )
                }
            }
        } catch (e: IOException) {
            _uiState.update { it.copy(busy = false, message = R.string.party_save_failed) }
        } catch (e: Exception) {
            _uiState.update { it.copy(busy = false, message = R.string.party_save_failed) }
        }
    }

    private suspend fun inspectImport(pin: String) {
        val bytes = _uiState.value.importBytes ?: return
        try {
            val payload = importer.inspect(bytes, pin)
            _uiState.update {
                it.copy(
                    pinPurpose = null,
                    pin = "",
                    pinError = null,
                    inspected = payload,
                )
            }
        } catch (e: BackupException.WrongPin) {
            // Never crash: let the user try the PIN from the phone where the file was made.
            _uiState.update { it.copy(pinError = R.string.backup_wrong_pin, pin = "") }
        } catch (e: BackupException.NewerSchema) {
            _uiState.update {
                it.copy(pinPurpose = null, pin = "", importBytes = null, message = R.string.backup_newer_schema)
            }
        } catch (e: BackupException) {
            _uiState.update {
                it.copy(pinPurpose = null, pin = "", importBytes = null, message = R.string.backup_not_a_file)
            }
        }
    }

    // ---- merge / replace ---------------------------------------------------------

    fun requestRestore(choice: RestoreChoice) {
        _uiState.update { it.copy(confirm = choice) }
    }

    fun dismissConfirm() = _uiState.update { it.copy(confirm = null) }

    fun confirmRestore() {
        val choice = _uiState.value.confirm ?: return
        val payload = _uiState.value.inspected ?: return
        viewModelScope.launch(Dispatchers.IO) {
            try {
                _uiState.update { it.copy(busy = true, confirm = null) }
                if (choice == RestoreChoice.MERGE) importer.importMerge(payload)
                else importer.importReplace(payload)
                _uiState.update {
                    it.copy(
                        busy = false,
                        inspected = null,
                        importBytes = null,
                        message = R.string.backup_restored,
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(busy = false, message = R.string.party_save_failed) }
            }
        }
    }

    // ---- auto backup ------------------------------------------------------------

    fun setAutoEnabled(enabled: Boolean) {
        _uiState.update { it.copy(autoEnabled = enabled) }
        viewModelScope.launch(Dispatchers.IO) {
            settings.put(BackupStatus.AUTO_ENABLED_KEY, enabled.toString())
            BackupPrefs.setEnabled(context, enabled)
            if (enabled) BackupScheduler.schedule(context) else BackupScheduler.cancel(context)
        }
    }

    fun dismissMessage() = _uiState.update { it.copy(message = null) }

    fun dismissShare() = _uiState.update { it.copy(shareFile = null) }
}
