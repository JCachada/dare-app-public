// ABOUTME: Main app screen with bottom navigation between Dares, Prizes, and Settings
// ABOUTME: Central hub for the paired app experience with tab navigation
package com.dareapp.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import com.dareapp.data.dares.DaresRepository
import com.dareapp.data.models.DeviceRole
import com.dareapp.data.notifications.NotificationPreferenceRepository
import com.dareapp.data.notifications.NotificationRepository
import com.dareapp.data.points.PointsRepository
import com.dareapp.data.prizes.PrizesRepository
import com.dareapp.data.websocket.WebSocketManager
import com.dareapp.ui.components.NotificationBanner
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
    val daresRepository = remember { DaresRepository(context) }
    val prizesRepository = remember { PrizesRepository(context) }
    val pointsRepository = remember { PointsRepository(context) }
    val notificationRepository = remember { NotificationRepository() }
    val notificationPreferenceRepository = remember { NotificationPreferenceRepository(context) }
    val webSocketManager =
        remember {
            WebSocketManager(context, daresRepository, prizesRepository, notificationRepository)
        }

    val notifications by notificationRepository.notifications.collectAsState()
    val currentNotification = notifications.firstOrNull()

    // Connect WebSocket when screen starts
    LaunchedEffect(sessionId, deviceId) {
        webSocketManager.connect(sessionId, deviceId)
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
                screen = { DaresScreenWithRepository(daresRepository, pointsRepository, sessionId, deviceId, role) },
            ),
            BottomNavItem(
                title = "Prizes",
                icon = Icons.Default.Inventory,
                screen = { PrizesScreenWithRepository(prizesRepository, pointsRepository, sessionId, deviceId, role) },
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
            NavigationBar {
                navigationItems.forEachIndexed { index, item ->
                    NavigationBarItem(
                        icon = { Icon(item.icon, contentDescription = item.title) },
                        label = { Text(item.title) },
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
    val isLoading by notificationPreferenceRepository.isLoading.collectAsState()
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
        onBackClick = { /* handled by navigation */ },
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
