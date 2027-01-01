package com.example.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

object ImageStorageHelper {
    suspend fun copyPickerImageToInternal(context: Context, sourceUri: Uri): String? =
        withContext(Dispatchers.IO) {
            try {
                val imagesDir = File(context.applicationContext.filesDir, "workout_images")
                if (!imagesDir.exists()) imagesDir.mkdirs()
                val destFile = File(imagesDir, "wk_${UUID.randomUUID()}.jpg")
                context.contentResolver.openInputStream(sourceUri)?.use { input ->
                    FileOutputStream(destFile).use { output ->
                        input.copyTo(output)
                    }
                } ?: return@withContext null
                destFile.absolutePath
            } catch (_: Exception) {
                null
            }
        }

    fun encodeImageToDataUrl(imagePath: String?): String? {
        if (imagePath.isNullOrBlank()) return null
        val file = File(imagePath)
        if (!file.exists() || !file.isFile) return null
        return try {
            val rawBitmap = BitmapFactory.decodeFile(file.absolutePath) ?: return null
            val maxDim = 320
            val w = rawBitmap.width
            val h = rawBitmap.height
            val scaled = if (w > maxDim || h > maxDim) {
                val scale = maxDim.toFloat() / maxOf(w, h).toFloat()
                Bitmap.createScaledBitmap(
                    rawBitmap,
                    (w * scale).toInt().coerceAtLeast(1),
                    (h * scale).toInt().coerceAtLeast(1),
                    true
                )
            } else {
                rawBitmap
            }
            val out = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, 75, out)
            if (scaled !== rawBitmap) scaled.recycle()
            rawBitmap.recycle()
            val encoded = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
            "data:image/jpeg;base64,$encoded"
        } catch (_: Exception) {
            null
        }
    }

    fun saveBase64ImageToInternal(context: Context, dataUrlOrBase64: String?): String? {
        if (dataUrlOrBase64.isNullOrBlank()) return null
        return try {
            val cleanBase64 = dataUrlOrBase64.substringAfter("base64,", dataUrlOrBase64).trim()
            if (cleanBase64.isEmpty() || cleanBase64.length > 3_000_000) return null
            val bytes = Base64.decode(cleanBase64, Base64.DEFAULT)
            val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return null
            val imagesDir = File(context.applicationContext.filesDir, "workout_images")
            if (!imagesDir.exists()) imagesDir.mkdirs()
            val destFile = File(imagesDir, "wk_${UUID.randomUUID()}.jpg")
            FileOutputStream(destFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 82, out)
            }
            bitmap.recycle()
            destFile.absolutePath
        } catch (_: Exception) {
            null
        }
    }
}
