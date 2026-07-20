package com.ant.intelligence

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test
import androidx.test.platform.app.InstrumentationRegistry

class AccessibilityContractTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()
    @Test fun essentialIconActionsExposeTalkBackLabels() {
        compose.waitUntil(10_000) { compose.onAllNodesWithText("Skip").fetchSemanticsNodes().isNotEmpty() || compose.onAllNodesWithText("Alex").fetchSemanticsNodes().isNotEmpty() }
        if (compose.onAllNodesWithText("Skip").fetchSemanticsNodes().isNotEmpty()) compose.onNodeWithText("Skip").performClick()
        compose.onNodeWithContentDescription("Scan receipt", useUnmergedTree = true).assertIsDisplayed()
        listOf("Home", "Insights", "Goals", "Profile").forEach { label ->
            check(compose.onAllNodesWithContentDescription(label, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()) { "$label must be exposed to accessibility services" }
        }
        compose.onNodeWithContentDescription("Scan receipt", useUnmergedTree = true).performClick()
        compose.onNodeWithText("Smart document scan").assertIsDisplayed()
    }

    @Test fun coreNavigationRemainsReachableAtTwoHundredPercentFontScale() {
        val automation = InstrumentationRegistry.getInstrumentation().uiAutomation
        try {
            automation.executeShellCommand("settings put system font_scale 2.0").close()
            compose.waitForIdle()
            if (compose.onAllNodesWithText("Skip").fetchSemanticsNodes().isNotEmpty()) compose.onNodeWithText("Skip").performClick()
            compose.waitUntil(10_000) { compose.onAllNodesWithContentDescription("Scan receipt", useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }
            compose.onNodeWithContentDescription("Scan receipt", useUnmergedTree = true).assertIsDisplayed()
        } finally {
            automation.executeShellCommand("settings put system font_scale 1.0").close()
        }
    }
}
