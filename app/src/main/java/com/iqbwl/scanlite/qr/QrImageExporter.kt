package com.iqbwl.scanlite.qr

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.annotation.RequiresApi
import androidx.core.content.FileProvider
import com.iqbwl.scanlite.util.DateTimeFormatterUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

object QrImageExporter {

    private const val EXPORT_SIZE_PX = 1024

    fun defaultFileName(timestampMillis: Long = System.currentTimeMillis()): String {
        return "ScanLite_QR_${DateTimeFormatterUtil.formatFileTimestamp(timestampMillis)}.png"
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    suspend fun saveToGallery(
        context: Context,
        payload: String
    ): Result<Uri> = withContext(Dispatchers.IO) {
        runCatching {
            val bitmap = QrCodeGenerator.generateBitmap(context, payload, sizePx = EXPORT_SIZE_PX)
            val fileName = defaultFileName()
            val resolver = context.contentResolver

            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/ScanLite")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }

            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: throw IOException("Failed to create MediaStore entry for QR image.")

            try {
                resolver.openOutputStream(uri)?.use { stream ->
                    if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)) {
                        throw IOException("Failed to encode QR PNG.")
                    }
                    stream.flush()
                } ?: throw IOException("Unable to open output stream for QR image.")

                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                uri
            } catch (e: Exception) {
                resolver.delete(uri, null, null)
                throw e
            } finally {
                bitmap.recycle()
            }
        }
    }

    suspend fun writeToUri(
        context: Context,
        uri: Uri,
        payload: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val bitmap = QrCodeGenerator.generateBitmap(context, payload, sizePx = EXPORT_SIZE_PX)
            try {
                context.contentResolver.openOutputStream(uri)?.use { stream ->
                    if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)) {
                        throw IOException("Failed to encode QR PNG.")
                    }
                    stream.flush()
                } ?: throw IOException("Unable to open output stream for destination PNG file.")
            } finally {
                bitmap.recycle()
            }
        }
    }

    suspend fun createShareablePngUri(
        context: Context,
        payload: String
    ): Result<Uri> = withContext(Dispatchers.IO) {
        runCatching {
            val bitmap = QrCodeGenerator.generateBitmap(context, payload, sizePx = EXPORT_SIZE_PX)
            try {
                val exportDir = File(context.cacheDir, "exports").apply {
                    if (!exists()) mkdirs()
                }
                val pngFile = File(exportDir, defaultFileName())
                FileOutputStream(pngFile).use { stream ->
                    if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)) {
                        throw IOException("Failed to encode shareable QR PNG.")
                    }
                    stream.flush()
                }

                FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    pngFile
                )
            } finally {
                bitmap.recycle()
            }
        }
    }
}
