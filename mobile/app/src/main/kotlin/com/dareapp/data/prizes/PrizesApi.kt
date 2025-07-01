// ABOUTME: Retrofit API interface for prizes endpoints
// ABOUTME: Defines HTTP operations for creating, reading, updating, and deleting prizes
package com.dareapp.data.prizes

import com.dareapp.data.prizes.Prize
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

data class CreatePrizeRequest(
    val sessionId: String,
    val name: String,
    val cost: Int,
    val comments: String?,
    val description: String?,
)

data class UpdatePrizeRequest(
    val name: String? = null,
    val cost: Int? = null,
    val comments: String? = null,
    val state: String? = null,
)

interface PrizesApi {
    @POST("prizes")
    suspend fun createPrize(
        @Body request: CreatePrizeRequest,
        @Header("x-device-id") deviceId: String,
    ): Prize

    @GET("prizes/session/{sessionId}")
    suspend fun getPrizesBySession(
        @Path("sessionId") sessionId: String,
        @Query("state") state: String? = null,
    ): List<Prize>

    @GET("prizes/{id}")
    suspend fun getPrize(
        @Path("id") id: String,
    ): Prize

    @PATCH("prizes/{id}")
    suspend fun updatePrize(
        @Path("id") id: String,
        @Body request: UpdatePrizeRequest,
        @Header("x-device-id") deviceId: String,
    ): Prize

    @DELETE("prizes/{id}")
    suspend fun deletePrize(
        @Path("id") id: String,
        @Header("x-device-id") deviceId: String,
    )
}
