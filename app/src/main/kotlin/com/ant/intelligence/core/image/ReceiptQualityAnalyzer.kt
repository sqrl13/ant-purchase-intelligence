package com.ant.intelligence.core.image

import android.graphics.BitmapFactory
import android.graphics.Color
import com.ant.intelligence.core.model.DocumentIssueSeverity
import com.ant.intelligence.core.model.DocumentQualityIssue
import com.ant.intelligence.core.model.DocumentQualityReport
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.abs
import kotlin.math.sqrt

@Singleton
class ReceiptQualityAnalyzer @Inject constructor() {
    fun analyze(bytes: ByteArray, mimeType: String): DocumentQualityReport {
        if (mimeType == PDF) return analyzePdf(bytes)
        if (mimeType !in IMAGE_TYPES) return blocking("UNSUPPORTED_DOCUMENT", "This document type is not supported.", "Choose a JPG, PNG, WebP or PDF receipt.")
        if (bytes.isEmpty()) return blocking("EMPTY_DOCUMENT", "The selected document is empty.", "Choose the file again or take another photo.")

        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return blocking("UNREADABLE_IMAGE", "ANT cannot decode this image.", "Export it as JPG or PNG, or take another photo.")

        var sample = 1
        while (maxOf(bounds.outWidth, bounds.outHeight) / sample > 640) sample *= 2
        val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, BitmapFactory.Options().apply { inSampleSize = sample })
            ?: return blocking("UNREADABLE_IMAGE", "ANT cannot decode this image.", "Export it as JPG or PNG, or take another photo.")
        try {
            var count = 0L
            var sum = 0.0
            var sumSquares = 0.0
            var edgeSum = 0.0
            var clippedLight = 0L
            var topDark = 0L
            var bottomDark = 0L
            val topBand = maxOf(1, bitmap.height / 40)
            val bottomStart = bitmap.height - topBand
            val previousRow = DoubleArray(bitmap.width) { -1.0 }
            for (y in 0 until bitmap.height) {
                var previous = -1.0
                for (x in 0 until bitmap.width) {
                    val pixel = bitmap.getPixel(x, y)
                    val value = .2126 * Color.red(pixel) + .7152 * Color.green(pixel) + .0722 * Color.blue(pixel)
                    count++
                    sum += value
                    sumSquares += value * value
                    if (value >= 250) clippedLight++
                    if (y < topBand && value < 90) topDark++
                    if (y >= bottomStart && value < 90) bottomDark++
                    if (previous >= 0) edgeSum += abs(value - previous)
                    if (previousRow[x] >= 0) edgeSum += abs(value - previousRow[x])
                    previousRow[x] = value
                    previous = value
                }
            }
            val mean = sum / count
            val contrast = sqrt((sumSquares / count - mean * mean).coerceAtLeast(0.0))
            val edgeEnergy = edgeSum / maxOf(1L, count * 2 - bitmap.height - bitmap.width)
            val issues = buildList {
                if (minOf(bounds.outWidth, bounds.outHeight) < 600 || maxOf(bounds.outWidth, bounds.outHeight) < 1_000) add(issue("LOW_RESOLUTION", "Text may be too compressed to read reliably.", "Move closer and retake the receipt in several overlapping photos.", DocumentIssueSeverity.WARNING))
                if (contrast < 24) add(issue("LOW_CONTRAST", "The receipt has low contrast.", "Use even light on a dark surface and avoid shadows.", DocumentIssueSeverity.WARNING))
                if (edgeEnergy < 7.5) add(issue("BLUR_POSSIBLE", "The photo may be blurred.", "Hold the phone steady, tap to focus and retake the photo.", DocumentIssueSeverity.WARNING))
                if (mean < 55) add(issue("TOO_DARK", "The receipt is very dark.", "Retake it in brighter, even light.", DocumentIssueSeverity.WARNING))
                if (clippedLight.toDouble() / count > .42) add(issue("REFLECTION_POSSIBLE", "A bright reflection may hide printed text.", "Tilt the receipt or move the light source, then retake it.", DocumentIssueSeverity.WARNING))
                val bandPixels = bitmap.width.toDouble() * topBand
                if (topDark / bandPixels > .18) add(issue("TOP_EDGE_CUTOFF_POSSIBLE", "The top edge may cut through printed text.", "Include the receipt header and a small margin, or add a preceding overlapping photo.", DocumentIssueSeverity.WARNING))
                if (bottomDark / bandPixels > .18) add(issue("BOTTOM_EDGE_CUTOFF_POSSIBLE", "The bottom edge may cut through printed text.", "Include the total and lower edge, or add a following overlapping photo.", DocumentIssueSeverity.WARNING))
                if (bounds.outWidth > bounds.outHeight * 1.45) add(issue("MULTIPLE_RECEIPTS_POSSIBLE", "This wide image may contain more than one document.", "Crop to one receipt per image before processing.", DocumentIssueSeverity.WARNING))
            }
            return DocumentQualityReport(bounds.outWidth, bounds.outHeight, round(mean), round(contrast), round(edgeEnergy), issues)
        } finally {
            bitmap.recycle()
        }
    }

    private fun analyzePdf(bytes: ByteArray): DocumentQualityReport {
        if (bytes.size < 5 || !bytes.copyOfRange(0, 5).decodeToString().startsWith("%PDF-")) return blocking("INVALID_PDF", "This file does not contain a valid PDF header.", "Export the digital receipt again or choose an image.")
        return DocumentQualityReport(issues = listOf(issue("PDF_VISUAL_CHECK", "Local blur and crop checks are unavailable for PDF pages.", "Open the preview and confirm that every page belongs to the same receipt.", DocumentIssueSeverity.WARNING)))
    }

    private fun blocking(code: String, message: String, recovery: String) = DocumentQualityReport(issues = listOf(issue(code, message, recovery, DocumentIssueSeverity.BLOCKING)))
    private fun issue(code: String, message: String, recovery: String, severity: DocumentIssueSeverity) = DocumentQualityIssue(code, message, recovery, severity)
    private fun round(value: Double) = kotlin.math.round(value * 10.0) / 10.0

    companion object {
        const val PDF = "application/pdf"
        val IMAGE_TYPES = setOf("image/jpeg", "image/png", "image/webp")
    }
}
