package com.ant.intelligence

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ant.intelligence.resources.Res
import com.ant.intelligence.resources.ant_logo
import com.ant.intelligence.data.DemoRepository
import com.ant.intelligence.domain.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.round

private object AntColors {
    val Ink = Color(0xFF171816)
    val Green = Color(0xFF2F7D57)
    val GreenLight = Color(0xFFE5F5EC)
    val Cream = Color(0xFFFAFBF8)
    val White = Color.White
    val Muted = Color(0xFF656960)
    val Line = Color(0xFFE4E7E0)
    val Amber = Color(0xFFD8862E)
    val AmberLight = Color(0xFFFCEBD5)
    val BlueLight = Color(0xFFE6F1FA)
    val Red = Color(0xFFB44747)
}

private enum class Screen { ONBOARDING, HOME, SCAN, REVIEW, INSIGHTS, DISCOVERIES, EVIDENCE, NUTRITION, GOALS, PROFILE }
private data class NavItem(val symbol: String, val label: String, val screen: Screen)

@Composable
fun AntApp(onSuccessHaptic: () -> Unit = {}) {
    var screen by remember { mutableStateOf(Screen.ONBOARDING) }
    var confirmedReceipt by remember { mutableStateOf<ReceiptDraft?>(null) }
    val navigate: (Screen) -> Unit = { screen = it }
    val navItems = remember { listOf(NavItem("⌂", "Home", Screen.HOME), NavItem("▣", "Scan", Screen.SCAN), NavItem("▥", "Insights", Screen.INSIGHTS), NavItem("◎", "Goals", Screen.GOALS), NavItem("♙", "Profile", Screen.PROFILE)) }

    MaterialTheme(colorScheme = lightColorScheme(primary = AntColors.Green, background = AntColors.Cream, surface = AntColors.White, onSurface = AntColors.Ink)) {
        Scaffold(
            containerColor = AntColors.Cream,
            bottomBar = {
                if (screen in navItems.map { it.screen }) AntBottomBar(screen, navItems, navigate)
            },
        ) { padding ->
            AnimatedContent(targetState = screen, transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) }, label = "screen") { current ->
                Box(Modifier.fillMaxSize().padding(padding)) {
                    when (current) {
                        Screen.ONBOARDING -> OnboardingScreen { screen = Screen.HOME }
                        Screen.HOME -> HomeScreen(navigate, confirmedReceipt != null)
                        Screen.SCAN -> ScanScreen { screen = Screen.REVIEW }
                        Screen.REVIEW -> ReviewScreen(
                            onBack = { screen = Screen.SCAN },
                            onConfirm = { receipt -> confirmedReceipt = receipt; onSuccessHaptic(); screen = Screen.HOME },
                        )
                        Screen.INSIGHTS -> InsightsScreen(navigate)
                        Screen.DISCOVERIES -> DiscoveriesScreen(navigate)
                        Screen.EVIDENCE -> EvidenceScreen(navigate)
                        Screen.NUTRITION -> PurchaseNutritionScreen { screen = Screen.INSIGHTS }
                        Screen.GOALS -> GoalsScreen()
                        Screen.PROFILE -> ProfileScreen()
                    }
                }
            }
        }
    }
}

@Composable
private fun OnboardingScreen(onFinished: () -> Unit) {
    var page by remember { mutableIntStateOf(0) }
    val slides = listOf(
        Triple("🧾  ✦  🧾", "Upload receipts.\nDiscover yourself.", "Photograph a receipt and let ANT turn purchase history into useful, reviewable insights."),
        Triple("🍔   ☕   🛍", "Find hidden purchase patterns.", "ANT spots repeated Friday snacks, coffee rituals and small purchases that add up."),
        Triple("🥛   🛒   💊", "Predict what you may need next.", "Predictions use purchase intervals and always show a date range and confidence."),
    )
    val slide = slides[page]
    Column(Modifier.fillMaxSize().padding(28.dp), verticalArrangement = Arrangement.SpaceBetween) {
        TextButton(onClick = onFinished, modifier = Modifier.align(Alignment.End)) { Text("Skip", color = AntColors.Muted) }
        Box(Modifier.fillMaxWidth().height(280.dp).clip(RoundedCornerShape(40.dp)).background(if (page == 1) AntColors.GreenLight else AntColors.AmberLight), contentAlignment = Alignment.Center) {
            if (page == 0) {
                Image(
                    painter = org.jetbrains.compose.resources.painterResource(Res.drawable.ant_logo),
                    contentDescription = "ANT. Your receipts tell a story.",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit,
                )
            } else {
                Text(slide.first, fontSize = 44.sp)
            }
        }
        Column {
            Text(slide.second, fontSize = 30.sp, lineHeight = 36.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(14.dp)); Text(slide.third, color = AntColors.Muted, lineHeight = 24.sp)
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) { repeat(3) { Dot(it == page) } }
            PrimaryButton(if (page == 2) "Get started →" else "Next →") { if (page < 2) page++ else onFinished() }
        }
    }
}

@Composable private fun Dot(active: Boolean) { Box(Modifier.width(if (active) 30.dp else 10.dp).height(10.dp).clip(CircleShape).background(if (active) AntColors.Green else AntColors.Line)) }

@Composable
private fun HomeScreen(go: (Screen) -> Unit, newReceipt: Boolean) {
    LazyColumn(contentPadding = PaddingValues(22.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Column { Text("Good morning,", color = AntColors.Muted); Text("Nahikari 👋", fontSize = 29.sp, fontWeight = FontWeight.Bold) }
                CircleBadge("N") { go(Screen.PROFILE) }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                MetricCard("€445", "Recorded this month", Modifier.weight(1f), AntColors.Green)
                MetricCard("24", "Confirmed receipts", Modifier.weight(1f))
                MetricCard("3", "Active goals", Modifier.weight(1f), AntColors.Amber)
            }
        }
        item { SectionHeader("✦  ANT discoveries", "See all →") { go(Screen.DISCOVERIES) } }
        item {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp)).background(AntColors.Ink).clickable { go(Screen.EVIDENCE) }.padding(24.dp)) {
                Text(if (newReceipt) "NEW RECORDED PATTERN" else "RECORDED PURCHASE PATTERN", color = AntColors.Amber, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(20.dp)); Text("Friday snack purchases were 42% higher.", color = Color.White, fontSize = 23.sp, lineHeight = 29.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(9.dp)); Text("8 confirmed receipts · Tap to see the evidence", color = Color(0xFFB9BDB8), fontSize = 12.sp)
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                QuickAction("▣", "Scan", AntColors.GreenLight) { go(Screen.SCAN) }
                QuickAction("▥", "Insights", AntColors.BlueLight) { go(Screen.INSIGHTS) }
                QuickAction("◎", "Goals", AntColors.AmberLight) { go(Screen.GOALS) }
                QuickAction("▤", "Report", AntColors.Line) {}
            }
        }
        item { SectionHeader("ANT predicts", "View future →") { go(Screen.INSIGHTS) } }
        item { AntCard { Row(verticalAlignment = Alignment.CenterVertically) { Text("🥛", fontSize = 28.sp); Spacer(Modifier.width(14.dp)); Column(Modifier.weight(1f)) { Text("Milk may be needed soon", fontWeight = FontWeight.Bold); Text("Likely 16–18 July · Medium confidence", color = AntColors.Muted, fontSize = 11.sp) }; Text("Add +", color = AntColors.Green, fontWeight = FontWeight.Bold) } } }
        item { SectionHeader("Progress") }
        item { AntCard { Text("7 days without a recorded impulse purchase", fontSize = 19.sp, fontWeight = FontWeight.Bold); Spacer(Modifier.height(12.dp)); LinearProgressIndicator(progress = { .7f }, modifier = Modifier.fillMaxWidth(), color = AntColors.Green); Text("Receipt coverage is estimated at 76%.", color = AntColors.Muted, fontSize = 10.sp, modifier = Modifier.padding(top = 8.dp)) } }
    }
}

@Composable
private fun ScanScreen(onProcessed: () -> Unit) {
    var stage by remember { mutableStateOf<String?>(null) }
    val stages = listOf("Reading receipt", "Finding products", "Checking totals", "Organizing categories", "Looking for patterns")
    val scope = rememberCoroutineScope()
    fun process() { if (stage != null) return; scope.launch { stages.forEach { stage = it; delay(520) }; stage = null; onProcessed() } }
    ScreenColumn {
        ScreenTitle("Scan receipt", "Place the full receipt inside the frame")
        Box(Modifier.fillMaxWidth().height(380.dp).clip(RoundedCornerShape(26.dp)).background(Color(0xFF121522)).border(2.dp, AntColors.Green, RoundedCornerShape(26.dp)), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) { Text("▤", color = Color(0xFF777A88), fontSize = 50.sp); Text(stage ?: "Position receipt here", color = Color(0xFF9CA3B5)) }
            Surface(color = Color(0xFF292D3B), shape = CircleShape, modifier = Modifier.align(Alignment.BottomStart).padding(18.dp)) { Text("●  ANT AI active", color = Color.White, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp)) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) { PrimaryButton(if (stage == null) "▣  Scan now" else "Reading…", Modifier.weight(1f), onClick = ::process); SecondaryButton("Upload", onClick = ::process) }
        Surface(color = AntColors.GreenLight, shape = RoundedCornerShape(18.dp)) { Text("🐜  ANT tip: avoid shadows and make sure prices are readable.", modifier = Modifier.padding(16.dp), fontSize = 12.sp) }
        SectionHeader("Recent scans")
        listOf("Willow Market" to "€34.50", "Corner Coffee" to "€6.80", "Garden Table" to "€18.90").forEach { (name, total) -> AntCard { Row { Text("🧾", fontSize = 24.sp); Spacer(Modifier.width(13.dp)); Text(name, Modifier.weight(1f), fontWeight = FontWeight.Bold); Text(total, fontWeight = FontWeight.Bold) } } }
    }
}

@Composable
private fun ReviewScreen(onBack: () -> Unit, onConfirm: (ReceiptDraft) -> Unit) {
    val original = DemoRepository.receiptDraft
    var merchant by remember { mutableStateOf(original.merchant) }
    var totalText by remember { mutableStateOf(money(original.total)) }
    var items by remember { mutableStateOf(original.items) }
    var acknowledged by remember { mutableStateOf(false) }
    val total = totalText.toDoubleOrNull() ?: 0.0
    val validation = InsightEngine.validateTotals(total, items)
    ScreenColumn {
        Row(verticalAlignment = Alignment.CenterVertically) { Text("‹", fontSize = 42.sp, modifier = Modifier.clickable(onClick = onBack)); Column { ScreenTitle("Review receipt", "Check highlighted fields before saving") } }
        Surface(color = AntColors.AmberLight, shape = RoundedCornerShape(16.dp)) { Column(Modifier.padding(16.dp)) { Text("Medium confidence", color = Color(0xFF8A5016), fontWeight = FontWeight.Bold); Text("ANT found one field that needs your attention.", color = AntColors.Muted, fontSize = 11.sp) } }
        LabeledField("Merchant", merchant) { merchant = it }
        LabeledField("Receipt total", totalText) { totalText = it }
        SectionHeader("${items.size} extracted groups")
        items.forEach { item ->
            val needsCheck = item.confidence == Confidence.CHECK_THIS
            Surface(color = if (needsCheck) Color(0xFFFFFBF4) else Color.White, shape = RoundedCornerShape(18.dp), border = androidx.compose.foundation.BorderStroke(if (needsCheck) 2.dp else 1.dp, if (needsCheck) AntColors.Amber else AntColors.Line)) {
                Column(Modifier.padding(17.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(value = item.normalizedName, onValueChange = { value -> items = items.map { if (it.id == item.id) it.copy(normalizedName = value, userCorrected = true) else it } }, modifier = Modifier.weight(1f), singleLine = true)
                        Text("×", fontSize = 24.sp, modifier = Modifier.clickable { items = items.filterNot { it.id == item.id } }.padding(8.dp))
                    }
                    Text(item.rawName, color = AntColors.Muted, fontSize = 10.sp)
                    Row(Modifier.padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) { Badge(item.category, AntColors.GreenLight); Spacer(Modifier.width(7.dp)); Badge(if (needsCheck) "Check this" else "Verified", if (needsCheck) AntColors.AmberLight else AntColors.GreenLight); Spacer(Modifier.weight(1f)); Text("€${money(item.lineTotal)}", fontWeight = FontWeight.Bold) }
                }
            }
        }
        SecondaryButton("＋ Add missing item", Modifier.fillMaxWidth()) { items = items + ReceiptItem("manual-${items.size}", "MANUALLY ADDED", "New item", 0.0, "Other", Confidence.HIGH, true) }
        if (!validation.matches) Surface(color = Color(0xFFFAE7E7), shape = RoundedCornerShape(15.dp), modifier = Modifier.clickable { acknowledged = !acknowledged }) { Column(Modifier.padding(16.dp)) { Text("${if (acknowledged) "☑" else "☐"} Totals differ by €${money(abs(validation.difference))}", color = AntColors.Red, fontWeight = FontWeight.Bold); Text("Items €${money(validation.itemTotal)} · Receipt €${money(validation.receiptTotal)}", fontSize = 11.sp, color = AntColors.Muted) } }
        PrimaryButton("Confirm receipt", Modifier.fillMaxWidth()) { if (validation.matches || acknowledged) onConfirm(original.copy(merchant = merchant, total = total, items = items)) }
        Text("Only confirmed receipts contribute to insights. Edits never change the original image.", color = AntColors.Muted, textAlign = TextAlign.Center, fontSize = 10.sp)
    }
}

@Composable
private fun InsightsScreen(go: (Screen) -> Unit) {
    ScreenColumn {
        ScreenTitle("Insights", "Complete analyses from confirmed receipts")
        LinkCard("✦", "Discoveries", "Short, memorable findings") { go(Screen.DISCOVERIES) }
        LinkCard("◌", "Purchase nutrition", "Observations about products purchased") { go(Screen.NUTRITION) }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { listOf("Spending", "Patterns", "Prices", "Future").forEachIndexed { index, value -> Badge(value, if (index == 0) AntColors.Ink else AntColors.Line, if (index == 0) Color.White else AntColors.Muted) } }
        Surface(color = AntColors.Ink, shape = RoundedCornerShape(26.dp)) { Column(Modifier.fillMaxWidth().padding(24.dp)) { Text("RECORDED SPENDING · THIS WEEK", color = Color(0xFFAAAAB3), fontSize = 11.sp); Text("€401", color = Color.White, fontSize = 45.sp, fontWeight = FontWeight.Bold); Text("12% lower than last week", color = AntColors.GreenLight) } }
        AntCard { Text("Daily recorded spending", fontWeight = FontWeight.Bold); Spacer(Modifier.height(20.dp)); Row(Modifier.fillMaxWidth().height(120.dp), horizontalArrangement = Arrangement.SpaceAround, verticalAlignment = Alignment.Bottom) { listOf(25,40,29,56,96,82,61).forEachIndexed { index, height -> Column(horizontalAlignment = Alignment.CenterHorizontally) { Box(Modifier.width(26.dp).height(height.dp).clip(RoundedCornerShape(6.dp)).background(AntColors.Green)); Text(listOf("M","T","W","T","F","S","S")[index], color = AntColors.Muted, fontSize = 10.sp) } } }; Text("Friday was the highest recorded day in this period.", color = AntColors.Muted, fontSize = 10.sp) }
        AntCard { Text("By purchase category", fontWeight = FontWeight.Bold); CategoryBar("Groceries", "42%", "€187", .42f, AntColors.Green); CategoryBar("Takeaway", "23%", "€102", .23f, AntColors.Amber); CategoryBar("Coffee", "16%", "€71", .16f, Color(0xFF376C9A)) }
    }
}

@Composable
private fun DiscoveriesScreen(go: (Screen) -> Unit) {
    LazyColumn(contentPadding = PaddingValues(22.dp), verticalArrangement = Arrangement.spacedBy(17.dp)) {
        item { ScreenTitle("Discoveries", "Short findings from your purchase history") }
        items(DemoRepository.discoveries) { discovery ->
            val dark = discovery.kind == "frequency" || discovery.kind == "prediction"
            Column(Modifier.fillMaxWidth().height(390.dp).clip(RoundedCornerShape(30.dp)).background(if (dark) AntColors.Ink else when(discovery.kind){"weekday"->AntColors.AmberLight;"price"->AntColors.BlueLight;else->AntColors.GreenLight}).pointerInput(discovery) { detectTapGestures(onTap = { if (discovery.kind == "weekday") go(Screen.EVIDENCE) }, onLongPress = { }) }.padding(27.dp), verticalArrangement = Arrangement.Bottom) {
                Text(discovery.metric, color = if (dark) Color.White else AntColors.Ink, fontSize = 57.sp, fontWeight = FontWeight.Bold)
                Text(discovery.title, color = if (dark) Color.White else AntColors.Ink, fontSize = 25.sp, lineHeight = 31.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(14.dp)); Text(discovery.evidence, color = if (dark) Color(0xFFB9BDB8) else AntColors.Muted, fontSize = 12.sp)
                Text(if (discovery.kind == "weekday") "Tap to see evidence" else "Hold to report as incorrect", color = if (dark) Color.White else AntColors.Muted, fontSize = 10.sp, modifier = Modifier.padding(top = 24.dp))
            }
        }
    }
}

@Composable
private fun EvidenceScreen(go: (Screen) -> Unit) {
    val pattern = remember { InsightEngine.weekdayPattern(DemoRepository.fridayEvidence, "Friday")!! }
    ScreenColumn {
        Row(verticalAlignment = Alignment.CenterVertically) { Text("‹", fontSize = 42.sp, modifier = Modifier.clickable { go(Screen.DISCOVERIES) }); ScreenTitle("Why ANT noticed this", "Evidence and calculation") }
        Surface(color = AntColors.Ink, shape = RoundedCornerShape(26.dp)) { Column(Modifier.padding(24.dp)) { Text("RECORDED PURCHASE PATTERN", color = AntColors.Amber, fontWeight = FontWeight.Bold, fontSize = 11.sp); Text("Friday snack purchases were ${pattern.changePercent}% higher.", color = Color.White, fontSize = 27.sp, lineHeight = 34.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 14.dp)); Badge("Medium confidence · ${pattern.weekCount} weeks", AntColors.GreenLight) } }
        SectionHeader("Period analysed"); AntCard { Text("3 June – 24 July 2026", fontWeight = FontWeight.Bold); Text("Only confirmed receipts were included.", color = AntColors.Muted, fontSize = 10.sp) }
        SectionHeader("Purchases used")
        DemoRepository.fridayEvidence.filter { it.weekday == "Friday" }.take(3).forEach { event -> AntCard { Row { Column(Modifier.weight(1f)) { Text(event.date, fontWeight = FontWeight.Bold); Text(event.receiptLabel, color = AntColors.Muted, fontSize = 10.sp) }; Text("€${money(event.amount)}", fontWeight = FontWeight.Bold) } } }
        AntCard { Row { Column(Modifier.weight(1f)) { Text("Other weekdays", fontWeight = FontWeight.Bold); Text("12 comparable purchases", color = AntColors.Muted, fontSize = 10.sp) }; Text("€${money(pattern.comparisonAverage)} average", fontWeight = FontWeight.Bold) } }
        SectionHeader("Calculation"); AntCard { Text("Friday average €${pattern.targetAverage}\nOther-day average €${pattern.comparisonAverage}\nDifference ÷ other-day average × 100 = ${pattern.changePercent}%", lineHeight = 25.sp) }
        SectionHeader("Possible action"); AntCard { Text("Try one fewer purchase per month", fontWeight = FontWeight.Bold); Text("At the recent average, this could save approximately €120 per year. This is a projection, not guaranteed savings.", color = AntColors.Muted, lineHeight = 21.sp) }
        Surface(color = AntColors.BlueLight, shape = RoundedCornerShape(16.dp)) { Text("Limitation: ANT only sees uploaded receipts and cannot infer why a purchase happened or who consumed the products.", modifier = Modifier.padding(16.dp), color = Color(0xFF315A7C), fontSize = 11.sp) }
        PrimaryButton("Create goal", Modifier.fillMaxWidth()) { go(Screen.GOALS) }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) { TextButton(onClick = {}) { Text("Not correct", color = AntColors.Red) }; TextButton(onClick = {}) { Text("View receipts used") } }
    }
}

@Composable
private fun PurchaseNutritionScreen(onBack: () -> Unit) {
    ScreenColumn {
        Row(verticalAlignment = Alignment.CenterVertically) { Text("‹", fontSize = 42.sp, modifier = Modifier.clickable(onClick = onBack)); ScreenTitle("Purchase nutrition", "Purchase-based estimates from 24 confirmed receipts") }
        Surface(color = AntColors.Ink, shape = RoundedCornerShape(26.dp)) { Column(Modifier.padding(24.dp)) { Text("PURCHASE BALANCE OVERVIEW", color = Color(0xFFAAAAB3), fontSize = 11.sp); Text("24", color = Color.White, fontSize = 56.sp, fontWeight = FontWeight.Bold); Text("receipts analysed this month", color = Color(0xFFB9BDB8)); Spacer(Modifier.height(18.dp)); Text("Everyday choices 38%  ·  Occasional 29%\nHighly processed 21%  ·  Unclassified 12%", color = Color.White, lineHeight = 22.sp) } }
        Surface(color = AntColors.BlueLight, shape = RoundedCornerShape(16.dp)) { Text("ANT analyses products recorded in receipts. It cannot know who consumed them, how much was consumed, shared, stored, or wasted.", modifier = Modifier.padding(16.dp), color = Color(0xFF315A7C), fontSize = 11.sp) }
        SectionHeader("Patterns in recorded purchases")
        NutritionObservation("Estimated sugar purchased", "Frequent", .78f, AntColors.Amber, "Sugary products appeared in 6 of your last 8 supermarket receipts.")
        NutritionObservation("Highly processed products", "34%", .34f, AntColors.Amber, "Estimated share of classified food purchases.")
        NutritionObservation("Vegetables in purchases", "2 of 8", .28f, AntColors.Green, "Vegetables appeared in 2 of your last 8 receipts.")
        NutritionObservation("Protein-source variety", "6 types", .72f, Color(0xFF376C9A), "Six different protein sources appeared this week.")
    }
}

@Composable
private fun GoalsScreen() {
    var enabled by remember { mutableStateOf(listOf(true, true, false, true)) }
    val goals = listOf(Triple("⚖", "Support my weight goal", "Purchase-based suggestions only"), Triple("€", "Save money", "Estimated €38 toward this month"), Triple("◉", "Reduce impulse buying", "No recorded impulse buys for 7 days"), Triple("🥗", "Improve purchase nutrition", "Vegetables appeared more often"))
    ScreenColumn {
        ScreenTitle("Goals", "Small changes measured from confirmed receipts")
        Surface(color = AntColors.Ink, shape = RoundedCornerShape(26.dp)) { Column(Modifier.padding(24.dp)) { Text("THIS MONTH", color = Color(0xFFAAAAB3), fontSize = 11.sp); Text("Two goals are moving forward.", color = Color.White, fontSize = 24.sp, lineHeight = 31.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 12.dp)); Text("Receipt coverage is estimated at 76%, so progress may be incomplete.", color = Color(0xFFB9BDB8), fontSize = 11.sp) } }
        SectionHeader("My goals")
        goals.forEachIndexed { index, goal -> AntCard { Row(verticalAlignment = Alignment.CenterVertically) { Text(goal.first, fontSize = 23.sp); Spacer(Modifier.width(13.dp)); Column(Modifier.weight(1f)) { Text(goal.second, fontWeight = FontWeight.Bold); Text(goal.third, color = AntColors.Muted, fontSize = 10.sp) }; Switch(checked = enabled[index], onCheckedChange = { value -> enabled = enabled.mapIndexed { i, old -> if (i == index) value else old } }) } } }
        SecondaryButton("＋ Create a goal", Modifier.fillMaxWidth()) {}
    }
}

@Composable
private fun ProfileScreen() {
    ScreenColumn {
        ScreenTitle("Profile")
        Surface(color = AntColors.Ink, shape = RoundedCornerShape(26.dp)) { Row(Modifier.padding(24.dp), verticalAlignment = Alignment.CenterVertically) { CircleBadge("N") {}; Spacer(Modifier.width(16.dp)); Column(Modifier.weight(1f)) { Text("Nahikari López", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold); Text("Member since March 2025", color = Color(0xFFB9BDB8)); Text("★  255 points", color = AntColors.Amber, fontWeight = FontWeight.Bold) }; Text("⚙", color = Color.White) } }
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) { MetricCard("87", "Receipts", Modifier.weight(1f)); MetricCard("€234", "Estimated savings", Modifier.weight(1f), AntColors.Green); MetricCard("7d", "Streak", Modifier.weight(1f)) }
        SectionHeader("Preferences and data")
        listOf("◎  Notifications", "◉  Privacy & receipt data", "↥  Export my data", "?  About ANT").forEach { label -> AntCard { Text(label, fontWeight = FontWeight.Bold) } }
    }
}

@Composable private fun AntBottomBar(selected: Screen, items: List<NavItem>, go: (Screen) -> Unit) { NavigationBar(containerColor = Color.White) { items.forEach { item -> NavigationBarItem(selected = selected == item.screen, onClick = { go(item.screen) }, icon = { Text(item.symbol, fontSize = 21.sp) }, label = { Text(item.label, fontSize = 10.sp) }) } } }
@Composable private fun ScreenColumn(content: @Composable ColumnScope.() -> Unit) { Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(22.dp), verticalArrangement = Arrangement.spacedBy(13.dp), content = content) }
@Composable private fun ScreenTitle(title: String, subtitle: String? = null) { Column { Text(title, fontSize = 29.sp, fontWeight = FontWeight.Bold); subtitle?.let { Text(it, color = AntColors.Muted, fontSize = 14.sp) } } }
@Composable private fun AntCard(content: @Composable ColumnScope.() -> Unit) { Surface(color = Color.White, shape = RoundedCornerShape(18.dp), border = androidx.compose.foundation.BorderStroke(1.dp, AntColors.Line), shadowElevation = 1.dp) { Column(Modifier.fillMaxWidth().padding(18.dp), content = content) } }
@Composable private fun SectionHeader(title: String, action: String? = null, onAction: () -> Unit = {}) { Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) { Text(title, Modifier.weight(1f), fontSize = 16.sp, fontWeight = FontWeight.Bold); action?.let { Text(it, color = AntColors.Green, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable(onClick = onAction)) } } }
@Composable private fun MetricCard(value: String, label: String, modifier: Modifier, color: Color = AntColors.Ink) { Surface(modifier, color = Color.White, shape = RoundedCornerShape(18.dp), border = androidx.compose.foundation.BorderStroke(1.dp, AntColors.Line)) { Column(Modifier.padding(vertical = 18.dp, horizontal = 5.dp), horizontalAlignment = Alignment.CenterHorizontally) { Text(value, color = color, fontSize = 21.sp, fontWeight = FontWeight.Bold); Text(label, color = AntColors.Muted, fontSize = 9.sp, textAlign = TextAlign.Center) } } }
@Composable private fun QuickAction(symbol: String, label: String, color: Color, onClick: () -> Unit) { Column(Modifier.width(72.dp).clickable(onClick = onClick), horizontalAlignment = Alignment.CenterHorizontally) { Box(Modifier.size(62.dp).clip(RoundedCornerShape(18.dp)).background(color), contentAlignment = Alignment.Center) { Text(symbol, fontSize = 25.sp) }; Text(label, color = AntColors.Muted, fontSize = 10.sp, modifier = Modifier.padding(top = 7.dp)) } }
@Composable private fun CircleBadge(value: String, onClick: () -> Unit) { Box(Modifier.size(46.dp).clip(CircleShape).background(AntColors.Green).clickable(onClick = onClick), contentAlignment = Alignment.Center) { Text(value, color = Color.White, fontWeight = FontWeight.Bold) } }
@Composable private fun PrimaryButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) { Button(onClick = onClick, modifier = modifier.heightIn(min = 52.dp), shape = RoundedCornerShape(17.dp), colors = ButtonDefaults.buttonColors(containerColor = AntColors.Ink)) { Text(text, fontWeight = FontWeight.Bold) } }
@Composable private fun SecondaryButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) { OutlinedButton(onClick = onClick, modifier = modifier.heightIn(min = 52.dp), shape = RoundedCornerShape(17.dp)) { Text(text, fontWeight = FontWeight.Bold) } }
@Composable private fun Badge(text: String, background: Color, foreground: Color = AntColors.Ink) { Surface(color = background, shape = CircleShape) { Text(text, color = foreground, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) } }
@Composable private fun LabeledField(label: String, value: String, onChange: (String) -> Unit) { Column { Text(label, color = AntColors.Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold); OutlinedTextField(value = value, onValueChange = onChange, modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(13.dp)) } }
@Composable private fun LinkCard(icon: String, title: String, subtitle: String, onClick: () -> Unit) { Surface(Modifier.clickable(onClick = onClick), shape = RoundedCornerShape(18.dp), border = androidx.compose.foundation.BorderStroke(1.dp, AntColors.Line)) { Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) { Text(icon, color = AntColors.Green, fontSize = 23.sp); Spacer(Modifier.width(13.dp)); Column(Modifier.weight(1f)) { Text(title, fontWeight = FontWeight.Bold); Text(subtitle, color = AntColors.Muted, fontSize = 10.sp) }; Text("›") } } }
@Composable private fun CategoryBar(label: String, percent: String, amount: String, progress: Float, color: Color) { Column(Modifier.padding(top = 15.dp)) { Row { Text(label, Modifier.weight(1f)); Text(percent, color = AntColors.Muted); Spacer(Modifier.width(10.dp)); Text(amount, fontWeight = FontWeight.Bold) }; LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().padding(top = 7.dp), color = color, trackColor = AntColors.Line) } }
@Composable private fun NutritionObservation(title: String, metric: String, progress: Float, color: Color, detail: String) { AntCard { Row { Text(title, Modifier.weight(1f), fontWeight = FontWeight.Bold); Text(metric, color = color, fontWeight = FontWeight.Bold) }; LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp), color = color, trackColor = AntColors.Line); Text(detail, color = AntColors.Muted, fontSize = 10.sp) } }
private fun money(value: Double): String { val rounded = round(value * 100).toInt(); return "${rounded / 100}.${(rounded % 100).toString().padStart(2, '0')}" }
