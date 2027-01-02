package com.iqbwl.scanlite.qr

import java.net.URLEncoder

enum class QrContentType {
    TEXT_OR_URL,
    WIFI,
    EMAIL
}

enum class WifiSecurity(val qrCodeToken: String) {
    WPA("WPA"),
    WEP("WEP"),
    NONE("nopass")
}

object QrPayloadBuilder {

    fun buildTextPayload(text: String): String = text.trim()

    fun buildWifiPayload(
        ssid: String,
        password: String,
        security: WifiSecurity
    ): String {
        val cleanSsid = ssid.trim()
        if (cleanSsid.isEmpty()) return ""

        val escapedSsid = escapeWifiField(cleanSsid)
        val escapedPassword = if (security == WifiSecurity.NONE) {
            ""
        } else {
            escapeWifiField(password)
        }
        return "WIFI:T:${security.qrCodeToken};S:$escapedSsid;P:$escapedPassword;;"
    }

    fun buildEmailPayload(
        address: String,
        subject: String = "",
        body: String = ""
    ): String {
        val cleanAddress = address.trim()
        if (cleanAddress.isEmpty()) return ""

        val params = mutableListOf<String>()
        val cleanSubject = subject.trim()
        val cleanBody = body.trim()

        if (cleanSubject.isNotEmpty()) {
            params += "subject=${encodeUriComponent(cleanSubject)}"
        }
        if (cleanBody.isNotEmpty()) {
            params += "body=${encodeUriComponent(cleanBody)}"
        }

        return if (params.isEmpty()) {
            "mailto:$cleanAddress"
        } else {
            "mailto:$cleanAddress?${params.joinToString("&")}"
        }
    }

    internal fun escapeWifiField(value: String): String {
        return buildString(value.length) {
            for (ch in value) {
                if (ch == '\\' || ch == ';' || ch == ',' || ch == ':') {
                    append('\\')
                }
                append(ch)
            }
        }
    }

    private fun encodeUriComponent(value: String): String {
        return URLEncoder.encode(value, Charsets.UTF_8.name()).replace("+", "%20")
    }
}
