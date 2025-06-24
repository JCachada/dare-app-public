// ABOUTME: Generic error screen for displaying various error states
// ABOUTME: Handles offline, server errors, validation errors with appropriate actions
package com.dareapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.dareapp.data.models.AppError
import com.dareapp.data.models.ErrorType

@Composable
fun ErrorScreen(
    error: AppError,
    onRetry: () -> Unit = {},
    onSecondaryAction: () -> Unit = {},
    secondaryActionText: String? = null,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier =
            modifier
                .fillMaxSize()
                .padding(32.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = getErrorIcon(error.type),
                contentDescription = error.title,
                modifier = Modifier.size(80.dp),
                tint = getErrorColor(error.type),
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = error.title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = error.message,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(32.dp))

            if (error.canRetry) {
                Button(
                    onClick = onRetry,
                ) {
                    Text(error.actionText)
                }
            } else {
                OutlinedButton(
                    onClick = onRetry,
                ) {
                    Text(error.actionText)
                }
            }

            if (secondaryActionText != null) {
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = onSecondaryAction,
                ) {
                    Text(secondaryActionText)
                }
            }
        }
    }
}

@Composable
private fun getErrorIcon(errorType: ErrorType): ImageVector =
    when (errorType) {
        ErrorType.NO_INTERNET,
        ErrorType.TIMEOUT,
        -> Icons.Default.Error

        ErrorType.UNAUTHORIZED,
        ErrorType.FORBIDDEN,
        ErrorType.SESSION_NOT_FOUND,
        ErrorType.DEVICE_NOT_FOUND,
        -> Icons.Default.Warning

        else -> Icons.Default.Error
    }

@Composable
private fun getErrorColor(errorType: ErrorType) =
    when (errorType) {
        ErrorType.NO_INTERNET,
        ErrorType.TIMEOUT,
        -> MaterialTheme.colorScheme.primary

        ErrorType.UNAUTHORIZED,
        ErrorType.FORBIDDEN,
        ErrorType.SESSION_NOT_FOUND,
        -> MaterialTheme.colorScheme.error

        ErrorType.DARE_LIMIT_EXCEEDED,
        ErrorType.PROPOSED_DARE_LIMIT_EXCEEDED,
        ErrorType.PRIZE_LIMIT_EXCEEDED,
        ErrorType.PROPOSED_PRIZE_LIMIT_EXCEEDED,
        -> MaterialTheme.colorScheme.tertiary

        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

@Composable
fun OfflineScreen(
    onRetry: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    ErrorScreen(
        error = AppError.noInternet(),
        onRetry = onRetry,
        modifier = modifier,
    )
}

@Composable
fun SessionExpiredScreen(
    onRestart: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    ErrorScreen(
        error =
            AppError(
                type = ErrorType.UNAUTHORIZED,
                title = "Session Expired",
                message = "Your session has expired. Please restart the app and pair again.",
                actionText = "Restart App",
                canRetry = false,
            ),
        onRetry = onRestart,
        modifier = modifier,
    )
}
