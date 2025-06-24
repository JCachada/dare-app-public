// ABOUTME: Main screen for displaying and managing dares
// ABOUTME: Shows active, proposed, and completed dares with role-based actions
package com.dareapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dareapp.data.models.Dare
import com.dareapp.data.models.DareState
import com.dareapp.ui.components.DareCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DaresScreen(
    dares: List<Dare> = emptyList(),
    onCreateDare: () -> Unit = {},
    onApproveDare: (String) -> Unit = {},
    onRejectDare: (String) -> Unit = {},
    onCompleteDare: (String) -> Unit = {},
    onDeleteDare: (String) -> Unit = {},
    isLoading: Boolean = false,
    error: String? = null,
) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Active", "Proposed", "Completed")

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .padding(16.dp),
    ) {
        Text(
            text = "Dares",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp),
        )

        TabRow(selectedTabIndex = selectedTab) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(title) },
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        when {
            isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            }
            error != null -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors =
                        CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                        ),
                ) {
                    Text(
                        text = "Error: $error",
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onErrorContainer,
                    )
                }
            }
            else -> {
                val filteredDares =
                    when (selectedTab) {
                        0 -> dares.filter { it.state == DareState.ACTIVE }
                        1 -> dares.filter { it.state == DareState.PROPOSED }
                        2 -> dares.filter { it.state == DareState.COMPLETED }
                        else -> emptyList()
                    }

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxHeight(),
                ) {
                    items(filteredDares) { dare ->
                        DareCard(
                            dare = dare,
                            onApprove = { onApproveDare(dare.id) },
                            onReject = { onRejectDare(dare.id) },
                            onComplete = { onCompleteDare(dare.id) },
                            onDelete = { onDeleteDare(dare.id) },
                        )
                    }

                    if (filteredDares.isEmpty()) {
                        item {
                            Card(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 32.dp),
                            ) {
                                Text(
                                    text =
                                        when (selectedTab) {
                                            0 -> "No active dares"
                                            1 -> "No proposed dares"
                                            2 -> "No completed dares"
                                            else -> "No dares found"
                                        },
                                    modifier =
                                        Modifier
                                            .padding(32.dp)
                                            .fillMaxWidth(),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = onCreateDare,
            modifier =
                Modifier
                    .align(Alignment.End)
                    .padding(top = 16.dp),
        ) {
            Icon(Icons.Default.Add, contentDescription = "Create Dare")
        }
    }
}
