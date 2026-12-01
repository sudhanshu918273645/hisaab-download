package com.hisaab.app.core.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.hisaab.app.core.ui.preview.HisaabPreviewSurface
import com.hisaab.app.core.ui.preview.PreviewHisaab
import com.hisaab.app.core.ui.theme.ChipShape
import com.hisaab.app.core.ui.theme.Hisaab
import com.hisaab.app.core.ui.theme.LocalHisaabSpacing

/** 24dp status tag ("Aaj", "Overdue", "Settled") with a tinted container and dark ink. */
@Composable
fun StatusTag(
    label: String,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    contentColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    icon: (@Composable () -> Unit)? = null,
) {
    val spacing = LocalHisaabSpacing.current
    Row(
        modifier = modifier
            .heightIn(min = spacing.xl + spacing.xs) // 24dp
            .clip(ChipShape)
            .background(containerColor)
            .padding(horizontal = spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            androidx.compose.foundation.layout.Box(Modifier.size(16.dp)) { icon() }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = contentColor,
        )
    }
}

@PreviewHisaab
@Composable
private fun StatusTagPreview() = HisaabPreviewSurface {
    Row(horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)) {
        StatusTag(label = "Aaj")
        StatusTag(
            label = "Overdue",
            containerColor = Hisaab.colors.marigoldSoft,
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
        )
        StatusTag(
            label = "Settled",
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
