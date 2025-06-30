// ABOUTME: Screen for selecting user role (Darer or Dare Doer)
// ABOUTME: Entry point for creating new sessions with role selection
package com.dareapp.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dareapp.data.models.DeviceRole
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions

@Composable
fun PickRoleScreen(
    onRoleSelected: (DeviceRole, String) -> Unit,
    onJoinSession: (String, DeviceRole, String) -> Unit = { _, _, _ -> },
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    error: String? = null,
) {
    var friendlyName by remember { mutableStateOf("") }
    var isJoinMode by remember { mutableStateOf(false) }
    var sessionIdInput by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf<DeviceRole?>(null) }

    // QR Code scanner launcher
    val qrCodeLauncher =
        rememberLauncherForActivityResult(
            contract = ScanContract(),
        ) { result ->
            if (result.contents != null) {
                sessionIdInput = result.contents
            }
        }

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = if (isJoinMode) "Join Existing Session" else "Choose Your Role",
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 16.dp),
        )

        // Toggle between create and join mode
        Row(
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(bottom = 24.dp),
        ) {
            TextButton(
                onClick = { isJoinMode = false },
                enabled = !isLoading,
            ) {
                Text(
                    text = "Create New",
                    color = if (!isJoinMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            TextButton(
                onClick = { isJoinMode = true },
                enabled = !isLoading,
            ) {
                Text(
                    text = "Join Existing",
                    color = if (isJoinMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                )
            }
        }

        OutlinedTextField(
            value = friendlyName,
            onValueChange = { friendlyName = it },
            label = { Text("Your Name") },
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
            enabled = !isLoading,
        )

        if (isJoinMode) {
            // Session ID input section
            Card(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                ) {
                    Text(
                        text = "Session Details",
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(bottom = 8.dp),
                    )

                    OutlinedTextField(
                        value = sessionIdInput,
                        onValueChange = { sessionIdInput = it },
                        label = { Text("Session ID") },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isLoading,
                        placeholder = { Text("Enter session ID or scan QR code") },
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedButton(
                        onClick = {
                            val scanOptions = ScanOptions()
                            scanOptions.setDesiredBarcodeFormats(ScanOptions.QR_CODE)
                            scanOptions.setPrompt("Scan the QR code to join session")
                            scanOptions.setCameraId(0)
                            scanOptions.setBeepEnabled(false)
                            scanOptions.setBarcodeImageEnabled(true)
                            qrCodeLauncher.launch(scanOptions)
                        },
                        enabled = !isLoading,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(
                            imageVector = Icons.Default.QrCodeScanner,
                            contentDescription = "Scan QR Code",
                            modifier = Modifier.padding(end = 8.dp),
                        )
                        Text("Scan QR Code")
                    }
                }
            }

            // Role selection for join mode
            Text(
                text = "Select your role:",
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(bottom = 8.dp),
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 16.dp),
            ) {
                OutlinedButton(
                    onClick = { selectedRole = DeviceRole.DARER },
                    modifier = Modifier.weight(1f),
                    enabled = !isLoading,
                ) {
                    Text(
                        text = "Darer",
                        color =
                            if (selectedRole ==
                                DeviceRole.DARER
                            ) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                    )
                }

                OutlinedButton(
                    onClick = { selectedRole = DeviceRole.DOER },
                    modifier = Modifier.weight(1f),
                    enabled = !isLoading,
                ) {
                    Text(
                        text = "Dare Doer",
                        color =
                            if (selectedRole ==
                                DeviceRole.DOER
                            ) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                    )
                }
            }
        }

        error?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(bottom = 16.dp),
            )
        }

        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.padding(bottom = 16.dp),
            )
        }

        if (isJoinMode) {
            Button(
                onClick = {
                    selectedRole?.let { role ->
                        onJoinSession(sessionIdInput, role, friendlyName)
                    }
                },
                enabled =
                    friendlyName.isNotBlank() &&
                        sessionIdInput.isNotBlank() &&
                        selectedRole != null &&
                        !isLoading,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Join Session")
            }
        } else {
            Button(
                onClick = { onRoleSelected(DeviceRole.DARER, friendlyName) },
                enabled = friendlyName.isNotBlank() && !isLoading,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
            ) {
                Text("I'm the Darer")
            }

            Button(
                onClick = { onRoleSelected(DeviceRole.DOER, friendlyName) },
                enabled = friendlyName.isNotBlank() && !isLoading,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("I'm the Dare Doer")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PickRoleScreenPreview() {
    MaterialTheme {
        PickRoleScreen(
            onRoleSelected = { _, _ -> },
            onJoinSession = { _, _, _ -> },
        )
    }
}
