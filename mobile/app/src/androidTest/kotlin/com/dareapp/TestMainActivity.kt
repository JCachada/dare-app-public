// ABOUTME: Test version of MainActivity for E2E tests
// ABOUTME: Uses TestSessionRepository to avoid real API calls during testing
package com.dareapp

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
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.dareapp.data.models.DeviceRole
import com.dareapp.ui.screens.MainAppScreen
import com.dareapp.ui.screens.PairingScreen
import com.dareapp.ui.screens.PickRoleScreen
import kotlinx.coroutines.launch

@Composable
fun TestDareAppNavigation() {
    val navController = rememberNavController()
    val sessionRepository = remember { TestSessionRepository() }
    val sessionState by sessionRepository.sessionState.collectAsState()
    val scope = rememberCoroutineScope()

    // Navigate to pairing screen when session is created
    LaunchedEffect(sessionState.sessionId) {
        if (sessionState.sessionId != null && sessionState.deviceId != null) {
            navController.navigate("pairing/${sessionState.sessionId}/${sessionState.role?.name}")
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
            )
        }
    }
}

@Composable
fun TestDareAppTheme(content: @Composable () -> Unit) {
    MaterialTheme {
        content()
    }
}

@Composable
fun TestDareApp() {
    TestDareAppTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            TestDareAppNavigation()
        }
    }
}
