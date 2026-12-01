package com.hisaab.app.core.ui.preview

import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.hisaab.app.core.ui.theme.HisaabTheme

/*
 * The four preview modes every screen and component must be checked in
 * (docs/HISAAB_UI_MASTER_SKILL.md §0.6): light, dark, Hindi, 150% font scale.
 *
 * Usage:
 *   @PreviewHisaab
 *   @Composable
 *   private fun PartyRowPreview() = HisaabPreviewSurface { PartyRow(...) }
 */
@Preview(
    name = "Light",
    showBackground = true,
    backgroundColor = 0xFFF4F7F6,
)
@Preview(
    name = "Dark",
    showBackground = true,
    backgroundColor = 0xFF0A1418,
    uiMode = UI_MODE_NIGHT_YES,
)
@Preview(
    name = "Hindi",
    showBackground = true,
    backgroundColor = 0xFFF4F7F6,
    locale = "hi",
)
@Preview(
    name = "Font scale 1.5",
    showBackground = true,
    backgroundColor = 0xFFF4F7F6,
    fontScale = 1.5f,
)
annotation class PreviewHisaab

/**
 * Wraps preview content in the real theme and page background.
 *
 * [dark] follows the preview's `uiMode`, so the Dark annotation renders dark without any
 * per-preview plumbing.
 */
@Composable
fun HisaabPreviewSurface(
    modifier: Modifier = Modifier,
    dark: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    HisaabTheme(darkTheme = dark) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
        ) {
            content()
        }
    }
}
