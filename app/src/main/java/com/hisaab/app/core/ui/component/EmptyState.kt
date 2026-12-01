package com.hisaab.app.core.ui.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.hisaab.app.core.ui.preview.HisaabPreviewSurface
import com.hisaab.app.core.ui.preview.PreviewHisaab
import com.hisaab.app.core.ui.theme.LocalHisaabSpacing

/**
 * Centred empty state: one illustration slot, a `titleMedium` line, a `body` line and one
 * PrimaryButton. The action is optional only for screens that navigate via another control;
 * every empty state should offer the action that fills it.
 */
@Composable
fun EmptyState(
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    action: String? = null,
    onAction: (() -> Unit)? = null,
    illustration: (@Composable () -> Unit)? = null,
) {
    val spacing = LocalHisaabSpacing.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = spacing.touch * 5),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(spacing.s),
            modifier = Modifier.padding(horizontal = spacing.x6),
        ) {
            if (illustration != null) illustration() else KhataIllustration()
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = spacing.touch * 7),
            )
            if (action != null && onAction != null) {
                com.hisaab.app.core.ui.component.button.PrimaryButton(
                    text = action,
                    onClick = onAction,
                    modifier = Modifier.padding(top = spacing.s),
                )
            }
        }
    }
}

/** Abstract khata book: cover, spine, three ruled lines. No external artwork. */
@Composable
private fun KhataIllustration(modifier: Modifier = Modifier) {
    val cover = MaterialTheme.colorScheme.primaryContainer
    val outline = MaterialTheme.colorScheme.outline
    val spine = MaterialTheme.colorScheme.primary

    Canvas(modifier = modifier.padding(bottom = 8.dp).size(96.dp)) {
        val w = size.width
        val h = size.height
        val stroke = 2.dp.toPx()
        val corner = CornerRadius(w * 0.08f, w * 0.08f)
        val bodyTopLeft = Offset(w * 0.18f, h * 0.12f)
        val bodySize = Size(w * 0.64f, h * 0.76f)

        drawRoundRect(
            color = cover,
            topLeft = bodyTopLeft,
            size = bodySize,
            cornerRadius = corner,
        )
        drawRoundRect(
            color = outline,
            topLeft = bodyTopLeft,
            size = bodySize,
            cornerRadius = corner,
            style = Stroke(width = stroke),
        )
        drawLine(
            color = spine,
            start = Offset(w * 0.30f, h * 0.12f),
            end = Offset(w * 0.30f, h * 0.88f),
            strokeWidth = stroke * 2f,
            cap = StrokeCap.Round,
        )
        for (i in 0..2) {
            val y = h * (0.34f + i * 0.16f)
            drawLine(
                color = outline,
                start = Offset(w * 0.40f, y),
                end = Offset(w * 0.70f, y),
                strokeWidth = stroke,
                cap = StrokeCap.Round,
            )
        }
    }
}

@PreviewHisaab
@Composable
private fun EmptyStatePreview() = HisaabPreviewSurface {
    EmptyState(
        title = "No customers yet",
        body = "Add your first customer to start a khata.",
        action = "Naya grahak",
        onAction = {},
    )
}
