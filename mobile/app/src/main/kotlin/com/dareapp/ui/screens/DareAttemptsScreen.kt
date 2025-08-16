// ABOUTME: Screen for viewing and managing dare attempts for a specific dare
// ABOUTME: Shows attempt history and allows darers to review pending attempts
package com.dareapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dareapp.data.common.DeviceRole
import com.dareapp.data.dares.Dare
import com.dareapp.data.dares.DareAttempt
import com.dareapp.data.dares.DaresRepositoryFactory
import com.dareapp.data.dares.IDaresRepository
import com.dareapp.ui.components.DareAttemptCard
import com.dareapp.ui.components.EmptyState
import com.dareapp.ui.components.EmptyStateType
import com.dareapp.ui.components.ReviewAttemptDialog
import kotlinx.coroutines.launch

@Composable
fun DareAttemptsScreen(
    dare: Dare,
    deviceId: String,
    role: DeviceRole?,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val repository = remember { DaresRepositoryFactory.create(context) }
    DareAttemptsScreenWithRepository(
        repository = repository,
        dare = dare,
        deviceId = deviceId,
        role = role,
        onBack = onBack,
    )
}

@Composable
fun DareAttemptsScreenWithRepository(
    repository: IDaresRepository,
    dare: Dare,
    deviceId: String,
    role: DeviceRole?,
    onBack: () -> Unit,
) {
    val scope = rememberCoroutineScope()

    val isLoading by repository.isLoading.collectAsState()
    val error by repository.error.collectAsState()

    var attempts by remember { mutableStateOf<List<DareAttempt>>(emptyList()) }
    var showReviewDialog by remember { mutableStateOf(false) }
    var selectedAttempt by remember { mutableStateOf<DareAttempt?>(null) }

    val isDarer = role == DeviceRole.DARER

    LaunchedEffect(dare.id) {
        repository.loadDareAttemptsByDare(dare.id).onSuccess { attemptsList ->
            attempts = attemptsList
        }
    }

    DareAttemptsScreenContent(
        dare = dare,
        attempts = attempts,
        onBack = onBack,
        onReviewAttempt = { attempt ->
            selectedAttempt = attempt
            showReviewDialog = true
        },
        isDarer = isDarer,
        isLoading = isLoading,
        error = error,
    )

    selectedAttempt?.let { attempt ->
        if (showReviewDialog) {
            ReviewAttemptDialog(
                attempt = attempt,
                onDismiss = {
                    showReviewDialog = false
                    selectedAttempt = null
                },
                onReview = { state, reviewNotes ->
                    scope.launch {
                        repository
                            .reviewDareAttempt(
                                attemptId = attempt.id,
                                state = state,
                                reviewNotes = reviewNotes,
                                deviceId = deviceId,
                            ).onSuccess { updatedAttempt ->
                                // Update local attempts list
                                attempts = attempts.map { if (it.id == updatedAttempt.id) updatedAttempt else it }
                            }
                    }
                    showReviewDialog = false
                    selectedAttempt = null
                },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DareAttemptsScreenContent(
    dare: Dare,
    attempts: List<DareAttempt> = emptyList(),
    onBack: () -> Unit = {},
    onReviewAttempt: (DareAttempt) -> Unit = {},
    isDarer: Boolean = false,
    isLoading: Boolean = false,
    error: String? = null,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Dare Attempts") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { paddingValues ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp),
        ) {
            // Dare info card
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                ) {
                    Text(
                        text = dare.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = dare.conditions,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${dare.points} points",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Attempts (${attempts.size})",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
            )

            Spacer(modifier = Modifier.height(8.dp))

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
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(attempts.sortedByDescending { it.createdAt }) { attempt ->
                            DareAttemptCard(
                                attempt = attempt,
                                dareName = dare.title,
                                onApprove = { onReviewAttempt(attempt) },
                                onReject = { onReviewAttempt(attempt) },
                                isDarer = isDarer,
                            )
                        }

                        if (attempts.isEmpty()) {
                            item {
                                EmptyState(
                                    type = EmptyStateType.NO_DARES, // Reuse existing empty state
                                    isDarer = isDarer,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
