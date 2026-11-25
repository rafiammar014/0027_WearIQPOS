package com.example.finalproject.data.model

import com.google.gson.annotations.SerializedName

data class SalesExportResponseData(
    @SerializedName("period")
    val period: String = "ALL",
    @SerializedName("summary")
    val summary: SalesExportSummary = SalesExportSummary(),
    @SerializedName("transactions")
    val transactions: List<SalesExportRow> = emptyList()
)

data class SalesExportSummary(
    @SerializedName("total_transaksi")
    val totalTransaksi: Int = 0,
    @SerializedName("total_omzet")
    val totalOmzet: Double = 0.0,
    @SerializedName("total_item_terjual")
    val totalItemTerjual: Int = 0
)

data class SalesExportRow(
    @SerializedName("id")
    val id: String = "",
    @SerializedName("kode_invoice")
    val kodeInvoice: String = "",
    @SerializedName("created_at")
    val createdAt: String = "",
    @SerializedName("nama_pelanggan")
    val namaPelanggan: String? = null,
    @SerializedName("nama_kasir")
    val namaKasir: String? = null,
    @SerializedName("total_item")
    val totalItem: Int = 0,
    @SerializedName("total_harga")
    val totalHarga: Double = 0.0,
    @SerializedName("metode_pembayaran")
    val metodePembayaran: String = "TUNAI",
    @SerializedName("uang_bayar")
    val uangBayar: Double = 0.0,
    @SerializedName("kembalian")
    val kembalian: Double = 0.0,
    @SerializedName("catatan")
    val catatan: String? = null,
    @SerializedName("ringkasan_item")
    val ringkasanItem: String? = null
)

data class LocalCsvReportFile(
    val fileName: String,
    val filePath: String,
    val fileSizeBytes: Long,
    val lastModifiedMillis: Long,
    val rowCount: Int
)

data class ParsedCsvReport(
    val fileName: String,
    val headers: List<String>,
    val rows: List<List<String>>,
    val totalRows: Int
)
