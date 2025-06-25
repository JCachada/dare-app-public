// ABOUTME: Sort and filter controls for dares and prizes lists
// ABOUTME: Provides dropdown menus for sorting by date/points/name and filtering options
package com.dareapp.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

enum class SortOption(
    val displayName: String,
) {
    CREATION_DATE("Creation Date"),
    POINTS("Points"),
    ALPHABETICAL("A-Z"),
}

data class FilterOptions(
    val showOnlyWithComments: Boolean = false,
    val minPoints: Int = 0,
    val maxPoints: Int = 100,
    val proposerFilter: String = "",
)

@Composable
fun SortFilterBar(
    currentSort: SortOption = SortOption.CREATION_DATE,
    currentFilter: FilterOptions = FilterOptions(),
    onSortChange: (SortOption) -> Unit = {},
    onFilterChange: (FilterOptions) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var showSortMenu by remember { mutableStateOf(false) }
    var showFilterMenu by remember { mutableStateOf(false) }

    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Sort button
        OutlinedButton(
            onClick = { showSortMenu = true },
            modifier = Modifier.weight(1f),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Sort,
                contentDescription = "Sort",
            )
            Text(
                text = "Sort: ${currentSort.displayName}",
                modifier = Modifier.padding(start = 4.dp),
            )
        }

        DropdownMenu(
            expanded = showSortMenu,
            onDismissRequest = { showSortMenu = false },
        ) {
            SortOption.values().forEach { option ->
                DropdownMenuItem(
                    text = { Text(option.displayName) },
                    onClick = {
                        onSortChange(option)
                        showSortMenu = false
                    },
                )
            }
        }

        // Filter button
        IconButton(
            onClick = { showFilterMenu = true },
        ) {
            Icon(
                imageVector = Icons.Default.FilterList,
                contentDescription = "Filter",
                tint =
                    if (isFilterActive(currentFilter)) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
            )
        }

        DropdownMenu(
            expanded = showFilterMenu,
            onDismissRequest = { showFilterMenu = false },
        ) {
            DropdownMenuItem(
                text = {
                    Text(
                        if (currentFilter.showOnlyWithComments) {
                            "✓ With Comments Only"
                        } else {
                            "With Comments Only"
                        },
                    )
                },
                onClick = {
                    onFilterChange(
                        currentFilter.copy(
                            showOnlyWithComments = !currentFilter.showOnlyWithComments,
                        ),
                    )
                },
            )

            DropdownMenuItem(
                text = { Text("Points: ${currentFilter.minPoints}-${currentFilter.maxPoints}") },
                onClick = {
                    // TODO: Open points range dialog
                },
            )

            if (isFilterActive(currentFilter)) {
                DropdownMenuItem(
                    text = { Text("Clear Filters") },
                    onClick = {
                        onFilterChange(FilterOptions())
                        showFilterMenu = false
                    },
                )
            }
        }
    }
}

private fun isFilterActive(filter: FilterOptions): Boolean =
    filter.showOnlyWithComments ||
        filter.minPoints > 0 ||
        filter.maxPoints < 100 ||
        filter.proposerFilter.isNotEmpty()
