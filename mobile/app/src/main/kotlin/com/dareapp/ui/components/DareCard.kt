// ABOUTME: Reusable card component for displaying dare information
// ABOUTME: Shows dare details with state-appropriate action buttons
package com.dareapp.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dareapp.data.dares.Dare
import com.dareapp.data.dares.DareState

@Composable
fun DareCard(
    dare: Dare,
    onApprove: () -> Unit = {},
    onReject: () -> Unit = {},
    onComplete: () -> Unit = {},
    onSubmitAttempt: () -> Unit = {},
    onViewAttempts: () -> Unit = {},
    onDelete: () -> Unit = {},
    onAwardPoints: (Dare) -> Unit = {},
    isDarer: Boolean = false,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = dare.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = dare.conditions,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    if (dare.isRepeatable) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "⟳ Repeatable",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }

                StateChip(state = dare.state.name)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${dare.points} points",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.primary,
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    when (dare.state) {
                        DareState.PROPOSED -> {
                            // Only DARER can approve/reject proposed dares
                            if (isDarer) {
                                IconButton(
                                    onClick = onApprove,
                                    modifier = Modifier.size(32.dp),
                                ) {
                                    Icon(
                                        Icons.Default.Check,
                                        contentDescription = "Approve",
                                        tint = MaterialTheme.colorScheme.primary,
                                    )
                                }
                                IconButton(
                                    onClick = onReject,
                                    modifier = Modifier.size(32.dp),
                                ) {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = "Reject",
                                        tint = MaterialTheme.colorScheme.error,
                                    )
                                }
                            }
                        }
                        DareState.ACTIVE -> {
                            if (dare.isRepeatable) {
                                // For repeatable dares, show different buttons based on role
                                if (isDarer) {
                                    Button(
                                        onClick = onViewAttempts,
                                        modifier = Modifier.height(32.dp),
                                    ) {
                                        Text("View Attempts")
                                    }
                                } else {
                                    Button(
                                        onClick = onSubmitAttempt,
                                        modifier = Modifier.height(32.dp),
                                    ) {
                                        Text("Submit Attempt")
                                    }
                                }
                            } else {
                                // For regular dares, show complete button
                                Button(
                                    onClick = onComplete,
                                    modifier = Modifier.height(32.dp),
                                ) {
                                    Text("Complete")
                                }
                            }
                        }
                        DareState.COMPLETED -> {
                            if (isDarer) {
                                Button(
                                    onClick = { onAwardPoints(dare) },
                                    modifier = Modifier.height(32.dp),
                                ) {
                                    Text("Award Points")
                                }
                            } else {
                                // Completed dares can be deleted
                                IconButton(
                                    onClick = onDelete,
                                    modifier = Modifier.size(32.dp),
                                ) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "Delete",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                        else -> {
                            // Rejected dares can be deleted
                            IconButton(
                                onClick = onDelete,
                                modifier = Modifier.size(32.dp),
                            ) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "Delete",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }

            dare.comments?.let { comments ->
                if (comments.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Comments: $comments",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun StateChip(state: String) {
    val color =
        when (state) {
            "PROPOSED" -> MaterialTheme.colorScheme.tertiary
            "ACTIVE" -> MaterialTheme.colorScheme.primary
            "COMPLETED" -> MaterialTheme.colorScheme.secondary
            "REJECTED" -> MaterialTheme.colorScheme.error
            else -> MaterialTheme.colorScheme.outline
        }

    Surface(
        color = color.copy(alpha = 0.1f),
        shape = MaterialTheme.shapes.small,
        modifier = Modifier.padding(4.dp),
    ) {
        Text(
            text = state,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            color = color,
        )
    }
}
