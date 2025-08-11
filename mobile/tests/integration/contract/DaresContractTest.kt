// ABOUTME: Contract tests for Dares API endpoints validating against OpenAPI spec
// ABOUTME: Ensures mobile app requests match backend API contract for dare operations
package com.dareapp.contract

import com.dareapp.data.dares.CreateDareRequest
import com.dareapp.data.dares.DareState
import com.dareapp.data.dares.UpdateDareRequest
import com.google.gson.Gson
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.junit.Before
import org.junit.Test
import java.util.UUID

class DaresContractTest {
    private val client = OkHttpClient()
    private val gson = Gson()
    private val baseUrl = "http://localhost:3000"

    private lateinit var testSessionId: String
    private lateinit var testDareId: String

    @Before
    fun setUp() {
        testSessionId = UUID.randomUUID().toString()
        testDareId = UUID.randomUUID().toString()
    }

    @Test
    fun `POST dares should match OpenAPI contract`() {
        val createRequest =
            CreateDareRequest(
                sessionId = testSessionId,
                title = "Test Dare",
                conditions = "Complete the test dare",
                points = 100,
                comments = null,
                state = null,
                isRepeatable = false,
            )

        val requestBody = gson.toJson(createRequest)
        val mediaType = "application/json".toMediaType()

        // Validate request against OpenAPI spec
        OpenApiTestUtils.validateRequestBody(
            method = "POST",
            path = "/dares",
            requestBody = requestBody,
            contentType = "application/json",
        )

        // Make actual request to validate response
        val deviceId = UUID.randomUUID().toString()
        val request =
            Request
                .Builder()
                .url("$baseUrl/dares")
                .post(requestBody.toRequestBody(mediaType))
                .addHeader("x-device-id", deviceId)
                .build()

        val response = client.newCall(request).execute()
        val responseBody = response.body?.string()

        // Validate response against OpenAPI spec
        OpenApiTestUtils.validateResponse(
            method = "POST",
            path = "/dares",
            statusCode = response.code,
            responseBody = responseBody,
            contentType = "application/json",
        )
    }

    @Test
    fun `GET dares should match OpenAPI contract`() {
        val request =
            Request
                .Builder()
                .url("$baseUrl/dares/session/$testSessionId")
                .build()

        val response = client.newCall(request).execute()
        val responseBody = response.body?.string()

        // Validate response against OpenAPI spec
        OpenApiTestUtils.validateResponse(
            method = "GET",
            path = "/dares/session/{sessionId}",
            statusCode = response.code,
            responseBody = responseBody,
            contentType = "application/json",
        )
    }

    @Test
    fun `PATCH dare state should match OpenAPI contract`() {
        val updateRequest =
            UpdateDareRequest(
                state = DareState.ACTIVE.name,
            )

        val requestBody = gson.toJson(updateRequest)
        val mediaType = "application/json".toMediaType()

        // Validate request against OpenAPI spec
        OpenApiTestUtils.validateRequestBody(
            method = "PATCH",
            path = "/dares/{id}",
            requestBody = requestBody,
            contentType = "application/json",
        )

        // Make actual request to validate response
        val deviceId = UUID.randomUUID().toString()
        val request =
            Request
                .Builder()
                .url("$baseUrl/dares/$testDareId")
                .patch(requestBody.toRequestBody(mediaType))
                .addHeader("x-device-id", deviceId)
                .build()

        val response = client.newCall(request).execute()
        val responseBody = response.body?.string()

        // Validate response against OpenAPI spec
        OpenApiTestUtils.validateResponse(
            method = "PATCH",
            path = "/dares/{id}",
            statusCode = response.code,
            responseBody = responseBody,
            contentType = "application/json",
        )
    }

    @Test
    fun `dare state enum values should match OpenAPI spec`() {
        val spec = OpenApiTestUtils.getOpenApiSpec()

        // Find DareState schema
        val dareStateSchema =
            spec.components?.schemas?.get("DareState")
                ?: error("DareState schema not found in OpenAPI spec")

        val allowedValues = OpenApiTestUtils.getEnumValues(dareStateSchema)

        // Validate each mobile enum value against OpenAPI spec
        for (mobileState in DareState.values()) {
            OpenApiTestUtils.validateEnumValue(
                enumValue = mobileState.name,
                allowedValues = allowedValues,
                fieldName = "DareState",
            )
        }

        // Ensure mobile has all values from backend
        for (backendValue in allowedValues) {
            try {
                DareState.valueOf(backendValue)
            } catch (e: IllegalArgumentException) {
                error("Backend DareState value '$backendValue' not found in mobile enum")
            }
        }
    }
}
