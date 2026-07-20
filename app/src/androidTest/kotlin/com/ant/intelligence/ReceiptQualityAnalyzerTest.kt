package com.ant.intelligence

import android.graphics.Bitmap
import android.graphics.Color
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.ant.intelligence.core.image.ReceiptQualityAnalyzer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.ByteArrayOutputStream

@RunWith(AndroidJUnit4::class)
class ReceiptQualityAnalyzerTest {
    private val analyzer = ReceiptQualityAnalyzer()

    @Test fun readableImageExposesMeasuredQualityWithoutBlocking() {
        val bitmap = Bitmap.createBitmap(1_200, 1_800, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.WHITE)
            for (y in 80 until height - 80 step 36) for (x in 100 until width - 100) setPixel(x, y, Color.BLACK)
        }
        val bytes = ByteArrayOutputStream().use { output -> bitmap.compress(Bitmap.CompressFormat.JPEG, 92, output); output.toByteArray() }.also { bitmap.recycle() }
        val report = analyzer.analyze(bytes, "image/jpeg")
        assertEquals(1_200, report.width)
        assertEquals(1_800, report.height)
        assertFalse(report.hasBlockingIssue)
        assertTrue((report.edgeEnergy ?: 0.0) > 0.0)
    }

    @Test fun invalidPdfIsBlockingAndValidPdfGetsManualCheck() {
        assertTrue(analyzer.analyze("not a pdf".encodeToByteArray(), "application/pdf").hasBlockingIssue)
        val valid = analyzer.analyze("%PDF-1.7\nsynthetic".encodeToByteArray(), "application/pdf")
        assertFalse(valid.hasBlockingIssue)
        assertTrue(valid.issues.any { it.code == "PDF_VISUAL_CHECK" })
    }

    @Test fun topAndBottomCutoffRisksAreReportedSeparately() {
        val bitmap = Bitmap.createBitmap(1_200, 1_800, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.WHITE)
            for (y in 0 until 50) for (x in 0 until width) setPixel(x, y, Color.BLACK)
        }
        val bytes = ByteArrayOutputStream().use { output -> bitmap.compress(Bitmap.CompressFormat.PNG, 100, output); output.toByteArray() }.also { bitmap.recycle() }
        val report = analyzer.analyze(bytes, "image/png")
        assertTrue(report.issues.any { it.code == "TOP_EDGE_CUTOFF_POSSIBLE" })
        assertFalse(report.issues.any { it.code == "BOTTOM_EDGE_CUTOFF_POSSIBLE" })
    }
}
