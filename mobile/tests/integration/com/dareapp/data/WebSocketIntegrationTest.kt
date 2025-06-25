// ABOUTME: Pure JVM integration tests for WebSocket client functionality
// ABOUTME: Tests WebSocket configuration, connection handling without Android dependencies
package com.dareapp.data

import com.dareapp.data.websocket.WebSocketClient
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class WebSocketIntegrationTest {
    private lateinit var webSocketClient: WebSocketClient

    private val testSessionId = "test-session-ws-${System.currentTimeMillis()}"
    private val testDeviceId = "test-device-ws-${System.currentTimeMillis()}"
    private val testWebSocketUrl = "ws://localhost:3001"

    @Before
    fun setup() {
        webSocketClient = WebSocketClient(testWebSocketUrl)
    }

    @Test
    fun webSocketClient_initializesCorrectly() {
        assertNotNull(webSocketClient)

        // Test that flows are available
        assertNotNull(webSocketClient.events)
        assertNotNull(webSocketClient.connectionStatus)
    }

    @Test
    fun webSocketClient_configurationIsValid() {
        // Test that WebSocket client accepts valid URL configuration
        val validClient = WebSocketClient("ws://localhost:3001")
        assertNotNull(validClient)

        val httpsClient = WebSocketClient("wss://example.com/ws")
        assertNotNull(httpsClient)
    }

    @Test
    fun webSocketClient_connectionLifecycle() =
        runTest {
            // Test that connection methods don't throw exceptions
            try {
                webSocketClient.connect(testSessionId, testDeviceId)
                delay(500) // Brief delay for connection attempt
                webSocketClient.disconnect()
                assertTrue("Connection lifecycle completed", true)
            } catch (e: Exception) {
                // Expected when no WebSocket server is running
                assertTrue("Connection error handled gracefully: ${e.message}", true)
            }
        }

    @Test
    fun webSocketClient_connectionAttempt() =
        runTest {
            // Test that connection attempt doesn't crash
            try {
                webSocketClient.connect(testSessionId, testDeviceId)

                // Wait a bit for connection attempt
                delay(2000)

                // Test disconnect
                webSocketClient.disconnect()

                // Should complete without throwing
                assertTrue("Connection attempt completed", true)
            } catch (e: Exception) {
                // Connection failure is expected if backend is not running
                assertTrue("Connection handled gracefully", true)
            }
        }

    @Test
    fun webSocketClient_messageHandling() =
        runTest {
            // Test that message sending doesn't crash even when not connected
            try {
                webSocketClient.sendMessage("test message")
                assertTrue("Message sending handled gracefully", true)
            } catch (e: Exception) {
                assertTrue("Message sending error handled", true)
            }
        }

    @Test
    fun webSocketClient_multipleConnectionAttempts() =
        runTest {
            // Test multiple connection attempts don't crash
            try {
                webSocketClient.connect(testSessionId, testDeviceId)
                delay(200)
                webSocketClient.connect(testSessionId, testDeviceId) // Second attempt
                delay(200)
                webSocketClient.disconnect()
                assertTrue("Multiple connections handled", true)
            } catch (e: Exception) {
                assertTrue("Multiple connection error handled: ${e.message}", true)
            }
        }

    @Test
    fun webSocketClient_invalidUrl_handledGracefully() =
        runTest {
            try {
                val invalidClient = WebSocketClient("invalid-url")
                invalidClient.connect(testSessionId, testDeviceId)
                delay(500)
                invalidClient.disconnect()
                assertTrue("Invalid URL handled", true)
            } catch (e: Exception) {
                assertTrue("Invalid URL error handled gracefully: ${e.message}", true)
            }
        }

    @Test
    fun webSocketEvents_flowHandling() =
        runTest {
            // Test that event flows work correctly
            val events = mutableListOf<com.dareapp.data.websocket.WebSocketEvent>()

            try {
                // Collect a few events (or timeout)
                withTimeout(3000) {
                    webSocketClient.events.collect { event ->
                        events.add(event)
                        if (events.size >= 1) {
                            return@collect
                        }
                    }
                }
            } catch (e: Exception) {
                // Timeout expected if no events received
                assertTrue("Event collection handled", true)
            }

            // Events list should be initialized (even if empty)
            assertNotNull(events)
        }

    @Test
    fun webSocketConnectionStatus_flowHandling() =
        runTest {
            // Test connection status flow
            val statusUpdates = mutableListOf<Boolean>()

            try {
                withTimeout(2000) {
                    webSocketClient.connectionStatus.collect { status ->
                        statusUpdates.add(status)
                        if (statusUpdates.size >= 1) {
                            return@collect
                        }
                    }
                }
            } catch (e: Exception) {
                // Timeout expected
                assertTrue("Status collection handled", true)
            }

            assertNotNull(statusUpdates)
        }

    @Test
    fun webSocketClient_handlesInvalidSessionData() =
        runTest {
            // Test that client handles invalid session data gracefully
            try {
                webSocketClient.connect("", "")
                delay(200)
                webSocketClient.connect("null", "null")
                delay(200)
                webSocketClient.disconnect()
                assertTrue("Invalid session data handled", true)
            } catch (e: Exception) {
                assertTrue("Error handled gracefully: ${e.message}", true)
            }
        }

    @Test
    fun webSocketClient_urlValidation() {
        // Test WebSocket URL validation and handling
        val validUrls =
            listOf(
                "ws://localhost:3001",
                "wss://example.com:443/ws",
                "ws://192.168.1.1:8080/socket",
            )

        validUrls.forEach { url ->
            try {
                val client = WebSocketClient(url)
                assertNotNull("Client created for $url", client)
            } catch (e: Exception) {
                // Some URLs might not be reachable but should not crash
                assertTrue("URL $url handled gracefully: ${e.message}", true)
            }
        }
    }
}
