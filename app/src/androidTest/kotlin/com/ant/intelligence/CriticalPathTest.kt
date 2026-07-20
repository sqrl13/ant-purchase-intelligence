package com.ant.intelligence

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test

class CriticalPathTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test fun onboarding_to_saved_receipt_evidence_and_shopping_list() {
        compose.waitUntil(10_000) { compose.onAllNodesWithText("Skip").fetchSemanticsNodes().isNotEmpty() || compose.onAllNodesWithText("Alex").fetchSemanticsNodes().isNotEmpty() }
        if (compose.onAllNodesWithText("Skip").fetchSemanticsNodes().isNotEmpty()) compose.onNodeWithText("Skip").performClick()
        compose.onNodeWithContentDescription("Scan receipt", useUnmergedTree = true).performClick()
        compose.onNodeWithText("Use prepared demo receipt").performScrollTo().performClick()
        compose.waitUntil(10_000) { compose.onAllNodesWithText("Preview receipt").fetchSemanticsNodes().isNotEmpty() }
        compose.onNode(hasScrollAction()).performScrollToNode(hasText("Process receipt"))
        compose.onNodeWithText("Process receipt").performClick()
        compose.waitUntil(10_000) {
            compose.onAllNodesWithText("Review receipt").fetchSemanticsNodes().isNotEmpty() ||
                compose.onAllNodesWithText("Receipt needs attention").fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Receipt needs attention").assertDoesNotExist()
        compose.onNode(hasScrollAction()).performScrollToNode(hasText("Sparkling cola 2 L"))
        compose.onNodeWithText("Sparkling cola 2 L").performTextReplacement("Sparkling cola 2L")
        repeat(6) { compose.onNode(hasScrollAction()).performTouchInput { swipeUp() } }
        if (compose.onAllNodesWithText("Totals differ", substring = true).fetchSemanticsNodes().isNotEmpty()) {
            compose.onNodeWithText("Totals differ", substring = true).performClick()
        }
        compose.onNodeWithText("Confirm receipt").performClick()
        compose.waitUntil(10_000) { compose.onAllNodesWithText("A pattern in your purchases").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText("See evidence").performClick()
        compose.onNodeWithText("Why ANT noticed this").assertIsDisplayed()
        compose.onNodeWithContentDescription("Back").performClick()
        compose.onNodeWithText("Likely", substring = true).performScrollTo().performClick()
        compose.onNodeWithText("Add to shopping list").performClick()
        compose.onNodeWithText("Added to list").assertIsDisplayed()
    }
}
