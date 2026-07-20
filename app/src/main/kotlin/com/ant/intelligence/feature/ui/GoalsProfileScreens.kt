package com.ant.intelligence.feature.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ant.intelligence.core.designsystem.AntColors
import com.ant.intelligence.feature.HomeViewModel
import com.ant.intelligence.feature.SettingsViewModel

@Composable
fun GoalsScreen(padding: PaddingValues, viewModel: SettingsViewModel = hiltViewModel()) {
    val goals by viewModel.goals.collectAsStateWithLifecycle()
    var creating by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { PageTitle("Goals", "Small changes measured only from confirmed receipts") }
        item { Surface(color = AntColors.GreenLight, shape = MaterialTheme.shapes.large) { Text("Receipt coverage may be incomplete, so progress is always an estimate.", Modifier.padding(16.dp)) } }
        item { PrimaryButton("Create goal", Modifier.fillMaxWidth()) { creating = true } }
        items(goals, key = { it.id }) { goal ->
            AntCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(goalIcon(goal.type), null, tint = AntColors.Green)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) { Text(goal.title, fontWeight = FontWeight.Bold); Text(goalDescription(goal.type), color = AntColors.Muted, fontSize = 13.sp) }
                    Switch(goal.active, { viewModel.toggleGoal(goal.id, it) })
                    IconButton({ viewModel.deleteGoal(goal.id) }) { Icon(Icons.Outlined.Delete, "Delete ${goal.title}") }
                }
            }
        }
    }
    if (creating) AlertDialog(onDismissRequest = { creating = false }, title = { Text("Create goal") }, text = { OutlinedTextField(title, { title = it }, label = { Text("Goal title") }, singleLine = true) }, confirmButton = { TextButton({ viewModel.addGoal(title); title = ""; creating = false }, enabled = title.isNotBlank()) { Text("Create") } }, dismissButton = { TextButton({ creating = false }) { Text("Cancel") } })
}

@Composable
fun ProfileScreen(padding: PaddingValues, onReceipts: () -> Unit, onAccount: () -> Unit, onPrivacy: () -> Unit, settings: SettingsViewModel = hiltViewModel(), home: HomeViewModel = hiltViewModel()) {
    val state by home.state.collectAsStateWithLifecycle()
    var resetDialog by remember { mutableStateOf(false) }
    var deleteDialog by remember { mutableStateOf(false) }
    var info by remember { mutableStateOf<String?>(null) }
    LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { PageTitle("Profile", "Preferences, privacy and local demo data") }
        item { Card(colors = CardDefaults.cardColors(containerColor = AntColors.Ink), shape = MaterialTheme.shapes.extraLarge) { Row(Modifier.padding(22.dp), verticalAlignment = Alignment.CenterVertically) { Surface(color = AntColors.Green, shape = MaterialTheme.shapes.extraLarge) { Box(Modifier.size(66.dp), contentAlignment = Alignment.Center) { Text("A", fontSize = 26.sp, fontWeight = FontWeight.Bold) } }; Spacer(Modifier.width(15.dp)); Column { Text("Alex", color = androidx.compose.ui.graphics.Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold); Text("Demo member since March 2026", color = androidx.compose.ui.graphics.Color.LightGray) } } } }
        item { Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { ProfileMetric(state.receipts.size.toString(), "Receipts", Modifier.weight(1f)); ProfileMetric("€234", "Estimated savings", Modifier.weight(1f)); ProfileMetric(state.goals.count { it.active }.toString(), "Goals", Modifier.weight(1f)) } }
        item { Text("Settings", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) }
        item { SettingsRow(Icons.AutoMirrored.Outlined.ReceiptLong, "Receipt history", onReceipts) }
        item { SettingsRow(Icons.Outlined.CloudSync, "Account & encrypted sync", onAccount) }
        item { SettingsRow(Icons.Outlined.Notifications, "Notifications") { info = "Notifications are optional and remain disabled in this demo build." } }
        item { SettingsRow(Icons.Outlined.Euro, "Currency · EUR") { info = "The demo dataset uses EUR. Currency is stored on every receipt." } }
        item { SettingsRow(Icons.Outlined.Language, "Language · English") { info = "English is the MVP language; Spanish resources are planned." } }
        item { SettingsRow(Icons.Outlined.PrivacyTip, "Privacy choices & data rights", onPrivacy) }
        item { SettingsRow(Icons.Outlined.FileDownload, "Export data") { info = "Data export requires the production backend and is not available in offline demo mode." } }
        item { SettingsRow(Icons.Outlined.RestartAlt, "Reset demo data") { resetDialog = true } }
        item { SettingsRow(Icons.Outlined.DeleteForever, "Delete local account data") { deleteDialog = true } }
        item { SettingsRow(Icons.Outlined.Info, "About ANT") { info = "ANT turns confirmed receipt data into evidence-backed purchase discoveries. It is not a medical or banking application." } }
    }
    if (resetDialog) AlertDialog({ resetDialog = false }, title = { Text("Reset demo data?") }, text = { Text("This restores the seeded three-month history and removes changes made during the demo.") }, confirmButton = { TextButton({ settings.resetDemo(); resetDialog = false }) { Text("Reset") } }, dismissButton = { TextButton({ resetDialog = false }) { Text("Cancel") } })
    if (deleteDialog) AlertDialog({ deleteDialog = false }, title = { Text("Delete all local data?") }, text = { Text("All local receipts, items, insights, goals and predictions will be permanently removed from this device.") }, confirmButton = { TextButton({ settings.deleteLocalData(); deleteDialog = false }) { Text("Delete", color = MaterialTheme.colorScheme.error) } }, dismissButton = { TextButton({ deleteDialog = false }) { Text("Cancel") } })
    info?.let { message -> AlertDialog({ info = null }, title = { Text("ANT") }, text = { Text(message) }, confirmButton = { TextButton({ info = null }) { Text("OK") } }) }
}

@Composable private fun ProfileMetric(value: String, label: String, modifier: Modifier) = Card(modifier) { Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) { Text(value, fontSize = 18.sp, fontWeight = FontWeight.Bold); Text(label, color = AntColors.Muted, fontSize = 11.sp) } }
@Composable private fun SettingsRow(icon: ImageVector, title: String, onClick: () -> Unit) = AntCard(onClick = onClick) { Row(verticalAlignment = Alignment.CenterVertically) { Icon(icon, null, tint = AntColors.Green); Spacer(Modifier.width(12.dp)); Text(title, Modifier.weight(1f), fontWeight = FontWeight.SemiBold); Icon(Icons.Outlined.ChevronRight, "Open $title") } }
private fun goalIcon(type: String): ImageVector = when (type) { "save_money" -> Icons.Outlined.Savings; "reduce_impulse" -> Icons.Outlined.Psychology; "improve_nutrition" -> Icons.Outlined.Spa; "support_weight_goal" -> Icons.Outlined.Balance; "reduce_food_waste" -> Icons.Outlined.Recycling; else -> Icons.Outlined.Inventory2 }
private fun goalDescription(type: String): String = when (type) { "save_money" -> "Track estimated savings opportunities"; "reduce_impulse" -> "Notice recurring unplanned purchases"; "improve_nutrition" -> "Purchase-based observations only"; "support_weight_goal" -> "No promises or medical conclusions"; "reduce_food_waste" -> "Use recurring purchase timing"; else -> "Remember products likely needed soon" }
