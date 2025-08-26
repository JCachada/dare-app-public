// ABOUTME: Integration tests for PrizesScreen Compose UI
// ABOUTME: Tests screen rendering, tab navigation, and prize list functionality
package com.dareapp.ui.screens

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.dareapp.data.prizes.Prize
import com.dareapp.data.prizes.PrizeState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PrizesScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val mockPrizes =
        listOf(
            Prize(
                id = "prize-1",
                sessionId = "session-1",
                name = "Available Prize",
                description = "An available prize for testing screen functionality",
                cost = 50,
                state = PrizeState.AVAILABLE,
                proposerDeviceId = "device-1",
                comments = "Test prize description",
                createdAt = "2023-01-01T10:00:00Z",
                updatedAt = "2023-01-01T10:00:00Z",
            ),
            Prize(
                id = "prize-2",
                sessionId = "session-1",
                name = "Proposed Prize",
                description = "A proposed prize awaiting approval in tests",
                cost = 75,
                state = PrizeState.PROPOSED,
                proposerDeviceId = "device-1",
                comments = "Test proposed prize",
                createdAt = "2023-01-01T11:00:00Z",
                updatedAt = "2023-01-01T11:00:00Z",
            ),
            Prize(
                id = "prize-3",
                sessionId = "session-1",
                name = "Redeemed Prize",
                description = "A redeemed prize for testing completed states",
                cost = 100,
                state = PrizeState.REDEEMED,
                proposerDeviceId = "device-1",
                comments = "Test redeemed prize",
                createdAt = "2023-01-01T12:00:00Z",
                updatedAt = "2023-01-01T12:00:00Z",
            ),
        )

    @Test
    fun prizesScreen_displaysTitle() {
        composeTestRule.setContent {
            PrizesScreenContent(prizes = mockPrizes)
        }

        composeTestRule.onNodeWithText("Prizes").assertIsDisplayed()
    }

    @Test
    fun prizesScreen_displaysTabs() {
        composeTestRule.setContent {
            PrizesScreenContent(prizes = mockPrizes)
        }

        composeTestRule.onNodeWithText("Available").assertIsDisplayed()
        composeTestRule.onNodeWithText("Proposed").assertIsDisplayed()
        composeTestRule.onNodeWithText("Redeemed").assertIsDisplayed()
    }

    @Test
    fun prizesScreen_availableTab_showsOnlyAvailablePrizes() {
        composeTestRule.setContent {
            PrizesScreenContent(prizes = mockPrizes)
        }

        // Available tab should be selected by default
        composeTestRule.onNodeWithText("Available Prize").assertIsDisplayed()
        composeTestRule.onNodeWithText("Proposed Prize").assertIsNotDisplayed()
        composeTestRule.onNodeWithText("Redeemed Prize").assertIsNotDisplayed()
    }

    @Test
    fun prizesScreen_proposedTab_showsOnlyProposedPrizes() {
        composeTestRule.setContent {
            PrizesScreenContent(prizes = mockPrizes)
        }

        // Click on Proposed tab
        composeTestRule.onNodeWithText("Proposed").performClick()

        // Should show only proposed prizes
        composeTestRule.onNodeWithText("Proposed Prize").assertIsDisplayed()
        composeTestRule.onNodeWithText("Available Prize").assertIsNotDisplayed()
        composeTestRule.onNodeWithText("Redeemed Prize").assertIsNotDisplayed()
    }

    @Test
    fun prizesScreen_redeemedTab_showsOnlyRedeemedPrizes() {
        composeTestRule.setContent {
            PrizesScreenContent(prizes = mockPrizes)
        }

        // Click on Redeemed tab
        composeTestRule.onNodeWithText("Redeemed").performClick()

        // Should show only redeemed prizes
        composeTestRule.onNodeWithText("Redeemed Prize").assertIsDisplayed()
        composeTestRule.onNodeWithText("Available Prize").assertIsNotDisplayed()
        composeTestRule.onNodeWithText("Proposed Prize").assertIsNotDisplayed()
    }

    @Test
    fun prizesScreen_floatingActionButton_triggersCallback() {
        var createPrizeClicked = false

        composeTestRule.setContent {
            PrizesScreenContent(
                prizes = mockPrizes,
                onCreatePrize = { createPrizeClicked = true },
                isDarer = true, // Only DARER can see the create button
            )
        }

        composeTestRule.onNodeWithContentDescription("Add Prize").performClick()
        assert(createPrizeClicked)
    }

    @Test
    fun prizesScreen_displaysSortBar() {
        composeTestRule.setContent {
            PrizesScreenContent(prizes = mockPrizes)
        }

        // Check that sort button is displayed
        composeTestRule.onNodeWithText("Sort: Creation Date").assertIsDisplayed()
    }

    @Test
    fun prizesScreen_emptyState_showsWhenNoPrizes() {
        composeTestRule.setContent {
            PrizesScreenContent(prizes = emptyList())
        }

        composeTestRule.onNodeWithText("No Available Prizes").assertIsDisplayed()
        composeTestRule.onNodeWithText("All prizes have been redeemed or are awaiting approval.").assertIsDisplayed()
    }

    @Test
    fun prizesScreen_emptyState_showsCorrectMessageForEachTab() {
        composeTestRule.setContent {
            PrizesScreenContent(prizes = emptyList())
        }

        // Available tab (default)
        composeTestRule.onNodeWithText("No Available Prizes").assertIsDisplayed()

        // Switch to Proposed tab
        composeTestRule.onNodeWithText("Proposed").performClick()
        composeTestRule.onNodeWithText("No Proposed Prizes").assertIsDisplayed()

        // Switch to Redeemed tab
        composeTestRule.onNodeWithText("Redeemed").performClick()
        composeTestRule.onNodeWithText("No Redeemed Prizes").assertIsDisplayed()
    }

    @Test
    fun prizesScreen_createButton_onlyVisibleForDarerInAvailableTab() {
        // Test DARER sees create button only in Available tab
        composeTestRule.setContent {
            PrizesScreenContent(
                prizes = mockPrizes,
                isDarer = true,
            )
        }

        // Available tab (default) - DARER should see create button
        composeTestRule.onNodeWithContentDescription("Add Prize").assertIsDisplayed()

        // Switch to Proposed tab - DARER should NOT see create button
        composeTestRule.onNodeWithText("Proposed").performClick()
        composeTestRule.onNodeWithContentDescription("Add Prize").assertIsNotDisplayed()

        // Switch to Redeemed tab - DARER should NOT see create button
        composeTestRule.onNodeWithText("Redeemed").performClick()
        composeTestRule.onNodeWithContentDescription("Add Prize").assertIsNotDisplayed()

        // Switch back to Available tab - DARER should see create button again
        composeTestRule.onNodeWithText("Available").performClick()
        composeTestRule.onNodeWithContentDescription("Add Prize").assertIsDisplayed()
    }

    @Test
    fun prizesScreen_createButton_correctlyVisibleForDoer() {
        // Test DOER sees create button only in Proposed tab (can propose prizes)
        composeTestRule.setContent {
            PrizesScreenContent(
                prizes = mockPrizes,
                isDarer = false, // DOER role
            )
        }

        // Available tab (default) - DOER should NOT see create button
        composeTestRule.onNodeWithContentDescription("Add Prize").assertIsNotDisplayed()

        // Switch to Proposed tab - DOER SHOULD see create button (can propose prizes)
        composeTestRule.onNodeWithText("Proposed").performClick()
        composeTestRule.onNodeWithContentDescription("Add Prize").assertIsDisplayed()

        // Switch to Redeemed tab - DOER should NOT see create button
        composeTestRule.onNodeWithText("Redeemed").performClick()
        composeTestRule.onNodeWithContentDescription("Add Prize").assertIsNotDisplayed()
    }
}
