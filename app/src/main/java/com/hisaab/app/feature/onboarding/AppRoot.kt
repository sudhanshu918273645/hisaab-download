package com.hisaab.app.feature.onboarding

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hisaab.app.domain.model.AppDestination
import com.hisaab.app.domain.model.OnboardingStep
import com.hisaab.app.domain.usecase.OnboardingFlow
import com.hisaab.app.feature.navigation.AppNavigation

/**
 * Top-level router. Splash always runs first (<650 ms); after that the destination comes from
 * persisted settings, so a kill mid-onboarding resumes on the same screen.
 */
@Composable
fun AppRoot() {
    val viewModel: StartupViewModel = viewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()
    var splashDone by remember { mutableStateOf(false) }
    var unlocked by remember { mutableStateOf(false) }
    var justOnboarded by remember { mutableStateOf(false) }
    val relockRequired by AppSession.relockRequired.collectAsStateWithLifecycle()

    LaunchedEffect(relockRequired) {
        if (relockRequired) {
            unlocked = false
            AppSession.markUnlocked()
        }
    }

    val snapshot = state
    if (!splashDone || snapshot == null) {
        SplashScreen(onFinished = { splashDone = true })
        return
    }

    val current = snapshot
    val destination = OnboardingFlow.startDestination(
        introSeen = current.introSeen,
        step = current.step,
        onboardingStarted = current.onboardingStarted,
    )

    when (destination) {
        AppDestination.INTRO -> IntroScreen(onDone = viewModel::markIntroSeen)

        AppDestination.GET_STARTED -> GetStartedScreen(
            onStart = viewModel::startOnboarding,
            onRestore = { /* Step 11: SAF restore */ },
        )

        AppDestination.ONBOARDING -> OnboardingScreen(
            step = current.step,
            onBack = {
                if (current.step == OnboardingStep.LANGUAGE) {
                    viewModel.backToGetStarted()
                } else {
                    viewModel.saveStep(OnboardingFlow.previous(current.step))
                }
            },
            onNext = { step -> viewModel.saveStep(step) },
            onFinish = {
                justOnboarded = true
                unlocked = true
                viewModel.completeOnboarding()
            },
        )

        AppDestination.DASHBOARD -> {
            val session = SessionLockState(
                onboardingDone = current.step == OnboardingStep.DONE,
                justOnboardedThisSession = justOnboarded,
            )
            if (!session.shouldLock || unlocked) {
                AppNavigation()
            } else {
                LockScreen(
                    onUnlocked = {
                        unlocked = true
                        AppSession.markUnlocked()
                    },
                )
            }
        }
    }
}
