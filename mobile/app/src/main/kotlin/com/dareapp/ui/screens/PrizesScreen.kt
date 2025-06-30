// ABOUTME: Main screen for displaying and managing prizes
// ABOUTME: Shows available, proposed, and redeemed prizes with role-based actions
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
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.dareapp.data.models.DeviceRole
import com.dareapp.data.models.Prize
import com.dareapp.data.models.PrizeState
import com.dareapp.data.points.PointsRepository
import com.dareapp.data.prizes.PrizesRepository
import com.dareapp.ui.components.CreatePrizeDialog
import com.dareapp.ui.components.EmptyState
import com.dareapp.ui.components.EmptyStateType
import com.dareapp.ui.components.FilterOptions
import com.dareapp.ui.components.PrizeCard
import com.dareapp.ui.components.SortFilterBar
import com.dareapp.ui.components.SortOption
import com.dareapp.utils.ListUtils
import kotlinx.coroutines.launch

@Composable
fun PrizesScreen() {
    val context = LocalContext.current
    val prizesRepository = remember { PrizesRepository(context) }
    val pointsRepository = remember { PointsRepository(context) }
    PrizesScreenWithRepository(
        repository = prizesRepository,
        pointsRepository = pointsRepository,
        sessionId = "sample-session",
        deviceId = "sample-device",
        role = DeviceRole.DARER,
    )
}

@Composable
fun PrizesScreenWithRepository(
    repository: PrizesRepository,
    pointsRepository: PointsRepository,
    sessionId: String,
    deviceId: String,
    role: DeviceRole?,
) {
    val scope = rememberCoroutineScope()

    val prizes by repository.prizes.collectAsState()
    val isLoading by repository.isLoading.collectAsState()
    val error by repository.error.collectAsState()

    val points by pointsRepository.points.collectAsState()
    val currentPoints = points?.currentTotal ?: 0
    val isDarer = role == DeviceRole.DARER
    var showCreateDialog by remember { mutableStateOf(false) }

    LaunchedEffect(sessionId) {
        repository.loadPrizes(sessionId)
        pointsRepository.loadPoints(sessionId)
    }

    PrizesScreenContent(
        prizes = prizes,
        currentPoints = currentPoints,
        isDarer = isDarer,
        onCreatePrize = {
            showCreateDialog = true
        },
        onApprovePrize = { prizeId ->
            scope.launch {
                repository.updatePrize(
                    prizeId = prizeId,
                    state = PrizeState.AVAILABLE,
                    deviceId = deviceId,
                )
            }
        },
        onRejectPrize = { prizeId ->
            scope.launch {
                repository.deletePrize(prizeId, deviceId)
            }
        },
        onRedeemPrize = { prizeId ->
            scope.launch {
                repository.updatePrize(
                    prizeId = prizeId,
                    state = PrizeState.REDEEMED,
                    deviceId = deviceId,
                )
            }
        },
        onDeletePrize = { prizeId ->
            scope.launch {
                repository.deletePrize(prizeId, deviceId)
            }
        },
        isLoading = isLoading,
        error = error,
    )

    if (showCreateDialog) {
        CreatePrizeDialog(
            onDismiss = { showCreateDialog = false },
            onConfirm = { title, description, cost ->
                scope.launch {
                    repository.createPrize(
                        sessionId = sessionId,
                        name = title,
                        description = description,
                        cost = cost,
                        comments = null,
                        deviceId = deviceId,
                    )
                }
                showCreateDialog = false
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrizesScreenContent(
    prizes: List<Prize> = emptyList(),
    currentPoints: Int = 0,
    isDarer: Boolean = false,
    onCreatePrize: () -> Unit = {},
    onApprovePrize: (String) -> Unit = {},
    onRejectPrize: (String) -> Unit = {},
    onRedeemPrize: (String) -> Unit = {},
    onDeletePrize: (String) -> Unit = {},
    isLoading: Boolean = false,
    error: String? = null,
) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Available", "Proposed", "Redeemed")

    // Sort and filter state
    var currentSort by remember { mutableStateOf(SortOption.CREATION_DATE) }
    var currentFilter by remember { mutableStateOf(FilterOptions()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Prizes") },
                actions = {
                    BadgedBox(
                        badge = {
                            if (currentPoints > 0) {
                                Badge { Text(currentPoints.toString()) }
                            }
                        },
                    ) {
                        IconButton(onClick = { /* TODO: Navigate to points screen */ }) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Points: $currentPoints",
                            )
                        }
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onCreatePrize,
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Prize")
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

            // Sort and Filter Bar
            SortFilterBar(
                currentSort = currentSort,
                currentFilter = currentFilter,
                onSortChange = { currentSort = it },
                onFilterChange = { currentFilter = it },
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
                    val tabFilteredPrizes =
                        when (selectedTab) {
                            0 -> prizes.filter { it.state == PrizeState.AVAILABLE }
                            1 -> prizes.filter { it.state == PrizeState.PROPOSED }
                            2 -> prizes.filter { it.state == PrizeState.REDEEMED }
                            else -> emptyList()
                        }

                    // Apply sorting and filtering
                    val sortedAndFilteredPrizes =
                        ListUtils.sortPrizes(
                            ListUtils.filterPrizes(tabFilteredPrizes, currentFilter),
                            currentSort,
                        )

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxHeight(),
                    ) {
                        items(sortedAndFilteredPrizes) { prize ->
                            PrizeCard(
                                prize = prize,
                                onApprove = { onApprovePrize(prize.id) },
                                onReject = { onRejectPrize(prize.id) },
                                onRedeem = { onRedeemPrize(prize.id) },
                                onDelete = { onDeletePrize(prize.id) },
                                isDarer = isDarer,
                            )
                        }

                        if (sortedAndFilteredPrizes.isEmpty()) {
                            item {
                                val emptyStateType =
                                    when {
                                        // Check if it's empty due to filtering
                                        tabFilteredPrizes.isNotEmpty() -> EmptyStateType.FILTERED_EMPTY
                                        // Check which tab is active
                                        selectedTab == 0 -> EmptyStateType.NO_ACTIVE_PRIZES
                                        selectedTab == 1 -> EmptyStateType.NO_PROPOSED_PRIZES
                                        selectedTab == 2 -> EmptyStateType.NO_REDEEMED_PRIZES
                                        // Fallback for all empty
                                        else -> EmptyStateType.NO_PRIZES
                                    }

                                EmptyState(
                                    type = emptyStateType,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
