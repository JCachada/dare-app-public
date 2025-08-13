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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.unit.dp
import com.dareapp.data.common.DeviceRole
import com.dareapp.data.dares.Dare
import com.dareapp.data.dares.DareState
import com.dareapp.data.dares.DaresRepository
import com.dareapp.data.points.PointsRepository
import com.dareapp.ui.components.AwardPointsDialog
import com.dareapp.ui.components.CreateDareDialog
import com.dareapp.ui.components.DareCard
import com.dareapp.ui.components.EmptyState
import com.dareapp.ui.components.EmptyStateType
import com.dareapp.ui.components.SortBar
import com.dareapp.ui.components.SortOption
import com.dareapp.ui.components.SubmitAttemptDialog
import com.dareapp.utils.ListUtils
import kotlinx.coroutines.launch

@Composable
fun DaresScreen() {
    val context = LocalContext.current
    val daresRepository = remember { DaresRepository(context) }
    val pointsRepository = remember { PointsRepository(context) }
    DaresScreenWithRepository(
        repository = daresRepository,
        pointsRepository = pointsRepository,
        sessionId = "sample-session",
        deviceId = "sample-device",
        role = DeviceRole.DARER,
    )
}

@Composable
fun DaresScreenWithRepository(
    repository: DaresRepository,
    pointsRepository: PointsRepository,
    sessionId: String,
    deviceId: String,
    role: DeviceRole?,
) {
    val scope = rememberCoroutineScope()

    val dares by repository.dares.collectAsState()
    val isLoading by repository.isLoading.collectAsState()
    val error by repository.error.collectAsState()

    val points by pointsRepository.points.collectAsState()
    val currentPoints = points?.currentTotal ?: 0

    val isDarer = role == DeviceRole.DARER
    var showCreateDialog by remember { mutableStateOf(false) }
    var showSubmitAttemptDialog by remember { mutableStateOf(false) }
    var selectedDareForAttempt by remember { mutableStateOf<Dare?>(null) }

    LaunchedEffect(sessionId) {
        repository.loadDares(sessionId)
        pointsRepository.loadPoints(sessionId)
    }

    DaresScreenContent(
        dares = dares,
        currentPoints = currentPoints,
        onCreateDare = {
            showCreateDialog = true
        },
        onApproveDare = { dare ->
            scope.launch {
                try {
                    val targetState =
                        when (dare.state) {
                            DareState.PROPOSED -> DareState.ACTIVE
                            DareState.IN_REVIEW -> DareState.COMPLETED
                            else -> DareState.ACTIVE // fallback
                        }
                    val result =
                        repository.updateDare(
                            dareId = dare.id,
                            state = targetState,
                            deviceId = deviceId,
                        )
                    if (result.isFailure) {
                        // Error is already set in repository, just log for debugging
                        android.util.Log.e("DaresScreen", "Failed to approve dare: ${result.exceptionOrNull()?.message}")
                    }
                } catch (e: Exception) {
                    android.util.Log.e("DaresScreen", "Exception approving dare", e)
                }
            }
        },
        onRejectDare = { dareId ->
            scope.launch {
                try {
                    val result = repository.deleteDare(dareId, deviceId)
                    if (result.isFailure) {
                        android.util.Log.e("DaresScreen", "Failed to reject dare: ${result.exceptionOrNull()?.message}")
                    }
                } catch (e: Exception) {
                    android.util.Log.e("DaresScreen", "Exception rejecting dare", e)
                }
            }
        },
        onCompleteDare = { dareId ->
            scope.launch {
                try {
                    val result =
                        repository.updateDare(
                            dareId = dareId,
                            state = DareState.IN_REVIEW,
                            deviceId = deviceId,
                        )
                    if (result.isFailure) {
                        android.util.Log.e("DaresScreen", "Failed to complete dare: ${result.exceptionOrNull()?.message}")
                    }
                } catch (e: Exception) {
                    android.util.Log.e("DaresScreen", "Exception completing dare", e)
                }
            }
        },
        onSubmitAttempt = { dare ->
            selectedDareForAttempt = dare
            showSubmitAttemptDialog = true
        },
        onViewAttempts = { dare ->
            // TODO: Navigate to DareAttemptsScreen
        },
        onDeleteDare = { dareId ->
            scope.launch {
                try {
                    val result = repository.deleteDare(dareId, deviceId)
                    if (result.isFailure) {
                        android.util.Log.e("DaresScreen", "Failed to delete dare: ${result.exceptionOrNull()?.message}")
                    }
                } catch (e: Exception) {
                    android.util.Log.e("DaresScreen", "Exception deleting dare", e)
                }
            }
        },
        onAwardPoints = { dareId, pointsToAward ->
            scope.launch {
                try {
                    pointsRepository.awardPoints(deviceId, sessionId, dareId, pointsToAward)
                } catch (e: Exception) {
                    android.util.Log.e("DaresScreen", "Exception awarding points", e)
                }
            }
        },
        isDarer = isDarer,
        isLoading = isLoading,
        error = error,
    )

    if (showCreateDialog) {
        // Determine the desired state based on role
        val desiredState = if (isDarer) DareState.ACTIVE else DareState.PROPOSED

        CreateDareDialog(
            onDismiss = { showCreateDialog = false },
            onConfirm = { title, conditions, darePoints, comments, isRepeatable ->
                scope.launch {
                    try {
                        val result =
                            repository.createDare(
                                sessionId = sessionId,
                                title = title,
                                conditions = conditions,
                                points = darePoints,
                                comments = comments,
                                deviceId = deviceId,
                                isRepeatable = isRepeatable,
                            )
                        if (result.isFailure) {
                            android.util.Log.e("DaresScreen", "Failed to create dare: ${result.exceptionOrNull()?.message}")
                        }
                    } catch (e: Exception) {
                        android.util.Log.e("DaresScreen", "Exception creating dare", e)
                    }
                }
                showCreateDialog = false
            },
            desiredState = desiredState,
        )
    }

    selectedDareForAttempt?.let { dare ->
        if (showSubmitAttemptDialog) {
            SubmitAttemptDialog(
                dare = dare,
                onDismiss = {
                    showSubmitAttemptDialog = false
                    selectedDareForAttempt = null
                },
                onConfirm = { submissionNotes ->
                    scope.launch {
                        try {
                            val result =
                                repository.createDareAttempt(
                                    dareId = dare.id,
                                    submissionNotes = submissionNotes,
                                    deviceId = deviceId,
                                )
                            if (result.isFailure) {
                                android.util.Log.e("DaresScreen", "Failed to create dare attempt: ${result.exceptionOrNull()?.message}")
                            }
                        } catch (e: Exception) {
                            android.util.Log.e("DaresScreen", "Exception creating dare attempt", e)
                        }
                    }
                    showSubmitAttemptDialog = false
                    selectedDareForAttempt = null
                },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DaresScreenContent(
    dares: List<Dare> = emptyList(),
    currentPoints: Int = 0,
    onCreateDare: () -> Unit = {},
    onApproveDare: (Dare) -> Unit = {},
    onRejectDare: (String) -> Unit = {},
    onCompleteDare: (String) -> Unit = {},
    onSubmitAttempt: (Dare) -> Unit = {},
    onViewAttempts: (Dare) -> Unit = {},
    onDeleteDare: (String) -> Unit = {},
    onAwardPoints: (String, Int) -> Unit = { _, _ -> },
    isDarer: Boolean = false,
    isLoading: Boolean = false,
    error: String? = null,
) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Active", "Proposed", "Completed")
    var showAwardDialog by remember { mutableStateOf(false) }
    var selectedDareForAward by remember { mutableStateOf<Dare?>(null) }

    // Sort state
    var currentSort by remember { mutableStateOf(SortOption.CREATION_DATE) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Dares") },
                actions = {
                    Text(
                        text = "$currentPoints pts",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(16.dp),
                    )
                },
            )
        },
        floatingActionButton = {
            // Show + button only in appropriate tab based on role
            val shouldShowCreateButton =
                when {
                    isDarer && selectedTab == 0 -> true // DARER can create in Active tab
                    !isDarer && selectedTab == 1 -> true // DOER can create in Proposed tab
                    else -> false
                }

            if (shouldShowCreateButton) {
                FloatingActionButton(
                    onClick = onCreateDare,
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Dare")
                }
            }
        },
    ) { paddingValues ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp),
        ) {
            TabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title) },
                    )
                }
            }

            // Sort Bar
            SortBar(
                currentSort = currentSort,
                onSortChange = { currentSort = it },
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
                    val tabFilteredDares =
                        when (selectedTab) {
                            0 -> dares.filter { it.state == DareState.ACTIVE }
                            1 -> dares.filter { it.state == DareState.PROPOSED }
                            2 -> dares.filter { it.state == DareState.COMPLETED || it.state == DareState.IN_REVIEW }
                            else -> emptyList()
                        }

                    // Apply sorting
                    val sortedDares = ListUtils.sortDares(tabFilteredDares, currentSort)

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxHeight(),
                    ) {
                        items(sortedDares) { dare ->
                            DareCard(
                                dare = dare,
                                onApprove = { onApproveDare(dare) },
                                onReject = { onRejectDare(dare.id) },
                                onComplete = { onCompleteDare(dare.id) },
                                onSubmitAttempt = { onSubmitAttempt(dare) },
                                onViewAttempts = { onViewAttempts(dare) },
                                onDelete = { onDeleteDare(dare.id) },
                                onAwardPoints = { selectedDare ->
                                    selectedDareForAward = selectedDare
                                    showAwardDialog = true
                                },
                                isDarer = isDarer,
                            )
                        }

                        if (sortedDares.isEmpty()) {
                            item {
                                val emptyStateType =
                                    when {
                                        // Check which tab is active
                                        selectedTab == 0 -> EmptyStateType.NO_ACTIVE_DARES
                                        selectedTab == 1 -> EmptyStateType.NO_PROPOSED_DARES
                                        selectedTab == 2 -> EmptyStateType.NO_COMPLETED_DARES
                                        // Fallback for all empty
                                        else -> EmptyStateType.NO_DARES
                                    }

                                EmptyState(
                                    type = emptyStateType,
                                    isDarer = isDarer,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Award Points Dialog
        selectedDareForAward?.let { dare ->
            if (showAwardDialog) {
                AwardPointsDialog(
                    dare = dare,
                    onAward = { points ->
                        onAwardPoints(dare.id, points)
                        showAwardDialog = false
                        selectedDareForAward = null
                    },
                    onDismiss = {
                        showAwardDialog = false
                        selectedDareForAward = null
                    },
                )
            }
        }
    }
}
