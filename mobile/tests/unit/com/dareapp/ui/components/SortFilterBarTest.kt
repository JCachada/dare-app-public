// ABOUTME: Unit tests for SortFilterBar component
// ABOUTME: Tests sort option handling, filter state management, and UI interactions
package com.dareapp.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SortFilterBarTest {
    @Test
    fun sortOption_displayNames_areCorrect() {
        assertEquals("Sort: Creation Date", SortOption.CREATION_DATE.displayName)
        assertEquals("Points", SortOption.POINTS.displayName)
        assertEquals("A-Z", SortOption.ALPHABETICAL.displayName)
    }

    @Test
    fun sortOption_values_containsAllOptions() {
        val values = SortOption.values()
        assertEquals(3, values.size)
        assertTrue(values.contains(SortOption.CREATION_DATE))
        assertTrue(values.contains(SortOption.POINTS))
        assertTrue(values.contains(SortOption.ALPHABETICAL))
    }

    @Test
    fun filterOptions_defaultValues_areCorrect() {
        val filter = FilterOptions()

        assertFalse(filter.showOnlyWithComments)
        assertEquals(0, filter.minPoints)
        assertEquals(100, filter.maxPoints)
        assertEquals("", filter.proposerFilter)
    }

    @Test
    fun filterOptions_copy_worksCorrectly() {
        val original =
            FilterOptions(
                showOnlyWithComments = false,
                minPoints = 5,
                maxPoints = 50,
                proposerFilter = "test",
            )

        val modified = original.copy(showOnlyWithComments = true)

        assertTrue(modified.showOnlyWithComments)
        assertEquals(5, modified.minPoints)
        assertEquals(50, modified.maxPoints)
        assertEquals("test", modified.proposerFilter)
    }

    @Test
    fun filterOptions_withDifferentValues_createsCorrectly() {
        val filter =
            FilterOptions(
                showOnlyWithComments = true,
                minPoints = 10,
                maxPoints = 90,
                proposerFilter = "device123",
            )

        assertTrue(filter.showOnlyWithComments)
        assertEquals(10, filter.minPoints)
        assertEquals(90, filter.maxPoints)
        assertEquals("device123", filter.proposerFilter)
    }
}
