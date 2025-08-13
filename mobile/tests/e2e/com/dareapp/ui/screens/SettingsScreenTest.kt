// ABOUTME: E2E tests for SettingsScreen UI component and navigation behavior
// ABOUTME: Tests settings screen layout, back button behavior, and component interactions
package com.dareapp.ui.screens

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.dareapp.data.notifications.NotificationPreference
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class SettingsScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    companion object {
        private val TEST_SESSION_ID = UUID.randomUUID().toString()
        private val TEST_DEVICE_ID = UUID.randomUUID().toString()
    }

    @Test
    fun settingsScreen_shouldNotHaveBackButton_whenUsedInBottomNavigation() {
        composeTestRule.setContent {
            SettingsScreen(
                sessionId = TEST_SESSION_ID,
                deviceId = TEST_DEVICE_ID,
                deviceRole = "DARER",
                friendlyName = "Test Device",
                notificationPreferences = emptyList(),
                onCopySessionId = {},
                onToggleNotification = { _, _ -> },
                onResetPairing = {},
            )
        }

        // The Settings screen should NOT have a back button when used in bottom navigation
        // Check that there are exactly 0 nodes with "Back" content description
        composeTestRule.onAllNodesWithContentDescription("Back").assertCountEquals(0)
    }

    @Test
    fun settingsScreen_displaysCorrectTitle() {
        composeTestRule.setContent {
            SettingsScreen(
                sessionId = TEST_SESSION_ID,
                deviceId = TEST_DEVICE_ID,
                deviceRole = "DARER",
                friendlyName = "Test Device",
                notificationPreferences = emptyList(),
            )
        }

        composeTestRule.onNodeWithText("Settings").assertIsDisplayed()
    }

    @Test
    fun settingsScreen_displaysSessionInformation() {
        composeTestRule.setContent {
            SettingsScreen(
                sessionId = TEST_SESSION_ID,
                deviceId = TEST_DEVICE_ID,
                deviceRole = "DARER",
                friendlyName = "Test Device",
                notificationPreferences = emptyList(),
            )
        }

        composeTestRule.onNodeWithText("Session Information").assertIsDisplayed()
        composeTestRule.onNodeWithText("Session ID").assertIsDisplayed()
        composeTestRule.onNodeWithText("Device ID").assertIsDisplayed()
        composeTestRule.onNodeWithText("Role").assertIsDisplayed()
        composeTestRule.onNodeWithText("Darer").assertIsDisplayed()
        composeTestRule.onNodeWithText("Device Name").assertIsDisplayed()
        composeTestRule.onNodeWithText("Test Device").assertIsDisplayed()
    }

    @Test
    fun settingsScreen_displaysNotificationPreferences() {
        val testPreferences =
            listOf(
                NotificationPreference("1", TEST_DEVICE_ID, "dare.proposed", true),
                NotificationPreference("2", TEST_DEVICE_ID, "dare.approved", false),
            )

        composeTestRule.setContent {
            SettingsScreen(
                sessionId = TEST_SESSION_ID,
                deviceId = TEST_DEVICE_ID,
                deviceRole = "DARER",
                friendlyName = "Test Device",
                notificationPreferences = testPreferences,
            )
        }

        composeTestRule.onNodeWithText("In App Notifications").assertIsDisplayed()
        composeTestRule.onNodeWithText("New Dare Proposals").assertIsDisplayed()
        composeTestRule.onNodeWithText("Dare Approvals").assertIsDisplayed()
    }

    @Test
    fun settingsScreen_displaysAppActions() {
        composeTestRule.setContent {
            SettingsScreen(
                sessionId = TEST_SESSION_ID,
                deviceId = TEST_DEVICE_ID,
                deviceRole = "DARER",
                friendlyName = "Test Device",
                notificationPreferences = emptyList(),
                onCopySessionId = {},
                onToggleNotification = { _, _ -> },
                onResetPairing = {},
            )
        }

        // Wait for UI to be composed and rendered
        composeTestRule.waitForIdle()

        // Use waitUntil to ensure App Actions text is visible before asserting
        composeTestRule.waitUntil(timeoutMillis = 5000) {
            composeTestRule.onAllNodesWithText("App Actions").fetchSemanticsNodes().isNotEmpty()
        }

        composeTestRule.onNodeWithText("App Actions").assertIsDisplayed()
        composeTestRule.onNodeWithText("Reset Pairing").assertIsDisplayed()
    }
}
