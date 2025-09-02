// ABOUTME: Repository for dares data management and API interactions
// ABOUTME: Handles caching, API calls, and business logic for dares
package com.dareapp.data.dares

import android.content.Context
import android.util.Log
import com.dareapp.AppConfig
import com.dareapp.data.dares.Dare
import com.dareapp.data.dares.DareState
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

class DaresRepository(
    private val context: Context,
) : IDaresRepository {
    private val gson = Gson()
    private val backendUrl = AppConfig.getBackendBaseUrl(context).removeSuffix("/")

    private val _dares = MutableStateFlow<List<Dare>>(emptyList())
    override val dares: StateFlow<List<Dare>> = _dares.asStateFlow()

    private val _dareAttempts = MutableStateFlow<List<DareAttempt>>(emptyList())
    override val dareAttempts: StateFlow<List<DareAttempt>> = _dareAttempts.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    override val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    override val error: StateFlow<String?> = _error.asStateFlow()

    init {
        Log.d("DaresRepository", "Initializing with backend URL: $backendUrl")
    }

    override suspend fun loadDares(
        sessionId: String,
        state: DareState?,
    ) {
        try {
            _isLoading.value = true
            _error.value = null

            val daresList = getDaresBySessionHttp(sessionId, state)
            _dares.value = daresList
        } catch (e: Exception) {
            _error.value = "Failed to load dares: ${e.message}"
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

            val request =
                CreateDareRequest(
                    sessionId = sessionId,
                    title = title,
                    conditions = conditions,
                    points = points,
                    comments = comments,
                    isRepeatable = isRepeatable,
                )

            val newDare = createDareHttp(request, deviceId)

            // Refresh data from backend - single source of truth
            loadDares(sessionId)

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

            val request =
                UpdateDareRequest(
                    title = title,
                    conditions = conditions,
                    points = points,
                    comments = comments,
                    state = state?.name,
                )

            val updatedDare = updateDareHttp(dareId, request, deviceId)

            // Refresh data from backend - single source of truth
            // We need sessionId to refresh, let's get it from the updated dare
            loadDares(updatedDare.sessionId)

            Result.success(updatedDare)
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

            // Get the dare first to get sessionId for refresh
            val currentDare = _dares.value.find { it.id == dareId }
            deleteDareHttp(dareId, deviceId)

            // Refresh data from backend - single source of truth
            currentDare?.let { loadDares(it.sessionId) }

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

            val request =
                CreateDareAttemptRequest(
                    dareId = dareId,
                    submissionNotes = submissionNotes,
                )

            val newAttempt = createDareAttemptHttp(request, deviceId)

            // Refresh data from backend - single source of truth
            loadDareAttemptsBySession(newAttempt.sessionId)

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

            val request =
                ReviewDareAttemptRequest(
                    state = state.name,
                    reviewNotes = reviewNotes,
                )

            val updatedAttempt = reviewDareAttemptHttp(attemptId, request, deviceId)

            // Refresh data from backend - single source of truth
            loadDareAttemptsBySession(updatedAttempt.sessionId)

            Result.success(updatedAttempt)
        } catch (e: Exception) {
            _error.value = "Failed to review dare attempt: ${e.message}"
            Result.failure(e)
        } finally {
            _isLoading.value = false
        }

    override suspend fun loadDareAttemptsBySession(
        sessionId: String,
        state: DareAttemptState?,
    ) {
        try {
            _isLoading.value = true
            _error.value = null

            val attemptsList = getDareAttemptsBySessionHttp(sessionId, state)
            _dareAttempts.value = attemptsList
        } catch (e: Exception) {
            _error.value = "Failed to load dare attempts: ${e.message}"
        } finally {
            _isLoading.value = false
        }
    }

    override suspend fun loadDareAttemptsByDare(dareId: String): Result<List<DareAttempt>> =
        try {
            _isLoading.value = true
            _error.value = null

            val attemptsList = getDareAttemptsByDareHttp(dareId)
            Result.success(attemptsList)
        } catch (e: Exception) {
            _error.value = "Failed to load attempts for dare: ${e.message}"
            Result.failure(e)
        } finally {
            _isLoading.value = false
        }

    override fun clearError() {
        _error.value = null
    }

    private suspend fun getDaresBySessionHttp(
        sessionId: String,
        state: DareState?,
    ): List<Dare> =
        withContext(Dispatchers.IO) {
            val urlString =
                if (state != null) {
                    "$backendUrl/dares/session/$sessionId?state=${state.name.lowercase()}"
                } else {
                    "$backendUrl/dares/session/$sessionId"
                }
            val url = URL(urlString)
            val connection = url.openConnection() as HttpURLConnection

            try {
                Log.d("DaresRepository", "Making HTTP GET request to: $url")

                connection.requestMethod = "GET"
                connection.setRequestProperty("Accept", "application/json")
                connection.connectTimeout = 30000
                connection.readTimeout = 30000

                val responseCode = connection.responseCode
                Log.d("DaresRepository", "Response code: $responseCode")

                if (responseCode == HttpURLConnection.HTTP_OK) {
                    val responseText = connection.inputStream.bufferedReader().use { it.readText() }
                    Log.d("DaresRepository", "Response: $responseText")
                    val daresArray = gson.fromJson(responseText, Array<Dare>::class.java)
                    daresArray.toList()
                } else {
                    val errorText = connection.errorStream?.bufferedReader()?.use { it.readText() } ?: "Unknown error"
                    throw Exception("HTTP $responseCode: $errorText")
                }
            } finally {
                connection.disconnect()
            }
        }

    private suspend fun createDareHttp(
        request: CreateDareRequest,
        deviceId: String,
    ): Dare =
        withContext(Dispatchers.IO) {
            val url = URL("$backendUrl/dares")
            val connection = url.openConnection() as HttpURLConnection

            try {
                Log.d("DaresRepository", "Making HTTP POST request to: $url")

                connection.requestMethod = "POST"
                connection.setRequestProperty("Content-Type", "application/json")
                connection.setRequestProperty("Accept", "application/json")
                connection.setRequestProperty("x-device-id", deviceId)
                connection.doOutput = true
                connection.connectTimeout = 30000
                connection.readTimeout = 30000

                val requestBody = gson.toJson(request)
                Log.d("DaresRepository", "Request body: $requestBody")

                OutputStreamWriter(connection.outputStream).use { writer ->
                    writer.write(requestBody)
                    writer.flush()
                }

                val responseCode = connection.responseCode
                Log.d("DaresRepository", "Response code: $responseCode")

                if (responseCode == HttpURLConnection.HTTP_CREATED) {
                    val responseText = connection.inputStream.bufferedReader().use { it.readText() }
                    Log.d("DaresRepository", "Response: $responseText")
                    gson.fromJson(responseText, Dare::class.java)
                } else {
                    val errorText = connection.errorStream?.bufferedReader()?.use { it.readText() } ?: "Unknown error"
                    throw Exception("HTTP $responseCode: $errorText")
                }
            } finally {
                connection.disconnect()
            }
        }

    private suspend fun updateDareHttp(
        dareId: String,
        request: UpdateDareRequest,
        deviceId: String,
    ): Dare =
        withContext(Dispatchers.IO) {
            val url = URL("$backendUrl/dares/$dareId")
            val connection = url.openConnection() as HttpURLConnection

            try {
                Log.d("DaresRepository", "Making HTTP PATCH request to: $url")

                connection.requestMethod = "PATCH"
                connection.setRequestProperty("Content-Type", "application/json")
                connection.setRequestProperty("Accept", "application/json")
                connection.setRequestProperty("x-device-id", deviceId)
                connection.doOutput = true
                connection.connectTimeout = 30000
                connection.readTimeout = 30000

                val requestBody = gson.toJson(request)
                Log.d("DaresRepository", "Request body: $requestBody")

                OutputStreamWriter(connection.outputStream).use { writer ->
                    writer.write(requestBody)
                    writer.flush()
                }

                val responseCode = connection.responseCode
                Log.d("DaresRepository", "Response code: $responseCode")

                if (responseCode == HttpURLConnection.HTTP_OK) {
                    val responseText = connection.inputStream.bufferedReader().use { it.readText() }
                    Log.d("DaresRepository", "Response: $responseText")
                    gson.fromJson(responseText, Dare::class.java)
                } else {
                    val errorText = connection.errorStream?.bufferedReader()?.use { it.readText() } ?: "Unknown error"
                    throw Exception("HTTP $responseCode: $errorText")
                }
            } finally {
                connection.disconnect()
            }
        }

    private suspend fun deleteDareHttp(
        dareId: String,
        deviceId: String,
    ) = withContext(Dispatchers.IO) {
        val url = URL("$backendUrl/dares/$dareId")
        val connection = url.openConnection() as HttpURLConnection

        try {
            Log.d("DaresRepository", "Making HTTP DELETE request to: $url")

            connection.requestMethod = "DELETE"
            connection.setRequestProperty("x-device-id", deviceId)
            connection.connectTimeout = 30000
            connection.readTimeout = 30000

            val responseCode = connection.responseCode
            Log.d("DaresRepository", "Response code: $responseCode")

            if (responseCode != HttpURLConnection.HTTP_OK && responseCode != HttpURLConnection.HTTP_NO_CONTENT) {
                val errorText = connection.errorStream?.bufferedReader()?.use { it.readText() } ?: "Unknown error"
                throw Exception("HTTP $responseCode: $errorText")
            }
        } finally {
            connection.disconnect()
        }
    }

    private suspend fun createDareAttemptHttp(
        request: CreateDareAttemptRequest,
        deviceId: String,
    ): DareAttempt =
        withContext(Dispatchers.IO) {
            val url = URL("$backendUrl/dares/attempts")
            val connection = url.openConnection() as HttpURLConnection

            try {
                Log.d("DaresRepository", "Making HTTP POST request to: $url")

                connection.requestMethod = "POST"
                connection.setRequestProperty("Content-Type", "application/json")
                connection.setRequestProperty("Accept", "application/json")
                connection.setRequestProperty("x-device-id", deviceId)
                connection.doOutput = true
                connection.connectTimeout = 30000
                connection.readTimeout = 30000

                val requestBody = gson.toJson(request)
                Log.d("DaresRepository", "Request body: $requestBody")

                OutputStreamWriter(connection.outputStream).use { writer ->
                    writer.write(requestBody)
                    writer.flush()
                }

                val responseCode = connection.responseCode
                Log.d("DaresRepository", "Response code: $responseCode")

                if (responseCode == HttpURLConnection.HTTP_CREATED) {
                    val responseText = connection.inputStream.bufferedReader().use { it.readText() }
                    Log.d("DaresRepository", "Response: $responseText")
                    gson.fromJson(responseText, DareAttempt::class.java)
                } else {
                    val errorText = connection.errorStream?.bufferedReader()?.use { it.readText() } ?: "Unknown error"
                    throw Exception("HTTP $responseCode: $errorText")
                }
            } finally {
                connection.disconnect()
            }
        }

    private suspend fun reviewDareAttemptHttp(
        attemptId: String,
        request: ReviewDareAttemptRequest,
        deviceId: String,
    ): DareAttempt =
        withContext(Dispatchers.IO) {
            val url = URL("$backendUrl/dares/attempts/$attemptId/review")
            val connection = url.openConnection() as HttpURLConnection

            try {
                Log.d("DaresRepository", "Making HTTP PATCH request to: $url")

                connection.requestMethod = "PATCH"
                connection.setRequestProperty("Content-Type", "application/json")
                connection.setRequestProperty("Accept", "application/json")
                connection.setRequestProperty("x-device-id", deviceId)
                connection.doOutput = true
                connection.connectTimeout = 30000
                connection.readTimeout = 30000

                val requestBody = gson.toJson(request)
                Log.d("DaresRepository", "Request body: $requestBody")

                OutputStreamWriter(connection.outputStream).use { writer ->
                    writer.write(requestBody)
                    writer.flush()
                }

                val responseCode = connection.responseCode
                Log.d("DaresRepository", "Response code: $responseCode")

                if (responseCode == HttpURLConnection.HTTP_OK) {
                    val responseText = connection.inputStream.bufferedReader().use { it.readText() }
                    Log.d("DaresRepository", "Response: $responseText")
                    gson.fromJson(responseText, DareAttempt::class.java)
                } else {
                    val errorText = connection.errorStream?.bufferedReader()?.use { it.readText() } ?: "Unknown error"
                    throw Exception("HTTP $responseCode: $errorText")
                }
            } finally {
                connection.disconnect()
            }
        }

    private suspend fun getDareAttemptsBySessionHttp(
        sessionId: String,
        state: DareAttemptState?,
    ): List<DareAttempt> =
        withContext(Dispatchers.IO) {
            val urlString =
                if (state != null) {
                    "$backendUrl/dares/attempts/session/$sessionId?state=${state.name}"
                } else {
                    "$backendUrl/dares/attempts/session/$sessionId"
                }
            val url = URL(urlString)
            val connection = url.openConnection() as HttpURLConnection

            try {
                Log.d("DaresRepository", "Making HTTP GET request to: $url")

                connection.requestMethod = "GET"
                connection.setRequestProperty("Accept", "application/json")
                connection.connectTimeout = 30000
                connection.readTimeout = 30000

                val responseCode = connection.responseCode
                Log.d("DaresRepository", "Response code: $responseCode")

                if (responseCode == HttpURLConnection.HTTP_OK) {
                    val responseText = connection.inputStream.bufferedReader().use { it.readText() }
                    Log.d("DaresRepository", "Response: $responseText")
                    val attemptsArray = gson.fromJson(responseText, Array<DareAttempt>::class.java)
                    attemptsArray.toList()
                } else {
                    val errorText = connection.errorStream?.bufferedReader()?.use { it.readText() } ?: "Unknown error"
                    throw Exception("HTTP $responseCode: $errorText")
                }
            } finally {
                connection.disconnect()
            }
        }

    private suspend fun getDareAttemptsByDareHttp(dareId: String): List<DareAttempt> =
        withContext(Dispatchers.IO) {
            val url = URL("$backendUrl/dares/$dareId/attempts")
            val connection = url.openConnection() as HttpURLConnection

            try {
                Log.d("DaresRepository", "Making HTTP GET request to: $url")

                connection.requestMethod = "GET"
                connection.setRequestProperty("Accept", "application/json")
                connection.connectTimeout = 30000
                connection.readTimeout = 30000

                val responseCode = connection.responseCode
                Log.d("DaresRepository", "Response code: $responseCode")

                if (responseCode == HttpURLConnection.HTTP_OK) {
                    val responseText = connection.inputStream.bufferedReader().use { it.readText() }
                    Log.d("DaresRepository", "Response: $responseText")
                    val attemptsArray = gson.fromJson(responseText, Array<DareAttempt>::class.java)
                    attemptsArray.toList()
                } else {
                    val errorText = connection.errorStream?.bufferedReader()?.use { it.readText() } ?: "Unknown error"
                    throw Exception("HTTP $responseCode: $errorText")
                }
            } finally {
                connection.disconnect()
            }
        }
}
