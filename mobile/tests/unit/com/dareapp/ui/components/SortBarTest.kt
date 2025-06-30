// ABOUTME: Unit tests for SortBar component
// ABOUTME: Tests sort option handling and UI interactions
package com.dareapp.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SortBarTest {
    @Test
    fun sortOption_displayNames_areCorrect() {
        assertEquals("Creation Date", SortOption.CREATION_DATE.displayName)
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
}
