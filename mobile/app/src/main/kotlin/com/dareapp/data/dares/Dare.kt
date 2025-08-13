// ABOUTME: Data model for dare entities
// ABOUTME: Represents dare state, content, and metadata for mobile app
package com.dareapp.data.dares

import kotlinx.serialization.Serializable

@Serializable
data class Dare(
    val id: String,
    val sessionId: String,
    val title: String,
    val conditions: String,
    val points: Int,
    val state: DareState,
    val proposerDeviceId: String? = null,
    val comments: String? = null,
    val pointsAwarded: Boolean = false,
    val isRepeatable: Boolean = false,
    val createdAt: String,
    val updatedAt: String,
)

@Serializable
enum class DareState {
    PROPOSED,
    ACTIVE,
    IN_REVIEW,
    COMPLETED,
    REJECTED,
}
