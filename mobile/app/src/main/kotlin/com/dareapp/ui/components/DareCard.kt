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
import com.dareapp.ui.theme.NoirColors
import com.dareapp.ui.theme.NoirDimens
import com.dareapp.ui.theme.seductivePulse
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
        elevation = CardDefaults.cardElevation(defaultElevation = NoirDimens.elevationCard),
        shape = MaterialTheme.shapes.small,
    ) {
        Column(
            modifier = Modifier.padding(NoirDimens.cardPad),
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

                    Spacer(modifier = Modifier.height(NoirDimens.gutter / 3))

                    Text(
                        text = dare.conditions,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    if (dare.isRepeatable) {
                        Spacer(modifier = Modifier.height(NoirDimens.gutter / 3))
                        Text(
                            text = "⟳ Repeatable",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }

                StateChip(state = dare.state.name)
            }

            Spacer(modifier = Modifier.height(NoirDimens.gutter))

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
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(NoirDimens.gutter),
                ) {
                    when (dare.state) {
                        DareState.PROPOSED -> {
                            if (isDarer) {
                                // DARER can approve/reject proposed dares
                                IconButton(
                                    onClick = onApprove,
                                    modifier =
                                        Modifier
                                            .size(NoirDimens.hitArea * 0.67f)
                                            .seductivePulse(),
                                ) {
                                    Icon(
                                        Icons.Default.Check,
                                        contentDescription = "Approve",
                                        tint = NoirColors.SuccessFg,
                                    )
                                }
                                IconButton(
                                    onClick = onReject,
                                    modifier =
                                        Modifier
                                            .size(NoirDimens.hitArea * 0.67f)
                                            .seductivePulse(),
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
                                        modifier =
                                            Modifier
                                                .size(NoirDimens.hitArea * 0.67f)
                                                .seductivePulse(),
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
                                        modifier =
                                            Modifier
                                                .height(NoirDimens.hitArea * 0.67f)
                                                .seductivePulse(),
                                    ) {
                                        Text("Submit Attempt")
                                    }
                                } else {
                                    // DARER can delete active dares
                                    IconButton(
                                        onClick = onDelete,
                                        modifier =
                                            Modifier
                                                .size(NoirDimens.hitArea * 0.67f)
                                                .seductivePulse(),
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
                                        modifier =
                                            Modifier
                                                .height(NoirDimens.hitArea * 0.67f)
                                                .seductivePulse(),
                                    ) {
                                        Text("Complete")
                                    }
                                } else {
                                    // DARER can delete active dares
                                    IconButton(
                                        onClick = onDelete,
                                        modifier =
                                            Modifier
                                                .size(NoirDimens.hitArea * 0.67f)
                                                .seductivePulse(),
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
                                    modifier =
                                        Modifier
                                            .size(NoirDimens.hitArea * 0.67f)
                                            .seductivePulse(),
                                ) {
                                    Icon(
                                        Icons.Default.Check,
                                        contentDescription = "Approve",
                                        tint = NoirColors.SuccessFg,
                                    )
                                }
                                IconButton(
                                    onClick = onReject,
                                    modifier =
                                        Modifier
                                            .size(NoirDimens.hitArea * 0.67f)
                                            .seductivePulse(),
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
                                    modifier =
                                        Modifier
                                            .size(NoirDimens.hitArea * 0.67f)
                                            .seductivePulse(),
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
                                    modifier =
                                        Modifier
                                            .size(NoirDimens.hitArea * 0.67f)
                                            .seductivePulse(),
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
                    Spacer(modifier = Modifier.height(NoirDimens.gutter))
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
    val (displayText, color, satinTint) =
        when (state) {
            "PROPOSED" -> Triple("PROPOSED", MaterialTheme.colorScheme.secondary, NoirColors.GoldTint)
            "ACTIVE" -> Triple("ACTIVE", MaterialTheme.colorScheme.primary, NoirColors.SecondaryTint)
            "IN_REVIEW" -> Triple("IN REVIEW", NoirColors.Gold, NoirColors.GoldTint)
            "COMPLETED" -> Triple("COMPLETED", NoirColors.SuccessFg, NoirColors.SuccessTint)
            "REJECTED" -> Triple("REJECTED", NoirColors.ErrorFg, NoirColors.ErrorTint)
            else -> Triple(state, MaterialTheme.colorScheme.onSurfaceVariant, NoirColors.SecondaryTint)
        }

    Surface(
        color = satinTint,
        shape = MaterialTheme.shapes.small,
        modifier = Modifier.padding(NoirDimens.gutter / 3),
    ) {
        Text(
            text = displayText,
            modifier = Modifier.padding(horizontal = NoirDimens.gutter, vertical = NoirDimens.gutter / 3),
            style = MaterialTheme.typography.labelSmall,
            color = color,
        )
    }
}
