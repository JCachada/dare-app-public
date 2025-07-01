// ABOUTME: Retrofit API interface for notification operations
// ABOUTME: Provides endpoints for fetching, marking read, and managing notification preferences
package com.dareapp.data.notifications

import com.dareapp.data.notifications.Notification
import com.dareapp.data.notifications.NotificationPreference
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface NotificationsApi {
    @GET("notifications")
    suspend fun getNotifications(
        @Query("sessionId") sessionId: String,
        @Query("deviceId") deviceId: String,
    ): List<Notification>

    @PATCH("notifications/{id}/read")
    suspend fun markAsRead(
        @Path("id") notificationId: String,
        @Body request: MarkReadRequest,
    ): Notification

    @POST("notifications/mark-all-read")
    suspend fun markAllAsRead(
        @Body request: MarkAllReadRequest,
    ): SuccessResponse

    @GET("notifications/preferences")
    suspend fun getPreferences(
        @Query("deviceId") deviceId: String,
    ): List<NotificationPreference>

    @POST("notifications/preferences")
    suspend fun updatePreference(
        @Body request: UpdatePreferenceRequest,
    ): NotificationPreference
}

data class MarkReadRequest(
    val deviceId: String,
)

data class MarkAllReadRequest(
    val sessionId: String,
    val deviceId: String,
)

data class UpdatePreferenceRequest(
    val deviceId: String,
    val eventType: String,
    val pushEnabled: Boolean,
)

data class SuccessResponse(
    val success: Boolean,
)
