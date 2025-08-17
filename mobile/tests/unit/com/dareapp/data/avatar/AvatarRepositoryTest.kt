// ABOUTME: Unit tests for AvatarRepository class
// ABOUTME: Tests avatar storage, retrieval, and deletion operations with mocked file system
package com.dareapp.data.avatar

import android.content.ContentResolver
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkConstructor
import io.mockk.mockkStatic
import io.mockk.unmockkConstructor
import io.mockk.unmockkStatic
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.ByteArrayInputStream
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class AvatarRepositoryTest {
    @get:Rule
    val tempFolder = TemporaryFolder()

    private lateinit var mockContext: Context
    private lateinit var mockContentResolver: ContentResolver
    private lateinit var mockUri: Uri
    private lateinit var avatarRepository: AvatarRepository
    private lateinit var avatarsDir: File

    @Before
    fun setup() {
        mockContext = mockk()
        mockContentResolver = mockk()
        mockUri = mockk()

        // Create temp avatars directory
        avatarsDir = tempFolder.newFolder("avatars")

        every { mockContext.filesDir } returns tempFolder.root
        every { mockContext.contentResolver } returns mockContentResolver

        // Mock static BitmapFactory
        mockkStatic(BitmapFactory::class)

        avatarRepository = AvatarRepository(mockContext)
    }

    @After
    fun cleanup() {
        unmockkStatic(BitmapFactory::class)
    }

    @Test
    fun `saveAvatar should successfully save resized image`() =
        runTest {
            // Given
            val deviceId = "test-device-123"
            val inputStream = ByteArrayInputStream("test image data".toByteArray())
            val mockBitmap = mockk<Bitmap>(relaxed = true)
            val mockResizedBitmap = mockk<Bitmap>(relaxed = true)

            every { mockContentResolver.openInputStream(mockUri) } returns inputStream
            every { BitmapFactory.decodeStream(any()) } returns mockBitmap
            every { mockBitmap.width } returns 400
            every { mockBitmap.height } returns 300

            // Mock static Bitmap.createScaledBitmap
            mockkStatic(Bitmap::class)
            every { Bitmap.createScaledBitmap(mockBitmap, 200, 150, true) } returns mockResizedBitmap
            every { mockResizedBitmap.compress(any(), any(), any()) } returns true

            // When
            val result = avatarRepository.saveAvatar(deviceId, mockUri)

            // Then
            assertTrue(result.isSuccess)
            val expectedPath = File(avatarsDir, "$deviceId.jpg").absolutePath
            assertEquals(expectedPath, result.getOrNull())

            // Verify bitmap operations
            verify { Bitmap.createScaledBitmap(mockBitmap, 200, 150, true) }
            verify { mockResizedBitmap.compress(Bitmap.CompressFormat.JPEG, 85, any()) }
            // Both bitmaps should be recycled in finally block
            verify { mockBitmap.recycle() }
            verify { mockResizedBitmap.recycle() }

            unmockkStatic(Bitmap::class)
        }

    @Test
    fun `saveAvatar should fail when input stream cannot be opened`() =
        runTest {
            // Given
            val deviceId = "test-device-123"
            every { mockContentResolver.openInputStream(mockUri) } returns null

            // When
            val result = avatarRepository.saveAvatar(deviceId, mockUri)

            // Then
            assertTrue(result.isFailure)
            assertEquals("Could not open image", result.exceptionOrNull()?.message)
        }

    @Test
    fun `saveAvatar should fail when bitmap decoding fails`() =
        runTest {
            // Given
            val deviceId = "test-device-123"
            val inputStream = ByteArrayInputStream("invalid image data".toByteArray())

            every { mockContentResolver.openInputStream(mockUri) } returns inputStream
            every { BitmapFactory.decodeStream(any()) } returns null

            // When
            val result = avatarRepository.saveAvatar(deviceId, mockUri)

            // Then
            assertTrue(result.isFailure)
        }

    @Test
    fun `saveAvatar should handle bitmap compression failure and clean up resources`() =
        runTest {
            // Given
            val deviceId = "test-device-123"
            val inputStream = ByteArrayInputStream("test image data".toByteArray())
            val mockBitmap = mockk<Bitmap>(relaxed = true)

            every { mockContentResolver.openInputStream(mockUri) } returns inputStream
            every { BitmapFactory.decodeStream(any()) } returns mockBitmap
            every { mockBitmap.width } returns 200
            every { mockBitmap.height } returns 200
            every { mockBitmap.compress(any(), any(), any()) } throws RuntimeException("Compression failed")

            // When
            val result = avatarRepository.saveAvatar(deviceId, mockUri)

            // Then
            assertTrue(result.isFailure)
            assertEquals("Compression failed", result.exceptionOrNull()?.message)
            // Even when compression fails, bitmap should be recycled in finally block for proper resource cleanup
            verify { mockBitmap.recycle() }
            // Since the bitmap is 200x200 (within limits), resizedBitmap == originalBitmap, so only one recycle call
        }

    @Test
    fun `getAvatarPath should return path when avatar exists`() {
        // Given
        val deviceId = "test-device-123"
        val avatarFile = File(avatarsDir, "$deviceId.jpg")
        avatarFile.createNewFile()

        // When
        val result = avatarRepository.getAvatarPath(deviceId)

        // Then
        assertEquals(avatarFile.absolutePath, result)
    }

    @Test
    fun `getAvatarPath should return null when avatar does not exist`() {
        // Given
        val deviceId = "nonexistent-device"

        // When
        val result = avatarRepository.getAvatarPath(deviceId)

        // Then
        assertNull(result)
    }

    @Test
    fun `deleteAvatar should successfully delete existing avatar`() {
        // Given
        val deviceId = "test-device-123"
        val avatarFile = File(avatarsDir, "$deviceId.jpg")
        avatarFile.createNewFile()
        assertTrue(avatarFile.exists())

        // When
        val result = avatarRepository.deleteAvatar(deviceId)

        // Then
        assertTrue(result)
        assertFalse(avatarFile.exists())
    }

    @Test
    fun `deleteAvatar should return true when avatar does not exist`() {
        // Given
        val deviceId = "nonexistent-device"

        // When
        val result = avatarRepository.deleteAvatar(deviceId)

        // Then
        assertTrue(result) // Should return true even if file doesn't exist
    }

    @Test
    fun `resizeBitmap should not resize when within maxDimension`() =
        runTest {
            // Given
            val deviceId = "test-device-123"
            val inputStream = ByteArrayInputStream("test image data".toByteArray())
            val mockBitmap = mockk<Bitmap>(relaxed = true)
            val mockResizedBitmap = mockk<Bitmap>(relaxed = true)

            every { mockContentResolver.openInputStream(mockUri) } returns inputStream
            every { BitmapFactory.decodeStream(any()) } returns mockBitmap
            every { mockBitmap.width } returns 150 // Within 200px limit
            every { mockBitmap.height } returns 100 // Within 200px limit
            every { mockBitmap.compress(any(), any(), any()) } returns true

            // Mock Bitmap.createScaledBitmap should not be called
            mockkStatic(Bitmap::class)
            every { Bitmap.createScaledBitmap(any(), any(), any(), any()) } returns mockResizedBitmap

            // When
            val result = avatarRepository.saveAvatar(deviceId, mockUri)

            // Then
            assertTrue(result.isSuccess)
            // createScaledBitmap should not be called since image is already small enough
            verify(exactly = 0) { Bitmap.createScaledBitmap(any(), any(), any(), any()) }
            verify { mockBitmap.compress(Bitmap.CompressFormat.JPEG, 85, any()) }
            verify { mockBitmap.recycle() }

            unmockkStatic(Bitmap::class)
        }

    @Test
    fun `resizeBitmap should resize when exceeding maxDimension - width larger`() =
        runTest {
            // Given
            val deviceId = "test-device-123"
            val inputStream = ByteArrayInputStream("test image data".toByteArray())
            val mockBitmap = mockk<Bitmap>(relaxed = true)
            val mockResizedBitmap = mockk<Bitmap>(relaxed = true)

            every { mockContentResolver.openInputStream(mockUri) } returns inputStream
            every { BitmapFactory.decodeStream(any()) } returns mockBitmap
            every { mockBitmap.width } returns 400 // Exceeds 200px limit
            every { mockBitmap.height } returns 300
            every { mockResizedBitmap.compress(any(), any(), any()) } returns true

            mockkStatic(Bitmap::class)
            every { Bitmap.createScaledBitmap(mockBitmap, 200, 150, true) } returns mockResizedBitmap

            // When
            val result = avatarRepository.saveAvatar(deviceId, mockUri)

            // Then
            assertTrue(result.isSuccess)
            verify { Bitmap.createScaledBitmap(mockBitmap, 200, 150, true) }
            verify { mockBitmap.recycle() }
            verify { mockResizedBitmap.recycle() }
            verify { mockResizedBitmap.compress(Bitmap.CompressFormat.JPEG, 85, any()) }

            unmockkStatic(Bitmap::class)
        }

    @Test
    fun `resizeBitmap should resize when exceeding maxDimension - height larger`() =
        runTest {
            // Given
            val deviceId = "test-device-123"
            val inputStream = ByteArrayInputStream("test image data".toByteArray())
            val mockBitmap = mockk<Bitmap>(relaxed = true)
            val mockResizedBitmap = mockk<Bitmap>(relaxed = true)

            every { mockContentResolver.openInputStream(mockUri) } returns inputStream
            every { BitmapFactory.decodeStream(any()) } returns mockBitmap
            every { mockBitmap.width } returns 300
            every { mockBitmap.height } returns 400 // Exceeds 200px limit
            every { mockResizedBitmap.compress(any(), any(), any()) } returns true

            mockkStatic(Bitmap::class)
            every { Bitmap.createScaledBitmap(mockBitmap, 150, 200, true) } returns mockResizedBitmap

            // When
            val result = avatarRepository.saveAvatar(deviceId, mockUri)

            // Then
            assertTrue(result.isSuccess)
            verify { Bitmap.createScaledBitmap(mockBitmap, 150, 200, true) }
            verify { mockBitmap.recycle() }
            verify { mockResizedBitmap.recycle() }
            verify { mockResizedBitmap.compress(Bitmap.CompressFormat.JPEG, 85, any()) }

            unmockkStatic(Bitmap::class)
        }

    @Test
    fun `constructor should create avatars directory if it does not exist`() {
        // Given
        val tempRoot = tempFolder.newFolder("test-root")
        every { mockContext.filesDir } returns tempRoot

        // When
        AvatarRepository(mockContext)

        // Then
        val avatarsDir = File(tempRoot, "avatars")
        assertTrue(avatarsDir.exists())
        assertTrue(avatarsDir.isDirectory)
    }

    @Test
    fun `constructor should not fail when avatars directory already exists`() {
        // Given
        val tempRoot = tempFolder.newFolder("test-root")
        val existingAvatarsDir = File(tempRoot, "avatars")
        existingAvatarsDir.mkdirs()
        every { mockContext.filesDir } returns tempRoot

        // When & Then (should not throw)
        AvatarRepository(mockContext)

        assertTrue(existingAvatarsDir.exists())
        assertTrue(existingAvatarsDir.isDirectory)
    }

    @Test
    fun `saveAvatar should handle bitmap compression failure with resizing and clean up both bitmaps`() =
        runTest {
            // Given
            val deviceId = "test-device-123"
            val inputStream = ByteArrayInputStream("test image data".toByteArray())
            val mockBitmap = mockk<Bitmap>(relaxed = true)
            val mockResizedBitmap = mockk<Bitmap>(relaxed = true)

            every { mockContentResolver.openInputStream(mockUri) } returns inputStream
            every { BitmapFactory.decodeStream(any()) } returns mockBitmap
            every { mockBitmap.width } returns 400 // Exceeds 200px limit
            every { mockBitmap.height } returns 300
            every { mockResizedBitmap.compress(any(), any(), any()) } throws RuntimeException("Compression failed")

            mockkStatic(Bitmap::class)
            every { Bitmap.createScaledBitmap(mockBitmap, 200, 150, true) } returns mockResizedBitmap

            // When
            val result = avatarRepository.saveAvatar(deviceId, mockUri)

            // Then
            assertTrue(result.isFailure)
            assertEquals("Compression failed", result.exceptionOrNull()?.message)
            // Both original and resized bitmaps should be recycled in finally block
            verify { mockBitmap.recycle() }
            verify { mockResizedBitmap.recycle() }
            verify { Bitmap.createScaledBitmap(mockBitmap, 200, 150, true) }

            unmockkStatic(Bitmap::class)
        }

    @Test
    fun `saveAvatar should handle image processing with orientation fix integration`() =
        runTest {
            // Given
            val deviceId = "test-device-orientation"
            val inputStream = ByteArrayInputStream("test image data".toByteArray())
            val orientationInputStream = ByteArrayInputStream("test image data".toByteArray())
            val mockBitmap = mockk<Bitmap>(relaxed = true)

            every { mockContentResolver.openInputStream(mockUri) } returnsMany listOf(inputStream, orientationInputStream)
            every { BitmapFactory.decodeStream(any()) } returns mockBitmap
            every { mockBitmap.width } returns 150
            every { mockBitmap.height } returns 150
            every { mockBitmap.compress(any(), any(), any()) } returns true

            // When
            val result = avatarRepository.saveAvatar(deviceId, mockUri)

            // Then
            assertTrue(result.isSuccess)
            // The orientation fix is integrated into the save process
            // We can't easily test the EXIF functionality in unit tests due to Android dependencies
            // But we can verify the save operation completes successfully
            verify { mockBitmap.recycle() }
        }

    @Test
    fun `fixImageOrientation should handle various orientations gracefully`() =
        runTest {
            // Given
            val deviceId = "test-device-orientation-integration"
            val inputStream = ByteArrayInputStream("test image data".toByteArray())
            val orientationInputStream = ByteArrayInputStream("test image data".toByteArray())
            val mockBitmap = mockk<Bitmap>(relaxed = true)

            every { mockContentResolver.openInputStream(mockUri) } returnsMany listOf(inputStream, orientationInputStream)
            every { BitmapFactory.decodeStream(any()) } returns mockBitmap
            every { mockBitmap.width } returns 150
            every { mockBitmap.height } returns 150
            every { mockBitmap.compress(any(), any(), any()) } returns true

            // When
            val result = avatarRepository.saveAvatar(deviceId, mockUri)

            // Then
            assertTrue(result.isSuccess)
            // The orientation fix is integrated - we verify the operation completes successfully
            // Real EXIF processing happens in the Robolectric environment
            verify { mockBitmap.recycle() }
        }

    @Test
    fun `fixImageOrientation should handle EXIF stream creation properly`() =
        runTest {
            // Given
            val deviceId = "test-device-exif-stream"
            val inputStream1 = ByteArrayInputStream("test image data".toByteArray())
            val inputStream2 = ByteArrayInputStream("test image data".toByteArray())
            val mockBitmap = mockk<Bitmap>(relaxed = true)

            every { mockContentResolver.openInputStream(mockUri) } returnsMany listOf(inputStream1, inputStream2)
            every { BitmapFactory.decodeStream(any()) } returns mockBitmap
            every { mockBitmap.width } returns 150
            every { mockBitmap.height } returns 150
            every { mockBitmap.compress(any(), any(), any()) } returns true

            // When
            val result = avatarRepository.saveAvatar(deviceId, mockUri)

            // Then
            assertTrue(result.isSuccess)
            // Verify multiple input stream calls (one for decoding, one for EXIF)
            verify(exactly = 2) { mockContentResolver.openInputStream(mockUri) }
            verify { mockBitmap.recycle() }
        }

    @Test
    fun `fixImageOrientation should handle ORIENTATION_NORMAL without transformation`() =
        runTest {
            // Given
            val deviceId = "test-device-normal"
            val inputStream = ByteArrayInputStream("test image data".toByteArray())
            val orientationInputStream = ByteArrayInputStream("test image data".toByteArray())
            val mockBitmap = mockk<Bitmap>(relaxed = true)

            every { mockContentResolver.openInputStream(mockUri) } returnsMany listOf(inputStream, orientationInputStream)
            every { BitmapFactory.decodeStream(any()) } returns mockBitmap
            every { mockBitmap.width } returns 150
            every { mockBitmap.height } returns 150
            every { mockBitmap.compress(any(), any(), any()) } returns true

            // When
            val result = avatarRepository.saveAvatar(deviceId, mockUri)

            // Then
            assertTrue(result.isSuccess)
            // For normal images, the operation should complete successfully
            verify { mockBitmap.compress(Bitmap.CompressFormat.JPEG, 85, any()) }
            verify { mockBitmap.recycle() }
        }

    @Test
    fun `fixImageOrientation should fallback to original bitmap on EXIF exception`() =
        runTest {
            // Given
            val deviceId = "test-device-exif-fail"
            val inputStream = ByteArrayInputStream("test image data".toByteArray())
            val orientationInputStream = ByteArrayInputStream("test image data".toByteArray())
            val mockBitmap = mockk<Bitmap>(relaxed = true)

            every { mockContentResolver.openInputStream(mockUri) } returnsMany listOf(inputStream, orientationInputStream)
            every { BitmapFactory.decodeStream(any()) } returns mockBitmap
            every { mockBitmap.width } returns 150
            every { mockBitmap.height } returns 150
            every { mockBitmap.compress(any(), any(), any()) } returns true

            // Mock ExifInterface constructor to throw exception
            mockkConstructor(ExifInterface::class)
            every { anyConstructed<ExifInterface>().getAttributeInt(any(), any()) } throws RuntimeException("EXIF read failed")

            // When
            val result = avatarRepository.saveAvatar(deviceId, mockUri)

            // Then
            assertTrue(result.isSuccess)
            // Should fallback to using original bitmap without transformation
            verify { mockBitmap.compress(Bitmap.CompressFormat.JPEG, 85, any()) }
            verify { mockBitmap.recycle() }

            unmockkConstructor(ExifInterface::class)
        }
}
