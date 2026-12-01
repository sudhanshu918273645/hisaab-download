package com.hisaab.app.core.ui.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import com.hisaab.app.core.ui.preview.HisaabPreviewSurface
import com.hisaab.app.core.ui.preview.PreviewHisaab
import com.hisaab.app.core.ui.theme.HisaabMotion
import com.hisaab.app.core.ui.theme.rememberReduceMotion
import java.math.BigInteger

/**
 * Text with a short 150ms fade — no likhai write-in, no clip reveal, no pen tip
 * (docs/STITCH_UI_DECISION.md §4). The text is always present in the layout and readable
 * from the first frame; the fade only softens its arrival. [play] is a one-shot trigger,
 * and reduced motion shows the text instantly.
 */
@Composable
fun InkRevealText(
    text: String,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    play: Boolean,
    onFinished: () -> Unit = {},
    contentDescription: String? = null,
) {
    val reduce = rememberReduceMotion()
    val fade = remember { Animatable(if (play && !reduce) 0f else 1f) }

    LaunchedEffect(play) {
        if (play) {
            if (!reduce) fade.animateTo(1f, tween(HisaabMotion.fadeMs))
            onFinished()
        }
    }

    Text(
        text = text,
        style = style.copy(color = color),
        modifier = modifier
            .then(
                if (contentDescription == null) Modifier else Modifier.semantics {
                    this.contentDescription = contentDescription
                },
            )
            .graphicsLayer { alpha = fade.value },
    )
}

/**
 * Counts an amount from its previous value over 400 ms (docs §7.7), formatting every frame
 * through [MoneyFormat] so Indian grouping stays correct while the digits move. The first
 * composition shows the real value: [previous] starts at [target], and reduced motion snaps.
 */
@Composable
fun animatedPaise(target: Long): Long {
    val reduce = rememberReduceMotion()
    var previous by remember { mutableLongStateOf(target) }
    var from by remember { mutableLongStateOf(target) }
    // Animate only the 0→1 progress. Money stays Long: a Float quantises above
    // 16,777,216 paise and would silently show the wrong paise on the hero card.
    val progress = remember { Animatable(1f) }

    LaunchedEffect(target) {
        from = previous
        if (reduce || previous == target) {
            progress.snapTo(1f)
        } else {
            progress.snapTo(0f)
            progress.animateTo(1f, tween(HisaabMotion.countUpMs, easing = FastOutSlowInEasing))
        }
        previous = target
    }

    return interpolatePaise(from, target, (progress.value.coerceIn(0f, 1f) * SCALE).toLong())
}

private const val SCALE = 1_000_000L

/** Exact fixed-point interpolation — no floating point ever touches the money value. */
internal fun interpolatePaise(from: Long, target: Long, fraction: Long): Long {
    if (fraction >= SCALE) return target
    if (fraction <= 0L) return from
    val delta = BigInteger.valueOf(target - from)
        .multiply(BigInteger.valueOf(fraction))
        .divide(BigInteger.valueOf(SCALE))
        .toLong()
    return from + delta
}

@PreviewHisaab
@Composable
private fun AnimatedPaisePreview() {
    var target by remember { mutableLongStateOf(12_500_000L) }
    HisaabPreviewSurface {
        Column {
            Text(
                text = com.hisaab.app.core.util.MoneyFormat.rupees(animatedPaise(target)),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Button(onClick = { target += 50_000L }) { Text("Count") }
        }
    }
}
