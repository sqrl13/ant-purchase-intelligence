package com.ant.intelligence.feature

import android.content.Context
import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ant.intelligence.core.model.*
import com.ant.intelligence.core.image.ReceiptQualityAnalyzer
import com.ant.intelligence.data.AntRepository
import com.ant.intelligence.data.PreferencesRepository
import com.ant.intelligence.data.local.*
import com.ant.intelligence.data.remote.ReceiptExtractionService
import com.ant.intelligence.data.remote.AccountRepository
import com.ant.intelligence.data.remote.CloudSyncRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.File
import java.security.MessageDigest
import javax.inject.Inject
import kotlin.math.roundToLong

data class StartupUiState(val loading: Boolean = true, val onboardingComplete: Boolean = false, val error: String? = null)

@HiltViewModel
class StartupViewModel @Inject constructor(private val preferences: PreferencesRepository, private val repository: AntRepository) : ViewModel() {
    private val error = MutableStateFlow<String?>(null)
    val state = combine(preferences.onboardingComplete, error) { complete, problem -> StartupUiState(false, complete, problem) }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StartupUiState())
    init { viewModelScope.launch { runCatching { repository.ensureDemoData() }.onFailure { error.value = it.message ?: "Could not prepare demo data." } } }
    fun completeOnboarding() { viewModelScope.launch { preferences.completeOnboarding() } }
}

data class HomeUiState(
    val loading: Boolean = true,
    val receipts: List<ReceiptWithItems> = emptyList(),
    val insights: List<InsightEntity> = emptyList(),
    val predictions: List<PredictionEntity> = emptyList(),
    val shoppingList: List<ShoppingListItemEntity> = emptyList(),
    val goals: List<GoalEntity> = emptyList(),
    val recordedCents: Long = 0,
)

@HiltViewModel
class HomeViewModel @Inject constructor(repository: AntRepository) : ViewModel() {
    val state = combine(repository.receipts, repository.insights, repository.predictions, repository.shoppingList, repository.goals) { receipts, insights, predictions, list, goals ->
        HomeUiState(false, receipts, insights, predictions, list, goals, receipts.filter { it.receipt.status == "CONFIRMED" }.sumOf { it.receipt.totalCents })
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())
}

data class EditableItem(
    val id: String,
    val rawName: String,
    val name: String,
    val originalName: String,
    val brand: String,
    val variant: String,
    val quantity: String,
    val unit: String,
    val packageCount: String,
    val packageSize: String,
    val packageUnit: String,
    val unitPrice: String,
    val lineTotal: String,
    val discount: String,
    val category: String,
    val confidence: Double,
    val promotion: String,
    val weightedProduct: Boolean,
    val returnedProduct: Boolean,
    val depositFee: String,
    val barcode: String,
    val sourceImageIndex: Int,
    val sourceLineIndex: Int?,
    val possibleDuplicate: Boolean,
    val disposition: String = "UNSPECIFIED",
)

data class SelectedDocumentPage(
    val id: String,
    val uri: Uri,
    val mimeType: String,
    val sha256: String,
    val quality: DocumentQualityReport,
)

sealed interface ReceiptJourneyState {
    data object Empty : ReceiptJourneyState
    data class Preview(val pages: List<SelectedDocumentPage>, val preparing: Boolean = false) : ReceiptJourneyState
    data class Processing(val pages: List<SelectedDocumentPage>, val stage: String) : ReceiptJourneyState
    data class Review(
        val pages: List<SelectedDocumentPage>,
        val documentHash: String,
        val merchant: String,
        val merchantRawName: String,
        val address: String,
        val date: String,
        val purchaseTime: String,
        val currency: String,
        val subtotal: String,
        val tax: String,
        val discount: String,
        val total: String,
        val loyaltyIdentifier: String,
        val receiptNumber: String,
        val paymentMethodCategory: String,
        val items: List<EditableItem>,
        val warnings: List<String>,
        val fieldConfidences: ReceiptFieldConfidences,
        val extractionVersion: String,
        val originalExtraction: ReceiptExtractionResult,
        val saving: Boolean = false,
        val mismatchAcknowledged: Boolean = false,
    ) : ReceiptJourneyState
    data class Saved(val receiptId: String) : ReceiptJourneyState
    data class Error(val message: String, val pages: List<SelectedDocumentPage> = emptyList()) : ReceiptJourneyState
}

@HiltViewModel
class ReceiptJourneyViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val extractionService: ReceiptExtractionService,
    private val repository: AntRepository,
    private val qualityAnalyzer: ReceiptQualityAnalyzer,
) : ViewModel() {
    private val _state = MutableStateFlow<ReceiptJourneyState>(ReceiptJourneyState.Empty)
    val state = _state.asStateFlow()

    fun selectImage(uri: Uri) = addDocuments(listOf(uri))
    fun addDocuments(uris: List<Uri>) {
        if (uris.isEmpty()) return
        val current = (_state.value as? ReceiptJourneyState.Preview)?.pages.orEmpty()
        if (current.size + uris.size > MAX_PAGES) return showError("A receipt can contain up to $MAX_PAGES images or one PDF.", current)
        viewModelScope.launch {
            _state.value = ReceiptJourneyState.Preview(current, preparing = true)
            try {
                val added = uris.map { preparePage(it) }
                val combined = current + added
                if (combined.map { it.sha256 }.distinct().size != combined.size) throw IllegalArgumentException("The same receipt page was selected more than once. Remove the duplicate and continue.")
                if (combined.any { it.mimeType == ReceiptQualityAnalyzer.PDF } && combined.size > 1) throw IllegalArgumentException("A PDF must be processed on its own. Remove the other pages or choose images instead.")
                _state.value = ReceiptJourneyState.Preview(combined)
            } catch (error: Throwable) {
                _state.value = ReceiptJourneyState.Error(error.message ?: "The selected document cannot be opened.", current)
            }
        }
    }
    fun removePage(index: Int) = updatePreview { pages -> pages.filterIndexed { itemIndex, _ -> itemIndex != index } }
    fun movePage(index: Int, offset: Int) = updatePreview { pages ->
        val target = index + offset
        if (index !in pages.indices || target !in pages.indices) pages else pages.toMutableList().apply { add(target, removeAt(index)) }
    }
    fun retake() { _state.value = ReceiptJourneyState.Empty }
    fun dismissError() { val pages = (_state.value as? ReceiptJourneyState.Error)?.pages.orEmpty(); _state.value = if (pages.isEmpty()) ReceiptJourneyState.Empty else ReceiptJourneyState.Preview(pages) }

    fun process() {
        val pages = when (val current = _state.value) { is ReceiptJourneyState.Preview -> current.pages; is ReceiptJourneyState.Error -> current.pages; else -> emptyList() }
        if (pages.isEmpty()) return
        if (pages.any { it.quality.hasBlockingIssue }) return showError("One or more pages cannot be processed. Follow the recovery action shown in the preview.", pages)
        viewModelScope.launch {
            try {
                val inputs = pages.mapIndexed { index, page -> ReceiptDocumentInput(readBytes(page.uri), page.mimeType, index) }
                val hash = pages.joinToString("|") { it.sha256 }.encodeToByteArray().sha256()
                if (repository.isDuplicate(hash)) throw IllegalStateException("This receipt looks like a duplicate. Select another photo or delete the existing receipt first.")
                listOf("Reading receipt", "Finding products", "Checking totals", "Organizing categories", "Updating patterns").forEach { stage ->
                    _state.value = ReceiptJourneyState.Processing(pages, stage)
                    kotlinx.coroutines.delay(180)
                }
                val result = repository.applyKnownAliases(
                    extractionService.extractReceipt(inputs).validated().withDocumentCoverageWarnings(pages.size),
                ).markOverlapDuplicates()
                _state.value = result.toReview(pages, hash)
            } catch (error: Throwable) {
                _state.value = ReceiptJourneyState.Error(error.message ?: "ANT could not read this receipt. Try another image or enter the details manually.", pages)
            }
        }
    }

    fun updateMerchant(value: String) = updateReview { copy(merchant = value) }
    fun updateDate(value: String) = updateReview { copy(date = value) }
    fun updateTotal(value: String) = updateReview { copy(total = value) }
    fun updateReceiptDetails(
        merchantRawName: String? = null,
        address: String? = null,
        purchaseTime: String? = null,
        subtotal: String? = null,
        tax: String? = null,
        discount: String? = null,
        loyaltyIdentifier: String? = null,
        receiptNumber: String? = null,
        paymentMethodCategory: String? = null,
    ) = updateReview {
        copy(
            merchantRawName = merchantRawName ?: this.merchantRawName,
            address = address ?: this.address,
            purchaseTime = purchaseTime ?: this.purchaseTime,
            subtotal = subtotal ?: this.subtotal,
            tax = tax ?: this.tax,
            discount = discount ?: this.discount,
            loyaltyIdentifier = loyaltyIdentifier ?: this.loyaltyIdentifier,
            receiptNumber = receiptNumber ?: this.receiptNumber,
            paymentMethodCategory = paymentMethodCategory ?: this.paymentMethodCategory,
        )
    }
    fun toggleMismatchAcknowledgement() = updateReview { copy(mismatchAcknowledged = !mismatchAcknowledged) }
    fun updateItem(index: Int, transform: (EditableItem) -> EditableItem) = updateReview { copy(items = items.mapIndexed { itemIndex, item -> if (itemIndex == index) transform(item) else item }) }
    fun deleteItem(index: Int) = updateReview { copy(items = items.filterIndexed { itemIndex, _ -> itemIndex != index }) }
    fun addItem() = updateReview { copy(items = items + EditableItem("manual-${System.nanoTime()}", "MANUAL", "New item", "New item", "", "", "1", "item", "", "", "", "0.00", "0.00", "0.00", "Unclassified", 1.0, "", false, false, "", "", 0, null, false)) }

    fun confirm() {
        val review = _state.value as? ReceiptJourneyState.Review ?: return
        val totalCents = (review.total.toDoubleOrNull()?.times(100))?.roundToLong() ?: return showError("Enter a valid receipt total.", review.pages)
        val itemCents = review.items.sumOf { (it.lineTotal.toDoubleOrNull()?.times(100))?.roundToLong() ?: 0 }
        if (kotlin.math.abs(totalCents - itemCents) > 1 && !review.mismatchAcknowledged) return showError("The product totals differ from the receipt total. Review them or acknowledge the difference.", review.pages)
        _state.value = review.copy(saving = true)
        viewModelScope.launch {
            try {
                val extraction = ReceiptExtractionResult(
                    merchant = ExtractedField(review.merchant, 1.0), purchaseDate = ExtractedField(review.date, 1.0), currency = review.currency,
                    subtotal = review.subtotal.toDoubleOrNull(), tax = review.tax.toDoubleOrNull(), discount = review.discount.toDoubleOrNull(), total = review.total.toDouble(),
                    items = review.items.map { item -> ExtractedReceiptItem(
                        rawName = item.rawName, normalizedName = item.name, quantity = item.quantity.toDoubleOrNull() ?: 1.0, unit = item.unit.ifBlank { "item" },
                        unitPrice = item.unitPrice.toDoubleOrNull(), lineTotal = item.lineTotal.toDoubleOrNull(), category = item.category, confidence = item.confidence,
                        brand = item.brand.ifBlank { null }, variant = item.variant.ifBlank { null }, packageCount = item.packageCount.toDoubleOrNull(), packageSize = item.packageSize.toDoubleOrNull(), packageUnit = item.packageUnit.ifBlank { null },
                        discount = item.discount.toDoubleOrNull(), promotion = item.promotion.ifBlank { null }, weightedProduct = item.weightedProduct, returnedProduct = item.returnedProduct,
                        depositFee = item.depositFee.toDoubleOrNull(), barcode = item.barcode.ifBlank { null }, sourceImageIndex = item.sourceImageIndex, sourceLineIndex = item.sourceLineIndex, possibleDuplicate = item.possibleDuplicate,
                    ) }, warnings = review.warnings, merchantRawName = review.merchantRawName.ifBlank { null }, address = review.address.ifBlank { null }, purchaseTime = review.purchaseTime.ifBlank { null },
                    loyaltyIdentifier = review.loyaltyIdentifier.ifBlank { null }, receiptNumber = review.receiptNumber.ifBlank { null }, paymentMethodCategory = review.paymentMethodCategory.ifBlank { null },
                    fieldConfidences = review.fieldConfidences, documentCoverage = review.originalExtraction.documentCoverage, extractionVersion = review.extractionVersion,
                )
                val sources = review.pages.mapIndexed { index, page -> ReceiptSourceDraft(page.uri.toString(), page.mimeType, index, page.sha256, page.quality) }
                val dispositions = review.items.associate { it.rawName to it.disposition }
                val originalNames = review.items.associate { it.rawName to it.originalName }
                val id = repository.confirmReceipt(extraction, sources, review.documentHash, dispositions, originalNames, review.originalExtraction)
                _state.value = ReceiptJourneyState.Saved(id)
            } catch (error: Throwable) { _state.value = ReceiptJourneyState.Error(error.message ?: "The receipt could not be saved.", review.pages) }
        }
    }

    private fun updateReview(block: ReceiptJourneyState.Review.() -> ReceiptJourneyState.Review) { (_state.value as? ReceiptJourneyState.Review)?.let { _state.value = it.block() } }
    private fun updatePreview(block: (List<SelectedDocumentPage>) -> List<SelectedDocumentPage>) { (_state.value as? ReceiptJourneyState.Preview)?.let { current -> val pages = block(current.pages); _state.value = if (pages.isEmpty()) ReceiptJourneyState.Empty else ReceiptJourneyState.Preview(pages) } }
    private fun showError(message: String, pages: List<SelectedDocumentPage>) { _state.value = ReceiptJourneyState.Error(message, pages) }
    private fun readBytes(uri: Uri): ByteArray = if (uri.scheme == "file") File(requireNotNull(uri.path)).readBytes() else context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: error("The selected image cannot be opened.")
    private fun mimeFromPath(path: String?): String = when (path?.substringAfterLast('.', "")?.lowercase()) { "png" -> "image/png"; "webp" -> "image/webp"; "pdf" -> "application/pdf"; else -> "image/jpeg" }
    private fun ByteArray.sha256() = MessageDigest.getInstance("SHA-256").digest(this).joinToString("") { "%02x".format(it) }
    private fun preparePage(uri: Uri): SelectedDocumentPage {
        val bytes = readBytes(uri)
        require(bytes.size <= MAX_PAGE_BYTES) { "Each receipt page must be 12 MB or smaller." }
        val mime = context.contentResolver.getType(uri) ?: mimeFromPath(uri.path)
        val quality = qualityAnalyzer.analyze(bytes, mime)
        val hash = bytes.sha256()
        val extension = when (mime) { "image/png" -> "png"; "image/webp" -> "webp"; "application/pdf" -> "pdf"; else -> "jpg" }
        val folder = File(context.filesDir, "receipt-sources").apply { mkdirs() }
        val privateFile = File(folder, "$hash.$extension")
        if (!privateFile.exists()) privateFile.writeBytes(bytes)
        return SelectedDocumentPage(hash, Uri.fromFile(privateFile), mime, hash, quality)
    }
    private fun ReceiptExtractionResult.toReview(pages: List<SelectedDocumentPage>, hash: String) = ReceiptJourneyState.Review(
        pages, hash, merchant.value.orEmpty(), merchantRawName.orEmpty(), address.orEmpty(), purchaseDate.value.orEmpty(), purchaseTime.orEmpty(), currency ?: "EUR",
        subtotal.moneyText(), tax.moneyText(), discount.moneyText(), total.moneyText(), loyaltyIdentifier.orEmpty(), receiptNumber.orEmpty(), paymentMethodCategory.orEmpty(),
        items.mapIndexed { index, item -> EditableItem(
            "item-$index", item.rawName, item.normalizedName ?: item.rawName, item.normalizedName ?: item.rawName, item.brand.orEmpty(), item.variant.orEmpty(), item.quantity.toString(), item.unit ?: "item",
            item.packageCount.numberText(), item.packageSize.numberText(), item.packageUnit.orEmpty(), item.unitPrice.moneyText(), item.lineTotal.moneyText(), item.discount.moneyText(), item.category ?: "Unclassified", item.confidence,
            item.promotion.orEmpty(), item.weightedProduct, item.returnedProduct, item.depositFee.moneyText(), item.barcode.orEmpty(), item.sourceImageIndex, item.sourceLineIndex, item.possibleDuplicate,
        ) }, warnings, fieldConfidences, extractionVersion, this,
    )
    private fun Double?.moneyText() = if (this == null) "" else "%.2f".format(java.util.Locale.US, this)
    private fun Double?.numberText() = if (this == null) "" else "%s".format(java.util.Locale.US, this)
    companion object { const val MAX_PAGES = 6; const val MAX_PAGE_BYTES = 12 * 1024 * 1024 }
}

@HiltViewModel
class ReceiptsViewModel @Inject constructor(private val repository: AntRepository) : ViewModel() {
    val receipts = repository.receipts.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    fun delete(id: String) { viewModelScope.launch { repository.deleteReceipt(id) } }
}

@HiltViewModel
class InsightDetailViewModel @Inject constructor(savedStateHandle: SavedStateHandle, private val repository: AntRepository) : ViewModel() {
    private val id: String = requireNotNull(savedStateHandle["id"])
    val insight = repository.observeInsight(id).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    val receipts = repository.receipts.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    fun feedback(value: String, hide: Boolean = false) { viewModelScope.launch { repository.feedbackInsight(id, value, hide) } }
}

@HiltViewModel
class SettingsViewModel @Inject constructor(private val repository: AntRepository, private val preferences: PreferencesRepository) : ViewModel() {
    val goals = repository.goals.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    fun toggleGoal(id: String, active: Boolean) { viewModelScope.launch { repository.setGoal(id, active) } }
    fun addGoal(title: String) { if (title.isNotBlank()) viewModelScope.launch { repository.addGoal(title.trim()) } }
    fun deleteGoal(id: String) { viewModelScope.launch { repository.deleteGoal(id) } }
    fun resetDemo() { viewModelScope.launch { repository.resetDemoData(); preferences.resetOnboarding() } }
    fun deleteLocalData() { viewModelScope.launch { repository.clearLocalData(); preferences.resetOnboarding() } }
}

@HiltViewModel
class PredictionViewModel @Inject constructor(private val repository: AntRepository) : ViewModel() {
    val predictions = repository.predictions.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val shopping = repository.shoppingList.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    fun add(value: PredictionEntity) { viewModelScope.launch { repository.addPredictionToList(value) } }
    fun dismiss(id: String) { viewModelScope.launch { repository.dismissPrediction(id) } }
}

data class AccountUiState(val signedInEmail: String? = null, val busy: Boolean = false, val message: String? = null, val exportedJson: String? = null)
@HiltViewModel
class AccountViewModel @Inject constructor(private val account: AccountRepository, private val sync: CloudSyncRepository, private val preferences: PreferencesRepository, private val telemetry: com.ant.intelligence.data.TelemetryRepository) : ViewModel() {
    private val busy = MutableStateFlow(false); private val message = MutableStateFlow<String?>(null); private val exported = MutableStateFlow<String?>(null)
    val state = combine(account.session, busy, message, exported) { session, loading, info, json -> AccountUiState(session?.email, loading, info, json) }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AccountUiState())
    fun authenticate(email: String, password: String, register: Boolean, legalAccepted: Boolean) = launch {
        if (register && !legalAccepted) { message.value = "Accept the Terms and Privacy Policy before creating an account."; return@launch }
        if (register) account.register(email, password, com.ant.intelligence.BuildConfig.LEGAL_DOCUMENT_VERSION) else account.login(email, password)
        message.value = "Signed in securely."
    }
    fun push() = launch { preferences.setCloudSyncConsent(true); val revision = sync.push(); telemetry.uploadPending(); message.value = "Encrypted backup uploaded (revision $revision)." }
    fun pull() = launch { preferences.setCloudSyncConsent(true); val count = sync.pull(); telemetry.uploadPending(); message.value = "$count confirmed receipts restored." }
    fun export() = launch { exported.value = account.exportRemoteAccount(); message.value = "Your portable JSON export is ready." }
    fun deleteAccount() = launch { account.deleteRemoteAccount(); message.value = "Cloud account and associated data deleted." }
    fun signOut() { account.signOut(); message.value = "Signed out. Local data remains on this device." }
    fun clearMessage() { message.value = null; exported.value = null }
    private fun launch(block: suspend () -> Unit) { viewModelScope.launch { busy.value = true; runCatching { block() }.onFailure { message.value = it.message ?: "The operation failed." }; busy.value = false } }
}

data class PrivacyUiState(val analytics: Boolean = false, val crashes: Boolean = false, val sync: Boolean = false)
@HiltViewModel
class PrivacyViewModel @Inject constructor(private val preferences: PreferencesRepository) : ViewModel() {
    val state = combine(preferences.analyticsConsent, preferences.crashConsent, preferences.cloudSyncConsent) { analytics, crashes, sync -> PrivacyUiState(analytics, crashes, sync) }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PrivacyUiState())
    fun analytics(value: Boolean) { viewModelScope.launch { preferences.setAnalyticsConsent(value) } }
    fun crashes(value: Boolean) { viewModelScope.launch { preferences.setCrashConsent(value) } }
    fun sync(value: Boolean) { viewModelScope.launch { preferences.setCloudSyncConsent(value) } }
}
