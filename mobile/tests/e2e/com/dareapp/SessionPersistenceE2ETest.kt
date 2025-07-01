// ABOUTME: End-to-end tests for session persistence functionality
// ABOUTME: Tests that sessions are properly saved and restored across app restarts

package com.dareapp

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SessionPersistenceE2ETest {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun setup() {
        // Enable test mode to avoid real API calls
        AppConfig.isTestMode = true

        // Clear session data before each test to ensure fresh start
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val sharedPrefs = context.getSharedPreferences("session_preferences", Context.MODE_PRIVATE)
        sharedPrefs.edit().clear().commit()

        composeTestRule.waitForIdle()
    }

    @After
    fun teardown() {
        // Clean up and disable test mode after tests
        AppConfig.isTestMode = false

        // Clear session data after tests
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val sharedPrefs = context.getSharedPreferences("session_preferences", Context.MODE_PRIVATE)
        sharedPrefs.edit().clear().commit() // Use commit() for immediate write

        composeTestRule.waitForIdle()
    }

    @Test
    fun sessionPersistence_remembersLoginState() {
        // 1. Start with role selection (should appear on fresh start after @Before setup)
        composeTestRule.onNodeWithText("Choose Your Role").assertIsDisplayed()

        // 2. Create a session as Darer
        composeTestRule.onNodeWithText("Your Name").performClick()
        composeTestRule.onNodeWithText("Your Name").performTextInput("Test Darer")
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("I'm the Darer").performClick()
        composeTestRule.waitForIdle()

        // 3. Should navigate to pairing screen
        composeTestRule.onNodeWithText("Session Created!").assertIsDisplayed()
        composeTestRule.onNodeWithText("You are the DARER").assertIsDisplayed()

        // 4. Navigate to main app (simulate successful pairing)
        composeTestRule.onNodeWithText("Continue to App").performClick()
        composeTestRule.waitForIdle()

        // 5. Should be in main app now
        composeTestRule.onNodeWithText("Active").assertIsDisplayed()
        composeTestRule.onNodeWithText("Proposed").assertIsDisplayed()
        composeTestRule.onNodeWithText("Completed").assertIsDisplayed()

        // 6. Restart the activity to simulate app restart
        composeTestRule.activityRule.scenario.recreate()
        composeTestRule.waitForIdle()

        // 7. Should skip role selection and go directly to main app
        // (Should NOT see "Choose Your Role" again due to session persistence)
        composeTestRule.onNodeWithText("Active").assertIsDisplayed()
        composeTestRule.onNodeWithText("Proposed").assertIsDisplayed()
        composeTestRule.onNodeWithText("Completed").assertIsDisplayed()
    }

    @Test
    fun sessionPersistence_resetPairingWorks() {
        // Create a session (starts fresh due to @Before setup)
        composeTestRule.onNodeWithText("Choose Your Role").assertIsDisplayed()
        composeTestRule.onNodeWithText("Your Name").performClick()
        composeTestRule.onNodeWithText("Your Name").performTextInput("Test User")
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("I'm the Darer").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Continue to App").performClick()
        composeTestRule.waitForIdle()

        // Should be in main app now - navigate to Settings using bottom nav
        composeTestRule.onAllNodesWithText("Settings")[0].performClick()
        composeTestRule.waitForIdle()

        // Should see settings screen
        composeTestRule.onNodeWithText("Session Information").assertIsDisplayed()
        composeTestRule.onNodeWithText("Session ID").assertIsDisplayed()

        // Check if In App Notifications section is visible (this should be between Session Info and App Actions)
        composeTestRule.onNodeWithText("In App Notifications").assertIsDisplayed()

        // Scroll to the bottom to see the Reset Pairing button
        composeTestRule.onNode(hasScrollAction()).performScrollToNode(hasText("Reset Pairing"))
        composeTestRule.waitForIdle()

        // Verify Reset Pairing button exists after scrolling
        composeTestRule.onNodeWithText("Reset Pairing").assertIsDisplayed()

        // Tap Reset Pairing
        composeTestRule.onNodeWithText("Reset Pairing").performClick()
        composeTestRule.waitForIdle()

        // Wait longer for navigation to complete
        Thread.sleep(3000)
        composeTestRule.waitForIdle()

        // Should return to role selection screen
        composeTestRule.onNodeWithText("Choose Your Role").assertIsDisplayed()
    }
}
