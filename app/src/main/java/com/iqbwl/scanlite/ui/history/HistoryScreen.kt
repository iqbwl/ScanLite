package com.iqbwl.scanlite.ui.history

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.SaveAlt
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.iqbwl.scanlite.R
import com.iqbwl.scanlite.ui.common.ActionHelpers
import com.iqbwl.scanlite.ui.common.LocalLocalizedContext
import com.iqbwl.scanlite.ui.common.localizedString
import com.iqbwl.scanlite.ui.history.components.HistoryItemCard
import com.iqbwl.scanlite.ui.scanner.components.ScanResultBottomSheet
import com.iqbwl.scanlite.util.CsvExporter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    viewModel: HistoryViewModel,
    onOpenOptions: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val localizedContext by rememberUpdatedState(LocalLocalizedContext.current)
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val createCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            viewModel.onSaveCsvToUri(context, uri)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is HistoryEvent.ShowMessage -> {
                    val message = if (event.formatArg != null) {
                        localizedContext.getString(event.messageRes, event.formatArg)
                    } else {
                        localizedContext.getString(event.messageRes)
                    }
                    snackbarHostState.showSnackbar(message)
                }

                is HistoryEvent.ShowUndoDelete -> {
                    val result = snackbarHostState.showSnackbar(
                        message = localizedContext.getString(R.string.history_item_deleted),
                        actionLabel = localizedContext.getString(R.string.action_undo),
                        duration = SnackbarDuration.Short
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                        viewModel.onRestoreItem(event.deletedItem)
                    }
                }

                is HistoryEvent.ShareCsv -> {
                    ActionHelpers.shareCsvFile(context, localizedContext, event.csvUri)
                }
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = localizedString(R.string.history_title),
                            style = MaterialTheme.typography.titleLarge
                        )
                        if (uiState.totalCount > 0) {
                            Text(
                                text = localizedString(R.string.history_saved_count, uiState.totalCount),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = onOpenOptions) {
                        Icon(
                            imageVector = Icons.Rounded.Language,
                            contentDescription = localizedString(R.string.settings_content_desc)
                        )
                    }

                    IconButton(
                        onClick = viewModel::onRequestExportOptions,
                        enabled = uiState.totalCount > 0 && !uiState.isExporting
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FileDownload,
                            contentDescription = localizedString(R.string.action_export_csv)
                        )
                    }

                    IconButton(
                        onClick = viewModel::onRequestDeleteAll,
                        enabled = uiState.totalCount > 0 && !uiState.isExporting
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteSweep,
                            contentDescription = localizedString(R.string.action_delete_all),
                            tint = if (uiState.totalCount > 0) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                            }
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (uiState.isExporting) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            if (uiState.totalCount == 0) {
                EmptyHistoryState(modifier = Modifier.fillMaxSize())
            } else {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = viewModel::onSearchQueryChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    placeholder = { Text(localizedString(R.string.history_search_placeholder)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null
                        )
                    },
                    trailingIcon = {
                        if (uiState.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = localizedString(R.string.history_clear_search)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )

                if (uiState.items.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = localizedString(R.string.history_no_matches, uiState.searchQuery),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 4.dp,
                            bottom = 24.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(
                            items = uiState.items,
                            key = { it.id }
                        ) { item ->
                            HistoryItemCard(
                                item = item,
                                onClick = { viewModel.onItemClick(item) },
                                onCopyClick = {
                                    ActionHelpers.copyToClipboard(context, item.rawValue)
                                    viewModel.emitMessage(R.string.copied_to_clipboard)
                                },
                                onDeleteClick = { viewModel.onDeleteItem(item) }
                            )
                        }
                    }
                }
            }
        }
    }

    val selectedItem = uiState.selectedItem
    if (selectedItem != null) {
        ScanResultBottomSheet(
            scan = selectedItem,
            onDismiss = viewModel::onDismissItemDetail,
            onCopyText = { text ->
                ActionHelpers.copyToClipboard(context, text)
                viewModel.emitMessage(R.string.copied_to_clipboard)
            },
            onOpenLink = { url ->
                val opened = ActionHelpers.openUrlInBrowser(context, url)
                if (!opened) {
                    viewModel.emitMessage(R.string.no_browser_found)
                }
            },
            dismissButtonLabel = localizedString(R.string.action_close)
        )
    }

    if (uiState.showDeleteAllDialog) {
        AlertDialog(
            onDismissRequest = viewModel::onDismissDeleteAllDialog,
            title = { Text(localizedString(R.string.delete_all_dialog_title)) },
            text = {
                Text(localizedString(R.string.delete_all_dialog_message, uiState.totalCount))
            },
            confirmButton = {
                Button(
                    onClick = viewModel::onConfirmDeleteAll,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text(localizedString(R.string.action_delete_all))
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::onDismissDeleteAllDialog) {
                    Text(localizedString(R.string.action_cancel))
                }
            }
        )
    }

    if (uiState.showExportOptionsDialog) {
        AlertDialog(
            onDismissRequest = viewModel::onDismissExportOptionsDialog,
            title = { Text(localizedString(R.string.export_dialog_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = localizedString(R.string.export_dialog_message, uiState.totalCount),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Button(
                        onClick = {
                            viewModel.onDismissExportOptionsDialog()
                            createCsvLauncher.launch(CsvExporter.defaultFileName())
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SaveAlt,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(localizedString(R.string.export_save_device))
                    }
                    FilledTonalButton(
                        onClick = { viewModel.onShareCsv(context) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(localizedString(R.string.export_share_file))
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = viewModel::onDismissExportOptionsDialog) {
                    Text(localizedString(R.string.action_cancel))
                }
            }
        )
    }
}

@Composable
private fun EmptyHistoryState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(horizontal = 32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(76.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.History,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(36.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = localizedString(R.string.history_empty_title),
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = localizedString(R.string.history_empty_desc),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
