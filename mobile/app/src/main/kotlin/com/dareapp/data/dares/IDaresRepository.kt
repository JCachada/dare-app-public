// ABOUTME: Interface defining contract for dares data management
// ABOUTME: Allows different implementations (HTTP, mock, cached) for flexible testing and deployment
package com.dareapp.data.dares

import kotlinx.coroutines.flow.StateFlow

interface IDaresRepository {
    val dares: StateFlow<List<Dare>>
    val dareAttempts: StateFlow<List<DareAttempt>>
    val isLoading: StateFlow<Boolean>
    val error: StateFlow<String?>

    suspend fun loadDares(
        sessionId: String,
        state: DareState? = null,
    )

    suspend fun loadDareAttemptsBySession(
        sessionId: String,
        state: DareAttemptState? = null,
    )

    suspend fun createDare(
        sessionId: String,
        title: String,
        conditions: String,
        points: Int,
        comments: String?,
        deviceId: String,
        isRepeatable: Boolean = false,
    ): Result<Dare>

    suspend fun updateDare(
        dareId: String,
        title: String? = null,
        conditions: String? = null,
        points: Int? = null,
        comments: String? = null,
        state: DareState? = null,
        deviceId: String,
    ): Result<Dare>

    suspend fun deleteDare(
        dareId: String,
        deviceId: String,
    ): Result<Unit>

    suspend fun createDareAttempt(
        dareId: String,
        submissionNotes: String?,
        deviceId: String,
    ): Result<DareAttempt>

    suspend fun reviewDareAttempt(
        attemptId: String,
        state: DareAttemptState,
        reviewNotes: String?,
        deviceId: String,
    ): Result<DareAttempt>

    suspend fun loadDareAttemptsByDare(dareId: String): Result<List<DareAttempt>>

    fun clearError()
}
