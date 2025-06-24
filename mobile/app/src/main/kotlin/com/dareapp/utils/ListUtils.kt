// ABOUTME: Utility functions for sorting and filtering dares and prizes
// ABOUTME: Provides local data manipulation without backend calls
package com.dareapp.utils

import com.dareapp.data.models.Dare
import com.dareapp.data.models.Prize
import com.dareapp.ui.components.FilterOptions
import com.dareapp.ui.components.SortOption

object ListUtils {
    fun sortDares(
        dares: List<Dare>,
        sortOption: SortOption,
    ): List<Dare> =
        when (sortOption) {
            SortOption.CREATION_DATE -> dares.sortedByDescending { it.createdAt }
            SortOption.POINTS -> dares.sortedByDescending { it.points }
            SortOption.ALPHABETICAL -> dares.sortedBy { it.title }
        }

    fun filterDares(
        dares: List<Dare>,
        filterOptions: FilterOptions,
    ): List<Dare> {
        return dares.filter { dare ->
            // Filter by comments
            if (filterOptions.showOnlyWithComments && dare.comments.isNullOrBlank()) {
                return@filter false
            }

            // Filter by points range
            val points = dare.points
            if (points < filterOptions.minPoints || points > filterOptions.maxPoints) {
                return@filter false
            }

            // Filter by proposer (if specified)
            if (filterOptions.proposerFilter.isNotEmpty() &&
                dare.proposerDeviceId?.contains(filterOptions.proposerFilter, ignoreCase = true) != true
            ) {
                return@filter false
            }

            true
        }
    }

    fun sortPrizes(
        prizes: List<Prize>,
        sortOption: SortOption,
    ): List<Prize> =
        when (sortOption) {
            SortOption.CREATION_DATE -> prizes.sortedByDescending { it.createdAt }
            SortOption.POINTS -> prizes.sortedByDescending { it.cost }
            SortOption.ALPHABETICAL -> prizes.sortedBy { it.name }
        }

    fun filterPrizes(
        prizes: List<Prize>,
        filterOptions: FilterOptions,
    ): List<Prize> {
        return prizes.filter { prize ->
            // Filter by comments
            if (filterOptions.showOnlyWithComments && prize.comments.isNullOrBlank()) {
                return@filter false
            }

            // Filter by points range (using cost for prizes)
            val cost = prize.cost
            if (cost < filterOptions.minPoints || cost > filterOptions.maxPoints) {
                return@filter false
            }

            // Filter by proposer (if specified)
            if (filterOptions.proposerFilter.isNotEmpty() &&
                prize.proposerDeviceId?.contains(filterOptions.proposerFilter, ignoreCase = true) != true
            ) {
                return@filter false
            }

            true
        }
    }
}
