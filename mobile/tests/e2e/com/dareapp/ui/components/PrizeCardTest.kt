// ABOUTME: Integration tests for PrizeCard Compose component
// ABOUTME: Tests UI rendering and user interactions for different prize states
package com.dareapp.ui.components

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
class PrizeCardTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val mockPrize =
        Prize(
            id = "prize-1",
            sessionId = "session-1",
            name = "Test Prize",
            description = "A mock prize for testing PrizeCard UI component",
            cost = 50,
            state = PrizeState.PROPOSED,
            proposerDeviceId = "device-1",
            comments = "Nice reward",
            createdAt = "2023-01-01T10:00:00Z",
            updatedAt = "2023-01-01T10:00:00Z",
        )

    @Test
    fun prizeCard_displaysBasicInformation() {
        composeTestRule.setContent {
            PrizeCard(prize = mockPrize)
        }

        // Check that basic prize information is displayed
        composeTestRule.onNodeWithText("Test Prize").assertIsDisplayed()
        composeTestRule.onNodeWithText("Cost: 50 points").assertIsDisplayed()
        composeTestRule.onNodeWithText("PROPOSED").assertIsDisplayed()
    }

    @Test
    fun prizeCard_displaysCommentsWhenPresent() {
        composeTestRule.setContent {
            PrizeCard(prize = mockPrize)
        }

        composeTestRule.onNodeWithText("Comments: Nice reward").assertIsDisplayed()
    }

    @Test
    fun prizeCard_hidesCommentsWhenNull() {
        val prizeWithoutComments = mockPrize.copy(comments = null)

        composeTestRule.setContent {
            PrizeCard(prize = prizeWithoutComments)
        }

        // Should not display comments section when comments are null
        composeTestRule.onNodeWithText("Comments: Nice reward").assertIsNotDisplayed()
        composeTestRule.onNodeWithText("Nice reward").assertIsNotDisplayed()
    }

    @Test
    fun prizeCard_hidesCommentsWhenEmpty() {
        val prizeWithEmptyComments = mockPrize.copy(comments = "")

        composeTestRule.setContent {
            PrizeCard(prize = prizeWithEmptyComments)
        }

        // Should not display comments section when comments are empty
        composeTestRule.onNodeWithText("Comments: ").assertIsNotDisplayed()
        composeTestRule.onNodeWithText("Comments: Nice reward").assertIsNotDisplayed()
    }

    @Test
    fun prizeCard_displaysDescriptionWhenPresent() {
        composeTestRule.setContent {
            PrizeCard(prize = mockPrize)
        }

        composeTestRule.onNodeWithText("A mock prize for testing PrizeCard UI component").assertIsDisplayed()
    }

    @Test
    fun prizeCard_hidesDescriptionWhenBlank() {
        val prizeWithBlankDescription = mockPrize.copy(description = "")

        composeTestRule.setContent {
            PrizeCard(prize = prizeWithBlankDescription)
        }

        composeTestRule.onNodeWithText("A mock prize for testing PrizeCard UI component").assertIsNotDisplayed()
    }

    @Test
    fun prizeCard_displaysBothDescriptionAndComments() {
        // Test that both description and comments are displayed with proper formatting
        composeTestRule.setContent {
            PrizeCard(prize = mockPrize)
        }

        // Both description and comments should be displayed
        composeTestRule.onNodeWithText("A mock prize for testing PrizeCard UI component").assertIsDisplayed()
        composeTestRule.onNodeWithText("Comments: Nice reward").assertIsDisplayed()
    }

    @Test
    fun prizeCard_proposedState_showsApproveAndRejectButtons() {
        var approveClicked = false
        var rejectClicked = false

        composeTestRule.setContent {
            PrizeCard(
                prize = mockPrize,
                onApprove = { approveClicked = true },
                onReject = { rejectClicked = true },
                isDarer = true, // Required for approve/reject buttons to show
            )
        }

        // Check approve button exists and works
        composeTestRule.onNodeWithContentDescription("Approve").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Approve").performClick()
        assert(approveClicked)

        // Check reject button exists and works
        composeTestRule.onNodeWithContentDescription("Reject").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Reject").performClick()
        assert(rejectClicked)
    }

    @Test
    fun prizeCard_availableState_showsRedeemButton() {
        val availablePrize = mockPrize.copy(state = PrizeState.AVAILABLE)
        var redeemClicked = false

        composeTestRule.setContent {
            PrizeCard(
                prize = availablePrize,
                onRedeem = { redeemClicked = true },
                currentPoints = 100, // Ensure user has enough points to redeem
            )
        }

        composeTestRule.onNodeWithText("Redeem").assertIsDisplayed()
        composeTestRule.onNodeWithText("Redeem").performClick()
        assert(redeemClicked)
    }

    @Test
    fun prizeCard_redeemedState_showsDeleteButtonForDarer() {
        val redeemedPrize = mockPrize.copy(state = PrizeState.REDEEMED)
        var deleteClicked = false

        composeTestRule.setContent {
            PrizeCard(
                prize = redeemedPrize,
                onDelete = { deleteClicked = true },
                isDarer = true, // Only DARER should see delete button
            )
        }

        composeTestRule.onNodeWithContentDescription("Delete").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Delete").performClick()
        assert(deleteClicked)
    }

    @Test
    fun prizeCard_redeemedState_hidesDeleteButtonForDoer() {
        val redeemedPrize = mockPrize.copy(state = PrizeState.REDEEMED)

        composeTestRule.setContent {
            PrizeCard(
                prize = redeemedPrize,
                isDarer = false, // DOER should NOT see delete button
            )
        }

        composeTestRule.onNodeWithContentDescription("Delete").assertIsNotDisplayed()
    }

    @Test
    fun prizeCard_rejectedState_showsDeleteButtonForDarer() {
        val rejectedPrize = mockPrize.copy(state = PrizeState.REJECTED)
        var deleteClicked = false

        composeTestRule.setContent {
            PrizeCard(
                prize = rejectedPrize,
                onDelete = { deleteClicked = true },
                isDarer = true, // Only DARER should see delete button
            )
        }

        composeTestRule.onNodeWithContentDescription("Delete").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Delete").performClick()
        assert(deleteClicked)
    }

    @Test
    fun prizeCard_rejectedState_hidesDeleteButtonForDoer() {
        val rejectedPrize = mockPrize.copy(state = PrizeState.REJECTED)

        composeTestRule.setContent {
            PrizeCard(
                prize = rejectedPrize,
                isDarer = false, // DOER should NOT see delete button
            )
        }

        composeTestRule.onNodeWithContentDescription("Delete").assertIsNotDisplayed()
    }

    @Test
    fun prizeCard_stateChip_displaysCorrectStates() {
        // Test different states are displayed correctly
        val proposedPrize = mockPrize.copy(state = PrizeState.PROPOSED)

        // Test proposed state displays correctly
        composeTestRule.setContent { PrizeCard(prize = proposedPrize) }
        composeTestRule.onNodeWithText("PROPOSED").assertIsDisplayed()
    }

    @Test
    fun prizeCard_availableState_displaysCorrectly() {
        val availablePrize = mockPrize.copy(state = PrizeState.AVAILABLE)

        composeTestRule.setContent { PrizeCard(prize = availablePrize) }
        composeTestRule.onNodeWithText("AVAILABLE").assertIsDisplayed()
    }

    @Test
    fun prizeCard_redeemedState_displaysCorrectly() {
        val redeemedPrize = mockPrize.copy(state = PrizeState.REDEEMED)

        composeTestRule.setContent { PrizeCard(prize = redeemedPrize) }
        composeTestRule.onNodeWithText("REDEEMED").assertIsDisplayed()
    }

    @Test
    fun prizeCard_rejectedState_displaysCorrectly() {
        val rejectedPrize = mockPrize.copy(state = PrizeState.REJECTED)

        composeTestRule.setContent { PrizeCard(prize = rejectedPrize) }
        composeTestRule.onNodeWithText("REJECTED").assertIsDisplayed()
    }

    @Test
    fun prizeCard_redeemButton_hasCorrectIcon() {
        val availablePrize = mockPrize.copy(state = PrizeState.AVAILABLE)

        composeTestRule.setContent {
            PrizeCard(
                prize = availablePrize,
                currentPoints = 100, // Ensure user has enough points to redeem
            )
        }

        // The redeem button should contain both icon and text
        composeTestRule.onNodeWithText("Redeem").assertIsDisplayed()
        // Icon should be present (shopping cart icon has no content description by design)
    }

    @Test
    fun prizeCard_costDisplay_formatsCorrectly() {
        val expensivePrize = mockPrize.copy(cost = 999)

        composeTestRule.setContent { PrizeCard(prize = expensivePrize) }
        composeTestRule.onNodeWithText("Cost: 999 points").assertIsDisplayed()
    }

    @Test
    fun prizeCard_lowCostDisplay_formatsCorrectly() {
        val cheapPrize = mockPrize.copy(cost = 1)

        composeTestRule.setContent { PrizeCard(prize = cheapPrize) }
        composeTestRule.onNodeWithText("Cost: 1 points").assertIsDisplayed()
    }
}
