// ABOUTME: Integration tests for MainAppScreen navigation functionality
// ABOUTME: Tests bottom navigation, screen switching, and proper UI structure
package com.dareapp.ui.screens

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.dareapp.data.common.DeviceRole
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class MainAppScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    companion object {
        private val TEST_SESSION_ID = UUID.randomUUID().toString()
        private val TEST_DEVICE_ID = UUID.randomUUID().toString()
    }

    @Test
    fun mainAppScreen_displaysBottomNavigation() {
        composeTestRule.setContent {
            MainAppScreen(
                sessionId = TEST_SESSION_ID,
                deviceId = TEST_DEVICE_ID,
                role = DeviceRole.DARER,
            )
        }

        // Check that all navigation items are present (they appear twice - nav and content)
        composeTestRule.onAllNodesWithText("Dares")[0].assertIsDisplayed()
        composeTestRule.onAllNodesWithText("Prizes")[0].assertIsDisplayed()
        composeTestRule.onAllNodesWithText("Settings")[0].assertIsDisplayed()
    }

    @Test
    fun mainAppScreen_navigationWorks() {
        composeTestRule.setContent {
            MainAppScreen(
                sessionId = TEST_SESSION_ID,
                deviceId = TEST_DEVICE_ID,
                role = DeviceRole.DARER,
            )
        }

        // Should start with Dares screen content (check for unique Dares screen element)
        composeTestRule.onNodeWithText("Active").assertIsDisplayed()

        // Click on Prizes tab
        composeTestRule.onAllNodesWithText("Prizes")[0].performClick()
        composeTestRule.waitForIdle()

        // Should show Prizes screen content
        composeTestRule.onNodeWithText("Available").assertIsDisplayed()

        // Click on Settings tab
        composeTestRule.onAllNodesWithText("Settings")[0].performClick()
        composeTestRule.waitForIdle()

        // Should show Settings screen content
        composeTestRule.onNodeWithText("Session Information").assertIsDisplayed()
    }

    @Test
    fun mainAppScreen_defaultsToFirstTab() {
        composeTestRule.setContent {
            MainAppScreen(
                sessionId = TEST_SESSION_ID,
                deviceId = TEST_DEVICE_ID,
                role = DeviceRole.DARER,
            )
        }

        // Dares screen should be shown by default (check for unique Dares screen element)
        composeTestRule.onNodeWithText("Active").assertIsDisplayed()
        composeTestRule.onNodeWithText("Proposed").assertIsDisplayed()
        composeTestRule.onNodeWithText("Completed").assertIsDisplayed()
    }
}
