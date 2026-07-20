package com.ant.intelligence.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [UserEntity::class, GoalEntity::class, ReceiptEntity::class, ReceiptItemEntity::class,
        ProductEntity::class, ProductAliasEntity::class, CategoryEntity::class, InsightEntity::class,
        InsightEvidenceEntity::class, PredictionEntity::class, ShoppingListItemEntity::class,
        SyncMetadataEntity::class, TelemetryEventEntity::class, ReceiptSourceEntity::class],
    version = 3,
    exportSchema = true,
)
abstract class AntDatabase : RoomDatabase() { abstract fun antDao(): AntDao }

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `sync_metadata` (`accountId` TEXT NOT NULL, `deviceId` TEXT NOT NULL, `localRevision` INTEGER NOT NULL, `remoteRevision` INTEGER NOT NULL, `lastSyncedAt` INTEGER, `lastError` TEXT, PRIMARY KEY(`accountId`))")
        db.execSQL("CREATE TABLE IF NOT EXISTS `telemetry_events` (`id` TEXT NOT NULL, `type` TEXT NOT NULL, `name` TEXT NOT NULL, `occurredAt` INTEGER NOT NULL, `attributesJson` TEXT NOT NULL, `uploadedAt` INTEGER, PRIMARY KEY(`id`))")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_telemetry_events_uploadedAt` ON `telemetry_events` (`uploadedAt`)")
    }
}

val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `receipts` ADD COLUMN `merchantRawName` TEXT")
        db.execSQL("ALTER TABLE `receipts` ADD COLUMN `address` TEXT")
        db.execSQL("ALTER TABLE `receipts` ADD COLUMN `purchaseTime` TEXT")
        db.execSQL("ALTER TABLE `receipts` ADD COLUMN `subtotalCents` INTEGER")
        db.execSQL("ALTER TABLE `receipts` ADD COLUMN `taxCents` INTEGER")
        db.execSQL("ALTER TABLE `receipts` ADD COLUMN `discountCents` INTEGER")
        db.execSQL("ALTER TABLE `receipts` ADD COLUMN `loyaltyIdentifier` TEXT")
        db.execSQL("ALTER TABLE `receipts` ADD COLUMN `receiptNumber` TEXT")
        db.execSQL("ALTER TABLE `receipts` ADD COLUMN `paymentMethodCategory` TEXT")
        db.execSQL("ALTER TABLE `receipts` ADD COLUMN `rawExtractionJson` TEXT")
        db.execSQL("ALTER TABLE `receipts` ADD COLUMN `extractionVersion` TEXT NOT NULL DEFAULT 'receipt-v1'")
        db.execSQL("ALTER TABLE `receipt_items` ADD COLUMN `brand` TEXT")
        db.execSQL("ALTER TABLE `receipt_items` ADD COLUMN `variant` TEXT")
        db.execSQL("ALTER TABLE `receipt_items` ADD COLUMN `packageCount` REAL")
        db.execSQL("ALTER TABLE `receipt_items` ADD COLUMN `packageSize` REAL")
        db.execSQL("ALTER TABLE `receipt_items` ADD COLUMN `packageUnit` TEXT")
        db.execSQL("ALTER TABLE `receipt_items` ADD COLUMN `discountCents` INTEGER")
        db.execSQL("ALTER TABLE `receipt_items` ADD COLUMN `promotion` TEXT")
        db.execSQL("ALTER TABLE `receipt_items` ADD COLUMN `weightedProduct` INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE `receipt_items` ADD COLUMN `returnedProduct` INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE `receipt_items` ADD COLUMN `depositFeeCents` INTEGER")
        db.execSQL("ALTER TABLE `receipt_items` ADD COLUMN `barcode` TEXT")
        db.execSQL("ALTER TABLE `receipt_items` ADD COLUMN `sourceImageIndex` INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE `receipt_items` ADD COLUMN `sourceLineIndex` INTEGER")
        db.execSQL("ALTER TABLE `receipt_items` ADD COLUMN `possibleDuplicate` INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE `receipt_items` ADD COLUMN `disposition` TEXT NOT NULL DEFAULT 'UNSPECIFIED'")
        db.execSQL("CREATE TABLE IF NOT EXISTS `receipt_sources` (`id` TEXT NOT NULL, `receiptId` TEXT NOT NULL, `uri` TEXT NOT NULL, `mimeType` TEXT NOT NULL, `pageIndex` INTEGER NOT NULL, `sha256` TEXT NOT NULL, `width` INTEGER, `height` INTEGER, `qualityJson` TEXT NOT NULL, PRIMARY KEY(`id`), FOREIGN KEY(`receiptId`) REFERENCES `receipts`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_receipt_sources_receiptId` ON `receipt_sources` (`receiptId`)")
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_receipt_sources_receiptId_pageIndex` ON `receipt_sources` (`receiptId`, `pageIndex`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_receipt_sources_sha256` ON `receipt_sources` (`sha256`)")
    }
}
