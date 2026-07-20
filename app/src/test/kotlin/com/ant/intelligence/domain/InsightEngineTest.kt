package com.ant.intelligence.domain

import com.ant.intelligence.core.model.InsightResult
import org.junit.Assert.*
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate

class InsightEngineTest {
    private fun line(id: String, date: String, product: String, category: String, cents: Long, unit: Long? = cents) =
        PurchaseLine(id, LocalDate.parse(date), "Demo", product, category, 1.0, unit, cents)

    @Test fun `annual projection requires representative history and projects deterministically`() {
        assertEquals(36500, InsightEngine.calculateAnnualizedProjection(2800, 28))
        assertThrows(IllegalArgumentException::class.java) { InsightEngine.calculateAnnualizedProjection(100, 7) }
    }

    @Test fun `weekday pattern requires multiple weeks and evidence`() {
        val rows = listOf(
            line("f1", "2026-06-05", "Snacks", "Snacks", 1200), line("f2", "2026-06-12", "Snacks", "Snacks", 1200),
            line("f3", "2026-06-19", "Snacks", "Snacks", 1200), line("f4", "2026-06-26", "Snacks", "Snacks", 1200),
            line("t1", "2026-06-02", "Snacks", "Snacks", 800), line("t2", "2026-06-09", "Snacks", "Snacks", 800), line("t3", "2026-06-16", "Snacks", "Snacks", 800),
        )
        assertEquals("+50%", InsightEngine.detectWeekdayPattern(rows, "Snacks", DayOfWeek.FRIDAY)?.metric)
        assertNull(InsightEngine.detectWeekdayPattern(rows.take(3), "Snacks", DayOfWeek.FRIDAY))
    }

    @Test fun `category concentration uses line totals`() {
        val results = InsightEngine.calculateCategoryConcentration(listOf(line("1", "2026-06-01", "Milk", "Dairy", 600), line("2", "2026-06-02", "Coffee", "Coffee", 400)))
        assertEquals("60%", results.first().metric)
    }

    @Test fun `price comparison needs three equivalent observations`() {
        val rows = listOf(line("1", "2026-04-01", "Cleaner 750 ml", "Household", 200), line("2", "2026-05-01", "Cleaner 750 ml", "Household", 220), line("3", "2026-06-01", "Cleaner 750 ml", "Household", 260))
        assertNotNull(InsightEngine.calculateProductPriceTrend(rows, "Cleaner 750 ml"))
        assertNull(InsightEngine.calculateProductPriceTrend(rows.take(2), "Cleaner 750 ml"))
    }

    @Test fun `replenishment returns a range only after three intervals`() {
        val dates = listOf("2026-06-01", "2026-06-07", "2026-06-12", "2026-06-19")
        val result = InsightEngine.predictReplenishmentRange(dates.mapIndexed { index, date -> line("$index", date, "Milk", "Dairy", 100) }, "Milk")
        assertNotNull(result)
        assertTrue(result!!.latestEpochDay > result.earliestEpochDay)
        assertNull(InsightEngine.predictReplenishmentRange(dates.take(3).mapIndexed { index, date -> line("x$index", date, "Milk", "Dairy", 100) }, "Milk"))
    }

    @Test fun `receipt validation returns signed mismatch in cents`() {
        val items = listOf(line("1", "2026-06-01", "A", "Other", 120), line("2", "2026-06-01", "B", "Other", 180))
        assertEquals(0, InsightEngine.validateReceiptTotal(300, items))
        assertEquals(25, InsightEngine.validateReceiptTotal(325, items))
    }

    @Test fun `ranking respects selected user goals`() {
        val spending = InsightResult("spending", "A", "", "", .8, "", "", "", listOf("1", "2", "3"))
        val nutrition = InsightResult("nutrition", "B", "", "", .8, "", "", "", listOf("1", "2", "3"))
        assertEquals("nutrition", InsightEngine.rankInsights(listOf(spending, nutrition), setOf("nutrition")).first().type)
    }
}
