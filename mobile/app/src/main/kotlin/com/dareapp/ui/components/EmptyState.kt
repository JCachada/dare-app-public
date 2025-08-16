// ABOUTME: Empty state component with Material Icons for various scenarios
// ABOUTME: Shows appropriate icon, title, and description when lists are empty
package com.dareapp.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

enum class EmptyStateType(
    val icon: ImageVector,
    val title: String,
    val description: String,
) {
    NO_DARES(
        icon = Icons.AutoMirrored.Filled.Assignment,
        title = "No Dares Yet",
        description = "Create your first dare to get started! Tap the + button to add one.",
    ),
    NO_ACTIVE_DARES(
        icon = Icons.AutoMirrored.Filled.Assignment,
        title = "No Active Dares",
        description = "All dares are completed or proposed. Great work!",
    ),
    NO_PROPOSED_DARES(
        icon = Icons.AutoMirrored.Filled.Assignment,
        title = "No Proposed Dares",
        description = "No dares waiting for approval. Create a new one to get started.",
    ),
    NO_COMPLETED_DARES(
        icon = Icons.Default.Star,
        title = "No History Dares",
        description = "Complete some dares and submit attempts to see your history here.",
    ),
    NO_PRIZES(
        icon = Icons.Default.Inventory,
        title = "No Prizes Yet",
        description = "Add some prizes to make completing dares more rewarding!",
    ),
    NO_ACTIVE_PRIZES(
        icon = Icons.Default.Inventory,
        title = "No Available Prizes",
        description = "All prizes have been redeemed or are awaiting approval.",
    ),
    NO_PROPOSED_PRIZES(
        icon = Icons.Default.Inventory,
        title = "No Proposed Prizes",
        description = "No prizes waiting for approval. Add some rewards!",
    ),
    NO_REDEEMED_PRIZES(
        icon = Icons.Default.Star,
        title = "No Redeemed Prizes",
        description = "Complete dares to earn points and redeem prizes.",
    ),
    FILTERED_EMPTY(
        icon = Icons.Default.FilterList,
        title = "No Results Found",
        description = "Try adjusting your filters or search criteria.",
    ),
}

private fun getRoleAwareDescription(
    type: EmptyStateType,
    isDarer: Boolean,
): String =
    when (type) {
        EmptyStateType.NO_COMPLETED_DARES -> {
            if (isDarer) {
                "Wait for the dare doer to complete dares and submit attempts to see history here."
            } else {
                "Complete some dares and submit attempts to see your history here."
            }
        }
        EmptyStateType.NO_PROPOSED_DARES -> {
            if (isDarer) {
                "Wait for the dare doer to propose new dares."
            } else {
                "No dares waiting for approval. Create a new one to get started."
            }
        }
        EmptyStateType.NO_ACTIVE_DARES -> {
            if (isDarer) {
                "No active dares yet. Create a dare for the dare doer or approve proposed dares to get started!"
            } else {
                "All dares are completed or proposed. Great work!"
            }
        }
        EmptyStateType.NO_DARES -> {
            if (isDarer) {
                "No dares yet. Create a dare for the dare doer or wait for them to propose some dares."
            } else {
                "Propose your first dare to get started! Tap the + button to add one."
            }
        }
        else -> type.description // Use default for prizes and other types
    }

@Composable
fun EmptyState(
    type: EmptyStateType,
    modifier: Modifier = Modifier,
    isDarer: Boolean = false,
) {
    Card(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(vertical = 32.dp),
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
            ),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = type.icon,
                contentDescription = type.title,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.primary,
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = type.title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = getRoleAwareDescription(type, isDarer),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
