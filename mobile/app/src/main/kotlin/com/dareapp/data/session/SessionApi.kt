// ABOUTME: Retrofit interface for session and device API endpoints
// ABOUTME: Defines HTTP methods for creating sessions and joining devices
package com.dareapp.data.session

import com.dareapp.data.model.CreateDeviceRequest
import com.dareapp.data.model.CreateSessionRequest
import com.dareapp.data.model.SessionResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface SessionApi {
    @POST("sessions")
    suspend fun createSession(
        @Body request: CreateSessionRequest,
    ): SessionResponse

    @POST("devices")
    suspend fun createDevice(
        @Body request: CreateDeviceRequest,
    ): SessionResponse
}
