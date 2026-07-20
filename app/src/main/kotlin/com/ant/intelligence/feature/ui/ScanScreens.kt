package com.ant.intelligence.feature.ui

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil3.compose.AsyncImage
import com.ant.intelligence.R
import com.ant.intelligence.core.designsystem.AntColors
import com.ant.intelligence.feature.*
import com.google.mlkit.common.MlKitException
import com.google.mlkit.vision.documentscanner.GmsDocumentScannerOptions
import com.google.mlkit.vision.documentscanner.GmsDocumentScanning
import com.google.mlkit.vision.documentscanner.GmsDocumentScanningResult
import java.io.File

@Composable
fun ScanScreen(padding: PaddingValues, viewModel: ReceiptJourneyViewModel, onReview: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state) { if (state is ReceiptJourneyState.Review) onReview() }
    when (val current = state) {
        ReceiptJourneyState.Empty -> CameraChooser(padding, viewModel)
        is ReceiptJourneyState.Preview -> DocumentPreview(padding, current, viewModel)
        is ReceiptJourneyState.Processing -> ProcessingScreen(padding, current)
        is ReceiptJourneyState.Error -> ErrorScreen(padding, current, viewModel)
        is ReceiptJourneyState.Review -> ProcessingScreen(padding, ReceiptJourneyState.Processing(current.pages, "Ready for review"))
        is ReceiptJourneyState.Saved -> Unit
    }
}

@Composable
private fun CameraChooser(padding: PaddingValues, viewModel: ReceiptJourneyViewModel) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    var cameraGranted by remember { mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) }
    var denied by remember { mutableStateOf(false) }
    var cameraError by remember { mutableStateOf<String?>(null) }
    var smartScanStarting by remember { mutableStateOf(false) }
    var smartScanError by remember { mutableStateOf<String?>(null) }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted -> cameraGranted = granted; denied = !granted }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris -> viewModel.addDocuments(uris) }
    val imageCapture = remember { ImageCapture.Builder().setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY).build() }
    val documentScanner = remember {
        val options = GmsDocumentScannerOptions.Builder()
            .setGalleryImportAllowed(true)
            .setPageLimit(ReceiptJourneyViewModel.MAX_PAGES)
            .setResultFormats(GmsDocumentScannerOptions.RESULT_FORMAT_JPEG)
            .setScannerMode(GmsDocumentScannerOptions.SCANNER_MODE_FULL)
            .build()
        GmsDocumentScanning.getClient(options)
    }
    val documentScannerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { activityResult ->
        smartScanStarting = false
        if (activityResult.resultCode == Activity.RESULT_OK) {
            val result = GmsDocumentScanningResult.fromActivityResultIntent(activityResult.data)
            val pages = result?.pages.orEmpty().map { it.imageUri }
            if (pages.isEmpty()) {
                smartScanError = "The smart scanner did not return any pages. Try again or use the camera."
            } else {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                viewModel.addDocuments(pages)
            }
        }
    }

    fun startSmartScan() {
        val activity = context.findActivity()
        if (activity == null) {
            smartScanError = "The smart scanner could not open in this window. Use the camera or import images instead."
            return
        }
        smartScanError = null
        smartScanStarting = true
        documentScanner.getStartScanIntent(activity)
            .addOnSuccessListener { sender ->
                documentScannerLauncher.launch(IntentSenderRequest.Builder(sender).build())
            }
            .addOnFailureListener { error ->
                smartScanStarting = false
                smartScanError = when {
                    error is MlKitException && error.errorCode == MlKitException.UNSUPPORTED ->
                        "Smart scan is not supported on this device. The camera and image/PDF import still work."
                    else -> "Smart scan is temporarily unavailable. Check Google Play services, then retry or use the camera."
                }
            }
    }

    LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { PageTitle("Scan receipt", "Smart scan finds edges and lets you crop, rotate and clean every page") }
        item {
            PrimaryButton(
                text = if (smartScanStarting) "Opening smart scan…" else "Smart document scan",
                modifier = Modifier.fillMaxWidth(),
                enabled = !smartScanStarting,
                onClick = ::startSmartScan,
            )
        }
        smartScanError?.let { message ->
            item {
                Surface(color = AntColors.OrangeLight, shape = RoundedCornerShape(14.dp)) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Info, null)
                        Spacer(Modifier.width(10.dp))
                        Text(message, Modifier.weight(1f))
                        TextButton({ smartScanError = null }) { Text("Dismiss") }
                    }
                }
            }
        }
        item {
            Box(Modifier.fillMaxWidth().height(420.dp).clip(RoundedCornerShape(26.dp)).background(AntColors.Ink), contentAlignment = Alignment.Center) {
                if (cameraGranted) CameraPreview(imageCapture)
                else Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Icon(Icons.Outlined.PhotoCamera, null, Modifier.size(68.dp), tint = Color.White)
                    Text(if (denied) "Camera permission was denied" else "Camera access is off", color = Color.White, fontWeight = FontWeight.Bold)
                    Text("ANT only uses the camera when you scan a receipt.", color = Color(0xFFCACAD2), modifier = Modifier.padding(horizontal = 24.dp))
                    PrimaryButton(if (denied) "Try permission again" else "Enable camera") { permission.launch(Manifest.permission.CAMERA) }
                }
                Box(Modifier.matchParentSize().padding(30.dp).clip(RoundedCornerShape(22.dp)).background(Color.Transparent))
            }
        }
        item {
            OutlinedButton(onClick = {
                val file = File(context.cacheDir, "ant-prepared-demo-receipt.png")
                val bitmap = BitmapFactory.decodeResource(context.resources, R.drawable.sample_receipt_hackathon)
                file.outputStream().use { output -> bitmap.compress(Bitmap.CompressFormat.PNG, 100, output) }
                bitmap.recycle()
                viewModel.selectImage(Uri.fromFile(file))
            }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
                Icon(Icons.Outlined.Science, null)
                Spacer(Modifier.width(8.dp))
                Text("Use prepared demo receipt")
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PrimaryButton("Take photo", Modifier.weight(1f), enabled = cameraGranted) {
                    val file = File(context.cacheDir, "receipt-${System.currentTimeMillis()}.jpg")
                    val options = ImageCapture.OutputFileOptions.Builder(file).build()
                    imageCapture.takePicture(options, ContextCompat.getMainExecutor(context), object : ImageCapture.OnImageSavedCallback {
                        override fun onImageSaved(output: ImageCapture.OutputFileResults) = viewModel.addDocuments(listOf(Uri.fromFile(file)))
                        override fun onError(exception: ImageCaptureException) { cameraError = "The photo could not be captured. Check the camera and try again." }
                    })
                }
                OutlinedButton(onClick = { picker.launch(arrayOf("image/*", "application/pdf")) }, Modifier.heightIn(min = 52.dp)) { Icon(Icons.Outlined.PhotoLibrary, null); Spacer(Modifier.width(6.dp)); Text("Images / PDF") }
            }
        }
        cameraError?.let { message -> item { Surface(color = AntColors.OrangeLight, shape = RoundedCornerShape(14.dp)) { Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) { Text(message, Modifier.weight(1f)); TextButton({ cameraError = null }) { Text("Dismiss") } } } } }
        item { Surface(color = AntColors.GreenLight, shape = RoundedCornerShape(16.dp)) { Row(Modifier.padding(15.dp)) { Icon(Icons.Outlined.Lightbulb, null, tint = AntColors.Green); Spacer(Modifier.width(10.dp)); Text("Smart scan works on-device and can correct edges, perspective, rotation, shadows and stains before ANT reads the receipt.") } } }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
private fun CameraPreview(imageCapture: ImageCapture) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current
    AndroidView(
        factory = { PreviewView(it).apply { scaleType = PreviewView.ScaleType.FILL_CENTER } },
        modifier = Modifier.fillMaxSize(),
        update = { previewView ->
            val providerFuture = ProcessCameraProvider.getInstance(context)
            providerFuture.addListener({
                runCatching {
                    val provider = providerFuture.get()
                    val preview = Preview.Builder().build().also { it.surfaceProvider = previewView.surfaceProvider }
                    provider.unbindAll()
                    provider.bindToLifecycle(lifecycle, CameraSelector.DEFAULT_BACK_CAMERA, preview, imageCapture)
                }
            }, ContextCompat.getMainExecutor(context))
        },
    )
}

@Composable
private fun DocumentPreview(padding: PaddingValues, state: ReceiptJourneyState.Preview, viewModel: ReceiptJourneyViewModel) {
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris -> viewModel.addDocuments(uris) }
    LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { PageTitle("Preview receipt", "Order overlapping photos from top to bottom before processing") }
        if (state.preparing) item { LinearProgressIndicator(Modifier.fillMaxWidth()); Text("Checking document quality…", color = AntColors.Muted) }
        itemsIndexed(state.pages, key = { _, page -> page.id }) { index, page ->
            AntCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Page ${index + 1} of ${state.pages.size}", Modifier.weight(1f), fontWeight = FontWeight.Bold)
                    IconButton({ viewModel.movePage(index, -1) }, enabled = index > 0) { Icon(Icons.Outlined.KeyboardArrowUp, "Move page ${index + 1} up") }
                    IconButton({ viewModel.movePage(index, 1) }, enabled = index < state.pages.lastIndex) { Icon(Icons.Outlined.KeyboardArrowDown, "Move page ${index + 1} down") }
                    IconButton({ viewModel.removePage(index) }) { Icon(Icons.Outlined.Delete, "Remove page ${index + 1}") }
                }
                if (page.mimeType == "application/pdf") {
                    Box(Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(18.dp)).background(AntColors.Ink), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) { Icon(Icons.Outlined.PictureAsPdf, "PDF receipt", Modifier.size(54.dp), Color.White); Text("Digital receipt PDF", color = Color.White) }
                    }
                } else AsyncImage(page.uri, "Receipt page ${index + 1} preview", Modifier.fillMaxWidth().heightIn(min = 220.dp, max = 420.dp).clip(RoundedCornerShape(18.dp)), contentScale = androidx.compose.ui.layout.ContentScale.Fit)
                val dimensions = if (page.quality.width != null) "${page.quality.width} × ${page.quality.height}px" else "Document"
                Text(dimensions, color = AntColors.Muted, fontSize = 12.sp)
                page.quality.issues.forEach { issue ->
                    Surface(color = if (issue.severity.name == "BLOCKING") MaterialTheme.colorScheme.errorContainer else AntColors.OrangeLight, shape = RoundedCornerShape(12.dp)) {
                        Column(Modifier.padding(12.dp)) { Text(issue.message, fontWeight = FontWeight.Bold); Text(issue.recoveryAction, fontSize = 13.sp) }
                    }
                }
            }
        }
        if (state.pages.none { it.mimeType == "application/pdf" } && state.pages.size < ReceiptJourneyViewModel.MAX_PAGES) item {
            OutlinedButton({ picker.launch(arrayOf("image/*", "application/pdf")) }, Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Icon(Icons.Outlined.AddPhotoAlternate, null); Spacer(Modifier.width(8.dp)); Text("Add overlapping page") }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(viewModel::retake, Modifier.weight(1f).heightIn(min = 52.dp)) { Text("Start over") }
                PrimaryButton("Process ${if (state.pages.size == 1) "receipt" else "${state.pages.size} pages"}", Modifier.weight(1f), enabled = !state.preparing && state.pages.isNotEmpty() && state.pages.none { it.quality.hasBlockingIssue }, onClick = viewModel::process)
            }
        }
        item { Text("Warnings may be continued with, but every uncertain field must be checked in review. Blocking document errors must be fixed first.", color = AntColors.Muted, fontSize = 13.sp) }
    }
}

@Composable
private fun ProcessingScreen(padding: PaddingValues, state: ReceiptJourneyState.Processing) = ScreenColumn(padding) {
    PageTitle("ANT is organizing your receipt")
    Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp)) {
            CircularProgressIndicator(Modifier.size(72.dp))
            Text(state.stage, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text("Your receipt stays editable before it contributes to insights.", color = AntColors.Muted)
        }
    }
}

@Composable
private fun ErrorScreen(padding: PaddingValues, state: ReceiptJourneyState.Error, viewModel: ReceiptJourneyViewModel) = ScreenColumn(padding) {
    PageTitle("Receipt needs attention")
    Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
        AntCard { Icon(Icons.Outlined.ErrorOutline, null, Modifier.size(50.dp), tint = MaterialTheme.colorScheme.error); Text(state.message, fontSize = 18.sp, fontWeight = FontWeight.Bold); Text("Try another photo or return to the preview.", color = AntColors.Muted) }
    }
    PrimaryButton(if (state.pages.isNotEmpty()) "Back to preview" else "Try again", Modifier.fillMaxWidth(), onClick = viewModel::dismissError)
}

@Composable
fun ReviewReceiptScreen(padding: PaddingValues, viewModel: ReceiptJourneyViewModel, onBack: () -> Unit, onSaved: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state) { if (state is ReceiptJourneyState.Saved) onSaved() }
    val review = state as? ReceiptJourneyState.Review ?: return
    val itemsCents = review.items.sumOf { ((it.lineTotal.toDoubleOrNull() ?: 0.0) * 100).toLong() }
    val totalCents = ((review.total.toDoubleOrNull() ?: 0.0) * 100).toLong()
    val mismatch = kotlin.math.abs(itemsCents - totalCents) > 1
    var receiptDetailsExpanded by remember { mutableStateOf(false) }
    LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { Row(verticalAlignment = Alignment.CenterVertically) { IconButton(onBack) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Back") }; PageTitle("Review receipt", "Confirm only after checking highlighted fields") } }
        item {
            Surface(color = AntColors.GreenLight, shape = RoundedCornerShape(16.dp)) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Outlined.Collections, null, tint = AntColors.Green); Spacer(Modifier.width(10.dp)); Text("${review.pages.size} source ${if (review.pages.size == 1) "page" else "pages"} retained with quality and line provenance.") }
            }
        }
        item {
            val coverage = review.originalExtraction.documentCoverage
            AntCard {
                Text("Document coverage", fontWeight = FontWeight.Bold)
                Text("This checks the photographed receipt, not whether ANT extracted every field.", color = AntColors.Muted, fontSize = 13.sp)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CoverageStatus("Top", coverage.topVisible, Modifier.weight(1f))
                    CoverageStatus("Bottom", coverage.bottomVisible, Modifier.weight(1f))
                    CoverageStatus("One receipt", coverage.multipleReceiptsDetected?.not(), Modifier.weight(1f))
                }
                if (review.pages.size > 1) {
                    coverage.overlapPairs.sortedBy { it.firstImageIndex }.forEach { pair ->
                        val state = when {
                            pair.overlapDetected == true && pair.confidence >= .7 -> "Overlap found"
                            pair.overlapDetected == false -> "Possible gap"
                            else -> "Uncertain"
                        }
                        Text("Pages ${pair.firstImageIndex + 1}–${pair.secondImageIndex + 1}: $state", fontSize = 13.sp)
                    }
                }
            }
        }
        item { OutlinedTextField(review.merchant, viewModel::updateMerchant, Modifier.fillMaxWidth(), label = { Text("Merchant") }, singleLine = true) }
        item { Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) { OutlinedTextField(review.date, viewModel::updateDate, Modifier.weight(1f), label = { Text("Date (YYYY-MM-DD)") }, singleLine = true); OutlinedTextField(review.total, viewModel::updateTotal, Modifier.weight(1f), label = { Text("Total ${review.currency}") }, singleLine = true) } }
        item {
            OutlinedButton({ receiptDetailsExpanded = !receiptDetailsExpanded }, Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Icon(if (receiptDetailsExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore, null); Spacer(Modifier.width(6.dp)); Text("${if (receiptDetailsExpanded) "Hide" else "Review"} receipt details") }
        }
        if (receiptDetailsExpanded) item {
            AntCard {
                Text("Printed and optional fields", fontWeight = FontWeight.Bold)
                OutlinedTextField(review.merchantRawName, { value -> viewModel.updateReceiptDetails(merchantRawName = value) }, Modifier.fillMaxWidth(), label = { Text("Printed merchant name") })
                OutlinedTextField(review.address, { value -> viewModel.updateReceiptDetails(address = value) }, Modifier.fillMaxWidth(), label = { Text("Address") })
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(review.purchaseTime, { value -> viewModel.updateReceiptDetails(purchaseTime = value) }, Modifier.weight(1f), label = { Text("Time") })
                    OutlinedTextField(review.receiptNumber, { value -> viewModel.updateReceiptDetails(receiptNumber = value) }, Modifier.weight(1f), label = { Text("Receipt no.") })
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(review.subtotal, { value -> viewModel.updateReceiptDetails(subtotal = value) }, Modifier.weight(1f), label = { Text("Subtotal") })
                    OutlinedTextField(review.tax, { value -> viewModel.updateReceiptDetails(tax = value) }, Modifier.weight(1f), label = { Text("Tax") })
                    OutlinedTextField(review.discount, { value -> viewModel.updateReceiptDetails(discount = value) }, Modifier.weight(1f), label = { Text("Discount") })
                }
                OutlinedTextField(review.paymentMethodCategory, { value -> viewModel.updateReceiptDetails(paymentMethodCategory = value) }, Modifier.fillMaxWidth(), label = { Text("Payment category (no card details)") })
                OutlinedTextField(review.loyaltyIdentifier, { value -> viewModel.updateReceiptDetails(loyaltyIdentifier = value) }, Modifier.fillMaxWidth(), label = { Text("Loyalty identifier") })
            }
        }
        if (review.warnings.isNotEmpty()) item { Surface(color = AntColors.OrangeLight, shape = RoundedCornerShape(16.dp)) { Column(Modifier.padding(15.dp)) { Text("Please check", fontWeight = FontWeight.Bold); review.warnings.forEach { Text("• $it") } } } }
        itemsIndexed(review.items, key = { _, item -> item.id }) { index, item ->
            var expanded by remember(item.id) { mutableStateOf(item.confidence < .8 || item.possibleDuplicate) }
            AntCard {
                Row(verticalAlignment = Alignment.CenterVertically) { Text("Product ${index + 1}", Modifier.weight(1f), fontWeight = FontWeight.Bold); ConfidenceBadge(item.confidence); IconButton({ viewModel.deleteItem(index) }) { Icon(Icons.Outlined.Delete, "Delete ${item.name}") } }
                Text("Printed: ${item.rawName} · page ${item.sourceImageIndex + 1}${item.sourceLineIndex?.let { ", line $it" }.orEmpty()}", color = AntColors.Muted, fontSize = 12.sp)
                if (item.possibleDuplicate) Text("Possible duplicate from overlapping pages — remove it if it appears twice.", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                OutlinedTextField(item.name, { value -> viewModel.updateItem(index) { it.copy(name = value) } }, Modifier.fillMaxWidth(), label = { Text("Product name") })
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(item.quantity, { value -> viewModel.updateItem(index) { it.copy(quantity = value) } }, Modifier.weight(1f), label = { Text("Quantity") })
                    OutlinedTextField(item.unitPrice, { value -> viewModel.updateItem(index) { it.copy(unitPrice = value) } }, Modifier.weight(1f), label = { Text("Unit price") })
                    OutlinedTextField(item.lineTotal, { value -> viewModel.updateItem(index) { it.copy(lineTotal = value) } }, Modifier.weight(1f), label = { Text("Line total") })
                }
                OutlinedTextField(item.category, { value -> viewModel.updateItem(index) { it.copy(category = value) } }, Modifier.fillMaxWidth(), label = { Text("Category") })
                TextButton({ expanded = !expanded }) { Text(if (expanded) "Hide product details" else "Package, discount and ownership") }
                if (expanded) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(item.brand, { value -> viewModel.updateItem(index) { it.copy(brand = value) } }, Modifier.weight(1f), label = { Text("Brand") })
                        OutlinedTextField(item.variant, { value -> viewModel.updateItem(index) { it.copy(variant = value) } }, Modifier.weight(1f), label = { Text("Variant") })
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(item.packageCount, { value -> viewModel.updateItem(index) { it.copy(packageCount = value) } }, Modifier.weight(1f), label = { Text("Pack count") })
                        OutlinedTextField(item.packageSize, { value -> viewModel.updateItem(index) { it.copy(packageSize = value) } }, Modifier.weight(1f), label = { Text("Pack size") })
                        OutlinedTextField(item.packageUnit, { value -> viewModel.updateItem(index) { it.copy(packageUnit = value) } }, Modifier.weight(1f), label = { Text("Unit") })
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(item.discount, { value -> viewModel.updateItem(index) { it.copy(discount = value) } }, Modifier.weight(1f), label = { Text("Discount") })
                        OutlinedTextField(item.depositFee, { value -> viewModel.updateItem(index) { it.copy(depositFee = value) } }, Modifier.weight(1f), label = { Text("Deposit fee") })
                    }
                    OutlinedTextField(item.promotion, { value -> viewModel.updateItem(index) { it.copy(promotion = value) } }, Modifier.fillMaxWidth(), label = { Text("Promotion") })
                    OutlinedTextField(item.barcode, { value -> viewModel.updateItem(index) { it.copy(barcode = value) } }, Modifier.fillMaxWidth(), label = { Text("Visible barcode") })
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(item.weightedProduct, { viewModel.updateItem(index) { it.copy(weightedProduct = !it.weightedProduct) } }, { Text("Weighted") })
                        FilterChip(item.returnedProduct, { viewModel.updateItem(index) { it.copy(returnedProduct = !it.returnedProduct) } }, { Text("Returned") })
                    }
                    Text("Who was this purchase for?", fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("UNSPECIFIED" to "Unspecified", "SHARED" to "Shared", "GIFTED" to "Gifted", "NOT_PERSONALLY_CONSUMED" to "Not mine").forEach { (value, label) ->
                            FilterChip(item.disposition == value, { viewModel.updateItem(index) { it.copy(disposition = value) } }, { Text(label) })
                        }
                    }
                }
            }
        }
        item { OutlinedButton(viewModel::addItem, Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Icon(Icons.Outlined.Add, null); Spacer(Modifier.width(6.dp)); Text("Add missing item") } }
        if (mismatch) item { Surface(onClick = viewModel::toggleMismatchAcknowledgement, color = AntColors.OrangeLight, shape = RoundedCornerShape(16.dp)) { Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) { Icon(if (review.mismatchAcknowledged) Icons.Outlined.CheckBox else Icons.Outlined.CheckBoxOutlineBlank, null); Spacer(Modifier.width(10.dp)); Column { Text("Totals differ by ${euro(kotlin.math.abs(totalCents - itemsCents))}", fontWeight = FontWeight.Bold); Text("Tap to acknowledge after checking.") } } } }
        item { PrimaryButton(if (review.saving) "Saving…" else "Confirm receipt", Modifier.fillMaxWidth(), enabled = !review.saving && (!mismatch || review.mismatchAcknowledged), onClick = viewModel::confirm) }
        item { Text("Only confirmed receipts contribute to insights. The original image is never changed by your edits.", color = AntColors.Muted, fontSize = 13.sp) }
    }
}

@Composable
private fun CoverageStatus(label: String, verified: Boolean?, modifier: Modifier = Modifier) {
    val (text, color) = when (verified) {
        true -> "Verified" to AntColors.Green
        false -> "Check" to MaterialTheme.colorScheme.error
        null -> "Uncertain" to AntColors.Muted
    }
    Column(modifier) {
        Text(label, fontSize = 12.sp, color = AntColors.Muted)
        Text(text, fontWeight = FontWeight.Bold, color = color, fontSize = 13.sp)
    }
}
