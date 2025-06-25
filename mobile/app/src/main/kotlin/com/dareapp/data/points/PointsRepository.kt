// ABOUTME: Repository for managing points state and API interactions
// ABOUTME: Handles points queries, awards, and reactive state management
package com.dareapp.data.points

import android.content.Context
import com.dareapp.AppConfig
import com.dareapp.data.models.Points
import com.google.gson.GsonBuilder
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class PointsRepository(
    context: Context,
) {
    private val pointsApi: PointsApi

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

        pointsApi = retrofit.create(PointsApi::class.java)
    }

    private val _points = MutableStateFlow<Points?>(null)
    val points: StateFlow<Points?> = _points.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    suspend fun loadPoints(sessionId: String) {
        _isLoading.value = true
        _error.value = null

        try {
            val response = pointsApi.getCurrentPoints(sessionId)
            if (response.isSuccessful) {
                _points.value = response.body()
            } else {
                _error.value = "Failed to load points: ${response.message()}"
            }
        } catch (e: Exception) {
            _error.value = e.message ?: "Failed to load points"
        } finally {
            _isLoading.value = false
        }
    }

    suspend fun awardPoints(
        deviceId: String,
        sessionId: String,
        dareId: String,
        points: Int,
    ) {
        _isLoading.value = true
        _error.value = null

        try {
            val request =
                AwardPointsRequest(
                    sessionId = sessionId,
                    dareId = dareId,
                    points = points,
                )
            val response = pointsApi.awardPoints(deviceId, request)
            if (response.isSuccessful) {
                _points.value = response.body()
            } else {
                _error.value = "Failed to award points: ${response.message()}"
            }
        } catch (e: Exception) {
            _error.value = e.message ?: "Failed to award points"
        } finally {
            _isLoading.value = false
        }
    }

    fun clearError() {
        _error.value = null
    }
}
