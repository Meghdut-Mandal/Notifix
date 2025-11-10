package com.newton.notifix.onboarding

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import org.junit.Rule
import org.junit.Test
import com.newton.notifix.presentation.onboarding.WelcomeScreen
import com.newton.notifix.robots.welcomeRobot

class WelcomeScreenTest {
    @get:Rule
    val compose: ComposeContentTestRule = createComposeRule()

    @Test
    fun welcome_title_displayed() {
        welcomeRobot(compose) {
            launch {
                WelcomeScreen(
                    onSkip = {},
                    onContinue = {}
                )
            }

            verify { welcomeTitleDisplayed() }
        }
    }

    @Test
    fun description_displayed() {
        welcomeRobot(compose) {
            launch {
                WelcomeScreen(
                    onSkip = {},
                    onContinue = {}
                )
            }

            verify { descriptionDisplayed() }
        }
    }

    @Test
    fun feature_cards_displayed() {
        welcomeRobot(compose) {
            launch {
                WelcomeScreen(
                    onSkip = {},
                    onContinue = {}
                )
            }

            verify { featureCardsDisplayed() }
        }
    }

    @Test
    fun get_started_button_displayed() {
        welcomeRobot(compose) {
            launch {
                WelcomeScreen(
                    onSkip = {},
                    onContinue = {}
                )
            }

            verify { getStartedButtonDisplayed() }
        }
    }

    @Test
    fun skip_button_displayed() {
        welcomeRobot(compose) {
            launch {
                WelcomeScreen(
                    onSkip = {},
                    onContinue = {}
                )
            }

            verify { skipButtonDisplayed() }
        }
    }
}

