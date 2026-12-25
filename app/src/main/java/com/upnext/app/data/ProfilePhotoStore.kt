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

            // 2. Apply EXIF orientation if present
            val rotation = resolver.openInputStream(uri)?.use { stream ->
                when (ExifInterface(stream).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                    ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                    ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                    ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                    else -> 0f
                }
            } ?: 0f

            val oriented = if (rotation != 0f) {
                val matrix = Matrix().apply { postRotate(rotation) }
                Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, matrix, true).also {
                    if (it !== raw) raw.recycle()
                }
            } else {
                raw
            }

            // 3. Center-crop square and scale cleanly to 512x512
            val sq = min(oriented.width, oriented.height)
            val left = (oriented.width - sq) / 2
            val top = (oriented.height - sq) / 2
            val cropped = Bitmap.createBitmap(oriented, left, top, sq, sq)
            if (cropped !== oriented) oriented.recycle()

            val scaled = if (sq != TARGET_SIZE) {
                Bitmap.createScaledBitmap(cropped, TARGET_SIZE, TARGET_SIZE, true).also {
                    if (it !== cropped) cropped.recycle()
                }
            } else {
                cropped
            }

            // 4. Delete old avatar files and write a fresh timestamped JPEG (busts Compose remember keys cleanly)
            clearAllFiles(context)
            val outFile = File(context.filesDir, "${FILE_PREFIX}${System.currentTimeMillis()}.jpg")
            FileOutputStream(outFile).use { out ->
                scaled.compress(Bitmap.CompressFormat.JPEG, 88, out)
            }
            scaled.recycle()
            outFile.absolutePath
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
