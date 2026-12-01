package com.hisaab.app.data.backup

/**
 * Every way reading or writing a backup file can fail, exactly as MASTER §4.3 defines
 * them. The UI maps each subtype to its own plain-language string, so no message here is
 * ever shown raw to the user.
 */
sealed class BackupException(message: String) : Exception(message) {

    /** The GCM tag did not verify: wrong PIN, or the file was tampered with. */
    class WrongPin : BackupException("WRONG_PIN")

    /** The magic bytes are missing or wrong — this is not a Hisaab backup file. */
    class NotAHisaabFile : BackupException("NOT_A_HISAAB_BACKUP")

    /** The backup's `schemaVersion` is higher than this build understands — update the app first. */
    class NewerSchema(val found: Int, val supported: Int) : BackupException("NEWER_SCHEMA")

    /** The container header is malformed or the file is truncated: the file is damaged. */
    class Corrupted : BackupException("CORRUPTED")
}
