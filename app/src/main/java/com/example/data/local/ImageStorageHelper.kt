package com.example.data.local

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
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
}
