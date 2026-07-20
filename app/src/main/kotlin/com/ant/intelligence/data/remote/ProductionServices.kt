package com.ant.intelligence.data.remote

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import com.ant.intelligence.data.local.*
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.*
import okhttp3.Interceptor
import okhttp3.Authenticator
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.ResponseBody
import retrofit2.http.*
import java.security.KeyStore
import java.util.UUID
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.inject.Inject
import javax.inject.Singleton

interface ProductionApi {
    @POST("api/auth/register") suspend fun register(@Body body: okhttp3.RequestBody): ResponseBody
    @POST("api/auth/login") suspend fun login(@Body body: okhttp3.RequestBody): ResponseBody
    @POST("api/auth/refresh") suspend fun refresh(@Body body: okhttp3.RequestBody): ResponseBody
    @PUT("api/sync") suspend fun pushSync(@Body body: okhttp3.RequestBody): ResponseBody
    @GET("api/sync") suspend fun pullSync(): ResponseBody
    @POST("api/telemetry") suspend fun uploadTelemetry(@Body body: okhttp3.RequestBody): ResponseBody
    @GET("api/account/export") suspend fun exportAccount(): ResponseBody
    @DELETE("api/account") suspend fun deleteAccount(): ResponseBody
}

@Serializable data class AuthTokens(val userId: String, val email: String, val accessToken: String, val refreshToken: String, val expiresInSeconds: Int)

@Singleton
class SecureTokenStore @Inject constructor(@ApplicationContext context: Context) {
    private val preferences = context.getSharedPreferences("ant_secure_session", Context.MODE_PRIVATE)
    private val alias = "ant_session_aes_v1"
    fun load(): AuthTokens? = preferences.getString("sealed", null)?.let { runCatching { Json.decodeFromString<AuthTokens>(decrypt(it)) }.getOrNull() }
    fun save(tokens: AuthTokens) { preferences.edit().putString("sealed", encrypt(Json.encodeToString(tokens))).apply() }
    fun clear() { preferences.edit().clear().apply() }
    private fun key(): SecretKey {
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (store.getKey(alias, null) as? SecretKey)?.let { return it }
        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore").apply {
            init(KeyGenParameterSpec.Builder(alias, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT).setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).setKeySize(256).build())
        }.generateKey()
    }
    private fun encrypt(value: String): String { val cipher = Cipher.getInstance("AES/GCM/NoPadding"); cipher.init(Cipher.ENCRYPT_MODE, key()); return Base64.encodeToString(cipher.iv + cipher.doFinal(value.toByteArray()), Base64.NO_WRAP) }
    private fun decrypt(value: String): String { val bytes = Base64.decode(value, Base64.NO_WRAP); val cipher = Cipher.getInstance("AES/GCM/NoPadding"); cipher.init(Cipher.DECRYPT_MODE, key(), GCMParameterSpec(128, bytes.copyOfRange(0, 12))); return cipher.doFinal(bytes.copyOfRange(12, bytes.size)).decodeToString() }
}

@Singleton
class AccountRepository @Inject constructor(private val api: ProductionApi, private val tokenStore: SecureTokenStore, private val json: Json) {
    private val _session = MutableStateFlow(tokenStore.load())
    val session = _session.asStateFlow()
    suspend fun register(email: String, password: String, legalVersion: String) = authenticate(api.register(authBody(email, password, legalVersion)))
    suspend fun login(email: String, password: String) = authenticate(api.login(authBody(email, password)))
    fun signOut() { tokenStore.clear(); _session.value = null }
    suspend fun deleteRemoteAccount() { requireNotNull(_session.value); api.deleteAccount().use { require(it.string().contains("\"deleted\":true")) }; signOut() }
    suspend fun exportRemoteAccount(): String = api.exportAccount().string()
    private fun authBody(email: String, password: String, legalVersion: String? = null): okhttp3.RequestBody {
        val values = linkedMapOf("email" to email, "password" to password)
        if (legalVersion != null) values["legalVersion"] = legalVersion
        return json.encodeToString(values).toRequestBody(JSON)
    }
    private fun authenticate(body: ResponseBody): AuthTokens {
        val root = json.parseToJsonElement(body.string()).jsonObject
        val error = root["error"]?.takeUnless { it is JsonNull }; require(error == null) { "Authentication failed. Check your details and try again." }
        return json.decodeFromJsonElement<AuthTokens>(root.getValue("data")).also { tokenStore.save(it); _session.value = it }
    }
    companion object { val JSON = "application/json; charset=utf-8".toMediaType() }
}

class BearerInterceptor @Inject constructor(private val tokenStore: SecureTokenStore) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): okhttp3.Response {
        val token = tokenStore.load()?.accessToken
        val request = if (token == null) chain.request() else chain.request().newBuilder().header("Authorization", "Bearer $token").build()
        return chain.proceed(request)
    }
}

class TokenAuthenticator @Inject constructor(private val tokenStore: SecureTokenStore, private val json: Json) : Authenticator {
    override fun authenticate(route: okhttp3.Route?, response: okhttp3.Response): okhttp3.Request? {
        if (responseCount(response) >= 2) return null
        val current = tokenStore.load() ?: return null
        val requestJson = json.encodeToString(mapOf("refreshToken" to current.refreshToken)).toRequestBody(AccountRepository.JSON)
        val request = okhttp3.Request.Builder().url(com.ant.intelligence.BuildConfig.BACKEND_BASE_URL + "api/auth/refresh").post(requestJson).build()
        val refreshed = runCatching { okhttp3.OkHttpClient().newCall(request).execute().use { call ->
            if (!call.isSuccessful) return@use null
            val root = json.parseToJsonElement(call.body?.string() ?: return@use null).jsonObject
            json.decodeFromJsonElement<AuthTokens>(root.getValue("data"))
        } }.getOrNull() ?: return null
        tokenStore.save(refreshed)
        return response.request.newBuilder().header("Authorization", "Bearer ${refreshed.accessToken}").build()
    }
    private fun responseCount(response: okhttp3.Response): Int { var count = 1; var prior = response.priorResponse; while (prior != null) { count++; prior = prior.priorResponse }; return count }
}

@Serializable data class CloudSource(val id: String, val mimeType: String, val pageIndex: Int, val sha256: String, val width: Int?, val height: Int?, val qualityJson: String)
@Serializable data class CloudItem(
    val id: String, val receiptId: String, val productId: String?, val rawName: String, val normalizedName: String, val quantity: Double, val unit: String,
    val unitPriceCents: Long?, val lineTotalCents: Long, val category: String, val confidence: Double, val userCorrected: Boolean,
    val brand: String?, val variant: String?, val packageCount: Double?, val packageSize: Double?, val packageUnit: String?, val discountCents: Long?, val promotion: String?,
    val weightedProduct: Boolean, val returnedProduct: Boolean, val depositFeeCents: Long?, val barcode: String?, val sourceImageIndex: Int, val sourceLineIndex: Int?,
    val possibleDuplicate: Boolean, val disposition: String,
)
@Serializable data class CloudReceipt(
    val id: String, val imageHash: String?, val merchant: String, val purchaseDate: String, val currency: String, val totalCents: Long, val extractionConfidence: Double,
    val createdAt: Long, val confirmedAt: Long?, val merchantRawName: String?, val address: String?, val purchaseTime: String?, val subtotalCents: Long?, val taxCents: Long?,
    val discountCents: Long?, val loyaltyIdentifier: String?, val receiptNumber: String?, val paymentMethodCategory: String?, val rawExtractionJson: String?, val extractionVersion: String,
    val items: List<CloudItem>, val sources: List<CloudSource>,
)
@Serializable data class CloudPayload(val receipts: List<CloudReceipt>)
@Serializable data class SyncSnapshot(val schemaVersion: Int = 3, val deviceId: String, val revision: Long, val updatedAt: String, val payload: CloudPayload)

@Singleton
class CloudSyncRepository @Inject constructor(private val dao: AntDao, private val api: ProductionApi, private val account: AccountRepository, private val json: Json, @ApplicationContext context: Context) {
    private val deviceId = context.getSharedPreferences("ant_device", Context.MODE_PRIVATE).let { prefs -> prefs.getString("device_id", null) ?: UUID.randomUUID().toString().also { prefs.edit().putString("device_id", it).apply() } }
    val metadata = dao.observeSyncMetadata()
    suspend fun push(): Long {
        val session = requireNotNull(account.session.value) { "Sign in before syncing." }
        val revision = System.currentTimeMillis()
        val receipts = dao.confirmedReceipts().map { value ->
            CloudReceipt(
                value.receipt.id, value.receipt.imageHash, value.receipt.merchant, value.receipt.purchaseDate, value.receipt.currency, value.receipt.totalCents, value.receipt.extractionConfidence, value.receipt.createdAt,
                value.receipt.confirmedAt, value.receipt.merchantRawName, value.receipt.address, value.receipt.purchaseTime, value.receipt.subtotalCents, value.receipt.taxCents, value.receipt.discountCents,
                value.receipt.loyaltyIdentifier, value.receipt.receiptNumber, value.receipt.paymentMethodCategory, value.receipt.rawExtractionJson, value.receipt.extractionVersion,
                value.items.map { CloudItem(it.id, it.receiptId, it.productId, it.rawName, it.normalizedName, it.quantity, it.unit, it.unitPriceCents, it.lineTotalCents, it.category, it.confidence, it.userCorrected, it.brand, it.variant, it.packageCount, it.packageSize, it.packageUnit, it.discountCents, it.promotion, it.weightedProduct, it.returnedProduct, it.depositFeeCents, it.barcode, it.sourceImageIndex, it.sourceLineIndex, it.possibleDuplicate, it.disposition) },
                value.sources.map { CloudSource(it.id, it.mimeType, it.pageIndex, it.sha256, it.width, it.height, it.qualityJson) },
            )
        }
        val snapshot = SyncSnapshot(deviceId = deviceId, revision = revision, updatedAt = java.time.Instant.now().toString(), payload = CloudPayload(receipts))
        val response = api.pushSync(json.encodeToString(snapshot).toRequestBody(AccountRepository.JSON)).string(); require(response.contains("\"accepted\":true")) { "A newer cloud revision exists. Download it before uploading." }
        dao.upsertSyncMetadata(SyncMetadataEntity(session.userId, deviceId, revision, revision, System.currentTimeMillis(), null)); return revision
    }
    suspend fun pull(): Int {
        val session = requireNotNull(account.session.value) { "Sign in before syncing." }
        val root = json.parseToJsonElement(api.pullSync().string()).jsonObject
        val data = root["data"]?.takeUnless { it is JsonNull } ?: return 0
        val snapshot = json.decodeFromJsonElement<SyncSnapshot>(data)
        val localUserId = "demo-user"
        dao.upsertReceipts(snapshot.payload.receipts.map { value -> ReceiptEntity(
            id = value.id, userId = localUserId, imageUri = null, imageHash = value.imageHash ?: "cloud-${value.id}", merchant = value.merchant,
            purchaseDate = value.purchaseDate, currency = value.currency, totalCents = value.totalCents, status = "CONFIRMED", extractionConfidence = value.extractionConfidence,
            createdAt = value.createdAt, confirmedAt = value.confirmedAt, merchantRawName = value.merchantRawName, address = value.address, purchaseTime = value.purchaseTime,
            subtotalCents = value.subtotalCents, taxCents = value.taxCents, discountCents = value.discountCents, loyaltyIdentifier = value.loyaltyIdentifier, receiptNumber = value.receiptNumber,
            paymentMethodCategory = value.paymentMethodCategory, rawExtractionJson = value.rawExtractionJson, extractionVersion = value.extractionVersion,
        ) })
        dao.insertItems(snapshot.payload.receipts.flatMap { receipt -> receipt.items.map { item -> ReceiptItemEntity(
            id = item.id, receiptId = receipt.id, productId = item.productId, rawName = item.rawName, normalizedName = item.normalizedName, quantity = item.quantity, unit = item.unit,
            unitPriceCents = item.unitPriceCents, lineTotalCents = item.lineTotalCents, category = item.category, confidence = item.confidence, userCorrected = item.userCorrected,
            brand = item.brand, variant = item.variant, packageCount = item.packageCount, packageSize = item.packageSize, packageUnit = item.packageUnit, discountCents = item.discountCents,
            promotion = item.promotion, weightedProduct = item.weightedProduct, returnedProduct = item.returnedProduct, depositFeeCents = item.depositFeeCents, barcode = item.barcode,
            sourceImageIndex = item.sourceImageIndex, sourceLineIndex = item.sourceLineIndex, possibleDuplicate = item.possibleDuplicate, disposition = item.disposition,
        ) } })
        dao.insertReceiptSources(snapshot.payload.receipts.flatMap { receipt -> receipt.sources.map { source -> ReceiptSourceEntity(source.id, receipt.id, "", source.mimeType, source.pageIndex, source.sha256, source.width, source.height, source.qualityJson) } })
        dao.upsertSyncMetadata(SyncMetadataEntity(session.userId, deviceId, snapshot.revision, snapshot.revision, System.currentTimeMillis(), null)); return snapshot.payload.receipts.size
    }
}
