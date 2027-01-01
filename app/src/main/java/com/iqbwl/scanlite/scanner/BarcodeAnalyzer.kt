package com.iqbwl.scanlite.scanner

import androidx.annotation.OptIn
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.barcode.BarcodeScanner
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import java.io.Closeable
import java.util.concurrent.atomic.AtomicBoolean

data class DetectedBarcode(
    val rawValue: String,
    val formatName: String
)

class BarcodeAnalyzer(
    private val isPaused: () -> Boolean,
    private val onBarcodeDetected: (DetectedBarcode) -> Unit
) : ImageAnalysis.Analyzer, Closeable {

    private val options = BarcodeScannerOptions.Builder()
        .setBarcodeFormats(Barcode.FORMAT_ALL_FORMATS)
        .build()

    private val scanner: BarcodeScanner = BarcodeScanning.getClient(options)
    private val isClosed = AtomicBoolean(false)

    @OptIn(ExperimentalGetImage::class)
    override fun analyze(imageProxy: ImageProxy) {
        if (isPaused() || isClosed.get()) {
            imageProxy.close()
            return
        }

        val mediaImage = imageProxy.image
        if (mediaImage == null) {
            imageProxy.close()
            return
        }

        val inputImage = InputImage.fromMediaImage(
            mediaImage,
            imageProxy.imageInfo.rotationDegrees
        )

        scanner.process(inputImage)
            .addOnSuccessListener { barcodes ->
                if (isPaused() || isClosed.get()) return@addOnSuccessListener

                val matched = barcodes.firstOrNull { !it.rawValue.isNullOrBlank() }
                if (matched != null) {
                    val value = matched.rawValue.orEmpty().trim()
                    if (value.isNotEmpty()) {
                        onBarcodeDetected(
                            DetectedBarcode(
                                rawValue = value,
                                formatName = BarcodeFormatMapper.toDisplayName(matched.format)
                            )
                        )
                    }
                }
            }
            .addOnCompleteListener {
                imageProxy.close()
            }
    }

    override fun close() {
        if (isClosed.compareAndSet(false, true)) {
            scanner.close()
        }
    }
}
