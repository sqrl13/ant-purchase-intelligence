package com.ant.intelligence.data.remote

import com.ant.intelligence.core.model.*
import kotlinx.coroutines.delay
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.ResponseBody
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import javax.inject.Inject

interface ReceiptExtractionService {
    suspend fun extractReceipt(documents: List<ReceiptDocumentInput>): ReceiptExtractionResult
}

class MockReceiptExtractionService @Inject constructor() : ReceiptExtractionService {
    override suspend fun extractReceipt(documents: List<ReceiptDocumentInput>): ReceiptExtractionResult {
        require(documents.isNotEmpty() && documents.size <= 6) { "Choose between one and six receipt pages." }
        require(documents.map { it.pageIndex } == documents.indices.toList()) { "Receipt pages must be ordered." }
        require(documents.all { it.bytes.isNotEmpty() && it.bytes.size <= 12 * 1024 * 1024 }) { "Each receipt page must be 12 MB or smaller." }
        require(documents.all { it.mimeType in setOf("image/jpeg", "image/png", "image/webp", "application/pdf") }) { "Unsupported document type." }
        delay(1_200)
        return ReceiptExtractionResult(
            merchant = ExtractedField("Willow Market", .96), purchaseDate = ExtractedField("2026-07-17", .93), currency = "EUR", total = 31.42,
            items = listOf(
                ExtractedReceiptItem("LECHE ENT SEMI 1L", "Semi-skimmed milk 1 L", 2.0, "item", 1.05, 2.10, "Dairy", .96, brand = "Willow Select", packageCount = 2.0, packageSize = 1.0, packageUnit = "l", sourceLineIndex = 1),
                ExtractedReceiptItem("SPARKLING COLA 2L", "Sparkling cola 2 L", 1.0, "item", 2.25, 2.25, "Soft drinks", .54, variant = "Light", packageSize = 2.0, packageUnit = "l", sourceLineIndex = 2),
                ExtractedReceiptItem("PAT FRIT ART 150G", "Potato snacks", 2.0, "item", 1.95, 3.90, "Snacks", .78, packageCount = 2.0, packageSize = 150.0, packageUnit = "g", promotion = "multi-buy", sourceLineIndex = 3),
                ExtractedReceiptItem("LIMP MULTI 750ML", "Cleaning spray 750 ml", 1.0, "item", 2.99, 2.99, "Household", .92, packageSize = 750.0, packageUnit = "ml", sourceLineIndex = 4),
                ExtractedReceiptItem("FRUTA Y VERDURA", "Fruit and vegetables", 1.0, "kg", 5.18, 5.18, "Fruit and vegetables", .87, weightedProduct = true, sourceLineIndex = 5),
                ExtractedReceiptItem("OTROS PRODUCTOS", "Other groceries", 1.0, "item", 15.00, 15.00, "Groceries", .80, sourceLineIndex = 6),
            ), warnings = listOf("Check the abbreviated sparkling drink name."), merchantRawName = "WILLOW MARKET", receiptNumber = "DEMO-1707",
            fieldConfidences = ReceiptFieldConfidences(currency = .99, total = .98, receiptNumber = .91),
            documentCoverage = DocumentCoverage(
                sourceCount = documents.size,
                topVisible = true,
                bottomVisible = true,
                multipleReceiptsDetected = false,
                confidence = .99,
                overlapPairs = (0 until documents.lastIndex).map { index -> DocumentOverlapAssessment(index, index + 1, true, .99) },
            ),
        ).validated()
    }
}

interface ReceiptExtractionApi {
    @Multipart @POST("api/receipts/extract")
    suspend fun extract(@Part receipts: List<MultipartBody.Part>): ResponseBody
}

class RemoteReceiptExtractionService @Inject constructor(private val api: ReceiptExtractionApi, private val json: Json) : ReceiptExtractionService {
    override suspend fun extractReceipt(documents: List<ReceiptDocumentInput>): ReceiptExtractionResult {
        require(documents.isNotEmpty() && documents.size <= 6)
        require(documents.map { it.pageIndex } == documents.indices.toList())
        require(documents.all { it.bytes.isNotEmpty() && it.bytes.size <= 12 * 1024 * 1024 })
        require(documents.all { it.mimeType in setOf("image/jpeg", "image/png", "image/webp", "application/pdf") })
        val parts = documents.map { document ->
            val extension = if (document.mimeType == "application/pdf") "pdf" else document.mimeType.substringAfter('/').replace("jpeg", "jpg")
            val body = document.bytes.toRequestBody(document.mimeType.toMediaType())
            MultipartBody.Part.createFormData("receipt", "receipt-${document.pageIndex + 1}.$extension", body)
        }
        val response = api.extract(parts).string()
        return json.decodeFromString<ReceiptExtractionResult>(response).validated()
    }
}
