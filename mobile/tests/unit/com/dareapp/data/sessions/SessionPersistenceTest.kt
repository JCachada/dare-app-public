// ABOUTME: Unit tests for SessionPersistence class
// ABOUTME: Tests saving, loading, and clearing session data from SharedPreferences
package com.dareapp.data.sessions

import android.content.Context
import android.content.SharedPreferences
import com.dareapp.data.models.DeviceRole
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class SessionPersistenceTest {
    private lateinit var mockContext: Context
    private lateinit var mockSharedPreferences: SharedPreferences
    private lateinit var mockEditor: SharedPreferences.Editor
    private lateinit var sessionPersistence: SessionPersistence

    @Before
    fun setup() {
        mockContext = mockk()
        mockSharedPreferences = mockk()
        mockEditor = mockk(relaxed = true)

        every { mockContext.getSharedPreferences("session_preferences", Context.MODE_PRIVATE) } returns mockSharedPreferences
        every { mockSharedPreferences.edit() } returns mockEditor
        every { mockEditor.apply() } returns Unit

        sessionPersistence = SessionPersistence(mockContext)
    }

    @Test
    fun `saveSession should save all session data to SharedPreferences`() {
        // Given
        val sessionState =
            SessionState(
                sessionId = "test-session-id",
                deviceId = "test-device-id",
                role = DeviceRole.DARER,
                friendlyName = "Test Device",
            )

        // When
        sessionPersistence.saveSession(sessionState)

        // Then
        verify { mockEditor.putString("session_id", "test-session-id") }
        verify { mockEditor.putString("device_id", "test-device-id") }
        verify { mockEditor.putString("role", "DARER") }
        verify { mockEditor.putString("friendly_name", "Test Device") }
        verify { mockEditor.apply() }
    }

    @Test
    fun `saveSession should handle null friendlyName`() {
        // Given
        val sessionState =
            SessionState(
                sessionId = "test-session-id",
                deviceId = "test-device-id",
                role = DeviceRole.DOER,
                friendlyName = null,
            )

        // When
        sessionPersistence.saveSession(sessionState)

        // Then
        verify { mockEditor.putString("session_id", "test-session-id") }
        verify { mockEditor.putString("device_id", "test-device-id") }
        verify { mockEditor.putString("role", "DOER") }
        verify { mockEditor.putString("friendly_name", null) }
        verify { mockEditor.apply() }
    }

    @Test
    fun `loadSession should return complete SessionState when all data is present`() {
        // Given
        every { mockSharedPreferences.getString("session_id", null) } returns "test-session-id"
        every { mockSharedPreferences.getString("device_id", null) } returns "test-device-id"
        every { mockSharedPreferences.getString("role", null) } returns "DARER"
        every { mockSharedPreferences.getString("friendly_name", null) } returns "Test Device"

        // When
        val result = sessionPersistence.loadSession()

        // Then
        assertEquals("test-session-id", result?.sessionId)
        assertEquals("test-device-id", result?.deviceId)
        assertEquals(DeviceRole.DARER, result?.role)
        assertEquals("Test Device", result?.friendlyName)
    }

    @Test
    fun `loadSession should return null when sessionId is missing`() {
        // Given
        every { mockSharedPreferences.getString("session_id", null) } returns null
        every { mockSharedPreferences.getString("device_id", null) } returns "test-device-id"
        every { mockSharedPreferences.getString("role", null) } returns "DARER"
        every { mockSharedPreferences.getString("friendly_name", null) } returns "Test Device"

        // When
        val result = sessionPersistence.loadSession()

        // Then
        assertNull(result)
    }

    @Test
    fun `loadSession should return null when deviceId is missing`() {
        // Given
        every { mockSharedPreferences.getString("session_id", null) } returns "test-session-id"
        every { mockSharedPreferences.getString("device_id", null) } returns null
        every { mockSharedPreferences.getString("role", null) } returns "DARER"
        every { mockSharedPreferences.getString("friendly_name", null) } returns "Test Device"

        // When
        val result = sessionPersistence.loadSession()

        // Then
        assertNull(result)
    }

    @Test
    fun `loadSession should return null when role is missing`() {
        // Given
        every { mockSharedPreferences.getString("session_id", null) } returns "test-session-id"
        every { mockSharedPreferences.getString("device_id", null) } returns "test-device-id"
        every { mockSharedPreferences.getString("role", null) } returns null
        every { mockSharedPreferences.getString("friendly_name", null) } returns "Test Device"

        // When
        val result = sessionPersistence.loadSession()

        // Then
        assertNull(result)
    }

    @Test
    fun `loadSession should return null when role is invalid`() {
        // Given
        every { mockSharedPreferences.getString("session_id", null) } returns "test-session-id"
        every { mockSharedPreferences.getString("device_id", null) } returns "test-device-id"
        every { mockSharedPreferences.getString("role", null) } returns "INVALID_ROLE"
        every { mockSharedPreferences.getString("friendly_name", null) } returns "Test Device"

        // When
        val result = sessionPersistence.loadSession()

        // Then
        assertNull(result)
    }

    @Test
    fun `loadSession should work with null friendlyName`() {
        // Given
        every { mockSharedPreferences.getString("session_id", null) } returns "test-session-id"
        every { mockSharedPreferences.getString("device_id", null) } returns "test-device-id"
        every { mockSharedPreferences.getString("role", null) } returns "DOER"
        every { mockSharedPreferences.getString("friendly_name", null) } returns null

        // When
        val result = sessionPersistence.loadSession()

        // Then
        assertEquals("test-session-id", result?.sessionId)
        assertEquals("test-device-id", result?.deviceId)
        assertEquals(DeviceRole.DOER, result?.role)
        assertNull(result?.friendlyName)
    }

    @Test
    fun `clearSession should remove all session data from SharedPreferences`() {
        // When
        sessionPersistence.clearSession()

        // Then
        verify { mockEditor.remove("session_id") }
        verify { mockEditor.remove("device_id") }
        verify { mockEditor.remove("role") }
        verify { mockEditor.remove("friendly_name") }
        verify { mockEditor.apply() }
    }

    @Test
    fun `hasSession should return true when all required data is present`() {
        // Given
        every { mockSharedPreferences.contains("session_id") } returns true
        every { mockSharedPreferences.contains("device_id") } returns true
        every { mockSharedPreferences.contains("role") } returns true

        // When
        val result = sessionPersistence.hasSession()

        // Then
        assertTrue(result)
    }

    @Test
    fun `hasSession should return false when sessionId is missing`() {
        // Given
        every { mockSharedPreferences.contains("session_id") } returns false
        every { mockSharedPreferences.contains("device_id") } returns true
        every { mockSharedPreferences.contains("role") } returns true

        // When
        val result = sessionPersistence.hasSession()

        // Then
        assertFalse(result)
    }

    @Test
    fun `hasSession should return false when deviceId is missing`() {
        // Given
        every { mockSharedPreferences.contains("session_id") } returns true
        every { mockSharedPreferences.contains("device_id") } returns false
        every { mockSharedPreferences.contains("role") } returns true

        // When
        val result = sessionPersistence.hasSession()

        // Then
        assertFalse(result)
    }

    @Test
    fun `hasSession should return false when role is missing`() {
        // Given
        every { mockSharedPreferences.contains("session_id") } returns true
        every { mockSharedPreferences.contains("device_id") } returns true
        every { mockSharedPreferences.contains("role") } returns false

        // When
        val result = sessionPersistence.hasSession()

        // Then
        assertFalse(result)
    }
}
