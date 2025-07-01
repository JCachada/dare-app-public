// ABOUTME: Repository for prizes data management and API interactions
// ABOUTME: Handles caching, API calls, and business logic for prizes
package com.dareapp.data.prizes

import android.content.Context
import com.dareapp.AppConfig
import com.dareapp.data.prizes.Prize
import com.dareapp.data.prizes.PrizeState
import com.google.gson.GsonBuilder
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class PrizesRepository(
    context: Context,
) {
    private val api: PrizesApi

    private val _prizes = MutableStateFlow<List<Prize>>(emptyList())
    val prizes: StateFlow<List<Prize>> = _prizes.asStateFlow()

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

        api = retrofit.create(PrizesApi::class.java)
    }

    suspend fun loadPrizes(
        sessionId: String,
        state: PrizeState? = null,
    ) {
        try {
            _isLoading.value = true
            _error.value = null

            val stateParam = state?.name?.lowercase()
            val prizesList = api.getPrizesBySession(sessionId, stateParam)
            _prizes.value = prizesList
        } catch (e: Exception) {
            _error.value = "Failed to load prizes: ${e.message}"
        } finally {
            _isLoading.value = false
        }
    }

    suspend fun createPrize(
        sessionId: String,
        name: String,
        description: String,
        cost: Int,
        comments: String?,
        deviceId: String,
    ): Result<Prize> =
        try {
            _isLoading.value = true
            _error.value = null

            val request =
                CreatePrizeRequest(
                    sessionId = sessionId,
                    name = name,
                    cost = cost,
                    comments = comments,
                    description = description,
                )

            val newPrize = api.createPrize(request, deviceId)

            // Update local list
            val currentPrizes = _prizes.value.toMutableList()
            currentPrizes.add(0, newPrize) // Add to beginning
            _prizes.value = currentPrizes

            Result.success(newPrize)
        } catch (e: Exception) {
            _error.value = "Failed to create prize: ${e.message}"
            Result.failure(e)
        } finally {
            _isLoading.value = false
        }

    suspend fun updatePrize(
        prizeId: String,
        name: String? = null,
        cost: Int? = null,
        comments: String? = null,
        state: PrizeState? = null,
        deviceId: String,
    ): Result<Prize> =
        try {
            _isLoading.value = true
            _error.value = null

            val request =
                UpdatePrizeRequest(
                    name = name,
                    cost = cost,
                    comments = comments,
                    state = state?.name?.lowercase(),
                )

            val updatedPrize = api.updatePrize(prizeId, request, deviceId)

            // Update local list
            val currentPrizes = _prizes.value.toMutableList()
            val index = currentPrizes.indexOfFirst { it.id == prizeId }
            if (index != -1) {
                currentPrizes[index] = updatedPrize
                _prizes.value = currentPrizes
            }

            Result.success(updatedPrize)
        } catch (e: Exception) {
            _error.value = "Failed to update prize: ${e.message}"
            Result.failure(e)
        } finally {
            _isLoading.value = false
        }

    suspend fun deletePrize(
        prizeId: String,
        deviceId: String,
    ): Result<Unit> =
        try {
            _isLoading.value = true
            _error.value = null

            api.deletePrize(prizeId, deviceId)

            // Update local list
            val currentPrizes = _prizes.value.toMutableList()
            currentPrizes.removeAll { it.id == prizeId }
            _prizes.value = currentPrizes

            Result.success(Unit)
        } catch (e: Exception) {
            _error.value = "Failed to delete prize: ${e.message}"
            Result.failure(e)
        } finally {
            _isLoading.value = false
        }

    fun clearError() {
        _error.value = null
    }
}
