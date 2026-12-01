package com.hisaab.app.domain.usecase

import com.google.common.truth.Truth.assertThat
import com.hisaab.app.domain.model.AppDestination
import com.hisaab.app.domain.model.OnboardingStep
import org.junit.Test

/**
 * Fresh install, resume-after-kill, and "intro only once" are the three first-launch states
 * that must never regress. All logic is pure so it runs without a device.
 */
class OnboardingFlowTest {

    @Test
    fun `fresh install starts at language and has not seen the intro`() {
        assertThat(OnboardingFlow.restoreStep(null)).isEqualTo(OnboardingStep.LANGUAGE)
        assertThat(OnboardingFlow.hasSeenIntro(null)).isFalse()
    }

    @Test
    fun `empty or corrupt saved step restarts at language`() {
        assertThat(OnboardingFlow.restoreStep("")).isEqualTo(OnboardingStep.LANGUAGE)
        assertThat(OnboardingFlow.restoreStep("NONSENSE")).isEqualTo(OnboardingStep.LANGUAGE)
        assertThat(OnboardingFlow.restoreStep("shop")).isEqualTo(OnboardingStep.LANGUAGE)
    }

    @Test
    fun `saved step resumes exactly where the user left off`() {
        assertThat(OnboardingFlow.restoreStep("SHOP")).isEqualTo(OnboardingStep.SHOP)
        assertThat(OnboardingFlow.restoreStep("PIN")).isEqualTo(OnboardingStep.PIN)
        assertThat(OnboardingFlow.restoreStep("DONE")).isEqualTo(OnboardingStep.DONE)
    }

    @Test
    fun `step serialises and restores without losing information`() {
        OnboardingStep.entries.forEach { step ->
            assertThat(OnboardingFlow.restoreStep(OnboardingFlow.serializeStep(step))).isEqualTo(step)
        }
    }

    @Test
    fun `forward flow is language then shop then pin then done`() {
        assertThat(OnboardingFlow.next(OnboardingStep.LANGUAGE)).isEqualTo(OnboardingStep.SHOP)
        assertThat(OnboardingFlow.next(OnboardingStep.SHOP)).isEqualTo(OnboardingStep.PIN)
        assertThat(OnboardingFlow.next(OnboardingStep.PIN)).isEqualTo(OnboardingStep.DONE)
        assertThat(OnboardingFlow.next(OnboardingStep.DONE)).isEqualTo(OnboardingStep.DONE)
    }

    @Test
    fun `back flow never goes before language`() {
        assertThat(OnboardingFlow.previous(OnboardingStep.PIN)).isEqualTo(OnboardingStep.SHOP)
        assertThat(OnboardingFlow.previous(OnboardingStep.SHOP)).isEqualTo(OnboardingStep.LANGUAGE)
        assertThat(OnboardingFlow.previous(OnboardingStep.LANGUAGE)).isEqualTo(OnboardingStep.LANGUAGE)
    }

    @Test
    fun `intro flag is true only for the exact serialized value`() {
        assertThat(OnboardingFlow.hasSeenIntro(OnboardingFlow.serializeIntroSeen(true))).isTrue()
        assertThat(OnboardingFlow.hasSeenIntro(OnboardingFlow.serializeIntroSeen(false))).isFalse()
        assertThat(OnboardingFlow.hasSeenIntro("TRUE")).isFalse()
        assertThat(OnboardingFlow.hasSeenIntro("yes")).isFalse()
    }

    @Test
    fun `app start routing prefers intro then onboarding then dashboard`() {
        assertThat(
            OnboardingFlow.startDestination(false, OnboardingStep.LANGUAGE, false),
        ).isEqualTo(AppDestination.INTRO)
        assertThat(
            OnboardingFlow.startDestination(true, OnboardingStep.LANGUAGE, false),
        ).isEqualTo(AppDestination.GET_STARTED)
        assertThat(
            OnboardingFlow.startDestination(true, OnboardingStep.SHOP, true),
        ).isEqualTo(AppDestination.ONBOARDING)
        assertThat(
            OnboardingFlow.startDestination(true, OnboardingStep.DONE, true),
        ).isEqualTo(AppDestination.DASHBOARD)
    }

    @Test
    fun `killing the app mid onboarding resumes on the saved step`() {
        val raw = OnboardingFlow.serializeStep(OnboardingStep.PIN)
        assertThat(
            OnboardingFlow.startDestination(
                introSeen = true,
                step = OnboardingFlow.restoreStep(raw),
                onboardingStarted = true,
            ),
        ).isEqualTo(AppDestination.ONBOARDING)
    }

    @Test
    fun `skipping the intro still marks it seen`() {
        // The UI writes this before navigating; a second launch must skip the intro.
        val serialized = OnboardingFlow.serializeIntroSeen(true)
        assertThat(OnboardingFlow.hasSeenIntro(serialized)).isTrue()
    }
}
