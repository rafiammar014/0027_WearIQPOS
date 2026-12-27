package com.example.finalproject.ui.screens.ai_insight

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.finalproject.data.model.AiInsight
import com.example.finalproject.ui.components.bounceClick
import com.example.finalproject.ui.theme.AmberGold
import com.example.finalproject.ui.theme.SageMint
import com.example.finalproject.ui.theme.SkyAzure
import com.example.finalproject.ui.theme.SoftLavender
import com.example.finalproject.ui.theme.SunsetCoral
import com.example.finalproject.ui.theme.SunsetPeach
import com.example.finalproject.ui.theme.TextMuted
import com.example.finalproject.ui.theme.TextPrimary
import com.example.finalproject.ui.theme.TextSecondary
import com.example.finalproject.ui.theme.TwilightNavy
import com.example.finalproject.utils.CurrencyFormatter
import com.google.gson.JsonObject
import java.util.Locale

data class InsightMetricsSnapshot(
    val totalRevenue: Double? = null,
    val totalTransactions: Int? = null,
    val avgTransaction: Double? = null,
    val topProducts: List<InsightTopProduct> = emptyList(),
    val lowStockCount: Int = 0
)

data class InsightTopProduct(
    val name: String,
    val qtySold: Int,
    val revenue: Double
)

data class InsightSection(
    val title: String,
    val body: String,
    val isRecommendation: Boolean = false
)

fun parseInsightMetrics(insight: AiInsight): InsightMetricsSnapshot {
    val root = try {
        insight.konteksDataJson?.takeIf { it.isJsonObject }?.asJsonObject
    } catch (_: Exception) {
        null
    } ?: return InsightMetricsSnapshot()

    val summaryObj = root.getAsJsonObjectOrNull("ringkasanOmzet")
    val totalRevenue = summaryObj?.getDoubleOrNull("total_pendapatan")
    val totalTx = summaryObj?.getIntOrNull("total_transaksi")
    val avgTx = summaryObj?.getDoubleOrNull("rata_rata_transaksi")
        ?: if (totalRevenue != null && totalTx != null && totalTx > 0) totalRevenue / totalTx else null

    val topProducts = buildList {
        val arr = try {
            root.get("produkTerlaris")?.takeIf { it.isJsonArray }?.asJsonArray
        } catch (_: Exception) {
            null
        }
        arr?.forEach { elem ->
            val obj = try {
                elem.takeIf { it.isJsonObject }?.asJsonObject
            } catch (_: Exception) {
                null
            } ?: return@forEach
            val name = obj.getStringOrNull("nama_produk").orEmpty().ifBlank {
                obj.getStringOrNull("kode_sku").orEmpty()
            }
            val qty = obj.getIntOrNull("total_terjual") ?: 0
            val rev = obj.getDoubleOrNull("total_omzet") ?: 0.0
            if (name.isNotBlank()) {
                add(InsightTopProduct(name = name, qtySold = qty, revenue = rev))
            }
        }
    }

    val lowStockCount = try {
        root.get("stokKritis")?.takeIf { it.isJsonArray }?.asJsonArray?.size() ?: 0
    } catch (_: Exception) {
        0
    }

    return InsightMetricsSnapshot(
        totalRevenue = totalRevenue,
        totalTransactions = totalTx,
        avgTransaction = avgTx,
        topProducts = topProducts,
        lowStockCount = lowStockCount
    )
}

fun parseInsightSections(rawText: String): List<InsightSection> {
    val cleaned = rawText
        .replace(Regex("[*#`]+"), "")
        .replace("\r\n", "\n")
        .trim()
    if (cleaned.isBlank()) return emptyList()

    // Split on numbered headers (e.g., "1. Ringkasan...", "2. Produk...") or blank lines
    val lines = cleaned.lines().map { it.trim() }.filter { it.isNotBlank() }
    val sections = mutableListOf<InsightSection>()
    var currentTitle = "Ringkasan Analisis"
    val currentBody = mutableListOf<String>()

    val headingRegex = Regex("^(\\d+[.)]|[-•]\\s*[A-Z]{2,}|[A-Z][A-Z\\s&/()\\-]{4,}:)\\s*(.*)$")

    fun flush() {
        val text = currentBody.joinToString("\n").trim()
        if (text.isNotBlank()) {
            val isRec = currentTitle.contains("rekomendasi", ignoreCase = true) ||
                currentTitle.contains("tindakan", ignoreCase = true) ||
                currentTitle.contains("saran", ignoreCase = true) ||
                currentTitle.contains("restock", ignoreCase = true)
            sections.add(
                InsightSection(
                    title = currentTitle.trim().trimEnd(':'),
                    body = text,
                    isRecommendation = isRec
                )
            )
        }
        currentBody.clear()
    }

    for (line in lines) {
        val match = headingRegex.find(line)
        val looksLikeNumberedHeader = Regex("^\\d+[.)]\\s+.{3,64}$").matches(line) &&
            !line.endsWith(".")
        if (looksLikeNumberedHeader) {
            flush()
            currentTitle = line.replace(Regex("^\\d+[.)]\\s+"), "").trim().trimEnd(':')
        } else if (match != null && line.length <= 68 && line.contains(":")) {
            flush()
            currentTitle = line.substringBefore(":").replace(Regex("^\\d+[.)]\\s*"), "").trim()
            val remainder = line.substringAfter(":").trim()
            if (remainder.isNotBlank()) currentBody.add(remainder)
        } else {
            currentBody.add(line)
        }
    }
    flush()

    // Fallback when AI returns one long blob of text without headings: split into ~2 paragraphs
    if (sections.size == 1 && sections.first().body.length > 260) {
        val sentences = sections.first().body.split(Regex("(?<=[.!?])\\s+"))
        if (sentences.size >= 4) {
            val mid = sentences.size / 2
            return listOf(
                InsightSection("Ringkasan Utama", sentences.take(mid).joinToString(" ")),
                InsightSection("Rekomendasi Lanjutan", sentences.drop(mid).joinToString(" "), isRecommendation = true)
            )
        }
    }

    return sections
}

@Composable
fun InsightKpiMetricsRow(
    metrics: InsightMetricsSnapshot,
    modifier: Modifier = Modifier
) {
    if (metrics.totalRevenue == null && metrics.totalTransactions == null) return

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        InsightMetricTile(
            label = "Omzet",
            value = formatCompactRupiah(metrics.totalRevenue ?: 0.0),
            accent = SageMint,
            modifier = Modifier.weight(1f)
        )
        InsightMetricTile(
            label = "Transaksi",
            value = "${metrics.totalTransactions ?: 0}",
            accent = SkyAzure,
            modifier = Modifier.weight(0.78f)
        )
        InsightMetricTile(
            label = "Rata-rata",
            value = formatCompactRupiah(metrics.avgTransaction ?: 0.0),
            accent = SunsetPeach,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun InsightMetricTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(accent.copy(alpha = 0.12f))
            .padding(horizontal = 12.dp, vertical = 12.dp)
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            color = TextSecondary,
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.ExtraBold,
            color = accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun InsightTopProductsChart(
    products: List<InsightTopProduct>,
    modifier: Modifier = Modifier
) {
    if (products.isEmpty()) return
    val top = remember(products) { products.take(4) }
    val maxQty = top.maxOfOrNull { it.qtySold }?.coerceAtLeast(1) ?: 1

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(TwilightNavy.copy(alpha = 0.55f))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Produk Terlaris",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        top.forEachIndexed { idx, product ->
            val ratio by animateFloatAsState(
                targetValue = (product.qtySold.toFloat() / maxQty.toFloat()).coerceIn(0.08f, 1f),
                animationSpec = tween(durationMillis = 520 + idx * 80, easing = FastOutSlowInEasing),
                label = "topProductBar_$idx"
            )
            val barBrush = when (idx) {
                0 -> Brush.horizontalGradient(listOf(SunsetCoral, SunsetPeach))
                1 -> Brush.horizontalGradient(listOf(SoftLavender, SkyAzure))
                else -> Brush.horizontalGradient(listOf(SkyAzure.copy(alpha = 0.85f), SageMint.copy(alpha = 0.75f)))
            }

            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = product.name,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${product.qtySold} pcs",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(Color(0x1FFFFFFF))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(ratio)
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(barBrush)
                    )
                }
            }
        }
    }
}

@Composable
fun InsightExpandableSection(
    section: InsightSection,
    initiallyExpanded: Boolean,
    modifier: Modifier = Modifier
) {
    var expanded by remember(section.title) { mutableStateOf(initiallyExpanded) }
    val accent = if (section.isRecommendation) AmberGold else SoftLavender
    val leadingIcon = if (section.isRecommendation) Icons.Rounded.Lightbulb else Icons.Rounded.AutoAwesome

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0x14FFFFFF))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .bounceClick(pressScale = 0.98f) { expanded = !expanded }
                .padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(16.dp)
                )
            }

            Text(
                text = section.title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            Icon(
                imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = if (expanded) "Tutup" else "Buka",
                tint = TextMuted,
                modifier = Modifier.size(20.dp)
            )
        }

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(tween(220)) + fadeIn(tween(180)),
            exit = shrinkVertically(tween(180)) + fadeOut(tween(140))
        ) {
            Text(
                text = section.body,
                fontSize = 13.sp,
                lineHeight = 20.sp,
                color = TextSecondary,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 14.dp, bottom = 14.dp)
            )
        }
    }
}

@Composable
fun InsightLowStockPill(count: Int) {
    if (count <= 0) return
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(AmberGold.copy(alpha = 0.16f))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.WarningAmber,
            contentDescription = null,
            tint = AmberGold,
            modifier = Modifier.size(12.dp)
        )
        Text(
            text = "$count stok kritis",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = AmberGold
        )
    }
}

private fun formatCompactRupiah(value: Double): String {
    return when {
        value >= 1_000_000 -> {
            val jt = value / 1_000_000.0
            val formatted = if (jt % 1.0 == 0.0) jt.toInt().toString() else String.format(Locale.US, "%.1f", jt).replace('.', ',')
            "Rp ${formatted}jt"
        }
        value >= 10_000 -> {
            val rb = (value / 1_000.0).toInt()
            "Rp ${rb}rb"
        }
        else -> CurrencyFormatter.formatRupiah(value)
    }
}

private fun JsonObject.getAsJsonObjectOrNull(key: String): JsonObject? = try {
    get(key)?.takeIf { it.isJsonObject }?.asJsonObject
} catch (_: Exception) {
    null
}

private fun JsonObject.getDoubleOrNull(key: String): Double? = try {
    get(key)?.takeIf { !it.isJsonNull }?.asString?.toDoubleOrNull()
} catch (_: Exception) {
    null
}

private fun JsonObject.getIntOrNull(key: String): Int? = try {
    get(key)?.takeIf { !it.isJsonNull }?.asInt
} catch (_: Exception) {
    null
}

private fun JsonObject.getStringOrNull(key: String): String? = try {
    get(key)?.takeIf { !it.isJsonNull }?.asString
} catch (_: Exception) {
    null
}
