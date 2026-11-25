package com.example.finalproject.data.model

import com.google.gson.annotations.SerializedName

data class ProductVariant(
    @SerializedName("id")
    val id: String = "",
    @SerializedName("product_id")
    val productId: String = "",
    @SerializedName("category_id")
    val categoryId: String? = null,
    @SerializedName("sku")
    val sku: String = "",
    @SerializedName("name")
    val name: String = "",
    @SerializedName("size")
    val size: String = "",
    @SerializedName("color")
    val color: String = "",
    @SerializedName("price")
    val price: Double = 0.0,
    @SerializedName("cost_price")
    val costPrice: Double? = null,
    @SerializedName("stock")
    val stock: Int = 0,
    @SerializedName("min_stock")
    val minStock: Int = 5,
    @SerializedName("image_url")
    val imageUrl: String? = null
)
