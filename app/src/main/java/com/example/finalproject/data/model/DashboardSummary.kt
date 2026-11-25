package com.example.finalproject.data.model

import com.google.gson.annotations.SerializedName

data class DashboardSummary(
    @SerializedName("today_revenue")
    val todayRevenue: Double = 0.0,
    @SerializedName("today_tx_count")
    val todayTxCount: Int = 0,
    @SerializedName("total_variants")
    val totalVariants: Int = 0,
    @SerializedName("critical_stock_count")
    val criticalStockCount: Int = 0,
    @SerializedName("trend_percent")
    val trendPercent: Double = 0.0,
    @SerializedName("recent_transactions")
    val recentTransactions: List<RecentTransactionDto> = emptyList()
)

data class RecentTransactionDto(
    @SerializedName("id")
    val id: String = "",
    @SerializedName("invoice_number")
    val invoiceNumber: String = "",
    @SerializedName("customer_name")
    val customerName: String? = null,
    @SerializedName("total_items")
    val totalItems: Int = 0,
    @SerializedName("total_amount")
    val totalAmount: Double = 0.0,
    @SerializedName("payment_method")
    val paymentMethod: String = "TUNAI",
    @SerializedName("cashier_name")
    val cashierName: String? = null,
    @SerializedName("created_at")
    val createdAt: String = ""
)
