// ABOUTME: Unit tests for EmptyState component and EmptyStateType enum
// ABOUTME: Tests all empty state types and their properties
package com.dareapp.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Star
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EmptyStateTest {
    @Test
    fun emptyStateType_noDares_hasCorrectProperties() {
        val type = EmptyStateType.NO_DARES

        assertEquals(Icons.AutoMirrored.Filled.Assignment, type.icon)
        assertEquals("No Dares Yet", type.title)
        assertEquals("Create your first dare to get started! Tap the + button to add one.", type.description)
    }

    @Test
    fun emptyStateType_noActiveDares_hasCorrectProperties() {
        val type = EmptyStateType.NO_ACTIVE_DARES

        assertEquals(Icons.AutoMirrored.Filled.Assignment, type.icon)
        assertEquals("No Active Dares", type.title)
        assertEquals("All dares are completed or proposed. Great work!", type.description)
    }

    @Test
    fun emptyStateType_noProposedDares_hasCorrectProperties() {
        val type = EmptyStateType.NO_PROPOSED_DARES

        assertEquals(Icons.AutoMirrored.Filled.Assignment, type.icon)
        assertEquals("No Proposed Dares", type.title)
        assertEquals("No dares waiting for approval. Create a new one to get started.", type.description)
    }

    @Test
    fun emptyStateType_noHistoryDares_hasCorrectProperties() {
        val type = EmptyStateType.NO_COMPLETED_DARES

        assertEquals(Icons.Default.Star, type.icon)
        assertEquals("No History Dares", type.title)
        assertEquals("Complete some dares and submit attempts to see your history here.", type.description)
    }

    @Test
    fun emptyStateType_noPrizes_hasCorrectProperties() {
        val type = EmptyStateType.NO_PRIZES

        assertEquals(Icons.Default.Inventory, type.icon)
        assertEquals("No Prizes Yet", type.title)
        assertEquals("Add some prizes to make completing dares more rewarding!", type.description)
    }

    @Test
    fun emptyStateType_noActivePrizes_hasCorrectProperties() {
        val type = EmptyStateType.NO_ACTIVE_PRIZES

        assertEquals(Icons.Default.Inventory, type.icon)
        assertEquals("No Available Prizes", type.title)
        assertEquals("All prizes have been redeemed or are awaiting approval.", type.description)
    }

    @Test
    fun emptyStateType_noProposedPrizes_hasCorrectProperties() {
        val type = EmptyStateType.NO_PROPOSED_PRIZES

        assertEquals(Icons.Default.Inventory, type.icon)
        assertEquals("No Proposed Prizes", type.title)
        assertEquals("No prizes waiting for approval. Add some rewards!", type.description)
    }

    @Test
    fun emptyStateType_noRedeemedPrizes_hasCorrectProperties() {
        val type = EmptyStateType.NO_REDEEMED_PRIZES

        assertEquals(Icons.Default.Star, type.icon)
        assertEquals("No Redeemed Prizes", type.title)
        assertEquals("Complete dares to earn points and redeem prizes.", type.description)
    }

    @Test
    fun emptyStateType_filteredEmpty_hasCorrectProperties() {
        val type = EmptyStateType.FILTERED_EMPTY

        assertEquals(Icons.Default.FilterList, type.icon)
        assertEquals("No Results Found", type.title)
        assertEquals("Try adjusting your filters or search criteria.", type.description)
    }

    @Test
    fun emptyStateType_allValues_arePresent() {
        val values = EmptyStateType.values()

        assertEquals(9, values.size)
        assertTrue(values.contains(EmptyStateType.NO_DARES))
        assertTrue(values.contains(EmptyStateType.NO_ACTIVE_DARES))
        assertTrue(values.contains(EmptyStateType.NO_PROPOSED_DARES))
        assertTrue(values.contains(EmptyStateType.NO_COMPLETED_DARES))
        assertTrue(values.contains(EmptyStateType.NO_PRIZES))
        assertTrue(values.contains(EmptyStateType.NO_ACTIVE_PRIZES))
        assertTrue(values.contains(EmptyStateType.NO_PROPOSED_PRIZES))
        assertTrue(values.contains(EmptyStateType.NO_REDEEMED_PRIZES))
        assertTrue(values.contains(EmptyStateType.FILTERED_EMPTY))
    }

    @Test
    fun emptyStateType_iconVariety_isCorrect() {
        val assignmentIcon = Icons.AutoMirrored.Filled.Assignment
        val starIcon = Icons.Default.Star
        val inventoryIcon = Icons.Default.Inventory
        val filterIcon = Icons.Default.FilterList

        // Test that different types use appropriate icons
        assertEquals(assignmentIcon, EmptyStateType.NO_DARES.icon)
        assertEquals(starIcon, EmptyStateType.NO_COMPLETED_DARES.icon)
        assertEquals(inventoryIcon, EmptyStateType.NO_PRIZES.icon)
        assertEquals(filterIcon, EmptyStateType.FILTERED_EMPTY.icon)
    }
}
