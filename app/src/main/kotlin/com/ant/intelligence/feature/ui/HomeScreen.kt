package com.ant.intelligence.feature.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ant.intelligence.core.designsystem.AntColors
import com.ant.intelligence.feature.HomeViewModel

@Composable
fun HomeScreen(padding: PaddingValues, onScan: () -> Unit, onReceipts: () -> Unit, onInsights: () -> Unit, onEvidence: (String) -> Unit, onPredictions: () -> Unit, onGoals: () -> Unit, onReport: () -> Unit, viewModel: HomeViewModel = hiltViewModel()) {
    val state = viewModel.state.collectAsStateWithLifecycle().value
    var showNotifications by remember { mutableStateOf(false) }
    LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) { Text("Good morning,", color = AntColors.Muted); Text("Alex", fontSize = 30.sp, fontWeight = FontWeight.Bold) }
                IconButton(onClick = { showNotifications = true }, modifier = Modifier.size(48.dp)) { Icon(Icons.Outlined.Notifications, "Notifications") }
                Surface(color = AntColors.Green, shape = MaterialTheme.shapes.extraLarge) { Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) { Text("A", color = Color.White, fontWeight = FontWeight.Bold) } }
            }
        }
        if (state.loading) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
        val primary = state.insights.firstOrNull()
        item {
            Card(colors = CardDefaults.cardColors(containerColor = AntColors.Ink), shape = MaterialTheme.shapes.extraLarge) {
                Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Outlined.AutoAwesome, null, tint = AntColors.Green); Spacer(Modifier.width(8.dp)); Text("A pattern in your purchases", color = AntColors.Green, fontWeight = FontWeight.Bold) }
                    Text(primary?.title ?: "Your story starts with one receipt", color = Color.White, fontSize = 25.sp, lineHeight = 31.sp, fontWeight = FontWeight.Bold)
                    Text(primary?.summary ?: "When you are ready, one confirmed receipt can begin a more honest picture.", color = Color(0xFFD0D0D8))
                    primary?.let { insight -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { Button(onClick = { onEvidence(insight.id) }) { Text("See evidence") }; OutlinedButton(onClick = onGoals) { Text("Make it a goal", color = Color.White) } } }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard(euro(state.recordedCents), "Recorded", Modifier.weight(1f))
                MetricCard(state.receipts.size.toString(), "Receipts", Modifier.weight(1f))
                MetricCard(state.goals.count { it.active }.toString(), "Goals", Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickAction(Icons.Outlined.PhotoCamera, "Scan", onScan, Modifier.weight(1f))
                QuickAction(Icons.Outlined.Insights, "Insights", onInsights, Modifier.weight(1f))
                QuickAction(Icons.Outlined.Flag, "Goals", onGoals, Modifier.weight(1f))
                QuickAction(Icons.Outlined.Summarize, "Report", onReport, Modifier.weight(1f))
            }
        }
        item { Text("You may need soon", fontSize = 20.sp, fontWeight = FontWeight.Bold) }
        if (state.predictions.isEmpty()) item { AntCard { Text("Nothing to predict yet", fontWeight = FontWeight.Bold); Text("ANT needs three purchase intervals before it can estimate a range.", color = AntColors.Muted) } }
        else items(state.predictions.size) { index ->
            val prediction = state.predictions[index]
            AntCard(onClick = onPredictions) { Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Outlined.Inventory2, null, tint = AntColors.Green); Spacer(Modifier.width(12.dp)); Column(Modifier.weight(1f)) { Text(prediction.productName, fontWeight = FontWeight.Bold); Text("Likely ${prediction.predictedStart} – ${prediction.predictedEnd}", color = AntColors.Muted) }; Icon(Icons.Outlined.ChevronRight, "Open predictions") } }
        }
        item { Text("Your receipt picture", fontSize = 20.sp, fontWeight = FontWeight.Bold) }
        item { AntCard { Text("${state.receipts.size} confirmed receipts in your picture", fontWeight = FontWeight.Bold); LinearProgressIndicator({ (state.receipts.size / 50f).coerceAtMost(1f) }, Modifier.fillMaxWidth()); Text("This only reflects the receipts you have added.", color = AntColors.Muted, fontSize = 13.sp) } }
        item { TextButton(onClick = onReceipts, modifier = Modifier.fillMaxWidth()) { Text("View receipt history") } }
    }
    if (showNotifications) AlertDialog(onDismissRequest = { showNotifications = false }, title = { Text("Notifications") }, text = { Text("No new notifications. ANT only sends reminders when you explicitly enable them.") }, confirmButton = { TextButton({ showNotifications = false }) { Text("OK") } })
}

@Composable private fun MetricCard(value: String, label: String, modifier: Modifier) = Card(modifier, shape = MaterialTheme.shapes.large, colors = CardDefaults.cardColors(containerColor = Color.White)) { Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) { Text(value, fontSize = 18.sp, fontWeight = FontWeight.Bold, maxLines = 1); Text(label, color = AntColors.Muted, fontSize = 12.sp) } }
@Composable private fun QuickAction(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit, modifier: Modifier) = FilledTonalButton(onClick, modifier.heightIn(min = 64.dp), contentPadding = PaddingValues(8.dp)) { Column(horizontalAlignment = Alignment.CenterHorizontally) { Icon(icon, label); Text(label, fontSize = 11.sp) } }
