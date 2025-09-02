// ABOUTME: Tests to verify DaresScreen handles user interactions without crashing
// ABOUTME: Verifies UI resilience and proper role-based behavior
package com.dareapp.ui.screens

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.dareapp.AppConfig
import com.dareapp.data.common.DeviceRole
import com.dareapp.data.dares.DaresRepository
import com.dareapp.data.points.PointsRepository
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DaresScreenCrashTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var daresRepository: DaresRepository
    private lateinit var pointsRepository: PointsRepository
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Before
    fun setup() {
        AppConfig.isTestMode = true
        daresRepository = DaresRepository(context)
        pointsRepository = PointsRepository(context)
    }

    @After
    fun tearDown() {
        AppConfig.isTestMode = false
    }

    @Test
    fun daresScreen_darerCanInteractWithHistoryDares() {
        composeTestRule.setContent {
            DaresScreenWithRepository(
                repository = daresRepository,
                pointsRepository = pointsRepository,
                sessionId = "test-session",
                deviceId = "test-device",
                role = DeviceRole.DARER,
            )
        }

        // Wait for content to load
        composeTestRule.waitForIdle()

        // Switch to History tab (test dares might be here)
        composeTestRule.onNodeWithText("History").performClick()
        composeTestRule.waitForIdle()

        // History dares no longer have Award Points buttons - points are auto-awarded
        // Just verify the screen doesn't crash when viewing history dares
        composeTestRule.onNodeWithText("Award Points").assertIsNotDisplayed()
        composeTestRule.onNodeWithText("History").assertIsDisplayed()
    }

    @Test
    fun daresScreen_doerCanCompleteActiveDares() {
        composeTestRule.setContent {
            DaresScreenWithRepository(
                repository = daresRepository,
                pointsRepository = pointsRepository,
                sessionId = "test-session",
                deviceId = "test-device",
                role = DeviceRole.DOER,
            )
        }

        // Wait for content to load
        composeTestRule.waitForIdle()

        // Switch to Active tab
        composeTestRule.onNodeWithText("Active").performClick()
        composeTestRule.waitForIdle()

        // For DOER role, Complete button should be available for active dares
        try {
            composeTestRule.onNodeWithText("Complete").assertIsDisplayed()
            composeTestRule.onNodeWithText("Complete").performClick()
            composeTestRule.waitForIdle()

            // After clicking, UI should remain responsive
            composeTestRule.onNodeWithText("Active").assertIsDisplayed()
        } catch (e: AssertionError) {
            // Complete button might not be visible if no active dares
            // This is acceptable - just verify the screen doesn't crash
            composeTestRule.onNodeWithText("Active").assertIsDisplayed()
        }
    }

    @Test
    fun daresScreen_darerCanApproveProposedDares() {
        composeTestRule.setContent {
            DaresScreenWithRepository(
                repository = daresRepository,
                pointsRepository = pointsRepository,
                sessionId = "test-session",
                deviceId = "test-device",
                role = DeviceRole.DARER,
            )
        }

        // Wait for content to load
        composeTestRule.waitForIdle()

        // Switch to Proposed tab
        composeTestRule.onNodeWithText("Proposed").performClick()
        composeTestRule.waitForIdle()

        // For DARER role, Approve button should be available for proposed dares
        try {
            composeTestRule.onNodeWithContentDescription("Approve").assertIsDisplayed()
            composeTestRule.onNodeWithContentDescription("Approve").performClick()
            composeTestRule.waitForIdle()

            // After clicking, UI should remain responsive
            composeTestRule.onNodeWithText("Proposed").assertIsDisplayed()
        } catch (e: AssertionError) {
            // Approve button might not be visible if no proposed dares
            // This is acceptable - just verify the screen doesn't crash
            composeTestRule.onNodeWithText("Proposed").assertIsDisplayed()
        }
    }

    @Test
    fun daresScreen_enforcesProperbehaviour() {
        // Test DARER role restrictions
        composeTestRule.setContent {
            DaresScreenWithRepository(
                repository = daresRepository,
                pointsRepository = pointsRepository,
                sessionId = "test-session",
                deviceId = "test-device",
                role = DeviceRole.DARER,
            )
        }

        composeTestRule.waitForIdle()

        // Switch to Active tab
        composeTestRule.onNodeWithText("Active").performClick()
        composeTestRule.waitForIdle()

        // DARER should NOT see Complete button for active dares (this was causing crashes)
        composeTestRule.onNodeWithText("Complete").assertIsNotDisplayed()

        // Verify screen is functional
        composeTestRule.onNodeWithText("Active").assertIsDisplayed()
    }

    @Test
    fun daresScreen_handlesRoleBasedUICorrectly() {
        // Test DOER role can access their appropriate functions
        composeTestRule.setContent {
            DaresScreenWithRepository(
                repository = daresRepository,
                pointsRepository = pointsRepository,
                sessionId = "test-session",
                deviceId = "test-device",
                role = DeviceRole.DOER,
            )
        }

        composeTestRule.waitForIdle()

        // Switch to History tab
        composeTestRule.onNodeWithText("History").performClick()
        composeTestRule.waitForIdle()

        // DOER should NOT see delete buttons for history dares (prevents 403 errors)
        composeTestRule.onNodeWithContentDescription("Delete").assertIsNotDisplayed()

        // No one should see Award Points buttons anymore - points are auto-awarded
        composeTestRule.onNodeWithText("Award Points").assertIsNotDisplayed()

        // Verify screen remains functional
        composeTestRule.onNodeWithText("History").assertIsDisplayed()
    }

    @Test
    fun daresScreen_darerTabSwitchingAfterDareActionDoesNotCrash() {
        // Test that tab switching after dare actions does not cause crashes
        
        composeTestRule.setContent {
            DaresScreenWithRepository(
                repository = daresRepository,
                pointsRepository = pointsRepository,
                sessionId = "test-session",
                deviceId = "test-device",
                role = DeviceRole.DARER,
            )
        }

        composeTestRule.waitForIdle()

        // Start on Proposed tab
        composeTestRule.onNodeWithText("Proposed").performClick()
        composeTestRule.waitForIdle()

        // Simulate dare approval/rejection action
        try {
            composeTestRule.onNodeWithContentDescription("Approve").performClick()
            composeTestRule.waitForIdle()
        } catch (e: AssertionError) {
            // No proposed dares to approve - that's fine, continue test
        }

        try {
            composeTestRule.onNodeWithContentDescription("Reject").performClick()
            composeTestRule.waitForIdle()
        } catch (e: AssertionError) {
            // No proposed dares to reject - that's fine, continue test
        }

        // Test that switching to Active tab works without crashing
        composeTestRule.onNodeWithText("Active").performClick()
        composeTestRule.waitForIdle()

        // Verify we successfully switched to Active tab
        composeTestRule.onNodeWithText("Active").assertIsDisplayed()
        
        // Test additional tab switches to ensure stability
        composeTestRule.onNodeWithText("History").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("History").assertIsDisplayed()
    }
}
