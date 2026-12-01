package com.hisaab.app.core.update

import com.google.common.truth.Truth.assertThat
import org.junit.Test

/**
 * The update dialog decides everything from this comparison. A false positive would nag
 * every user; a false negative would leave them on an old build forever.
 */
class UpdateCheckerTest {

    @Test
    fun `patch bump is newer`() {
        assertThat(UpdateChecker.isNewer("1.0.1", "1.0.0")).isTrue()
    }

    @Test
    fun `same version is not newer`() {
        assertThat(UpdateChecker.isNewer("1.0.0", "1.0.0")).isFalse()
    }

    @Test
    fun `older version is not newer`() {
        assertThat(UpdateChecker.isNewer("1.0.0", "1.0.1")).isFalse()
    }

    @Test
    fun `minor and major bumps beat lower parts`() {
        assertThat(UpdateChecker.isNewer("1.10.0", "1.9.9")).isTrue()
        assertThat(UpdateChecker.isNewer("2.0.0", "1.99.99")).isTrue()
    }

    @Test
    fun `missing parts count as zero`() {
        assertThat(UpdateChecker.isNewer("1.1", "1.0.9")).isTrue()
        assertThat(UpdateChecker.isNewer("1.0", "1.0.0")).isFalse()
    }

    @Test
    fun `unreadable version never claims an update`() {
        assertThat(UpdateChecker.isNewer("latest", "1.0.0")).isFalse()
    }
}
