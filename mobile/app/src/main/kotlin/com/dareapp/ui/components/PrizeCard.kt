// ABOUTME: Reusable card component for displaying prize information
// ABOUTME: Shows prize details with state-appropriate action buttons
package com.dareapp.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ShoppingCart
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dareapp.data.prizes.Prize
import com.dareapp.data.prizes.PrizeState
import com.dareapp.ui.theme.NoirColors
import com.dareapp.ui.theme.NoirDimens
import com.dareapp.ui.theme.seductivePulse

@Composable
fun PrizeCard(
    prize: Prize,
    onApprove: () -> Unit = {},
    onReject: () -> Unit = {},
    onRedeem: () -> Unit = {},
    onDelete: () -> Unit = {},
    isDarer: Boolean = false,
    currentPoints: Int = 0,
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
                        text = prize.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )

                    Spacer(modifier = Modifier.height(NoirDimens.gutter / 3))

                    Text(
                        text = "Cost: ${prize.cost} points",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                    )
                }

                StateChip(state = prize.state.name)
            }

            if (prize.description.isNotBlank()) {
                Spacer(modifier = Modifier.height(NoirDimens.gutter))
                Text(
                    text = prize.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            prize.comments?.let { comments ->
                if (comments.isNotBlank()) {
                    Spacer(modifier = Modifier.height(NoirDimens.gutter))
                    Text(
                        text = "Comments: $comments",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontStyle = FontStyle.Italic,
                    )
                }
            }

            Spacer(modifier = Modifier.height(NoirDimens.rowGap))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                when (prize.state) {
                    PrizeState.PROPOSED -> {
                        // Only Darers can approve/reject proposed prizes
                        if (isDarer) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(NoirDimens.gutter),
                            ) {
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
                                        tint = MaterialTheme.colorScheme.primary,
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
                            }
                        }
                    }
                    PrizeState.AVAILABLE -> {
                        // Only Doers can redeem available prizes
                        if (!isDarer) {
                            val hasEnoughPoints = currentPoints >= prize.cost
                            Button(
                                onClick = { if (hasEnoughPoints) onRedeem() },
                                enabled = hasEnoughPoints,
                                modifier =
                                    Modifier
                                        .height(NoirDimens.hitArea * 0.75f)
                                        .seductivePulse(),
                            ) {
                                Icon(
                                    Icons.Default.ShoppingCart,
                                    contentDescription = null,
                                    modifier = Modifier.size(NoirDimens.iconChip),
                                )
                                Spacer(modifier = Modifier.width(NoirDimens.gutter / 3))
                                Text(if (hasEnoughPoints) "Redeem" else "Not enough points")
                            }
                        }
                    }
                    else -> {
                        // Only DARER can delete redeemed or rejected prizes
                        if (isDarer) {
                            IconButton(
                                onClick = onDelete,
                                modifier =
                                    Modifier
                                        .size(32.dp)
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
    }
}

@Composable
private fun StateChip(state: String) {
    val (color, satinTint) =
        when (state) {
            "PROPOSED" -> MaterialTheme.colorScheme.secondary to NoirColors.GoldTint
            "AVAILABLE" -> MaterialTheme.colorScheme.primary to NoirColors.SecondaryTint
            "REDEEMED" -> NoirColors.Gold to NoirColors.GoldTint
            "REJECTED" -> NoirColors.ErrorFg to NoirColors.ErrorTint
            else -> MaterialTheme.colorScheme.onSurfaceVariant to NoirColors.SecondaryTint
        }

    Surface(
        color = satinTint,
        shape = MaterialTheme.shapes.small,
        modifier = Modifier.padding(NoirDimens.gutter / 3),
    ) {
        Text(
            text = state,
            modifier = Modifier.padding(horizontal = NoirDimens.gutter, vertical = NoirDimens.gutter / 3),
            style = MaterialTheme.typography.labelSmall,
            color = color,
        )
    }
}
