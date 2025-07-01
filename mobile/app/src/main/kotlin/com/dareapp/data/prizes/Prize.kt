// ABOUTME: Data model for prize entities
// ABOUTME: Represents prize state, content, and metadata for mobile app
package com.dareapp.data.prizes

import kotlinx.serialization.Serializable

@Serializable
data class Prize(
    val id: String,
    val sessionId: String,
    val name: String,
    val description: String,
    val cost: Int,
    val state: PrizeState,
    val proposerDeviceId: String? = null,
    val awardedToDeviceId: String? = null,
    val comments: String? = null,
    val createdAt: String,
    val updatedAt: String,
)

@Serializable
enum class PrizeState {
    PROPOSED,
    AVAILABLE,
    REDEEMED,
    REJECTED,
}
