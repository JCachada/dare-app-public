// ABOUTME: Repository for managing session state and API interactions
// ABOUTME: Handles session creation, device registration, and state management
package com.dareapp.data.sessions

import android.content.Context
import android.util.Log
import com.dareapp.AppConfig
import com.dareapp.data.models.DeviceRole
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

data class SessionState(
    val sessionId: String? = null,
    val deviceId: String? = null,
    val role: DeviceRole? = null,
    val friendlyName: String? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val isRestoredFromPersistence: Boolean = false,
)

class SessionRepository(
    private val context: Context,
) {
    private val gson = Gson()
    private val backendUrl = AppConfig.getBackendBaseUrl(context).removeSuffix("/")
    private val sessionPersistence = SessionPersistence(context)

    init {
        Log.d("SessionRepository", "Initializing with backend URL: $backendUrl")
        restoreSessionFromPersistence()
    }

    private val _sessionState = MutableStateFlow(SessionState())
    val sessionState: StateFlow<SessionState> = _sessionState.asStateFlow()

    private fun restoreSessionFromPersistence() {
        val savedSession = sessionPersistence.loadSession()
        if (savedSession != null) {
            Log.d("SessionRepository", "Restoring session from persistence: ${savedSession.sessionId}")
            _sessionState.value = savedSession.copy(isRestoredFromPersistence = true)
        }
    }

    fun hasActiveSession(): Boolean {
        val currentState = _sessionState.value
        return currentState.sessionId != null && currentState.deviceId != null && currentState.role != null
    }

    suspend fun createSession(
        role: DeviceRole,
        friendlyName: String,
    ) {
        _sessionState.value = _sessionState.value.copy(isLoading = true, error = null)

        if (AppConfig.isTestMode) {
            // In test mode, simulate API call with fake data
            delay(100) // Simulate network delay
            val newSessionState =
                SessionState(
                    sessionId = UUID.randomUUID().toString(),
                    deviceId = UUID.randomUUID().toString(),
                    role = role,
                    friendlyName = friendlyName,
                    isLoading = false,
                    error = null,
                )
            _sessionState.value = newSessionState
            sessionPersistence.saveSession(newSessionState)
        } else {
            try {
                Log.d("SessionRepository", "Creating session with role: $role, name: $friendlyName")
                val response = createSessionHttp(role, friendlyName)

                Log.d("SessionRepository", "Session created successfully: ${response.sessionId}")
                val newSessionState =
                    SessionState(
                        sessionId = response.sessionId,
                        deviceId = response.deviceId,
                        role = response.role,
                        friendlyName = friendlyName,
                        isLoading = false,
                        error = null,
                    )
                _sessionState.value = newSessionState
                sessionPersistence.saveSession(newSessionState)
            } catch (e: Exception) {
                Log.e("SessionRepository", "Failed to create session", e)
                val errorMessage = "Network Error: ${e.javaClass.simpleName} - ${e.message}"
                _sessionState.value =
                    _sessionState.value.copy(
                        isLoading = false,
                        error = errorMessage,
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
            val newSessionState =
                SessionState(
                    sessionId = sessionId,
                    deviceId = UUID.randomUUID().toString(),
                    role = role,
                    friendlyName = friendlyName,
                    isLoading = false,
                    error = null,
                )
            _sessionState.value = newSessionState
            sessionPersistence.saveSession(newSessionState)
        } else {
            try {
                val response = createDeviceHttp(sessionId, role, friendlyName)

                val newSessionState =
                    SessionState(
                        sessionId = sessionId,
                        deviceId = response.deviceId,
                        role = response.role,
                        friendlyName = friendlyName,
                        isLoading = false,
                        error = null,
                    )
                _sessionState.value = newSessionState
                sessionPersistence.saveSession(newSessionState)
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
        sessionPersistence.clearSession()
    }

    private suspend fun createSessionHttp(
        role: DeviceRole,
        friendlyName: String,
    ): CreateSessionResponse =
        withContext(Dispatchers.IO) {
            val url = URL("$backendUrl/sessions")
            val connection = url.openConnection() as HttpURLConnection

            try {
                Log.d("SessionRepository", "Making HTTP request to: $url")

                connection.requestMethod = "POST"
                connection.setRequestProperty("Content-Type", "application/json")
                connection.setRequestProperty("Accept", "application/json")
                connection.doOutput = true
                connection.connectTimeout = 30000
                connection.readTimeout = 30000

                val requestBody = gson.toJson(CreateSessionRequest(role, friendlyName))
                Log.d("SessionRepository", "Request body: $requestBody")

                OutputStreamWriter(connection.outputStream).use { writer ->
                    writer.write(requestBody)
                    writer.flush()
                }

                val responseCode = connection.responseCode
                Log.d("SessionRepository", "Response code: $responseCode")

                if (responseCode == HttpURLConnection.HTTP_CREATED) {
                    val responseText = connection.inputStream.bufferedReader().use { it.readText() }
                    Log.d("SessionRepository", "Response: $responseText")
                    gson.fromJson(responseText, CreateSessionResponse::class.java)
                } else {
                    val errorText = connection.errorStream?.bufferedReader()?.use { it.readText() } ?: "Unknown error"
                    throw Exception("HTTP $responseCode: $errorText")
                }
            } finally {
                connection.disconnect()
            }
        }

    private suspend fun createDeviceHttp(
        sessionId: String,
        role: DeviceRole,
        friendlyName: String,
    ): CreateDeviceResponse =
        withContext(Dispatchers.IO) {
            val url = URL("$backendUrl/devices")
            val connection = url.openConnection() as HttpURLConnection

            try {
                Log.d("SessionRepository", "Making HTTP request to: $url")

                connection.requestMethod = "POST"
                connection.setRequestProperty("Content-Type", "application/json")
                connection.setRequestProperty("Accept", "application/json")
                connection.doOutput = true
                connection.connectTimeout = 30000
                connection.readTimeout = 30000

                val requestBody = gson.toJson(CreateDeviceRequest(sessionId, role, friendlyName))
                Log.d("SessionRepository", "Request body: $requestBody")

                OutputStreamWriter(connection.outputStream).use { writer ->
                    writer.write(requestBody)
                    writer.flush()
                }

                val responseCode = connection.responseCode
                Log.d("SessionRepository", "Response code: $responseCode")

                if (responseCode == HttpURLConnection.HTTP_CREATED) {
                    val responseText = connection.inputStream.bufferedReader().use { it.readText() }
                    Log.d("SessionRepository", "Response: $responseText")
                    gson.fromJson(responseText, CreateDeviceResponse::class.java)
                } else {
                    val errorText = connection.errorStream?.bufferedReader()?.use { it.readText() } ?: "Unknown error"
                    throw Exception("HTTP $responseCode: $errorText")
                }
            } finally {
                connection.disconnect()
            }
        }
}
