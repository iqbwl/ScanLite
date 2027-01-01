package com.iqbwl.scanlite.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateTimeFormatterUtil {

    fun formatDisplay(timestampMillis: Long, locale: Locale = Locale.ENGLISH): String {
        val formatter = SimpleDateFormat("dd MMM yyyy, HH:mm", locale)
        return formatter.format(Date(timestampMillis))
    }

    fun formatCsvTimestamp(timestampMillis: Long): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
        return formatter.format(Date(timestampMillis))
    }

    fun formatFileTimestamp(timestampMillis: Long = System.currentTimeMillis()): String {
        val formatter = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US)
        return formatter.format(Date(timestampMillis))
    }
}
