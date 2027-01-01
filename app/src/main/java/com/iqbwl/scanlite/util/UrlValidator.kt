package com.iqbwl.scanlite.util

import java.net.URI

object UrlValidator {

    private val SCHEME_REGEX = Regex("^https?://", RegexOption.IGNORE_CASE)
    private val WWW_REGEX = Regex("^www\\.", RegexOption.IGNORE_CASE)
    private val HOST_REGEX = Regex("^[a-zA-Z0-9-]+(\\.[a-zA-Z0-9-]+)+$")

    /**
     * Memeriksa apakah teks merupakan URL web (http/https atau diawali www.) yang valid.
     */
    fun isValidUrl(input: String): Boolean {
        val trimmed = input.trim()
        if (trimmed.isEmpty() || trimmed.any { it.isWhitespace() }) {
            return false
        }

        val candidate = when {
            SCHEME_REGEX.containsMatchIn(trimmed) -> trimmed
            WWW_REGEX.containsMatchIn(trimmed) -> "https://$trimmed"
            else -> return false
        }

        return try {
            val uri = URI(candidate)
            val scheme = uri.scheme?.lowercase()
            val host = uri.host
            (scheme == "http" || scheme == "https") &&
                !host.isNullOrBlank() &&
                HOST_REGEX.matches(host)
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Menormalkan URL agar selalu memiliki skema http:// atau https:// saat dibuka melalui Intent.
     */
    fun normalizeUrl(input: String): String {
        val trimmed = input.trim()
        return if (WWW_REGEX.containsMatchIn(trimmed)) {
            "https://$trimmed"
        } else {
            trimmed
        }
    }
}
