// ABOUTME: Repository for managing in-app notifications state
// ABOUTME: Handles notification display, dismissal, and state management
package com.dareapp.data.notifications

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class InAppNotification(
    val id: String,
    val title: String,
    val message: String,
    val type: NotificationType,
    val timestamp: Long = System.currentTimeMillis(),
)

enum class NotificationType {
    DARE_COMPLETED,
    POINTS_AWARDED,
    PRIZE_REDEEMED,
    SESSION_UPDATE,
    ERROR,
}

class NotificationRepository {
    private val _notifications = MutableStateFlow<List<InAppNotification>>(emptyList())
    val notifications: StateFlow<List<InAppNotification>> = _notifications.asStateFlow()

    private val _hasUnreadNotifications = MutableStateFlow(false)
    val hasUnreadNotifications: StateFlow<Boolean> = _hasUnreadNotifications.asStateFlow()
    
    // Callback for when a notification is displayed as a banner (to mark as read in persistent list)
    var onNotificationDisplayed: ((InAppNotification) -> Unit)? = null

    fun addNotification(notification: InAppNotification) {
        val current = _notifications.value.toMutableList()
        current.add(0, notification) // Add to top

        // Keep only last 20 notifications
        if (current.size > 20) {
            current.removeAt(current.size - 1)
        }

        _notifications.value = current
        _hasUnreadNotifications.value = true
        
        // Notify that this notification is being displayed as a banner
        onNotificationDisplayed?.invoke(notification)
    }

    fun markAllAsRead() {
        _hasUnreadNotifications.value = false
    }

    fun dismissNotification(notificationId: String) {
        val current = _notifications.value.toMutableList()
        current.removeAll { it.id == notificationId }
        _notifications.value = current

        if (current.isEmpty()) {
            _hasUnreadNotifications.value = false
        }
    }

    fun clearAll() {
        _notifications.value = emptyList()
        _hasUnreadNotifications.value = false
    }
}
