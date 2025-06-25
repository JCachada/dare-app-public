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
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.dareapp.ui.screens.DaresScreen
import com.dareapp.ui.screens.MainAppScreen
import com.dareapp.ui.screens.PairingScreen
import com.dareapp.ui.screens.PickRoleScreen
import com.dareapp.ui.screens.PrizesScreen
import com.dareapp.ui.screens.SettingsScreen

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

    NavHost(
        navController = navController,
        startDestination = "pick_role",
    ) {
        composable("pick_role") {
            PickRoleScreen(
                onRoleSelected = { role, friendlyName ->
                    // TODO: Call API to create session
                    // For now, simulate successful creation
                    navController.navigate("pairing/sample-session-id/${role.name}")
                },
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
            MainAppScreen()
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
