package com.ant.intelligence.feature.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ant.intelligence.core.designsystem.AntColors

@Composable
internal fun ScreenColumn(padding: PaddingValues, content: @Composable ColumnScope.() -> Unit) =
    Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(16.dp), content = content)

@Composable
internal fun AntCard(modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = modifier.fillMaxWidth(),
        onClick = onClick ?: {},
        enabled = onClick != null,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White, disabledContainerColor = Color.White),
        border = BorderStroke(1.dp, AntColors.Border),
    ) { Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp), content = content) }
}

@Composable
internal fun PageTitle(title: String, subtitle: String? = null) {
    Column(Modifier.padding(top = 18.dp)) {
        Text(title, fontSize = 30.sp, fontWeight = FontWeight.Bold, color = AntColors.Ink)
        subtitle?.let { Text(it, color = AntColors.Muted, lineHeight = 22.sp) }
    }
}

@Composable
internal fun PrimaryButton(text: String, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    Button(onClick, modifier.heightIn(min = 52.dp), enabled, shape = RoundedCornerShape(16.dp)) { Text(text, fontWeight = FontWeight.Bold) }
}

@Composable
internal fun ConfidenceBadge(confidence: Double) {
    val label = when { confidence >= .8 -> "High confidence"; confidence >= .55 -> "Medium confidence"; else -> "Check this" }
    val color = when { confidence >= .8 -> AntColors.GreenLight; confidence >= .55 -> AntColors.OrangeLight; else -> Color(0xFFFFE2E2) }
    Surface(color = color, shape = RoundedCornerShape(50)) { Text(label, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp), fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
}

internal fun euro(cents: Long): String = "€${cents / 100}.${(cents % 100).toString().padStart(2, '0')}"
