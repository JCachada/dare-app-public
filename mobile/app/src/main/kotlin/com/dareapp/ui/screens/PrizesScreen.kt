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
import com.dareapp.data.points.PointsRepository
import com.dareapp.data.prizes.Prize
import com.dareapp.data.prizes.PrizeState
import com.dareapp.data.prizes.PrizesRepository
import com.dareapp.ui.components.Avatar
import com.dareapp.ui.components.CreatePrizeDialog
import com.dareapp.ui.components.EmptyState
import com.dareapp.ui.components.EmptyStateType
import com.dareapp.ui.components.PrizeCard
import com.dareapp.ui.components.SortBar
import com.dareapp.ui.components.SortOption
import com.dareapp.ui.theme.NoirColors
import com.dareapp.ui.theme.NoirDimens
import com.dareapp.ui.theme.seductivePulse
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
    deviceFriendlyName: String? = null,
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
                try {
                    // Check if prize still exists and is in valid state
                    val currentPrize = prizes.find { it.id == prizeId }
                    if (currentPrize == null) {
                        android.util.Log.w("PrizesScreen", "Attempted to approve non-existent prize: $prizeId")
                        return@launch
                    }
                    if (currentPrize.state != PrizeState.PROPOSED) {
                        android.util.Log.w("PrizesScreen", "Attempted to approve prize in invalid state: ${currentPrize.state}")
                        return@launch
                    }

                    val result =
                        repository.updatePrize(
                            prizeId = prizeId,
                            state = PrizeState.AVAILABLE,
                            deviceId = deviceId,
                            sessionId = sessionId,
                        )
                    if (result.isFailure) {
                        android.util.Log.e("PrizesScreen", "Failed to approve prize: ${result.exceptionOrNull()?.message}")
                    }
                } catch (e: Exception) {
                    android.util.Log.e("PrizesScreen", "Exception approving prize", e)
                }
            }
        },
        onRejectPrize = { prizeId ->
            scope.launch {
                try {
                    // Check if prize still exists to prevent duplicate operations
                    val currentPrize = prizes.find { it.id == prizeId }
                    if (currentPrize == null) {
                        android.util.Log.w("PrizesScreen", "Attempted to reject non-existent prize: $prizeId")
                        return@launch
                    }

                    val result = repository.deletePrize(prizeId, deviceId, sessionId)
                    if (result.isFailure) {
                        android.util.Log.e("PrizesScreen", "Failed to reject prize: ${result.exceptionOrNull()?.message}")
                    }
                } catch (e: Exception) {
                    android.util.Log.e("PrizesScreen", "Exception rejecting prize", e)
                }
            }
        },
        onRedeemPrize = { prizeId ->
            scope.launch {
                try {
                    // Check if prize still exists and is in valid state
                    val currentPrize = prizes.find { it.id == prizeId }
                    if (currentPrize == null) {
                        android.util.Log.w("PrizesScreen", "Attempted to redeem non-existent prize: $prizeId")
                        return@launch
                    }
                    if (currentPrize.state != PrizeState.AVAILABLE) {
                        android.util.Log.w("PrizesScreen", "Attempted to redeem prize in invalid state: ${currentPrize.state}")
                        return@launch
                    }
                    if (currentPoints < currentPrize.cost) {
                        android.util.Log.w("PrizesScreen", "Insufficient points to redeem prize: $currentPoints < ${currentPrize.cost}")
                        return@launch
                    }

                    val result =
                        repository.updatePrize(
                            prizeId = prizeId,
                            state = PrizeState.REDEEMED,
                            deviceId = deviceId,
                            sessionId = sessionId,
                        )
                    if (result.isFailure) {
                        android.util.Log.e("PrizesScreen", "Failed to redeem prize: ${result.exceptionOrNull()?.message}")
                    }
                } catch (e: Exception) {
                    android.util.Log.e("PrizesScreen", "Exception redeeming prize", e)
                }
            }
        },
        onDeletePrize = { prizeId ->
            scope.launch {
                try {
                    // Check if prize still exists to prevent duplicate operations
                    val currentPrize = prizes.find { it.id == prizeId }
                    if (currentPrize == null) {
                        android.util.Log.w("PrizesScreen", "Attempted to delete non-existent prize: $prizeId")
                        return@launch
                    }

                    val result = repository.deletePrize(prizeId, deviceId, sessionId)
                    if (result.isFailure) {
                        android.util.Log.e("PrizesScreen", "Failed to delete prize: ${result.exceptionOrNull()?.message}")
                    }
                } catch (e: Exception) {
                    android.util.Log.e("PrizesScreen", "Exception deleting prize", e)
                }
            }
        },
        isLoading = isLoading,
        error = error,
        deviceId = deviceId,
        deviceFriendlyName = deviceFriendlyName,
    )

    if (showCreateDialog) {
        CreatePrizeDialog(
            onDismiss = { showCreateDialog = false },
            onConfirm = { title, description, cost ->
                showCreateDialog = false // Close dialog immediately to prevent multiple submissions
                scope.launch {
                    try {
                        val result =
                            repository.createPrize(
                                sessionId = sessionId,
                                name = title,
                                description = description,
                                cost = cost,
                                comments = null,
                                deviceId = deviceId,
                            )
                        if (result.isFailure) {
                            android.util.Log.e("PrizesScreen", "Failed to create prize: ${result.exceptionOrNull()?.message}")
                        }
                    } catch (e: Exception) {
                        android.util.Log.e("PrizesScreen", "Exception creating prize", e)
                    }
                }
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
    deviceId: String = "",
    deviceFriendlyName: String? = null,
) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Available", "Proposed", "Redeemed")

    // Sort state
    var currentSort by remember { mutableStateOf(SortOption.CREATION_DATE) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Prizes",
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
            // DARER can create in Available tab (index 0), DOER can propose in Proposed tab (index 1)
            val shouldShowCreateButton = when {
                isDarer && selectedTab == 0 -> true // DARER can create in Available tab
                !isDarer && selectedTab == 1 -> true // DOER can propose in Proposed tab
                else -> false
            }

            if (shouldShowCreateButton) {
                FloatingActionButton(
                    onClick = onCreatePrize,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.seductivePulse(),
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = "Add Prize",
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
                    val tabFilteredPrizes =
                        when (selectedTab) {
                            0 -> prizes.filter { it.state == PrizeState.AVAILABLE }
                            1 -> prizes.filter { it.state == PrizeState.PROPOSED }
                            2 -> prizes.filter { it.state == PrizeState.REDEEMED }
                            else -> emptyList()
                        }

                    // Apply sorting
                    val sortedPrizes = ListUtils.sortPrizes(tabFilteredPrizes, currentSort)

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(NoirDimens.gutter),
                        modifier =
                            Modifier
                                .fillMaxHeight()
                                .padding(horizontal = NoirDimens.margin),
                    ) {
                        items(sortedPrizes) { prize ->
                            PrizeCard(
                                prize = prize,
                                onApprove = { onApprovePrize(prize.id) },
                                onReject = { onRejectPrize(prize.id) },
                                onRedeem = { onRedeemPrize(prize.id) },
                                onDelete = { onDeletePrize(prize.id) },
                                isDarer = isDarer,
                                currentPoints = currentPoints,
                            )
                        }

                        if (sortedPrizes.isEmpty()) {
                            item {
                                val emptyStateType =
                                    when {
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
