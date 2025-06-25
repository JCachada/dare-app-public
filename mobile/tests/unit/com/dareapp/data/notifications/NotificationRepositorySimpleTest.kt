// ABOUTME: Simple unit tests for NotificationRepository functionality
// ABOUTME: Tests notification management without external dependencies
package com.dareapp.data.notifications

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class NotificationRepositorySimpleTest {
    private lateinit var repository: NotificationRepository

    @Before
    fun setup() {
        repository = NotificationRepository()
    }

    @Test
    fun initialState_isEmpty() =
        runTest {
            val notifications = repository.notifications.first()
            assertTrue(notifications.isEmpty())
        }

    @Test
    fun addNotification_updatesState() =
        runTest {
            val notification =
                InAppNotification(
                    id = "test-1",
                    title = "Test Title",
                    message = "Test message",
                    type = NotificationType.SESSION_UPDATE,
                )

            repository.addNotification(notification)

            val notifications = repository.notifications.first()
            assertEquals(1, notifications.size)
            assertEquals("test-1", notifications[0].id)
            assertEquals("Test Title", notifications[0].title)
            assertEquals("Test message", notifications[0].message)
            assertEquals(NotificationType.SESSION_UPDATE, notifications[0].type)
        }

    @Test
    fun addMultipleNotifications_maintainsOrder() =
        runTest {
            val notification1 =
                InAppNotification(
                    id = "test-1",
                    title = "First",
                    message = "First message",
                    type = NotificationType.SESSION_UPDATE,
                )

            val notification2 =
                InAppNotification(
                    id = "test-2",
                    title = "Second",
                    message = "Second message",
                    type = NotificationType.POINTS_AWARDED,
                )

            repository.addNotification(notification1)
            repository.addNotification(notification2)

            val notifications = repository.notifications.first()
            assertEquals(2, notifications.size)
            // Notifications are added to top, so most recent is first
            assertEquals("test-2", notifications[0].id)
            assertEquals("test-1", notifications[1].id)
        }

    @Test
    fun dismissNotification_removesFromState() =
        runTest {
            val notification =
                InAppNotification(
                    id = "test-1",
                    title = "Test Title",
                    message = "Test message",
                    type = NotificationType.SESSION_UPDATE,
                )

            repository.addNotification(notification)
            var notifications = repository.notifications.first()
            assertEquals(1, notifications.size)

            repository.dismissNotification("test-1")
            notifications = repository.notifications.first()
            assertTrue(notifications.isEmpty())
        }

    @Test
    fun dismissNotification_nonExistent_doesNotCrash() =
        runTest {
            // Should not crash when dismissing non-existent notification
            repository.dismissNotification("non-existent")

            val notifications = repository.notifications.first()
            assertTrue(notifications.isEmpty())
        }

    @Test
    fun notificationTypes_allSupported() =
        runTest {
            // Test all notification types work
            val sessionNotification =
                InAppNotification(
                    id = "session",
                    title = "Session Update",
                    message = "Session message",
                    type = NotificationType.SESSION_UPDATE,
                )

            val pointsNotification =
                InAppNotification(
                    id = "points",
                    title = "Points Awarded",
                    message = "Points message",
                    type = NotificationType.POINTS_AWARDED,
                )

            repository.addNotification(sessionNotification)
            repository.addNotification(pointsNotification)

            val notifications = repository.notifications.first()
            assertEquals(2, notifications.size)

            val sessionType = notifications.find { it.id == "session" }?.type
            val pointsType = notifications.find { it.id == "points" }?.type

            assertEquals(NotificationType.SESSION_UPDATE, sessionType)
            assertEquals(NotificationType.POINTS_AWARDED, pointsType)
        }
}
