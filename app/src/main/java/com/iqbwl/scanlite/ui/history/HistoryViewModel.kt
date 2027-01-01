package com.iqbwl.scanlite.ui.history

import android.content.Context
import android.net.Uri
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.iqbwl.scanlite.R
import com.iqbwl.scanlite.data.local.ScanHistoryEntity
import com.iqbwl.scanlite.data.repository.ScanHistoryRepository
import com.iqbwl.scanlite.util.CsvExporter
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface HistoryEvent {
    data class ShowMessage(
        @StringRes val messageRes: Int,
        val formatArg: Any? = null
    ) : HistoryEvent

    data class ShowUndoDelete(val deletedItem: ScanHistoryEntity) : HistoryEvent
    data class ShareCsv(val csvUri: Uri) : HistoryEvent
}

class HistoryViewModel(
    private val repository: ScanHistoryRepository
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val selectedItem = MutableStateFlow<ScanHistoryEntity?>(null)
    private val showDeleteAllDialog = MutableStateFlow(false)
    private val showExportOptionsDialog = MutableStateFlow(false)
    private val isExporting = MutableStateFlow(false)

    private val _events = MutableSharedFlow<HistoryEvent>()
    val events: SharedFlow<HistoryEvent> = _events.asSharedFlow()

    private val dialogState = combine(
        selectedItem,
        showDeleteAllDialog,
        showExportOptionsDialog,
        isExporting
    ) { selected, deleteDialog, exportDialog, exporting ->
        DialogState(selected, deleteDialog, exportDialog, exporting)
    }

    val uiState: StateFlow<HistoryUiState> = combine(
        repository.observeHistory(),
        searchQuery,
        dialogState
    ) { allItems, query, dialogs ->
        val filtered = if (query.isBlank()) {
            allItems
        } else {
            val normalizedQuery = query.trim().lowercase()
            allItems.filter { item ->
                item.rawValue.lowercase().contains(normalizedQuery) ||
                    item.formatName.lowercase().contains(normalizedQuery)
            }
        }

        HistoryUiState(
            items = filtered,
            totalCount = allItems.size,
            searchQuery = query,
            selectedItem = dialogs.selectedItem,
            showDeleteAllDialog = dialogs.showDeleteAllDialog,
            showExportOptionsDialog = dialogs.showExportOptionsDialog,
            isExporting = dialogs.isExporting
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = HistoryUiState()
    )

    fun onSearchQueryChange(query: String) {
        searchQuery.value = query
    }

    fun onItemClick(item: ScanHistoryEntity) {
        selectedItem.value = item
    }

    fun onDismissItemDetail() {
        selectedItem.value = null
    }

    fun onDeleteItem(item: ScanHistoryEntity) {
        viewModelScope.launch {
            repository.deleteItem(item)
            if (selectedItem.value?.id == item.id) {
                selectedItem.value = null
            }
            _events.emit(HistoryEvent.ShowUndoDelete(item))
        }
    }

    fun onRestoreItem(item: ScanHistoryEntity) {
        viewModelScope.launch {
            repository.insertExisting(item)
        }
    }

    fun onRequestDeleteAll() {
        if (uiState.value.totalCount > 0) {
            showDeleteAllDialog.value = true
        }
    }

    fun onDismissDeleteAllDialog() {
        showDeleteAllDialog.value = false
    }

    fun onConfirmDeleteAll() {
        showDeleteAllDialog.value = false
        viewModelScope.launch {
            repository.deleteAll()
            selectedItem.value = null
            _events.emit(HistoryEvent.ShowMessage(R.string.history_all_deleted))
        }
    }

    fun onRequestExportOptions() {
        if (uiState.value.totalCount == 0) {
            viewModelScope.launch {
                _events.emit(HistoryEvent.ShowMessage(R.string.export_empty_message))
            }
            return
        }
        showExportOptionsDialog.value = true
    }

    fun onDismissExportOptionsDialog() {
        showExportOptionsDialog.value = false
    }

    fun onSaveCsvToUri(context: Context, destinationUri: Uri) {
        viewModelScope.launch {
            isExporting.update { true }
            val items = repository.getHistorySnapshot()
            val result = CsvExporter.writeCsvToUri(context, destinationUri, items)
            isExporting.update { false }

            result.fold(
                onSuccess = {
                    _events.emit(
                        HistoryEvent.ShowMessage(
                            messageRes = R.string.export_success,
                            formatArg = items.size
                        )
                    )
                },
                onFailure = {
                    _events.emit(HistoryEvent.ShowMessage(R.string.export_save_failed))
                }
            )
        }
    }

    fun onShareCsv(context: Context) {
        showExportOptionsDialog.value = false
        viewModelScope.launch {
            isExporting.update { true }
            val items = repository.getHistorySnapshot()
            val result = CsvExporter.createShareableCsvUri(context, items)
            isExporting.update { false }

            result.fold(
                onSuccess = { uri ->
                    _events.emit(HistoryEvent.ShareCsv(uri))
                },
                onFailure = {
                    _events.emit(HistoryEvent.ShowMessage(R.string.export_share_failed))
                }
            )
        }
    }

    fun emitMessage(@StringRes messageRes: Int) {
        viewModelScope.launch {
            _events.emit(HistoryEvent.ShowMessage(messageRes))
        }
    }

    private data class DialogState(
        val selectedItem: ScanHistoryEntity?,
        val showDeleteAllDialog: Boolean,
        val showExportOptionsDialog: Boolean,
        val isExporting: Boolean
    )

    class Factory(
        private val repository: ScanHistoryRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(HistoryViewModel::class.java)) {
                return HistoryViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
