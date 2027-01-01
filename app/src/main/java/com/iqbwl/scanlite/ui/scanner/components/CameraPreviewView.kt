package com.iqbwl.scanlite.ui.scanner.components

import android.util.Log
import androidx.annotation.StringRes
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.iqbwl.scanlite.R
import com.iqbwl.scanlite.scanner.BarcodeAnalyzer
import com.iqbwl.scanlite.scanner.DetectedBarcode
import java.util.concurrent.Executors

@Composable
fun CameraPreviewView(
    isFlashEnabled: Boolean,
    isScanningPaused: Boolean,
    onFlashAvailabilityChanged: (Boolean) -> Unit,
    onBarcodeDetected: (DetectedBarcode) -> Unit,
    onCameraError: (@StringRes Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val currentPaused by rememberUpdatedState(isScanningPaused)
    val currentOnBarcodeDetected by rememberUpdatedState(onBarcodeDetected)
    val currentOnFlashAvailabilityChanged by rememberUpdatedState(onFlashAvailabilityChanged)
    val currentOnCameraError by rememberUpdatedState(onCameraError)

    var boundCamera by remember { mutableStateOf<Camera?>(null) }

    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }
    }

    val analysisExecutor = remember { Executors.newSingleThreadExecutor() }
    val barcodeAnalyzer = remember {
        BarcodeAnalyzer(
            isPaused = { currentPaused },
            onBarcodeDetected = { barcode ->
                currentOnBarcodeDetected(barcode)
            }
        )
    }

    LaunchedEffect(boundCamera, isFlashEnabled) {
        val camera = boundCamera ?: return@LaunchedEffect
        if (camera.cameraInfo.hasFlashUnit()) {
            camera.cameraControl.enableTorch(isFlashEnabled)
        }
    }

    DisposableEffect(lifecycleOwner, previewView) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        val mainExecutor = ContextCompat.getMainExecutor(context)

        val listener = Runnable {
            try {
                val cameraProvider = cameraProviderFuture.get()
                val preview = Preview.Builder()
                    .build()
                    .also { it.setSurfaceProvider(previewView.surfaceProvider) }

                val imageAnalysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                    .also { analysis ->
                        analysis.setAnalyzer(analysisExecutor, barcodeAnalyzer)
                    }

                cameraProvider.unbindAll()
                val camera = cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    imageAnalysis
                )

                boundCamera = camera
                currentOnFlashAvailabilityChanged(camera.cameraInfo.hasFlashUnit())
            } catch (e: Exception) {
                Log.e("CameraPreviewView", "Failed to start CameraX preview", e)
                currentOnCameraError(R.string.camera_error_message)
            }
        }

        cameraProviderFuture.addListener(listener, mainExecutor)

        onDispose {
            try {
                if (cameraProviderFuture.isDone) {
                    cameraProviderFuture.get().unbindAll()
                }
            } catch (_: Exception) {
                // Ignore cleanup exceptions during camera teardown
            }
            boundCamera = null
            barcodeAnalyzer.close()
            analysisExecutor.shutdown()
        }
    }

    AndroidView(
        factory = { previewView },
        modifier = modifier
    )
}
