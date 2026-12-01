package com.hisaab.app.domain.usecase

import com.hisaab.app.domain.model.AppDestination
import com.hisaab.app.domain.model.OnboardingStep

/**
 * Pure state machine for first launch and resume-after-kill.
 *
 * Every value is stored as a string in `app_settings`. Unknown or empty values fall back to a
 * safe start instead of crashing — a shopkeeper must never be locked out by a corrupt setting.
 */
object OnboardingFlow {

    fun restoreStep(raw: String?): OnboardingStep =
        raw?.let { runCatching { OnboardingStep.valueOf(it) }.getOrNull() }
            ?: OnboardingStep.LANGUAGE

    fun serializeStep(step: OnboardingStep): String = step.name

    fun hasSeenIntro(raw: String?): Boolean = raw == "true"

    fun serializeIntroSeen(seen: Boolean): String = seen.toString()

    fun next(step: OnboardingStep): OnboardingStep = when (step) {
        OnboardingStep.LANGUAGE -> OnboardingStep.SHOP
        OnboardingStep.SHOP -> OnboardingStep.PIN
        OnboardingStep.PIN, OnboardingStep.DONE -> OnboardingStep.DONE
    }

    fun previous(step: OnboardingStep): OnboardingStep = when (step) {
        OnboardingStep.LANGUAGE, OnboardingStep.SHOP -> OnboardingStep.LANGUAGE
        OnboardingStep.PIN -> OnboardingStep.SHOP
        OnboardingStep.DONE -> OnboardingStep.PIN
    }

    /** Splash is always shown; this decides what comes after it. */
    fun startDestination(
        introSeen: Boolean,
        step: OnboardingStep,
        onboardingStarted: Boolean,
    ): AppDestination = when {
        !introSeen -> AppDestination.INTRO
        step == OnboardingStep.DONE -> AppDestination.DASHBOARD
        onboardingStarted -> AppDestination.ONBOARDING
        else -> AppDestination.GET_STARTED
    }
}
