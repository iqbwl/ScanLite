package com.iqbwl.scanlite

import com.iqbwl.scanlite.data.local.ScanHistoryEntity
import com.iqbwl.scanlite.util.CsvExporter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CsvExporterTest {

    @Test
    fun `escapeCsvField quotes values with commas quotes or newlines`() {
        assertEquals("plain", CsvExporter.escapeCsvField("plain"))
        assertEquals("\"hello, world\"", CsvExporter.escapeCsvField("hello, world"))
        assertEquals("\"say \"\"hi\"\"\"", CsvExporter.escapeCsvField("say \"hi\""))
        assertEquals("\"line1\nline2\"", CsvExporter.escapeCsvField("line1\nline2"))
    }

    @Test
    fun `buildCsvContent outputs UTF-8 BOM header and formatted rows`() {
        val sample = listOf(
            ScanHistoryEntity(
                id = 1L,
                rawValue = "https://example.com/item?a=1,2",
                formatName = "QR Code",
                isUrl = true,
                timestamp = 1798789680000L
            ),
            ScanHistoryEntity(
                id = 2L,
                rawValue = "8991234567890",
                formatName = "EAN-13",
                isUrl = false,
                timestamp = 1798789740000L
            )
        )

        val csv = CsvExporter.buildCsvContent(sample)
        assertTrue(csv.startsWith("\uFEFFID,Format,Konten,URL Valid,Waktu Scan\r\n"))
        assertTrue(csv.contains("1,QR Code,\"https://example.com/item?a=1,2\",Ya,"))
        assertTrue(csv.contains("2,EAN-13,8991234567890,Tidak,"))
    }
}
