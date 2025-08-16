// ABOUTME: Mock implementation of DaresRepository for testing
// ABOUTME: Returns predefined test data without making network calls
package com.dareapp.data.dares

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class MockDaresRepository : IDaresRepository {
    private val _dares = MutableStateFlow<List<Dare>>(emptyList())
    override val dares: StateFlow<List<Dare>> = _dares.asStateFlow()

    private val _dareAttempts = MutableStateFlow<List<DareAttempt>>(emptyList())
    override val dareAttempts: StateFlow<List<DareAttempt>> = _dareAttempts.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    override val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    override val error: StateFlow<String?> = _error.asStateFlow()

    override suspend fun loadDares(
        sessionId: String,
        state: DareState?,
    ) {
        try {
            _isLoading.value = true
            _error.value = null

            val testDares = createTestDares(sessionId, state)
            _dares.value = testDares
        } catch (e: Exception) {
            _error.value = "Failed to load dares: ${e.message}"
        } finally {
            _isLoading.value = false
        }
    }

    override suspend fun loadDareAttemptsBySession(
        sessionId: String,
        state: DareAttemptState?,
    ) {
        try {
            _isLoading.value = true
            _error.value = null

            // Return empty list for test mode - focus on testing dare UI interactions
            _dareAttempts.value = emptyList()
        } catch (e: Exception) {
            _error.value = "Failed to load dare attempts: ${e.message}"
        } finally {
            _isLoading.value = false
        }
    }

    override suspend fun createDare(
        sessionId: String,
        title: String,
        conditions: String,
        points: Int,
        comments: String?,
        deviceId: String,
        isRepeatable: Boolean,
    ): Result<Dare> =
        try {
            _isLoading.value = true
            _error.value = null

            val newDare =
                Dare(
                    id = "mock-dare-${System.currentTimeMillis()}",
                    sessionId = sessionId,
                    title = title,
                    conditions = conditions,
                    points = points,
                    state = DareState.PROPOSED,
                    proposerDeviceId = deviceId,
                    comments = comments,
                    pointsAwarded = false,
                    isRepeatable = isRepeatable,
                    createdAt = "2024-01-01T10:00:00Z",
                    updatedAt = "2024-01-01T10:00:00Z",
                )

            val currentDares = _dares.value.toMutableList()
            currentDares.add(0, newDare)
            _dares.value = currentDares

            Result.success(newDare)
        } catch (e: Exception) {
            _error.value = "Failed to create dare: ${e.message}"
            Result.failure(e)
        } finally {
            _isLoading.value = false
        }

    override suspend fun updateDare(
        dareId: String,
        title: String?,
        conditions: String?,
        points: Int?,
        comments: String?,
        state: DareState?,
        deviceId: String,
    ): Result<Dare> =
        try {
            _isLoading.value = true
            _error.value = null

            val currentDares = _dares.value.toMutableList()
            val index = currentDares.indexOfFirst { it.id == dareId }
            if (index != -1) {
                val existingDare = currentDares[index]
                val updatedDare =
                    existingDare.copy(
                        title = title ?: existingDare.title,
                        conditions = conditions ?: existingDare.conditions,
                        points = points ?: existingDare.points,
                        comments = comments ?: existingDare.comments,
                        state = state ?: existingDare.state,
                        updatedAt = "2024-01-01T10:00:00Z",
                    )
                currentDares[index] = updatedDare
                _dares.value = currentDares
                Result.success(updatedDare)
            } else {
                Result.failure(Exception("Dare not found"))
            }
        } catch (e: Exception) {
            _error.value = "Failed to update dare: ${e.message}"
            Result.failure(e)
        } finally {
            _isLoading.value = false
        }

    override suspend fun deleteDare(
        dareId: String,
        deviceId: String,
    ): Result<Unit> =
        try {
            _isLoading.value = true
            _error.value = null

            val currentDares = _dares.value.toMutableList()
            currentDares.removeAll { it.id == dareId }
            _dares.value = currentDares

            Result.success(Unit)
        } catch (e: Exception) {
            _error.value = "Failed to delete dare: ${e.message}"
            Result.failure(e)
        } finally {
            _isLoading.value = false
        }

    override suspend fun createDareAttempt(
        dareId: String,
        submissionNotes: String?,
        deviceId: String,
    ): Result<DareAttempt> =
        try {
            _isLoading.value = true
            _error.value = null

            val newAttempt =
                DareAttempt(
                    id = "mock-attempt-${System.currentTimeMillis()}",
                    dareId = dareId,
                    sessionId = "test-session",
                    deviceId = deviceId,
                    state = DareAttemptState.PENDING,
                    submissionNotes = submissionNotes,
                    reviewNotes = null,
                    createdAt = "2024-01-01T10:00:00Z",
                    updatedAt = "2024-01-01T10:00:00Z",
                )

            val currentAttempts = _dareAttempts.value.toMutableList()
            currentAttempts.add(0, newAttempt)
            _dareAttempts.value = currentAttempts

            Result.success(newAttempt)
        } catch (e: Exception) {
            _error.value = "Failed to create dare attempt: ${e.message}"
            Result.failure(e)
        } finally {
            _isLoading.value = false
        }

    override suspend fun reviewDareAttempt(
        attemptId: String,
        state: DareAttemptState,
        reviewNotes: String?,
        deviceId: String,
    ): Result<DareAttempt> =
        try {
            _isLoading.value = true
            _error.value = null

            val currentAttempts = _dareAttempts.value.toMutableList()
            val index = currentAttempts.indexOfFirst { it.id == attemptId }
            if (index != -1) {
                val existingAttempt = currentAttempts[index]
                val updatedAttempt =
                    existingAttempt.copy(
                        state = state,
                        reviewNotes = reviewNotes,
                        updatedAt = "2024-01-01T10:00:00Z",
                    )
                currentAttempts[index] = updatedAttempt
                _dareAttempts.value = currentAttempts
                Result.success(updatedAttempt)
            } else {
                Result.failure(Exception("Attempt not found"))
            }
        } catch (e: Exception) {
            _error.value = "Failed to review dare attempt: ${e.message}"
            Result.failure(e)
        } finally {
            _isLoading.value = false
        }

    override suspend fun loadDareAttemptsByDare(dareId: String): Result<List<DareAttempt>> =
        try {
            _isLoading.value = true
            _error.value = null

            val attempts = _dareAttempts.value.filter { it.dareId == dareId }
            Result.success(attempts)
        } catch (e: Exception) {
            _error.value = "Failed to load attempts for dare: ${e.message}"
            Result.failure(e)
        } finally {
            _isLoading.value = false
        }

    override fun clearError() {
        _error.value = null
    }

    private fun createTestDares(
        sessionId: String,
        state: DareState?,
    ): List<Dare> {
        val testDares =
            listOf(
                // Test PROPOSED dare for role-based UI testing
                Dare(
                    id = "test-proposed-dare-1",
                    sessionId = sessionId,
                    title = "Test Proposed Dare",
                    conditions = "Complete this test dare to verify UI behavior",
                    points = 50,
                    state = DareState.PROPOSED,
                    proposerDeviceId = "test-device",
                    comments = "Test dare for UI testing",
                    pointsAwarded = false,
                    isRepeatable = false,
                    createdAt = "2024-01-01T10:00:00Z",
                    updatedAt = "2024-01-01T10:00:00Z",
                ),
                // Test ACTIVE dare
                Dare(
                    id = "test-active-dare-1",
                    sessionId = sessionId,
                    title = "Test Active Dare",
                    conditions = "Complete this active dare",
                    points = 100,
                    state = DareState.ACTIVE,
                    proposerDeviceId = "test-device",
                    comments = null,
                    pointsAwarded = false,
                    isRepeatable = false,
                    createdAt = "2024-01-01T09:00:00Z",
                    updatedAt = "2024-01-01T09:00:00Z",
                ),
                // Test REPEATABLE ACTIVE dare
                Dare(
                    id = "test-repeatable-dare-1",
                    sessionId = sessionId,
                    title = "Test Repeatable Dare",
                    conditions = "Complete this repeatable dare multiple times",
                    points = 25,
                    state = DareState.ACTIVE,
                    proposerDeviceId = "test-device",
                    comments = "This can be done multiple times",
                    pointsAwarded = false,
                    isRepeatable = true,
                    createdAt = "2024-01-01T08:00:00Z",
                    updatedAt = "2024-01-01T08:00:00Z",
                ),
            )

        // Filter by state if specified
        return if (state != null) {
            testDares.filter { it.state == state }
        } else {
            testDares
        }
    }
}
