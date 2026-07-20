package com.ant.intelligence.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AntDao {
    @Query("SELECT * FROM users LIMIT 1") fun observeUser(): Flow<UserEntity?>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun upsertUser(value: UserEntity)
    @Query("SELECT * FROM goals ORDER BY title") fun observeGoals(): Flow<List<GoalEntity>>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun upsertGoals(values: List<GoalEntity>)
    @Query("UPDATE goals SET active = :active WHERE id = :id") suspend fun setGoalActive(id: String, active: Boolean)
    @Query("DELETE FROM goals WHERE id = :id") suspend fun deleteGoal(id: String)

    @Transaction @Query("SELECT * FROM receipts WHERE deletedAt IS NULL ORDER BY purchaseDate DESC, createdAt DESC") fun observeReceipts(): Flow<List<ReceiptWithItems>>
    @Transaction @Query("SELECT * FROM receipts WHERE id = :id AND deletedAt IS NULL") fun observeReceipt(id: String): Flow<ReceiptWithItems?>
    @Transaction @Query("SELECT * FROM receipts WHERE status = 'CONFIRMED' AND deletedAt IS NULL ORDER BY purchaseDate") suspend fun confirmedReceipts(): List<ReceiptWithItems>
    @Insert(onConflict = OnConflictStrategy.ABORT) suspend fun insertReceipt(value: ReceiptEntity)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun upsertReceipts(values: List<ReceiptEntity>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertItems(values: List<ReceiptItemEntity>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertReceiptSources(values: List<ReceiptSourceEntity>)
    @Update suspend fun updateReceipt(value: ReceiptEntity)
    @Query("UPDATE receipts SET deletedAt = :now WHERE id = :id") suspend fun softDeleteReceipt(id: String, now: Long)
    @Query("SELECT EXISTS(SELECT 1 FROM receipts WHERE imageHash = :hash AND deletedAt IS NULL)") suspend fun hasImageHash(hash: String): Boolean

    @Query("SELECT * FROM insights WHERE hidden = 0 ORDER BY createdAt DESC") fun observeInsights(): Flow<List<InsightEntity>>
    @Transaction @Query("SELECT * FROM insights WHERE id = :id") fun observeInsight(id: String): Flow<InsightWithEvidence?>
    @Query("DELETE FROM insight_evidence") suspend fun clearEvidence()
    @Query("DELETE FROM insights") suspend fun clearInsights()
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertInsights(values: List<InsightEntity>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertEvidence(values: List<InsightEvidenceEntity>)
    @Query("UPDATE insights SET feedback = :feedback, hidden = :hidden WHERE id = :id") suspend fun feedbackInsight(id: String, feedback: String, hidden: Boolean)

    @Query("SELECT * FROM predictions WHERE status = 'ACTIVE' ORDER BY predictedStart") fun observePredictions(): Flow<List<PredictionEntity>>
    @Query("DELETE FROM predictions") suspend fun clearPredictions()
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertPredictions(values: List<PredictionEntity>)
    @Query("UPDATE predictions SET status = 'DISMISSED' WHERE id = :id") suspend fun dismissPrediction(id: String)
    @Query("SELECT * FROM shopping_list WHERE status = 'PENDING' ORDER BY createdAt DESC") fun observeShoppingList(): Flow<List<ShoppingListItemEntity>>
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun insertShoppingListItem(value: ShoppingListItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertCategories(values: List<CategoryEntity>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertProducts(values: List<ProductEntity>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertAliases(values: List<ProductAliasEntity>)
    @Query("SELECT products.* FROM products INNER JOIN product_aliases ON product_aliases.productId = products.id WHERE product_aliases.rawPattern = :rawPattern ORDER BY product_aliases.userCorrected DESC, product_aliases.confidence DESC LIMIT 1") suspend fun findProductByAlias(rawPattern: String): ProductEntity?
    @Query("DELETE FROM shopping_list") suspend fun clearShoppingList()
    @Query("DELETE FROM receipt_items") suspend fun clearReceiptItems()
    @Query("DELETE FROM receipts") suspend fun clearReceipts()
    @Query("DELETE FROM goals") suspend fun clearGoals()
    @Query("DELETE FROM users") suspend fun clearUsers()

    @Query("SELECT * FROM sync_metadata LIMIT 1") fun observeSyncMetadata(): Flow<SyncMetadataEntity?>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun upsertSyncMetadata(value: SyncMetadataEntity)
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun insertTelemetry(value: TelemetryEventEntity)
    @Query("SELECT * FROM telemetry_events WHERE uploadedAt IS NULL ORDER BY occurredAt LIMIT :limit") suspend fun pendingTelemetry(limit: Int = 100): List<TelemetryEventEntity>
    @Query("UPDATE telemetry_events SET uploadedAt = :uploadedAt WHERE id IN (:ids)") suspend fun markTelemetryUploaded(ids: List<String>, uploadedAt: Long)
    @Query("DELETE FROM telemetry_events") suspend fun clearTelemetry()
    @Query("DELETE FROM sync_metadata") suspend fun clearSyncMetadata()
}
