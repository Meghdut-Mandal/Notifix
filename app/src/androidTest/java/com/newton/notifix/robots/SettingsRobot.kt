package com.newton.notifix.robots

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.newton.notifix.presentation.common.TestTags
import com.newton.notifix.ui.theme.MyApplicationTheme

class SettingsRobot(private val rule: ComposeContentTestRule) {
    fun launch(content: @Composable () -> Unit) {
        rule.setContent { MyApplicationTheme { content() } }
    }
    fun act(block: Act.() -> Unit) = Act(rule).apply(block)
    fun verify(block: Verify.() -> Unit) = Verify(rule).apply(block)

    class Act(private val rule: ComposeContentTestRule) {
        fun toggleFiltering() {
            rule.onNodeWithTag(TestTags.TAG_SETTINGS_FILTERING_SWITCH).performClick()
        }

        fun openCategories() {
            rule.onNodeWithTag(TestTags.TAG_SETTINGS_CATEGORIES_ITEM).performClick()
        }

        fun openBlockAction() {
            rule.onNodeWithTag(TestTags.TAG_SETTINGS_BLOCK_ACTION_ITEM).performClick()
        }

        fun toggleService() {
            rule.onNodeWithTag(TestTags.TAG_SETTINGS_SERVICE_SWITCH).performClick()
        }
    }

    class Verify(private val rule: ComposeContentTestRule) {
        fun filteringIsOn() {
            rule.onNodeWithTag(TestTags.TAG_SETTINGS_FILTERING_SWITCH).assertIsOn()
        }

        fun filteringIsOff() {
            rule.onNodeWithTag(TestTags.TAG_SETTINGS_FILTERING_SWITCH).assertIsOff()
        }

        fun filteringIsDisabled() {
            rule.onNodeWithTag(TestTags.TAG_SETTINGS_FILTERING_SWITCH).assertIsNotEnabled()
        }

        fun categoriesDialogVisible() {
            rule.onNodeWithText("Select Categories", useUnmergedTree = true).assertIsDisplayed()
        }

        fun blockActionDialogVisible() {
            rule.onNodeWithText("Choose Action", useUnmergedTree = true).assertIsDisplayed()
        }

        fun serviceIsOn() {
            rule.onNodeWithTag(TestTags.TAG_SETTINGS_SERVICE_SWITCH).assertIsOn()
        }

        fun serviceIsOff() {
            rule.onNodeWithTag(TestTags.TAG_SETTINGS_SERVICE_SWITCH).assertIsOff()
        }
    }
}

fun settingsRobot(rule: ComposeContentTestRule, block: SettingsRobot.() -> Unit) =
    SettingsRobot(rule).apply(block)
