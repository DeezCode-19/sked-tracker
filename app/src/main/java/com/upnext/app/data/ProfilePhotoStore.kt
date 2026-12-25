package com.upnext.app.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.min

/**
 * Safely imports, center-crops, rotates (EXIF), and stores the user's profile picture
 * locally inside app-private storage (no external storage permissions needed).
 */
object ProfilePhotoStore {
    private const val TARGET_SIZE = 512
    private const val FILE_PREFIX = "profile_avatar_"

    suspend fun saveFromUri(context: Context, uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val resolver = context.contentResolver

            // 1. Inspect dimensions first to avoid OOM on high-megapixel phone photos
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@runCatching null

            var sample = 1
            val minSide = min(bounds.outWidth, bounds.outHeight)
            while (minSide / (sample * 2) >= TARGET_SIZE) {
                sample *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
            val raw = resolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, decodeOpts)
            } ?: return@runCatching null

            var oriented: Bitmap? = null
            var cropped: Bitmap? = null
            var scaled: Bitmap? = null
            try {
                // 2. Apply EXIF orientation if present
                val rotation = runCatching {
                    resolver.openInputStream(uri)?.use { stream ->
                        when (ExifInterface(stream).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                            else -> 0f
                        }
                    } ?: 0f
                }.getOrDefault(0f)

                val orientedBitmap = if (rotation != 0f) {
                    val matrix = Matrix().apply { postRotate(rotation) }
                    Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, matrix, true)
                } else {
                    raw
                }
                oriented = orientedBitmap
                if (orientedBitmap !== raw && !raw.isRecycled) raw.recycle()

                // 3. Center-crop square and scale cleanly to 512x512
                val sq = min(orientedBitmap.width, orientedBitmap.height)
                val left = (orientedBitmap.width - sq) / 2
                val top = (orientedBitmap.height - sq) / 2
                val croppedBitmap = Bitmap.createBitmap(orientedBitmap, left, top, sq, sq)
                cropped = croppedBitmap
                if (croppedBitmap !== orientedBitmap && !orientedBitmap.isRecycled) orientedBitmap.recycle()

                val scaledBitmap = if (sq != TARGET_SIZE) {
                    Bitmap.createScaledBitmap(croppedBitmap, TARGET_SIZE, TARGET_SIZE, true)
                } else {
                    croppedBitmap
                }
                scaled = scaledBitmap
                if (scaledBitmap !== croppedBitmap && !croppedBitmap.isRecycled) croppedBitmap.recycle()

                // 4. Delete old avatar files and write a fresh timestamped JPEG (busts Compose remember keys cleanly)
                clearAllFiles(context)
                val outFile = File(context.filesDir, "${FILE_PREFIX}${System.currentTimeMillis()}.jpg")
                FileOutputStream(outFile).use { out ->
                    scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 88, out)
                }
                outFile.absolutePath
            } finally {
                if (scaled != null && !scaled.isRecycled) scaled.recycle()
                if (cropped != null && !cropped.isRecycled) cropped.recycle()
                if (oriented != null && !oriented.isRecycled) oriented.recycle()
                if (!raw.isRecycled) raw.recycle()
            }
        }.getOrNull()
    }

    fun loadBitmap(path: String): Bitmap? {
        if (path.isBlank()) return null
        val file = File(path)
        if (!file.exists()) return null
        return runCatching { BitmapFactory.decodeFile(file.absolutePath) }.getOrNull()
    }

    fun clearAllFiles(context: Context) {
        context.filesDir.listFiles()?.forEach { file ->
            if (file.name.startsWith(FILE_PREFIX)) {
                runCatching { file.delete() }
            }
        }
    }
}
