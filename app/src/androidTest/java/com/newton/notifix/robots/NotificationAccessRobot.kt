package com.newton.notifix.robots

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.newton.notifix.ui.theme.MyApplicationTheme

class NotificationAccessRobot(private val rule: ComposeContentTestRule) {
    fun launch(content: @Composable () -> Unit) {
        rule.setContent { MyApplicationTheme { content() } }
    }
    
    fun act(block: Act.() -> Unit) = Act(rule).apply(block)
    fun verify(block: Verify.() -> Unit) = Verify(rule).apply(block)

    class Act(private val rule: ComposeContentTestRule) {
        fun clickOpenSettings() {
            rule.onNodeWithText("Open settings").performClick()
        }

        fun clickIveEnabledIt() {
            rule.onNodeWithText("I've enabled it").performClick()
        }

        fun clickFinishSetup() {
            rule.onNodeWithText("Finish setup").performClick()
        }

        fun clickBack() {
            rule.onNodeWithText("Back").performClick()
        }
    }

    class Verify(private val rule: ComposeContentTestRule) {
        fun titleDisplayed() {
            rule.onNodeWithText("Enable notification access", substring = true).assertIsDisplayed()
        }

        fun descriptionDisplayed() {
            rule.onNodeWithText("To block spam", substring = true).assertIsDisplayed()
        }

        fun instructionsDisplayed() {
            rule.onNodeWithText("How to enable:", substring = true).assertIsDisplayed()
            rule.onNodeWithText("Tap 'Open settings'", substring = true).assertIsDisplayed()
        }

        fun openSettingsButtonDisplayed() {
            rule.onNodeWithText("Open settings").assertIsDisplayed()
        }

        fun finishSetupButtonEnabled() {
            rule.onNodeWithText("Finish setup").assertIsEnabled()
        }

        fun finishSetupButtonDisabled() {
            rule.onNodeWithText("Finish setup").assertIsNotEnabled()
        }
    }
}

fun notificationAccessRobot(rule: ComposeContentTestRule, block: NotificationAccessRobot.() -> Unit) =
    NotificationAccessRobot(rule).apply(block)

