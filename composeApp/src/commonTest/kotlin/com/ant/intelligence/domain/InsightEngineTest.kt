package com.ant.intelligence.domain

import com.ant.intelligence.data.DemoRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class InsightEngineTest {
    @Test fun totalsExposeMismatch() {
        val valid = InsightEngine.validateTotals(DemoRepository.receiptDraft.total, DemoRepository.receiptDraft.items)
        assertEquals(true, valid.matches)
        val invalid = InsightEngine.validateTotals(30.0, DemoRepository.receiptDraft.items)
        assertFalse(invalid.matches)
    }

    @Test fun weekdayPatternsRequireEvidence() {
        assertNull(InsightEngine.weekdayPattern(DemoRepository.fridayEvidence.take(2), "Friday"))
        val result = assertNotNull(InsightEngine.weekdayPattern(DemoRepository.fridayEvidence, "Friday"))
        assertEquals(8, result.evidenceCount)
        assertEquals(42, result.changePercent)
    }
}
