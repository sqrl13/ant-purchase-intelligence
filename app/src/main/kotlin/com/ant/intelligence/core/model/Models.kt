package com.ant.intelligence.core.model

import kotlinx.serialization.Serializable

enum class ReceiptStatus { DRAFT, PROCESSING, REVIEW, CONFIRMED, FAILED }
enum class Confidence { HIGH, MEDIUM, CHECK_THIS }

@Serializable
data class ExtractedField<T>(val value: T, val confidence: Double)

@Serializable
data class ReceiptFieldConfidences(
    val address: Double = 0.0,
    val purchaseTime: Double = 0.0,
    val currency: Double = 0.0,
    val subtotal: Double = 0.0,
    val tax: Double = 0.0,
    val discount: Double = 0.0,
    val total: Double = 0.0,
    val loyaltyIdentifier: Double = 0.0,
    val receiptNumber: Double = 0.0,
    val paymentMethodCategory: Double = 0.0,
) {
    fun validated(): ReceiptFieldConfidences {
        require(listOf(address, purchaseTime, currency, subtotal, tax, discount, total, loyaltyIdentifier, receiptNumber, paymentMethodCategory).all { it in 0.0..1.0 })
        return this
    }
}

@Serializable
data class DocumentOverlapAssessment(
    val firstImageIndex: Int,
    val secondImageIndex: Int,
    val overlapDetected: Boolean? = null,
    val confidence: Double = 0.0,
) {
    fun validated(sourceCount: Int): DocumentOverlapAssessment {
        require(firstImageIndex in 0 until sourceCount)
        require(secondImageIndex == firstImageIndex + 1 && secondImageIndex < sourceCount)
        require(confidence in 0.0..1.0)
        return this
    }
}

@Serializable
data class DocumentCoverage(
    val sourceCount: Int = 1,
    val topVisible: Boolean? = null,
    val bottomVisible: Boolean? = null,
    val multipleReceiptsDetected: Boolean? = null,
    val confidence: Double = 0.0,
    val overlapPairs: List<DocumentOverlapAssessment> = emptyList(),
) {
    fun validated(): DocumentCoverage {
        require(sourceCount in 1..6)
        require(confidence in 0.0..1.0)
        require(overlapPairs.size <= 5)
        overlapPairs.forEach { it.validated(sourceCount) }
        require(overlapPairs.map { it.firstImageIndex to it.secondImageIndex }.distinct().size == overlapPairs.size)
        return this
    }
}

@Serializable
data class ExtractedReceiptItem(
    val rawName: String,
    val normalizedName: String? = null,
    val quantity: Double = 1.0,
    val unit: String? = "item",
    val unitPrice: Double? = null,
    val lineTotal: Double? = null,
    val category: String? = null,
    val confidence: Double = 1.0,
    val brand: String? = null,
    val variant: String? = null,
    val packageCount: Double? = null,
    val packageSize: Double? = null,
    val packageUnit: String? = null,
    val discount: Double? = null,
    val promotion: String? = null,
    val weightedProduct: Boolean = false,
    val returnedProduct: Boolean = false,
    val depositFee: Double? = null,
    val barcode: String? = null,
    val sourceImageIndex: Int = 0,
    val sourceLineIndex: Int? = null,
    val possibleDuplicate: Boolean = false,
)

@Serializable
data class ReceiptExtractionResult(
    val merchant: ExtractedField<String?>,
    val purchaseDate: ExtractedField<String?>,
    val currency: String? = "EUR",
    val subtotal: Double? = null,
    val tax: Double? = null,
    val discount: Double? = null,
    val total: Double? = null,
    val items: List<ExtractedReceiptItem>,
    val warnings: List<String> = emptyList(),
    val merchantRawName: String? = null,
    val address: String? = null,
    val purchaseTime: String? = null,
    val loyaltyIdentifier: String? = null,
    val receiptNumber: String? = null,
    val paymentMethodCategory: String? = null,
    val fieldConfidences: ReceiptFieldConfidences = ReceiptFieldConfidences(),
    val documentCoverage: DocumentCoverage = DocumentCoverage(),
    val extractionVersion: String = "receipt-v3",
) {
    fun validated(): ReceiptExtractionResult {
        require(merchant.confidence in 0.0..1.0)
        require(purchaseDate.confidence in 0.0..1.0)
        fieldConfidences.validated()
        documentCoverage.validated()
        require(currency?.length == 3)
        require(total == null || total >= 0.0 || items.any { it.returnedProduct })
        require(items.isNotEmpty() && items.size <= 250)
        require(items.all {
            it.rawName.isNotBlank() && it.quantity > 0 &&
                ((it.lineTotal ?: 0.0) >= 0 || it.returnedProduct) && (it.discount ?: 0.0) >= 0 &&
                (it.depositFee ?: 0.0) >= 0 && it.confidence in 0.0..1.0 &&
                it.sourceImageIndex in 0..5 && (it.sourceLineIndex == null || it.sourceLineIndex >= 0)
        })
        return this
    }
}

fun ReceiptExtractionResult.withDocumentCoverageWarnings(expectedSourceCount: Int): ReceiptExtractionResult {
    require(expectedSourceCount in 1..6)
    val coverageWarnings = buildList {
        if (documentCoverage.sourceCount != expectedSourceCount) {
            add("ANT could not verify that every selected page was included. Check all source pages in review.")
        }
        when (documentCoverage.topVisible) {
            false -> add("The beginning of the receipt may be missing. Check that the merchant and first printed lines are visible.")
            null -> add("ANT could not verify the beginning of the receipt. Check the top edge before confirming.")
            true -> Unit
        }
        when (documentCoverage.bottomVisible) {
            false -> add("The end of the receipt may be missing. Check that the total and footer are visible.")
            null -> add("ANT could not verify the end of the receipt. Check the total and bottom edge before confirming.")
            true -> Unit
        }
        if (documentCoverage.multipleReceiptsDetected == true) {
            add("More than one receipt may be present. Process each receipt separately.")
        }
        if (expectedSourceCount > 1) {
            (0 until expectedSourceCount - 1).forEach { firstIndex ->
                val pair = documentCoverage.overlapPairs.firstOrNull { it.firstImageIndex == firstIndex && it.secondImageIndex == firstIndex + 1 }
                when {
                    pair == null -> add("ANT could not check the overlap between pages ${firstIndex + 1} and ${firstIndex + 2}. Verify that no lines are missing.")
                    pair.overlapDetected == false -> add("A gap may exist between pages ${firstIndex + 1} and ${firstIndex + 2}. Add or retake an overlapping photo.")
                    pair.overlapDetected == null || pair.confidence < 0.7 -> add("The overlap between pages ${firstIndex + 1} and ${firstIndex + 2} is uncertain. Verify the transition in review.")
                }
            }
        }
    }
    return copy(warnings = (warnings + coverageWarnings).distinct())
}

fun ReceiptExtractionResult.markOverlapDuplicates(): ReceiptExtractionResult {
    val duplicateKeys = items.groupBy { "${it.rawName.uppercase().replace(Regex("\\s+"), " ").trim()}|${it.lineTotal}" }
        .filterValues { candidates -> candidates.map { it.sourceImageIndex }.distinct().size > 1 }
        .keys
    if (duplicateKeys.isEmpty()) return this
    val updated = items.map { item ->
        val key = "${item.rawName.uppercase().replace(Regex("\\s+"), " ").trim()}|${item.lineTotal}"
        if (key in duplicateKeys) item.copy(possibleDuplicate = true) else item
    }
    return copy(items = updated, warnings = warnings + "Possible repeated lines were found in overlapping pages. Keep only the purchased occurrences during review.")
}

data class Money(val cents: Long, val currency: String = "EUR") {
    init { require(currency.length == 3) }
    operator fun plus(other: Money): Money { require(currency == other.currency); return copy(cents = cents + other.cents) }
    fun formatted(): String = "€${cents / 100}.${(cents % 100).toString().padStart(2, '0')}"
}

data class InsightResult(
    val type: String,
    val title: String,
    val summary: String,
    val metric: String,
    val confidence: Double,
    val period: String,
    val calculation: String,
    val limitations: String,
    val evidenceReceiptIds: List<String>,
)

data class ReplenishmentResult(
    val productName: String,
    val earliestEpochDay: Long,
    val latestEpochDay: Long,
    val typicalDays: Int,
    val confidence: Double,
    val sourceReceiptIds: List<String>,
)
