package com.ant.intelligence

import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.ant.intelligence.data.local.AntDatabase
import com.ant.intelligence.data.local.MIGRATION_1_2
import com.ant.intelligence.data.local.MIGRATION_2_3
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MigrationTest {
    @get:Rule val helper = MigrationTestHelper(InstrumentationRegistry.getInstrumentation(), AntDatabase::class.java.canonicalName, FrameworkSQLiteOpenHelperFactory())
    @Test fun migrate1To2PreservesDataAndCreatesPrivacyInfrastructure() {
        val databaseName = "migration-test-1-2"
        helper.createDatabase(databaseName, 1).apply {
            execSQL("INSERT INTO users(id,name,memberSince,currency) VALUES('migration-user','Alex','2026-01-01','EUR')")
            close()
        }
        helper.runMigrationsAndValidate(databaseName, 2, true, MIGRATION_1_2).apply {
            query("SELECT name FROM users WHERE id='migration-user'").use { cursor -> check(cursor.moveToFirst()); check(cursor.getString(0) == "Alex") }
            query("SELECT count(*) FROM sync_metadata").use { cursor -> check(cursor.moveToFirst()); check(cursor.getInt(0) == 0) }
            query("SELECT count(*) FROM telemetry_events").use { cursor -> check(cursor.moveToFirst()); check(cursor.getInt(0) == 0) }
            close()
        }
    }

    @Test fun migrate2To3PreservesReceiptAndAddsTraceableSources() {
        val databaseName = "migration-test-2-3"
        helper.createDatabase(databaseName, 2).apply {
            execSQL("INSERT INTO users(id,name,memberSince,currency) VALUES('migration-user','Alex','2026-01-01','EUR')")
            execSQL("INSERT INTO receipts(id,userId,imageUri,imageHash,merchant,purchaseDate,currency,totalCents,status,extractionConfidence,createdAt,confirmedAt,deletedAt) VALUES('receipt-1','migration-user',NULL,'hash-1','Store','2026-07-15','EUR',300,'CONFIRMED',0.9,1,1,NULL)")
            execSQL("INSERT INTO receipt_items(id,receiptId,productId,rawName,normalizedName,quantity,unit,unitPriceCents,lineTotalCents,category,confidence,userCorrected) VALUES('item-1','receipt-1',NULL,'MILK','Milk',1,'item',300,300,'Dairy',0.9,0)")
            close()
        }
        helper.runMigrationsAndValidate(databaseName, 3, true, MIGRATION_2_3).apply {
            query("SELECT merchant, extractionVersion FROM receipts WHERE id='receipt-1'").use { cursor -> check(cursor.moveToFirst()); check(cursor.getString(0) == "Store"); check(cursor.getString(1) == "receipt-v1") }
            query("SELECT sourceImageIndex, disposition, weightedProduct FROM receipt_items WHERE id='item-1'").use { cursor -> check(cursor.moveToFirst()); check(cursor.getInt(0) == 0); check(cursor.getString(1) == "UNSPECIFIED"); check(cursor.getInt(2) == 0) }
            query("SELECT count(*) FROM receipt_sources").use { cursor -> check(cursor.moveToFirst()); check(cursor.getInt(0) == 0) }
            close()
        }
    }
}
