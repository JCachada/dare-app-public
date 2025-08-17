// ABOUTME: Main activity for Dare App with Jetpack Compose
// ABOUTME: Entry point for the application with session management UI
package com.dareapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.dareapp.data.common.DeviceRole
import com.dareapp.data.sessions.SessionRepository
import com.dareapp.ui.screens.DaresScreen
import com.dareapp.ui.screens.MainAppScreen
import com.dareapp.ui.screens.PairingScreen
import com.dareapp.ui.screens.PickRoleScreen
import com.dareapp.ui.screens.PrizesScreen
import com.dareapp.ui.screens.SettingsScreen
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DareAppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    DareAppNavigation()
                }
            }
        }
    }
}

@Composable
fun DareAppNavigation() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val sessionRepository = remember { SessionRepository(context) }
    val sessionState by sessionRepository.sessionState.collectAsState()
    val scope = rememberCoroutineScope()

    // Navigate based on session state
    LaunchedEffect(sessionState.sessionId, sessionState.isRestoredFromPersistence) {
        if (sessionState.sessionId != null && sessionState.deviceId != null) {
            if (sessionState.isRestoredFromPersistence) {
                // If session was restored from persistence, go directly to main app
                navController.navigate("main_app") {
                    popUpTo("pick_role") { inclusive = true }
                }
            } else {
                // If session was just created, go to pairing screen first
                navController.navigate("pairing/${sessionState.sessionId}/${sessionState.role?.name}")
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = "pick_role",
    ) {
        composable("pick_role") {
            PickRoleScreen(
                onRoleSelected = { role: DeviceRole, friendlyName: String ->
                    scope.launch {
                        sessionRepository.createSession(role, friendlyName)
                    }
                },
                onJoinSession = { sessionId: String, role: DeviceRole, friendlyName: String ->
                    scope.launch {
                        sessionRepository.joinSession(sessionId, role, friendlyName)
                    }
                },
                isLoading = sessionState.isLoading,
                error = sessionState.error,
            )
        }

        composable("pairing/{sessionId}/{role}") { backStackEntry ->
            val sessionId = backStackEntry.arguments?.getString("sessionId") ?: ""
            val role = backStackEntry.arguments?.getString("role") ?: ""

            PairingScreen(
                sessionId = sessionId,
                deviceRole = role,
                onPairingComplete = {
                    navController.navigate("main_app") {
                        popUpTo("pick_role") { inclusive = true }
                    }
                },
            )
        }

        composable("main_app") {
            MainAppScreen(
                sessionId = sessionState.sessionId ?: "",
                deviceId = sessionState.deviceId ?: "",
                role = sessionState.role,
                friendlyName = sessionState.friendlyName,
                onResetPairing = {
                    sessionRepository.clearSession()
                    navController.navigate("pick_role") {
                        popUpTo(0) { inclusive = true }
                    }
                },
            )
        }

        composable("dares") {
            DaresScreen()
        }

        composable("prizes") {
            PrizesScreen()
        }

        composable("settings") {
            SettingsScreen()
        }
    }
}

@Composable
fun DareAppTheme(content: @Composable () -> Unit) {
    val darkSensualColors =
        darkColorScheme(
            // Primary - Bronze/gold accent, warmer but not flashy
            primary = Color(0xFFB08D57), // Bronze/gold accent
            onPrimary = Color(0xFF1E1E1E), // Dark grey for text/icons on bronze
            primaryContainer = Color(0xFF8A6F43), // Darker bronze container
            onPrimaryContainer = Color(0xFFE0E0E0), // Light grey on bronze container
            // Secondary - Muted wine red, elegant but restrained
            secondary = Color(0xFF7E223D), // Muted wine red
            onSecondary = Color(0xFFE6E6E6), // Light grey for readability on red
            secondaryContainer = Color(0xFF5D1A2E), // Darker wine container
            onSecondaryContainer = Color(0xFFE6E6E6), // Light grey on wine container
            // Tertiary - Copper/earthy bronze supporting accent
            tertiary = Color(0xFF8C5A3C), // Copper/earthy bronze
            onTertiary = Color(0xFFE6E6E6), // Light grey for readability
            tertiaryContainer = Color(0xFF6B442D), // Darker copper container
            onTertiaryContainer = Color(0xFFE6E6E6), // Light grey on copper container
            // Background - Standard dark grey for comfort
            background = Color(0xFF121212), // Standard dark grey
            onBackground = Color(0xFFE0E0E0), // Light grey for body text
            // Surface - Material 3 standard card surfaces
            surface = Color(0xFF1E1E1E), // Slightly lighter card surfaces
            onSurface = Color(0xFFE0E0E0), // Text/icons on surface
            surfaceVariant = Color(0xFF2A2A2A), // Surface variant
            onSurfaceVariant = Color(0xFFB0B0B0), // Text on surface variants
            // Outline - Neutral divider lines
            outline = Color(0xFF8E8E8E), // Neutral divider lines
            outlineVariant = Color(0xFF6E6E6E), // Subtle variant borders
            // Error colors - keep semantic red
            error = Color(0xFFF44336), // Standard red for errors
            onError = Color(0xFFFFFFFF), // White text on error
            errorContainer = Color(0xFF5D1A2E), // Dark wine for error containers
            onErrorContainer = Color(0xFFFFB3C1), // Light text on error containers
        )

    MaterialTheme(
        colorScheme = darkSensualColors,
        content = content,
    )
}

@Preview(showBackground = true)
@Composable
fun DareAppNavigationPreview() {
    DareAppTheme {
        DareAppNavigation()
    }
}
