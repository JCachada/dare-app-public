// ABOUTME: Contract tests for Devices API endpoints validating against OpenAPI spec
// ABOUTME: Ensures mobile app requests match backend API contract for device/join session operations
package com.dareapp.contract

import com.dareapp.data.common.DeviceRole
import com.dareapp.data.sessions.CreateDeviceRequest
import com.google.gson.Gson
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.junit.Before
import org.junit.Test
import java.util.UUID

class DevicesContractTest {
    private val client = OkHttpClient()
    private val gson = Gson()
    private val baseUrl = "http://localhost:3000"

    private lateinit var testSessionId: String

    @Before
    fun setUp() {
        testSessionId = UUID.randomUUID().toString()
    }

    @Test
    fun `POST devices should match OpenAPI contract`() {
        val createDeviceRequest =
            CreateDeviceRequest(
                sessionId = testSessionId,
                role = DeviceRole.DOER,
                friendlyName = "Test Device",
            )

        val requestBody = gson.toJson(createDeviceRequest)
        val mediaType = "application/json".toMediaType()

        // Validate request against OpenAPI spec
        OpenApiTestUtils.validateRequestBody(
            method = "POST",
            path = "/api/devices",
            requestBody = requestBody,
            contentType = "application/json",
        )

        // Make actual request to validate response
        val request =
            Request
                .Builder()
                .url("$baseUrl/api/devices")
                .post(requestBody.toRequestBody(mediaType))
                .build()

        val response = client.newCall(request).execute()
        val responseBody = response.body?.string()

        // Validate response against OpenAPI spec
        OpenApiTestUtils.validateResponse(
            method = "POST",
            path = "/api/devices",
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
