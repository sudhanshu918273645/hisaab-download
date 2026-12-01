package com.hisaab.app.core.ui.component.button

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.SouthWest
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.hisaab.app.R
import com.hisaab.app.core.ui.preview.HisaabPreviewSurface
import com.hisaab.app.core.ui.preview.PreviewHisaab
import com.hisaab.app.core.ui.theme.Hisaab
import com.hisaab.app.core.ui.theme.LocalHisaabSpacing

/**
 * Ledger actions. The order is fixed in both languages: mila on the left (money in),
 * diya on the right (money out), matching the bubble sides.
 *
 * [text] defaults to the existing entry labels while the copy owner adds the dedicated
 * "Paisa mila" / "Udhaar diya" keys.
 */
@Composable
fun GotButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    text: String? = null,
    enabled: Boolean = true,
    loading: Boolean = false,
) {
    HisaabButton(
        onClick = onClick,
        text = text ?: stringResource(R.string.entry_got),
        containerColor = Hisaab.colors.lena,
        contentColor = androidx.compose.material3.MaterialTheme.colorScheme.onPrimary,
        modifier = modifier,
        enabled = enabled,
        loading = loading,
        minHeight = LedgerActionHeight,
        haptic = HapticFeedbackType.LongPress,
        leading = {
            Icon(Icons.Rounded.SouthWest, contentDescription = null, modifier = Modifier.size(20.dp))
        },
    )
}

/** Money going out: dena fill, up-right arrow. */
@Composable
fun GaveButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    text: String? = null,
    enabled: Boolean = true,
    loading: Boolean = false,
) {
    HisaabButton(
        onClick = onClick,
        text = text ?: stringResource(R.string.entry_gave),
        containerColor = Hisaab.colors.dena,
        contentColor = androidx.compose.material3.MaterialTheme.colorScheme.onError,
        modifier = modifier,
        enabled = enabled,
        loading = loading,
        minHeight = LedgerActionHeight,
        haptic = HapticFeedbackType.LongPress,
        leading = {
            Icon(Icons.Rounded.NorthEast, contentDescription = null, modifier = Modifier.size(20.dp))
        },
    )
}

private val LedgerActionHeight: androidx.compose.ui.unit.Dp
    @Composable get() = LocalHisaabSpacing.current.x5 + LocalHisaabSpacing.current.s // 64dp

@PreviewHisaab
@Composable
private fun GaveGotButtonsPreview() = HisaabPreviewSurface {
    Row {
        GotButton(onClick = {}, modifier = Modifier.weight(1f))
        GaveButton(onClick = {}, modifier = Modifier.weight(1f))
    }
}
