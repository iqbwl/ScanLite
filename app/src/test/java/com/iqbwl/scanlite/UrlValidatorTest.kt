package com.iqbwl.scanlite

import com.iqbwl.scanlite.util.UrlValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UrlValidatorTest {

    @Test
    fun `valid http and https URLs are recognized`() {
        assertTrue(UrlValidator.isValidUrl("https://www.google.com"))
        assertTrue(UrlValidator.isValidUrl("http://example.org/path?query=1"))
        assertTrue(UrlValidator.isValidUrl("https://sub.domain.co.id/scan#section"))
    }

    @Test
    fun `www prefixed URLs are recognized and normalized`() {
        assertTrue(UrlValidator.isValidUrl("www.android.com/compose"))
        assertEquals(
            "https://www.android.com/compose",
            UrlValidator.normalizeUrl("  www.android.com/compose  ")
        )
    }

    @Test
    fun `plain text and barcodes are rejected as URLs`() {
        assertFalse(UrlValidator.isValidUrl("8992761111223"))
        assertFalse(UrlValidator.isValidUrl("Hello ScanLite"))
        assertFalse(UrlValidator.isValidUrl("https://invalid host.com"))
        assertFalse(UrlValidator.isValidUrl("mailto:user@example.com"))
        assertFalse(UrlValidator.isValidUrl(""))
    }
}
