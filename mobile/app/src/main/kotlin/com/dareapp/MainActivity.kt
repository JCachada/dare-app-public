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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.dareapp.data.model.DeviceRole
import com.dareapp.ui.screens.PairingScreen
import com.dareapp.ui.screens.PickRoleScreen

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
    var currentScreen by remember { mutableStateOf("pick_role") }
    var sessionData by remember { mutableStateOf<Pair<String, DeviceRole>?>(null) }

    when (currentScreen) {
        "pick_role" -> {
            PickRoleScreen(
                onRoleSelected = { role, friendlyName ->
                    // TODO: Call API to create session
                    // For now, simulate successful creation
                    sessionData = Pair("sample-session-id", role)
                    currentScreen = "pairing"
                },
            )
        }
        "pairing" -> {
            sessionData?.let { (sessionId, role) ->
                PairingScreen(
                    sessionId = sessionId,
                    deviceRole = role.name,
                )
            }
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
