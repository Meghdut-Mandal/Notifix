package com.newton.notifix.robots

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.newton.notifix.presentation.common.TestTags
import com.newton.notifix.ui.theme.MyApplicationTheme

class HomeRobot(private val rule: ComposeContentTestRule) {
    fun launch(content: @Composable () -> Unit) {
        rule.setContent { MyApplicationTheme { content() } }
    }
    
    fun act(block: Act.() -> Unit) = Act(rule).apply(block)
    fun verify(block: Verify.() -> Unit) = Verify(rule).apply(block)

    class Act(private val rule: ComposeContentTestRule) {
        fun toggleService() {
            rule.onNodeWithTag(TestTags.TAG_HOME_SERVICE_SWITCH).performClick()
        }

        fun clickAddFilter() {
            rule.onNodeWithTag(TestTags.TAG_HOME_ADD_FILTER_BUTTON).performClick()
        }

        fun clickViewBlocks() {
            rule.onNodeWithTag(TestTags.TAG_HOME_VIEW_BLOCKS_BUTTON).performClick()
        }
    }

    class Verify(private val rule: ComposeContentTestRule) {
        fun serviceIsOn() {
            rule.onNodeWithTag(TestTags.TAG_HOME_SERVICE_SWITCH).assertIsOn()
        }

        fun serviceIsOff() {
            rule.onNodeWithTag(TestTags.TAG_HOME_SERVICE_SWITCH).assertIsOff()
        }

        fun serviceStatusCardDisplayed() {
            rule.onNodeWithTag(TestTags.TAG_HOME_SERVICE_SWITCH).assertIsDisplayed()
        }

        fun statsCardsDisplayed() {
            rule.onNodeWithText("Total Blocked", substring = true).assertIsDisplayed()
        }

        fun quickActionsDisplayed() {
            rule.onNodeWithTag(TestTags.TAG_HOME_ADD_FILTER_BUTTON).assertIsDisplayed()
            rule.onNodeWithTag(TestTags.TAG_HOME_VIEW_BLOCKS_BUTTON).assertIsDisplayed()
        }

        fun emptyStateDisplayed() {
            rule.onNodeWithText("No notifications", substring = true, useUnmergedTree = true).assertIsDisplayed()
        }

        fun weeklyTrendDisplayed() {
            rule.onNodeWithText("Weekly Trend", substring = true).assertIsDisplayed()
        }

        fun topBlockedAppsDisplayed() {
            rule.onNodeWithText("Top Blocked Apps", substring = true).assertIsDisplayed()
        }

        fun recentActivityDisplayed() {
            rule.onNodeWithText("Recent Activity", substring = true).assertIsDisplayed()
        }
    }
}

fun homeRobot(rule: ComposeContentTestRule, block: HomeRobot.() -> Unit) =
    HomeRobot(rule).apply(block)

