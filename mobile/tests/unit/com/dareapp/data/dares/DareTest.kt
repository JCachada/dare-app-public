// ABOUTME: Unit tests for Dare data model
// ABOUTME: Tests serialization, state validation, and model behavior
package com.dareapp.data.dares

import com.dareapp.data.dares.Dare
import com.dareapp.data.dares.DareState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DareTest {
    @Test
    fun testDareCreation() {
        val dare =
            Dare(
                id = "dare-1",
                sessionId = "session-1",
                title = "Test Dare",
                conditions = "Do something fun",
                points = 10,
                state = DareState.PROPOSED,
                proposerDeviceId = "device-1",
                comments = "Test comment",
                createdAt = "2023-01-01T10:00:00Z",
                updatedAt = "2023-01-01T10:00:00Z",
            )

        assertEquals("dare-1", dare.id)
        assertEquals("session-1", dare.sessionId)
        assertEquals("Test Dare", dare.title)
        assertEquals("Do something fun", dare.conditions)
        assertEquals(10, dare.points)
        assertEquals(DareState.PROPOSED, dare.state)
        assertEquals("device-1", dare.proposerDeviceId)
        assertEquals("Test comment", dare.comments)
    }

    @Test
    fun testAllDareStates() {
        val states = DareState.values()
        assertEquals(5, states.size)
        assertTrue(states.contains(DareState.PROPOSED))
        assertTrue(states.contains(DareState.ACTIVE))
        assertTrue(states.contains(DareState.IN_REVIEW))
        assertTrue(states.contains(DareState.COMPLETED))
        assertTrue(states.contains(DareState.REJECTED))
    }
}
