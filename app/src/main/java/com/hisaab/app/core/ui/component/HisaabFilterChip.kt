package com.hisaab.app.core.ui.component

import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.hisaab.app.core.ui.preview.HisaabPreviewSurface
import com.hisaab.app.core.ui.preview.PreviewHisaab
import com.hisaab.app.core.ui.theme.ChipShape
import com.hisaab.app.core.ui.theme.LocalHisaabSpacing
import com.hisaab.app.core.ui.theme.pressScale

/** 36dp filter chip: peacock-soft fill + tick when selected, hairline outline otherwise. */
@Composable
fun HisaabFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val interaction = remember { MutableInteractionSource() }
    val spacing = LocalHisaabSpacing.current
    val container = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
    val ink = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
    else MaterialTheme.colorScheme.onSurfaceVariant
    val outline = if (selected) Color.Transparent else MaterialTheme.colorScheme.outlineVariant

    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = ChipShape,
        color = container,
        contentColor = ink,
        interactionSource = interaction,
        modifier = modifier
            .heightIn(min = spacing.touch)
            .border(
                width = 1.dp,
                color = if (enabled) outline else outline.copy(alpha = 0.38f),
                shape = ChipShape,
            )
            .pressScale(interaction)
            .graphicsLayer { alpha = if (enabled) 1f else 0.38f }
            .semantics { role = Role.Button },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = spacing.m, vertical = spacing.xs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.xs),
        ) {
            if (selected) {
                Icon(
                    Icons.Rounded.Check,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
            }
            Text(text = label, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@PreviewHisaab
@Composable
private fun HisaabFilterChipPreview() = HisaabPreviewSurface {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        HisaabFilterChip(label = "Sabse zyada baaki", selected = true, onClick = {})
        HisaabFilterChip(label = "Naye pehle", selected = false, onClick = {})
    }
}
