// ABOUTME: WebSocket manager for coordinating real-time updates across repositories
// ABOUTME: Handles WebSocket lifecycle and dispatches events to appropriate repositories
package com.dareapp.data.websocket

import android.content.Context
import com.dareapp.AppConfig
import com.dareapp.data.dares.IDaresRepository
import com.dareapp.data.notifications.InAppNotification
import com.dareapp.data.notifications.NotificationRepository
import com.dareapp.data.notifications.NotificationType
import com.dareapp.data.prizes.PrizesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.jsonPrimitive

class WebSocketManager(
    private val context: Context,
    private val daresRepository: IDaresRepository,
    private val prizesRepository: PrizesRepository,
    private val notificationRepository: NotificationRepository,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val webSocketClient = WebSocketClient(AppConfig.getBackendWebSocketUrl(context))

    private val _isConnected = MutableStateFlow(false)
    val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

    private var currentSessionId: String? = null
    private var currentDeviceId: String? = null

    init {
        // Listen to connection status changes
        scope.launch {
            webSocketClient.connectionStatus.collect { connected ->
                _isConnected.value = connected
            }
        }

        // Listen to WebSocket events
        scope.launch {
            webSocketClient.events.collect { event ->
                handleWebSocketEvent(event)
            }
        }
    }

    fun connect(
        sessionId: String,
        deviceId: String,
    ) {
        currentSessionId = sessionId
        currentDeviceId = deviceId
        webSocketClient.connect(sessionId, deviceId)
    }

    fun disconnect() {
        webSocketClient.disconnect()
        currentSessionId = null
        currentDeviceId = null
        _isConnected.value = false
    }

    private suspend fun handleWebSocketEvent(event: WebSocketEvent) {
        when (event.type) {
            "dare.created", "dare.updated", "dare.deleted" -> {
                // Refresh dares when any dare changes
                currentSessionId?.let { sessionId ->
                    daresRepository.loadDares(sessionId)
                }
            }
            "prize.created", "prize.updated", "prize.deleted" -> {
                // Refresh prizes when any prize changes
                currentSessionId?.let { sessionId ->
                    prizesRepository.loadPrizes(sessionId)
                }
            }
            "notification" -> {
                // Handle notification events
                handleNotificationEvent(event)
            }
            "points.awarded" -> {
                // Handle points awarded events
                handlePointsEvent(event)
            }
        }
    }

    private fun handleNotificationEvent(event: WebSocketEvent) {
        // Extract notification details from the event payload
        val payload = event.payload
        if (payload != null) {
            try {
                val message = payload.jsonPrimitive.content
                // Show in-app notification
                val notification =
                    InAppNotification(
                        id = "notif_${System.currentTimeMillis()}",
                        title = "New Notification",
                        message = message,
                        type = NotificationType.SESSION_UPDATE,
                    )
                notificationRepository.addNotification(notification)
                // Trigger data refresh
                currentSessionId?.let { sessionId ->
                    scope.launch {
                        daresRepository.loadDares(sessionId)
                        prizesRepository.loadPrizes(sessionId)
                    }
                }
            } catch (e: Exception) {
                // Ignore parsing errors
            }
        }
    }

    private fun handlePointsEvent(event: WebSocketEvent) {
        // Extract points information from the event payload
        val payload = event.payload
        var pointsMessage = "You've been awarded points"

        if (payload != null) {
            try {
                // Parse points data from payload
                val payloadData = payload.jsonPrimitive.content
                pointsMessage = "You've been awarded $payloadData points"
            } catch (e: Exception) {
                // Use default message if parsing fails
            }
        }

        // Points have been awarded, refresh all data
        currentSessionId?.let { sessionId ->
            scope.launch {
                daresRepository.loadDares(sessionId)
                prizesRepository.loadPrizes(sessionId)
                // Show points notification
                val notification =
                    InAppNotification(
                        id = "points_${System.currentTimeMillis()}",
                        title = "Points Awarded!",
                        message = pointsMessage,
                        type = NotificationType.POINTS_AWARDED,
                    )
                notificationRepository.addNotification(notification)
            }
        }
    }

    fun reconnect() {
        val sessionId = currentSessionId
        val deviceId = currentDeviceId
        if (sessionId != null && deviceId != null) {
            webSocketClient.connect(sessionId, deviceId)
        }
    }
}
