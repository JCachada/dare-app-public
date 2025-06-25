// ABOUTME: Repository for dares data management and API interactions
// ABOUTME: Handles caching, API calls, and business logic for dares
package com.dareapp.data.dares

import android.content.Context
import com.dareapp.AppConfig
import com.dareapp.data.models.Dare
import com.dareapp.data.models.DareState
import com.google.gson.GsonBuilder
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class DaresRepository(
    context: Context,
) {
    private val api: DaresApi

    private val _dares = MutableStateFlow<List<Dare>>(emptyList())
    val dares: StateFlow<List<Dare>> = _dares.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        val gson =
            GsonBuilder()
                .setDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
                .create()

        val retrofit =
            Retrofit
                .Builder()
                .baseUrl(AppConfig.getBackendBaseUrl(context))
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build()

        api = retrofit.create(DaresApi::class.java)
    }

    suspend fun loadDares(
        sessionId: String,
        state: DareState? = null,
    ) {
        try {
            _isLoading.value = true
            _error.value = null

            val stateParam = state?.name?.lowercase()
            val daresList = api.getDaresBySession(sessionId, stateParam)
            _dares.value = daresList
        } catch (e: Exception) {
            _error.value = "Failed to load dares: ${e.message}"
        } finally {
            _isLoading.value = false
        }
    }

    suspend fun createDare(
        sessionId: String,
        title: String,
        conditions: String,
        points: Int,
        comments: String?,
        deviceId: String,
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
                )

            val newDare = api.createDare(request, deviceId)

            // Update local list
            val currentDares = _dares.value.toMutableList()
            currentDares.add(0, newDare) // Add to beginning
            _dares.value = currentDares

            Result.success(newDare)
        } catch (e: Exception) {
            _error.value = "Failed to create dare: ${e.message}"
            Result.failure(e)
        } finally {
            _isLoading.value = false
        }

    suspend fun updateDare(
        dareId: String,
        title: String? = null,
        conditions: String? = null,
        points: Int? = null,
        comments: String? = null,
        state: DareState? = null,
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
                    state = state?.name?.lowercase(),
                )

            val updatedDare = api.updateDare(dareId, request, deviceId)

            // Update local list
            val currentDares = _dares.value.toMutableList()
            val index = currentDares.indexOfFirst { it.id == dareId }
            if (index != -1) {
                currentDares[index] = updatedDare
                _dares.value = currentDares
            }

            Result.success(updatedDare)
        } catch (e: Exception) {
            _error.value = "Failed to update dare: ${e.message}"
            Result.failure(e)
        } finally {
            _isLoading.value = false
        }

    suspend fun deleteDare(
        dareId: String,
        deviceId: String,
    ): Result<Unit> =
        try {
            _isLoading.value = true
            _error.value = null

            api.deleteDare(dareId, deviceId)

            // Update local list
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

    fun clearError() {
        _error.value = null
    }
}
