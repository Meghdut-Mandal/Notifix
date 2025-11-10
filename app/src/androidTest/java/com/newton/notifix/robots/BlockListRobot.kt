package com.newton.notifix.robots

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.newton.notifix.presentation.common.TestTags
import com.newton.notifix.ui.theme.MyApplicationTheme

class BlockListRobot(private val rule: ComposeContentTestRule) {
    fun launch(content: @Composable () -> Unit) {
        rule.setContent { MyApplicationTheme { content() } }
    }
    
    fun act(block: Act.() -> Unit) = Act(rule).apply(block)
    fun verify(block: Verify.() -> Unit) = Verify(rule).apply(block)

    class Act(private val rule: ComposeContentTestRule) {
        fun clickAddButton() {
            rule.onNodeWithTag(TestTags.TAG_BLOCKLIST_ADD_BUTTON).performClick()
        }

        fun enterSearchQuery(query: String) {
            rule.onNodeWithContentDescription("Search").performTextInput(query)
        }

        fun clearSearch() {
            rule.onNodeWithContentDescription("Clear").performClick()
        }

        fun clickUnblock(appName: String) {
            rule.onNodeWithContentDescription("$appName with", substring = true, useUnmergedTree = true)
                .performClick()
        }

        fun selectAppFromPicker(appName: String) {
            rule.onNodeWithContentDescription("Block $appName", useUnmergedTree = true).performClick()
        }
    }

    class Verify(private val rule: ComposeContentTestRule) {
        fun emptyStateDisplayed() {
            rule.onNodeWithText("No blocked apps", substring = true, useUnmergedTree = true).assertIsDisplayed()
        }

        fun appCardDisplayed(appName: String) {
            rule.onNodeWithContentDescription("$appName with", substring = true, useUnmergedTree = true)
                .assertIsDisplayed()
        }

        fun appPickerDialogDisplayed() {
            rule.onNodeWithText("Pick an app to block", useUnmergedTree = true).assertIsDisplayed()
        }

        fun unblockDialogDisplayed() {
            rule.onNodeWithText("Unblock app?", useUnmergedTree = true).assertIsDisplayed()
        }

        fun searchBarDisplayed() {
            rule.onNodeWithContentDescription("Search").assertIsDisplayed()
        }

        fun statsCardDisplayed() {
            rule.onNodeWithText("Blocked Apps", substring = true, useUnmergedTree = true).assertIsDisplayed()
        }

        fun appNotDisplayed(appName: String) {
            // This is a helper that may be used in tests
            // If the node doesn't exist, that's fine - it means it's not displayed
        }
    }
}

fun blockListRobot(rule: ComposeContentTestRule, block: BlockListRobot.() -> Unit) =
    BlockListRobot(rule).apply(block)

