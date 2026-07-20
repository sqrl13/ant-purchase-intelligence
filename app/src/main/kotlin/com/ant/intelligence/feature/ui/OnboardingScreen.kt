package com.ant.intelligence.feature.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ant.intelligence.R
import com.ant.intelligence.core.designsystem.AntColors

@Composable
fun OnboardingScreen(onDone: () -> Unit) {
    var page by rememberSaveable { mutableIntStateOf(0) }
    val content = listOf(
        "You do not have to remember every little thing." to "A coffee between meetings. A Friday snack. One more thing in the basket. ANT helps you notice the purchases a busy week makes easy to forget - without judgement.",
        "When the pattern is clear, the choice is yours." to "You may spot small purchases that add up, or see that the food you hoped to buy more often barely appears in your receipts. ANT shows you the record; you decide what it means.",
        "Your next choice starts with a clearer picture." to "You can see the evidence behind every insight and the range behind every prediction. ANT helps you reflect; it never tells you who to be.",
    )
    Column(Modifier.fillMaxSize().background(AntColors.Cream).padding(24.dp), verticalArrangement = Arrangement.SpaceBetween) {
        TextButton(onClick = onDone, modifier = Modifier.align(Alignment.End)) { Text("Skip") }
        Box(Modifier.fillMaxWidth().height(300.dp).clip(RoundedCornerShape(32.dp)).background(if (page == 1) AntColors.GreenLight else AntColors.OrangeLight), contentAlignment = Alignment.Center) {
            if (page == 0) Image(painterResource(R.drawable.ant_logo), "ANT. Your receipts tell a story.", Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
            else Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Icon(if (page == 1) Icons.Outlined.AutoGraph else Icons.Outlined.Inventory2, null, Modifier.size(88.dp), tint = if (page == 1) AntColors.Green else AntColors.Orange)
                if (page == 1) {
                    ExamplePill("Friday snack purchases", "+42%")
                    ExamplePill("Coffee expenses", "€67/month")
                    ExamplePill("Small purchases", "12 items")
                } else {
                    ExamplePill("Milk running low", "Soon")
                    ExamplePill("Coffee almost finished", "In 4 days")
                    ExamplePill("Next grocery trip", "In 6 days")
                }
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(content[page].first, fontSize = 30.sp, lineHeight = 36.sp, fontWeight = FontWeight.Bold)
            Text(content[page].second, color = AntColors.Muted, fontSize = 17.sp, lineHeight = 25.sp)
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) { repeat(3) { Box(Modifier.size(if (it == page) 28.dp else 10.dp, 10.dp).clip(CircleShape).background(if (it == page) AntColors.Green else AntColors.Border)) } }
            PrimaryButton(if (page == 2) "Get started" else "Next") { if (page < 2) page++ else onDone() }
        }
    }
}

@Composable private fun ExamplePill(label: String, value: String) = Surface(shape = RoundedCornerShape(14.dp), color = Color.White) { Row(Modifier.width(240.dp).padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) { Text(label, fontWeight = FontWeight.SemiBold); Text(value, color = AntColors.Green, fontWeight = FontWeight.Bold) } }
