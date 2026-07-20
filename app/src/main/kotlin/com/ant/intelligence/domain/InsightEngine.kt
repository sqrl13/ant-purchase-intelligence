package com.ant.intelligence.domain

import com.ant.intelligence.core.model.InsightResult
import com.ant.intelligence.core.model.ReplenishmentResult
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.abs
import kotlin.math.roundToInt

data class PurchaseLine(
    val receiptId: String,
    val date: LocalDate,
    val merchant: String,
    val product: String,
    val category: String,
    val quantity: Double,
    val unitPriceCents: Long?,
    val lineTotalCents: Long,
    val packageSize: Double? = null,
    val packageUnit: String? = null,
)

object InsightEngine {
    fun rankInsights(insights: List<InsightResult>, preferredTypes: Set<String> = emptySet()): List<InsightResult> =
        insights.sortedByDescending { insight -> insight.confidence * .55 + minOf(insight.evidenceReceiptIds.size / 10.0, 1.0) * .25 + if (insight.type in preferredTypes) .20 else 0.0 }

    fun validateReceiptTotal(totalCents: Long, items: List<PurchaseLine>, toleranceCents: Long = 1): Long =
        totalCents - items.sumOf { it.lineTotalCents }.also { require(totalCents >= 0 && toleranceCents >= 0) }

    fun detectRecurringSmallExpenses(lines: List<PurchaseLine>, maxUnitCents: Long = 800): List<InsightResult> =
        lines.groupBy { it.product.lowercase() }.mapNotNull { (_, purchases) ->
            if (purchases.size < 3 || purchases.any { it.lineTotalCents > maxUnitCents }) return@mapNotNull null
            val total = purchases.sumOf { it.lineTotalCents }
            val days = ChronoUnit.DAYS.between(purchases.minOf { it.date }, purchases.maxOf { it.date }).coerceAtLeast(28)
            val monthly = (total * 30.44 / days).roundToInt()
            InsightResult("recurring_small_expense", "Small ${purchases.first().product.lowercase()} purchases add up", "${purchases.size} recorded purchases form a recurring expense.", euro(total), .9, "${purchases.minOf { it.date }} – ${purchases.maxOf { it.date }}", "Recorded total ${euro(total)}; monthly equivalent ${euro(monthly.toLong())}; projected annual cost ${euro(monthly * 12L)}.", "Projection assumes the recent purchase rate continues.", purchases.map { it.receiptId }.distinct())
        }.sortedByDescending { it.evidenceReceiptIds.size }

    fun detectWeekdayPattern(lines: List<PurchaseLine>, category: String, weekday: java.time.DayOfWeek): InsightResult? {
        val relevant = lines.filter { it.category.equals(category, true) }
        val target = relevant.filter { it.date.dayOfWeek == weekday }
        val other = relevant.filterNot { it.date.dayOfWeek == weekday }
        if (target.size < 4 || target.map { it.date }.distinct().size < 4 || other.size < 3) return null
        val targetAverage = target.sumOf { it.lineTotalCents }.toDouble() / target.size
        val otherAverage = other.sumOf { it.lineTotalCents }.toDouble() / other.size
        if (otherAverage <= 0) return null
        val change = ((targetAverage - otherAverage) / otherAverage * 100).roundToInt()
        if (abs(change) < 15) return null
        return InsightResult("weekday_pattern", "${weekday.name.lowercase().replaceFirstChar { it.uppercase() }} ${category.lowercase()} purchases were ${abs(change)}% ${if (change >= 0) "higher" else "lower"}", "A consistent pattern was detected across ${target.map { it.date }.distinct().size} dates.", "${if (change >= 0) "+" else ""}$change%", .82, "${relevant.minOf { it.date }} – ${relevant.maxOf { it.date }}", "${weekday.name.lowercase().replaceFirstChar { it.uppercase() }} average ${euro(targetAverage.roundToInt().toLong())}; other-day average ${euro(otherAverage.roundToInt().toLong())}; difference $change%.", "ANT only analyzes confirmed receipts you provide.", (target + other).map { it.receiptId }.distinct())
    }

    fun calculateCategoryConcentration(lines: List<PurchaseLine>): List<InsightResult> {
        val total = lines.sumOf { it.lineTotalCents }
        if (total <= 0) return emptyList()
        return lines.groupBy { it.category }.mapNotNull { (category, rows) ->
            val categoryTotal = rows.sumOf { it.lineTotalCents }
            val percentage = (categoryTotal * 100.0 / total).roundToInt()
            if (percentage < 10) null else InsightResult("category_concentration", "$category represents $percentage% of recorded purchases", "Based on confirmed receipt line totals.", "$percentage%", .95, "${lines.minOf { it.date }} – ${lines.maxOf { it.date }}", "${euro(categoryTotal)} divided by ${euro(total)} = $percentage%.", "Missing receipts can change the proportion.", rows.map { it.receiptId }.distinct())
        }.sortedByDescending { it.metric.removeSuffix("%").toInt() }
    }

    fun calculateProductPriceTrend(lines: List<PurchaseLine>, productName: String): InsightResult? {
        val comparable = lines.filter { it.product.equals(productName, true) && it.unitPriceCents != null }.sortedBy { it.date }
        if (comparable.size < 3) return null
        val first = comparable.take(comparable.size / 2).mapNotNull { it.unitPriceCents }.average()
        val last = comparable.takeLast((comparable.size + 1) / 2).mapNotNull { it.unitPriceCents }.average()
        if (first <= 0) return null
        val change = ((last - first) / first * 100).roundToInt()
        if (abs(change) < 3) return null
        return InsightResult("price_trend", "$productName is ${abs(change)}% ${if (change > 0) "more expensive" else "less expensive"}", "Compared across equivalent recorded packages.", "${if (change > 0) "+" else ""}$change%", .85, "${comparable.first().date} – ${comparable.last().date}", "Earlier average ${euro(first.roundToInt().toLong())}; recent average ${euro(last.roundToInt().toLong())}.", "Store promotions and missing receipts can affect the comparison.", comparable.map { it.receiptId }.distinct())
    }

    fun calculateAnnualizedProjection(recordedCents: Long, observedDays: Long): Long {
        require(recordedCents >= 0 && observedDays >= 28)
        return (recordedCents * 365.0 / observedDays).roundToInt().toLong()
    }

    fun calculatePurchaseIntervals(dates: List<LocalDate>): List<Long> = dates.distinct().sorted().zipWithNext { a, b -> ChronoUnit.DAYS.between(a, b) }.filter { it > 0 }

    fun predictReplenishmentRange(lines: List<PurchaseLine>, productName: String): ReplenishmentResult? {
        val productLines = lines.filter { it.product.equals(productName, true) }.sortedBy { it.date }
        val intervals = calculatePurchaseIntervals(productLines.map { it.date })
        if (intervals.size < 3) return null
        val sorted = intervals.sorted()
        val median = sorted[sorted.size / 2]
        val filtered = sorted.filter { it in (median / 2).coerceAtLeast(1)..(median * 2).coerceAtLeast(2) }
        val typical = filtered.average().roundToInt().coerceAtLeast(1)
        val spread = (filtered.maxOrNull()!! - filtered.minOrNull()!!).toInt().coerceAtLeast(2)
        val last = productLines.last().date
        return ReplenishmentResult(productName, last.plusDays((typical - spread / 2).coerceAtLeast(1).toLong()).toEpochDay(), last.plusDays((typical + spread / 2).toLong()).toEpochDay(), typical, if (intervals.size >= 5 && spread <= 3) .86 else .68, productLines.map { it.receiptId }.distinct())
    }

    private fun euro(cents: Long) = "€${cents / 100}.${(cents % 100).toString().padStart(2, '0')}"
}
