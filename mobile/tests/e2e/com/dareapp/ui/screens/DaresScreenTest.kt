// ABOUTME: Integration tests for DaresScreen Compose UI
// ABOUTME: Tests screen rendering, tab navigation, and list functionality
package com.dareapp.ui.screens

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.dareapp.data.models.Dare
import com.dareapp.data.models.DareState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DaresScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val mockDares =
        listOf(
            Dare(
                id = "dare-1",
                sessionId = "session-1",
                title = "Active Dare",
                conditions = "Do something active",
                points = 10,
                state = DareState.ACTIVE,
                proposerDeviceId = "device-1",
                pointsAwarded = false,
                createdAt = "2023-01-01T10:00:00Z",
                updatedAt = "2023-01-01T10:00:00Z",
            ),
            Dare(
                id = "dare-2",
                sessionId = "session-1",
                title = "Proposed Dare",
                conditions = "Do something proposed",
                points = 15,
                state = DareState.PROPOSED,
                proposerDeviceId = "device-1",
                pointsAwarded = false,
                createdAt = "2023-01-01T11:00:00Z",
                updatedAt = "2023-01-01T11:00:00Z",
            ),
            Dare(
                id = "dare-3",
                sessionId = "session-1",
                title = "Completed Dare",
                conditions = "Do something completed",
                points = 20,
                state = DareState.COMPLETED,
                proposerDeviceId = "device-1",
                pointsAwarded = true,
                createdAt = "2023-01-01T12:00:00Z",
                updatedAt = "2023-01-01T12:00:00Z",
            ),
        )

    @Test
    fun daresScreen_displaysTitle() {
        composeTestRule.setContent {
            DaresScreenContent(dares = mockDares)
        }

        // Note: This test is for isolated DaresScreenContent, not full app
        // If this starts failing with "multiple nodes", it means the component structure changed
        composeTestRule.onNodeWithText("Dares").assertIsDisplayed()
    }

    @Test
    fun daresScreen_displaysTabs() {
        composeTestRule.setContent {
            DaresScreenContent(dares = mockDares)
        }

        composeTestRule.onNodeWithText("Active").assertIsDisplayed()
        composeTestRule.onNodeWithText("Proposed").assertIsDisplayed()
        composeTestRule.onNodeWithText("Completed").assertIsDisplayed()
    }

    @Test
    fun daresScreen_activeTab_showsOnlyActiveDares() {
        composeTestRule.setContent {
            DaresScreenContent(dares = mockDares)
        }

        // Active tab should be selected by default
        composeTestRule.onNodeWithText("Active Dare").assertIsDisplayed()
        composeTestRule.onNodeWithText("Proposed Dare").assertIsNotDisplayed()
        composeTestRule.onNodeWithText("Completed Dare").assertIsNotDisplayed()
    }

    @Test
    fun daresScreen_proposedTab_showsOnlyProposedDares() {
        composeTestRule.setContent {
            DaresScreenContent(dares = mockDares)
        }

        // Click on Proposed tab
        composeTestRule.onNodeWithText("Proposed").performClick()

        // Should show only proposed dares
        composeTestRule.onNodeWithText("Proposed Dare").assertIsDisplayed()
        composeTestRule.onNodeWithText("Active Dare").assertIsNotDisplayed()
        composeTestRule.onNodeWithText("Completed Dare").assertIsNotDisplayed()
    }

    @Test
    fun daresScreen_floatingActionButton_triggersCallback_forDarer() {
        var createDareClicked = false

        composeTestRule.setContent {
            DaresScreenContent(
                dares = mockDares,
                onCreateDare = { createDareClicked = true },
                isDarer = true, // Darer can create in Active tab (default tab)
            )
        }

        composeTestRule.onNodeWithContentDescription("Add Dare").performClick()
        assert(createDareClicked)
    }

    @Test
    fun daresScreen_floatingActionButton_triggersCallback_forDoer() {
        var createDareClicked = false

        composeTestRule.setContent {
            DaresScreenContent(
                dares = mockDares,
                onCreateDare = { createDareClicked = true },
                isDarer = false, // Doer can create in Proposed tab
            )
        }

        // Switch to Proposed tab where Doer can create dares
        composeTestRule.onNodeWithText("Proposed").performClick()

        composeTestRule.onNodeWithContentDescription("Add Dare").performClick()
        assert(createDareClicked)
    }

    @Test
    fun daresScreen_displaysSortBar() {
        composeTestRule.setContent {
            DaresScreenContent(dares = mockDares)
        }

        // Check that sort button is displayed
        composeTestRule.onNodeWithText("Sort: Creation Date").assertIsDisplayed()
    }

    @Test
    fun daresScreen_emptyState_showsWhenNoDares_forDoer() {
        composeTestRule.setContent {
            DaresScreenContent(dares = emptyList(), isDarer = false)
        }

        composeTestRule.onNodeWithText("No Active Dares").assertIsDisplayed()
        composeTestRule.onNodeWithText("All dares are completed or proposed. Great work!").assertIsDisplayed()
    }

    @Test
    fun daresScreen_emptyState_showsWhenNoDares_forDarer() {
        composeTestRule.setContent {
            DaresScreenContent(dares = emptyList(), isDarer = true)
        }

        composeTestRule.onNodeWithText("No Active Dares").assertIsDisplayed()
        composeTestRule
            .onNodeWithText(
                "No active dares yet. Create a dare for the dare doer or approve proposed dares to get started!",
            ).assertIsDisplayed()
    }

    @Test
    fun daresScreen_emptyState_showsCorrectMessageForEachTab_forDoer() {
        composeTestRule.setContent {
            DaresScreenContent(dares = emptyList(), isDarer = false)
        }

        // Active tab (default)
        composeTestRule.onNodeWithText("No Active Dares").assertIsDisplayed()

        // Switch to Proposed tab
        composeTestRule.onNodeWithText("Proposed").performClick()
        composeTestRule.onNodeWithText("No Proposed Dares").assertIsDisplayed()

        // Switch to Completed tab
        composeTestRule.onNodeWithText("Completed").performClick()
        composeTestRule.onNodeWithText("No Completed Dares").assertIsDisplayed()
    }

    @Test
    fun daresScreen_emptyState_showsCorrectMessageForEachTab_forDarer() {
        composeTestRule.setContent {
            DaresScreenContent(dares = emptyList(), isDarer = true)
        }

        // Active tab (default)
        composeTestRule.onNodeWithText("No Active Dares").assertIsDisplayed()

        // Switch to Proposed tab
        composeTestRule.onNodeWithText("Proposed").performClick()
        composeTestRule.onNodeWithText("No Proposed Dares").assertIsDisplayed()

        // Switch to Completed tab
        composeTestRule.onNodeWithText("Completed").performClick()
        composeTestRule.onNodeWithText("No Completed Dares").assertIsDisplayed()
    }

    @Test
    fun daresScreen_completedTab_showsOnlyCompletedDares() {
        composeTestRule.setContent {
            DaresScreenContent(dares = mockDares)
        }

        // Click on Completed tab
        composeTestRule.onNodeWithText("Completed").performClick()

        // Should show only completed dares
        composeTestRule.onNodeWithText("Completed Dare").assertIsDisplayed()
        composeTestRule.onNodeWithText("Active Dare").assertIsNotDisplayed()
        composeTestRule.onNodeWithText("Proposed Dare").assertIsNotDisplayed()
    }
}
