// ABOUTME: Utility functions for sorting dares and prizes
// ABOUTME: Provides local data manipulation without backend calls
package com.dareapp.utils

import com.dareapp.data.models.Dare
import com.dareapp.data.models.Prize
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

    fun sortPrizes(
        prizes: List<Prize>,
        sortOption: SortOption,
    ): List<Prize> =
        when (sortOption) {
            SortOption.CREATION_DATE -> prizes.sortedByDescending { it.createdAt }
            SortOption.POINTS -> prizes.sortedByDescending { it.cost }
            SortOption.ALPHABETICAL -> prizes.sortedBy { it.name }
        }
}
