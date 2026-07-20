package com.ant.intelligence.feature.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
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
import com.ant.intelligence.feature.InsightDetailViewModel

@Composable
fun InsightsScreen(padding: PaddingValues, onEvidence: (String) -> Unit, onPredictions: () -> Unit, viewModel: HomeViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var selected by rememberSaveable { mutableStateOf("Discoveries") }
    var time by rememberSaveable { mutableStateOf("Three months") }
    val tabs = listOf("Discoveries", "Spending", "Patterns", "Predictions", "Nutrition")
    val visible = state.insights.filter { insight -> when (selected) { "Spending" -> insight.type in setOf("recurring_small_expense", "category_concentration", "price_trend"); "Patterns" -> insight.type == "weekday_pattern"; "Nutrition" -> insight.type == "nutrition_frequency"; "Predictions" -> false; else -> true } }
    LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { PageTitle("Insights", "Deterministic analyses from confirmed receipts") }
        item { PrimaryScrollableTabRow(tabs.indexOf(selected), edgePadding = 0.dp) { tabs.forEach { tab -> Tab(selected == tab, { selected = tab }, text = { Text(tab) }) } } }
        item { Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { listOf("This week", "This month", "Three months").forEach { value -> FilterChip(time == value, { time = value }, { Text(value) }) } } }
        if (selected == "Predictions") item { AntCard(onClick = onPredictions) { Icon(Icons.Outlined.Inventory2, null, tint = AntColors.Green); Text("Open predicted needs", fontWeight = FontWeight.Bold); Text("Predictions use at least three historical intervals and show ranges.", color = AntColors.Muted) } }
        if (selected == "Nutrition") item { Surface(color = AntColors.GreenLight, shape = MaterialTheme.shapes.large) { Text("ANT analyzes purchases, not actual consumption. It cannot know who consumed, shared, stored or discarded a product.", Modifier.padding(16.dp)) } }
        if (visible.isEmpty() && selected != "Predictions") item { AntCard { Text("No insights for this filter", fontWeight = FontWeight.Bold); Text("ANT needs more confirmed receipt history.", color = AntColors.Muted) } }
        items(visible, key = { it.id }) { insight ->
            AntCard(onClick = { onEvidence(insight.id) }) {
                Row(verticalAlignment = Alignment.CenterVertically) { Icon(if (insight.type == "nutrition_frequency") Icons.Outlined.Spa else Icons.Outlined.AutoGraph, null, tint = AntColors.Green); Spacer(Modifier.width(10.dp)); Text(insight.metric, fontSize = 28.sp, fontWeight = FontWeight.Bold) }
                Text(insight.title, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Text(insight.summary, color = AntColors.Muted)
                Row(verticalAlignment = Alignment.CenterVertically) { ConfidenceBadge(insight.confidence); Spacer(Modifier.weight(1f)); Text("See evidence", color = AntColors.Green, fontWeight = FontWeight.Bold) }
            }
        }
    }
}

@Composable
fun EvidenceScreen(padding: PaddingValues, onBack: () -> Unit, onCreateGoal: () -> Unit, viewModel: InsightDetailViewModel = hiltViewModel()) {
    val value by viewModel.insight.collectAsStateWithLifecycle()
    val receipts by viewModel.receipts.collectAsStateWithLifecycle()
    val data = value
    if (data == null) { Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) { CircularProgressIndicator() }; return }
    val evidenceIds = data.evidence.map { it.receiptId }.toSet()
    val evidenceReceipts = receipts.filter { it.receipt.id in evidenceIds }
    LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { Row(verticalAlignment = Alignment.CenterVertically) { IconButton(onBack) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Back") }; PageTitle("Why ANT noticed this", "Evidence and reproducible calculation") } }
        item { Card(colors = CardDefaults.cardColors(containerColor = AntColors.Ink), shape = MaterialTheme.shapes.extraLarge) { Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) { Text(data.insight.metric, color = AntColors.Green, fontSize = 38.sp, fontWeight = FontWeight.Bold); Text(data.insight.title, color = Color.White, fontSize = 24.sp, lineHeight = 30.sp, fontWeight = FontWeight.Bold); ConfidenceBadge(data.insight.confidence) } } }
        item { Section("Period analyzed", data.insight.period) }
        item { Text("Supporting receipts", fontSize = 20.sp, fontWeight = FontWeight.Bold) }
        items(evidenceReceipts.take(12), key = { it.receipt.id }) { receipt -> AntCard { Row { Column(Modifier.weight(1f)) { Text(receipt.receipt.merchant, fontWeight = FontWeight.Bold); Text(receipt.receipt.purchaseDate, color = AntColors.Muted); Text(receipt.items.joinToString { it.normalizedName }, maxLines = 2) }; Text(euro(receipt.receipt.totalCents), fontWeight = FontWeight.Bold) } } }
        item { Section("Calculation", data.insight.calculation) }
        item { Section("Limitations", data.insight.limitations, AntColors.OrangeLight) }
        item { Section("Suggested action", "Try one small change and use future confirmed receipts to measure whether it helps.", AntColors.GreenLight) }
        item { PrimaryButton("Create goal", Modifier.fillMaxWidth(), onClick = onCreateGoal) }
        item { Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) { TextButton({ viewModel.feedback("USEFUL") }) { Text("Useful") }; TextButton({ viewModel.feedback("INCORRECT") }) { Text("Incorrect") }; TextButton({ viewModel.feedback("HIDE_SIMILAR", true) }) { Text("Hide similar") } } }
    }
}

@Composable private fun Section(title: String, body: String, color: Color = Color.White) = Surface(color = color, shape = MaterialTheme.shapes.large) { Column(Modifier.fillMaxWidth().padding(16.dp)) { Text(title, fontWeight = FontWeight.Bold); Spacer(Modifier.height(6.dp)); Text(body, color = if (color == Color.White) AntColors.Muted else AntColors.Ink, lineHeight = 22.sp) } }
