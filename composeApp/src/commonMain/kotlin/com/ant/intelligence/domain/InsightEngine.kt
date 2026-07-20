package com.ant.intelligence.domain

import kotlin.math.abs
import kotlin.math.round

object InsightEngine {
    fun validateTotals(receiptTotal: Double, items: List<ReceiptItem>, tolerance: Double = 0.01): TotalValidation {
        val itemTotal = money(items.sumOf { it.lineTotal })
        val difference = money(receiptTotal - itemTotal)
        return TotalValidation(money(receiptTotal), itemTotal, difference, abs(difference) <= tolerance)
    }

    fun weekdayPattern(events: List<PurchaseEvent>, weekday: String, minimumEvents: Int = 4): WeekdayPattern? {
        val relevant = events.filter { it.weekday == weekday }
        if (relevant.size < minimumEvents || relevant.map { it.week }.distinct().size < 3) return null
        val comparison = events.filterNot { it.weekday == weekday }
        if (comparison.isEmpty()) return null
        val targetAverage = relevant.map { it.amount }.average()
        val comparisonAverage = comparison.map { it.amount }.average()
        val change = round(((targetAverage - comparisonAverage) / comparisonAverage) * 100).toInt()
        return WeekdayPattern(
            weekday = weekday,
            evidenceCount = relevant.size,
            weekCount = relevant.map { it.week }.distinct().size,
            targetAverage = money(targetAverage),
            comparisonAverage = money(comparisonAverage),
            changePercent = change,
            confidence = if (relevant.size >= 8) Confidence.HIGH else Confidence.MEDIUM,
        )
    }

    private fun money(value: Double): Double = round(value * 100) / 100
}
