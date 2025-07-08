// ABOUTME: Contract tests for Sessions API endpoints validating against OpenAPI spec
// ABOUTME: Ensures mobile app requests match backend API contract for session operations
package com.dareapp.contract

import com.dareapp.data.common.DeviceRole
import com.dareapp.data.sessions.CreateSessionRequest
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
                role = DeviceRole.DARER,
                friendlyName = "Test Device",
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

    // Note: Join session functionality is handled by DevicesContractTest
    // since it uses POST /api/devices endpoint

    // Note: Current session and points endpoints would be tested here
    // if they existed in the backend API

    // Note: DeviceRole enum validation is handled by DevicesContractTest
}
