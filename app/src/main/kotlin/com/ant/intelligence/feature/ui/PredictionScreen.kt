package com.ant.intelligence.feature.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ant.intelligence.core.designsystem.AntColors
import com.ant.intelligence.feature.PredictionViewModel

@Composable
fun PredictionsScreen(padding: PaddingValues, onBack: () -> Unit, viewModel: PredictionViewModel = hiltViewModel()) {
    val predictions = viewModel.predictions.collectAsStateWithLifecycle().value
    val shopping = viewModel.shopping.collectAsStateWithLifecycle().value
    LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { Row(verticalAlignment = Alignment.CenterVertically) { IconButton(onBack) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Back") }; PageTitle("Predicted needs", "Ranges calculated from confirmed purchase intervals") } }
        item { Text("Soon", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) }
        if (predictions.isEmpty()) item { AntCard { Text("No active predictions", fontWeight = FontWeight.Bold); Text("ANT requires at least three intervals for a recurring product.", color = AntColors.Muted) } }
        items(predictions, key = { it.id }) { prediction ->
            val added = shopping.any { it.sourcePredictionId == prediction.id }
            AntCard {
                Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Outlined.LocalDrink, null, tint = AntColors.Green); Spacer(Modifier.width(10.dp)); Text(prediction.productName, Modifier.weight(1f), fontWeight = FontWeight.Bold); ConfidenceBadge(prediction.confidence) }
                Text("Usually repurchased every ${prediction.typicalIntervalDays} days.")
                Text("Likely needed: ${prediction.predictedStart} – ${prediction.predictedEnd}", fontWeight = FontWeight.Bold)
                Text(prediction.inputSummary, color = AntColors.Muted)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { Button({ viewModel.add(prediction) }, enabled = !added) { Icon(if (added) Icons.Outlined.Check else Icons.Outlined.AddShoppingCart, null); Spacer(Modifier.width(6.dp)); Text(if (added) "Added to list" else "Add to shopping list") }; TextButton({ viewModel.dismiss(prediction.id) }) { Text("Dismiss") } }
            }
        }
        item { Text("Shopping list", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) }
        if (shopping.isEmpty()) item { Text("Products accepted from predictions appear here.", color = AntColors.Muted) }
        items(shopping, key = { it.id }) { item -> AntCard { Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Outlined.Checklist, null, tint = AntColors.Green); Spacer(Modifier.width(10.dp)); Text(item.name, fontWeight = FontWeight.Bold) } } }
    }
}
