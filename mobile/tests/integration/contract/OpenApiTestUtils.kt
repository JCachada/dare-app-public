// ABOUTME: OpenAPI contract testing utilities for validating mobile API requests
// ABOUTME: Fetches backend OpenAPI spec and validates mobile API calls against it
package com.dareapp.contract

import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.Operation
import io.swagger.v3.oas.models.PathItem
import io.swagger.v3.oas.models.media.Schema
import io.swagger.v3.parser.OpenAPIV3Parser
import okhttp3.OkHttpClient
import okhttp3.Request
import org.junit.Assert.fail
import java.io.IOException

/**
 * Utility class for OpenAPI contract testing
 */
object OpenApiTestUtils {
    private const val BASE_URL = "http://localhost:3000"
    private const val OPENAPI_URL = "$BASE_URL/api/openapi.json"

    private val client = OkHttpClient()
    private val gson = Gson()

    private var cachedSpec: OpenAPI? = null

    /**
     * Fetches the OpenAPI specification from the backend
     */
    fun getOpenApiSpec(): OpenAPI {
        if (cachedSpec != null) {
            return cachedSpec!!
        }

        val request =
            Request
                .Builder()
                .url(OPENAPI_URL)
                .build()

        val response = client.newCall(request).execute()
        if (!response.isSuccessful) {
            throw IOException("Failed to fetch OpenAPI spec: ${response.code}")
        }

        val specJson =
            response.body?.string()
                ?: throw IOException("Empty response from OpenAPI endpoint")

        val parser = OpenAPIV3Parser()
        val result = parser.readContents(specJson)

        if (result.openAPI == null) {
            throw IllegalStateException("Failed to parse OpenAPI spec: ${result.messages}")
        }

        cachedSpec = result.openAPI
        return cachedSpec!!
    }

    /**
     * Validates that a request body matches the expected schema
     */
    fun validateRequestBody(
        method: String,
        path: String,
        requestBody: String?,
        contentType: String = "application/json",
    ) {
        val spec = getOpenApiSpec()
        val pathItem = spec.paths[path]
        if (pathItem == null) {
            fail("Path $path not found in OpenAPI spec")
            return
        }

        val operation = getOperation(pathItem, method)
        if (operation == null) {
            fail("Method $method not found for path $path")
            return
        }

        val requestBodySpec = operation.requestBody
        if (requestBodySpec == null && requestBody != null) {
            fail("Request body provided but not expected for $method $path")
        }

        if (requestBodySpec != null && requestBody == null) {
            if (requestBodySpec.required == true) {
                fail("Request body required but not provided for $method $path")
            }
            return
        }

        if (requestBodySpec != null && requestBody != null) {
            val mediaType = requestBodySpec.content[contentType]
            if (mediaType == null) {
                fail("Content type $contentType not supported for $method $path")
                return
            }

            val schema = mediaType.schema
            if (schema == null) {
                fail("No schema defined for $method $path with content type $contentType")
                return
            }

            validateJsonAgainstSchema(requestBody, schema, spec)
        }
    }

    /**
     * Validates that a response matches the expected schema
     */
    fun validateResponse(
        method: String,
        path: String,
        statusCode: Int,
        responseBody: String?,
        contentType: String = "application/json",
    ) {
        val spec = getOpenApiSpec()
        val pathItem = spec.paths[path]
        if (pathItem == null) {
            fail("Path $path not found in OpenAPI spec")
            return
        }

        val operation = getOperation(pathItem, method)
        if (operation == null) {
            fail("Method $method not found for path $path")
            return
        }

        val responseSpec =
            operation.responses[statusCode.toString()]
                ?: operation.responses["default"]
        if (responseSpec == null) {
            fail("Response $statusCode not defined for $method $path")
            return
        }

        if (responseBody == null) {
            // Empty response is OK if no content is defined
            return
        }

        val mediaType = responseSpec.content?.get(contentType)
        if (mediaType == null) {
            // Response body provided but no schema defined - this is OK
            return
        }

        val schema = mediaType.schema
        if (schema != null) {
            validateJsonAgainstSchema(responseBody, schema, spec)
        }
    }

    /**
     * Validates enum values against the schema
     */
    fun validateEnumValue(
        enumValue: String,
        allowedValues: List<String>,
        fieldName: String,
    ) {
        if (!allowedValues.contains(enumValue)) {
            fail("Invalid enum value '$enumValue' for field '$fieldName'. Allowed values: $allowedValues")
        }
    }

    /**
     * Extracts enum values from schema
     */
    fun getEnumValues(schema: Schema<*>): List<String> = schema.enum?.map { it.toString() } ?: emptyList()

    private fun getOperation(
        pathItem: PathItem,
        method: String,
    ): Operation? =
        when (method.uppercase()) {
            "GET" -> pathItem.get
            "POST" -> pathItem.post
            "PUT" -> pathItem.put
            "PATCH" -> pathItem.patch
            "DELETE" -> pathItem.delete
            else -> null
        }

    private fun validateJsonAgainstSchema(
        json: String,
        schema: Schema<*>,
        spec: OpenAPI,
    ) {
        try {
            val jsonObject = JsonParser().parse(json)
            validateJsonElement(jsonObject, schema, spec, "root")
        } catch (e: Exception) {
            fail("Failed to validate JSON against schema: ${e.message}")
        }
    }

    private fun validateJsonElement(
        jsonElement: com.google.gson.JsonElement,
        schema: Schema<*>,
        spec: OpenAPI,
        path: String,
    ) {
        // Handle schema references
        val actualSchema =
            if (schema.`$ref` != null) {
                resolveSchemaRef(schema.`$ref`, spec)
            } else {
                schema
            }

        // Validate type
        when (actualSchema.type) {
            "object" -> {
                if (!jsonElement.isJsonObject) {
                    fail("Expected object at $path but got ${jsonElement.javaClass.simpleName}")
                }
                validateObjectProperties(jsonElement.asJsonObject, actualSchema, spec, path)
            }
            "array" -> {
                if (!jsonElement.isJsonArray) {
                    fail("Expected array at $path but got ${jsonElement.javaClass.simpleName}")
                }
                // Validate array items if schema is defined
                actualSchema.items?.let { itemSchema ->
                    jsonElement.asJsonArray.forEachIndexed { index, item ->
                        validateJsonElement(item, itemSchema, spec, "$path[$index]")
                    }
                }
            }
            "string" -> {
                if (!jsonElement.isJsonPrimitive || !jsonElement.asJsonPrimitive.isString) {
                    fail("Expected string at $path but got ${jsonElement.javaClass.simpleName}")
                }
                // Validate enum values
                if (actualSchema.enum != null) {
                    val value = jsonElement.asString
                    val allowedValues = actualSchema.enum.map { it.toString() }
                    validateEnumValue(value, allowedValues, path)
                }
            }
            "integer", "number" -> {
                if (!jsonElement.isJsonPrimitive || !jsonElement.asJsonPrimitive.isNumber) {
                    fail("Expected number at $path but got ${jsonElement.javaClass.simpleName}")
                }
            }
            "boolean" -> {
                if (!jsonElement.isJsonPrimitive || !jsonElement.asJsonPrimitive.isBoolean) {
                    fail("Expected boolean at $path but got ${jsonElement.javaClass.simpleName}")
                }
            }
        }
    }

    private fun validateObjectProperties(
        jsonObject: JsonObject,
        schema: Schema<*>,
        spec: OpenAPI,
        path: String,
    ) {
        val properties = schema.properties ?: return
        val required = schema.required ?: emptyList()

        // Check required properties
        for (requiredProp in required) {
            if (!jsonObject.has(requiredProp)) {
                fail("Required property '$requiredProp' missing at $path")
            }
        }

        // Validate each property
        for ((propName, propValue) in jsonObject.entrySet()) {
            val propSchema = properties[propName]
            if (propSchema != null) {
                validateJsonElement(propValue, propSchema, spec, "$path.$propName")
            }
        }
    }

    private fun resolveSchemaRef(
        ref: String,
        spec: OpenAPI,
    ): Schema<*> {
        // Handle $ref like "#/components/schemas/DareState"
        val refParts = ref.split("/")
        if (refParts.size >= 4 && refParts[1] == "components" && refParts[2] == "schemas") {
            val schemaName = refParts[3]
            return spec.components?.schemas?.get(schemaName)
                ?: throw IllegalArgumentException("Schema reference $ref not found")
        }
        throw IllegalArgumentException("Unsupported schema reference format: $ref")
    }
}
