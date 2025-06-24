// ABOUTME: Data model for points tracking
// ABOUTME: Represents current point total for a session
package com.dareapp.data.models

import kotlinx.serialization.Serializable

@Serializable
data class Points(
    val sessionId: String,
    val currentTotal: Int,
)
