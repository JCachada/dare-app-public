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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dareapp.data.dares.Dare
import com.dareapp.data.dares.DareState
import com.dareapp.utils.DateUtils

@Composable
fun DareCard(
    dare: Dare,
    onApprove: () -> Unit = {},
    onReject: () -> Unit = {},
    onComplete: () -> Unit = {},
    onSubmitAttempt: () -> Unit = {},
    onDelete: () -> Unit = {},
    isDarer: Boolean = false,
    deviceId: String = "",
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

            // Add completion timestamp for completed dares
            if (dare.state == DareState.COMPLETED) {
                Text(
                    text = "Completed: ${DateUtils.formatUserFriendly(dare.updatedAt)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(4.dp))
            }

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
                            if (isDarer) {
                                // DARER can approve/reject proposed dares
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
                            } else {
                                // DOER can withdraw (delete) their own proposed dares
                                if (dare.proposerDeviceId == deviceId) {
                                    IconButton(
                                        onClick = onDelete,
                                        modifier = Modifier.size(32.dp),
                                    ) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = "Withdraw",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                        DareState.ACTIVE -> {
                            if (dare.isRepeatable) {
                                // For repeatable dares, only DOER can submit attempts
                                if (!isDarer) {
                                    Button(
                                        onClick = onSubmitAttempt,
                                        modifier = Modifier.height(32.dp),
                                    ) {
                                        Text("Submit Attempt")
                                    }
                                } else {
                                    // DARER can delete active dares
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
                            } else {
                                // For regular dares, only DOER can complete them
                                if (!isDarer) {
                                    Button(
                                        onClick = onComplete,
                                        modifier = Modifier.height(32.dp),
                                    ) {
                                        Text("Complete")
                                    }
                                } else {
                                    // DARER can delete active dares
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
                        DareState.IN_REVIEW -> {
                            if (isDarer) {
                                // DARER can approve (complete) or reject submitted dares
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
                            } else {
                                // DOER has submitted for review, no actions available
                                Text(
                                    text = "Awaiting review",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        DareState.COMPLETED -> {
                            // Points are automatically awarded when DARER approves completion
                            // DARER can delete completed dares
                            if (isDarer) {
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
                            // Rejected dares can be deleted by DARER only
                            if (isDarer) {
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
    val (displayText, color) =
        when (state) {
            "PROPOSED" -> "PROPOSED" to MaterialTheme.colorScheme.tertiary
            "ACTIVE" -> "ACTIVE" to MaterialTheme.colorScheme.primary
            "IN_REVIEW" -> "IN REVIEW" to Color.Gray
            "COMPLETED" -> "COMPLETED" to Color(0xFF4CAF50) // Green
            "REJECTED" -> "REJECTED" to MaterialTheme.colorScheme.error
            else -> state to MaterialTheme.colorScheme.outline
        }

    Surface(
        color = color.copy(alpha = 0.1f),
        shape = MaterialTheme.shapes.small,
        modifier = Modifier.padding(4.dp),
    ) {
        Text(
            text = displayText,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            color = color,
        )
    }
}
