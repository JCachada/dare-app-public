// ABOUTME: Application configuration loaded from config.properties file
// ABOUTME: Provides easy access to backend URLs that can be changed before building
package com.dareapp

import android.content.Context
import java.util.Properties

object AppConfig {
    private var properties: Properties? = null

    // Test mode flag - set this to true during E2E tests
    var isTestMode: Boolean = false

    private fun loadProperties(context: Context): Properties {
        if (properties == null) {
            properties =
                Properties().apply {
                    try {
                        val inputStream = context.assets.open("config.properties")
                        load(inputStream)
                        inputStream.close()
                    } catch (e: Exception) {
                        // Fallback to default values if config file not found
                        setProperty("backend.base.url", "http://10.0.2.2:3000")
                        setProperty("backend.ws.url", "ws://10.0.2.2:3000")
                    }
                }
        }
        return properties!!
    }

    fun getBackendBaseUrl(context: Context): String {
        val baseUrl =
            if (isTestMode) {
                "http://localhost:3000" // Test mode URL (won't be used anyway)
            } else {
                loadProperties(context).getProperty("backend.base.url", "http://10.0.2.2:3000")
            }
        // Ensure trailing slash for Retrofit
        return if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
    }

    fun getBackendWebSocketUrl(context: Context): String =
        if (isTestMode) {
            "ws://localhost:3000" // Test mode URL (won't be used anyway)
        } else {
            loadProperties(context).getProperty("backend.ws.url", "ws://10.0.2.2:3000")
        }
}
