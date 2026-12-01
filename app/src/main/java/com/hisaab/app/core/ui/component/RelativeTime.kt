package com.hisaab.app.core.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.hisaab.app.R
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * One relative-time format for every party card — Home, search and Parties all read the same
 * "just now / 11 min ago / 2 h ago" copy instead of mixing it with an absolute date.
 */
@Composable
fun relativeTime(updatedAt: Long): String {
    if (updatedAt <= 0L) return ""
    val minutes = ((System.currentTimeMillis() - updatedAt) / 60_000L).coerceAtLeast(0L)
    return when {
        minutes < 1L -> stringResource(R.string.time_just_now)
        minutes < 60L -> stringResource(R.string.time_minutes_ago, minutes)
        minutes < 1_440L -> stringResource(R.string.time_hours_ago, minutes / 60L)
        minutes < 10_080L -> stringResource(R.string.time_days_ago, minutes / 1_440L)
        else -> stringResource(R.string.time_weeks_ago, minutes / 10_080L)
    }
}

/**
 * The party's add date ("Add kiya 1 Dec 2026"), replacing the old "11 min ago" copy. Rows now
 * say when the khata was opened instead of how long ago the row last changed.
 */
@Composable
fun addedOnLabel(millis: Long): String {
    if (millis <= 0L) return ""
    val date = DateTimeFormatter
        .ofPattern("d MMM yyyy", currentLocale())
        .withZone(ZoneId.systemDefault())
        .format(Instant.ofEpochMilli(millis))
    return stringResource(R.string.party_added_on, date)
}
