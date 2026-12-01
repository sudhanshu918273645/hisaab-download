package com.hisaab.app.feature.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import com.hisaab.app.R
import com.hisaab.app.core.ui.component.HisaabMark
import com.hisaab.app.core.ui.preview.HisaabPreviewSurface
import com.hisaab.app.core.ui.preview.PreviewHisaab
import com.hisaab.app.core.ui.theme.CardShape
import com.hisaab.app.core.ui.theme.LocalHisaabSpacing

/**
 * The one compact top bar, shared by Home and Parties: brand mark, shop / owner name and a
 * single search icon. QR, settings and the avatar were removed — settings live in Profile.
 * Height is one 40dp mark plus 4dp vertical padding, so no empty band sits under the status bar.
 */
@Composable
internal fun CompactTopBar(
    shopName: String,
    ownerName: String,
    onSearch: () -> Unit,
    searchDescription: String,
    modifier: Modifier = Modifier,
    searchTestTag: String? = null,
) {
    val spacing = LocalHisaabSpacing.current
    val scheme = MaterialTheme.colorScheme
    val identity = shopName.ifBlank { ownerName.ifBlank { stringResource(R.string.app_name) } }
    val secondary = ownerName.takeIf { !it.equals(identity, ignoreCase = true) }.orEmpty()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            shape = CardShape,
            color = scheme.primaryContainer,
            contentColor = scheme.onPrimaryContainer,
            modifier = Modifier.size(spacing.x5),
        ) {
            Box(contentAlignment = Alignment.Center) {
                HisaabMark(size = spacing.x4)
            }
        }
        Spacer(Modifier.width(spacing.m))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = identity,
                style = MaterialTheme.typography.titleMedium,
                color = scheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (secondary.isNotBlank()) {
                Text(
                    text = secondary,
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        IconButton(
            onClick = onSearch,
            modifier = Modifier
                .size(spacing.touch)
                .then(if (searchTestTag == null) Modifier else Modifier.testTag(searchTestTag)),
        ) {
            Icon(Icons.Rounded.Search, contentDescription = searchDescription)
        }
    }
}

@PreviewHisaab
@Composable
private fun CompactTopBarPreview() = HisaabPreviewSurface {
    CompactTopBar(
        shopName = "Sharma Kirana Store",
        ownerName = "Ramesh",
        onSearch = {},
        searchDescription = stringResource(R.string.search_parties),
    )
}
