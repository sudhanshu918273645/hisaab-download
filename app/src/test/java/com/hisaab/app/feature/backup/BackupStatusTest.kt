package com.hisaab.app.feature.backup

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class BackupStatusTest {

    @Test
    fun `no stored day is never`() {
        assertThat(BackupStatus.classify(null, 20_000L).kind).isEqualTo(BackupStatus.Kind.NEVER)
        assertThat(BackupStatus.readDay("not-a-number")).isNull()
    }

    @Test
    fun `today and recent days are plain words`() {
        assertThat(BackupStatus.classify(20_000L, 20_000L).kind).isEqualTo(BackupStatus.Kind.TODAY)
        assertThat(BackupStatus.classify(19_998L, 20_000L)).isEqualTo(
            BackupStatus.Age(BackupStatus.Kind.DAYS, 2L),
        )
    }

    @Test
    fun `a week without backup is stale`() {
        val age = BackupStatus.classify(19_993L, 20_000L)
        assertThat(age.kind).isEqualTo(BackupStatus.Kind.STALE)
        assertThat(age.days).isEqualTo(7L)
    }

    @Test
    fun `suggested filename has master shape`() {
        // 2026-11-30 18:42 UTC — the formatter uses the phone's own zone, so assert the
        // invariant parts rather than the local clock's exact hour.
        val name = BackupStatus.suggestedFileName(1_765_619_220_000L)
        assertThat(name).startsWith("hisaab-backup-")
        assertThat(name).endsWith(".hisaabbkp")
        assertThat(name).matches(
            Regex("hisaab-backup-\\d{4}-\\d{2}-\\d{2}-\\d{4}\\.hisaabbkp").toPattern(),
        )
    }

    @Test
    fun `auto backup names are recognised`() {
        assertThat(isAutoBackupName("auto-2026-11-30.hisaabbkp")).isTrue()
        assertThat(isAutoBackupName("hisaab-backup-2026-11-30-1842.hisaabbkp")).isFalse()
    }
}
