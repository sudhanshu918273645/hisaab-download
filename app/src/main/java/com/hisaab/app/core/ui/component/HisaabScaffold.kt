package com.hisaab.app.core.ui.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.hisaab.app.core.ui.preview.HisaabPreviewSurface
import com.hisaab.app.core.ui.preview.PreviewHisaab

/**
 * The only scaffold in the app.
 *
 * `MainActivity` enables edge-to-edge, so the system draws under the status and navigation
 * bars. Setting `contentWindowInsets = WindowInsets.safeDrawing` here means [innerPadding]
 * already contains every inset the content must respect: status bar, navigation bar, IME and
 * display cutout. No feature screen should ever add its own `padding(top = …)` to work around
 * an overlap.
 *
 * [topBar], [bottomBar] and [floatingActionButton] are the Material slots. [floating] is an
 * additional bottom-centred overlay for the marigold voice button, which must sit above the
 * bottom bar rather than inside the FAB slot.
 */
@Composable
fun HisaabScaffold(
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    floating: @Composable () -> Unit = {},
    snackbarHost: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        modifier = modifier,
        topBar = topBar,
        bottomBar = bottomBar,
        floatingActionButton = floatingActionButton,
        snackbarHost = snackbarHost,
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            content(innerPadding)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = innerPadding.calculateBottomPadding()),
            ) {
                floating()
            }
        }
    }
}

/**
 * For the few full-bleed screens that cannot use a Scaffold (onboarding, PIN lock,
 * photo viewer). Applies the same `safeDrawing` insets directly.
 */
@Composable
fun Modifier.safeContentPadding(): Modifier =
    this.windowInsetsPadding(WindowInsets.safeDrawing)

/** Horizontal-only variant — useful inside a top bar that already handles vertical insets. */
@Composable
fun Modifier.safeHorizontalPadding(): Modifier =
    this.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))

@PreviewHisaab
@Composable
private fun HisaabScaffoldPreview() = HisaabPreviewSurface {
    HisaabScaffold(
        topBar = {
            androidx.compose.material3.Text(
                text = "Hisaab",
                style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(16.dp),
            )
        },
        floating = {
            androidx.compose.material3.Text(
                text = "Voice",
                style = androidx.compose.material3.MaterialTheme.typography.labelLarge,
            )
        },
    ) { innerPadding ->
        androidx.compose.foundation.layout.Box(
            Modifier
                .fillMaxSize()
                .padding(innerPadding),
        )
    }
}
