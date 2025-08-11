// ABOUTME: Data model for dare attempt entities
// ABOUTME: Represents individual completion attempts for repeatable dares
package com.dareapp.data.dares

import kotlinx.serialization.Serializable

@Serializable
data class DareAttempt(
    val id: String,
    val dareId: String,
    val sessionId: String,
    val deviceId: String,
    val state: DareAttemptState,
    val submissionNotes: String? = null,
    val reviewNotes: String? = null,
    val createdAt: String,
    val updatedAt: String,
)

@Serializable
enum class DareAttemptState {
    PENDING,
    APPROVED,
    REJECTED,
}
