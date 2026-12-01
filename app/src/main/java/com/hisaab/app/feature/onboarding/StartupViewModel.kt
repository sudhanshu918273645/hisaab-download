package com.hisaab.app.feature.onboarding

import androidx.lifecycle.ViewModel
import com.hisaab.app.data.repository.SettingRepository
import com.hisaab.app.data.repository.SettingsKeys
import com.hisaab.app.domain.model.OnboardingStep
import com.hisaab.app.domain.usecase.OnboardingFlow
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class StartupState(
    val introSeen: Boolean,
    val step: OnboardingStep,
    val onboardingStarted: Boolean,
)

/**
 * Single source of truth for first launch. Writes go straight to `app_settings`, so killing
 * the app mid-onboarding resumes on the same screen.
 */
@HiltViewModel
class StartupViewModel @Inject constructor(
    private val settings: SettingRepository,
) : ViewModel() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val _state = MutableStateFlow<StartupState?>(null)
    val state = _state.asStateFlow()

    init {
        reload()
    }

    fun reload() {
        scope.launch {
            val rawIntro = settings.get(SettingsKeys.INTRO_SEEN)
            val rawStep = settings.get(SettingsKeys.ONBOARDING_STEP)
            val rawStarted = settings.get(SettingsKeys.ONBOARDING_STARTED)
            _state.value = StartupState(
                introSeen = OnboardingFlow.hasSeenIntro(rawIntro),
                step = OnboardingFlow.restoreStep(rawStep),
                onboardingStarted = rawStarted == "true",
            )
        }
    }

    fun markIntroSeen() {
        scope.launch {
            settings.put(SettingsKeys.INTRO_SEEN, OnboardingFlow.serializeIntroSeen(true))
            reload()
        }
    }

    fun startOnboarding() {
        scope.launch {
            settings.put(SettingsKeys.ONBOARDING_STARTED, "true")
            settings.put(SettingsKeys.ONBOARDING_STEP, OnboardingFlow.serializeStep(OnboardingStep.LANGUAGE))
            reload()
        }
    }

    fun saveStep(step: OnboardingStep) {
        scope.launch {
            settings.put(SettingsKeys.ONBOARDING_STARTED, "true")
            settings.put(SettingsKeys.ONBOARDING_STEP, OnboardingFlow.serializeStep(step))
            reload()
        }
    }

    fun backToGetStarted() {
        scope.launch {
            settings.put(SettingsKeys.ONBOARDING_STARTED, "false")
            reload()
        }
    }

    fun completeOnboarding() = saveStep(OnboardingStep.DONE)

    override fun onCleared() {
        scope.cancel()
        super.onCleared()
    }
}
