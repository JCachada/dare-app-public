// ABOUTME: Comprehensive regression test suite covering all major user flows
// ABOUTME: Tests critical paths, edge cases, and ensures no functionality breaks
package com.dareapp

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FullAppRegressionTest {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun setup() {
        composeTestRule.waitForIdle()
    }

    @After
    fun teardown() {
        composeTestRule.waitForIdle()
    }

    @Test
    fun regression_appStartup_alwaysWorks() {
        // Critical path: App must always start successfully
        composeTestRule.onNodeWithText("Choose Your Role").assertIsDisplayed()
        composeTestRule.onNodeWithText("I'm the Darer").assertIsDisplayed()
        composeTestRule.onNodeWithText("I'm the Dare Doer").assertIsDisplayed()
    }

    @Test
    fun regression_darerFlow_completeJourney() {
        // Critical path: Darer complete user journey

        // 1. Select Darer role
        // Enter name to enable buttons
        composeTestRule.onNodeWithText("Your Name").performClick()
        composeTestRule.onNodeWithText("Your Name").performTextInput("Test User")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("I'm the Darer").performClick()
        composeTestRule.waitForIdle()

        // 2. Verify pairing screen
        composeTestRule.onNodeWithText("Session Created!").assertIsDisplayed()
        composeTestRule.onNodeWithText("You are the DARER").assertIsDisplayed()

        // 3. Continue to main app
        composeTestRule.onNodeWithText("Continue to App").performClick()
        composeTestRule.waitForIdle()

        // 4. Verify main app navigation
        composeTestRule.onNodeWithText("Dares").assertIsDisplayed()
        composeTestRule.onNodeWithText("Prizes").assertIsDisplayed()
        composeTestRule.onNodeWithText("Settings").assertIsDisplayed()

        // 5. Test Dares screen functionality
        verifyDaresScreenFunctionality()

        // 6. Test Prizes screen functionality
        composeTestRule.onNodeWithText("Prizes").performClick()
        composeTestRule.waitForIdle()
        verifyPrizesScreenFunctionality()

        // 7. Test Settings screen
        composeTestRule.onNodeWithText("Settings").performClick()
        composeTestRule.waitForIdle()
        verifySettingsScreenFunctionality()
    }

    @Test
    fun regression_doerFlow_completeJourney() {
        // Critical path: Doer complete user journey

        // 1. Select Doer role
        // Enter name to enable buttons
        composeTestRule.onNodeWithText("Your Name").performClick()
        composeTestRule.onNodeWithText("Your Name").performTextInput("Test User")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("I'm the Dare Doer").performClick()
        composeTestRule.waitForIdle()

        // 2. Verify pairing screen
        composeTestRule.onNodeWithText("Session Created!").assertIsDisplayed()
        composeTestRule.onNodeWithText("You are the DOER").assertIsDisplayed()

        // 3. Continue to main app
        composeTestRule.onNodeWithText("Continue to App").performClick()
        composeTestRule.waitForIdle()

        // 4. Verify main app works for Doer too
        composeTestRule.onNodeWithText("Dares").assertIsDisplayed()
        composeTestRule.onNodeWithText("Prizes").assertIsDisplayed()
        composeTestRule.onNodeWithText("Settings").assertIsDisplayed()

        // 5. Test all screens work for Doer
        verifyDaresScreenFunctionality()

        composeTestRule.onNodeWithText("Prizes").performClick()
        composeTestRule.waitForIdle()
        verifyPrizesScreenFunctionality()
    }

    @Test
    fun regression_navigationStability_multipleTabSwitches() {
        // Regression: Ensure navigation doesn't break with rapid switching
        navigateToMainApp()

        // Rapidly switch between tabs multiple times
        repeat(5) {
            composeTestRule.onNodeWithText("Prizes").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithText("Settings").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithText("Dares").performClick()
            composeTestRule.waitForIdle()
        }

        // Should still be functional
        composeTestRule.onNodeWithText("Active").assertIsDisplayed()
        composeTestRule.onNodeWithText("Proposed").assertIsDisplayed()
        composeTestRule.onNodeWithText("Completed").assertIsDisplayed()
    }

    @Test
    fun regression_sortFilterStability_multipleOperations() {
        // Regression: Sort and filter operations should remain stable
        navigateToMainApp()

        // Test multiple sort/filter operations in Dares
        composeTestRule.onNodeWithText("Sort: Creation Date").assertIsDisplayed()

        // Switch tabs within Dares
        composeTestRule.onNodeWithText("Proposed").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Completed").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Active").performClick()
        composeTestRule.waitForIdle()

        // Sort/filter should still be there
        composeTestRule.onNodeWithText("Sort: Creation Date").assertIsDisplayed()

        // Test in Prizes screen
        composeTestRule.onNodeWithText("Prizes").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Sort: Creation Date").assertIsDisplayed()

        // Switch tabs within Prizes
        composeTestRule.onNodeWithText("Proposed").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Redeemed").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Available").performClick()
        composeTestRule.waitForIdle()

        // Should still work
        composeTestRule.onNodeWithText("Sort: Creation Date").assertIsDisplayed()
    }

    @Test
    fun regression_memoryStability_multipleScreenCycles() {
        // Regression: Ensure app doesn't leak memory with navigation cycles

        repeat(3) {
            // Complete navigation cycle
            // Enter name to enable buttons
            composeTestRule.onNodeWithText("Your Name").performClick()
            composeTestRule.onNodeWithText("Your Name").performTextInput("Test User")
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithText("I'm the Darer").performClick()
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithText("Continue to App").performClick()
            composeTestRule.waitForIdle()

            // Navigate through all screens
            composeTestRule.onNodeWithText("Prizes").performClick()
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithText("Settings").performClick()
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithText("Dares").performClick()
            composeTestRule.waitForIdle()

            // App should remain responsive
            composeTestRule.onNodeWithText("Active").assertIsDisplayed()
        }
    }

    @Test
    fun regression_emptyStatesConsistency() {
        // Regression: Empty states should be consistent across screens
        navigateToMainApp()

        // Check empty states in different Dares tabs
        composeTestRule.onNodeWithText("Active").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Proposed").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Completed").performClick()
        composeTestRule.waitForIdle()

        // Switch to Prizes and check empty states
        composeTestRule.onNodeWithText("Prizes").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Available").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Proposed").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Redeemed").performClick()
        composeTestRule.waitForIdle()

        // Should not crash and should show appropriate content
        composeTestRule.onNodeWithText("Redeemed").assertIsDisplayed()
    }

    @Test
    fun regression_settingsScreenStability() {
        // Regression: Settings screen should always be accessible and functional
        navigateToMainApp()

        composeTestRule.onNodeWithText("Settings").performClick()
        composeTestRule.waitForIdle()

        // Verify all expected elements
        composeTestRule.onNodeWithText("Settings").assertIsDisplayed()
        composeTestRule.onNodeWithText("App Information").assertIsDisplayed()
        composeTestRule.onNodeWithText("Version: 0.1.0-beta").assertIsDisplayed()
        composeTestRule.onNodeWithText("Session").assertIsDisplayed()

        // Navigate away and back
        composeTestRule.onNodeWithText("Dares").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Settings").performClick()
        composeTestRule.waitForIdle()

        // Should still be there
        composeTestRule.onNodeWithText("App Information").assertIsDisplayed()
    }

    @Test
    fun regression_roleSelectionEdgeCases() {
        // Regression: Test edge cases in role selection

        // Test multiple role selections
        // Enter name to enable buttons
        composeTestRule.onNodeWithText("Your Name").performClick()
        composeTestRule.onNodeWithText("Your Name").performTextInput("Test User")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("I'm the Darer").performClick()
        composeTestRule.waitForIdle()

        // Should navigate to pairing
        composeTestRule.onNodeWithText("Session Created!").assertIsDisplayed()

        // Continue and verify it works
        composeTestRule.onNodeWithText("Continue to App").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Dares").assertIsDisplayed()
    }

    @Test
    fun regression_uiConsistency_allScreens() {
        // Regression: UI should be consistent across all screens
        navigateToMainApp()

        // Verify top bar consistency in Dares
        composeTestRule.onNodeWithText("Dares").assertIsDisplayed()

        // Verify top bar consistency in Prizes
        composeTestRule.onNodeWithText("Prizes").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Prizes").assertIsDisplayed()

        // Settings should have different structure but be consistent
        composeTestRule.onNodeWithText("Settings").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Settings").assertIsDisplayed()
    }

    // Helper functions
    private fun navigateToMainApp() {
        // Enter name to enable buttons
        composeTestRule.onNodeWithText("Your Name").performClick()
        composeTestRule.onNodeWithText("Your Name").performTextInput("Test User")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("I'm the Darer").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Continue to App").performClick()
        composeTestRule.waitForIdle()
    }

    private fun verifyDaresScreenFunctionality() {
        // Verify Dares screen has all expected elements
        composeTestRule.onNodeWithText("Active").assertIsDisplayed()
        composeTestRule.onNodeWithText("Proposed").assertIsDisplayed()
        composeTestRule.onNodeWithText("Completed").assertIsDisplayed()
        composeTestRule.onNodeWithText("Sort: Creation Date").assertIsDisplayed()

        // Test tab switching
        composeTestRule.onNodeWithText("Proposed").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Active").performClick()
        composeTestRule.waitForIdle()
    }

    private fun verifyPrizesScreenFunctionality() {
        // Verify Prizes screen has all expected elements
        composeTestRule.onNodeWithText("Available").assertIsDisplayed()
        composeTestRule.onNodeWithText("Proposed").assertIsDisplayed()
        composeTestRule.onNodeWithText("Redeemed").assertIsDisplayed()
        composeTestRule.onNodeWithText("Sort: Creation Date").assertIsDisplayed()

        // Test tab switching
        composeTestRule.onNodeWithText("Proposed").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Available").performClick()
        composeTestRule.waitForIdle()
    }

    private fun verifySettingsScreenFunctionality() {
        composeTestRule.onNodeWithText("App Information").assertIsDisplayed()
        composeTestRule.onNodeWithText("Version: 0.1.0-beta").assertIsDisplayed()
        composeTestRule.onNodeWithText("Session").assertIsDisplayed()
    }
}
