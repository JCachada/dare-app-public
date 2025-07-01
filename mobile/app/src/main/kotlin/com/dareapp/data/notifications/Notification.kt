// ABOUTME: Data model for notifications received from the backend
// ABOUTME: Represents in-app notifications with read status and event type
package com.dareapp.data.notifications

import kotlinx.serialization.Serializable

@Serializable
data class Notification(
    val id: String,
    val sessionId: String,
    val message: String,
    val eventType: String,
    val readByDeviceId: String? = null,
    val targetDeviceId: String,
    val createdAt: String,
) {
    val isRead: Boolean
        get() = readByDeviceId != null
}
