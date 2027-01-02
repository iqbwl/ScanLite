package com.iqbwl.scanlite.ui.create

import android.app.Application
import android.content.Context
import android.net.Uri
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.annotation.StringRes
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.iqbwl.scanlite.R
import com.iqbwl.scanlite.qr.QrCodeGenerator
import com.iqbwl.scanlite.qr.QrContentType
import com.iqbwl.scanlite.qr.QrImageExporter
import com.iqbwl.scanlite.qr.QrPayloadBuilder
import com.iqbwl.scanlite.qr.WifiSecurity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface CreateQrEvent {
    data class ShowMessage(@StringRes val messageRes: Int) : CreateQrEvent
    data class SharePng(val pngUri: Uri) : CreateQrEvent
}

class CreateQrViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(CreateQrUiState())
    val uiState: StateFlow<CreateQrUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<CreateQrEvent>()
    val events: SharedFlow<CreateQrEvent> = _events.asSharedFlow()

    private var generateJob: Job? = null

    fun onContentTypeSelected(type: QrContentType) {
        _uiState.update { it.copy(contentType = type) }
        scheduleQrGeneration()
    }

    fun onTextInputChange(value: String) {
        _uiState.update { it.copy(textInput = value) }
        scheduleQrGeneration()
    }

    fun onWifiSsidChange(value: String) {
        _uiState.update { it.copy(wifiSsid = value) }
        scheduleQrGeneration()
    }

    fun onWifiPasswordChange(value: String) {
        _uiState.update { it.copy(wifiPassword = value) }
        scheduleQrGeneration()
    }

    fun onWifiSecurityChange(security: WifiSecurity) {
        _uiState.update {
            it.copy(
                wifiSecurity = security,
                wifiPassword = if (security == WifiSecurity.NONE) "" else it.wifiPassword
            )
        }
        scheduleQrGeneration()
    }

    fun onEmailAddressChange(value: String) {
        _uiState.update { it.copy(emailAddress = value) }
        scheduleQrGeneration()
    }

    fun onEmailSubjectChange(value: String) {
        _uiState.update { it.copy(emailSubject = value) }
        scheduleQrGeneration()
    }

    fun onEmailBodyChange(value: String) {
        _uiState.update { it.copy(emailBody = value) }
        scheduleQrGeneration()
    }

    fun onClearCurrentInputs() {
        _uiState.update { state ->
            when (state.contentType) {
                QrContentType.TEXT_OR_URL -> state.copy(textInput = "")
                QrContentType.WIFI -> state.copy(wifiSsid = "", wifiPassword = "")
                QrContentType.EMAIL -> state.copy(emailAddress = "", emailSubject = "", emailBody = "")
            }
        }
        scheduleQrGeneration()
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    fun onSaveToGallery(context: Context) {
        val payload = _uiState.value.encodedPayload
        if (payload.isBlank() || _uiState.value.isExporting) return

        viewModelScope.launch {
            _uiState.update { it.copy(isExporting = true) }
            val result = QrImageExporter.saveToGallery(context, payload)
            _uiState.update { it.copy(isExporting = false) }

            result.fold(
                onSuccess = {
                    _events.emit(CreateQrEvent.ShowMessage(R.string.qr_saved_gallery))
                },
                onFailure = {
                    _events.emit(CreateQrEvent.ShowMessage(R.string.qr_save_failed))
                }
            )
        }
    }

    fun onSaveToUri(context: Context, destinationUri: Uri) {
        val payload = _uiState.value.encodedPayload
        if (payload.isBlank() || _uiState.value.isExporting) return

        viewModelScope.launch {
            _uiState.update { it.copy(isExporting = true) }
            val result = QrImageExporter.writeToUri(context, destinationUri, payload)
            _uiState.update { it.copy(isExporting = false) }

            result.fold(
                onSuccess = {
                    _events.emit(CreateQrEvent.ShowMessage(R.string.qr_saved_device))
                },
                onFailure = {
                    _events.emit(CreateQrEvent.ShowMessage(R.string.qr_save_failed))
                }
            )
        }
    }

    fun onShareQr(context: Context) {
        val payload = _uiState.value.encodedPayload
        if (payload.isBlank() || _uiState.value.isExporting) return

        viewModelScope.launch {
            _uiState.update { it.copy(isExporting = true) }
            val result = QrImageExporter.createShareablePngUri(context, payload)
            _uiState.update { it.copy(isExporting = false) }

            result.fold(
                onSuccess = { uri ->
                    _events.emit(CreateQrEvent.SharePng(uri))
                },
                onFailure = {
                    _events.emit(CreateQrEvent.ShowMessage(R.string.qr_share_failed))
                }
            )
        }
    }

    private fun scheduleQrGeneration() {
        generateJob?.cancel()
        val state = _uiState.value
        val payload = buildPayload(state)

        if (payload.isBlank()) {
            _uiState.update { it.copy(encodedPayload = "", qrBitmap = null) }
            return
        }

        generateJob = viewModelScope.launch {
            delay(120L)
            val appContext = getApplication<Application>()
            val bitmap = withContext(Dispatchers.Default) {
                runCatching {
                    QrCodeGenerator.generateBitmap(
                        context = appContext,
                        content = payload,
                        sizePx = PREVIEW_SIZE_PX
                    )
                }.getOrNull()
            }
            _uiState.update {
                it.copy(
                    encodedPayload = payload,
                    qrBitmap = bitmap
                )
            }
        }
    }

    private fun buildPayload(state: CreateQrUiState): String = when (state.contentType) {
        QrContentType.TEXT_OR_URL -> QrPayloadBuilder.buildTextPayload(state.textInput)
        QrContentType.WIFI -> QrPayloadBuilder.buildWifiPayload(
            ssid = state.wifiSsid,
            password = state.wifiPassword,
            security = state.wifiSecurity
        )
        QrContentType.EMAIL -> QrPayloadBuilder.buildEmailPayload(
            address = state.emailAddress,
            subject = state.emailSubject,
            body = state.emailBody
        )
    }

    companion object {
        private const val PREVIEW_SIZE_PX = 640
    }
}
