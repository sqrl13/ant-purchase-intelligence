package com.ant.intelligence.data

import androidx.room.withTransaction
import com.ant.intelligence.core.model.ReceiptExtractionResult
import com.ant.intelligence.data.local.*
import com.ant.intelligence.domain.InsightEngine
import com.ant.intelligence.domain.PurchaseLine
import kotlinx.coroutines.flow.first
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.LocalDate
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.roundToLong

@Singleton
class AntRepository @Inject constructor(private val database: AntDatabase, private val dao: AntDao, private val json: Json) {
    val user = dao.observeUser()
    val goals = dao.observeGoals()
    val receipts = dao.observeReceipts()
    val insights = dao.observeInsights()
    val predictions = dao.observePredictions()
    val shoppingList = dao.observeShoppingList()

    suspend fun ensureDemoData() { if (user.first() == null) resetDemoData() }

    suspend fun resetDemoData() = database.withTransaction {
        dao.clearEvidence(); dao.clearInsights(); dao.clearPredictions(); dao.clearShoppingList(); dao.clearReceiptItems(); dao.clearReceipts(); dao.clearGoals(); dao.clearUsers()
        dao.upsertUser(UserEntity(DEMO_USER, "Alex", "March 2026"))
        dao.upsertGoals(listOf(
            GoalEntity("goal-save", DEMO_USER, "save_money", "Save money"),
            GoalEntity("goal-impulse", DEMO_USER, "reduce_impulse", "Spend with more intention"),
            GoalEntity("goal-balance", DEMO_USER, "improve_nutrition", "Improve purchase balance"),
            GoalEntity("goal-weight", DEMO_USER, "support_weight_goal", "Support my weight goal", false),
            GoalEntity("goal-waste", DEMO_USER, "reduce_food_waste", "Reduce food waste", false),
            GoalEntity("goal-essentials", DEMO_USER, "remember_essentials", "Remember essentials"),
        ))
        dao.insertCategories(listOf("Coffee", "Snacks", "Dairy", "Take-away", "Household", "Fruit and vegetables", "Soft drinks", "Groceries").map { CategoryEntity(it.lowercase().replace(' ', '-'), it, if (it in listOf("Household")) "household" else "food") })
        seedReceipts()
        recalculateInsightsInternal()
    }

    suspend fun clearLocalData() = database.withTransaction {
        dao.clearEvidence(); dao.clearInsights(); dao.clearPredictions(); dao.clearShoppingList(); dao.clearReceiptItems(); dao.clearReceipts(); dao.clearGoals(); dao.clearUsers(); dao.clearTelemetry(); dao.clearSyncMetadata()
    }

    private suspend fun seedReceipts() {
        val starts = LocalDate.of(2026, 4, 6)
        repeat(14) { index ->
            val date = starts.plusDays(index * 5L + (index % 2))
            insertSeed("coffee-$index", "Corner Coffee", date, listOf(SeedLine("Flat white", "Coffee", 330 + (index / 8) * 30L)))
        }
        repeat(8) { index ->
            val date = LocalDate.of(2026, 5, 29).plusWeeks(index.toLong())
            insertSeed("friday-$index", "Willow Market", date, listOf(SeedLine("Potato snacks", "Snacks", 1180 + index * 35L), SeedLine("Sparkling cola 2 L", "Soft drinks", 225)))
        }
        repeat(7) { index ->
            val date = LocalDate.of(2026, 6, 5).plusDays(index * (if (index % 2 == 0) 6L else 5L))
            insertSeed("milk-$index", "Willow Market", date, listOf(SeedLine("Semi-skimmed milk 1 L", "Dairy", 105 + index * 2L)))
        }
        repeat(5) { index ->
            insertSeed("takeaway-$index", "Garden Table", LocalDate.of(2026, 4, 9).plusWeeks(index * 2L), listOf(SeedLine("Take-away lunch", "Take-away", 1290)))
        }
        repeat(4) { index ->
            insertSeed("clean-$index", "Willow Market", LocalDate.of(2026, 4, 12).plusWeeks(index * 4L), listOf(SeedLine("Cleaning spray 750 ml", "Household", 249 + index * 20L)))
        }
        repeat(6) { index ->
            insertSeed("produce-$index", "Willow Market", LocalDate.of(2026, 5, 2).plusWeeks(index * 2L), listOf(SeedLine("Fruit and vegetables", "Fruit and vegetables", 520 + index * 15L)))
        }
        repeat(5) { index ->
            val day = LocalDate.of(2026, 6, 2).plusWeeks(index.toLong())
            insertSeed("weekday-comparison-$index", "Harbor Market", day, listOf(SeedLine("Potato snacks", "Snacks", 850)))
        }
    }

    private data class SeedLine(val name: String, val category: String, val cents: Long)
    private suspend fun insertSeed(id: String, merchant: String, date: LocalDate, lines: List<SeedLine>) {
        val total = lines.sumOf { it.cents }
        dao.insertReceipt(ReceiptEntity(id, DEMO_USER, null, null, merchant, date.toString(), "EUR", total, "CONFIRMED", 1.0, date.toEpochDay(), date.toEpochDay()))
        dao.insertItems(lines.mapIndexed { index, line -> ReceiptItemEntity("$id-item-$index", id, line.name.lowercase().replace(' ', '-'), line.name.uppercase(), line.name, 1.0, "item", line.cents, line.cents, line.category, 1.0, false) })
    }

    suspend fun isDuplicate(hash: String): Boolean = dao.hasImageHash(hash)

    suspend fun applyKnownAliases(extraction: ReceiptExtractionResult): ReceiptExtractionResult {
        val resolved = extraction.items.map { item ->
            val product = dao.findProductByAlias(normalizeRawPattern(item.rawName))
            if (product == null) item else item.copy(normalizedName = product.canonicalName, packageSize = item.packageSize ?: product.packageSize, packageUnit = item.packageUnit ?: product.packageUnit, confidence = maxOf(item.confidence, .99))
        }
        return extraction.copy(items = resolved)
    }

    suspend fun confirmReceipt(extraction: ReceiptExtractionResult, imageUri: String?, imageHash: String?): String =
        confirmReceipt(extraction, imageUri?.let { listOf(com.ant.intelligence.core.model.ReceiptSourceDraft(it, "image/jpeg", 0, imageHash.orEmpty(), com.ant.intelligence.core.model.DocumentQualityReport())) }.orEmpty(), imageHash, emptyMap(), emptyMap())

    suspend fun confirmReceipt(
        extraction: ReceiptExtractionResult,
        sources: List<com.ant.intelligence.core.model.ReceiptSourceDraft>,
        imageHash: String?,
        dispositions: Map<String, String>,
        originalNames: Map<String, String>,
        rawExtraction: ReceiptExtractionResult = extraction,
    ): String = database.withTransaction {
        val safe = extraction.validated()
        if (imageHash != null && dao.hasImageHash(imageHash)) throw DuplicateReceiptException()
        val id = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()
        dao.insertReceipt(ReceiptEntity(
            id, DEMO_USER, sources.firstOrNull()?.uri, imageHash, safe.merchant.value ?: "Unknown merchant", safe.purchaseDate.value ?: LocalDate.now().toString(), safe.currency ?: "EUR",
            ((safe.total ?: 0.0) * 100).roundToLong(), "CONFIRMED", minOf(safe.merchant.confidence, safe.purchaseDate.confidence), now, now,
            merchantRawName = safe.merchantRawName, address = safe.address, purchaseTime = safe.purchaseTime, subtotalCents = safe.subtotal?.times(100)?.roundToLong(),
            taxCents = safe.tax?.times(100)?.roundToLong(), discountCents = safe.discount?.times(100)?.roundToLong(), loyaltyIdentifier = safe.loyaltyIdentifier,
            receiptNumber = safe.receiptNumber, paymentMethodCategory = safe.paymentMethodCategory, rawExtractionJson = json.encodeToString(rawExtraction), extractionVersion = safe.extractionVersion,
        ))
        if (sources.isNotEmpty()) dao.insertReceiptSources(sources.map { source -> ReceiptSourceEntity(
            id = UUID.randomUUID().toString(), receiptId = id, uri = source.uri, mimeType = source.mimeType, pageIndex = source.pageIndex, sha256 = source.sha256,
            width = source.qualityReport.width, height = source.qualityReport.height, qualityJson = json.encodeToString(source.qualityReport),
        ) })
        val products = safe.items.map { item ->
            val canonicalName = item.normalizedName ?: item.rawName
            ProductEntity(productId(canonicalName, item.brand, item.variant, item.packageSize, item.packageUnit), canonicalName, item.packageSize, item.packageUnit, (item.category ?: "Unclassified").lowercase().replace(' ', '-'))
        }
        dao.insertProducts(products.distinctBy { it.id })
        dao.insertItems(safe.items.mapIndexed { index, item ->
            val canonicalName = item.normalizedName ?: item.rawName
            val corrected = originalNames[item.rawName]?.let { it != canonicalName } ?: (item.normalizedName != null && item.normalizedName != item.rawName)
            ReceiptItemEntity(
                UUID.randomUUID().toString(), id, products[index].id, item.rawName, canonicalName, item.quantity, item.unit ?: "item", item.unitPrice?.times(100)?.roundToLong(),
                (item.lineTotal ?: 0.0).times(100).roundToLong(), item.category ?: "Unclassified", item.confidence, corrected, brand = item.brand, variant = item.variant,
                packageCount = item.packageCount, packageSize = item.packageSize, packageUnit = item.packageUnit, discountCents = item.discount?.times(100)?.roundToLong(), promotion = item.promotion,
                weightedProduct = item.weightedProduct, returnedProduct = item.returnedProduct, depositFeeCents = item.depositFee?.times(100)?.roundToLong(), barcode = item.barcode,
                sourceImageIndex = item.sourceImageIndex, sourceLineIndex = item.sourceLineIndex, possibleDuplicate = item.possibleDuplicate, disposition = dispositions[item.rawName] ?: "UNSPECIFIED",
            )
        })
        val aliases = safe.items.mapIndexedNotNull { index, item ->
            val canonicalName = item.normalizedName ?: return@mapIndexedNotNull null
            val corrected = originalNames[item.rawName]?.let { it != canonicalName } ?: (canonicalName != item.rawName)
            if (!corrected) null else ProductAliasEntity(
                id = UUID.nameUUIDFromBytes("$DEMO_USER|${normalizeRawPattern(item.rawName)}".encodeToByteArray()).toString(), productId = products[index].id,
                rawPattern = normalizeRawPattern(item.rawName), confidence = 1.0, userCorrected = true,
            )
        }
        if (aliases.isNotEmpty()) dao.insertAliases(aliases)
        recalculateInsightsInternal()
        id
    }

    suspend fun deleteReceipt(id: String) = database.withTransaction { dao.softDeleteReceipt(id, System.currentTimeMillis()); recalculateInsightsInternal() }
    fun observeReceipt(id: String) = dao.observeReceipt(id)
    fun observeInsight(id: String) = dao.observeInsight(id)
    suspend fun setGoal(id: String, active: Boolean) = dao.setGoalActive(id, active)
    suspend fun addGoal(title: String) = dao.upsertGoals(listOf(GoalEntity(UUID.randomUUID().toString(), DEMO_USER, "custom", title, true)))
    suspend fun deleteGoal(id: String) = dao.deleteGoal(id)
    suspend fun feedbackInsight(id: String, feedback: String, hide: Boolean = false) = dao.feedbackInsight(id, feedback, hide)
    suspend fun dismissPrediction(id: String) = dao.dismissPrediction(id)
    suspend fun addPredictionToList(prediction: PredictionEntity) = dao.insertShoppingListItem(ShoppingListItemEntity(UUID.randomUUID().toString(), DEMO_USER, prediction.productName, prediction.id, createdAt = System.currentTimeMillis()))

    suspend fun recalculateInsights() = database.withTransaction { recalculateInsightsInternal() }
    private suspend fun recalculateInsightsInternal() {
        val receipts = dao.confirmedReceipts()
        val lines = receipts.flatMap { rw -> rw.items.map { it.toPurchaseLine(rw.receipt) } }
        val candidates = buildList {
            InsightEngine.detectWeekdayPattern(lines, "Snacks", java.time.DayOfWeek.FRIDAY)?.let(::add)
            addAll(InsightEngine.detectRecurringSmallExpenses(lines).take(2))
            addAll(InsightEngine.calculateCategoryConcentration(lines).take(2))
            InsightEngine.calculateProductPriceTrend(lines, "Cleaning spray 750 ml")?.let(::add)
            val sugary = receipts.count { rw -> rw.items.any { it.category == "Soft drinks" } }
            if (sugary > 0) add(com.ant.intelligence.core.model.InsightResult("nutrition_frequency", "Sugary drinks appeared in $sugary recorded receipts", "ANT analyses purchases, not actual consumption.", "$sugary receipts", .9, "Recent confirmed history", "$sugary receipts contained a product classified as a soft drink.", "ANT cannot know who consumed, shared, stored, or discarded a product.", receipts.filter { rw -> rw.items.any { it.category == "Soft drinks" } }.map { it.receipt.id }))
        }
        dao.clearEvidence(); dao.clearInsights()
        val now = System.currentTimeMillis()
        val entities = candidates.mapIndexed { index, value -> InsightEntity("insight-$index", DEMO_USER, value.type, value.title, value.summary, value.metric, value.period, value.confidence, value.calculation, value.limitations, now + index) }
        dao.insertInsights(entities)
        dao.insertEvidence(candidates.flatMapIndexed { index, value -> value.evidenceReceiptIds.distinct().mapIndexed { evidenceIndex, receiptId -> InsightEvidenceEntity("evidence-$index-$evidenceIndex", "insight-$index", receiptId, reason = "Included in the deterministic calculation") } })
        dao.clearPredictions()
        InsightEngine.predictReplenishmentRange(lines, "Semi-skimmed milk 1 L")?.let { prediction ->
            dao.insertPredictions(listOf(PredictionEntity("prediction-milk", DEMO_USER, "semi-skimmed-milk-1-l", prediction.productName, LocalDate.ofEpochDay(prediction.earliestEpochDay).toString(), LocalDate.ofEpochDay(prediction.latestEpochDay).toString(), prediction.typicalDays, prediction.confidence, "${prediction.sourceReceiptIds.size} confirmed purchases; typical interval ${prediction.typicalDays} days")))
        }
    }

    private fun ReceiptItemEntity.toPurchaseLine(receipt: ReceiptEntity) = PurchaseLine(receipt.id, LocalDate.parse(receipt.purchaseDate), receipt.merchant, normalizedName, category, quantity, unitPriceCents, lineTotalCents)

    private fun normalizeRawPattern(value: String) = value.uppercase().replace(Regex("[^A-Z0-9]+"), " ").trim()
    private fun productId(name: String, brand: String?, variant: String?, size: Double?, unit: String?) = UUID.nameUUIDFromBytes(listOf(name, brand, variant, size, unit).joinToString("|") { it?.toString()?.lowercase().orEmpty() }.encodeToByteArray()).toString()

    companion object { const val DEMO_USER = "demo-user" }
}

class DuplicateReceiptException : IllegalStateException("This receipt appears to have already been added.")
