// ABOUTME: In-app notification banner component for displaying notifications
// ABOUTME: Shows notifications with appropriate styling and dismissal actions
package com.dareapp.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.dareapp.data.notifications.InAppNotification
import com.dareapp.data.notifications.NotificationType
import com.dareapp.ui.theme.NoirColors
import com.dareapp.ui.theme.seductivePulse
import kotlinx.coroutines.delay

@Composable
fun NotificationBanner(
    notification: InAppNotification?,
    onDismiss: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = notification != null,
        enter = slideInVertically() + fadeIn(),
        exit = slideOutVertically() + fadeOut(),
        modifier = modifier,
    ) {
        notification?.let { notif ->
            // Auto-dismiss after 5 seconds
            LaunchedEffect(notif.id) {
                delay(5000)
                onDismiss(notif.id)
            }

            Card(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                shape = RoundedCornerShape(8.dp),
                colors =
                    CardDefaults.cardColors(
                        containerColor = getNotificationColor(notif.type),
                    ),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            ) {
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = getNotificationIcon(notif.type),
                        contentDescription = null,
                        tint = getNotificationTextColor(notif.type),
                    )

                    Column(
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(
                            text = notif.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = getNotificationTextColor(notif.type),
                        )
                        Text(
                            text = notif.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = getNotificationTextColor(notif.type).copy(alpha = 0.9f),
                        )
                    }

                    IconButton(
                        onClick = { onDismiss(notif.id) },
                        modifier = Modifier.seductivePulse(),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Dismiss",
                            tint = getNotificationTextColor(notif.type),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun getNotificationColor(type: NotificationType): Color =
    when (type) {
        NotificationType.DARE_COMPLETED -> NoirColors.SecondaryTint
        NotificationType.POINTS_AWARDED -> NoirColors.SuccessTint
        NotificationType.PRIZE_REDEEMED -> NoirColors.GoldTint
        NotificationType.SESSION_UPDATE -> NoirColors.InfoTint
        NotificationType.ERROR -> NoirColors.ErrorTint
    }

@Composable
private fun getNotificationTextColor(type: NotificationType): Color =
    when (type) {
        NotificationType.DARE_COMPLETED -> MaterialTheme.colorScheme.primary
        NotificationType.POINTS_AWARDED -> NoirColors.SuccessFg
        NotificationType.PRIZE_REDEEMED -> NoirColors.Gold
        NotificationType.SESSION_UPDATE -> NoirColors.InfoFg
        NotificationType.ERROR -> NoirColors.ErrorFg
    }

private fun getNotificationIcon(type: NotificationType): ImageVector =
    when (type) {
        NotificationType.DARE_COMPLETED -> Icons.Default.CheckCircle
        NotificationType.POINTS_AWARDED -> Icons.Default.Star
        NotificationType.PRIZE_REDEEMED -> Icons.Default.Star
        NotificationType.SESSION_UPDATE -> Icons.Default.Info
        NotificationType.ERROR -> Icons.Default.Error
    }
