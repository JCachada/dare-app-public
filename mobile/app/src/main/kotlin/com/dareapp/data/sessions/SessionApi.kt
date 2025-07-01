// ABOUTME: API interface for session management endpoints
// ABOUTME: Handles HTTP requests for creating sessions and registering devices
package com.dareapp.data.sessions

import com.dareapp.data.common.DeviceRole
import retrofit2.http.Body
import retrofit2.http.POST

data class CreateSessionRequest(
    val role: DeviceRole,
    val friendlyName: String,
)

data class CreateSessionResponse(
    val sessionId: String,
    val deviceId: String,
    val role: DeviceRole,
)

data class CreateDeviceRequest(
    val sessionId: String,
    val role: DeviceRole,
    val friendlyName: String,
)

data class CreateDeviceResponse(
    val deviceId: String,
    val role: DeviceRole,
)

interface SessionApi {
    @POST("sessions")
    suspend fun createSession(
        @Body request: CreateSessionRequest,
    ): CreateSessionResponse

    @POST("devices")
    suspend fun createDevice(
        @Body request: CreateDeviceRequest,
    ): CreateDeviceResponse
}
