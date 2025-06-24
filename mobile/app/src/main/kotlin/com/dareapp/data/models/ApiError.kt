// ABOUTME: Data model for API error responses from backend
// ABOUTME: Maps backend error format to mobile-friendly error handling
package com.dareapp.data.models

import kotlinx.serialization.Serializable

@Serializable
data class ApiError(
    val statusCode: Int,
    val error: String,
    val message: String,
    val timestamp: String,
    val path: String,
    val errorCode: String? = null,
)

enum class ErrorType {
    // Network errors
    NO_INTERNET,
    TIMEOUT,
    SERVER_ERROR,

    // Authentication/Authorization
    UNAUTHORIZED,
    FORBIDDEN,

    // Business logic errors
    VALIDATION_ERROR,
    DARE_LIMIT_EXCEEDED,
    PROPOSED_DARE_LIMIT_EXCEEDED,
    PRIZE_LIMIT_EXCEEDED,
    PROPOSED_PRIZE_LIMIT_EXCEEDED,
    DUPLICATE_ENTRY,

    // Resource errors
    SESSION_NOT_FOUND,
    DEVICE_NOT_FOUND,
    DARE_NOT_FOUND,
    PRIZE_NOT_FOUND,

    // Generic
    UNKNOWN_ERROR,

    ;

    companion object {
        fun fromErrorCode(errorCode: String?): ErrorType =
            when (errorCode) {
                "UNAUTHORIZED" -> UNAUTHORIZED
                "FORBIDDEN" -> FORBIDDEN
                "VALIDATION_ERROR" -> VALIDATION_ERROR
                "DARE_LIMIT_EXCEEDED" -> DARE_LIMIT_EXCEEDED
                "PROPOSED_DARE_LIMIT_EXCEEDED" -> PROPOSED_DARE_LIMIT_EXCEEDED
                "PRIZE_LIMIT_EXCEEDED" -> PRIZE_LIMIT_EXCEEDED
                "PROPOSED_PRIZE_LIMIT_EXCEEDED" -> PROPOSED_PRIZE_LIMIT_EXCEEDED
                "DUPLICATE_ENTRY" -> DUPLICATE_ENTRY
                "SESSION_NOT_FOUND" -> SESSION_NOT_FOUND
                "DEVICE_NOT_FOUND" -> DEVICE_NOT_FOUND
                "DARE_NOT_FOUND" -> DARE_NOT_FOUND
                "PRIZE_NOT_FOUND" -> PRIZE_NOT_FOUND
                "INTERNAL_ERROR" -> SERVER_ERROR
                else -> UNKNOWN_ERROR
            }

        fun fromHttpStatus(statusCode: Int): ErrorType =
            when (statusCode) {
                401 -> UNAUTHORIZED
                403 -> FORBIDDEN
                404 -> DARE_NOT_FOUND // Generic not found
                500, 502, 503, 504 -> SERVER_ERROR
                else -> UNKNOWN_ERROR
            }
    }
}

data class AppError(
    val type: ErrorType,
    val title: String,
    val message: String,
    val actionText: String = "Retry",
    val canRetry: Boolean = true,
) {
    companion object {
        fun fromApiError(apiError: ApiError): AppError {
            val type =
                ErrorType.fromErrorCode(apiError.errorCode)
                    ?: ErrorType.fromHttpStatus(apiError.statusCode)

            return when (type) {
                ErrorType.NO_INTERNET ->
                    AppError(
                        type = type,
                        title = "No Internet Connection",
                        message = "Please check your internet connection and try again.",
                        actionText = "Retry",
                    )

                ErrorType.TIMEOUT ->
                    AppError(
                        type = type,
                        title = "Connection Timeout",
                        message = "The request took too long. Please try again.",
                        actionText = "Retry",
                    )

                ErrorType.SERVER_ERROR ->
                    AppError(
                        type = type,
                        title = "Server Error",
                        message = "Something went wrong on our end. Please try again later.",
                        actionText = "Retry",
                    )

                ErrorType.UNAUTHORIZED ->
                    AppError(
                        type = type,
                        title = "Session Expired",
                        message = "Your session has expired. Please restart the app and pair again.",
                        actionText = "Restart",
                        canRetry = false,
                    )

                ErrorType.SESSION_NOT_FOUND ->
                    AppError(
                        type = type,
                        title = "Session Not Found",
                        message = "The session could not be found. It may have expired or been deleted.",
                        actionText = "Re-pair",
                        canRetry = false,
                    )

                ErrorType.DARE_LIMIT_EXCEEDED ->
                    AppError(
                        type = type,
                        title = "Too Many Active Dares",
                        message = "You can have a maximum of 20 active dares. Complete or delete some first.",
                        actionText = "OK",
                        canRetry = false,
                    )

                ErrorType.PROPOSED_DARE_LIMIT_EXCEEDED ->
                    AppError(
                        type = type,
                        title = "Too Many Proposed Dares",
                        message = "You can have a maximum of 5 proposed dares at once.",
                        actionText = "OK",
                        canRetry = false,
                    )

                ErrorType.PRIZE_LIMIT_EXCEEDED ->
                    AppError(
                        type = type,
                        title = "Too Many Available Prizes",
                        message = "You can have a maximum of 20 available prizes.",
                        actionText = "OK",
                        canRetry = false,
                    )

                ErrorType.PROPOSED_PRIZE_LIMIT_EXCEEDED ->
                    AppError(
                        type = type,
                        title = "Too Many Proposed Prizes",
                        message = "You can have a maximum of 5 proposed prizes at once.",
                        actionText = "OK",
                        canRetry = false,
                    )

                else ->
                    AppError(
                        type = type,
                        title = "Something went wrong",
                        message = apiError.message.ifEmpty { "An unexpected error occurred. Please try again." },
                        actionText = "Retry",
                    )
            }
        }

        fun noInternet(): AppError =
            AppError(
                type = ErrorType.NO_INTERNET,
                title = "No Internet Connection",
                message = "Please check your internet connection and try again.",
                actionText = "Retry",
            )

        fun timeout(): AppError =
            AppError(
                type = ErrorType.TIMEOUT,
                title = "Connection Timeout",
                message = "The request took too long. Please try again.",
                actionText = "Retry",
            )
    }
}
