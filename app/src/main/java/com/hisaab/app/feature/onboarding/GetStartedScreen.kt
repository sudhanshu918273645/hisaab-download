package com.hisaab.app.feature.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.hisaab.app.R
import com.hisaab.app.core.ui.component.button.HisaabButton
import com.hisaab.app.core.ui.component.ruledPaper
import com.hisaab.app.core.ui.component.safeContentPadding
import com.hisaab.app.core.ui.preview.HisaabPreviewSurface
import com.hisaab.app.core.ui.preview.PreviewHisaab
import com.hisaab.app.core.ui.theme.Hisaab
import com.hisaab.app.core.ui.theme.HisaabPalette
import com.hisaab.app.core.ui.theme.LocalHisaabSpacing

/** The one-decision bridge between the intro and the three onboarding steps. */
@Composable
fun GetStartedScreen(
    onStart: () -> Unit,
    onRestore: () -> Unit,
) {
    val spacing = LocalHisaabSpacing.current
    val colors = Hisaab.colors
    val restoreLabel = copyWithKey(
        key = "action_restore_backup_short",
        fallbackRes = R.string.action_restore_backup,
        preview = "Backup se wapas laao",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.linearGradient(listOf(colors.heroStart, colors.heroEnd)))
            .ruledPaper(lineColor = Color.White.copy(alpha = 0.06f), lineSpacing = spacing.x3 + spacing.xs)
            .drawBehind {
                val radius = 160.dp.toPx()
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(colors.marigold.copy(alpha = 0.10f), Color.Transparent),
                        center = Offset(size.width, 0f),
                        radius = radius,
                    ),
                    radius = radius,
                    center = Offset(size.width, 0f),
                )
            },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeContentPadding()
                .padding(horizontal = spacing.screenH, vertical = spacing.x4),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(spacing.x3))
            HisaabMark()
            Spacer(modifier = Modifier.height(spacing.x3))

            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.titleLarge,
                color = colors.onHero,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(R.string.get_started_body),
                style = MaterialTheme.typography.bodyLarge,
                color = colors.onHeroMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = spacing.s),
            )

            Spacer(modifier = Modifier.weight(1f))

            // The only inverted button in the app: white fill, peacockDeep label.
            HisaabButton(
                onClick = onStart,
                text = stringResource(R.string.action_get_started),
                containerColor = colors.onHero,
                contentColor = HisaabPalette.PeacockDeep,
            )
            HisaabButton(
                onClick = onRestore,
                text = restoreLabel,
                containerColor = Color.Transparent,
                contentColor = colors.onHero,
                minHeight = spacing.touch,
                modifier = Modifier.padding(top = spacing.s),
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

@PreviewHisaab
@Composable
private fun GetStartedScreenPreview() = HisaabPreviewSurface {
    GetStartedScreen(onStart = {}, onRestore = {})
}
