package com.ant.intelligence.feature.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ant.intelligence.core.designsystem.AntColors
import com.ant.intelligence.feature.ReceiptsViewModel

@Composable
fun ReceiptHistoryScreen(padding: PaddingValues, onBack: () -> Unit, viewModel: ReceiptsViewModel = hiltViewModel()) {
    val receipts by viewModel.receipts.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }
    var deleting by remember { mutableStateOf<String?>(null) }
    val visible = receipts.filter { it.receipt.merchant.contains(query, true) || it.receipt.purchaseDate.contains(query) }
    LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Row(verticalAlignment = Alignment.CenterVertically) { IconButton(onBack) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Back") }; PageTitle("Receipts", "Confirmed purchases and processing history") } }
        item { OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth(), leadingIcon = { Icon(Icons.Outlined.Search, null) }, label = { Text("Search merchant or date") }, singleLine = true) }
        if (visible.isEmpty()) item { AntCard { Icon(Icons.AutoMirrored.Outlined.ReceiptLong, null); Text("No matching receipts", fontWeight = FontWeight.Bold); Text("Scan a receipt or change the search.", color = AntColors.Muted) } }
        items(visible, key = { it.receipt.id }) { value ->
            AntCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.AutoMirrored.Outlined.ReceiptLong, null, tint = AntColors.Green)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) { Text(value.receipt.merchant, fontWeight = FontWeight.Bold); Text("${value.receipt.purchaseDate} · ${value.items.size} items · ${value.receipt.status.lowercase()}", color = AntColors.Muted) }
                    Text(euro(value.receipt.totalCents), fontWeight = FontWeight.Bold)
                    IconButton({ deleting = value.receipt.id }) { Icon(Icons.Outlined.Delete, "Delete receipt") }
                }
                value.items.take(3).forEach { Text("${it.normalizedName} · ${euro(it.lineTotalCents)}", fontSize = MaterialTheme.typography.bodySmall.fontSize) }
                if (value.items.size > 3) Text("+ ${value.items.size - 3} more products", color = AntColors.Muted)
            }
        }
    }
    deleting?.let { id -> AlertDialog(onDismissRequest = { deleting = null }, title = { Text("Delete receipt?") }, text = { Text("It will be removed from future insight calculations and evidence.") }, confirmButton = { TextButton({ viewModel.delete(id); deleting = null }) { Text("Delete") } }, dismissButton = { TextButton({ deleting = null }) { Text("Cancel") } }) }
}
