package com.example.finalproject.utils

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import java.text.DecimalFormat

object CurrencyFormatter {

    fun formatRupiah(amount: Double): String {
        val formatter = DecimalFormat("#,###")
        val formatted = formatter.format(amount).replace(',', '.')
        return "Rp $formatted"
    }

    fun formatNumber(amount: Double): String {
        val formatter = DecimalFormat("#,###")
        return formatter.format(amount).replace(',', '.')
    }
}

/**
 * VisualTransformation pemisah ribuan dengan titik (.) khas Indonesia untuk input numerik
 */
class ThousandSeparatorVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text.filter { it.isDigit() }
        if (raw.isEmpty()) {
            return TransformedText(text, OffsetMapping.Identity)
        }

        val formattedBuilder = StringBuilder()
        val len = raw.length
        for (i in 0 until len) {
            formattedBuilder.append(raw[i])
            val remaining = len - 1 - i
            if (remaining > 0 && remaining % 3 == 0) {
                formattedBuilder.append('.')
            }
        }
        val formattedString = formattedBuilder.toString()

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                val clamped = offset.coerceIn(0, raw.length)
                var dotsCount = 0
                for (i in 0 until clamped) {
                    val remaining = len - 1 - i
                    if (remaining > 0 && remaining % 3 == 0 && i < clamped - 1) {
                        dotsCount++
                    }
                }
                return (clamped + dotsCount).coerceIn(0, formattedString.length)
            }

            override fun transformedToOriginal(offset: Int): Int {
                val clamped = offset.coerceIn(0, formattedString.length)
                var originalOffset = 0
                for (i in 0 until clamped) {
                    if (formattedString[i] != '.') {
                        originalOffset++
                    }
                }
                return originalOffset.coerceIn(0, raw.length)
            }
        }

        return TransformedText(AnnotatedString(formattedString), offsetMapping)
    }
}
