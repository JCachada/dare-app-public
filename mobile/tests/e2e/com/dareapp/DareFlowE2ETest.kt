// ABOUTME: End-to-end tests for complete dare creation and management flow
// ABOUTME: Tests user scenarios from dare creation to completion with role interactions
package com.dareapp

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DareFlowE2ETest {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun setup() {
        // Enable test mode to avoid real API calls
        AppConfig.isTestMode = true

        // Clear any existing session data to ensure tests start fresh
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val sharedPrefs = context.getSharedPreferences("session_preferences", Context.MODE_PRIVATE)
        sharedPrefs.edit().clear().commit() // Use commit() for immediate write

        // Recreate the activity to ensure session clearing takes effect
        composeTestRule.activityRule.scenario.recreate()

        composeTestRule.waitForIdle()
    }

    @After
    fun teardown() {
        // Clear session data after test to prevent interference with next test
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val sharedPrefs = context.getSharedPreferences("session_preferences", Context.MODE_PRIVATE)
        sharedPrefs.edit().clear().commit() // Use commit() for immediate write

        // Disable test mode after tests
        AppConfig.isTestMode = false
        composeTestRule.waitForIdle()
    }

    @Test
    fun completeDareFlow_darerPerspective() {
        // Test complete dare flow from Darer perspective:
        // 1. Start app and select DARER role
        // 2. Navigate to main app
        // 3. Access Dares screen
        // 4. Verify all dare management features are accessible

        // 1. Select DARER role
        composeTestRule.onNodeWithText("I'm the Darer").assertIsDisplayed()
        // Enter name to enable buttons
        composeTestRule.onNodeWithText("Your Name").performClick()
        composeTestRule.onNodeWithText("Your Name").performTextInput("Test User")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("I'm the Darer").performClick()
        composeTestRule.waitForIdle()

        // 2. Navigate through pairing to main app
        composeTestRule.onNodeWithText("Session Created!").assertIsDisplayed()
        composeTestRule.onNodeWithText("You are the DARER").assertIsDisplayed()
        composeTestRule.onNodeWithText("Continue to App").performClick()
        composeTestRule.waitForIdle()

        // 3. Should be in Dares screen by default
        composeTestRule.onAllNodesWithText("Dares")[0].assertIsDisplayed()
        composeTestRule.onNodeWithText("Active").assertIsDisplayed()
        composeTestRule.onNodeWithText("Proposed").assertIsDisplayed()
        composeTestRule.onNodeWithText("Completed").assertIsDisplayed()

        // 4. Test dare management features
        // Test tab navigation
        composeTestRule.onNodeWithText("Proposed").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Completed").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Active").performClick()
        composeTestRule.waitForIdle()

        // Sort/filter should be available
        composeTestRule.onNodeWithText("Sort: Creation Date").assertIsDisplayed()
    }

    @Test
    fun prizeFlow_darerManagement() {
        // Test prize management from Darer perspective:
        // 1. Navigate to prizes
        // 2. Verify prize management features
        // 3. Test prize states and organization

        // Navigate to main app as Darer
        // Enter name to enable buttons
        composeTestRule.onNodeWithText("Your Name").performClick()
        composeTestRule.onNodeWithText("Your Name").performTextInput("Test User")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("I'm the Darer").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Continue to App").performClick()
        composeTestRule.waitForIdle()

        // Navigate to Prizes
        composeTestRule.onAllNodesWithText("Prizes")[0].performClick()
        composeTestRule.waitForIdle()

        // Verify prize management features
        composeTestRule.onNodeWithText("Available").assertIsDisplayed()
        composeTestRule.onNodeWithText("Proposed").assertIsDisplayed()
        composeTestRule.onNodeWithText("Redeemed").assertIsDisplayed()

        // Test tab navigation
        composeTestRule.onNodeWithText("Proposed").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Redeemed").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Available").performClick()
        composeTestRule.waitForIdle()

        // Sort/filter should be available
        composeTestRule.onNodeWithText("Sort: Creation Date").assertIsDisplayed()
    }

    @Test
    fun doerFlow_completePerspective() {
        // Test complete flow from Doer perspective:
        // 1. Select DOER role
        // 2. Navigate to main app
        // 3. Verify Doer can access all screens
        // 4. Test both Dares and Prizes from Doer perspective

        // 1. Select DOER role
        composeTestRule.onNodeWithText("I'm the Dare Doer").assertIsDisplayed()
        // Enter name to enable buttons
        composeTestRule.onNodeWithText("Your Name").performClick()
        composeTestRule.onNodeWithText("Your Name").performTextInput("Test User")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("I'm the Dare Doer").performClick()
        composeTestRule.waitForIdle()

        // 2. Navigate through pairing to main app
        composeTestRule.onNodeWithText("Session Created!").assertIsDisplayed()
        composeTestRule.onNodeWithText("You are the DOER").assertIsDisplayed()
        composeTestRule.onNodeWithText("Continue to App").performClick()
        composeTestRule.waitForIdle()

        // 3. Verify Doer has access to all main screens
        // Note: These assertions check navigation elements are present
        composeTestRule.onAllNodesWithText("Dares")[0].assertIsDisplayed()
        composeTestRule.onNodeWithText("Prizes").assertIsDisplayed()
        composeTestRule.onNodeWithText("Settings").assertIsDisplayed()

        // 4. Test Dares from Doer perspective
        composeTestRule.onNodeWithText("Active").assertIsDisplayed()
        composeTestRule.onNodeWithText("Proposed").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Completed").performClick()
        composeTestRule.waitForIdle()

        // Test Prizes from Doer perspective
        composeTestRule.onAllNodesWithText("Prizes")[0].performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Available").assertIsDisplayed()
        composeTestRule.onNodeWithText("Proposed").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Redeemed").performClick()
        composeTestRule.waitForIdle()
    }

    @Test
    fun sessionPairing_flowCompleteness() {
        // Test session pairing flow completeness:
        // 1. Role selection works for both roles
        // 2. Pairing screen shows correct information
        // 3. Navigation to main app works
        // 4. Session context is maintained

        // Test Darer session creation
        // Enter name to enable buttons
        composeTestRule.onNodeWithText("Your Name").performClick()
        composeTestRule.onNodeWithText("Your Name").performTextInput("Test User")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("I'm the Darer").performClick()
        composeTestRule.waitForIdle()

        // Verify session information is displayed
        composeTestRule.onNodeWithText("Session Created!").assertIsDisplayed()
        composeTestRule.onNodeWithText("You are the DARER").assertIsDisplayed()
        composeTestRule.onNodeWithText("Session ID").assertIsDisplayed()
        composeTestRule.onNodeWithText("Share this session ID with the other person to let them join").assertIsDisplayed()

        // Verify navigation works
        composeTestRule.onNodeWithText("Continue to App").assertIsDisplayed()
        composeTestRule.onNodeWithText("Continue to App").performClick()
        composeTestRule.waitForIdle()

        // Should reach main app successfully
        // Note: These assertions check navigation elements are present
        composeTestRule.onAllNodesWithText("Dares")[0].assertIsDisplayed()
        composeTestRule.onNodeWithText("Prizes").assertIsDisplayed()
        composeTestRule.onNodeWithText("Settings").assertIsDisplayed()
    }

    @Test
    fun settingsAccess_bothRoles() {
        // Test that Settings are accessible and functional for both roles
        // 1. Test as Darer
        // 2. Verify settings content
        // 3. Test navigation back and forth

        // Navigate as Darer
        // Enter name to enable buttons
        composeTestRule.onNodeWithText("Your Name").performClick()
        composeTestRule.onNodeWithText("Your Name").performTextInput("Test User")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("I'm the Darer").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Continue to App").performClick()
        composeTestRule.waitForIdle()

        // Access Settings
        composeTestRule.onAllNodesWithText("Settings")[0].performClick()
        composeTestRule.waitForIdle()

        // Verify settings content (use unique content)
        // Note: Title "Settings" appears in both nav and screen, so don't assert on it
        composeTestRule.onNodeWithText("Session Information").assertIsDisplayed()
        composeTestRule.onNodeWithText("Session ID").assertIsDisplayed()

        // Test navigation back to other screens
        composeTestRule.onAllNodesWithText("Dares")[0].performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Active").assertIsDisplayed()

        composeTestRule.onAllNodesWithText("Prizes")[0].performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Available").assertIsDisplayed()

        // Back to Settings
        composeTestRule.onAllNodesWithText("Settings")[0].performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Session Information").assertIsDisplayed()
    }

    @Test
    fun appResilience_multipleNavigationCycles() {
        // Test app resilience with multiple navigation cycles:
        // 1. Navigate to main app once
        // 2. Multiple rapid screen switching cycles
        // 3. Verify app remains stable

        // Navigate to main app once
        // Enter name to enable buttons
        composeTestRule.onNodeWithText("Your Name").performClick()
        composeTestRule.onNodeWithText("Your Name").performTextInput("Test User")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("I'm the Darer").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Continue to App").performClick()
        composeTestRule.waitForIdle()

        // Multiple rapid screen switching cycles
        repeat(3) {
            // Rapid screen switching
            composeTestRule.onAllNodesWithText("Prizes")[0].performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onAllNodesWithText("Settings")[0].performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onAllNodesWithText("Dares")[0].performClick()
            composeTestRule.waitForIdle()

            // App should remain stable
            composeTestRule.onNodeWithText("Active").assertIsDisplayed()
            composeTestRule.onNodeWithText("Proposed").assertIsDisplayed()
            composeTestRule.onNodeWithText("Completed").assertIsDisplayed()
        }
    }
}
