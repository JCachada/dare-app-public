// ABOUTME: End-to-end tests for avatar display functionality in screen contexts
// ABOUTME: Tests avatar display and fallback behavior across different screens
package com.dareapp

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.dareapp.data.avatar.AvatarRepository
import com.dareapp.data.common.DeviceRole
import com.dareapp.data.dares.DaresRepositoryFactory
import com.dareapp.data.points.PointsRepository
import com.dareapp.data.prizes.PrizesRepository
import com.dareapp.ui.screens.DaresScreenWithRepository
import com.dareapp.ui.screens.MainAppScreen
import com.dareapp.ui.screens.PrizesScreenWithRepository
import com.dareapp.ui.theme.VelvetNoirTheme
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class AvatarUploadE2ETest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var avatarRepository: AvatarRepository
    private val testDeviceId = "test-device-avatar"
    private val testSessionId = "test-session-avatar"
    private val testFriendlyName = "Avatar Test Device"

    @Before
    fun setup() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        avatarRepository = AvatarRepository(context)

        // Clean up any existing avatar for test device
        avatarRepository.deleteAvatar(testDeviceId)
    }

    @Test
    fun avatarUpload_daresScreen_showsInitialsFallback() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val daresRepository = DaresRepositoryFactory.create(context)
        val pointsRepository = PointsRepository(context)

        composeTestRule.setContent {
            VelvetNoirTheme {
                DaresScreenWithRepository(
                    repository = daresRepository,
                    pointsRepository = pointsRepository,
                    sessionId = testSessionId,
                    deviceId = testDeviceId,
                    role = DeviceRole.DARER,
                    deviceFriendlyName = testFriendlyName,
                )
            }
        }

        // Should show initials fallback "AT" for "Avatar Test Device"
        composeTestRule.onNodeWithText("AT").assertIsDisplayed()

        // Should display points
        composeTestRule.onNodeWithText("0 pts").assertIsDisplayed()
    }

    @Test
    fun avatarUpload_prizesScreen_showsInitialsFallback() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val prizesRepository = PrizesRepository(context)
        val pointsRepository = PointsRepository(context)

        composeTestRule.setContent {
            VelvetNoirTheme {
                PrizesScreenWithRepository(
                    repository = prizesRepository,
                    pointsRepository = pointsRepository,
                    sessionId = testSessionId,
                    deviceId = testDeviceId,
                    role = DeviceRole.DARER,
                    deviceFriendlyName = testFriendlyName,
                )
            }
        }

        // Should show initials fallback "AT" for "Avatar Test Device"
        composeTestRule.onNodeWithText("AT").assertIsDisplayed()

        // Should display points
        composeTestRule.onNodeWithText("0 pts").assertIsDisplayed()
    }

    @Test
    fun avatarUpload_mainAppScreen_avatarVisibleInAllTabs() {
        composeTestRule.setContent {
            VelvetNoirTheme {
                MainAppScreen(
                    sessionId = testSessionId,
                    deviceId = testDeviceId,
                    role = DeviceRole.DARER,
                    friendlyName = testFriendlyName,
                )
            }
        }

        // Test avatar in Dares tab (default)
        composeTestRule.onNodeWithText("AT").assertIsDisplayed()

        // Navigate to Prizes tab
        composeTestRule.onNodeWithText("Prizes").performClick()
        composeTestRule.onNodeWithText("AT").assertIsDisplayed()

        // Navigate to Settings tab - use same pattern as other working tests
        composeTestRule.onAllNodesWithText("Settings")[0].performClick()
        // Settings tab doesn't have avatar, so we just verify navigation worked
        // Use onAllNodesWithText since there are multiple "Settings" texts (nav + title)
        composeTestRule.onAllNodesWithText("Settings")[0].assertIsDisplayed()

        // Navigate back to Dares tab
        composeTestRule.onNodeWithText("Dares").performClick()
        composeTestRule.onNodeWithText("AT").assertIsDisplayed()
    }

    @Test
    fun avatarUpload_avatarDisplaysCorrectlyInDaresScreen() {
        // Test that avatar displays correctly in DaresScreen context
        // Image picker functionality is tested separately in integration tests
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val daresRepository = DaresRepositoryFactory.create(context)
        val pointsRepository = PointsRepository(context)

        composeTestRule.setContent {
            VelvetNoirTheme {
                DaresScreenWithRepository(
                    repository = daresRepository,
                    pointsRepository = pointsRepository,
                    sessionId = testSessionId,
                    deviceId = testDeviceId,
                    role = DeviceRole.DARER,
                    deviceFriendlyName = testFriendlyName,
                )
            }
        }

        // Verify avatar displays correctly with initials fallback
        composeTestRule.onNodeWithText("AT").assertIsDisplayed()
        composeTestRule.onNodeWithText("Dares").assertIsDisplayed()
    }

    @Test
    fun avatarUpload_handlesDeviceWithoutFriendlyName() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val daresRepository = DaresRepositoryFactory.create(context)
        val pointsRepository = PointsRepository(context)

        composeTestRule.setContent {
            VelvetNoirTheme {
                DaresScreenWithRepository(
                    repository = daresRepository,
                    pointsRepository = pointsRepository,
                    sessionId = testSessionId,
                    deviceId = testDeviceId,
                    role = DeviceRole.DARER,
                    deviceFriendlyName = null, // No friendly name
                )
            }
        }

        // Should show default person icon
        composeTestRule.onNodeWithContentDescription("Default avatar").assertIsDisplayed()
    }

    @Test
    fun avatarUpload_handlesEmptyFriendlyName() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val daresRepository = DaresRepositoryFactory.create(context)
        val pointsRepository = PointsRepository(context)

        composeTestRule.setContent {
            VelvetNoirTheme {
                DaresScreenWithRepository(
                    repository = daresRepository,
                    pointsRepository = pointsRepository,
                    sessionId = testSessionId,
                    deviceId = testDeviceId,
                    role = DeviceRole.DARER,
                    deviceFriendlyName = "", // Empty friendly name
                )
            }
        }

        // Should show default person icon
        composeTestRule.onNodeWithContentDescription("Default avatar").assertIsDisplayed()
    }

    @Test
    fun avatarUpload_roleDoesNotAffectAvatarDisplay() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val daresRepository = DaresRepositoryFactory.create(context)
        val pointsRepository = PointsRepository(context)

        // Test DOER role
        composeTestRule.setContent {
            VelvetNoirTheme {
                DaresScreenWithRepository(
                    repository = daresRepository,
                    pointsRepository = pointsRepository,
                    sessionId = testSessionId,
                    deviceId = testDeviceId,
                    role = DeviceRole.DOER, // DOER role
                    deviceFriendlyName = testFriendlyName,
                )
            }
        }

        // Should show same avatar regardless of role
        composeTestRule.onNodeWithText("AT").assertIsDisplayed()
    }

    @Test
    fun avatarUpload_consistentAcrossMultipleScreens() {
        composeTestRule.setContent {
            VelvetNoirTheme {
                MainAppScreen(
                    sessionId = testSessionId,
                    deviceId = testDeviceId,
                    role = DeviceRole.DARER,
                    friendlyName = testFriendlyName,
                )
            }
        }

        // Verify avatar is consistent across tabs
        // Start in Dares tab
        composeTestRule.onNodeWithText("AT").assertIsDisplayed()

        // Switch to Prizes tab
        composeTestRule.onNodeWithText("Prizes").performClick()
        composeTestRule.onNodeWithText("AT").assertIsDisplayed()

        // Switch back to Dares tab
        composeTestRule.onNodeWithText("Dares").performClick()
        composeTestRule.onNodeWithText("AT").assertIsDisplayed()

        // The same device should show the same avatar in all screens
    }

    @Test
    fun avatarUpload_repository_fileSystemIntegration() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val repository = AvatarRepository(context)

        // Initially no avatar should exist
        val initialPath = repository.getAvatarPath(testDeviceId)
        assert(initialPath == null)

        // Delete should succeed even when no avatar exists
        val deleteResult = repository.deleteAvatar(testDeviceId)
        assert(deleteResult)

        // Verify avatars directory exists
        val avatarsDir = File(context.filesDir, "avatars")
        assert(avatarsDir.exists())
        assert(avatarsDir.isDirectory)
    }

    @Test
    fun avatarUpload_multipleDifferentDevices_firstDevice() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val daresRepository = DaresRepositoryFactory.create(context)
        val pointsRepository = PointsRepository(context)

        composeTestRule.setContent {
            VelvetNoirTheme {
                DaresScreenWithRepository(
                    repository = daresRepository,
                    pointsRepository = pointsRepository,
                    sessionId = testSessionId,
                    deviceId = "device-1",
                    role = DeviceRole.DARER,
                    deviceFriendlyName = "First Device",
                )
            }
        }

        composeTestRule.onNodeWithText("FD").assertIsDisplayed()
    }

    @Test
    fun avatarUpload_multipleDifferentDevices_secondDevice() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val daresRepository = DaresRepositoryFactory.create(context)
        val pointsRepository = PointsRepository(context)

        composeTestRule.setContent {
            VelvetNoirTheme {
                DaresScreenWithRepository(
                    repository = daresRepository,
                    pointsRepository = pointsRepository,
                    sessionId = testSessionId,
                    deviceId = "device-2",
                    role = DeviceRole.DOER,
                    deviceFriendlyName = "Second Device",
                )
            }
        }

        composeTestRule.onNodeWithText("SD").assertIsDisplayed()
    }

    @Test
    fun avatarUpload_handlesSpecialCharactersInDeviceId() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val daresRepository = DaresRepositoryFactory.create(context)
        val pointsRepository = PointsRepository(context)
        val specialDeviceId = "device-123!@#$%^&*()"

        composeTestRule.setContent {
            VelvetNoirTheme {
                DaresScreenWithRepository(
                    repository = daresRepository,
                    pointsRepository = pointsRepository,
                    sessionId = testSessionId,
                    deviceId = specialDeviceId,
                    role = DeviceRole.DARER,
                    deviceFriendlyName = "Special Device",
                )
            }
        }

        // Should handle special characters in device ID without crashing
        composeTestRule.onNodeWithText("SD").assertIsDisplayed()

        // Clean up
        val repository = AvatarRepository(context)
        repository.deleteAvatar(specialDeviceId)
    }
}
