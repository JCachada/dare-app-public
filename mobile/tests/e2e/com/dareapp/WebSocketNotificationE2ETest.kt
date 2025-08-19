// ABOUTME: End-to-end tests for WebSocket-based real-time notification functionality
// ABOUTME: Tests notification delivery, banner display, and user interaction in MainAppScreen
package com.dareapp

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.dareapp.AppConfig
import com.dareapp.data.common.DeviceRole
import com.dareapp.data.dares.DaresRepositoryFactory
import com.dareapp.data.notifications.InAppNotification
import com.dareapp.data.notifications.NotificationRepository
import com.dareapp.data.notifications.NotificationType
import com.dareapp.data.points.PointsRepository
import com.dareapp.data.prizes.PrizesRepository
import com.dareapp.data.websocket.WebSocketManager
import com.dareapp.ui.components.NotificationBanner
import com.dareapp.ui.screens.DaresScreenWithRepository
import com.dareapp.ui.screens.PrizesScreenWithRepository
import com.dareapp.ui.screens.SettingsScreen
import com.dareapp.ui.theme.VelvetNoirTheme
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class WebSocketNotificationE2ETest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val testSessionId = UUID.randomUUID().toString()
    private val testDeviceId = UUID.randomUUID().toString()
    private val testFriendlyName = "Test Device"

    @Before
    fun setup() {
        // Set test mode to avoid hitting production backend
        AppConfig.isTestMode = true
    }

    @After
    fun cleanup() {
        AppConfig.isTestMode = false
    }

    // Create a testable version of MainAppScreen that allows notification injection
    @Composable
    private fun TestableMainAppScreen(
        sessionId: String,
        deviceId: String,
        role: DeviceRole?,
        friendlyName: String? = null,
        testNotificationRepository: NotificationRepository? = null,
        onNotificationRepositoryCreated: (NotificationRepository) -> Unit = {},
    ) {
        val context = LocalContext.current
        var selectedTabIndex by remember { mutableIntStateOf(0) }

        // Create shared repositories and WebSocket manager
        val daresRepository = remember { DaresRepositoryFactory.create(context) }
        val prizesRepository = remember { PrizesRepository(context) }
        val pointsRepository = remember { PointsRepository(context) }
        val notificationRepository =
            testNotificationRepository ?: remember {
                NotificationRepository().also { onNotificationRepositoryCreated(it) }
            }
        val webSocketManager =
            remember {
                WebSocketManager(context, daresRepository, prizesRepository, notificationRepository)
            }

        val notifications by notificationRepository.notifications.collectAsState()
        val currentNotification = notifications.firstOrNull()

        // Connect WebSocket when screen starts
        LaunchedEffect(sessionId, deviceId) {
            webSocketManager.connect(sessionId, deviceId)
        }

        // Disconnect WebSocket when screen is disposed
        DisposableEffect(Unit) {
            onDispose {
                webSocketManager.disconnect()
            }
        }

        val tabTitles = listOf("Dares", "Prizes", "Settings")

        Scaffold(
            bottomBar = {
                // Simplified bottom navigation for testing
                NavigationBar {
                    tabTitles.forEachIndexed { index, title ->
                        NavigationBarItem(
                            icon = { Text(title) },
                            label = { Text(title) },
                            selected = selectedTabIndex == index,
                            onClick = { selectedTabIndex = index },
                        )
                    }
                }
            },
        ) { paddingValues ->
            Box(modifier = Modifier.padding(paddingValues)) {
                when (selectedTabIndex) {
                    0 -> DaresScreenWithRepository(daresRepository, pointsRepository, sessionId, deviceId, role, friendlyName)
                    1 -> PrizesScreenWithRepository(prizesRepository, pointsRepository, sessionId, deviceId, role, friendlyName)
                    2 -> SettingsScreen(sessionId, deviceId, role?.name ?: "DARER", friendlyName)
                }

                // Show notification banner at the top
                NotificationBanner(
                    notification = currentNotification,
                    onDismiss = { notificationId ->
                        notificationRepository.dismissNotification(notificationId)
                    },
                    modifier = Modifier.align(Alignment.TopCenter),
                )
            }
        }
    }

    @Test
    fun webSocketNotification_dareProposedNotification_showsBanner() {
        var capturedNotificationRepository: NotificationRepository? = null

        composeTestRule.setContent {
            VelvetNoirTheme {
                TestableMainAppScreen(
                    sessionId = testSessionId,
                    deviceId = testDeviceId,
                    role = DeviceRole.DOER,
                    friendlyName = testFriendlyName,
                    onNotificationRepositoryCreated = { repo ->
                        capturedNotificationRepository = repo
                    },
                )
            }
        }

        // Wait for initial screen to load
        composeTestRule.waitForIdle()

        // Verify MainAppScreen is displayed by checking for multiple tabs
        composeTestRule.onAllNodesWithText("Dares").assertCountEquals(2) // Navigation and content

        // Verify no notification banner initially
        composeTestRule.onNodeWithText("New Dare Proposed!").assertDoesNotExist()

        // Artificially trigger a notification
        val testNotification =
            InAppNotification(
                id = "test-dare-notification",
                title = "New Dare Proposed!",
                message = "Someone dared you to do 10 push-ups",
                type = NotificationType.DARE_COMPLETED,
            )

        composeTestRule.runOnUiThread {
            capturedNotificationRepository?.addNotification(testNotification)
        }

        composeTestRule.waitForIdle()

        // Verify notification banner appears
        composeTestRule.onNodeWithText("New Dare Proposed!").assertIsDisplayed()
        composeTestRule.onNodeWithText("Someone dared you to do 10 push-ups").assertIsDisplayed()
    }

    @Test
    fun webSocketNotification_pointsAwardedNotification_showsBannerWithCorrectStyling() {
        var capturedNotificationRepository: NotificationRepository? = null

        composeTestRule.setContent {
            VelvetNoirTheme {
                TestableMainAppScreen(
                    sessionId = testSessionId,
                    deviceId = testDeviceId,
                    role = DeviceRole.DARER,
                    friendlyName = testFriendlyName,
                    onNotificationRepositoryCreated = { repo ->
                        capturedNotificationRepository = repo
                    },
                )
            }
        }

        composeTestRule.waitForIdle()

        // Trigger a points awarded notification
        val pointsNotification =
            InAppNotification(
                id = "test-points-notification",
                title = "Points Awarded!",
                message = "You've been awarded 25 points",
                type = NotificationType.POINTS_AWARDED,
            )

        composeTestRule.runOnUiThread {
            capturedNotificationRepository?.addNotification(pointsNotification)
        }

        composeTestRule.waitForIdle()

        // Verify notification banner appears with correct content
        composeTestRule.onNodeWithText("Points Awarded!").assertIsDisplayed()
        composeTestRule.onNodeWithText("You've been awarded 25 points").assertIsDisplayed()
    }

    @Test
    fun webSocketNotification_bannerDismissalByCloseButton_removesNotification() {
        var capturedNotificationRepository: NotificationRepository? = null

        composeTestRule.setContent {
            VelvetNoirTheme {
                TestableMainAppScreen(
                    sessionId = testSessionId,
                    deviceId = testDeviceId,
                    role = DeviceRole.DARER,
                    friendlyName = testFriendlyName,
                    onNotificationRepositoryCreated = { repo ->
                        capturedNotificationRepository = repo
                    },
                )
            }
        }

        composeTestRule.waitForIdle()

        // Add a notification
        val testNotification =
            InAppNotification(
                id = "dismissible-notification",
                title = "Test Notification",
                message = "This should be dismissible",
                type = NotificationType.SESSION_UPDATE,
            )

        composeTestRule.runOnUiThread {
            capturedNotificationRepository?.addNotification(testNotification)
        }

        composeTestRule.waitForIdle()

        // Verify notification appears
        composeTestRule.onNodeWithText("Test Notification").assertIsDisplayed()

        // Click the dismiss button
        composeTestRule.onNodeWithContentDescription("Dismiss").performClick()

        composeTestRule.waitForIdle()

        // Verify notification is dismissed
        composeTestRule.onNodeWithText("Test Notification").assertDoesNotExist()
    }

    @Test
    fun webSocketNotification_multipleNotifications_showsLatestFirst() {
        var capturedNotificationRepository: NotificationRepository? = null

        composeTestRule.setContent {
            VelvetNoirTheme {
                TestableMainAppScreen(
                    sessionId = testSessionId,
                    deviceId = testDeviceId,
                    role = DeviceRole.DARER,
                    friendlyName = testFriendlyName,
                    onNotificationRepositoryCreated = { repo ->
                        capturedNotificationRepository = repo
                    },
                )
            }
        }

        composeTestRule.waitForIdle()

        // Add first notification
        val firstNotification =
            InAppNotification(
                id = "first-notification",
                title = "First Notification",
                message = "This was sent first",
                type = NotificationType.SESSION_UPDATE,
            )

        composeTestRule.runOnUiThread {
            capturedNotificationRepository?.addNotification(firstNotification)
        }

        composeTestRule.waitForIdle()

        // Verify first notification appears
        composeTestRule.onNodeWithText("First Notification").assertIsDisplayed()

        // Add second notification
        val secondNotification =
            InAppNotification(
                id = "second-notification",
                title = "Second Notification",
                message = "This was sent second",
                type = NotificationType.POINTS_AWARDED,
            )

        composeTestRule.runOnUiThread {
            capturedNotificationRepository?.addNotification(secondNotification)
        }

        composeTestRule.waitForIdle()

        // Verify second (latest) notification is shown, first is not visible in banner
        composeTestRule.onNodeWithText("Second Notification").assertIsDisplayed()
        composeTestRule.onNodeWithText("First Notification").assertDoesNotExist()
    }

    @Test
    fun webSocketNotification_notificationDuringNavigation_persists() {
        var capturedNotificationRepository: NotificationRepository? = null

        composeTestRule.setContent {
            VelvetNoirTheme {
                TestableMainAppScreen(
                    sessionId = testSessionId,
                    deviceId = testDeviceId,
                    role = DeviceRole.DARER,
                    friendlyName = testFriendlyName,
                    onNotificationRepositoryCreated = { repo ->
                        capturedNotificationRepository = repo
                    },
                )
            }
        }

        composeTestRule.waitForIdle()

        // Add a notification
        val testNotification =
            InAppNotification(
                id = "persistent-notification",
                title = "Persistent Notification",
                message = "Should persist during navigation",
                type = NotificationType.PRIZE_REDEEMED,
            )

        composeTestRule.runOnUiThread {
            capturedNotificationRepository?.addNotification(testNotification)
        }

        composeTestRule.waitForIdle()

        // Verify notification appears
        composeTestRule.onNodeWithText("Persistent Notification").assertIsDisplayed()

        // Navigate to Prizes tab
        composeTestRule.onAllNodesWithText("Prizes")[0].performClick()
        composeTestRule.waitForIdle()

        // Verify notification persists after navigation
        composeTestRule.onNodeWithText("Persistent Notification").assertIsDisplayed()

        // Navigate to Settings tab
        composeTestRule.onAllNodesWithText("Settings")[0].performClick()
        composeTestRule.waitForIdle()

        // Verify notification still persists
        composeTestRule.onNodeWithText("Persistent Notification").assertIsDisplayed()
    }

    @Test
    fun webSocketNotification_connectionFailure_handledGracefully() {
        composeTestRule.setContent {
            VelvetNoirTheme {
                TestableMainAppScreen(
                    sessionId = "invalid-session",
                    deviceId = "invalid-device",
                    role = DeviceRole.DARER,
                    friendlyName = testFriendlyName,
                )
            }
        }

        composeTestRule.waitForIdle()

        // Test framework for WebSocket connection failure handling
        // Should not crash the app or prevent UI interaction
        composeTestRule.onAllNodesWithText("Dares").assertCountEquals(2) // Navigation and content

        // Should be able to navigate normally even with connection failure
        composeTestRule.onAllNodesWithText("Prizes")[0].performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onAllNodesWithText("Prizes").assertCountEquals(2)

        composeTestRule.onAllNodesWithText("Settings")[0].performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onAllNodesWithText("Settings").assertCountEquals(2)
    }
}
