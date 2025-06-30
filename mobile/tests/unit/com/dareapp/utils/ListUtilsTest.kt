// ABOUTME: Unit tests for ListUtils sorting and filtering functions
// ABOUTME: Tests dare and prize sorting by different criteria and filtering logic
package com.dareapp.utils

import com.dareapp.data.models.Dare
import com.dareapp.data.models.DareState
import com.dareapp.data.models.Prize
import com.dareapp.data.models.PrizeState
import com.dareapp.ui.components.FilterOptions
import com.dareapp.ui.components.SortOption
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ListUtilsTest {
    private val testDares =
        listOf(
            Dare(
                id = "1",
                sessionId = "session1",
                title = "Alpha Dare",
                conditions = "Test conditions",
                points = 10,
                state = DareState.ACTIVE,
                proposerDeviceId = "device1",
                comments = "Test description",
                createdAt = "2024-01-01T10:00:00Z",
                updatedAt = "2024-01-01T10:00:00Z",
            ),
            Dare(
                id = "2",
                sessionId = "session1",
                title = "Beta Dare",
                conditions = "Test conditions",
                points = 5,
                state = DareState.ACTIVE,
                proposerDeviceId = "device2",
                comments = null,
                createdAt = "2024-01-02T10:00:00Z",
                updatedAt = "2024-01-02T10:00:00Z",
            ),
            Dare(
                id = "3",
                sessionId = "session1",
                title = "Charlie Dare",
                conditions = "Test conditions",
                points = 15,
                state = DareState.ACTIVE,
                proposerDeviceId = "device1",
                comments = "Another test",
                createdAt = "2024-01-03T10:00:00Z",
                updatedAt = "2024-01-03T10:00:00Z",
            ),
        )

    private val testPrizes =
        listOf(
            Prize(
                id = "1",
                sessionId = "session1",
                name = "Alpha Prize",
                description = "First prize for testing sorting and filtering functionality",
                cost = 20,
                state = PrizeState.AVAILABLE,
                proposerDeviceId = "device1",
                comments = "Test prize description",
                createdAt = "2024-01-01T10:00:00Z",
                updatedAt = "2024-01-01T10:00:00Z",
            ),
            Prize(
                id = "2",
                sessionId = "session1",
                name = "Beta Prize",
                description = "Second prize with lower cost for testing sorting logic",
                cost = 10,
                state = PrizeState.AVAILABLE,
                proposerDeviceId = "device2",
                comments = null,
                createdAt = "2024-01-02T10:00:00Z",
                updatedAt = "2024-01-02T10:00:00Z",
            ),
            Prize(
                id = "3",
                sessionId = "session1",
                name = "Charlie Prize",
                description = "Third prize with highest cost for testing edge cases",
                cost = 30,
                state = PrizeState.AVAILABLE,
                proposerDeviceId = "device1",
                comments = "Another prize",
                createdAt = "2024-01-03T10:00:00Z",
                updatedAt = "2024-01-03T10:00:00Z",
            ),
        )

    @Test
    fun sortDares_byCreationDate_sortsDescending() {
        val sorted = ListUtils.sortDares(testDares, SortOption.CREATION_DATE)

        assertEquals("3", sorted[0].id) // Latest first
        assertEquals("2", sorted[1].id)
        assertEquals("1", sorted[2].id) // Earliest last
    }

    @Test
    fun sortDares_byPoints_sortsDescending() {
        val sorted = ListUtils.sortDares(testDares, SortOption.POINTS)

        assertEquals("3", sorted[0].id) // 15 points
        assertEquals("1", sorted[1].id) // 10 points
        assertEquals("2", sorted[2].id) // 5 points
    }

    @Test
    fun sortDares_alphabetically_sortsAscending() {
        val sorted = ListUtils.sortDares(testDares, SortOption.ALPHABETICAL)

        assertEquals("1", sorted[0].id) // Alpha
        assertEquals("2", sorted[1].id) // Beta
        assertEquals("3", sorted[2].id) // Charlie
    }

    @Test
    fun filterDares_byComments_filtersCorrectly() {
        val filter = FilterOptions(showOnlyWithComments = true)
        val filtered = ListUtils.filterDares(testDares, filter)

        assertEquals(2, filtered.size)
        assertTrue(filtered.any { it.id == "1" })
        assertTrue(filtered.any { it.id == "3" })
        assertFalse(filtered.any { it.id == "2" }) // No comments
    }

    @Test
    fun filterDares_byPointsRange_filtersCorrectly() {
        val filter = FilterOptions(minPoints = 8, maxPoints = 12)
        val filtered = ListUtils.filterDares(testDares, filter)

        assertEquals(1, filtered.size)
        assertEquals("1", filtered[0].id) // 10 points
    }

    @Test
    fun filterDares_byProposer_filtersCorrectly() {
        val filter = FilterOptions(proposerFilter = "device1")
        val filtered = ListUtils.filterDares(testDares, filter)

        assertEquals(2, filtered.size)
        assertTrue(filtered.any { it.id == "1" })
        assertTrue(filtered.any { it.id == "3" })
    }

    @Test
    fun filterDares_multipleFilters_appliesAll() {
        val filter =
            FilterOptions(
                showOnlyWithComments = true,
                minPoints = 12,
                proposerFilter = "device1",
            )
        val filtered = ListUtils.filterDares(testDares, filter)

        assertEquals(1, filtered.size)
        assertEquals("3", filtered[0].id) // Has comments, 15 points, device1
    }

    @Test
    fun sortPrizes_byCreationDate_sortsDescending() {
        val sorted = ListUtils.sortPrizes(testPrizes, SortOption.CREATION_DATE)

        assertEquals("3", sorted[0].id) // Latest first
        assertEquals("2", sorted[1].id)
        assertEquals("1", sorted[2].id) // Earliest last
    }

    @Test
    fun sortPrizes_byPoints_usesCost_sortsDescending() {
        val sorted = ListUtils.sortPrizes(testPrizes, SortOption.POINTS)

        assertEquals("3", sorted[0].id) // 30 cost
        assertEquals("1", sorted[1].id) // 20 cost
        assertEquals("2", sorted[2].id) // 10 cost
    }

    @Test
    fun sortPrizes_alphabetically_sortsAscending() {
        val sorted = ListUtils.sortPrizes(testPrizes, SortOption.ALPHABETICAL)

        assertEquals("1", sorted[0].id) // Alpha
        assertEquals("2", sorted[1].id) // Beta
        assertEquals("3", sorted[2].id) // Charlie
    }

    @Test
    fun filterPrizes_byComments_filtersCorrectly() {
        val filter = FilterOptions(showOnlyWithComments = true)
        val filtered = ListUtils.filterPrizes(testPrizes, filter)

        assertEquals(2, filtered.size)
        assertTrue(filtered.any { it.id == "1" })
        assertTrue(filtered.any { it.id == "3" })
        assertFalse(filtered.any { it.id == "2" }) // No comments
    }

    @Test
    fun filterPrizes_byPointsRange_usesCost_filtersCorrectly() {
        val filter = FilterOptions(minPoints = 15, maxPoints = 25)
        val filtered = ListUtils.filterPrizes(testPrizes, filter)

        assertEquals(1, filtered.size)
        assertEquals("1", filtered[0].id) // 20 cost
    }

    @Test
    fun filterPrizes_byProposer_filtersCorrectly() {
        val filter = FilterOptions(proposerFilter = "device2")
        val filtered = ListUtils.filterPrizes(testPrizes, filter)

        assertEquals(1, filtered.size)
        assertEquals("2", filtered[0].id)
    }

    @Test
    fun filterPrizes_emptyList_returnsEmpty() {
        val filter = FilterOptions()
        val filtered = ListUtils.filterPrizes(emptyList(), filter)

        assertTrue(filtered.isEmpty())
    }

    @Test
    fun sortDares_emptyList_returnsEmpty() {
        val sorted = ListUtils.sortDares(emptyList(), SortOption.CREATION_DATE)

        assertTrue(sorted.isEmpty())
    }
}
