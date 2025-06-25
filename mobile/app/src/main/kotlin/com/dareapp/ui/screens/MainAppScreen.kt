// ABOUTME: Main app screen with bottom navigation between Dares, Prizes, and Settings
// ABOUTME: Central hub for the paired app experience with tab navigation
package com.dareapp.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import com.dareapp.data.dares.DaresRepository
import com.dareapp.data.prizes.PrizesRepository
import com.dareapp.data.websocket.WebSocketManager

data class BottomNavItem(
    val title: String,
    val icon: ImageVector,
    val screen: @Composable () -> Unit,
)

@Composable
fun MainAppScreen() {
    val context = LocalContext.current
    var selectedTabIndex by remember { mutableIntStateOf(0) }

    // Create shared repositories and WebSocket manager
    val daresRepository = remember { DaresRepository(context) }
    val prizesRepository = remember { PrizesRepository(context) }
    val webSocketManager =
        remember {
            WebSocketManager(context, daresRepository, prizesRepository)
        }

    // TODO: Get these from session state
    val sessionId = "sample-session-id"
    val deviceId = "sample-device-id"

    // Connect WebSocket when screen starts
    LaunchedEffect(Unit) {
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
                icon = Icons.Default.Assignment,
                screen = { DaresScreenWithRepository(daresRepository) },
            ),
            BottomNavItem(
                title = "Prizes",
                icon = Icons.Default.Inventory,
                screen = { PrizesScreenWithRepository(prizesRepository) },
            ),
            BottomNavItem(
                title = "Settings",
                icon = Icons.Default.Settings,
                screen = { SettingsScreen() },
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
        }
    }
}
