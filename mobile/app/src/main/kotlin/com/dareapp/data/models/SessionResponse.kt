// ABOUTME: Data models for session API responses
// ABOUTME: Matches backend DTOs for session and device creation
package com.dareapp.data.models

data class SessionResponse(
    val sessionId: String,
    val deviceId: String,
    val role: DeviceRole,
)

data class CreateSessionRequest(
    val role: DeviceRole,
    val friendlyName: String,
)

data class CreateDeviceRequest(
    val sessionId: String,
    val role: DeviceRole,
    val friendlyName: String,
)
