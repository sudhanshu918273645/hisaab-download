package com.hisaab.app.feature.home

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.text.KeyboardOptions
import com.hisaab.app.R
import com.hisaab.app.core.ui.preview.HisaabPreviewSurface
import com.hisaab.app.core.ui.preview.PreviewHisaab
import com.hisaab.app.core.ui.theme.FieldShape
import com.hisaab.app.core.ui.theme.LocalHisaabMotion
import com.hisaab.app.core.ui.theme.LocalHisaabSpacing
import com.hisaab.app.core.ui.theme.orSnap
import com.hisaab.app.core.ui.theme.rememberReduceMotion

/**
 * Top-bar search: the icon in the header opens this field. It grows from zero height and
 * width and fades in on the same spatial spring as the segment pill (~260 ms); reduced
 * motion snaps. The field auto-focuses so the keyboard is already up when it lands.
 *
 * The back arrow collapses and clears the query, which restores the unfiltered Room list.
 * Kept mounted while collapsed (zero size, disabled, no semantics) so the exit animates.
 */
@Composable
internal fun ExpandingSearch(
    expanded: Boolean,
    query: String,
    onQueryChange: (String) -> Unit,
    onDismiss: () -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalHisaabSpacing.current
    val scheme = MaterialTheme.colorScheme
    val motion = LocalHisaabMotion.current
    val reduceMotion = rememberReduceMotion()
    val progress by animateFloatAsState(
        targetValue = if (expanded) 1f else 0f,
        animationSpec = motion.spatial.orSnap(reduceMotion),
        label = "topSearchExpand",
    )
    val fraction = progress.coerceIn(0f, 1f)
    val focus = remember { FocusRequester() }

    // FocusRequester triggers an automatic bring-into-view. Compose throws if that runs before
    // the parent is placed, so wait two frames after the field opens before asking for focus.
    LaunchedEffect(expanded) {
        if (expanded) {
            withFrameNanos {}
            withFrameNanos {}
            focus.requestFocus()
        } else {
            focus.freeFocus()
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height((spacing.touch + spacing.s) * fraction)
            .clipToBounds()
            .then(if (expanded) Modifier else Modifier.clearAndSetSemantics {}),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(fraction)
                .graphicsLayer { alpha = fraction },
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = { Text(placeholder, maxLines = 1) },
                leadingIcon = {
                    Icon(
                        Icons.Rounded.Search,
                        contentDescription = null,
                        tint = scheme.onSurfaceVariant,
                        modifier = Modifier.size(spacing.xl),
                    )
                },
                trailingIcon = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (query.isNotEmpty()) {
                            IconButton(
                                onClick = { onQueryChange("") },
                                modifier = Modifier.size(spacing.touch),
                            ) {
                                Icon(
                                    Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.cd_clear_search),
                                )
                            }
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(spacing.touch)
                                .testTag("search_collapse"),
                        ) {
                            Icon(
                                Icons.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.action_back),
                            )
                        }
                    }
                },
                singleLine = true,
                enabled = expanded,
                shape = FieldShape,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = scheme.surface,
                    unfocusedContainerColor = scheme.surface,
                    disabledContainerColor = scheme.surface,
                    focusedBorderColor = scheme.primary,
                    unfocusedBorderColor = scheme.outlineVariant,
                    disabledBorderColor = scheme.outlineVariant,
                    focusedTextColor = scheme.onSurface,
                    unfocusedTextColor = scheme.onSurface,
                    disabledTextColor = scheme.onSurfaceVariant,
                    cursorColor = scheme.primary,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(spacing.touch + spacing.s)
                    .focusRequester(focus)
                    .testTag("top_search"),
            )
        }
    }
}

@PreviewHisaab
@Composable
private fun ExpandingSearchPreview() = HisaabPreviewSurface {
    ExpandingSearch(
        expanded = true,
        query = "",
        onQueryChange = {},
        onDismiss = {},
        placeholder = stringResource(R.string.search_parties),
    )
}
