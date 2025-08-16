// ABOUTME: Factory for creating appropriate DaresRepository implementation
// ABOUTME: Returns mock repository for tests, HTTP repository for production
package com.dareapp.data.dares

import android.content.Context
import com.dareapp.AppConfig

object DaresRepositoryFactory {
    fun create(context: Context): IDaresRepository =
        if (AppConfig.isTestMode) {
            MockDaresRepository()
        } else {
            DaresRepository(context)
        }
}
