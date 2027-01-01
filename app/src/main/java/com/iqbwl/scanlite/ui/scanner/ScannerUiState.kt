package com.iqbwl.scanlite.ui.scanner

import com.iqbwl.scanlite.data.local.ScanHistoryEntity

data class ScannerUiState(
    val detectedScan: ScanHistoryEntity? = null,
    val isFlashEnabled: Boolean = false,
    val hasFlashUnit: Boolean = false,
    val isScanningGallery: Boolean = false,
    val snackbarMessage: String? = null
) {
    val isCameraAnalysisPaused: Boolean
        get() = detectedScan != null || isScanningGallery
}
