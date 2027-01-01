package com.iqbwl.scanlite.scanner

import android.content.Context
import android.net.Uri
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

object GalleryBarcodeScanner {

    suspend fun scanFromUri(
        context: Context,
        imageUri: Uri
    ): Result<DetectedBarcode?> = withContext(Dispatchers.IO) {
        val options = BarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_ALL_FORMATS)
            .build()
        val scanner = BarcodeScanning.getClient(options)

        try {
            val inputImage = InputImage.fromFilePath(context, imageUri)
            val barcodes = suspendCancellableCoroutine<List<Barcode>> { continuation ->
                scanner.process(inputImage)
                    .addOnSuccessListener { result ->
                        if (continuation.isActive) {
                            continuation.resume(result)
                        }
                    }
                    .addOnFailureListener { error ->
                        if (continuation.isActive) {
                            continuation.resumeWithException(error)
                        }
                    }
            }

            val detected = barcodes
                .firstOrNull { !it.rawValue.isNullOrBlank() }
                ?.let { barcode ->
                    DetectedBarcode(
                        rawValue = barcode.rawValue.orEmpty().trim(),
                        formatName = BarcodeFormatMapper.toDisplayName(barcode.format)
                    )
                }

            Result.success(detected)
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            scanner.close()
        }
    }
}
