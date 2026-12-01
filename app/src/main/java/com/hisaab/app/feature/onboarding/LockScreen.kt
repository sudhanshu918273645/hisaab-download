@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.hisaab.app.feature.onboarding

import android.os.Build
import android.os.SystemClock
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hisaab.app.R
import com.hisaab.app.core.ui.component.HisaabMark
import com.hisaab.app.core.ui.component.HisaabScaffold
import com.hisaab.app.core.ui.component.button.GhostButton
import com.hisaab.app.core.ui.component.button.PrimaryButton
import com.hisaab.app.core.ui.preview.HisaabPreviewSurface
import com.hisaab.app.core.ui.preview.PreviewHisaab
import com.hisaab.app.core.ui.theme.ButtonShape
import com.hisaab.app.core.ui.theme.ChipShape
import com.hisaab.app.core.ui.theme.Hisaab
import com.hisaab.app.core.ui.theme.HisaabPalette
import com.hisaab.app.core.ui.theme.LocalHisaabSpacing
import com.hisaab.app.core.ui.theme.LocalHisaabText
import com.hisaab.app.core.ui.theme.SheetShape
import com.hisaab.app.core.ui.theme.pressScale
import com.hisaab.app.core.ui.theme.rememberReduceMotion
import com.hisaab.app.data.repository.ShopRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Read-only shop name for the lock chip. LockViewModel and every lock policy stay untouched.
 */
@HiltViewModel
class LockShopNameViewModel @Inject constructor(
    private val shops: ShopRepository,
) : ViewModel() {
    private val _name = MutableStateFlow("")
    val name: StateFlow<String> = _name.asStateFlow()

    init {
        viewModelScope.launch {
            _name.value = runCatching { shops.get()?.name?.trim().orEmpty() }.getOrDefault("")
        }
    }
}

/** Shown on every launch after onboarding. Biometric is offered first, PIN always works. */
@Composable
fun LockScreen(onUnlocked: () -> Unit) {
    val viewModel: LockViewModel = viewModel()
    val shopViewModel: LockShopNameViewModel = viewModel()
    val config by viewModel.config.collectAsStateWithLifecycle()
    val lockout by viewModel.lockout.collectAsStateWithLifecycle()
    val shopName by shopViewModel.name.collectAsStateWithLifecycle()
    var digits by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf(false) }
    var errorSignal by remember { mutableIntStateOf(0) }
    var biometricTrigger by remember { mutableIntStateOf(0) }
    var showForgot by rememberSaveable { mutableStateOf(false) }
    var nowMs by remember { mutableStateOf(SystemClock.elapsedRealtime()) }
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val state = PinEntryState(digits)
    val current = config

    LaunchedEffect(lockout.lockedUntilElapsedMs) {
        val until = lockout.lockedUntilElapsedMs ?: return@LaunchedEffect
        while (nowMs < until) {
            delay(1_000L)
            nowMs = SystemClock.elapsedRealtime()
        }
    }

    if (current == null) {
        HisaabScaffold { innerPadding ->
            Column(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                CircularProgressIndicator()
            }
        }
        return
    }

    LaunchedEffect(current) {
        if (!LockGate.canVerify(current)) onUnlocked()
    }

    val biometricEnabled = current.biometricOptIn && current.biometricAvailable
    val autoPrompt = LockGate.shouldAutoPrompt(current)
    if (autoPrompt || biometricTrigger > 0) {
        BiometricPromptHost(trigger = biometricTrigger, onSuccess = onUnlocked)
    }

    HisaabScaffold { innerPadding ->
        LockView(
            digits = digits,
            error = error,
            errorSignal = errorSignal,
            lockout = lockout,
            nowMs = nowMs,
            biometricEnabled = biometricEnabled,
            shopName = shopName,
            onStateChange = { next ->
                digits = next.digits
                error = false
            },
            onUnlock = {
                val attempted = digits
                viewModel.verify(attempted) { ok ->
                    if (ok) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onUnlocked()
                    } else {
                        error = true
                        errorSignal += 1
                        haptic.performHapticFeedback(rejectFeedback())
                        // Let the filled dots finish their shake, then clear as before.
                        scope.launch {
                            delay(220L)
                            if (digits == attempted) digits = ""
                        }
                    }
                }
            },
            onForgot = { showForgot = true },
            onBiometric = { biometricTrigger += 1 },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        )
    }

    if (showForgot) {
        PinForgottenSheet(onDismiss = { showForgot = false })
    }
}

private fun rejectFeedback(): HapticFeedbackType =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        // This Compose artifact has no Reject constant; LongPress is the available reject cue.
        HapticFeedbackType.LongPress
    } else {
        HapticFeedbackType.LongPress
    }

/** Pure lock UI. Everything the ViewModel decides is passed in; previews call this directly. */
@Composable
private fun LockView(
    digits: String,
    error: Boolean,
    errorSignal: Int,
    lockout: LockoutState,
    nowMs: Long,
    biometricEnabled: Boolean,
    shopName: String,
    onStateChange: (PinEntryState) -> Unit,
    onUnlock: () -> Unit,
    onForgot: () -> Unit,
    onBiometric: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalHisaabSpacing.current
    val locked = !lockout.canAttempt(nowMs)
    val remainingMs = lockout.lockedUntilElapsedMs
        ?.minus(nowMs)
        ?.coerceAtLeast(0L)
        ?: 0L
    val seconds = lockout.remainingSeconds(nowMs)
    val attemptsLeft = (LockoutPolicy.MAX_ATTEMPTS - lockout.failedAttempts).coerceAtLeast(0)
    val state = PinEntryState(digits)

    Column(
        modifier = modifier
            .padding(horizontal = spacing.screenH)
            .widthIn(max = 560.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(spacing.l))

        // Mint offline pill — no RBI / bank-grade / SSL claim anywhere on this screen.
        Box(
            modifier = Modifier
                .clip(ChipShape)
                .background(Hisaab.colors.lenaSoft)
                .padding(horizontal = spacing.m, vertical = spacing.s),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = optionalStringResource(
                    name = "offline_pill",
                    fallbackRes = R.string.offline_note,
                ),
                style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 0.4.sp),
                color = Hisaab.colors.onLenaSoft,
                textAlign = TextAlign.Center,
            )
        }

        Spacer(modifier = Modifier.height(spacing.s))

        // Shop chip: name only. No MID / ID number is shown or stored on this screen.
        Box(
            modifier = Modifier
                .clip(ChipShape)
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, ChipShape)
                .padding(horizontal = spacing.m, vertical = spacing.s),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(spacing.s),
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(Hisaab.colors.lena),
                )
                Text(
                    text = shopName.ifBlank { stringResource(R.string.app_name) },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                )
            }
        }

        Spacer(modifier = Modifier.height(spacing.x3))

        LockHero()
        Spacer(modifier = Modifier.height(spacing.m))
        Text(
            text = optionalStringResource(
                name = "lock_title_stitch",
                fallbackRes = R.string.lock_title,
            ),
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(spacing.xs))
        Text(
            text = optionalStringResource(
                name = "lock_helper",
                fallbackRes = R.string.lock_body,
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(spacing.xl))
        if (locked) {
            LockoutRing(
                seconds = seconds,
                progress = remainingMs.toFloat() / LockoutPolicy.LOCKOUT_MS.toFloat(),
                label = optionalStringResource(
                    name = "pin_locked",
                    fallbackRes = R.string.lock_locked,
                    seconds,
                ),
                modifier = Modifier.testTag("lock_countdown"),
            )
        } else if (error) {
            Text(
                text = optionalStringResource(
                    name = "pin_wrong",
                    fallbackRes = R.string.lock_error,
                    attemptsLeft,
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center,
                modifier = Modifier.testTag("lock_pin_error"),
            )
        }

        Spacer(modifier = Modifier.height(spacing.xl))
        CompositionLocalProvider(
            LocalPinPadEnvironment provides PinPadEnvironment(
                errorSignal = errorSignal,
                enabled = !locked,
                onBiometric = if (biometricEnabled) onBiometric else null,
            ),
        ) {
            PinPad(state = state, onStateChange = onStateChange)
        }

        Spacer(modifier = Modifier.height(spacing.xl))
        // Stitch CTA: deep emerald #004D40 (existing token) with a white label. The shared
        // PrimaryButton paints with colorScheme.primary (#00796B), so this one uses Button
        // directly while keeping the same height, press scale, haptic and disabled treatment.
        val unlockInteraction = remember { MutableInteractionSource() }
        val unlockHaptic = LocalHapticFeedback.current
        Button(
            onClick = {
                unlockHaptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onUnlock()
            },
            enabled = state.isSubmittable && !locked,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = spacing.button)
                .pressScale(unlockInteraction)
                .testTag("lock_unlock"),
            shape = ButtonShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = HisaabPalette.PeacockDeep,
                contentColor = Color.White,
                disabledContainerColor = HisaabPalette.PeacockDeep.copy(alpha = 0.38f),
                disabledContentColor = Color.White.copy(alpha = 0.38f),
            ),
            contentPadding = PaddingValues(horizontal = spacing.xl, vertical = spacing.s),
            interactionSource = unlockInteraction,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(spacing.s),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = optionalStringResource(
                        name = "action_unlock",
                        fallbackRes = R.string.action_unlock,
                    ),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                )
            }
        }

        Spacer(modifier = Modifier.height(spacing.s))
        GhostButton(
            text = optionalStringResource(
                name = "lock_forgot_pin_cta",
                fallbackRes = R.string.lock_forgot_pin,
            ),
            onClick = onForgot,
            modifier = Modifier.testTag("lock_forgot_pin"),
        )

        Spacer(modifier = Modifier.height(spacing.s))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(12.dp),
            )
            Spacer(modifier = Modifier.width(spacing.xs))
            Text(
                text = optionalStringResource(
                    name = "lock_footer_note",
                    fallbackRes = R.string.offline_note,
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
        Spacer(modifier = Modifier.height(spacing.l))
    }
}

/** Reduced motion replaces the ring with the same plain sentence. */
@Composable
private fun LockoutRing(
    seconds: Long,
    progress: Float,
    label: String,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalHisaabSpacing.current
    val reduceMotion = rememberReduceMotion()
    val trackColor = MaterialTheme.colorScheme.outlineVariant
    val progressColor = MaterialTheme.colorScheme.primary
    if (reduceMotion) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center,
            modifier = modifier,
        )
        return
    }
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing.s),
    ) {
        Box(modifier = Modifier.size(72.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val stroke = 4.dp.toPx()
                val inset = Offset(stroke / 2f, stroke / 2f)
                val arcSize = Size(size.width - stroke, size.height - stroke)
                drawArc(
                    color = trackColor,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = inset,
                    size = arcSize,
                    style = Stroke(width = stroke),
                )
                drawArc(
                    color = progressColor,
                    startAngle = -90f,
                    sweepAngle = 360f * progress.coerceIn(0f, 1f),
                    useCenter = false,
                    topLeft = inset,
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
            }
            Text(
                text = seconds.toString(),
                style = LocalHisaabText.current.numpadAmount.copy(
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

/** PIN-forgotten information only: no reset, no recovery claim, no way past the lock. */
@Composable
private fun PinForgottenSheet(onDismiss: () -> Unit) {
    val spacing = LocalHisaabSpacing.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        shape = SheetShape,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = spacing.xl, vertical = spacing.l)
                .padding(bottom = spacing.x3),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp, 4.dp)
                    .clip(CircleShape)
                    .background(Hisaab.colors.outlineStrong),
            )
            Spacer(modifier = Modifier.height(spacing.l))
            Text(
                text = stringResource(R.string.lock_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(spacing.s))
            Text(
                text = optionalStringResource(
                    name = "pin_warning",
                    fallbackRes = R.string.lock_body,
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(spacing.xl))
            PrimaryButton(text = stringResource(R.string.action_done), onClick = onDismiss)
        }
    }
}

/** One-shot BiometricPrompt. Auto-prompt on resume; the PIN key can request it again. */
@Composable
private fun BiometricPromptHost(trigger: Int, onSuccess: () -> Unit) {
    val context = LocalContext.current
    val activity = context as? FragmentActivity ?: return
    val success = rememberUpdatedState(onSuccess)
    val executor = remember(activity) { ContextCompat.getMainExecutor(activity) }

    LaunchedEffect(trigger) {
        val callback = object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                success.value()
            }
        }
        val prompt = BiometricPrompt(activity, executor, callback)
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle(context.getString(R.string.lock_title))
            .setSubtitle(context.getString(R.string.lock_body))
            .setNegativeButtonText(context.getString(R.string.action_use_pin))
            .build()
        prompt.authenticate(info)
    }
}

/** Stitch brand slot: the shield + ₹ + amber spark mark on a soft mint circle. */
@Composable
private fun LockHero(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(112.dp)
            .clip(CircleShape)
            .background(Hisaab.colors.lenaSoft)
            .testTag("lock_hero"),
        contentAlignment = Alignment.Center,
    ) {
        HisaabMark(size = 96.dp)
    }
}

@PreviewHisaab
@Composable
private fun LockScreenPreview() = HisaabPreviewSurface {
    LockView(
        digits = "12",
        error = false,
        errorSignal = 0,
        lockout = LockoutState(failedAttempts = 2),
        nowMs = 1_000L,
        biometricEnabled = true,
        shopName = "Sharma Electronics",
        onStateChange = {},
        onUnlock = {},
        onForgot = {},
        onBiometric = {},
    )
}

@PreviewHisaab
@Composable
private fun LockScreenLockoutPreview() = HisaabPreviewSurface {
    LockView(
        digits = "",
        error = true,
        errorSignal = 1,
        lockout = LockoutState(failedAttempts = 5, lockedUntilElapsedMs = 30_000L),
        nowMs = 3_000L,
        biometricEnabled = false,
        shopName = "Sharma Electronics",
        onStateChange = {},
        onUnlock = {},
        onForgot = {},
        onBiometric = {},
    )
}
