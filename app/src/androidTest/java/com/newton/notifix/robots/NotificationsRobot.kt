package com.newton.notifix.robots

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import com.newton.notifix.ui.theme.MyApplicationTheme

class NotificationsRobot(private val rule: ComposeContentTestRule) {
    companion object {
        private val launchedRules = mutableSetOf<Int>()
    }

    fun launch(content: @Composable () -> Unit) {
        val id = System.identityHashCode(rule)
        if (launchedRules.add(id)) {
            rule.setContent { MyApplicationTheme { content() } }
        } // else: already launched in this test; rely on state updates
    }
    
    fun act(block: Act.() -> Unit) = Act(rule).apply(block)
    fun verify(block: Verify.() -> Unit) = Verify(rule).apply(block)

    class Act(private val rule: ComposeContentTestRule) {
        fun selectFilterAll() {
            rule.onNodeWithText("All").performClick()
        }

        fun selectFilterBlocked() {
            rule.onNodeWithText("Blocked").performClick()
        }

        fun selectFilterAllowed() {
            rule.onNodeWithText("Allowed").performClick()
        }

        fun clickNotification(index: Int = 0) {
            rule.onNodeWithContentDescription("Notification from", substring = true, useUnmergedTree = true)
                .performClick()
        }

        fun swipeNotificationLeft(index: Int = 0) {
            rule.onNodeWithContentDescription("Notification from", substring = true, useUnmergedTree = true)
                .performTouchInput { swipeLeft() }
        }

        fun swipeNotificationRight(index: Int = 0) {
            rule.onNodeWithContentDescription("Notification from", substring = true, useUnmergedTree = true)
                .performTouchInput { swipeRight() }
        }
    }

    class Verify(private val rule: ComposeContentTestRule) {
        fun filterAllSelected() {
            rule.onNodeWithText("All").assertIsSelected()
        }

        fun filterBlockedSelected() {
            rule.onNodeWithText("Blocked").assertIsSelected()
        }

        fun filterAllowedSelected() {
            rule.onNodeWithText("Allowed").assertIsSelected()
        }

        fun filterAllNotSelected() {
            rule.onNodeWithText("All").assertIsNotSelected()
        }

        fun emptyStateDisplayed() {
            rule.onNodeWithText("No notifications yet", substring = true, useUnmergedTree = true).assertIsDisplayed()
        }

        fun notificationListDisplayed() {
            rule.onNodeWithContentDescription("Notifications Screen", useUnmergedTree = true).assertIsDisplayed()
        }

        fun notificationCardDisplayed(appName: String) {
            rule.onNodeWithContentDescription("Notification from $appName", substring = true, useUnmergedTree = true)
                .assertIsDisplayed()
        }

        fun detailSheetDisplayed() {
            rule.onNodeWithContentDescription("Notification Details", useUnmergedTree = true).assertIsDisplayed()
        }

        fun deleteDialogDisplayed() {
            rule.onNodeWithText("Delete notification?", useUnmergedTree = true).assertIsDisplayed()
        }

        fun blockAppDialogDisplayed() {
            rule.onNodeWithText("Block app?", useUnmergedTree = true).assertIsDisplayed()
        }

        fun blockAppDialogNotDisplayed() {
            rule.onAllNodesWithText("Block app?", useUnmergedTree = true).assertCountEquals(0)
        }
    }
}

fun notificationsRobot(rule: ComposeContentTestRule, block: NotificationsRobot.() -> Unit) =
    NotificationsRobot(rule).apply(block)
