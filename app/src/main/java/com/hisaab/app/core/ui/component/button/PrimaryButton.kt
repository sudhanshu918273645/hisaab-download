package com.hisaab.app.core.ui.component.button

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.material3.MaterialTheme
import com.hisaab.app.core.ui.preview.HisaabPreviewSurface
import com.hisaab.app.core.ui.preview.PreviewHisaab

/**
 * The one peacock fill a screen is allowed to have. 56dp tall, 16dp radius, 16sp label.
 *
 * The old `(text, onClick, modifier, enabled, loading)` call signature is preserved; the
 * new arguments (`leading`) are additive.
 */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    leading: (@Composable () -> Unit)? = null,
) {
    HisaabButton(
        onClick = onClick,
        text = text,
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        modifier = modifier,
        enabled = enabled,
        loading = loading,
        haptic = HapticFeedbackType.TextHandleMove,
        leading = leading,
    )
}

@PreviewHisaab
@Composable
private fun PrimaryButtonPreview() = HisaabPreviewSurface {
    androidx.compose.foundation.layout.Column {
        PrimaryButton(text = "Save karo", onClick = {})
        PrimaryButton(text = "Save karo", onClick = {}, enabled = false)
        PrimaryButton(text = "Save karo", onClick = {}, loading = true)
    }
}
