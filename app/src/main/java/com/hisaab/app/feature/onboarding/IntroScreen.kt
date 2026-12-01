package com.hisaab.app.feature.onboarding

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.hisaab.app.R
import com.hisaab.app.core.ui.component.InkRevealText
import com.hisaab.app.core.ui.component.button.HisaabButton
import com.hisaab.app.core.ui.component.ruledPaper
import com.hisaab.app.core.ui.component.safeContentPadding
import com.hisaab.app.core.ui.preview.HisaabPreviewSurface
import com.hisaab.app.core.ui.preview.PreviewHisaab
import com.hisaab.app.core.ui.theme.Hisaab
import com.hisaab.app.core.ui.theme.HisaabMotion
import com.hisaab.app.core.ui.theme.HisaabPalette
import com.hisaab.app.core.ui.theme.LocalHisaabMotion
import com.hisaab.app.core.ui.theme.LocalHisaabSpacing
import com.hisaab.app.core.ui.theme.LocalHisaabText
import com.hisaab.app.core.ui.theme.pressScale
import com.hisaab.app.core.ui.theme.rememberReduceMotion
import com.hisaab.app.core.util.MoneyFormat
import kotlinx.coroutines.delay

private const val INTRO_LIFT_AT_MS = 700L
private const val INTRO_AFTER_REVEAL_MS = 450L
private const val INTRO_FADE_OUT_MS = 600
private const val INTRO_DEMO_AMOUNT_PAISA = 12_500_000L

/**
 * Cinematic intro, shown exactly once.
 *
 * The real clip (`res/raw/intro.mp4`) is not shipped yet, so `R.bool intro_video_available`
 * chooses between the ExoPlayer and the Compose placeholder. Both share the same overlays:
 * Skip is always on screen, the tagline sits bottom-left over a soft black scrim, and the
 * speaker toggle starts muted. Nothing advances until the sequence itself ends, and playback
 * pauses when the app goes to the background.
 */
@Composable
fun IntroScreen(onDone: () -> Unit) {
    val context = LocalContext.current
    val reduce = rememberReduceMotion()
    val motion = LocalHisaabMotion.current
    val spacing = LocalHisaabSpacing.current
    val onDoneState = rememberUpdatedState(onDone)
    val videoAvailable = remember(context) {
        context.resources.getBoolean(R.bool.intro_video_available)
    }

    var soundOn by remember { mutableStateOf(false) }
    var playing by remember { mutableStateOf(true) }
    var sequenceDone by remember { mutableStateOf(false) }
    var exiting by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }

    fun finish() {
        if (!finished) {
            finished = true
            onDoneState.value()
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> playing = false
                Lifecycle.Event.ON_START -> playing = true
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val leave by animateFloatAsState(
        targetValue = if (exiting) 0f else 1f,
        animationSpec = when {
            reduce -> snap()
            else -> tween(INTRO_FADE_OUT_MS, easing = motion.standardEasing)
        },
        label = "intro-fade-out",
    )

    LaunchedEffect(sequenceDone) {
        if (!sequenceDone || reduce) return@LaunchedEffect
        exiting = true
        delay(INTRO_FADE_OUT_MS.toLong())
        finish()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = leave },
    ) {
        when {
            reduce -> StaticIntroFrame()
            videoAvailable -> IntroVideo(soundOn = soundOn, playing = playing, onEnded = { sequenceDone = true })
            else -> NotebookPlaceholder(
                playing = playing,
                onSequenceFinished = { sequenceDone = true },
            )
        }

        // Soft scrim: only behind the tagline, never over the whole film.
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(240.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.68f)),
                    ),
                ),
        )

        if (!reduce) {
            IntroDots(playing = playing)
        }

        Text(
            text = stringResource(R.string.intro_tagline),
            style = MaterialTheme.typography.titleLarge.copy(
                fontSize = 28.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
            ),
            textAlign = TextAlign.Start,
            maxLines = 2,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .safeContentPadding()
                .padding(start = spacing.screenH, bottom = if (reduce) 96.dp else spacing.x4)
                .widthIn(max = 340.dp),
        )

        if (reduce) {
            HisaabButton(
                onClick = { finish() },
                text = stringResource(R.string.action_continue),
                containerColor = Hisaab.colors.onHero,
                contentColor = HisaabPalette.PeacockDeep,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .safeContentPadding()
                    .padding(bottom = spacing.x3)
                    .widthIn(max = 360.dp),
            )
        }

        IntroControls(
            soundOn = soundOn,
            onSoundToggle = { soundOn = !soundOn },
            onSkip = { finish() },
        )
    }
}

/** The speaker toggle and Skip share one top-right row; both clear 48dp. */
@Composable
private fun BoxScope.IntroControls(
    soundOn: Boolean,
    onSoundToggle: () -> Unit,
    onSkip: () -> Unit,
) {
    val spacing = LocalHisaabSpacing.current
    val soundOnLabel = copyWithKey(
        key = "intro_speaker_on",
        fallbackRes = R.string.voice_action,
        preview = "Sound on",
    )
    val soundOffLabel = copyWithKey(
        key = "intro_speaker_off",
        fallbackRes = R.string.voice_action,
        preview = "Sound off",
    )

    Row(
        modifier = Modifier
            .align(Alignment.TopEnd)
            .safeContentPadding()
            .padding(horizontal = spacing.m, vertical = spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing.xs),
    ) {
        val soundInteraction = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
        Surface(
            onClick = onSoundToggle,
            shape = CircleShape,
            color = Color.Black.copy(alpha = 0.3f),
            contentColor = Color.White.copy(alpha = 0.9f),
            interactionSource = soundInteraction,
            modifier = Modifier
                .size(spacing.touch)
                .pressScale(soundInteraction)
                .semantics {
                    role = Role.Button
                    contentDescription = if (soundOn) soundOnLabel else soundOffLabel
                },
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (soundOn) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                    contentDescription = null,
                    modifier = Modifier.size(spacing.x3),
                )
            }
        }

        val skipInteraction = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
        Surface(
            onClick = onSkip,
            shape = RoundedCornerShape(percent = 50),
            color = Color.Black.copy(alpha = 0.3f),
            contentColor = Color.White.copy(alpha = 0.9f),
            interactionSource = skipInteraction,
            modifier = Modifier
                .heightIn(min = spacing.touch)
                .pressScale(skipInteraction)
                .semantics { role = Role.Button },
        ) {
            Text(
                text = stringResource(R.string.action_skip),
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(horizontal = spacing.l),
            )
        }
    }
}

/** Three quiet dots; the filled one tracks the one-shot sequence, never a loop. */
@Composable
private fun BoxScope.IntroDots(playing: Boolean) {
    val spacing = LocalHisaabSpacing.current
    var revealed by remember { mutableStateOf(false) }
    LaunchedEffect(playing) {
        if (playing) {
            delay(INTRO_LIFT_AT_MS + 260)
            revealed = true
        }
    }
    Row(
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .safeContentPadding()
            .padding(bottom = spacing.m),
        horizontalArrangement = Arrangement.spacedBy(spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(3) { index ->
            Box(
                modifier = Modifier
                    .size(spacing.s)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = if (index == 0 || revealed) 0.9f else 0.35f)),
            )
        }
    }
}

/** Shared teal page: flat peacock ink, faint rules, a red margin and a very soft centre bloom. */
@Composable
private fun RuledBackdrop(content: @Composable () -> Unit) {
    val spacing = LocalHisaabSpacing.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(HisaabPalette.PeacockDeep)
            .ruledPaper(
                lineColor = Color.White.copy(alpha = 0.08f),
                marginColor = Hisaab.colors.marginRed.copy(alpha = 0.55f),
                lineSpacing = spacing.x3 + spacing.xs,
                marginX = spacing.x4 + spacing.xs,
            )
            .drawBehind { drawCentreBloom() },
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

private fun DrawScope.drawCentreBloom() {
    val radius = 220.dp.toPx()
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = 0.06f), Color.Transparent),
            center = Offset(size.width / 2f, size.height / 2f),
            radius = radius,
        ),
        radius = radius,
        center = Offset(size.width / 2f, size.height / 2f),
    )
}

/**
 * Placeholder until the real clip arrives: rough notebook figures lift off the rules and a
 * single likhai reveal settles them into a clean rupee amount. One shot, no loop.
 */
@Composable
private fun NotebookPlaceholder(
    playing: Boolean,
    onSequenceFinished: () -> Unit,
) {
    val reduce = rememberReduceMotion()
    val motion = LocalHisaabMotion.current
    val spacing = LocalHisaabSpacing.current
    var lifted by remember { mutableStateOf(false) }
    var revealed by remember { mutableStateOf(false) }

    LaunchedEffect(playing) {
        if (!playing) return@LaunchedEffect
        delay(INTRO_LIFT_AT_MS)
        lifted = true
    }

    LaunchedEffect(revealed, playing) {
        if (!revealed || !playing) return@LaunchedEffect
        delay(INTRO_AFTER_REVEAL_MS)
        onSequenceFinished()
    }

    val lift by animateFloatAsState(
        targetValue = if (lifted) 1f else 0f,
        animationSpec = if (reduce) snap() else tween(700, easing = motion.standardEasing),
        label = "intro-lift",
    )
    val liftDistance = with(LocalDensity.current) { 40.dp.toPx() }
    val rough = MoneyFormat.rupees(INTRO_DEMO_AMOUNT_PAISA)
        .replace("₹", "")
        .replace(",", "   ")

    RuledBackdrop {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = rough,
                style = LocalHisaabText.current.displayAmount,
                color = Color.White.copy(alpha = 0.5f),
                modifier = Modifier.graphicsLayer {
                    translationY = -liftDistance * lift
                    alpha = 1f - lift
                },
            )
            if (lifted) {
                InkRevealText(
                    text = MoneyFormat.rupees(INTRO_DEMO_AMOUNT_PAISA),
                    style = LocalHisaabText.current.displayAmount.copy(
                        fontSize = 40.sp,
                        lineHeight = 48.sp,
                    ),
                    color = Hisaab.colors.onHero,
                    play = true,
                    onFinished = { revealed = true },
                    modifier = Modifier.padding(top = spacing.l),
                )
            }
        }
    }
}

/** Reduced motion: the settled frame, no movement, no auto-advance. */
@Composable
private fun StaticIntroFrame() {
    RuledBackdrop {
        Text(
            text = MoneyFormat.rupees(INTRO_DEMO_AMOUNT_PAISA),
            style = LocalHisaabText.current.displayAmount.copy(
                fontSize = 40.sp,
                lineHeight = 48.sp,
            ),
            color = Hisaab.colors.onHero,
        )
    }
}

/** Real video path: kept ready for the day `intro.mp4` lands and the flag flips. */
@Composable
private fun IntroVideo(
    soundOn: Boolean,
    playing: Boolean,
    onEnded: () -> Unit,
) {
    val context = LocalContext.current
    val onEndedState = rememberUpdatedState(onEnded)
    val player = remember(context) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri("android.resource://${context.packageName}/raw/intro"))
            repeatMode = Player.REPEAT_MODE_OFF
            volume = if (soundOn) 0.6f else 0f
            addListener(object : Player.Listener {
                override fun onPlaybackStateChanged(playbackState: Int) {
                    if (playbackState == Player.STATE_ENDED) onEndedState.value()
                }
            })
            prepare()
            playWhenReady = true
        }
    }
    LaunchedEffect(soundOn) { player.volume = if (soundOn) 0.6f else 0f }
    LaunchedEffect(playing) { player.playWhenReady = playing }
    DisposableEffect(player) {
        onDispose { player.release() }
    }
    AndroidView(
        factory = { ctx ->
            PlayerView(ctx).apply {
                this.player = player
                useController = false
            }
        },
        modifier = Modifier.fillMaxSize(),
    )
}

/**
 * New copy is reported to the copywriter instead of written into strings.xml. In previews the
 * intended line is shown; in the app the key is resolved if it exists, otherwise the closest
 * existing key is used until the real string lands.
 */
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

@PreviewHisaab
@Composable
private fun IntroScreenPreview() = HisaabPreviewSurface {
    IntroScreen(onDone = {})
}
