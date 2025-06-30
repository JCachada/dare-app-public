// ABOUTME: Retrofit API interface for dares endpoints
// ABOUTME: Defines HTTP operations for creating, reading, updating, and deleting dares
package com.dareapp.data.dares

import com.dareapp.data.models.Dare
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

data class CreateDareRequest(
    val sessionId: String,
    val title: String,
    val conditions: String,
    val points: Int,
    val comments: String?,
    val state: String?,
)

data class UpdateDareRequest(
    val title: String? = null,
    val conditions: String? = null,
    val points: Int? = null,
    val comments: String? = null,
    val state: String? = null,
)

interface DaresApi {
    @POST("dares")
    suspend fun createDare(
        @Body request: CreateDareRequest,
        @Header("x-device-id") deviceId: String,
    ): Dare

    @GET("dares/session/{sessionId}")
    suspend fun getDaresBySession(
        @Path("sessionId") sessionId: String,
        @Query("state") state: String? = null,
    ): List<Dare>

    @GET("dares/{id}")
    suspend fun getDare(
        @Path("id") id: String,
    ): Dare

    @PATCH("dares/{id}")
    suspend fun updateDare(
        @Path("id") id: String,
        @Body request: UpdateDareRequest,
        @Header("x-device-id") deviceId: String,
    ): Dare

    @DELETE("dares/{id}")
    suspend fun deleteDare(
        @Path("id") id: String,
        @Header("x-device-id") deviceId: String,
    )
}
