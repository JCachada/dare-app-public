// ABOUTME: Screen for selecting user role (Darer or Dare Doer)
// ABOUTME: Entry point for creating new sessions with role selection
package com.dareapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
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

@Composable
fun PickRoleScreen(
    onRoleSelected: (DeviceRole, String) -> Unit,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    error: String? = null,
) {
    var friendlyName by remember { mutableStateOf("") }

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = "Choose Your Role",
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 32.dp),
        )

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

@Preview(showBackground = true)
@Composable
fun PickRoleScreenPreview() {
    MaterialTheme {
        PickRoleScreen(
            onRoleSelected = { _, _ -> },
        )
    }
}
