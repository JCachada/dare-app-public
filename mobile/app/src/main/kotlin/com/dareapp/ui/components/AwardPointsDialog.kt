// ABOUTME: Dialog for DARER to award points to completed dares
// ABOUTME: Allows input of points amount and calls award API
package com.dareapp.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.dareapp.data.models.Dare

@Composable
fun AwardPointsDialog(
    dare: Dare,
    onAward: (Int) -> Unit,
    onDismiss: () -> Unit,
    isLoading: Boolean = false,
) {
    var pointsText by remember { mutableStateOf(dare.points.toString()) }
    val points = pointsText.toIntOrNull() ?: 0
    val isValidPoints = points > 0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Award Points",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column {
                Text(
                    text = "Dare: ${dare.title}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "This dare has been completed. How many points would you like to award?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = pointsText,
                    onValueChange = { pointsText = it },
                    label = { Text("Points") },
                    placeholder = { Text("Enter points amount") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    isError = !isValidPoints && pointsText.isNotEmpty(),
                    supportingText = {
                        if (!isValidPoints && pointsText.isNotEmpty()) {
                            Text("Please enter a valid number greater than 0")
                        }
                    },
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onAward(points) },
                enabled = isValidPoints && !isLoading,
            ) {
                Text(if (isLoading) "Awarding..." else "Award Points")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isLoading,
            ) {
                Text("Cancel")
            }
        },
    )
}
