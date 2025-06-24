// ABOUTME: Data model for notification preferences per device and event type
// ABOUTME: Controls whether push notifications are enabled for specific events
package com.dareapp.data.models

import kotlinx.serialization.Serializable

@Serializable
data class NotificationPreference(
    val id: String,
    val deviceId: String,
    val eventType: String,
    val pushEnabled: Boolean,
)
