package com.ant.intelligence.data.local

import androidx.room.*

@Entity(tableName = "users")
data class UserEntity(@PrimaryKey val id: String, val name: String, val memberSince: String, val currency: String = "EUR")

@Entity(tableName = "goals", indices = [Index("userId")])
data class GoalEntity(@PrimaryKey val id: String, val userId: String, val type: String, val title: String, val active: Boolean = true)

@Entity(tableName = "receipts", indices = [Index("userId"), Index(value = ["imageHash"], unique = true)])
data class ReceiptEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val imageUri: String?,
    val imageHash: String?,
    val merchant: String,
    val purchaseDate: String,
    val currency: String,
    val totalCents: Long,
    val status: String,
    val extractionConfidence: Double,
    val createdAt: Long,
    val confirmedAt: Long? = null,
    val deletedAt: Long? = null,
    val merchantRawName: String? = null,
    val address: String? = null,
    val purchaseTime: String? = null,
    val subtotalCents: Long? = null,
    val taxCents: Long? = null,
    val discountCents: Long? = null,
    val loyaltyIdentifier: String? = null,
    val receiptNumber: String? = null,
    val paymentMethodCategory: String? = null,
    val rawExtractionJson: String? = null,
    @ColumnInfo(defaultValue = "'receipt-v1'") val extractionVersion: String = "receipt-v1",
)

@Entity(
    tableName = "receipt_sources",
    foreignKeys = [ForeignKey(entity = ReceiptEntity::class, parentColumns = ["id"], childColumns = ["receiptId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("receiptId"), Index(value = ["receiptId", "pageIndex"], unique = true), Index("sha256")],
)
data class ReceiptSourceEntity(
    @PrimaryKey val id: String,
    val receiptId: String,
    val uri: String,
    val mimeType: String,
    val pageIndex: Int,
    val sha256: String,
    val width: Int?,
    val height: Int?,
    val qualityJson: String,
)

@Entity(tableName = "categories")
data class CategoryEntity(@PrimaryKey val id: String, val name: String, val domain: String)

@Entity(tableName = "products", indices = [Index("canonicalName")])
data class ProductEntity(@PrimaryKey val id: String, val canonicalName: String, val packageSize: Double?, val packageUnit: String?, val categoryId: String)

@Entity(tableName = "product_aliases", indices = [Index("productId")])
data class ProductAliasEntity(@PrimaryKey val id: String, val productId: String, val rawPattern: String, val confidence: Double, val userCorrected: Boolean)

@Entity(tableName = "receipt_items", foreignKeys = [ForeignKey(entity = ReceiptEntity::class, parentColumns = ["id"], childColumns = ["receiptId"], onDelete = ForeignKey.CASCADE)], indices = [Index("receiptId"), Index("productId")])
data class ReceiptItemEntity(
    @PrimaryKey val id: String,
    val receiptId: String,
    val productId: String?,
    val rawName: String,
    val normalizedName: String,
    val quantity: Double,
    val unit: String,
    val unitPriceCents: Long?,
    val lineTotalCents: Long,
    val category: String,
    val confidence: Double,
    val userCorrected: Boolean,
    val brand: String? = null,
    val variant: String? = null,
    val packageCount: Double? = null,
    val packageSize: Double? = null,
    val packageUnit: String? = null,
    val discountCents: Long? = null,
    val promotion: String? = null,
    @ColumnInfo(defaultValue = "0") val weightedProduct: Boolean = false,
    @ColumnInfo(defaultValue = "0") val returnedProduct: Boolean = false,
    val depositFeeCents: Long? = null,
    val barcode: String? = null,
    @ColumnInfo(defaultValue = "0") val sourceImageIndex: Int = 0,
    val sourceLineIndex: Int? = null,
    @ColumnInfo(defaultValue = "0") val possibleDuplicate: Boolean = false,
    @ColumnInfo(defaultValue = "'UNSPECIFIED'") val disposition: String = "UNSPECIFIED",
)

@Entity(tableName = "insights", indices = [Index("userId")])
data class InsightEntity(@PrimaryKey val id: String, val userId: String, val type: String, val title: String, val summary: String, val metric: String, val period: String, val confidence: Double, val calculation: String, val limitations: String, val createdAt: Long, val hidden: Boolean = false, val feedback: String? = null)

@Entity(tableName = "insight_evidence", foreignKeys = [ForeignKey(entity = InsightEntity::class, parentColumns = ["id"], childColumns = ["insightId"], onDelete = ForeignKey.CASCADE)], indices = [Index("insightId"), Index("receiptId")])
data class InsightEvidenceEntity(@PrimaryKey val id: String, val insightId: String, val receiptId: String, val receiptItemId: String? = null, val reason: String)

@Entity(tableName = "predictions", indices = [Index("userId"), Index("productId")])
data class PredictionEntity(@PrimaryKey val id: String, val userId: String, val productId: String, val productName: String, val predictedStart: String, val predictedEnd: String, val typicalIntervalDays: Int, val confidence: Double, val inputSummary: String, val status: String = "ACTIVE")

@Entity(tableName = "shopping_list", indices = [Index("userId"), Index(value = ["sourcePredictionId"], unique = true)])
data class ShoppingListItemEntity(@PrimaryKey val id: String, val userId: String, val name: String, val sourcePredictionId: String?, val status: String = "PENDING", val createdAt: Long)

@Entity(tableName = "sync_metadata")
data class SyncMetadataEntity(@PrimaryKey val accountId: String, val deviceId: String, val localRevision: Long, val remoteRevision: Long, val lastSyncedAt: Long?, val lastError: String?)

@Entity(tableName = "telemetry_events", indices = [Index("uploadedAt")])
data class TelemetryEventEntity(@PrimaryKey val id: String, val type: String, val name: String, val occurredAt: Long, val attributesJson: String, val uploadedAt: Long? = null)

data class ReceiptWithItems(
    @Embedded val receipt: ReceiptEntity,
    @Relation(parentColumn = "id", entityColumn = "receiptId") val items: List<ReceiptItemEntity>,
    @Relation(parentColumn = "id", entityColumn = "receiptId") val sources: List<ReceiptSourceEntity> = emptyList(),
)
data class InsightWithEvidence(@Embedded val insight: InsightEntity, @Relation(parentColumn = "id", entityColumn = "insightId") val evidence: List<InsightEvidenceEntity>)
