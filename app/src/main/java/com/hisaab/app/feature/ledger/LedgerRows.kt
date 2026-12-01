package com.hisaab.app.feature.ledger

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.hisaab.app.R
import com.hisaab.app.core.ui.component.currentLocale
import com.hisaab.app.core.ui.theme.ChipShape
import com.hisaab.app.core.ui.theme.Hisaab
import com.hisaab.app.core.ui.theme.LocalHisaabSpacing
import com.hisaab.app.core.ui.preview.HisaabPreviewSurface
import com.hisaab.app.core.ui.preview.PreviewHisaab
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
internal fun ledgerDayLabel(day: Long): String {
    val today = LocalDate.now().toEpochDay()
    return when (day) {
        today -> stringResource(R.string.numpad_date_today)
        today - 1L -> stringResource(R.string.numpad_date_yesterday)
        else -> DateTimeFormatter
            .ofPattern("d MMM yyyy", currentLocale())
            .format(LocalDate.ofEpochDay(day))
    }
}

internal fun ledgerTimeLabel(createdAt: Long, locale: Locale): String =
    DateTimeFormatter
        .ofPattern("h:mm a", locale)
        .format(
            Instant.ofEpochMilli(createdAt)
                .atZone(ZoneId.systemDefault())
                .toLocalTime(),
        )

/** Centred pill date separator; the group header is sticky while its entries scroll. */
@Composable
internal fun DatePill(
    day: Long,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalHisaabSpacing.current
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(scheme.background)
            .padding(vertical = spacing.s, horizontal = spacing.screenH),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = ChipShape,
            color = Hisaab.colors.surfaceSunken,
            contentColor = scheme.onSurfaceVariant,
        ) {
            Text(
                text = ledgerDayLabel(day),
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(horizontal = spacing.m, vertical = spacing.xs),
            )
        }
    }
}

@PreviewHisaab
@Composable
private fun DatePillPreview() = HisaabPreviewSurface {
    DatePill(day = LocalDate.now().toEpochDay())
}
