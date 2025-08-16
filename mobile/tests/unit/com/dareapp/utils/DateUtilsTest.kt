// ABOUTME: Unit tests for DateUtils timestamp formatting functionality
// ABOUTME: Tests various timestamp formats and ensures proper user-friendly formatting
package com.dareapp.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DateUtilsTest {
    @Test
    fun formatUserFriendly_isoTimestampWithZ_returnsFormattedDate() {
        val isoTimestamp = "2023-12-25T10:30:00Z"
        val result = DateUtils.formatUserFriendly(isoTimestamp)

        // Should return a formatted date, not the original timestamp
        assertTrue("Result should be formatted", result != isoTimestamp)
        assertTrue("Result should contain 'at'", result.contains("at"))
        assertTrue(
            "Result should match DD-MM-YYYY at HH:MM pattern",
            result.matches(Regex("\\d{2}-\\d{2}-\\d{4} at \\d{2}:\\d{2}")),
        )
    }

    @Test
    fun formatUserFriendly_isoTimestampWithMilliseconds_returnsFormattedDate() {
        val isoTimestamp = "2023-12-25T10:30:00.123Z"
        val result = DateUtils.formatUserFriendly(isoTimestamp)

        assertTrue("Result should be formatted", result != isoTimestamp)
        assertTrue("Result should contain 'at'", result.contains("at"))
        assertTrue(
            "Result should match DD-MM-YYYY at HH:MM pattern",
            result.matches(Regex("\\d{2}-\\d{2}-\\d{4} at \\d{2}:\\d{2}")),
        )
    }

    @Test
    fun formatUserFriendly_epochTimestampMilliseconds_returnsFormattedDate() {
        val epochTimestamp = "1703505000000" // Dec 25, 2023 10:30:00 UTC
        val result = DateUtils.formatUserFriendly(epochTimestamp)

        assertTrue("Result should be formatted", result != epochTimestamp)
        assertTrue("Result should contain 'at'", result.contains("at"))
        assertTrue(
            "Result should match DD-MM-YYYY at HH:MM pattern",
            result.matches(Regex("\\d{2}-\\d{2}-\\d{4} at \\d{2}:\\d{2}")),
        )
    }

    @Test
    fun formatUserFriendly_epochTimestampSeconds_returnsFormattedDate() {
        val epochTimestamp = "1703505000" // Dec 25, 2023 10:30:00 UTC
        val result = DateUtils.formatUserFriendly(epochTimestamp)

        assertTrue("Result should be formatted", result != epochTimestamp)
        assertTrue("Result should contain 'at'", result.contains("at"))
        assertTrue(
            "Result should match DD-MM-YYYY at HH:MM pattern",
            result.matches(Regex("\\d{2}-\\d{2}-\\d{4} at \\d{2}:\\d{2}")),
        )
    }

    @Test
    fun formatUserFriendly_invalidTimestamp_returnsOriginal() {
        val invalidTimestamp = "invalid-timestamp"
        val result = DateUtils.formatUserFriendly(invalidTimestamp)

        assertEquals("Should return original timestamp for invalid input", invalidTimestamp, result)
    }

    @Test
    fun formatUserFriendly_emptyString_returnsOriginal() {
        val emptyTimestamp = ""
        val result = DateUtils.formatUserFriendly(emptyTimestamp)

        assertEquals("Should return original timestamp for empty input", emptyTimestamp, result)
    }
}
