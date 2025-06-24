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
import com.dareapp.data.models.Prize
import com.dareapp.data.models.PrizeState
import com.dareapp.ui.components.PrizeCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrizesScreen(
    prizes: List<Prize> = emptyList(),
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

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .padding(16.dp),
    ) {
        Text(
            text = "Prizes",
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
                val filteredPrizes =
                    when (selectedTab) {
                        0 -> prizes.filter { it.state == PrizeState.AVAILABLE }
                        1 -> prizes.filter { it.state == PrizeState.PROPOSED }
                        2 -> prizes.filter { it.state == PrizeState.REDEEMED }
                        else -> emptyList()
                    }

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxHeight(),
                ) {
                    items(filteredPrizes) { prize ->
                        PrizeCard(
                            prize = prize,
                            onApprove = { onApprovePrize(prize.id) },
                            onReject = { onRejectPrize(prize.id) },
                            onRedeem = { onRedeemPrize(prize.id) },
                            onDelete = { onDeletePrize(prize.id) },
                        )
                    }

                    if (filteredPrizes.isEmpty()) {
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
                                            0 -> "No available prizes"
                                            1 -> "No proposed prizes"
                                            2 -> "No redeemed prizes"
                                            else -> "No prizes found"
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
            onClick = onCreatePrize,
            modifier =
                Modifier
                    .align(Alignment.End)
                    .padding(top = 16.dp),
        ) {
            Icon(Icons.Default.Add, contentDescription = "Create Prize")
        }
    }
}
