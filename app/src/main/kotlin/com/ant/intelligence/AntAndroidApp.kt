package com.ant.intelligence

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.ant.intelligence.core.designsystem.AntColors
import com.ant.intelligence.core.designsystem.AntTheme
import com.ant.intelligence.feature.*
import com.ant.intelligence.feature.ui.*

private object Routes {
    const val Onboarding = "onboarding"
    const val Home = "home"
    const val Scan = "scan"
    const val Review = "review"
    const val Receipts = "receipts"
    const val Insights = "insights"
    const val Evidence = "evidence/{id}"
    const val Predictions = "predictions"
    const val Goals = "goals"
    const val Profile = "profile"
    const val Report = "report"
    const val Account = "account"
    const val Privacy = "privacy"
    fun evidence(id: String) = "evidence/$id"
}

private data class BottomDestination(val route: String, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

@Composable
fun AntAndroidApp() = AntTheme {
    val startup: StartupViewModel = hiltViewModel()
    val startupState by startup.state.collectAsStateWithLifecycle()
    if (startupState.loading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return@AntTheme
    }
    startupState.error?.let { problem ->
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(problem) }
        return@AntTheme
    }

    val navController = rememberNavController()
    val journey: ReceiptJourneyViewModel = hiltViewModel()
    val bottom = remember {
        listOf(
            BottomDestination(Routes.Home, "Home", Icons.Outlined.Home),
            BottomDestination(Routes.Insights, "Insights", Icons.Outlined.Insights),
            BottomDestination(Routes.Scan, "Scan", Icons.Outlined.PhotoCamera),
            BottomDestination(Routes.Goals, "Goals", Icons.Outlined.Flag),
            BottomDestination(Routes.Profile, "Profile", Icons.Outlined.Person),
        )
    }
    val currentEntry by navController.currentBackStackEntryFlow.collectAsStateWithLifecycle(initialValue = null)
    val currentRoute = currentEntry?.destination?.route

    Scaffold(
        containerColor = AntColors.Cream,
        bottomBar = {
            if (bottom.any { it.route == currentRoute }) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    bottom.forEach { destination ->
                        val selected = currentEntry?.destination?.hierarchy?.any { it.route == destination.route } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navController.navigate(destination.route) { popUpTo(Routes.Home) { saveState = true }; launchSingleTop = true; restoreState = true } },
                            icon = {
                                if (destination.route == Routes.Scan) FloatingActionButton(onClick = { navController.navigate(Routes.Scan) }, containerColor = AntColors.Ink, contentColor = androidx.compose.ui.graphics.Color.White) { Icon(destination.icon, "Scan receipt") }
                                else Icon(destination.icon, destination.label)
                            },
                            label = { Text(destination.label) },
                        )
                    }
                }
            }
        },
    ) { padding ->
        NavHost(navController, startDestination = if (startupState.onboardingComplete) Routes.Home else Routes.Onboarding, modifier = Modifier.fillMaxSize()) {
            composable(Routes.Onboarding) { OnboardingScreen(onDone = { startup.completeOnboarding(); navController.navigate(Routes.Home) { popUpTo(Routes.Onboarding) { inclusive = true } } }) }
            composable(Routes.Home) { HomeScreen(padding, onScan = { journey.retake(); navController.navigate(Routes.Scan) }, onReceipts = { navController.navigate(Routes.Receipts) }, onInsights = { navController.navigate(Routes.Insights) }, onEvidence = { navController.navigate(Routes.evidence(it)) }, onPredictions = { navController.navigate(Routes.Predictions) }, onGoals = { navController.navigate(Routes.Goals) }, onReport = { navController.navigate(Routes.Report) }) }
            composable(Routes.Scan) { ScanScreen(padding, journey, onReview = { navController.navigate(Routes.Review) }) }
            composable(Routes.Review) { ReviewReceiptScreen(padding, journey, onBack = { navController.popBackStack() }, onSaved = { navController.navigate(Routes.Home) { popUpTo(Routes.Scan) { inclusive = true } } }) }
            composable(Routes.Receipts) { ReceiptHistoryScreen(padding, onBack = { navController.popBackStack() }) }
            composable(Routes.Insights) { InsightsScreen(padding, onEvidence = { navController.navigate(Routes.evidence(it)) }, onPredictions = { navController.navigate(Routes.Predictions) }) }
            composable(Routes.Evidence) { EvidenceScreen(padding, onBack = { navController.popBackStack() }, onCreateGoal = { navController.navigate(Routes.Goals) }) }
            composable(Routes.Predictions) { PredictionsScreen(padding, onBack = { navController.popBackStack() }) }
            composable(Routes.Goals) { GoalsScreen(padding) }
            composable(Routes.Profile) { ProfileScreen(padding, onReceipts = { navController.navigate(Routes.Receipts) }, onAccount = { navController.navigate(Routes.Account) }, onPrivacy = { navController.navigate(Routes.Privacy) }) }
            composable(Routes.Report) { WeeklyReportScreen(padding, onBack = { navController.popBackStack() }, onPredictions = { navController.navigate(Routes.Predictions) }) }
            composable(Routes.Account) { AccountScreen(padding, onBack = { navController.popBackStack() }) }
            composable(Routes.Privacy) { PrivacyScreen(padding, onBack = { navController.popBackStack() }) }
        }
    }
}
