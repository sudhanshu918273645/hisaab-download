package com.hisaab.app.feature.onboarding

import android.content.Context
import android.content.res.Configuration
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusEvent
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hisaab.app.R
import com.hisaab.app.core.security.BiometricAvailability
import com.hisaab.app.core.security.PinHasher
import com.hisaab.app.core.ui.component.HisaabTextField
import com.hisaab.app.core.ui.component.PrimaryButton
import com.hisaab.app.core.ui.component.safeContentPadding
import com.hisaab.app.core.ui.preview.HisaabPreviewSurface
import com.hisaab.app.core.ui.preview.PreviewHisaab
import com.hisaab.app.core.ui.theme.CardShape
import com.hisaab.app.core.ui.theme.FullShape
import com.hisaab.app.core.ui.theme.Hisaab
import com.hisaab.app.core.ui.theme.HisaabMotion
import com.hisaab.app.core.ui.theme.HisaabTheme
import com.hisaab.app.core.ui.theme.LocalHisaabMotion
import com.hisaab.app.core.ui.theme.LocalHisaabSpacing
import com.hisaab.app.core.ui.theme.orSnap
import com.hisaab.app.core.ui.theme.pressScale
import com.hisaab.app.core.ui.theme.rememberReduceMotion
import com.hisaab.app.core.util.LanguagePreference
import com.hisaab.app.domain.model.OnboardingStep
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

/** Three steps, one job each. Persistence goes through the existing ViewModel; this is UI only. */
@Composable
fun OnboardingScreen(
    step: OnboardingStep,
    onBack: () -> Unit,
    onNext: (OnboardingStep) -> Unit,
    onFinish: () -> Unit,
) {
    val viewModel: OnboardingViewModel = viewModel()
    OnboardingFrame(
        step = step,
        onBack = onBack,
        onNext = onNext,
        onFinish = onFinish,
        onLanguageSave = viewModel::saveLanguage,
        onShopSave = viewModel::saveShop,
        onPinSave = viewModel::savePin,
    )
}

@Composable
internal fun OnboardingFrame(
    step: OnboardingStep,
    onBack: () -> Unit,
    onNext: (OnboardingStep) -> Unit,
    onFinish: () -> Unit,
    onLanguageSave: (String) -> Unit,
    onShopSave: (String, String, String) -> Unit,
    onPinSave: (String, Boolean) -> Unit,
) {
    val activityContext = LocalContext.current
    val reduce = rememberReduceMotion()
    val motion = LocalHisaabMotion.current
    val spacing = LocalHisaabSpacing.current
    val haptic = LocalHapticFeedback.current
    val biometricAvailable = remember(activityContext) {
        BiometricAvailability.isAvailable(activityContext)
    }

    // Form state is saved so a language switch (activity recreate) or rotation keeps it.
    var language by rememberSaveable { mutableStateOf(LanguagePreference.get(activityContext)) }
    var shopName by rememberSaveable { mutableStateOf("") }
    var ownerName by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var pinDigits by rememberSaveable { mutableStateOf("") }
    var firstPin by rememberSaveable { mutableStateOf("") }
    var pinPhase by rememberSaveable { mutableIntStateOf(0) } // 0 choose, 1 confirm
    var biometricOptIn by rememberSaveable { mutableStateOf(false) }
    var pinMismatch by remember { mutableStateOf(false) }

    val localizedContext = remember(language) { activityContext.withLanguage(language) }
    val localizedConfig = remember(language) {
        Configuration(activityContext.resources.configuration).apply { setLocale(Locale(language)) }
    }

    fun submitPin(pin: String, confirm: String) {
        if (PinSetup.confirmMatches(pin, confirm)) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            onPinSave(pin, biometricOptIn && biometricAvailable)
            onFinish()
        } else {
            // Keep the digits so the user can backspace instead of retyping the PIN.
            pinMismatch = true
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    fun onPinDigits(next: String) {
        pinDigits = next
        if (pinPhase == 1 && next.length == PinHasher.PIN_LENGTH) submitPin(firstPin, next)
    }

    val shopValid = shopName.isNotBlank() && ownerName.isNotBlank() &&
        (phone.isBlank() || (phone.length == 10 && phone.all { it.isDigit() }))

    CompositionLocalProvider(
        LocalContext provides localizedContext,
        LocalConfiguration provides localizedConfig,
    ) {
        // Re-apply the theme inside the locale scope so Hindi line height follows instantly.
        HisaabTheme {
            Crossfade(
                targetState = language,
                animationSpec = if (reduce) snap() else tween(motion.fadeMs),
                label = "onboarding-locale",
            ) {
                val contentIndex = stepIndex(step)
                val previousIndex = remember { mutableIntStateOf(contentIndex) }
                val distance = with(LocalDensity.current) { spacing.x4.toPx() }
                val slide = remember { Animatable(distance) }
                val fade = remember { Animatable(0f) }
                val stepSpec = if (reduce) snap<Float>() else tween<Float>(
                    durationMillis = HisaabMotion.screenMs,
                    easing = HisaabMotion.standardEasing,
                )

                LaunchedEffect(step) {
                    val direction = if (contentIndex >= previousIndex.intValue) 1f else -1f
                    previousIndex.intValue = contentIndex
                    if (reduce) {
                        slide.snapTo(0f)
                        fade.snapTo(1f)
                    } else {
                        slide.snapTo(distance * direction)
                        fade.snapTo(0f)
                        launch { slide.animateTo(0f, stepSpec) }
                        launch { fade.animateTo(1f, stepSpec) }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .safeContentPadding()
                        .padding(horizontal = spacing.screenH),
                ) {
                    StepHeader(step = step, onBack = onBack)
                    Spacer(modifier = Modifier.height(spacing.l))

                    key(step) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                                .graphicsLayer {
                                    translationX = slide.value
                                    alpha = fade.value
                                },
                        ) {
                            StepTitle(step = step)
                            Spacer(modifier = Modifier.height(spacing.x3))

                            when (step) {
                                OnboardingStep.LANGUAGE -> LanguageStep(
                                    selected = language,
                                    onSelect = { code ->
                                        language = code
                                        onLanguageSave(code)
                                    },
                                )

                                OnboardingStep.SHOP -> ShopStep(
                                    shopName = shopName,
                                    ownerName = ownerName,
                                    phone = phone,
                                    onShopName = { shopName = it },
                                    onOwnerName = { ownerName = it },
                                    onPhone = { phone = it },
                                )

                                OnboardingStep.PIN -> PinStep(
                                    digits = pinDigits,
                                    phase = pinPhase,
                                    optIn = biometricOptIn,
                                    biometricAvailable = biometricAvailable,
                                    mismatch = pinMismatch,
                                    onDigits = ::onPinDigits,
                                    onOptIn = { biometricOptIn = it },
                                    onMismatchConsumed = { pinMismatch = false },
                                )

                                OnboardingStep.DONE -> Unit
                            }
                        }
                    }

                    // The one primary action stays above the IME.
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .imePadding()
                            .padding(bottom = spacing.l),
                    ) {
                        val label = when (step) {
                            OnboardingStep.PIN -> stringResource(
                                if (pinPhase == 0) R.string.action_continue else R.string.action_set_pin,
                            )
                            else -> stringResource(R.string.action_continue)
                        }
                        val enabled = when (step) {
                            OnboardingStep.SHOP -> shopValid
                            OnboardingStep.PIN -> PinEntryState(pinDigits).isSubmittable
                            else -> true
                        }
                        PrimaryButton(
                            text = label,
                            onClick = {
                                when (step) {
                                    OnboardingStep.LANGUAGE -> onNext(OnboardingStep.SHOP)
                                    OnboardingStep.SHOP -> {
                                        onShopSave(shopName, ownerName, phone)
                                        onNext(OnboardingStep.PIN)
                                    }
                                    OnboardingStep.PIN -> {
                                        if (pinPhase == 0) {
                                            firstPin = pinDigits
                                            pinDigits = ""
                                            pinPhase = 1
                                        } else {
                                            submitPin(firstPin, pinDigits)
                                        }
                                    }
                                    OnboardingStep.DONE -> Unit
                                }
                            },
                            enabled = enabled,
                        )
                    }
                }
            }
        }
    }
}

private fun stepIndex(step: OnboardingStep): Int = when (step) {
    OnboardingStep.LANGUAGE -> 0
    OnboardingStep.SHOP -> 1
    OnboardingStep.PIN, OnboardingStep.DONE -> 2
}

@Composable
private fun StepHeader(step: OnboardingStep, onBack: () -> Unit) {
    val spacing = LocalHisaabSpacing.current
    val backLabel = stringResource(R.string.action_back)
    Row(
        modifier = Modifier.fillMaxWidth().height(spacing.touch),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(modifier = Modifier.size(spacing.touch)) {
            if (step != OnboardingStep.LANGUAGE) {
                val interaction = remember { MutableInteractionSource() }
                Surface(
                    onClick = onBack,
                    shape = CircleShape,
                    color = androidx.compose.ui.graphics.Color.Transparent,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    interactionSource = interaction,
                    modifier = Modifier
                        .size(spacing.touch)
                        .pressScale(interaction)
                        .semantics {
                            role = Role.Button
                            contentDescription = backLabel
                        },
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null)
                    }
                }
            }
        }
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
            ProgressDots(step = step)
        }
        Box(modifier = Modifier.size(spacing.touch))
    }
}

/** Active pill is 24x8, inactive 8x8; only the width moves, with the spatial spring. */
@Composable
private fun ProgressDots(step: OnboardingStep) {
    val spacing = LocalHisaabSpacing.current
    val motion = LocalHisaabMotion.current
    val reduce = rememberReduceMotion()
    val current = stepIndex(step)
    Row(
        horizontalArrangement = Arrangement.spacedBy(spacing.s),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(3) { index ->
            val active by animateFloatAsState(
                targetValue = if (index == current) 1f else 0f,
                animationSpec = motion.spatial.orSnap(reduce),
                label = "progress-dot-$index",
            )
            Box(
                modifier = Modifier
                    .height(spacing.s)
                    .width((8f + 16f * active).dp)
                    .background(
                        if (active > 0.5f) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outlineVariant,
                        FullShape,
                    ),
            )
        }
    }
}

@Composable
private fun StepTitle(step: OnboardingStep) {
    val spacing = LocalHisaabSpacing.current
    val title = stringResource(
        when (step) {
            OnboardingStep.LANGUAGE -> R.string.onboarding_language_title
            OnboardingStep.SHOP -> R.string.onboarding_shop_title
            OnboardingStep.PIN -> R.string.onboarding_pin_title
            OnboardingStep.DONE -> R.string.onboarding_language_title
        },
    )
    val helper = stringResource(
        when (step) {
            OnboardingStep.LANGUAGE -> R.string.onboarding_language_body
            OnboardingStep.SHOP -> R.string.onboarding_shop_body
            OnboardingStep.PIN -> R.string.onboarding_pin_body
            OnboardingStep.DONE -> R.string.onboarding_language_body
        },
    )
    Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
    )
    Text(
        text = helper,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        maxLines = 2,
        modifier = Modifier.fillMaxWidth().padding(top = spacing.xs),
    )
}

@Composable
private fun LanguageStep(selected: String, onSelect: (String) -> Unit) {
    val spacing = LocalHisaabSpacing.current
    val nativeHindi = copyWithKey(
        key = "language_hindi_native",
        fallbackRes = R.string.language_hindi,
        preview = "हिन्दी",
    )
    val hindiSample = copyWithKey(
        key = "bhasha_sample_hi",
        fallbackRes = R.string.onboarding_language_body,
        preview = "Aaj ka hisaab",
    )
    val englishSample = copyWithKey(
        key = "bhasha_sample_en",
        fallbackRes = R.string.onboarding_language_body,
        preview = "Today's ledger",
    )
    val options = listOf(
        Triple("hi", nativeHindi, hindiSample),
        Triple("en", stringResource(R.string.language_english), englishSample),
    )

    Column(verticalArrangement = Arrangement.spacedBy(spacing.m)) {
        options.forEach { (code, label, sample) ->
            val isSelected = code == selected
            val interaction = remember { MutableInteractionSource() }
            Surface(
                onClick = { onSelect(code) },
                shape = CardShape,
                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surface,
                contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                else MaterialTheme.colorScheme.onSurface,
                border = BorderStroke(
                    width = if (isSelected) 2.dp else 1.dp,
                    color = if (isSelected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.outlineVariant,
                ),
                interactionSource = interaction,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 88.dp)
                    .pressScale(interaction)
                    .semantics { role = Role.RadioButton },
            ) {
                Row(
                    modifier = Modifier.padding(spacing.l),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = label, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = sample,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = spacing.xs),
                        )
                    }
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(spacing.x3),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ShopStep(
    shopName: String,
    ownerName: String,
    phone: String,
    onShopName: (String) -> Unit,
    onOwnerName: (String) -> Unit,
    onPhone: (String) -> Unit,
) {
    val spacing = LocalHisaabSpacing.current
    val privacy = copyWithKey(
        key = "offline_note",
        fallbackRes = R.string.onboarding_shop_body,
        preview = "Ye sirf aapke phone me rehta hai",
    )
    val shopLabel = stringResource(R.string.field_shop_name)
    val ownerLabel = stringResource(R.string.field_owner_name)
    val phoneLabel = stringResource(R.string.field_phone)

    Column(verticalArrangement = Arrangement.spacedBy(spacing.m)) {
        ValidatedField(
            value = shopName,
            onValueChange = onShopName,
            label = shopLabel,
            errorText = shopLabel,
            imeAction = ImeAction.Next,
        )
        ValidatedField(
            value = ownerName,
            onValueChange = onOwnerName,
            label = ownerLabel,
            errorText = ownerLabel,
            imeAction = ImeAction.Next,
        )
        ValidatedField(
            value = phone,
            onValueChange = onPhone,
            label = phoneLabel,
            errorText = stringResource(R.string.phone_invalid),
            phone = true,
            optional = true,
            imeAction = ImeAction.Done,
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.s),
            modifier = Modifier.padding(top = spacing.xs),
        ) {
            Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = privacy,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** Error appears only after the field has been visited and then left, per spec §10.4. */
@Composable
private fun ValidatedField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    errorText: String,
    modifier: Modifier = Modifier,
    phone: Boolean = false,
    optional: Boolean = false,
    imeAction: ImeAction = ImeAction.Done,
) {
    var touched by rememberSaveable { mutableStateOf(false) }
    var hadFocus by remember { mutableStateOf(false) }
    val valid = when {
        phone && optional -> value.isBlank() || (value.length == 10 && value.all { it.isDigit() })
        phone -> value.length == 10 && value.all { it.isDigit() }
        else -> value.isNotBlank()
    }

    Box(
        modifier = modifier.onFocusEvent { state ->
            if (state.hasFocus) hadFocus = true
            else if (hadFocus) touched = true
        },
    ) {
        HisaabTextField(
            value = value,
            onValueChange = onValueChange,
            label = label,
            phone = phone,
            error = if (touched && !valid) errorText else null,
            keyboardOptions = if (phone) {
                KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Phone, imeAction = imeAction)
            } else {
                KeyboardOptions(
                    capitalization = androidx.compose.ui.text.input.KeyboardCapitalization.Words,
                    imeAction = imeAction,
                )
            },
            imeAction = imeAction,
        )
    }
}

@Composable
private fun PinStep(
    digits: String,
    phase: Int,
    optIn: Boolean,
    biometricAvailable: Boolean,
    mismatch: Boolean,
    onDigits: (String) -> Unit,
    onOptIn: (Boolean) -> Unit,
    onMismatchConsumed: () -> Unit,
) {
    val spacing = LocalHisaabSpacing.current
    val colors = Hisaab.colors
    val reduce = rememberReduceMotion()
    val motion = LocalHisaabMotion.current
    val warning = copyWithKey(
        key = "pin_warning",
        fallbackRes = R.string.onboarding_pin_body,
        preview = "PIN bhool gaye to data wapas nahi aayega",
    )
    val shake = remember { Animatable(0f) }

    LaunchedEffect(mismatch) {
        if (mismatch) {
            if (!reduce) {
                shake.animateTo(8f, motion.spatial)
                shake.animateTo(-8f, motion.spatial)
                shake.animateTo(0f, motion.spatial)
            } else {
                shake.snapTo(0f)
            }
            delay(1600)
            onMismatchConsumed()
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(spacing.m)) {
        Text(
            text = stringResource(if (phase == 0) R.string.field_pin else R.string.field_pin_confirm),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )

        Box(modifier = Modifier.graphicsLayer { translationX = shake.value }) {
            PinPad(state = PinEntryState(digits), onStateChange = { onDigits(it.digits) })
        }

        if (mismatch) {
            Text(
                text = stringResource(R.string.pin_mismatch),
                style = MaterialTheme.typography.bodySmall,
                color = colors.dena,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        if (biometricAvailable) {
            Row(
                modifier = Modifier.fillMaxWidth().heightIn(min = spacing.touch),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.biometric_opt_in),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = stringResource(R.string.biometric_opt_in_body),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(checked = optIn, onCheckedChange = onOptIn)
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.s),
        ) {
            Icon(
                imageVector = Icons.Rounded.WarningAmber,
                contentDescription = null,
                tint = colors.overdue,
                modifier = Modifier.size(spacing.l),
            )
            Text(
                text = warning,
                style = MaterialTheme.typography.bodySmall,
                color = colors.overdue,
            )
        }
    }
}

/** See IntroScreen.copyWithKey — new copy is reported, not written into strings.xml here. */
@Composable
private fun copyWithKey(key: String, fallbackRes: Int, preview: String): String {
    val context = LocalContext.current
    val inspecting = LocalInspectionMode.current
    val id = remember(context, key) {
        if (inspecting) 0 else context.resources.getIdentifier(key, "string", context.packageName)
    }
    return when {
        inspecting -> preview
        id != 0 -> stringResource(id)
        else -> stringResource(fallbackRes)
    }
}

private fun Context.withLanguage(language: String): Context {
    val config = Configuration(resources.configuration)
    config.setLocale(Locale(language))
    return createConfigurationContext(config)
}

@Composable
private fun StepPreview(step: OnboardingStep) = HisaabPreviewSurface {
    OnboardingFrame(
        step = step,
        onBack = {},
        onNext = {},
        onFinish = {},
        onLanguageSave = {},
        onShopSave = { _, _, _ -> },
        onPinSave = { _, _ -> },
    )
}

@PreviewHisaab
@Composable
private fun OnboardingScreenPreview() = StepPreview(OnboardingStep.LANGUAGE)

@PreviewHisaab
@Composable
private fun OnboardingShopPreview() = StepPreview(OnboardingStep.SHOP)

@PreviewHisaab
@Composable
private fun OnboardingPinPreview() = StepPreview(OnboardingStep.PIN)
