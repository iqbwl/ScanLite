package com.iqbwl.scanlite.ui.scanner

import androidx.annotation.StringRes
import com.iqbwl.scanlite.data.local.ScanHistoryEntity

data class ScannerUiState(
    val detectedScan: ScanHistoryEntity? = null,
    val isFlashEnabled: Boolean = false,
    val hasFlashUnit: Boolean = false,
    val isScanningGallery: Boolean = false,
    @StringRes val snackbarMessageRes: Int? = null
) {
    val isCameraAnalysisPaused: Boolean
        get() = detectedScan != null || isScanningGallery
}
