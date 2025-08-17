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
import androidx.compose.foundation.layout.size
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
import androidx.compose.material3.TopAppBarDefaults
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
import com.dareapp.data.dares.DareAttempt
import com.dareapp.data.dares.DareState
import com.dareapp.data.dares.DaresRepositoryFactory
import com.dareapp.data.dares.IDaresRepository
import com.dareapp.data.points.PointsRepository
import com.dareapp.ui.components.Avatar
import com.dareapp.ui.components.CreateDareDialog
import com.dareapp.ui.components.DareAttemptCard
import com.dareapp.ui.components.DareCard
import com.dareapp.ui.components.EmptyState
import com.dareapp.ui.components.EmptyStateType
import com.dareapp.ui.components.SortBar
import com.dareapp.ui.components.SortOption
import com.dareapp.ui.components.SubmitAttemptDialog
import com.dareapp.ui.theme.NoirColors
import com.dareapp.ui.theme.NoirDimens
import com.dareapp.ui.theme.seductivePulse
import com.dareapp.utils.ListUtils
import kotlinx.coroutines.launch

@Composable
fun DaresScreen() {
    val context = LocalContext.current
    val daresRepository = remember { DaresRepositoryFactory.create(context) }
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
    repository: IDaresRepository,
    pointsRepository: PointsRepository,
    sessionId: String,
    deviceId: String,
    role: DeviceRole?,
    deviceFriendlyName: String? = null,
) {
    val scope = rememberCoroutineScope()

    val dares by repository.dares.collectAsState()
    val dareAttempts by repository.dareAttempts.collectAsState()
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
        repository.loadDareAttemptsBySession(sessionId)
        pointsRepository.loadPoints(sessionId)
    }

    DaresScreenContent(
        dares = dares,
        dareAttempts = dareAttempts,
        currentPoints = currentPoints,
        deviceId = deviceId,
        onCreateDare = {
            showCreateDialog = true
        },
        onApproveDare = { dare ->
            scope.launch {
                try {
                    // Check if dare still exists in current list to prevent stale operations
                    val currentDare = dares.find { it.id == dare.id }
                    if (currentDare == null) {
                        android.util.Log.w("DaresScreen", "Attempted to approve non-existent dare: ${dare.id}")
                        return@launch
                    }

                    val targetState =
                        when (currentDare.state) {
                            DareState.PROPOSED -> DareState.ACTIVE
                            DareState.IN_REVIEW -> DareState.COMPLETED
                            else -> DareState.ACTIVE // fallback
                        }
                    val result =
                        repository.updateDare(
                            dareId = currentDare.id,
                            state = targetState,
                            deviceId = deviceId,
                        )
                    if (result.isSuccess) {
                        // Auto-award points when completing a dare (IN_REVIEW -> COMPLETED)
                        if (currentDare.state == DareState.IN_REVIEW && targetState == DareState.COMPLETED) {
                            try {
                                pointsRepository.awardPoints(deviceId, sessionId, currentDare.id, currentDare.points)
                            } catch (e: Exception) {
                                android.util.Log.e("DaresScreen", "Exception auto-awarding points", e)
                            }
                        }
                    } else {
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
                    // Check if dare still exists to prevent duplicate operations
                    val currentDare = dares.find { it.id == dareId }
                    if (currentDare == null) {
                        android.util.Log.w("DaresScreen", "Attempted to reject non-existent dare: $dareId")
                        return@launch
                    }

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
                    // Check if dare still exists and is in valid state
                    val currentDare = dares.find { it.id == dareId }
                    if (currentDare == null) {
                        android.util.Log.w("DaresScreen", "Attempted to complete non-existent dare: $dareId")
                        return@launch
                    }
                    if (currentDare.state != DareState.ACTIVE) {
                        android.util.Log.w("DaresScreen", "Attempted to complete dare in invalid state: ${currentDare.state}")
                        return@launch
                    }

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
        onDeleteDare = { dareId ->
            scope.launch {
                try {
                    // Check if dare still exists to prevent duplicate operations
                    val currentDare = dares.find { it.id == dareId }
                    if (currentDare == null) {
                        android.util.Log.w("DaresScreen", "Attempted to delete non-existent dare: $dareId")
                        return@launch
                    }

                    val result = repository.deleteDare(dareId, deviceId)
                    if (result.isFailure) {
                        android.util.Log.e("DaresScreen", "Failed to delete dare: ${result.exceptionOrNull()?.message}")
                    }
                } catch (e: Exception) {
                    android.util.Log.e("DaresScreen", "Exception deleting dare", e)
                }
            }
        },
        onApproveAttempt = { attempt ->
            scope.launch {
                try {
                    // Check if attempt still exists and is in valid state
                    val currentAttempt = dareAttempts.find { it.id == attempt.id }
                    if (currentAttempt == null) {
                        android.util.Log.w("DaresScreen", "Attempted to approve non-existent attempt: ${attempt.id}")
                        return@launch
                    }
                    if (currentAttempt.state != com.dareapp.data.dares.DareAttemptState.PENDING) {
                        android.util.Log.w("DaresScreen", "Attempted to approve attempt in invalid state: ${currentAttempt.state}")
                        return@launch
                    }

                    // Check if associated dare still exists
                    val dare = dares.find { it.id == currentAttempt.dareId }
                    if (dare == null) {
                        android.util.Log.w("DaresScreen", "Attempted to approve attempt for non-existent dare: ${currentAttempt.dareId}")
                        return@launch
                    }

                    val result =
                        repository.reviewDareAttempt(
                            attemptId = currentAttempt.id,
                            state = com.dareapp.data.dares.DareAttemptState.APPROVED,
                            reviewNotes = null,
                            deviceId = deviceId,
                        )
                    if (result.isSuccess) {
                        // Auto-award points when approving an attempt
                        try {
                            pointsRepository.awardPoints(deviceId, sessionId, currentAttempt.dareId, dare.points)
                        } catch (e: Exception) {
                            android.util.Log.e("DaresScreen", "Exception auto-awarding points for attempt", e)
                        }
                    } else {
                        android.util.Log.e("DaresScreen", "Failed to approve attempt: ${result.exceptionOrNull()?.message}")
                    }
                } catch (e: Exception) {
                    android.util.Log.e("DaresScreen", "Exception approving attempt", e)
                }
            }
        },
        onRejectAttempt = { attempt ->
            scope.launch {
                try {
                    // Check if attempt still exists and is in valid state
                    val currentAttempt = dareAttempts.find { it.id == attempt.id }
                    if (currentAttempt == null) {
                        android.util.Log.w("DaresScreen", "Attempted to reject non-existent attempt: ${attempt.id}")
                        return@launch
                    }
                    if (currentAttempt.state != com.dareapp.data.dares.DareAttemptState.PENDING) {
                        android.util.Log.w("DaresScreen", "Attempted to reject attempt in invalid state: ${currentAttempt.state}")
                        return@launch
                    }

                    val result =
                        repository.reviewDareAttempt(
                            attemptId = currentAttempt.id,
                            state = com.dareapp.data.dares.DareAttemptState.REJECTED,
                            reviewNotes = null,
                            deviceId = deviceId,
                        )
                    if (result.isFailure) {
                        android.util.Log.e("DaresScreen", "Failed to reject attempt: ${result.exceptionOrNull()?.message}")
                    }
                } catch (e: Exception) {
                    android.util.Log.e("DaresScreen", "Exception rejecting attempt", e)
                }
            }
        },
        isDarer = isDarer,
        isLoading = isLoading,
        error = error,
        deviceFriendlyName = deviceFriendlyName,
    )

    if (showCreateDialog) {
        // Determine the desired state based on role
        val desiredState = if (isDarer) DareState.ACTIVE else DareState.PROPOSED

        CreateDareDialog(
            onDismiss = { showCreateDialog = false },
            onConfirm = { title, conditions, darePoints, comments, isRepeatable ->
                showCreateDialog = false // Close dialog immediately to prevent multiple submissions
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
                    showSubmitAttemptDialog = false // Close dialog immediately to prevent multiple submissions
                    selectedDareForAttempt = null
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
                },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DaresScreenContent(
    dares: List<Dare> = emptyList(),
    dareAttempts: List<DareAttempt> = emptyList(),
    currentPoints: Int = 0,
    onCreateDare: () -> Unit = {},
    onApproveDare: (Dare) -> Unit = {},
    onRejectDare: (String) -> Unit = {},
    onCompleteDare: (String) -> Unit = {},
    onSubmitAttempt: (Dare) -> Unit = {},
    onDeleteDare: (String) -> Unit = {},
    onApproveAttempt: (DareAttempt) -> Unit = {},
    onRejectAttempt: (DareAttempt) -> Unit = {},
    isDarer: Boolean = false,
    isLoading: Boolean = false,
    error: String? = null,
    deviceId: String = "",
    deviceFriendlyName: String? = null,
) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Active", "Proposed", "History")

    // Sort state
    var currentSort by remember { mutableStateOf(SortOption.CREATION_DATE) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Dares",
                        style = MaterialTheme.typography.titleLarge,
                    )
                },
                actions = {
                    Avatar(
                        deviceId = deviceId,
                        deviceFriendlyName = deviceFriendlyName,
                        size = NoirDimens.iconHeader + 14.dp,
                        clickable = true,
                        modifier = Modifier.padding(end = NoirDimens.gutter),
                    )
                    Text(
                        text = "$currentPoints pts",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(end = NoirDimens.margin),
                    )
                },
                colors =
                    TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentColor = MaterialTheme.colorScheme.onBackground,
                        actionIconContentColor = MaterialTheme.colorScheme.onBackground,
                    ),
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
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.seductivePulse(),
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = "Add Dare",
                        modifier = Modifier.size(NoirDimens.iconHeader + 6.dp),
                        tint = NoirColors.Gold,
                    )
                }
            }
        },
    ) { paddingValues ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
        ) {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
                indicator = { },
                divider = { },
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.labelLarge,
                            )
                        },
                        selectedContentColor = MaterialTheme.colorScheme.primary,
                        unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            SortBar(
                modifier = Modifier.padding(horizontal = NoirDimens.margin),
                currentSort = currentSort,
                onSortChange = { currentSort = it },
            )

            Spacer(modifier = Modifier.height(NoirDimens.gutter))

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
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = NoirDimens.margin),
                        colors =
                            CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer,
                            ),
                        shape = MaterialTheme.shapes.small,
                    ) {
                        Text(
                            text = "Error: $error",
                            modifier = Modifier.padding(NoirDimens.cardPad),
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodyMedium,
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
                        verticalArrangement = Arrangement.spacedBy(NoirDimens.gutter),
                        modifier =
                            Modifier
                                .fillMaxHeight()
                                .padding(horizontal = NoirDimens.margin),
                    ) {
                        // Show dares for all tabs
                        items(sortedDares) { dare ->
                            DareCard(
                                dare = dare,
                                onApprove = { onApproveDare(dare) },
                                onReject = { onRejectDare(dare.id) },
                                onComplete = { onCompleteDare(dare.id) },
                                onSubmitAttempt = { onSubmitAttempt(dare) },
                                onDelete = { onDeleteDare(dare.id) },
                                isDarer = isDarer,
                                deviceId = deviceId,
                            )
                        }

                        // For History tab, also show dare attempts
                        if (selectedTab == 2) {
                            items(dareAttempts.sortedByDescending { it.createdAt }) { attempt ->
                                val dareName = dares.find { it.id == attempt.dareId }?.title ?: "Unknown Dare"
                                DareAttemptCard(
                                    attempt = attempt,
                                    dareName = dareName,
                                    onApprove = { onApproveAttempt(attempt) },
                                    onReject = { onRejectAttempt(attempt) },
                                    isDarer = isDarer,
                                )
                            }
                        }

                        // Show empty state when both dares and attempts are empty (for History tab)
                        if (selectedTab == 2 && sortedDares.isEmpty() && dareAttempts.isEmpty()) {
                            item {
                                EmptyState(
                                    type = EmptyStateType.NO_COMPLETED_DARES,
                                    isDarer = isDarer,
                                )
                            }
                        } else if (selectedTab != 2 && sortedDares.isEmpty()) {
                            // Show empty state for other tabs when no dares
                            item {
                                val emptyStateType =
                                    when {
                                        selectedTab == 0 -> EmptyStateType.NO_ACTIVE_DARES
                                        selectedTab == 1 -> EmptyStateType.NO_PROPOSED_DARES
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
    }
}
