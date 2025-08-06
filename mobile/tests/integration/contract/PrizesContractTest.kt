// ABOUTME: Contract tests for Prizes API endpoints validating against OpenAPI spec
// ABOUTME: Ensures mobile app requests match backend API contract for prize operations
package com.dareapp.contract

import com.dareapp.data.prizes.CreatePrizeRequest
import com.dareapp.data.prizes.PrizeState
import com.dareapp.data.prizes.UpdatePrizeRequest
import com.google.gson.Gson
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.junit.Before
import org.junit.Test
import java.util.UUID

class PrizesContractTest {
    private val client = OkHttpClient()
    private val gson = Gson()
    private val baseUrl = "http://localhost:3000"

    private lateinit var testSessionId: String
    private lateinit var testPrizeId: String

    @Before
    fun setUp() {
        testSessionId = UUID.randomUUID().toString()
        testPrizeId = UUID.randomUUID().toString()
    }

    @Test
    fun `POST prizes should match OpenAPI contract`() {
        val createRequest =
            CreatePrizeRequest(
                sessionId = testSessionId,
                name = "Test Prize",
                cost = 50,
                comments = null,
                description = "A test prize for contract validation",
            )

        val requestBody = gson.toJson(createRequest)
        val mediaType = "application/json".toMediaType()

        // Validate request against OpenAPI spec
        OpenApiTestUtils.validateRequestBody(
            method = "POST",
            path = "/prizes",
            requestBody = requestBody,
            contentType = "application/json",
        )

        // Make actual request to validate response
        val deviceId = UUID.randomUUID().toString()
        val request =
            Request
                .Builder()
                .url("$baseUrl/prizes")
                .post(requestBody.toRequestBody(mediaType))
                .addHeader("x-device-id", deviceId)
                .build()

        val response = client.newCall(request).execute()
        val responseBody = response.body?.string()

        // Validate response against OpenAPI spec
        OpenApiTestUtils.validateResponse(
            method = "POST",
            path = "/prizes",
            statusCode = response.code,
            responseBody = responseBody,
            contentType = "application/json",
        )
    }

    @Test
    fun `GET prizes should match OpenAPI contract`() {
        val request =
            Request
                .Builder()
                .url("$baseUrl/prizes/session/$testSessionId")
                .build()

        val response = client.newCall(request).execute()
        val responseBody = response.body?.string()

        // Validate response against OpenAPI spec
        OpenApiTestUtils.validateResponse(
            method = "GET",
            path = "/prizes/session/{sessionId}",
            statusCode = response.code,
            responseBody = responseBody,
            contentType = "application/json",
        )
    }

    @Test
    fun `PATCH prize state should match OpenAPI contract`() {
        val updateRequest =
            UpdatePrizeRequest(
                state = PrizeState.REDEEMED.name,
            )

        val requestBody = gson.toJson(updateRequest)
        val mediaType = "application/json".toMediaType()

        // Validate request against OpenAPI spec
        OpenApiTestUtils.validateRequestBody(
            method = "PATCH",
            path = "/prizes/{id}",
            requestBody = requestBody,
            contentType = "application/json",
        )

        // Make actual request to validate response
        val deviceId = UUID.randomUUID().toString()
        val request =
            Request
                .Builder()
                .url("$baseUrl/prizes/$testPrizeId")
                .patch(requestBody.toRequestBody(mediaType))
                .addHeader("x-device-id", deviceId)
                .build()

        val response = client.newCall(request).execute()
        val responseBody = response.body?.string()

        // Validate response against OpenAPI spec
        OpenApiTestUtils.validateResponse(
            method = "PATCH",
            path = "/prizes/{id}",
            statusCode = response.code,
            responseBody = responseBody,
            contentType = "application/json",
        )
    }

    @Test
    fun `prize state enum values should match OpenAPI spec`() {
        val spec = OpenApiTestUtils.getOpenApiSpec()

        // Find PrizeState schema
        val prizeStateSchema =
            spec.components?.schemas?.get("PrizeState")
                ?: error("PrizeState schema not found in OpenAPI spec")

        val allowedValues = OpenApiTestUtils.getEnumValues(prizeStateSchema)

        // Validate each mobile enum value against OpenAPI spec
        for (mobileState in PrizeState.values()) {
            OpenApiTestUtils.validateEnumValue(
                enumValue = mobileState.name,
                allowedValues = allowedValues,
                fieldName = "PrizeState",
            )
        }

        // Ensure mobile has all values from backend
        for (backendValue in allowedValues) {
            try {
                PrizeState.valueOf(backendValue)
            } catch (e: IllegalArgumentException) {
                error("Backend PrizeState value '$backendValue' not found in mobile enum")
            }
        }
    }
}
