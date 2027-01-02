package com.iqbwl.scanlite.ui.create

import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ClearAll
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.SaveAlt
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.iqbwl.scanlite.R
import com.iqbwl.scanlite.qr.QrContentType
import com.iqbwl.scanlite.qr.QrImageExporter
import com.iqbwl.scanlite.qr.WifiSecurity
import com.iqbwl.scanlite.ui.common.ActionHelpers
import com.iqbwl.scanlite.ui.common.LocalLocalizedContext
import com.iqbwl.scanlite.ui.common.localizedString

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateQrScreen(
    viewModel: CreateQrViewModel,
    onOpenOptions: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val localizedContext by rememberUpdatedState(LocalLocalizedContext.current)
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showWifiPassword by remember { mutableStateOf(false) }

    val createPngLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("image/png")
    ) { uri ->
        if (uri != null) {
            viewModel.onSaveToUri(context, uri)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is CreateQrEvent.ShowMessage -> {
                    snackbarHostState.showSnackbar(localizedContext.getString(event.messageRes))
                }

                is CreateQrEvent.SharePng -> {
                    ActionHelpers.shareQrImage(context, localizedContext, event.pngUri)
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
                    Text(
                        text = localizedString(R.string.create_qr_title),
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                actions = {
                    IconButton(onClick = onOpenOptions) {
                        Icon(
                            imageVector = Icons.Rounded.Language,
                            contentDescription = localizedString(R.string.settings_content_desc)
                        )
                    }

                    IconButton(
                        onClick = viewModel::onClearCurrentInputs,
                        enabled = uiState.encodedPayload.isNotBlank()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ClearAll,
                            contentDescription = localizedString(R.string.create_qr_clear)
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

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // QR type selector chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = uiState.contentType == QrContentType.TEXT_OR_URL,
                        onClick = { viewModel.onContentTypeSelected(QrContentType.TEXT_OR_URL) },
                        label = { Text(localizedString(R.string.qr_type_text_url)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.TextFields,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    )

                    FilterChip(
                        selected = uiState.contentType == QrContentType.WIFI,
                        onClick = { viewModel.onContentTypeSelected(QrContentType.WIFI) },
                        label = { Text(localizedString(R.string.qr_type_wifi)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Wifi,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    )

                    FilterChip(
                        selected = uiState.contentType == QrContentType.EMAIL,
                        onClick = { viewModel.onContentTypeSelected(QrContentType.EMAIL) },
                        label = { Text(localizedString(R.string.qr_type_email)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Email,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    )
                }

                // Live QR preview card
                Card(
                    modifier = Modifier
                        .fillMaxWidth(0.76f)
                        .aspectRatio(1f),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        val qrBitmap = uiState.qrBitmap
                        if (qrBitmap != null) {
                            Image(
                                bitmap = qrBitmap.asImageBitmap(),
                                contentDescription = localizedString(R.string.create_qr_preview_desc),
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White)
                            )
                        } else {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.padding(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.QrCode2,
                                    contentDescription = null,
                                    tint = Color(0xFF94A3B8),
                                    modifier = Modifier.size(56.dp)
                                )
                                Text(
                                    text = localizedString(R.string.create_qr_placeholder),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFF64748B),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                // Action buttons: Save PNG & Share QR
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                viewModel.onSaveToGallery(context)
                            } else {
                                createPngLauncher.launch(QrImageExporter.defaultFileName())
                            }
                        },
                        enabled = uiState.hasValidQr && !uiState.isExporting,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SaveAlt,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(localizedString(R.string.action_save_png))
                    }

                    FilledTonalButton(
                        onClick = { viewModel.onShareQr(context) },
                        enabled = uiState.hasValidQr && !uiState.isExporting,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(localizedString(R.string.action_share_qr))
                    }
                }

                // Dynamic form fields per QR type
                when (uiState.contentType) {
                    QrContentType.TEXT_OR_URL -> {
                        OutlinedTextField(
                            value = uiState.textInput,
                            onValueChange = viewModel::onTextInputChange,
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text(localizedString(R.string.qr_input_text_label)) },
                            placeholder = { Text(localizedString(R.string.qr_input_text_hint)) },
                            minLines = 3,
                            maxLines = 6,
                            shape = RoundedCornerShape(14.dp)
                        )
                    }

                    QrContentType.WIFI -> {
                        OutlinedTextField(
                            value = uiState.wifiSsid,
                            onValueChange = viewModel::onWifiSsidChange,
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text(localizedString(R.string.qr_wifi_ssid_label)) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = uiState.wifiSecurity == WifiSecurity.WPA,
                                onClick = { viewModel.onWifiSecurityChange(WifiSecurity.WPA) },
                                label = { Text("WPA/WPA2") }
                            )
                            FilterChip(
                                selected = uiState.wifiSecurity == WifiSecurity.WEP,
                                onClick = { viewModel.onWifiSecurityChange(WifiSecurity.WEP) },
                                label = { Text("WEP") }
                            )
                            FilterChip(
                                selected = uiState.wifiSecurity == WifiSecurity.NONE,
                                onClick = { viewModel.onWifiSecurityChange(WifiSecurity.NONE) },
                                label = { Text(localizedString(R.string.qr_wifi_open)) }
                            )
                        }

                        if (uiState.wifiSecurity != WifiSecurity.NONE) {
                            OutlinedTextField(
                                value = uiState.wifiPassword,
                                onValueChange = viewModel::onWifiPasswordChange,
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text(localizedString(R.string.qr_wifi_password_label)) },
                                singleLine = true,
                                visualTransformation = if (showWifiPassword) {
                                    VisualTransformation.None
                                } else {
                                    PasswordVisualTransformation()
                                },
                                trailingIcon = {
                                    IconButton(onClick = { showWifiPassword = !showWifiPassword }) {
                                        Icon(
                                            imageVector = if (showWifiPassword) {
                                                Icons.Rounded.VisibilityOff
                                            } else {
                                                Icons.Rounded.Visibility
                                            },
                                            contentDescription = null
                                        )
                                    }
                                },
                                shape = RoundedCornerShape(14.dp)
                            )
                        }
                    }

                    QrContentType.EMAIL -> {
                        OutlinedTextField(
                            value = uiState.emailAddress,
                            onValueChange = viewModel::onEmailAddressChange,
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text(localizedString(R.string.qr_email_address_label)) },
                            placeholder = { Text("name@example.com") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp)
                        )

                        OutlinedTextField(
                            value = uiState.emailSubject,
                            onValueChange = viewModel::onEmailSubjectChange,
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text(localizedString(R.string.qr_email_subject_label)) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp)
                        )

                        OutlinedTextField(
                            value = uiState.emailBody,
                            onValueChange = viewModel::onEmailBodyChange,
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text(localizedString(R.string.qr_email_body_label)) },
                            minLines = 2,
                            maxLines = 4,
                            shape = RoundedCornerShape(14.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}
