// ABOUTME: Settings screen for app configuration and notification preferences
// ABOUTME: Displays session info, notification settings, and app actions
package com.dareapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dareapp.data.notifications.NotificationPreference

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    sessionId: String? = null,
    deviceId: String? = null,
    deviceRole: String? = null,
    friendlyName: String? = null,
    notificationPreferences: List<NotificationPreference> = emptyList(),
    onBackClick: () -> Unit = {},
    onCopySessionId: () -> Unit = {},
    onToggleNotification: (String, Boolean) -> Unit = { _, _ -> },
    onResetPairing: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                        )
                    }
                },
            )
        },
    ) { paddingValues ->
        LazyColumn(
            modifier =
                modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Session Information
            item {
                SessionInfoCard(
                    sessionId = sessionId,
                    deviceId = deviceId,
                    deviceRole = deviceRole,
                    friendlyName = friendlyName,
                    onCopySessionId = onCopySessionId,
                )
            }

            // Notification Preferences
            item {
                NotificationPreferencesCard(
                    preferences = notificationPreferences,
                    onToggleNotification = onToggleNotification,
                )
            }

            // App Actions
            item {
                AppActionsCard(
                    onResetPairing = onResetPairing,
                )
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun SessionInfoCard(
    sessionId: String?,
    deviceId: String?,
    deviceRole: String?,
    friendlyName: String?,
    onCopySessionId: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
            ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Session Info",
                    tint = MaterialTheme.colorScheme.primary,
                )
                Spacer(modifier = Modifier.padding(4.dp))
                Text(
                    text = "Session Information",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (sessionId != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Session ID",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = sessionId.take(8) + "...",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }

                    IconButton(onClick = onCopySessionId) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy Session ID",
                        )
                    }
                }
            }

            if (deviceId != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Device ID",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = deviceId.take(8) + "...",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }

            if (deviceRole != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Role",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text =
                        when (deviceRole) {
                            "DARER" -> "Darer"
                            "DOER" -> "Dare Doer"
                            else -> deviceRole
                        },
                    style = MaterialTheme.typography.bodyMedium,
                )
            }

            if (friendlyName != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Device Name",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = friendlyName,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

@Composable
private fun NotificationPreferencesCard(
    preferences: List<NotificationPreference>,
    onToggleNotification: (String, Boolean) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Default.Notifications,
                    contentDescription = "Notifications",
                    tint = MaterialTheme.colorScheme.primary,
                )
                Spacer(modifier = Modifier.padding(4.dp))
                Text(
                    text = "In App Notifications",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Default notification types if no preferences loaded
            val defaultTypes =
                listOf(
                    "dare.proposed" to "New Dare Proposals",
                    "dare.approved" to "Dare Approvals",
                    "dare.completed" to "Dare Completions",
                    "prize.proposed" to "New Prize Proposals",
                    "prize.approved" to "Prize Approvals",
                    "points.awarded" to "Points Awarded",
                )

            defaultTypes.forEach { (eventType, displayName) ->
                val preference = preferences.find { it.eventType == eventType }
                val isEnabled = preference?.pushEnabled ?: false

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = displayName,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f),
                    )

                    Switch(
                        checked = isEnabled,
                        onCheckedChange = { enabled ->
                            onToggleNotification(eventType, enabled)
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun AppActionsCard(onResetPairing: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
        ) {
            Text(
                text = "App Actions",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = onResetPairing,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                    contentDescription = "Reset Pairing",
                )
                Spacer(modifier = Modifier.padding(4.dp))
                Text("Reset Pairing")
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "This will disconnect from the current session and allow you to pair with a new session.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
