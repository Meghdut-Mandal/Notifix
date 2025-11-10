package com.newton.notifix.robots

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.newton.notifix.ui.theme.MyApplicationTheme

class NotificationPermissionRobot(private val rule: ComposeContentTestRule) {
    fun launch(content: @Composable () -> Unit) {
        rule.setContent { MyApplicationTheme { content() } }
    }
    
    fun act(block: Act.() -> Unit) = Act(rule).apply(block)
    fun verify(block: Verify.() -> Unit) = Verify(rule).apply(block)

    class Act(private val rule: ComposeContentTestRule) {
        fun clickGrantPermission() {
            rule.onNodeWithText("Grant notification permission", substring = true).performClick()
        }

        fun clickContinue() {
            rule.onNodeWithText("Continue").performClick()
        }

        fun clickBack() {
            rule.onNodeWithText("Back").performClick()
        }
    }

    class Verify(private val rule: ComposeContentTestRule) {
        fun titleDisplayed() {
            rule.onNodeWithText("Allow notifications", substring = true).assertIsDisplayed()
        }

        fun descriptionDisplayed() {
            rule.onNodeWithText("We need permission", substring = true).assertIsDisplayed()
        }

        fun grantButtonDisplayed() {
            rule.onNodeWithText("Grant notification permission", substring = true).assertIsDisplayed()
        }

        fun continueButtonEnabled() {
            rule.onNodeWithText("Continue").assertIsEnabled()
        }

        fun continueButtonDisabled() {
            rule.onNodeWithText("Continue").assertIsNotEnabled()
        }

        fun permissionGranted() {
            rule.onNodeWithText("Permission granted", substring = true).assertIsDisplayed()
        }
    }
}

fun notificationPermissionRobot(rule: ComposeContentTestRule, block: NotificationPermissionRobot.() -> Unit) =
    NotificationPermissionRobot(rule).apply(block)

