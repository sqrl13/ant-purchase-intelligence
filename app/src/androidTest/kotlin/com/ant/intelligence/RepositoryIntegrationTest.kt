package com.ant.intelligence

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.ant.intelligence.core.model.*
import com.ant.intelligence.data.AntRepository
import com.ant.intelligence.data.local.AntDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import org.junit.*
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RepositoryIntegrationTest {
    private lateinit var database: AntDatabase
    private lateinit var repository: AntRepository

    @Before fun setup() {
        database = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext<Context>(), AntDatabase::class.java).allowMainThreadQueries().build()
        repository = AntRepository(database, database.antDao(), Json { explicitNulls = false })
    }
    @After fun close() = database.close()

    @Test fun save_confirm_recalculate_delete_and_prediction_update() = runBlocking {
        repository.resetDemoData()
        val before = repository.receipts.first().size
        val result = ReceiptExtractionResult(ExtractedField("Demo Market", 1.0), ExtractedField("2026-07-17", 1.0), total = 3.0, items = listOf(ExtractedReceiptItem("MILK", "Semi-skimmed milk 1 L", 1.0, unitPrice = 3.0, lineTotal = 3.0, category = "Dairy")))
        val id = repository.confirmReceipt(result, null, "unique-test-hash")
        Assert.assertEquals(before + 1, repository.receipts.first().size)
        Assert.assertEquals("CONFIRMED", repository.observeReceipt(id).first()?.receipt?.status)
        Assert.assertTrue(repository.insights.first().isNotEmpty())
        Assert.assertTrue(repository.predictions.first().isNotEmpty())
        val prediction = repository.predictions.first().first()
        repository.addPredictionToList(prediction)
        Assert.assertEquals(prediction.productName, repository.shoppingList.first().first().name)
        repository.deleteReceipt(id)
        Assert.assertEquals(before, repository.receipts.first().size)
        Assert.assertNull(repository.observeReceipt(id).first())
    }

    @Test fun userCorrectionCreatesAliasForTheNextExtraction() = runBlocking {
        repository.resetDemoData()
        val corrected = ReceiptExtractionResult(
            ExtractedField("Demo Market", 1.0), ExtractedField("2026-07-17", 1.0), total = 2.25,
            items = listOf(ExtractedReceiptItem("SPARKLING COLA 2L", "Sparkling cola 2 L", lineTotal = 2.25, category = "Soft drinks")),
        )
        repository.confirmReceipt(corrected, emptyList(), "alias-source-hash", emptyMap(), mapOf("SPARKLING COLA 2L" to "Sparkling cola 2L"))
        val unresolved = corrected.copy(items = listOf(ExtractedReceiptItem("SPARKLING COLA 2L", null, lineTotal = 2.25, category = "Soft drinks", confidence = .4)))
        val resolved = repository.applyKnownAliases(unresolved)
        Assert.assertEquals("Sparkling cola 2 L", resolved.items.single().normalizedName)
        Assert.assertEquals(.99, resolved.items.single().confidence, .001)
    }
}
