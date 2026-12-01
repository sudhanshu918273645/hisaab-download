package com.hisaab.app.core.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Compatibility facade for the pre-redesign call sites (onboarding, lock, ledger).
 *
 * The implementation moved to `core.ui.component.button`; keeping this signature here
 * means no feature screen has to change during Slice 2.
 */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
) {
    com.hisaab.app.core.ui.component.button.PrimaryButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        loading = loading,
    )
}
