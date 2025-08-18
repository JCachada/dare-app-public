// ABOUTME: Avatar component for displaying and uploading device profile pictures
// ABOUTME: Shows circular avatar with fallback to initials, supports image picker for upload
package com.dareapp.ui.components

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dareapp.data.avatar.AvatarRepository
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun Avatar(
    deviceId: String,
    deviceFriendlyName: String? = null,
    size: Dp = 40.dp,
    clickable: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val avatarRepository = remember { AvatarRepository(context) }

    var avatarPath by remember { mutableStateOf<String?>(null) }
    var isUploading by remember { mutableStateOf(false) }

    // Load avatar path on component init
    LaunchedEffect(deviceId) {
        avatarPath = avatarRepository.getAvatarPath(deviceId)
    }

    val imagePickerLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.GetContent(),
        ) { uri: Uri? ->
            uri?.let {
                scope.launch {
                    isUploading = true
                    val result = avatarRepository.saveAvatar(deviceId, it)
                    if (result.isSuccess) {
                        avatarPath = result.getOrNull()
                    }
                    isUploading = false
                }
            }
        }

    Box(
        modifier =
            modifier
                .size(size)
                .clip(CircleShape)
                .border(
                    width = 2.dp,
                    color = MaterialTheme.colorScheme.outline,
                    shape = CircleShape,
                ).background(MaterialTheme.colorScheme.surfaceVariant)
                .let { if (clickable) it.clickable { imagePickerLauncher.launch("image/*") } else it },
        contentAlignment = Alignment.Center,
    ) {
        when {
            isUploading -> {
                // Show loading state
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Uploading...",
                    modifier = Modifier.size(size * 0.6f),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                )
            }
            avatarPath != null -> {
                // Show uploaded avatar
                val avatarFile = File(avatarPath!!)
                if (avatarFile.exists()) {
                    val bitmap = BitmapFactory.decodeFile(avatarPath)
                    if (bitmap != null) {
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = "Avatar for $deviceFriendlyName",
                            modifier = Modifier.size(size),
                            contentScale = ContentScale.Crop,
                        )
                    } else {
                        // Fallback if bitmap failed to load
                        AvatarFallback(deviceFriendlyName, size)
                    }
                } else {
                    // File doesn't exist, clear the path and show fallback
                    LaunchedEffect(Unit) {
                        avatarPath = null
                    }
                    AvatarFallback(deviceFriendlyName, size)
                }
            }
            else -> {
                // Show fallback (initials or default icon)
                AvatarFallback(deviceFriendlyName, size)
            }
        }
    }
}

@Composable
private fun AvatarFallback(
    deviceFriendlyName: String?,
    size: Dp,
) {
    if (deviceFriendlyName?.isNotBlank() == true) {
        // Show initials
        val initials =
            deviceFriendlyName
                .trim()
                .split("\\s+".toRegex())
                .take(2)
                .mapNotNull { it.firstOrNull()?.uppercase() }
                .joinToString("")

        Text(
            text = initials.take(2),
            fontSize = (size.value * 0.4f).sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    } else {
        // Show default person icon
        Icon(
            imageVector = Icons.Default.Person,
            contentDescription = "Default avatar",
            modifier = Modifier.size(size * 0.6f),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
