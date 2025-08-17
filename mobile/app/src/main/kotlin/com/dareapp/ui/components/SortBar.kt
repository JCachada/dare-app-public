// ABOUTME: Sort controls for dares and prizes lists
// ABOUTME: Provides dropdown menu for sorting by date/points/name
package com.dareapp.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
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
import com.dareapp.ui.theme.NoirColors
import com.dareapp.ui.theme.NoirDimens
import com.dareapp.ui.theme.seductivePulse

enum class SortOption(
    val displayName: String,
) {
    CREATION_DATE("Creation Date"),
    POINTS("Points"),
    ALPHABETICAL("A-Z"),
}

@Composable
fun SortBar(
    currentSort: SortOption = SortOption.CREATION_DATE,
    onSortChange: (SortOption) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var showSortMenu by remember { mutableStateOf(false) }

    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = NoirDimens.gutter, vertical = NoirDimens.gutter / 3),
        horizontalArrangement = Arrangement.spacedBy(NoirDimens.gutter),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Sort button
        OutlinedButton(
            onClick = { showSortMenu = true },
            modifier =
                Modifier
                    .fillMaxWidth()
                    .seductivePulse()
                    .border(
                        width = NoirDimens.borderWidth,
                        color = NoirColors.BorderSecondary,
                        shape = MaterialTheme.shapes.small,
                    ),
            colors =
                ButtonDefaults.outlinedButtonColors(
                    containerColor = NoirColors.SecondaryTint,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                ),
            shape = MaterialTheme.shapes.small,
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Sort,
                contentDescription = "Sort",
                tint = NoirColors.Gold,
            )
            Text(
                text = "Sort: ${currentSort.displayName}",
                modifier = Modifier.padding(start = NoirDimens.gutter / 3),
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
    }
}
