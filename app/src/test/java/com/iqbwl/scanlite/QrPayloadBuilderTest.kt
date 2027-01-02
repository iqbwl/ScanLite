package com.iqbwl.scanlite

import com.iqbwl.scanlite.qr.QrPayloadBuilder
import com.iqbwl.scanlite.qr.WifiSecurity
import org.junit.Assert.assertEquals
import org.junit.Test

class QrPayloadBuilderTest {

    @Test
    fun `buildTextPayload trims whitespace`() {
        assertEquals("https://github.com/iqbwl/ScanLite", QrPayloadBuilder.buildTextPayload("  https://github.com/iqbwl/ScanLite  "))
        assertEquals("", QrPayloadBuilder.buildTextPayload("   "))
    }

    @Test
    fun `buildWifiPayload escapes special characters and handles open networks`() {
        assertEquals(
            "WIFI:T:WPA;S:Home\\;WiFi\\:5G;P:p\\,a\\;s\\\\s;;",
            QrPayloadBuilder.buildWifiPayload("Home;WiFi:5G", "p,a;s\\s", WifiSecurity.WPA)
        )
        assertEquals(
            "WIFI:T:nopass;S:GuestNet;P:;;",
            QrPayloadBuilder.buildWifiPayload("GuestNet", "ignored", WifiSecurity.NONE)
        )
        assertEquals("", QrPayloadBuilder.buildWifiPayload("   ", "secret", WifiSecurity.WPA))
    }

    @Test
    fun `buildEmailPayload formats mailto URI with optional subject and body`() {
        assertEquals(
            "mailto:hello@example.com",
            QrPayloadBuilder.buildEmailPayload("hello@example.com")
        )
        assertEquals(
            "mailto:hello@example.com?subject=ScanLite%20Feedback&body=Hello%20world",
            QrPayloadBuilder.buildEmailPayload(
                address = "hello@example.com",
                subject = "ScanLite Feedback",
                body = "Hello world"
            )
        )
        assertEquals("", QrPayloadBuilder.buildEmailPayload("   ", "Subject", "Body"))
    }
}
