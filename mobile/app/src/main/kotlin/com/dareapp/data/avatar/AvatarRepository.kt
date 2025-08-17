// ABOUTME: Repository for managing device avatar images stored locally
// ABOUTME: Handles upload, retrieval, and deletion of avatar images without server persistence
package com.dareapp.data.avatar

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class AvatarRepository(
    private val context: Context,
) {
    private val avatarsDir = File(context.filesDir, "avatars")

    init {
        // Ensure avatars directory exists
        if (!avatarsDir.exists()) {
            avatarsDir.mkdirs()
        }
    }

    /**
     * Save an avatar image from URI for a specific device
     */
    suspend fun saveAvatar(
        deviceId: String,
        imageUri: Uri,
    ): Result<String> =
        withContext(Dispatchers.IO) {
            var originalBitmap: Bitmap? = null
            var resizedBitmap: Bitmap? = null

            try {
                val inputStream =
                    context.contentResolver.openInputStream(imageUri)
                        ?: return@withContext Result.failure(Exception("Could not open image"))

                // Decode the image and fix orientation
                originalBitmap = BitmapFactory.decodeStream(inputStream)
                inputStream.close()

                // Fix orientation based on EXIF data (skip in test environment)
                val orientedBitmap =
                    try {
                        fixImageOrientation(originalBitmap, imageUri)
                    } catch (e: Exception) {
                        // If ExifInterface can't be initialized (e.g., in test environment), use original bitmap
                        originalBitmap
                    }

                if (orientedBitmap != originalBitmap) {
                    originalBitmap.recycle()
                    originalBitmap = orientedBitmap
                }

                resizedBitmap = resizeBitmap(originalBitmap, 200) // 200px max dimension
                val avatarFile = File(avatarsDir, "$deviceId.jpg")

                // Save the resized bitmap as JPEG
                FileOutputStream(avatarFile).use { out ->
                    resizedBitmap.compress(Bitmap.CompressFormat.JPEG, 85, out)
                }

                Result.success(avatarFile.absolutePath)
            } catch (e: Exception) {
                Result.failure(e)
            } finally {
                // Always clean up bitmap resources, even on failure
                originalBitmap?.recycle()
                // Only recycle resizedBitmap if it's different from originalBitmap
                if (resizedBitmap != null && resizedBitmap != originalBitmap) {
                    resizedBitmap.recycle()
                }
            }
        }

    /**
     * Get avatar file path for a device, or null if no avatar exists
     */
    fun getAvatarPath(deviceId: String): String? {
        val avatarFile = File(avatarsDir, "$deviceId.jpg")
        return if (avatarFile.exists()) avatarFile.absolutePath else null
    }

    /**
     * Delete avatar for a device
     */
    fun deleteAvatar(deviceId: String): Boolean {
        val avatarFile = File(avatarsDir, "$deviceId.jpg")
        return if (avatarFile.exists()) avatarFile.delete() else true
    }

    /**
     * Resize bitmap to fit within maxDimension while maintaining aspect ratio
     */
    private fun resizeBitmap(
        bitmap: Bitmap,
        maxDimension: Int,
    ): Bitmap {
        val width = bitmap.width
        val height = bitmap.height

        if (width <= maxDimension && height <= maxDimension) {
            return bitmap
        }

        val scale =
            if (width > height) {
                maxDimension.toFloat() / width
            } else {
                maxDimension.toFloat() / height
            }

        val newWidth = (width * scale).toInt()
        val newHeight = (height * scale).toInt()

        return Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true)
    }

    /**
     * Fix image orientation based on EXIF data
     */
    private fun fixImageOrientation(
        bitmap: Bitmap,
        imageUri: Uri,
    ): Bitmap {
        try {
            val inputStream =
                context.contentResolver.openInputStream(imageUri)
                    ?: return bitmap

            val exif = ExifInterface(inputStream)
            inputStream.close()

            val orientation =
                exif.getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL,
                )

            val matrix = Matrix()
            when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
                ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
                ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
                ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
                ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
                ExifInterface.ORIENTATION_TRANSPOSE -> {
                    matrix.postRotate(90f)
                    matrix.postScale(-1f, 1f)
                }
                ExifInterface.ORIENTATION_TRANSVERSE -> {
                    matrix.postRotate(-90f)
                    matrix.postScale(-1f, 1f)
                }
                else -> return bitmap // No rotation needed
            }

            return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        } catch (e: Exception) {
            // If we can't read EXIF data, return original bitmap
            return bitmap
        }
    }
}
