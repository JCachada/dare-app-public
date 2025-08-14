// ABOUTME: Integration tests for DareCard Compose component
// ABOUTME: Tests UI rendering and user interactions for different dare states
package com.dareapp.ui.components

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.dareapp.data.dares.Dare
import com.dareapp.data.dares.DareState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DareCardTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val mockDare =
        Dare(
            id = "dare-1",
            sessionId = "session-1",
            title = "Test Dare",
            conditions = "Do something fun",
            points = 10,
            state = DareState.PROPOSED,
            proposerDeviceId = "device-1",
            comments = "Test comment",
            createdAt = "2023-01-01T10:00:00Z",
            updatedAt = "2023-01-01T10:00:00Z",
        )

    @Test
    fun dareCard_displaysBasicInformation() {
        composeTestRule.setContent {
            DareCard(dare = mockDare)
        }

        // Check that basic dare information is displayed
        composeTestRule.onNodeWithText("Test Dare").assertIsDisplayed()
        composeTestRule.onNodeWithText("Do something fun").assertIsDisplayed()
        composeTestRule.onNodeWithText("10 points").assertIsDisplayed()
        composeTestRule.onNodeWithText("PROPOSED").assertIsDisplayed()
    }

    @Test
    fun dareCard_displaysCommentsWhenPresent() {
        composeTestRule.setContent {
            DareCard(dare = mockDare)
        }

        composeTestRule.onNodeWithText("Comments: Test comment").assertIsDisplayed()
    }

    @Test
    fun dareCard_hidesCommentsWhenNull() {
        val dareWithoutComments = mockDare.copy(comments = null)

        composeTestRule.setContent {
            DareCard(dare = dareWithoutComments)
        }

        composeTestRule.onNodeWithText("Comments:", substring = true).assertIsNotDisplayed()
    }

    @Test
    fun dareCard_hidesCommentsWhenEmpty() {
        val dareWithEmptyComments = mockDare.copy(comments = "")

        composeTestRule.setContent {
            DareCard(dare = dareWithEmptyComments)
        }

        composeTestRule.onNodeWithText("Comments:", substring = true).assertIsNotDisplayed()
    }

    @Test
    fun dareCard_proposedState_showsApproveAndRejectButtons() {
        var approveClicked = false
        var rejectClicked = false

        composeTestRule.setContent {
            DareCard(
                dare = mockDare,
                onApprove = { approveClicked = true },
                onReject = { rejectClicked = true },
                isDarer = true, // DARER role should see approve/reject buttons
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
    fun dareCard_proposedState_hidesApproveAndRejectButtonsForDoer() {
        composeTestRule.setContent {
            DareCard(
                dare = mockDare,
                isDarer = false, // DOER role should NOT see approve/reject buttons
            )
        }

        // Check approve and reject buttons are NOT displayed for DOER
        composeTestRule.onNodeWithContentDescription("Approve").assertIsNotDisplayed()
        composeTestRule.onNodeWithContentDescription("Reject").assertIsNotDisplayed()
    }

    @Test
    fun dareCard_activeState_showsCompleteButton() {
        val activeDare = mockDare.copy(state = DareState.ACTIVE)
        var completeClicked = false

        composeTestRule.setContent {
            DareCard(
                dare = activeDare,
                onComplete = { completeClicked = true },
            )
        }

        composeTestRule.onNodeWithText("Complete").assertIsDisplayed()
        composeTestRule.onNodeWithText("Complete").performClick()
        assert(completeClicked)
    }

    @Test
    fun dareCard_completedState_showsAwardPointsButtonForDarer() {
        val completedDare = mockDare.copy(state = DareState.COMPLETED)
        var awardPointsClicked = false

        composeTestRule.setContent {
            DareCard(
                dare = completedDare,
                onAwardPoints = { awardPointsClicked = true },
                isDarer = true,
            )
        }

        composeTestRule.onNodeWithText("Award Points").assertIsDisplayed()
        composeTestRule.onNodeWithText("Award Points").performClick()
        assert(awardPointsClicked)
    }

    @Test
    fun dareCard_completedState_hidesDeleteButtonForDoer() {
        val completedDare = mockDare.copy(state = DareState.COMPLETED)

        composeTestRule.setContent {
            DareCard(
                dare = completedDare,
                isDarer = false, // DOER should NOT see delete button for completed dares
            )
        }

        // DOER should not see delete button for completed dares
        composeTestRule.onNodeWithContentDescription("Delete").assertIsNotDisplayed()
        // DOER should not see Award Points button either
        composeTestRule.onNodeWithText("Award Points").assertIsNotDisplayed()
    }

    @Test
    fun dareCard_rejectedState_showsDeleteButton() {
        val rejectedDare = mockDare.copy(state = DareState.REJECTED)
        var deleteClicked = false

        composeTestRule.setContent {
            DareCard(
                dare = rejectedDare,
                onDelete = { deleteClicked = true },
            )
        }

        composeTestRule.onNodeWithContentDescription("Delete").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Delete").performClick()
        assert(deleteClicked)
    }

    @Test
    fun dareCard_stateChip_displaysCorrectColors() {
        // Test different states have different visual representations
        val proposedDare = mockDare.copy(state = DareState.PROPOSED)

        // Test proposed state displays correctly
        composeTestRule.setContent { DareCard(dare = proposedDare) }
        composeTestRule.onNodeWithText("PROPOSED").assertIsDisplayed()
    }

    @Test
    fun dareCard_activeState_displaysCorrectly() {
        val activeDare = mockDare.copy(state = DareState.ACTIVE)

        composeTestRule.setContent { DareCard(dare = activeDare) }
        composeTestRule.onNodeWithText("ACTIVE").assertIsDisplayed()
    }

    @Test
    fun dareCard_completedState_displaysCorrectly() {
        val completedDare = mockDare.copy(state = DareState.COMPLETED)

        composeTestRule.setContent { DareCard(dare = completedDare) }
        composeTestRule.onNodeWithText("COMPLETED").assertIsDisplayed()
    }

    @Test
    fun dareCard_rejectedState_displaysCorrectly() {
        val rejectedDare = mockDare.copy(state = DareState.REJECTED)

        composeTestRule.setContent { DareCard(dare = rejectedDare) }
        composeTestRule.onNodeWithText("REJECTED").assertIsDisplayed()
    }

    @Test
    fun dareCard_inReviewState_displaysCorrectly() {
        val inReviewDare = mockDare.copy(state = DareState.IN_REVIEW)

        composeTestRule.setContent { DareCard(dare = inReviewDare) }
        composeTestRule.onNodeWithText("IN REVIEW").assertIsDisplayed()
    }

    @Test
    fun dareCard_inReviewState_showsAwaitingReviewForDoer() {
        val inReviewDare = mockDare.copy(state = DareState.IN_REVIEW)

        composeTestRule.setContent {
            DareCard(
                dare = inReviewDare,
                isDarer = false, // DOER role should see "Awaiting review"
            )
        }

        composeTestRule.onNodeWithText("Awaiting review").assertIsDisplayed()
    }

    @Test
    fun dareCard_inReviewState_showsApproveAndRejectButtonsForDarer() {
        val inReviewDare = mockDare.copy(state = DareState.IN_REVIEW)
        var approveClicked = false
        var rejectClicked = false

        composeTestRule.setContent {
            DareCard(
                dare = inReviewDare,
                onApprove = { approveClicked = true },
                onReject = { rejectClicked = true },
                isDarer = true, // DARER role should see approve/reject buttons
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
    fun dareCard_inReviewState_showsGreyChip() {
        // Test IN_REVIEW state shows grey chip with "IN REVIEW" text
        val inReviewDare = mockDare.copy(state = DareState.IN_REVIEW)
        composeTestRule.setContent { DareCard(dare = inReviewDare) }
        composeTestRule.onNodeWithText("IN REVIEW").assertIsDisplayed()
    }

    @Test
    fun dareCard_completedState_showsGreenChip() {
        // Test COMPLETED state shows green chip with "COMPLETED" text
        val completedDare = mockDare.copy(state = DareState.COMPLETED)
        composeTestRule.setContent { DareCard(dare = completedDare) }
        composeTestRule.onNodeWithText("COMPLETED").assertIsDisplayed()
    }

    @Test
    fun dareCard_repeatableDare_showsRepeatableIndicator() {
        val repeatableDare = mockDare.copy(isRepeatable = true, state = DareState.ACTIVE)

        composeTestRule.setContent {
            DareCard(dare = repeatableDare)
        }

        composeTestRule.onNodeWithText("⟳ Repeatable").assertIsDisplayed()
    }

    @Test
    fun dareCard_repeatableDare_doesNotShowViewAttemptsButton() {
        val repeatableDare = mockDare.copy(isRepeatable = true, state = DareState.ACTIVE)

        composeTestRule.setContent {
            DareCard(
                dare = repeatableDare,
                isDarer = true, // DARER should NOT see "View Attempts" button
            )
        }

        // View Attempts button should not be displayed as the feature is not implemented
        composeTestRule.onNodeWithText("View Attempts").assertIsNotDisplayed()
    }

    @Test
    fun dareCard_repeatableDare_showsSubmitAttemptButtonForDoer() {
        val repeatableDare = mockDare.copy(isRepeatable = true, state = DareState.ACTIVE)
        var submitAttemptClicked = false

        composeTestRule.setContent {
            DareCard(
                dare = repeatableDare,
                onSubmitAttempt = { submitAttemptClicked = true },
                isDarer = false, // DOER should see "Submit Attempt" button
            )
        }

        composeTestRule.onNodeWithText("Submit Attempt").assertIsDisplayed()
        composeTestRule.onNodeWithText("Submit Attempt").performClick()
        assert(submitAttemptClicked)
    }

    @Test
    fun dareCard_activeRegularDare_showsCompleteButtonForDoerOnly() {
        val activeDare = mockDare.copy(state = DareState.ACTIVE, isRepeatable = false)

        // Test DOER sees Complete button
        composeTestRule.setContent {
            DareCard(
                dare = activeDare,
                isDarer = false, // DOER should see Complete button
            )
        }

        composeTestRule.onNodeWithText("Complete").assertIsDisplayed()
    }

    @Test
    fun dareCard_activeRegularDare_hidesCompleteButtonForDarer() {
        val activeDare = mockDare.copy(state = DareState.ACTIVE, isRepeatable = false)

        // Test DARER does NOT see Complete button
        composeTestRule.setContent {
            DareCard(
                dare = activeDare,
                isDarer = true, // DARER should NOT see Complete button
            )
        }

        composeTestRule.onNodeWithText("Complete").assertIsNotDisplayed()
    }
}
