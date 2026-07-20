package com.ant.intelligence.core.model

import kotlinx.serialization.Serializable

@Serializable
enum class DocumentIssueSeverity { WARNING, BLOCKING }

@Serializable
data class DocumentQualityIssue(
    val code: String,
    val message: String,
    val recoveryAction: String,
    val severity: DocumentIssueSeverity,
)

@Serializable
data class DocumentQualityReport(
    val width: Int? = null,
    val height: Int? = null,
    val meanLuminance: Double? = null,
    val contrast: Double? = null,
    val edgeEnergy: Double? = null,
    val issues: List<DocumentQualityIssue> = emptyList(),
) {
    val hasBlockingIssue: Boolean get() = issues.any { it.severity == DocumentIssueSeverity.BLOCKING }
}

data class ReceiptDocumentInput(
    val bytes: ByteArray,
    val mimeType: String,
    val pageIndex: Int,
)

data class ReceiptSourceDraft(
    val uri: String,
    val mimeType: String,
    val pageIndex: Int,
    val sha256: String,
    val qualityReport: DocumentQualityReport,
)

