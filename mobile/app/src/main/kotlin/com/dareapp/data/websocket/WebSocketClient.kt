// ABOUTME: WebSocket client for real-time communication with backend
// ABOUTME: Handles connection, reconnection, and event broadcasting with exponential backoff
package com.dareapp.data.websocket

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import okio.ByteString
import java.util.concurrent.TimeUnit
import kotlin.math.min
import kotlin.math.pow

@Serializable
data class WebSocketEvent(
    val type: String,
    val payload: kotlinx.serialization.json.JsonElement? = null,
)

@Serializable
data class NotificationEvent(
    val id: String,
    val message: String,
    val eventType: String,
    val createdAt: String,
)

class WebSocketClient(
    private val baseUrl: String,
) {
    private val client =
        OkHttpClient
            .Builder()
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()

    private var webSocket: WebSocket? = null
    private var sessionId: String? = null
    private var deviceId: String? = null

    private var isConnected = false
    private var reconnectAttempts = 0
    private val maxReconnectAttempts = 5
    private val baseDelayMs = 1000L

    private val _events = MutableSharedFlow<WebSocketEvent>()
    val events: SharedFlow<WebSocketEvent> = _events.asSharedFlow()

    private val _connectionStatus = MutableSharedFlow<Boolean>()
    val connectionStatus: SharedFlow<Boolean> = _connectionStatus.asSharedFlow()

    private val json =
        Json {
            ignoreUnknownKeys = true
            isLenient = true
        }

    fun connect(
        sessionId: String,
        deviceId: String,
    ) {
        this.sessionId = sessionId
        this.deviceId = deviceId

        disconnect() // Close any existing connection

        val url = "$baseUrl/ws?sessionId=$sessionId&deviceId=$deviceId"
        val request = Request.Builder().url(url).build()

        webSocket =
            client.newWebSocket(
                request,
                object : WebSocketListener() {
                    override fun onOpen(
                        webSocket: WebSocket,
                        response: Response,
                    ) {
                        isConnected = true
                        reconnectAttempts = 0
                        _connectionStatus.tryEmit(true)

                        // Send ping to verify connection
                        webSocket.send("ping")
                    }

                    override fun onMessage(
                        webSocket: WebSocket,
                        text: String,
                    ) {
                        try {
                            when (text) {
                                "pong" -> {
                                    // Connection is healthy
                                }
                                else -> {
                                    val event = json.decodeFromString<WebSocketEvent>(text)
                                    _events.tryEmit(event)
                                }
                            }
                        } catch (e: Exception) {
                            // Log error but don't crash
                            e.printStackTrace()
                        }
                    }

                    override fun onMessage(
                        webSocket: WebSocket,
                        bytes: ByteString,
                    ) {
                        onMessage(webSocket, bytes.utf8())
                    }

                    override fun onClosing(
                        webSocket: WebSocket,
                        code: Int,
                        reason: String,
                    ) {
                        isConnected = false
                        _connectionStatus.tryEmit(false)
                    }

                    override fun onClosed(
                        webSocket: WebSocket,
                        code: Int,
                        reason: String,
                    ) {
                        isConnected = false
                        _connectionStatus.tryEmit(false)

                        // Attempt reconnection if not manually disconnected
                        if (code != 1000) { // 1000 = normal closure
                            scheduleReconnect()
                        }
                    }

                    override fun onFailure(
                        webSocket: WebSocket,
                        t: Throwable,
                        response: Response?,
                    ) {
                        isConnected = false
                        _connectionStatus.tryEmit(false)
                        scheduleReconnect()
                    }
                },
            )
    }

    private fun scheduleReconnect() {
        if (reconnectAttempts >= maxReconnectAttempts) {
            return
        }

        val sessionId = this.sessionId
        val deviceId = this.deviceId

        if (sessionId != null && deviceId != null) {
            reconnectAttempts++

            // Exponential backoff: 1s, 2s, 4s, 8s, 16s
            val delayMs = baseDelayMs * (2.0.pow(reconnectAttempts - 1)).toLong()
            val actualDelay = min(delayMs, 30000L) // Cap at 30 seconds

            // Schedule reconnect on a background thread
            Thread {
                Thread.sleep(actualDelay)
                if (!isConnected) {
                    connect(sessionId, deviceId)
                }
            }.start()
        }
    }

    fun disconnect() {
        webSocket?.close(1000, "Manual disconnect")
        webSocket = null
        isConnected = false
        sessionId = null
        deviceId = null
        reconnectAttempts = 0
        _connectionStatus.tryEmit(false)
    }

    fun sendMessage(message: String) {
        if (isConnected) {
            webSocket?.send(message)
        }
    }
}
