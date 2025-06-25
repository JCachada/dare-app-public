// ABOUTME: Repository for managing session state and API interactions
// ABOUTME: Handles session creation, device registration, and state management
package com.dareapp.data.sessions

import android.content.Context
import com.dareapp.AppConfig
import com.dareapp.data.models.DeviceRole
import com.google.gson.GsonBuilder
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.UUID

data class SessionState(
    val sessionId: String? = null,
    val deviceId: String? = null,
    val role: DeviceRole? = null,
    val friendlyName: String? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
)

class SessionRepository(
    context: Context,
) {
    private val sessionApi: SessionApi

    init {
        val gson =
            GsonBuilder()
                .setDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
                .create()

        val retrofit =
            Retrofit
                .Builder()
                .baseUrl(AppConfig.getBackendBaseUrl(context))
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build()

        sessionApi = retrofit.create(SessionApi::class.java)
    }

    private val _sessionState = MutableStateFlow(SessionState())
    val sessionState: StateFlow<SessionState> = _sessionState.asStateFlow()

    suspend fun createSession(
        role: DeviceRole,
        friendlyName: String,
    ) {
        _sessionState.value = _sessionState.value.copy(isLoading = true, error = null)

        if (AppConfig.isTestMode) {
            // In test mode, simulate API call with fake data
            delay(100) // Simulate network delay
            _sessionState.value =
                SessionState(
                    sessionId = UUID.randomUUID().toString(),
                    deviceId = UUID.randomUUID().toString(),
                    role = role,
                    friendlyName = friendlyName,
                    isLoading = false,
                    error = null,
                )
        } else {
            try {
                val response =
                    sessionApi.createSession(
                        CreateSessionRequest(role = role, friendlyName = friendlyName),
                    )

                _sessionState.value =
                    SessionState(
                        sessionId = response.sessionId,
                        deviceId = response.deviceId,
                        role = response.role,
                        friendlyName = friendlyName,
                        isLoading = false,
                        error = null,
                    )
            } catch (e: Exception) {
                _sessionState.value =
                    _sessionState.value.copy(
                        isLoading = false,
                        error = e.message ?: "Failed to create session",
                    )
            }
        }
    }

    suspend fun joinSession(
        sessionId: String,
        role: DeviceRole,
        friendlyName: String,
    ) {
        _sessionState.value = _sessionState.value.copy(isLoading = true, error = null)

        if (AppConfig.isTestMode) {
            // In test mode, simulate API call with fake data
            delay(100) // Simulate network delay
            _sessionState.value =
                SessionState(
                    sessionId = sessionId,
                    deviceId = UUID.randomUUID().toString(),
                    role = role,
                    friendlyName = friendlyName,
                    isLoading = false,
                    error = null,
                )
        } else {
            try {
                val response =
                    sessionApi.createDevice(
                        CreateDeviceRequest(
                            sessionId = sessionId,
                            role = role,
                            friendlyName = friendlyName,
                        ),
                    )

                _sessionState.value =
                    SessionState(
                        sessionId = sessionId,
                        deviceId = response.deviceId,
                        role = response.role,
                        friendlyName = friendlyName,
                        isLoading = false,
                        error = null,
                    )
            } catch (e: Exception) {
                _sessionState.value =
                    _sessionState.value.copy(
                        isLoading = false,
                        error = e.message ?: "Failed to join session",
                    )
            }
        }
    }

    fun clearSession() {
        _sessionState.value = SessionState()
    }
}
