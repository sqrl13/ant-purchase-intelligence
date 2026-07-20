package com.ant.intelligence.feature.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ant.intelligence.core.designsystem.AntColors
import com.ant.intelligence.feature.HomeViewModel

@Composable
fun WeeklyReportScreen(padding: PaddingValues, onBack: () -> Unit, onPredictions: () -> Unit, viewModel: HomeViewModel = hiltViewModel()) {
    val state = viewModel.state.collectAsStateWithLifecycle().value
    LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { Row(verticalAlignment = Alignment.CenterVertically) { IconButton(onBack) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Back") }; PageTitle("Weekly report", "A concise summary from available receipts") } }
        item { Surface(color = AntColors.GreenLight, shape = MaterialTheme.shapes.extraLarge) { Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { Icon(Icons.Outlined.AutoAwesome, null, tint = AntColors.Green); Text("What ANT learned", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold); Text(state.insights.firstOrNull()?.title ?: "ANT needs more receipt history.") } } }
        item { AntCard { Text("Receipts processed", fontWeight = FontWeight.Bold); Text("${state.receipts.size} confirmed receipts are available for analysis.") } }
        item { AntCard { Text("Recorded purchases", fontWeight = FontWeight.Bold); Text(euro(state.recordedCents)); Text("Totals reflect uploaded receipts only.", color = AntColors.Muted) } }
        item { AntCard { Text("Purchase nutrition", fontWeight = FontWeight.Bold); Text(state.insights.firstOrNull { it.type == "nutrition_frequency" }?.title ?: "Not enough recent evidence."); Text("ANT analyzes purchases, not consumption.", color = AntColors.Muted) } }
        item { AntCard(onClick = onPredictions) { Text("Upcoming needs", fontWeight = FontWeight.Bold); Text(state.predictions.firstOrNull()?.let { "${it.productName}: ${it.predictedStart} – ${it.predictedEnd}" } ?: "No active predictions.") } }
        item { AntCard { Text("One action for next week", fontWeight = FontWeight.Bold); Text("Upload each receipt you want included, then try one small change connected to your active goals.") } }
    }
}
