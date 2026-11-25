package com.example.finalproject.data.model

import com.google.gson.annotations.SerializedName

data class Transaction(
    @SerializedName("id")
    val id: String = "",
    @SerializedName("invoice_number")
    val invoiceNumber: String = "",
    @SerializedName("cashier_id")
    val cashierId: String = "",
    @SerializedName("cashier_name")
    val cashierName: String? = null,
    @SerializedName("customer_name")
    val customerName: String? = null,
    @SerializedName("total_amount")
    val totalAmount: Double = 0.0,
    @SerializedName("payment_method")
    val paymentMethod: String = "TUNAI",
    @SerializedName("amount_paid")
    val amountPaid: Double = 0.0,
    @SerializedName("change")
    val change: Double = 0.0,
    @SerializedName("note")
    val note: String? = null,
    @SerializedName("created_at")
    val createdAt: String = "",
    @SerializedName("items")
    val items: List<TransactionItem> = emptyList()
)

data class TransactionItem(
    @SerializedName("variant_id")
    val variantId: String = "",
    @SerializedName("product_name")
    val productName: String = "",
    @SerializedName("quantity")
    val quantity: Int = 0,
    @SerializedName("unit_price")
    val unitPrice: Double = 0.0,
    @SerializedName("subtotal")
    val subtotal: Double = 0.0
)

data class CreateTransactionRequest(
    @SerializedName("customer_name")
    val customerName: String = "Umum",
    @SerializedName("payment_method")
    val paymentMethod: String = "TUNAI",
    @SerializedName("total_amount")
    val totalAmount: Double,
    @SerializedName("amount_paid")
    val amountPaid: Double,
    @SerializedName("change")
    val change: Double,
    @SerializedName("note")
    val note: String? = null,
    @SerializedName("items")
    val items: List<CreateTransactionItemRequest>
)

data class CreateTransactionItemRequest(
    @SerializedName("variant_id")
    val variantId: String,
    @SerializedName("product_name")
    val productName: String,
    @SerializedName("quantity")
    val quantity: Int,
    @SerializedName("unit_price")
    val unitPrice: Double,
    @SerializedName("subtotal")
    val subtotal: Double
)
