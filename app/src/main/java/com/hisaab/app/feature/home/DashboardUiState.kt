package com.hisaab.app.feature.home

import androidx.compose.runtime.Immutable
import com.hisaab.app.domain.model.PartySummary
import com.hisaab.app.domain.model.Totals
import com.hisaab.app.feature.parties.PartySortOption

/**
 * Everything the dashboard draws, reduced to immutable values (docs §17.2).
 *
 * The search text itself is UI state kept in the composable with `rememberSaveable`, so the
 * text field never waits for the 250 ms debounce; this state only carries the filtered result.
 */
@Immutable
data class DashboardUiState(
    val ownerFirstName: String = "",
    val shopName: String = "",
    val totals: Totals = Totals(lenaPaise = 0L, denaPaise = 0L),
    val customers: List<PartySummary> = emptyList(),
    val sort: PartySortOption = PartySortOption.MOST_DUE,
)
