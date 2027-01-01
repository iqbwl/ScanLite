package com.iqbwl.scanlite.util

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import com.iqbwl.scanlite.data.local.ScanHistoryEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

object CsvExporter {

    private const val UTF8_BOM = "\uFEFF"
    private const val CSV_HEADER = "ID,Format,Konten,URL Valid,Waktu Scan"

    fun defaultFileName(timestampMillis: Long = System.currentTimeMillis()): String {
        return "ScanLite_Riwayat_${DateTimeFormatterUtil.formatFileTimestamp(timestampMillis)}.csv"
    }

    /**
     * Menghasilkan string CSV sesuai standar RFC-4180 dengan UTF-8 BOM
     * agar kompatibel langsung dengan Microsoft Excel dan Google Sheets.
     */
    fun buildCsvContent(items: List<ScanHistoryEntity>): String {
        val builder = StringBuilder()
        builder.append(UTF8_BOM)
        builder.append(CSV_HEADER)
        builder.append("\r\n")

        items.forEach { item ->
            val columns = listOf(
                item.id.toString(),
                item.formatName,
                item.rawValue,
                if (item.isUrl) "Ya" else "Tidak",
                DateTimeFormatterUtil.formatCsvTimestamp(item.timestamp)
            )
            builder.append(columns.joinToString(",") { escapeCsvField(it) })
            builder.append("\r\n")
        }

        return builder.toString()
    }

    internal fun escapeCsvField(value: String): String {
        val needsQuoting = value.contains(',') ||
            value.contains('"') ||
            value.contains('\n') ||
            value.contains('\r')
        return if (needsQuoting) {
            "\"${value.replace("\"", "\"\"")}\""
        } else {
            value
        }
    }

    suspend fun writeCsvToUri(
        context: Context,
        uri: Uri,
        items: List<ScanHistoryEntity>
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val csvContent = buildCsvContent(items)
            context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                outputStream.write(csvContent.toByteArray(Charsets.UTF_8))
                outputStream.flush()
            } ?: throw IOException("Gagal membuka stream tujuan untuk menyimpan file CSV.")
        }
    }

    suspend fun createShareableCsvUri(
        context: Context,
        items: List<ScanHistoryEntity>
    ): Result<Uri> = withContext(Dispatchers.IO) {
        runCatching {
            val exportDir = File(context.cacheDir, "exports").apply {
                if (!exists()) mkdirs()
            }
            val csvFile = File(exportDir, defaultFileName())
            csvFile.writeText(buildCsvContent(items), Charsets.UTF_8)

            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                csvFile
            )
        }
    }
}
