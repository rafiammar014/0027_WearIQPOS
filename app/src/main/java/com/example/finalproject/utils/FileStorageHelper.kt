package com.example.finalproject.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.example.finalproject.data.model.LocalCsvReportFile
import com.example.finalproject.data.model.ParsedCsvReport
import com.example.finalproject.data.model.SalesExportRow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object FileStorageHelper {
    /**
     * Menyimpan gambar dari Uri ke penyimpanan internal aplikasi (filesDir/product_images)
     * Dikompres menjadi JPEG 80% untuk menghemat memori.
     */
    fun saveProductImage(context: Context, uri: Uri, sku: String): String? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri)
            val bitmap = BitmapFactory.decodeStream(inputStream) ?: return null

            val directory = File(context.filesDir, "product_images")
            if (!directory.exists()) directory.mkdirs()

            // Format nama file: sku_timestamp.jpg untuk menghindari cache issue
            val fileName = "${sku.filter { it.isLetterOrDigit() }}_${System.currentTimeMillis()}.jpg"
            val file = File(directory, fileName)

            val out = FileOutputStream(file)
            bitmap.compress(Bitmap.CompressFormat.JPEG, 80, out)
            out.flush()
            out.close()

            file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Menghapus file gambar lama jika diperlukan (saat update/hapus produk)
     */
    fun deleteImage(path: String?) {
        path?.let {
            val file = File(it)
            if (file.exists()) file.delete()
        }
    }

    /**
     * Menyimpan berkas laporan CSV ke internal storage (context.filesDir/reports).
     */
    fun saveCsvReceipt(context: Context, fileName: String, csvContent: String): File {
        val dir = File(context.filesDir, "reports").apply { mkdirs() }
        val file = File(dir, if (fileName.endsWith(".csv")) fileName else "$fileName.csv")
        file.writeText(csvContent)
        return file
    }

    /**
     * Menyimpan berkas struk digital TXT ke internal storage (context.filesDir/receipts).
     */
    fun saveTxtReceipt(context: Context, fileName: String, textContent: String): File {
        val dir = File(context.filesDir, "receipts").apply { mkdirs() }
        val file = File(dir, if (fileName.endsWith(".txt")) fileName else "$fileName.txt")
        file.writeText(textContent)
        return file
    }

    /**
     * Menyimpan berkas struk digital PDF ke internal storage (context.filesDir/receipts).
     */
    fun saveSimplePdfReceipt(context: Context, fileName: String, lines: List<String>): File {
        val dir = File(context.filesDir, "receipts").apply { mkdirs() }
        val file = File(dir, if (fileName.endsWith(".pdf")) fileName else "$fileName.pdf")

        val pdfDocument = android.graphics.pdf.PdfDocument()
        val pageInfo = android.graphics.pdf.PdfDocument.PageInfo.Builder(320, (lines.size * 22 + 80).coerceAtLeast(420), 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas
        val paint = android.graphics.Paint().apply {
            textSize = 10f
            isAntiAlias = true
        }

        var yPosition = 30f
        for (line in lines) {
            canvas.drawText(line, 16f, yPosition, paint)
            yPosition += 20f
        }

        pdfDocument.finishPage(page)
        FileOutputStream(file).use { outputStream ->
            pdfDocument.writeTo(outputStream)
        }
        pdfDocument.close()
        return file
    }

    /**
     * Mengambil daftar seluruh file struk yang tersimpan di internal storage.
     */
    fun listSavedReceipts(context: Context): List<File> {
        val dir = File(context.filesDir, "receipts")
        if (!dir.exists()) return emptyList()
        return dir.listFiles()?.filter { it.isFile && (it.name.endsWith(".txt") || it.name.endsWith(".pdf")) }
            ?.sortedByDescending { it.lastModified() }
            ?: emptyList()
    }

    /**
     * Membaca isi berkas struk teks dari file internal.
     */
    fun readTxtReceipt(file: File): String {
        return if (file.exists() && file.canRead()) {
            file.readText()
        } else {
            "Berkas struk tidak ditemukan atau tidak dapat dibaca."
        }
    }

    // =======================================================================
    // EKSPOR & ARSIP LAPORAN PENJUALAN (CSV) DI context.filesDir/reports
    // =======================================================================

    private val CSV_REPORT_HEADERS = listOf(
        "Kode Invoice",
        "Tanggal",
        "Pelanggan",
        "Kasir",
        "Total Item",
        "Total Harga",
        "Metode Bayar",
        "Uang Bayar",
        "Kembalian",
        "Catatan"
    )

    private fun getReportsDirectory(context: Context): File {
        return File(context.filesDir, "reports").apply {
            if (!exists()) mkdirs()
        }
    }

    /**
     * Menyimpan daftar transaksi ke file CSV lokal (RFC 4180 escaping) di Dispatchers.IO.
     * Pola nama file: laporan_yyyyMMdd_HHmmss.csv
     */
    suspend fun saveSalesReportCsv(
        context: Context,
        transactions: List<SalesExportRow>,
        periodLabel: String
    ): Result<LocalCsvReportFile> = withContext(Dispatchers.IO) {
        try {
            val reportsDir = getReportsDirectory(context)
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val sanitizedPeriod = periodLabel.uppercase(Locale.US).filter { it.isLetterOrDigit() }
            val baseName = if (sanitizedPeriod.isNotBlank() && sanitizedPeriod != "ALL") {
                "laporan_${timestamp}_$sanitizedPeriod"
            } else {
                "laporan_$timestamp"
            }

            var targetFile = File(reportsDir, "$baseName.csv")
            var suffix = 1
            while (targetFile.exists()) {
                targetFile = File(reportsDir, "${baseName}_$suffix.csv")
                suffix++
            }

            val csvBuilder = StringBuilder()
            csvBuilder.appendLine(CSV_REPORT_HEADERS.joinToString(",") { escapeCsvField(it) })

            for (tx in transactions) {
                val formattedDate = DateFormatter.formatIsoToIndonesian(tx.createdAt)
                val rowValues = listOf(
                    tx.kodeInvoice,
                    formattedDate,
                    tx.namaPelanggan?.ifBlank { null } ?: "Pelanggan Umum",
                    tx.namaKasir?.ifBlank { null } ?: "Kasir Toko",
                    tx.totalItem.toString(),
                    formatCsvNumber(tx.totalHarga),
                    tx.metodePembayaran.ifBlank { "TUNAI" },
                    formatCsvNumber(tx.uangBayar),
                    formatCsvNumber(tx.kembalian),
                    tx.catatan.orEmpty()
                )
                csvBuilder.appendLine(rowValues.joinToString(",") { escapeCsvField(it) })
            }

            targetFile.writeText(csvBuilder.toString(), Charsets.UTF_8)

            Result.success(
                LocalCsvReportFile(
                    fileName = targetFile.name,
                    filePath = targetFile.absolutePath,
                    fileSizeBytes = targetFile.length(),
                    lastModifiedMillis = targetFile.lastModified(),
                    rowCount = transactions.size
                )
            )
        } catch (e: Exception) {
            Result.failure(Exception("Gagal menyimpan berkas CSV: ${e.localizedMessage ?: "Kesalahan I/O"}"))
        }
    }

    /**
     * Mengambil daftar seluruh file laporan CSV lokal di context.filesDir/reports (terbaru di atas).
     */
    suspend fun listSavedCsvReports(context: Context): List<LocalCsvReportFile> = withContext(Dispatchers.IO) {
        try {
            val reportsDir = getReportsDirectory(context)
            val files = reportsDir.listFiles { file ->
                file.isFile && file.name.endsWith(".csv", ignoreCase = true)
            } ?: return@withContext emptyList()

            files.sortedByDescending { it.lastModified() }.map { file ->
                val rowCount = runCatching {
                    val content = file.readText(Charsets.UTF_8)
                    val parsed = parseCsvContent(content)
                    if (parsed.rows.size > 1) parsed.rows.size - 1 else 0
                }.getOrDefault(0)

                LocalCsvReportFile(
                    fileName = file.name,
                    filePath = file.absolutePath,
                    fileSizeBytes = file.length(),
                    lastModifiedMillis = file.lastModified(),
                    rowCount = rowCount
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    /**
     * Membaca dan mem-parsing file CSV lokal secara aman (mendukung tanda kutip RFC 4180).
     */
    suspend fun readAndParseCsvReport(filePath: String): Result<ParsedCsvReport> = withContext(Dispatchers.IO) {
        try {
            val file = File(filePath)
            if (!file.exists() || !file.isFile) {
                return@withContext Result.failure(Exception("Berkas laporan tidak ditemukan atau telah dihapus."))
            }
            if (!file.canRead()) {
                return@withContext Result.failure(Exception("Berkas laporan tidak dapat dibaca."))
            }
            if (file.length() == 0L) {
                return@withContext Result.failure(Exception("Berkas laporan CSV kosong."))
            }

            val content = file.readText(Charsets.UTF_8)
            if (content.isBlank()) {
                return@withContext Result.failure(Exception("Isi berkas laporan CSV kosong."))
            }

            val parseResult = parseCsvContent(content)
            if (parseResult.hasUnclosedQuote || parseResult.rows.isEmpty()) {
                return@withContext Result.failure(Exception("Format berkas CSV rusak atau tidak valid."))
            }

            val headers = parseResult.rows.first()
            if (headers.isEmpty() || headers.all { it.isBlank() }) {
                return@withContext Result.failure(Exception("Header kolom pada berkas CSV tidak ditemukan."))
            }

            val expectedCols = headers.size
            val dataRows = parseResult.rows.drop(1).map { row ->
                when {
                    row.size == expectedCols -> row
                    row.size < expectedCols -> row + List(expectedCols - row.size) { "" }
                    else -> row.take(expectedCols)
                }
            }

            Result.success(
                ParsedCsvReport(
                    fileName = file.name,
                    headers = headers,
                    rows = dataRows,
                    totalRows = dataRows.size
                )
            )
        } catch (e: Exception) {
            Result.failure(Exception("Gagal membaca berkas CSV: ${e.localizedMessage ?: "Format tidak valid"}"))
        }
    }

    /**
     * Menghapus file laporan CSV secara aman (memastikan file berada di dalam context.filesDir/reports).
     */
    suspend fun deleteCsvReport(context: Context, filePath: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val reportsDir = getReportsDirectory(context).canonicalFile
            val targetFile = File(filePath).canonicalFile
            val reportsPrefix = reportsDir.path.let { if (it.endsWith(File.separator)) it else it + File.separator }
            if (!targetFile.path.startsWith(reportsPrefix)) {
                return@withContext false
            }
            targetFile.exists() && targetFile.isFile && targetFile.delete()
        } catch (_: Exception) {
            false
        }
    }

    private fun escapeCsvField(value: String?): String {
        val raw = value.orEmpty()
        val needsQuotes = raw.contains(',') || raw.contains('"') || raw.contains('\n') || raw.contains('\r')
        return if (needsQuotes) {
            "\"${raw.replace("\"", "\"\"")}\""
        } else {
            raw
        }
    }

    private fun formatCsvNumber(amount: Double): String {
        return if (amount % 1.0 == 0.0) {
            amount.toLong().toString()
        } else {
            amount.toString()
        }
    }

    private data class CsvParseResult(
        val rows: List<List<String>>,
        val hasUnclosedQuote: Boolean
    )

    private fun parseCsvContent(content: String): CsvParseResult {
        val cleaned = content
            .removePrefix("\uFEFF")
            .replace("\r\n", "\n")
            .replace('\r', '\n')

        val rows = mutableListOf<List<String>>()
        var currentRow = mutableListOf<String>()
        val currentField = StringBuilder()
        var inQuotes = false
        var i = 0
        val len = cleaned.length

        while (i < len) {
            val c = cleaned[i]
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < len && cleaned[i + 1] == '"') {
                        currentField.append('"')
                        i++
                    } else {
                        inQuotes = false
                    }
                } else {
                    currentField.append(c)
                }
            } else {
                when (c) {
                    '"' -> inQuotes = true
                    ',' -> {
                        currentRow.add(currentField.toString())
                        currentField.clear()
                    }
                    '\n' -> {
                        currentRow.add(currentField.toString())
                        currentField.clear()
                        if (currentRow.any { it.isNotEmpty() } || currentRow.size > 1) {
                            rows.add(currentRow)
                        }
                        currentRow = mutableListOf()
                    }
                    else -> currentField.append(c)
                }
            }
            i++
        }

        if (currentField.isNotEmpty() || currentRow.isNotEmpty()) {
            currentRow.add(currentField.toString())
            if (currentRow.any { it.isNotEmpty() } || currentRow.size > 1) {
                rows.add(currentRow)
            }
        }

        return CsvParseResult(rows = rows, hasUnclosedQuote = inQuotes)
    }
}
