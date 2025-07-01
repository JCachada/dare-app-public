// ABOUTME: Main activity for Dare App with Jetpack Compose
// ABOUTME: Entry point for the application with session management UI
package com.dareapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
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
    MaterialTheme {
        content()
    }
}

@Preview(showBackground = true)
@Composable
fun DareAppNavigationPreview() {
    DareAppTheme {
        DareAppNavigation()
    }
}
