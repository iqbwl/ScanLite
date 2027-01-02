package com.iqbwl.scanlite.ui.create

import android.graphics.Bitmap
import com.iqbwl.scanlite.qr.QrContentType
import com.iqbwl.scanlite.qr.WifiSecurity

data class CreateQrUiState(
    val contentType: QrContentType = QrContentType.TEXT_OR_URL,
    val textInput: String = "",
    val wifiSsid: String = "",
    val wifiPassword: String = "",
    val wifiSecurity: WifiSecurity = WifiSecurity.WPA,
    val emailAddress: String = "",
    val emailSubject: String = "",
    val emailBody: String = "",
    val encodedPayload: String = "",
    val qrBitmap: Bitmap? = null,
    val isExporting: Boolean = false
) {
    val hasValidQr: Boolean
        get() = encodedPayload.isNotBlank() && qrBitmap != null
}
