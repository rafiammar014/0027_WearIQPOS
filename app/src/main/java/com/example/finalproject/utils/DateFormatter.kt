package com.example.finalproject.utils

import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

object DateFormatter {

    /**
     * Mengubah timestamp ISO-8601 (contoh: 2026-11-19T11:57:46.275Z)
     * menjadi waktu lokal Indonesia (contoh: 19 Nov 2026, 18:57 WIB).
     */
    fun formatIsoToIndonesian(isoString: String?): String {
        if (isoString.isNullOrBlank()) return "-"
        return try {
            val isoFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            val cleanStr = isoString.substringBefore('.').substringBefore('Z')
            val date = isoFormat.parse(cleanStr) ?: return isoString
            val wibFormat = SimpleDateFormat("dd MMM yyyy, HH:mm 'WIB'", Locale("id", "ID")).apply {
                timeZone = TimeZone.getTimeZone("Asia/Jakarta")
            }
            wibFormat.format(date)
        } catch (_: Exception) {
            isoString
        }
    }

    /**
     * Format singkat jam:menit WIB (contoh: 18:57 WIB).
     */
    fun formatShortTime(isoString: String?): String {
        if (isoString.isNullOrBlank()) return "-"
        return try {
            val isoFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            val cleanStr = isoString.substringBefore('.').substringBefore('Z')
            val date = isoFormat.parse(cleanStr) ?: return isoString
            val wibFormat = SimpleDateFormat("HH:mm 'WIB'", Locale("id", "ID")).apply {
                timeZone = TimeZone.getTimeZone("Asia/Jakarta")
            }
            wibFormat.format(date)
        } catch (_: Exception) {
            isoString
        }
    }
}
