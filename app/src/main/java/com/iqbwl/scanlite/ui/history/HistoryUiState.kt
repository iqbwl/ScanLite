package com.iqbwl.scanlite.ui.history

import com.iqbwl.scanlite.data.local.ScanHistoryEntity

data class HistoryUiState(
    val items: List<ScanHistoryEntity> = emptyList(),
    val totalCount: Int = 0,
    val searchQuery: String = "",
    val selectedItem: ScanHistoryEntity? = null,
    val showDeleteAllDialog: Boolean = false,
    val showExportOptionsDialog: Boolean = false,
    val isExporting: Boolean = false
)
