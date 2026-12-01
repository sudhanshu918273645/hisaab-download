package com.hisaab.app.feature.parties

import com.hisaab.app.domain.model.PartySummary

enum class PartySortOption { MOST_DUE, LATEST, NAME }

/** Pure sorting — the ViewModel only feeds it the current list. */
object PartySorter {
    fun sort(items: List<PartySummary>, option: PartySortOption): List<PartySummary> =
        when (option) {
            PartySortOption.MOST_DUE -> items.sortedWith(
                compareByDescending<PartySummary> { kotlin.math.abs(it.netPaise) }
                    .thenBy { it.name.lowercase() },
            )

            PartySortOption.LATEST -> items.sortedWith(
                compareByDescending<PartySummary> { it.updatedAt }
                    .thenBy { it.name.lowercase() },
            )

            PartySortOption.NAME -> items.sortedWith(
                compareBy<PartySummary> { it.name.lowercase() }.thenBy { it.partyId },
            )
        }
}
