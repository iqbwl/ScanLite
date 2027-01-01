package com.iqbwl.scanlite.ui.scanner

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.iqbwl.scanlite.data.repository.ScanHistoryRepository
import com.iqbwl.scanlite.scanner.DetectedBarcode
import com.iqbwl.scanlite.scanner.GalleryBarcodeScanner
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean

class ScannerViewModel(
    private val repository: ScanHistoryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScannerUiState())
    val uiState: StateFlow<ScannerUiState> = _uiState.asStateFlow()

    private val isHandlingDetection = AtomicBoolean(false)

    fun onBarcodeDetected(barcode: DetectedBarcode) {
        if (_uiState.value.isCameraAnalysisPaused) return
        if (!isHandlingDetection.compareAndSet(false, true)) return

        viewModelScope.launch {
            try {
                val saved = repository.saveScan(
                    rawValue = barcode.rawValue,
                    formatName = barcode.formatName
                )
                _uiState.update { it.copy(detectedScan = saved) }
            } catch (_: Exception) {
                isHandlingDetection.set(false)
                _uiState.update {
                    it.copy(snackbarMessage = "Gagal menyimpan hasil pemindaian.")
                }
            }
        }
    }

    fun onGalleryImageSelected(context: Context, imageUri: Uri) {
        if (_uiState.value.isScanningGallery) return

        viewModelScope.launch {
            _uiState.update { it.copy(isScanningGallery = true) }

            val scanResult = GalleryBarcodeScanner.scanFromUri(context, imageUri)
            scanResult.fold(
                onSuccess = { detected ->
                    if (detected != null) {
                        isHandlingDetection.set(true)
                        val saved = repository.saveScan(
                            rawValue = detected.rawValue,
                            formatName = detected.formatName
                        )
                        _uiState.update {
                            it.copy(
                                isScanningGallery = false,
                                detectedScan = saved
                            )
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                isScanningGallery = false,
                                snackbarMessage = "Tidak ditemukan QR Code atau Barcode pada gambar."
                            )
                        }
                    }
                },
                onFailure = {
                    _uiState.update {
                        it.copy(
                            isScanningGallery = false,
                            snackbarMessage = "Gagal memproses gambar dari galeri."
                        )
                    }
                }
            )
        }
    }

    fun onDismissResultSheet() {
        isHandlingDetection.set(false)
        _uiState.update { it.copy(detectedScan = null) }
    }

    fun onToggleFlash() {
        if (!_uiState.value.hasFlashUnit) {
            _uiState.update { it.copy(snackbarMessage = "Perangkat ini tidak memiliki lampu senter.") }
            return
        }
        _uiState.update { it.copy(isFlashEnabled = !it.isFlashEnabled) }
    }

    fun onFlashAvailabilityChanged(hasFlash: Boolean) {
        _uiState.update {
            it.copy(
                hasFlashUnit = hasFlash,
                isFlashEnabled = if (hasFlash) it.isFlashEnabled else false
            )
        }
    }

    fun resetFlashState() {
        _uiState.update { it.copy(isFlashEnabled = false) }
    }

    fun showMessage(message: String) {
        _uiState.update { it.copy(snackbarMessage = message) }
    }

    fun onSnackbarShown() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    class Factory(
        private val repository: ScanHistoryRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(ScannerViewModel::class.java)) {
                return ScannerViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
