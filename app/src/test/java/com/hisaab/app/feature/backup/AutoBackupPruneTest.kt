package com.hisaab.app.feature.backup

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.io.File

/** The worker's retention rule is pure file I/O, so it is tested without WorkManager. */
class AutoBackupPruneTest {

    @Test
    fun `prune keeps exactly seven most recent auto files`() {
        val dir = File(System.getProperty("java.io.tmpdir"), "hisaab-prune-test-${System.nanoTime()}")
        dir.mkdirs()
        try {
            repeat(10) { index ->
                File(dir, "auto-2026-11-2$index.hisaabbkp").apply {
                    writeBytes(byteArrayOf(index.toByte()))
                    setLastModified(1_000L + index)
                }
            }
            File(dir, "notes.txt").writeText("not a backup")

            AutoBackupWorker.pruneOld(dir)

            val remaining = dir.listFiles()!!.map { it.name }
            assertThat(remaining).hasSize(8) // 7 backups + the unrelated file
            assertThat(remaining.count { it.startsWith("auto-") }).isEqualTo(7)
            assertThat(remaining).contains("auto-2026-11-29.hisaabbkp")
            assertThat(remaining).doesNotContain("auto-2026-11-20.hisaabbkp")
        } finally {
            dir.listFiles()?.forEach { it.delete() }
            dir.delete()
        }
    }
}
