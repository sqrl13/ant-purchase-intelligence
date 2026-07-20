package com.ant.intelligence.domain

enum class Confidence { HIGH, MEDIUM, CHECK_THIS }

data class ReceiptItem(
    val id: String,
    val rawName: String,
    val normalizedName: String,
    val lineTotal: Double,
    val category: String,
    val confidence: Confidence,
    val userCorrected: Boolean = false,
)

data class ReceiptDraft(
    val merchant: String,
    val purchaseDate: String,
    val currencyCode: String = "EUR",
    val total: Double,
    val items: List<ReceiptItem>,
)

data class TotalValidation(
    val receiptTotal: Double,
    val itemTotal: Double,
    val difference: Double,
    val matches: Boolean,
)

data class PurchaseEvent(
    val date: String,
    val week: Int,
    val weekday: String,
    val amount: Double,
    val receiptLabel: String,
)

data class WeekdayPattern(
    val weekday: String,
    val evidenceCount: Int,
    val weekCount: Int,
    val targetAverage: Double,
    val comparisonAverage: Double,
    val changePercent: Int,
    val confidence: Confidence,
)

data class Discovery(
    val metric: String,
    val title: String,
    val evidence: String,
    val kind: String,
)
