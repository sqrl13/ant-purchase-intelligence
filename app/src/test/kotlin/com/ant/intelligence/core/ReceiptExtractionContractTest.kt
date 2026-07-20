package com.ant.intelligence.core

import com.ant.intelligence.core.model.ExtractedField
import com.ant.intelligence.core.model.ExtractedReceiptItem
import com.ant.intelligence.core.model.DocumentCoverage
import com.ant.intelligence.core.model.DocumentOverlapAssessment
import com.ant.intelligence.core.model.ReceiptExtractionResult
import com.ant.intelligence.core.model.markOverlapDuplicates
import com.ant.intelligence.core.model.withDocumentCoverageWarnings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class ReceiptExtractionContractTest {
    @Test fun exactLinesAcrossOverlappingPagesAreMarkedForReview() {
        val result = receipt(
            ExtractedReceiptItem("YOG NAT 4X125", "Natural yoghurt", lineTotal = 2.40, sourceImageIndex = 0, sourceLineIndex = 18),
            ExtractedReceiptItem("YOG NAT 4X125", "Natural yoghurt", lineTotal = 2.40, sourceImageIndex = 1, sourceLineIndex = 1),
        ).markOverlapDuplicates()
        assertTrue(result.items.all { it.possibleDuplicate })
        assertTrue(result.warnings.any { it.contains("overlapping pages") })
    }

    @Test fun repeatedQuantityOnTheSamePageIsNotTreatedAsStitchingOverlap() {
        val result = receipt(
            ExtractedReceiptItem("MILK", "Milk", lineTotal = 1.20, sourceImageIndex = 0, sourceLineIndex = 3),
            ExtractedReceiptItem("MILK", "Milk", lineTotal = 1.20, sourceImageIndex = 0, sourceLineIndex = 4),
        ).markOverlapDuplicates()
        assertEquals(0, result.items.count { it.possibleDuplicate })
    }

    @Test fun sourceIndexOutsideSixPageLimitIsRejected() {
        assertThrows(IllegalArgumentException::class.java) { receipt(ExtractedReceiptItem("A", lineTotal = 1.0, sourceImageIndex = 6)).validated() }
    }

    @Test fun uncertainOrMissingCoverageBecomesAnExplicitReviewWarning() {
        val result = receipt(ExtractedReceiptItem("A", lineTotal = 1.0, sourceImageIndex = 0)).copy(
            documentCoverage = DocumentCoverage(
                sourceCount = 3,
                topVisible = false,
                bottomVisible = null,
                multipleReceiptsDetected = false,
                confidence = .6,
                overlapPairs = listOf(DocumentOverlapAssessment(0, 1, true, .95), DocumentOverlapAssessment(1, 2, false, .9)),
            ),
        ).validated().withDocumentCoverageWarnings(3)
        assertTrue(result.warnings.any { it.contains("beginning") })
        assertTrue(result.warnings.any { it.contains("end") })
        assertTrue(result.warnings.any { it.contains("gap") && it.contains("2") && it.contains("3") })
    }

    @Test fun completeConfidentCoverageAddsNoWarning() {
        val result = receipt(ExtractedReceiptItem("A", lineTotal = 1.0)).copy(
            documentCoverage = DocumentCoverage(1, true, true, false, .98),
        ).validated().withDocumentCoverageWarnings(1)
        assertTrue(result.warnings.isEmpty())
    }

    private fun receipt(vararg items: ExtractedReceiptItem) = ReceiptExtractionResult(
        merchant = ExtractedField("Store", 1.0), purchaseDate = ExtractedField("2026-07-15", 1.0), total = items.sumOf { it.lineTotal ?: 0.0 }, items = items.toList(),
    )
}
