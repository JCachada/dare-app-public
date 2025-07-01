// ABOUTME: Repository for managing notification preferences with API backend
// ABOUTME: Handles fetching and updating user notification settings

package com.dareapp.data.notifications

import android.content.Context
import android.util.Log
import com.dareapp.AppConfig
import com.dareapp.data.notifications.NotificationPreference
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class NotificationPreferenceRepository(
    private val context: Context,
) {
    private val api: NotificationsApi by lazy {
        Retrofit
            .Builder()
            .baseUrl(AppConfig.getBackendBaseUrl(context))
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(NotificationsApi::class.java)
    }

    private val _preferences = MutableStateFlow<List<NotificationPreference>>(emptyList())
    val preferences: StateFlow<List<NotificationPreference>> = _preferences.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    suspend fun loadPreferences(deviceId: String) {
        _isLoading.value = true
        _error.value = null

        try {
            if (AppConfig.isTestMode) {
                // In test mode, provide default preferences
                val defaultPreferences =
                    listOf(
                        NotificationPreference("1", deviceId, "dare.proposed", false),
                        NotificationPreference("2", deviceId, "dare.approved", false),
                        NotificationPreference("3", deviceId, "dare.completed", false),
                        NotificationPreference("4", deviceId, "prize.proposed", false),
                        NotificationPreference("5", deviceId, "prize.approved", false),
                        NotificationPreference("6", deviceId, "points.awarded", false),
                    )
                _preferences.value = defaultPreferences
            } else {
                val result =
                    withContext(Dispatchers.IO) {
                        api.getPreferences(deviceId)
                    }
                _preferences.value = result
                Log.d("NotificationPreferenceRepository", "Loaded ${result.size} preferences")
            }
        } catch (e: Exception) {
            Log.e("NotificationPreferenceRepository", "Failed to load preferences", e)
            _error.value = e.message ?: "Failed to load notification preferences"
            // Provide fallback default preferences
            _preferences.value = getDefaultPreferences()
        } finally {
            _isLoading.value = false
        }
    }

    suspend fun updatePreference(
        deviceId: String,
        eventType: String,
        enabled: Boolean,
    ) {
        _isLoading.value = true
        _error.value = null

        try {
            if (AppConfig.isTestMode) {
                // In test mode, just update the local state
                val currentPreferences = _preferences.value.toMutableList()
                val index = currentPreferences.indexOfFirst { it.eventType == eventType }
                if (index >= 0) {
                    currentPreferences[index] = currentPreferences[index].copy(pushEnabled = enabled)
                } else {
                    currentPreferences.add(NotificationPreference("new", deviceId, eventType, enabled))
                }
                _preferences.value = currentPreferences
            } else {
                val request = UpdatePreferenceRequest(deviceId, eventType, enabled)
                val result =
                    withContext(Dispatchers.IO) {
                        api.updatePreference(request)
                    }

                // Update local state with the result
                val currentPreferences = _preferences.value.toMutableList()
                val index = currentPreferences.indexOfFirst { it.eventType == eventType }
                if (index >= 0) {
                    currentPreferences[index] = result
                } else {
                    currentPreferences.add(result)
                }
                _preferences.value = currentPreferences
                Log.d("NotificationPreferenceRepository", "Updated preference: $eventType = $enabled")
            }
        } catch (e: Exception) {
            Log.e("NotificationPreferenceRepository", "Failed to update preference", e)
            _error.value = e.message ?: "Failed to update notification preference"
        } finally {
            _isLoading.value = false
        }
    }

    private fun getDefaultPreferences(): List<NotificationPreference> =
        listOf(
            NotificationPreference("1", "", "dare.proposed", false),
            NotificationPreference("2", "", "dare.approved", false),
            NotificationPreference("3", "", "dare.completed", false),
            NotificationPreference("4", "", "prize.proposed", false),
            NotificationPreference("5", "", "prize.approved", false),
            NotificationPreference("6", "", "points.awarded", false),
        )
}
