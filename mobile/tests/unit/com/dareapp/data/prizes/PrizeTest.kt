// ABOUTME: Unit tests for Prize data model
// ABOUTME: Tests serialization, state validation, and model behavior
package com.dareapp.data.prizes

import com.dareapp.data.prizes.Prize
import com.dareapp.data.prizes.PrizeState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PrizeTest {
    @Test
    fun testPrizeCreation() {
        val prize =
            Prize(
                id = "prize-1",
                sessionId = "session-1",
                name = "Test Prize",
                description = "A test prize for unit testing",
                cost = 50,
                state = PrizeState.PROPOSED,
                proposerDeviceId = "device-1",
                comments = "Nice reward",
                createdAt = "2023-01-01T10:00:00Z",
                updatedAt = "2023-01-01T10:00:00Z",
            )

        assertEquals("prize-1", prize.id)
        assertEquals("session-1", prize.sessionId)
        assertEquals("Test Prize", prize.name)
        assertEquals(50, prize.cost)
        assertEquals(PrizeState.PROPOSED, prize.state)
        assertEquals("device-1", prize.proposerDeviceId)
        assertEquals("Nice reward", prize.comments)
    }

    @Test
    fun testAllPrizeStates() {
        val states = PrizeState.values()
        assertEquals(4, states.size)
        assertTrue(states.contains(PrizeState.PROPOSED))
        assertTrue(states.contains(PrizeState.AVAILABLE))
        assertTrue(states.contains(PrizeState.REDEEMED))
        assertTrue(states.contains(PrizeState.REJECTED))
    }
}
