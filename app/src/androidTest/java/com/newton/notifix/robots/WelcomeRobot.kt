package com.newton.notifix.robots

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.newton.notifix.ui.theme.MyApplicationTheme

class WelcomeRobot(private val rule: ComposeContentTestRule) {
    fun launch(content: @Composable () -> Unit) {
        rule.setContent { MyApplicationTheme { content() } }
    }
    
    fun act(block: Act.() -> Unit) = Act(rule).apply(block)
    fun verify(block: Verify.() -> Unit) = Verify(rule).apply(block)

    class Act(private val rule: ComposeContentTestRule) {
        fun clickGetStarted() {
            rule.onNodeWithText("Get Started").performClick()
        }

        fun clickSkip() {
            rule.onNodeWithText("Skip for now").performClick()
        }
    }

    class Verify(private val rule: ComposeContentTestRule) {
        fun welcomeTitleDisplayed() {
            rule.onNodeWithText("Welcome to Notifix").assertIsDisplayed()
        }

        fun descriptionDisplayed() {
            rule.onNodeWithText("Block noisy spam notifications", substring = true).assertIsDisplayed()
        }

        fun featureCardsDisplayed() {
            rule.onNodeWithText("Smart Filtering", substring = true).assertIsDisplayed()
            rule.onNodeWithText("Privacy First", substring = true).assertIsDisplayed()
            rule.onNodeWithText("Stay Focused", substring = true).assertIsDisplayed()
        }

        fun getStartedButtonDisplayed() {
            rule.onNodeWithText("Get Started").assertIsDisplayed()
        }

        fun skipButtonDisplayed() {
            rule.onNodeWithText("Skip for now").assertIsDisplayed()
        }
    }
}

fun welcomeRobot(rule: ComposeContentTestRule, block: WelcomeRobot.() -> Unit) =
    WelcomeRobot(rule).apply(block)

