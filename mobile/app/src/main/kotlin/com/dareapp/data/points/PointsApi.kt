// ABOUTME: Retrofit API interface for points operations
// ABOUTME: Handles fetching current points and awarding points to completed dares
package com.dareapp.data.points

import com.dareapp.data.models.Points
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path

data class AwardPointsRequest(
    val sessionId: String,
    val dareId: String,
    val points: Int,
)

interface PointsApi {
    @GET("/api/v1/points/{sessionId}")
    suspend fun getCurrentPoints(
        @Path("sessionId") sessionId: String,
    ): Response<Points>

    @POST("/api/v1/points/award")
    suspend fun awardPoints(
        @Header("x-device-id") deviceId: String,
        @Body request: AwardPointsRequest,
    ): Response<Points>
}
