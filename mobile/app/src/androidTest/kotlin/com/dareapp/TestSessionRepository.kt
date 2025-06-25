// ABOUTME: Test implementation of SessionRepository for E2E tests
// ABOUTME: Provides fake session data without making actual API calls
package com.dareapp

import com.dareapp.data.models.DeviceRole
import com.dareapp.data.sessions.SessionState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

class TestSessionRepository {
    private val _sessionState = MutableStateFlow(SessionState())
    val sessionState: StateFlow<SessionState> = _sessionState.asStateFlow()

    suspend fun createSession(
        role: DeviceRole,
        friendlyName: String,
    ) {
        _sessionState.value = _sessionState.value.copy(isLoading = true, error = null)

        // Simulate API call delay
        delay(100)

        // Create fake session data
        _sessionState.value =
            SessionState(
                sessionId = UUID.randomUUID().toString(),
                deviceId = UUID.randomUUID().toString(),
                role = role,
                friendlyName = friendlyName,
                isLoading = false,
                error = null,
            )
    }

    suspend fun joinSession(
        sessionId: String,
        role: DeviceRole,
        friendlyName: String,
    ) {
        _sessionState.value = _sessionState.value.copy(isLoading = true, error = null)

        // Simulate API call delay
        delay(100)

        // Create fake session data
        _sessionState.value =
            SessionState(
                sessionId = sessionId,
                deviceId = UUID.randomUUID().toString(),
                role = role,
                friendlyName = friendlyName,
                isLoading = false,
                error = null,
            )
    }

    fun clearSession() {
        _sessionState.value = SessionState()
    }
}
