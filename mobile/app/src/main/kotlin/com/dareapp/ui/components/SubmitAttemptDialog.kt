// ABOUTME: Dialog for submitting dare attempts for repeatable dares
// ABOUTME: Allows dare doers to submit completion attempts with optional notes
package com.dareapp.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dareapp.data.dares.Dare

@Composable
fun SubmitAttemptDialog(
    dare: Dare,
    onDismiss: () -> Unit,
    onConfirm: (submissionNotes: String?) -> Unit,
) {
    var submissionNotes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Submit Attempt") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(
                    text = "Submitting attempt for: ${dare.title}",
                    style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                )

                OutlinedTextField(
                    value = submissionNotes,
                    onValueChange = { submissionNotes = it },
                    label = { Text("Notes (Optional)") },
                    placeholder = { Text("Describe how you completed this dare...") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    maxLines = 5,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val notes = if (submissionNotes.isBlank()) null else submissionNotes
                    onConfirm(notes)
                },
            ) {
                Text("Submit")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}
