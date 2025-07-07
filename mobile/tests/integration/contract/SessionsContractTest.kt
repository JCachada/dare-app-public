// ABOUTME: Contract tests for Sessions API endpoints validating against OpenAPI spec
// ABOUTME: Ensures mobile app requests match backend API contract for session operations
package com.dareapp.contract

import com.dareapp.data.devices.DeviceRole
import com.dareapp.data.sessions.CreateSessionRequest
import com.dareapp.data.sessions.JoinSessionRequest
import com.google.gson.Gson
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.junit.Before
import org.junit.Test
import java.util.UUID

class SessionsContractTest {
    private val client = OkHttpClient()
    private val gson = Gson()
    private val baseUrl = "http://localhost:3000"

    private lateinit var testSessionId: String

    @Before
    fun setUp() {
        testSessionId = UUID.randomUUID().toString()
    }

    @Test
    fun `POST sessions should match OpenAPI contract`() {
        val createRequest =
            CreateSessionRequest(
                deviceName = "Test Device",
                role = DeviceRole.DARER,
            )

        val requestBody = gson.toJson(createRequest)
        val mediaType = "application/json".toMediaType()

        // Validate request against OpenAPI spec
        OpenApiTestUtils.validateRequestBody(
            method = "POST",
            path = "/api/sessions",
            requestBody = requestBody,
            contentType = "application/json",
        )

        // Make actual request to validate response
        val request =
            Request
                .Builder()
                .url("$baseUrl/api/sessions")
                .post(requestBody.toRequestBody(mediaType))
                .build()

        val response = client.newCall(request).execute()
        val responseBody = response.body?.string()

        // Validate response against OpenAPI spec
        OpenApiTestUtils.validateResponse(
            method = "POST",
            path = "/api/sessions",
            statusCode = response.code,
            responseBody = responseBody,
            contentType = "application/json",
        )
    }

    @Test
    fun `POST sessions join should match OpenAPI contract`() {
        val joinRequest =
            JoinSessionRequest(
                sessionId = testSessionId,
                deviceName = "Test Device",
                role = DeviceRole.DOER,
            )

        val requestBody = gson.toJson(joinRequest)
        val mediaType = "application/json".toMediaType()

        // Validate request against OpenAPI spec
        OpenApiTestUtils.validateRequestBody(
            method = "POST",
            path = "/api/sessions/join",
            requestBody = requestBody,
            contentType = "application/json",
        )

        // Make actual request to validate response
        val request =
            Request
                .Builder()
                .url("$baseUrl/api/sessions/join")
                .post(requestBody.toRequestBody(mediaType))
                .build()

        val response = client.newCall(request).execute()
        val responseBody = response.body?.string()

        // Validate response against OpenAPI spec
        OpenApiTestUtils.validateResponse(
            method = "POST",
            path = "/api/sessions/join",
            statusCode = response.code,
            responseBody = responseBody,
            contentType = "application/json",
        )
    }

    @Test
    fun `GET sessions current should match OpenAPI contract`() {
        val request =
            Request
                .Builder()
                .url("$baseUrl/api/sessions/current")
                .addHeader("Session-ID", testSessionId)
                .build()

        val response = client.newCall(request).execute()
        val responseBody = response.body?.string()

        // Validate response against OpenAPI spec
        OpenApiTestUtils.validateResponse(
            method = "GET",
            path = "/api/sessions/current",
            statusCode = response.code,
            responseBody = responseBody,
            contentType = "application/json",
        )
    }

    @Test
    fun `GET sessions points should match OpenAPI contract`() {
        val request =
            Request
                .Builder()
                .url("$baseUrl/api/sessions/points")
                .addHeader("Session-ID", testSessionId)
                .addHeader("Device-ID", UUID.randomUUID().toString())
                .build()

        val response = client.newCall(request).execute()
        val responseBody = response.body?.string()

        // Validate response against OpenAPI spec
        OpenApiTestUtils.validateResponse(
            method = "GET",
            path = "/api/sessions/points",
            statusCode = response.code,
            responseBody = responseBody,
            contentType = "application/json",
        )
    }

    @Test
    fun `device role enum values should match OpenAPI spec`() {
        val spec = OpenApiTestUtils.getOpenApiSpec()

        // Find DeviceRole schema
        val deviceRoleSchema =
            spec.components?.schemas?.get("DeviceRole")
                ?: error("DeviceRole schema not found in OpenAPI spec")

        val allowedValues = OpenApiTestUtils.getEnumValues(deviceRoleSchema)

        // Validate each mobile enum value against OpenAPI spec
        for (mobileRole in DeviceRole.values()) {
            OpenApiTestUtils.validateEnumValue(
                enumValue = mobileRole.name,
                allowedValues = allowedValues,
                fieldName = "DeviceRole",
            )
        }

        // Ensure mobile has all values from backend
        for (backendValue in allowedValues) {
            try {
                DeviceRole.valueOf(backendValue)
            } catch (e: IllegalArgumentException) {
                error("Backend DeviceRole value '$backendValue' not found in mobile enum")
            }
        }
    }
}
