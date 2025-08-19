// ABOUTME: Repository for managing notification history using existing NotificationsApi
// ABOUTME: Handles persistent notifications separate from real-time banner notifications
package com.dareapp.data.notifications

import android.content.Context
import com.dareapp.AppConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class NotificationHistoryRepository(
    private val context: Context,
) {
    private val api: NotificationsApi by lazy {
        Retrofit
            .Builder()
            .baseUrl(AppConfig.getBackendBaseUrl(context))
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(NotificationsApi::class.java)
    }

    private val _notifications = MutableStateFlow<List<Notification>>(emptyList())
    val notifications: StateFlow<List<Notification>> = _notifications.asStateFlow()

    private val _unreadCount = MutableStateFlow(0)
    val unreadCount: StateFlow<Int> = _unreadCount.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    /**
     * Fetches notifications from the API for the given session and device
     */
    suspend fun fetchNotifications(
        sessionId: String,
        deviceId: String,
    ): Result<List<Notification>> {
        if (AppConfig.isTestMode) {
            // In test mode, return mock data to avoid hitting production API
            return Result.success(emptyList())
        }

        return try {
            _isLoading.value = true
            val fetchedNotifications = api.getNotifications(sessionId, deviceId)

            // Sort by creation date, newest first
            val sortedNotifications = fetchedNotifications.sortedByDescending { notification -> notification.createdAt }

            _notifications.value = sortedNotifications
            updateUnreadCount(deviceId)

            Result.success(sortedNotifications)
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            _isLoading.value = false
        }
    }

    /**
     * Marks a specific notification as read
     */
    suspend fun markAsRead(
        notificationId: String,
        deviceId: String,
    ): Result<Notification> {
        if (AppConfig.isTestMode) {
            // In test mode, just update local state
            val updated =
                _notifications.value.map { notification ->
                    if (notification.id == notificationId) {
                        notification.copy(readByDeviceId = deviceId)
                    } else {
                        notification
                    }
                }
            _notifications.value = updated
            updateUnreadCount(deviceId)
            return Result.success(updated.first { it.id == notificationId })
        }

        return try {
            val updatedNotification = api.markAsRead(notificationId, MarkReadRequest(deviceId))

            // Update local state
            val updated =
                _notifications.value.map { notification ->
                    if (notification.id == notificationId) updatedNotification else notification
                }
            _notifications.value = updated
            updateUnreadCount(deviceId)

            Result.success(updatedNotification)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Marks all notifications as read for the given session and device
     */
    suspend fun markAllAsRead(
        sessionId: String,
        deviceId: String,
    ): Result<Unit> {
        if (AppConfig.isTestMode) {
            // In test mode, just update local state
            val updated = _notifications.value.map { it.copy(readByDeviceId = deviceId) }
            _notifications.value = updated
            updateUnreadCount(deviceId)
            return Result.success(Unit)
        }

        return try {
            api.markAllAsRead(MarkAllReadRequest(sessionId, deviceId))

            // Update local state - mark all as read by this device
            val updated = _notifications.value.map { it.copy(readByDeviceId = deviceId) }
            _notifications.value = updated
            updateUnreadCount(deviceId)

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun updateUnreadCount(deviceId: String) {
        val unreadCount =
            _notifications.value.count { notification ->
                notification.targetDeviceId == deviceId && !notification.isRead
            }
        _unreadCount.value = unreadCount
    }

    /**
     * Marks notifications as read by message content (for real-time banner integration)
     */
    suspend fun markAsReadByMessage(
        message: String,
        deviceId: String,
    ): Result<Unit> {
        val matchingNotifications = _notifications.value.filter { it.message == message && !it.isRead }

        matchingNotifications.forEach { notification ->
            markAsRead(notification.id, deviceId)
        }

        return Result.success(Unit)
    }

    /**
     * Clears all notifications from local state (does not affect server)
     */
    fun clearLocalNotifications() {
        _notifications.value = emptyList()
        _unreadCount.value = 0
    }
}
