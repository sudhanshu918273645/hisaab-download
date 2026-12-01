@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.hisaab.app.core.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.hisaab.app.R
import com.hisaab.app.core.ui.component.button.HisaabButton
import com.hisaab.app.core.ui.theme.ChipShape
import com.hisaab.app.core.ui.theme.Hisaab
import com.hisaab.app.core.ui.theme.LocalHisaabSpacing
import com.hisaab.app.core.ui.theme.SheetShape
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Material date pickers hand back UTC midnight, so every "today"/"yesterday" value in the
 * entry flow uses the same convention. The local calendar date decides which day is today;
 * the UTC offset only pins the Long that both the chip and the picker understand.
 */
internal fun todayUtcMillis(): Long =
    LocalDate.now().atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

internal fun yesterdayUtcMillis(): Long =
    LocalDate.now().minusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

/** "Aaj" / "Kal" when the caller supplies the word, otherwise a locale-correct "12 Nov". */
internal fun dateChipLabel(
    millis: Long,
    locale: Locale,
    todayLabel: String? = null,
    yesterdayLabel: String? = null,
): String {
    val numeric = DateTimeFormatter
        .ofPattern("d MMM", locale)
        .format(Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate())
    return when (millis) {
        todayUtcMillis() -> todayLabel ?: numeric
        yesterdayUtcMillis() -> yesterdayLabel ?: numeric
        else -> numeric
    }
}

/**
 * Date control for the entry sheet (docs §9.20): a chip that prefers "Aaj"/"Kal", then a
 * bottom sheet with those two quick chips *before* the Material date picker. Future dates
 * are not selectable — a khata entry is about something that already happened.
 *
 * Word labels come from the caller because this slice may not add string resources; when a
 * label is absent the chip falls back to the numeric date, which needs no translation.
 */
@Composable
internal fun EntryDateField(
    millis: Long,
    onMillisChange: (Long) -> Unit,
    modifier: Modifier = Modifier,
    todayLabel: String? = null,
    yesterdayLabel: String? = null,
    calendarLabel: String? = null,
) {
    val c = Hisaab.colors
    val scheme = MaterialTheme.colorScheme
    val spacing = LocalHisaabSpacing.current
    val haptic = LocalHapticFeedback.current
    var open by remember { mutableStateOf(false) }

    val label = dateChipLabel(millis, currentLocale(), todayLabel, yesterdayLabel)

    Surface(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            open = true
        },
        shape = ChipShape,
        color = c.surfaceSunken,
        contentColor = scheme.onSurfaceVariant,
        modifier = modifier
            .heightIn(min = spacing.touch)
            .semantics(mergeDescendants = true) {
                role = Role.Button
                contentDescription = label
            },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = spacing.s, vertical = spacing.xs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.xs),
        ) {
            Icon(
                imageVector = Icons.Rounded.CalendarToday,
                contentDescription = calendarLabel,
                tint = scheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
            Text(text = label, style = MaterialTheme.typography.labelLarge, maxLines = 1)
        }
    }

    if (open) {
        val notFuture = remember {
            object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                    utcTimeMillis <= todayUtcMillis()

                override fun isSelectableYear(year: Int): Boolean =
                    year <= LocalDate.now().year
            }
        }
        val state = rememberDatePickerState(
            initialSelectedDateMillis = millis,
            initialDisplayedMonthMillis = millis,
            selectableDates = notFuture,
        )
        LaunchedEffect(millis) { state.selectedDateMillis = millis }

        ModalBottomSheet(
            onDismissRequest = { open = false },
            containerColor = scheme.surface,
            contentColor = scheme.onSurface,
            scrimColor = scheme.scrim.copy(alpha = 0.4f),
            shape = SheetShape,
            dragHandle = { BottomSheetDefaults.DragHandle(color = c.outlineStrong) },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = spacing.xl)
                    .padding(bottom = spacing.x3),
                verticalArrangement = Arrangement.spacedBy(spacing.s),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(spacing.s)) {
                    QuickDateChip(
                        label = dateChipLabel(todayUtcMillis(), currentLocale(), todayLabel),
                        onClick = {
                            onMillisChange(todayUtcMillis())
                            open = false
                        },
                        modifier = Modifier.weight(1f),
                    )
                    QuickDateChip(
                        label = dateChipLabel(yesterdayUtcMillis(), currentLocale(), null, yesterdayLabel),
                        onClick = {
                            onMillisChange(yesterdayUtcMillis())
                            open = false
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
                DatePicker(state = state)
                HisaabButton(
                    onClick = {
                        state.selectedDateMillis?.let(onMillisChange)
                        open = false
                    },
                    text = stringResource(R.string.action_done),
                    containerColor = scheme.primary,
                    contentColor = scheme.onPrimary,
                    modifier = Modifier.padding(bottom = spacing.s),
                )
            }
        }
    }
}

@Composable
private fun QuickDateChip(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = Hisaab.colors
    val scheme = MaterialTheme.colorScheme
    val spacing = LocalHisaabSpacing.current
    val haptic = LocalHapticFeedback.current
    Surface(
        onClick = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onClick()
        },
        shape = ChipShape,
        color = c.surfaceSunken,
        contentColor = scheme.onSurfaceVariant,
        modifier = modifier
            .heightIn(min = spacing.touch)
            .semantics(mergeDescendants = true) {
                role = Role.Button
                contentDescription = label
            },
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth().padding(spacing.s)) {
            Text(text = label, style = MaterialTheme.typography.labelLarge, maxLines = 1)
        }
    }
}
