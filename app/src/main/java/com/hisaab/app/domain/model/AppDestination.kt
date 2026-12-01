package com.hisaab.app.domain.model

/** Top-level destinations after the splash. Kept as an enum so routing is unit-testable. */
enum class AppDestination { INTRO, GET_STARTED, ONBOARDING, DASHBOARD }

/** The three onboarding screens plus the terminal state. Persisted by name, never by ordinal. */
enum class OnboardingStep { LANGUAGE, SHOP, PIN, DONE }
