// ABOUTME: Main app screen with bottom navigation between Dares, Prizes, and Settings
// ABOUTME: Central hub for the paired app experience with tab navigation
package com.dareapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dareapp.data.common.DeviceRole
import com.dareapp.data.dares.DaresRepositoryFactory
import com.dareapp.data.notifications.NotificationHistoryRepository
import com.dareapp.data.notifications.NotificationPreferenceRepository
import com.dareapp.data.notifications.NotificationRepository
import com.dareapp.data.points.PointsRepository
import com.dareapp.data.prizes.PrizesRepository
import com.dareapp.data.websocket.WebSocketManager
import com.dareapp.ui.components.NotificationBanner
import com.dareapp.ui.theme.NoirColors
import com.dareapp.ui.theme.NoirDimens
import kotlinx.coroutines.launch

data class BottomNavItem(
    val title: String,
    val icon: ImageVector,
    val screen: @Composable () -> Unit,
)

@Composable
fun MainAppScreen(
    sessionId: String,
    deviceId: String,
    role: DeviceRole?,
    friendlyName: String? = null,
    onResetPairing: () -> Unit = {},
) {
    val context = LocalContext.current
    var selectedTabIndex by remember { mutableIntStateOf(0) }

    // Create shared repositories and WebSocket manager
    val daresRepository = remember { DaresRepositoryFactory.create(context) }
    val prizesRepository = remember { PrizesRepository(context) }
    val pointsRepository = remember { PointsRepository(context) }
    val notificationRepository = remember { NotificationRepository() }
    val notificationHistoryRepository = remember { NotificationHistoryRepository(context) }
    val notificationPreferenceRepository = remember { NotificationPreferenceRepository(context) }
    val webSocketManager =
        remember {
            WebSocketManager(context, daresRepository, prizesRepository, notificationRepository)
        }

    val realtimeNotifications by notificationRepository.notifications.collectAsState()
    val currentNotification = realtimeNotifications.firstOrNull()

    val unreadCount by notificationHistoryRepository.unreadCount.collectAsState()

    // Set up callback to mark banner notifications as read in persistent list
    LaunchedEffect(notificationRepository, notificationHistoryRepository) {
        notificationRepository.onNotificationDisplayed = { inAppNotification ->
            kotlinx.coroutines.MainScope().launch {
                notificationHistoryRepository.markAsReadByMessage(inAppNotification.message, deviceId)
            }
        }
    }

    // Connect WebSocket when screen starts
    LaunchedEffect(sessionId, deviceId) {
        webSocketManager.connect(sessionId, deviceId)
    }

    // Fetch notification history when screen starts
    LaunchedEffect(sessionId, deviceId) {
        notificationHistoryRepository.fetchNotifications(sessionId, deviceId)
    }

    // Auto-fetch notifications when navigating between tabs
    LaunchedEffect(selectedTabIndex) {
        // Fetch notifications when switching to any tab (to catch updates that happened while on other tabs)
        notificationHistoryRepository.fetchNotifications(sessionId, deviceId)
    }

    // Track previous tab to handle marking notifications as read when navigating away
    var previousTabIndex by remember { mutableIntStateOf(0) }

    // Mark notifications as read when navigating away from notifications tab
    LaunchedEffect(selectedTabIndex) {
        // If we're navigating away from notifications tab (index 2) and there were unread notifications
        if (previousTabIndex == 2 && selectedTabIndex != 2 && unreadCount > 0) {
            notificationHistoryRepository.markAllAsRead(sessionId, deviceId)
        }
        previousTabIndex = selectedTabIndex
    }

    // Disconnect WebSocket when screen is disposed
    DisposableEffect(Unit) {
        onDispose {
            webSocketManager.disconnect()
        }
    }

    val navigationItems =
        listOf(
            BottomNavItem(
                title = "Dares",
                icon = Icons.AutoMirrored.Filled.Assignment,
                screen = { DaresScreenWithRepository(daresRepository, pointsRepository, sessionId, deviceId, role, friendlyName) },
            ),
            BottomNavItem(
                title = "Prizes",
                icon = Icons.Default.Inventory,
                screen = { PrizesScreenWithRepository(prizesRepository, pointsRepository, sessionId, deviceId, role, friendlyName) },
            ),
            BottomNavItem(
                title = "Notifications",
                icon = Icons.Default.Notifications,
                screen = {
                    NotificationsScreenWithRepository(
                        notificationHistoryRepository,
                        sessionId,
                        deviceId,
                    )
                },
            ),
            BottomNavItem(
                title = "Settings",
                icon = Icons.Default.Settings,
                screen = {
                    SettingsScreenWithRepository(
                        sessionId,
                        deviceId,
                        role?.name,
                        friendlyName,
                        notificationPreferenceRepository,
                        onResetPairing = onResetPairing,
                    )
                },
            ),
        )

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
                tonalElevation = 0.dp,
                modifier =
                    Modifier.border(
                        width = NoirDimens.borderWidth,
                        color = NoirColors.BorderSubtle,
                    ),
            ) {
                navigationItems.forEachIndexed { index, item ->
                    NavigationBarItem(
                        icon = {
                            Box {
                                Icon(
                                    item.icon,
                                    contentDescription = item.title,
                                    modifier = Modifier.size(NoirDimens.iconNav),
                                )
                                // Show unread badge for notifications tab
                                if (item.title == "Notifications" && unreadCount > 0) {
                                    Box(
                                        modifier =
                                            Modifier
                                                .size(16.dp)
                                                .offset(x = 12.dp, y = (-4).dp)
                                                .background(
                                                    color = NoirColors.Accent,
                                                    shape = CircleShape,
                                                ),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = if (unreadCount > 99) "99+" else unreadCount.toString(),
                                            color = Color.White,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                }
                            }
                        },
                        label = {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.labelMedium,
                            )
                        },
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index },
                    )
                }
            }
        },
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            navigationItems[selectedTabIndex].screen()

            // Show notification banner at the top
            NotificationBanner(
                notification = currentNotification,
                onDismiss = { notificationId ->
                    notificationRepository.dismissNotification(notificationId)
                },
                modifier = Modifier.align(Alignment.TopCenter),
            )
        }
    }
}

@Composable
private fun SettingsScreenWithRepository(
    sessionId: String,
    deviceId: String,
    deviceRole: String?,
    friendlyName: String?,
    notificationPreferenceRepository: NotificationPreferenceRepository,
    onResetPairing: () -> Unit = {},
) {
    val preferences by notificationPreferenceRepository.preferences.collectAsState()
    val coroutineScope = rememberCoroutineScope()
    val clipboardManager = LocalClipboardManager.current

    // Load preferences when the screen is first displayed
    LaunchedEffect(deviceId) {
        notificationPreferenceRepository.loadPreferences(deviceId)
    }

    SettingsScreen(
        sessionId = sessionId,
        deviceId = deviceId,
        deviceRole = deviceRole,
        friendlyName = friendlyName,
        notificationPreferences = preferences,
        onCopySessionId = {
            clipboardManager.setText(AnnotatedString(sessionId))
        },
        onToggleNotification = { eventType, enabled ->
            coroutineScope.launch {
                notificationPreferenceRepository.updatePreference(deviceId, eventType, enabled)
            }
        },
        onResetPairing = onResetPairing,
    )
}

@Composable
private fun NotificationsScreenWithRepository(
    notificationHistoryRepository: NotificationHistoryRepository,
    sessionId: String,
    deviceId: String,
) {
    val notifications by notificationHistoryRepository.notifications.collectAsState()
    val unreadCount by notificationHistoryRepository.unreadCount.collectAsState()
    val isLoading by notificationHistoryRepository.isLoading.collectAsState()
    val coroutineScope = rememberCoroutineScope()

    // Notifications are now marked as read when navigating away from this tab (handled in MainAppScreen)

    NotificationsScreen(
        notifications = notifications,
        unreadCount = unreadCount,
        isLoading = isLoading,
        onRefresh = {
            coroutineScope.launch {
                notificationHistoryRepository.fetchNotifications(sessionId, deviceId)
            }
        },
        onMarkAsRead = { notificationId ->
            coroutineScope.launch {
                notificationHistoryRepository.markAsRead(notificationId, deviceId)
            }
        },
        onMarkAllAsRead = {
            coroutineScope.launch {
                notificationHistoryRepository.markAllAsRead(sessionId, deviceId)
            }
        },
    )
}
