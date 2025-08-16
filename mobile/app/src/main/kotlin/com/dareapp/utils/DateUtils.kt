// ABOUTME: Utility functions for date and time formatting
// ABOUTME: Provides consistent timestamp formatting across the mobile application

package com.dareapp.utils

import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

object DateUtils {
    private val userFriendlyFormat = DateTimeFormatter.ofPattern("dd-MM-yyyy 'at' HH:mm")

    /**
     * Formats a timestamp string to user-friendly format: "DD-MM-YYYY at HH:MM"
     * Handles various timestamp formats including ISO 8601
     */
    fun formatUserFriendly(timestamp: String): String {
        return try {
            // Parse using modern java.time API which handles ISO 8601 better
            val instant =
                when {
                    // ISO 8601 format (e.g., "2023-12-01T14:30:00.123Z" or "2023-12-01T14:30:00Z")
                    timestamp.contains("T") -> {
                        // Handle various ISO 8601 variations
                        val cleanTimestamp =
                            when {
                                timestamp.endsWith("Z") -> timestamp
                                timestamp.contains("+") -> timestamp.substringBefore("+") + "Z"
                                timestamp.contains("-") && timestamp.lastIndexOf("-") > 10 ->
                                    timestamp.substringBefore(timestamp.substring(10).substringAfter("-")) +
                                        "Z"
                                else -> timestamp + "Z"
                            }
                        Instant.parse(cleanTimestamp)
                    }
                    // Epoch timestamp (seconds or milliseconds)
                    timestamp.matches(Regex("\\d+")) -> {
                        val epochLong = timestamp.toLong()
                        // If it's likely seconds (less than a typical millisecond timestamp)
                        if (epochLong < 1_000_000_000_000L) {
                            Instant.ofEpochSecond(epochLong)
                        } else {
                            Instant.ofEpochMilli(epochLong)
                        }
                    }
                    else -> {
                        // Fallback: try to parse as various formats
                        return timestamp // Return original if we can't parse it
                    }
                }

            // Convert to local time and format
            val localDateTime = LocalDateTime.ofInstant(instant, ZoneId.systemDefault())
            localDateTime.format(userFriendlyFormat)
        } catch (e: Exception) {
            // If parsing fails, return original timestamp
            timestamp
        }
    }
}
