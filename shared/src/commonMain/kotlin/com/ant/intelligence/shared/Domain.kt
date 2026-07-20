package com.ant.intelligence.shared

import kotlinx.serialization.Serializable
import kotlin.math.roundToLong

@Serializable data class SharedReceiptItem(val id: String, val rawName: String, val normalizedName: String, val quantity: Double, val unitPriceCents: Long?, val lineTotalCents: Long, val category: String, val confidence: Double, val userCorrected: Boolean)
@Serializable data class SharedReceipt(val id: String, val merchant: String, val purchaseEpochDay: Long, val currency: String, val totalCents: Long, val items: List<SharedReceiptItem>, val modifiedAtEpochMillis: Long)
@Serializable data class SharedSnapshot(val schemaVersion: Int = 3, val revision: Long, val deviceId: String, val receipts: List<SharedReceipt>)
data class TotalCheck(val receiptTotalCents: Long, val lineTotalCents: Long, val differenceCents: Long, val matches: Boolean)
data class ReplenishmentEstimate(val earliestEpochDay: Long, val latestEpochDay: Long, val typicalDays: Int, val confidence: Double)

object PurchaseIntelligence {
    fun validateTotal(receiptTotalCents: Long, items: List<SharedReceiptItem>, toleranceCents: Long = 1): TotalCheck {
        require(receiptTotalCents >= 0 && toleranceCents >= 0); val sum = items.sumOf { it.lineTotalCents }; val difference = receiptTotalCents - sum
        return TotalCheck(receiptTotalCents, sum, difference, kotlin.math.abs(difference) <= toleranceCents)
    }
    fun replenishment(dates: List<Long>): ReplenishmentEstimate? {
        val intervals = dates.distinct().sorted().zipWithNext { a, b -> b - a }.filter { it > 0 }; if (intervals.size < 3) return null
        val median = intervals.sorted()[intervals.size / 2]; val filtered = intervals.filter { it in maxOf(1, median / 2)..maxOf(2, median * 2) }
        val typical = filtered.average().roundToLong().toInt().coerceAtLeast(1); val spread = ((filtered.maxOrNull() ?: typical.toLong()) - (filtered.minOrNull() ?: typical.toLong())).toInt().coerceAtLeast(2); val last = dates.maxOrNull()!!
        return ReplenishmentEstimate(last + (typical - spread / 2).coerceAtLeast(1), last + typical + spread / 2, typical, if (intervals.size >= 5 && spread <= 3) .86 else .68)
    }
}

interface SyncGateway { suspend fun push(snapshot: SharedSnapshot): Long; suspend fun pull(): SharedSnapshot? }
interface ReceiptStore { suspend fun confirmedReceipts(): List<SharedReceipt>; suspend fun merge(snapshot: SharedSnapshot) }
class SyncRepository(private val store: ReceiptStore, private val gateway: SyncGateway, private val deviceId: String, private val clock: () -> Long) {
    suspend fun push(): Long { val now = clock(); return gateway.push(SharedSnapshot(revision = now, deviceId = deviceId, receipts = store.confirmedReceipts())) }
    suspend fun pull(): Int { val snapshot = gateway.pull() ?: return 0; store.merge(snapshot); return snapshot.receipts.size }
}
