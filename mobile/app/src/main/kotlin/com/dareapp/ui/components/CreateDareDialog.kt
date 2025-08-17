// ABOUTME: Dialog for creating new dares with user input
// ABOUTME: Allows users to enter title, conditions, and points for new dares
package com.dareapp.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import com.dareapp.data.dares.DareState
import com.dareapp.ui.theme.NoirDimens
import com.dareapp.ui.theme.seductivePulse

@Composable
fun CreateDareDialog(
    onDismiss: () -> Unit,
    onConfirm: (title: String, conditions: String, points: Int, comments: String?, isRepeatable: Boolean) -> Unit,
    desiredState: DareState = DareState.PROPOSED,
) {
    var title by remember { mutableStateOf("") }
    var conditions by remember { mutableStateOf("") }
    var comments by remember { mutableStateOf("") }
    var pointsText by remember { mutableStateOf("10") }
    var isRepeatable by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create New Dare") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(NoirDimens.margin),
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Dare Title") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )

                OutlinedTextField(
                    value = conditions,
                    onValueChange = { conditions = it },
                    label = { Text("Conditions") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 4,
                )

                OutlinedTextField(
                    value = comments,
                    onValueChange = { comments = it },
                    label = { Text("Comments (Optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 1,
                    maxLines = 3,
                )

                OutlinedTextField(
                    value = pointsText,
                    onValueChange = { pointsText = it },
                    label = { Text("Points") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                ) {
                    Checkbox(
                        checked = isRepeatable,
                        onCheckedChange = { isRepeatable = it },
                    )
                    Text(
                        text = "Repeatable (can be completed multiple times)",
                        modifier = Modifier.padding(start = NoirDimens.gutter),
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val points = pointsText.toIntOrNull() ?: 10
                    val commentsText = if (comments.isBlank()) null else comments
                    if (title.isNotBlank() && conditions.isNotBlank()) {
                        onConfirm(title, conditions, points, commentsText, isRepeatable)
                    }
                },
                enabled = title.isNotBlank() && conditions.isNotBlank(),
                modifier = Modifier.seductivePulse(),
            ) {
                Text("Create")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.seductivePulse(),
            ) {
                Text("Cancel")
            }
        },
    )
}
