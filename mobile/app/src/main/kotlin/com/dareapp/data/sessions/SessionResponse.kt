// ABOUTME: Data models for session API responses
// ABOUTME: Matches backend DTOs for session and device creation
package com.dareapp.data.sessions

import com.dareapp.data.common.DeviceRole

data class SessionResponse(
    val sessionId: String,
    val deviceId: String,
    val role: DeviceRole,
)
