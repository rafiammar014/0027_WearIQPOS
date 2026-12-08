package com.example.finalproject

import com.example.finalproject.data.model.ProductVariant
import com.example.finalproject.utils.CurrencyFormatter
import com.example.finalproject.utils.DateFormatter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit test lokal untuk utilitas format dan model domain WearIQ POS.
 */
class ExampleUnitTest {

    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun currencyFormatter_formatsIndonesianRupiahCorrectly() {
        assertEquals("Rp 125.000", CurrencyFormatter.formatRupiah(125000.0))
    }

    @Test
    fun dateFormatter_convertsUtcIsoToWibCorrectly() {
        assertEquals(
            "05 Des 2026, 18:30 WIB",
            DateFormatter.formatIsoToIndonesian("2026-12-05T11:30:00.000Z")
        )
        assertEquals("-", DateFormatter.formatIsoToIndonesian(""))
    }

    @Test
    fun productVariant_calculatesMarginAndLowStockCorrectly() {
        val lowStockVariant = ProductVariant(
            id = "1",
            sku = "KMN-LNN-M",
            name = "Kemeja Linen",
            size = "M",
            color = "Putih",
            price = 185000.0,
            costPrice = 120000.0,
            stock = 4,
            minStock = 5
        )
        val safeStockVariant = lowStockVariant.copy(stock = 12)

        val margin = lowStockVariant.price - (lowStockVariant.costPrice ?: 0.0)
        assertEquals(65000.0, margin, 0.001)
        assertTrue(lowStockVariant.stock <= lowStockVariant.minStock)
        assertFalse(safeStockVariant.stock <= safeStockVariant.minStock)
    }
}
