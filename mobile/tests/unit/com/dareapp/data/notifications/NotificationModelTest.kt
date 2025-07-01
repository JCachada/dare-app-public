// ABOUTME: Unit tests for notification data models
// ABOUTME: Tests data class behavior and enum functionality
package com.dareapp.data.notifications

import com.dareapp.data.notifications.InAppNotification
import com.dareapp.data.notifications.NotificationType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationModelTest {
    @Test
    fun inAppNotification_creation() {
        val notification =
            InAppNotification(
                id = "test-1",
                title = "Test Title",
                message = "Test message",
                type = NotificationType.SESSION_UPDATE,
            )

        assertEquals("test-1", notification.id)
        assertEquals("Test Title", notification.title)
        assertEquals("Test message", notification.message)
        assertEquals(NotificationType.SESSION_UPDATE, notification.type)
        assertTrue(notification.timestamp > 0)
    }

    @Test
    fun inAppNotification_timestampGeneration() {
        val time1 = System.currentTimeMillis()
        val notification1 =
            InAppNotification(
                id = "test-1",
                title = "Test",
                message = "Test",
                type = NotificationType.POINTS_AWARDED,
            )
        val time2 = System.currentTimeMillis()

        assertTrue(notification1.timestamp >= time1)
        assertTrue(notification1.timestamp <= time2)
    }

    @Test
    fun inAppNotification_equality() {
        val notification1 =
            InAppNotification(
                id = "test-1",
                title = "Test",
                message = "Test",
                type = NotificationType.SESSION_UPDATE,
                timestamp = 12345L,
            )

        val notification2 =
            InAppNotification(
                id = "test-1",
                title = "Test",
                message = "Test",
                type = NotificationType.SESSION_UPDATE,
                timestamp = 12345L,
            )

        val notification3 =
            InAppNotification(
                id = "test-2",
                title = "Test",
                message = "Test",
                type = NotificationType.SESSION_UPDATE,
                timestamp = 12345L,
            )

        assertEquals(notification1, notification2)
        assertNotEquals(notification1, notification3)
    }

    @Test
    fun notificationType_allValues() {
        val types = NotificationType.values()

        assertTrue(types.contains(NotificationType.DARE_COMPLETED))
        assertTrue(types.contains(NotificationType.POINTS_AWARDED))
        assertTrue(types.contains(NotificationType.PRIZE_REDEEMED))
        assertTrue(types.contains(NotificationType.SESSION_UPDATE))
        assertTrue(types.contains(NotificationType.ERROR))
    }

    @Test
    fun notificationType_stringRepresentation() {
        assertEquals("DARE_COMPLETED", NotificationType.DARE_COMPLETED.name)
        assertEquals("POINTS_AWARDED", NotificationType.POINTS_AWARDED.name)
        assertEquals("PRIZE_REDEEMED", NotificationType.PRIZE_REDEEMED.name)
        assertEquals("SESSION_UPDATE", NotificationType.SESSION_UPDATE.name)
        assertEquals("ERROR", NotificationType.ERROR.name)
    }
}
