// ABOUTME: Handles persistence of session state using SharedPreferences
// ABOUTME: Saves and loads session data for automatic restoration on app restart
package com.dareapp.data.sessions

import android.content.Context
import android.content.SharedPreferences
import com.dareapp.data.models.DeviceRole

class SessionPersistence(
    context: Context,
) {
    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREFS_NAME = "session_preferences"
        private const val KEY_SESSION_ID = "session_id"
        private const val KEY_DEVICE_ID = "device_id"
        private const val KEY_ROLE = "role"
        private const val KEY_FRIENDLY_NAME = "friendly_name"
    }

    fun saveSession(sessionState: SessionState) {
        sharedPreferences.edit().apply {
            putString(KEY_SESSION_ID, sessionState.sessionId)
            putString(KEY_DEVICE_ID, sessionState.deviceId)
            putString(KEY_ROLE, sessionState.role?.name)
            putString(KEY_FRIENDLY_NAME, sessionState.friendlyName)
            apply()
        }
    }

    fun loadSession(): SessionState? {
        val sessionId = sharedPreferences.getString(KEY_SESSION_ID, null)
        val deviceId = sharedPreferences.getString(KEY_DEVICE_ID, null)
        val roleString = sharedPreferences.getString(KEY_ROLE, null)
        val friendlyName = sharedPreferences.getString(KEY_FRIENDLY_NAME, null)

        return if (sessionId != null && deviceId != null && roleString != null) {
            try {
                val role = DeviceRole.valueOf(roleString)
                SessionState(
                    sessionId = sessionId,
                    deviceId = deviceId,
                    role = role,
                    friendlyName = friendlyName,
                )
            } catch (e: IllegalArgumentException) {
                null
            }
        } else {
            null
        }
    }

    fun clearSession() {
        sharedPreferences.edit().apply {
            remove(KEY_SESSION_ID)
            remove(KEY_DEVICE_ID)
            remove(KEY_ROLE)
            remove(KEY_FRIENDLY_NAME)
            apply()
        }
    }

    fun hasSession(): Boolean =
        sharedPreferences.contains(KEY_SESSION_ID) &&
            sharedPreferences.contains(KEY_DEVICE_ID) &&
            sharedPreferences.contains(KEY_ROLE)
}
