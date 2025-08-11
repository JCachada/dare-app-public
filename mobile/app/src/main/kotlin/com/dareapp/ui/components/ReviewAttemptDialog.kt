// ABOUTME: Dialog for reviewing dare attempts (approve/reject)
// ABOUTME: Allows darers to review submitted attempts with optional notes
package com.dareapp.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.unit.dp
import com.dareapp.data.dares.DareAttempt
import com.dareapp.data.dares.DareAttemptState

@Composable
fun ReviewAttemptDialog(
    attempt: DareAttempt,
    onDismiss: () -> Unit,
    onReview: (state: DareAttemptState, reviewNotes: String?) -> Unit,
) {
    var reviewNotes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Review Attempt") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(
                    text = "Attempt ID: ${attempt.id.take(8)}...",
                    style = MaterialTheme.typography.bodyMedium,
                )

                attempt.submissionNotes?.let { notes ->
                    Text(
                        text = "Doer's notes: $notes",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                OutlinedTextField(
                    value = reviewNotes,
                    onValueChange = { reviewNotes = it },
                    label = { Text("Review Notes (Optional)") },
                    placeholder = { Text("Add your feedback...") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 4,
                )
            }
        },
        confirmButton = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = {
                        val notes = if (reviewNotes.isBlank()) null else reviewNotes
                        onReview(DareAttemptState.APPROVED, notes)
                    },
                    colors =
                        ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                        ),
                ) {
                    Text("Approve")
                }

                Button(
                    onClick = {
                        val notes = if (reviewNotes.isBlank()) null else reviewNotes
                        onReview(DareAttemptState.REJECTED, notes)
                    },
                    colors =
                        ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                        ),
                ) {
                    Text("Reject")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}
