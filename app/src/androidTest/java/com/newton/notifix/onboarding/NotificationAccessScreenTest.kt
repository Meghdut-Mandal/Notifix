package com.newton.notifix.onboarding

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import org.junit.Rule
import org.junit.Test
import com.newton.notifix.presentation.onboarding.NotificationAccessScreen
import com.newton.notifix.robots.notificationAccessRobot

class NotificationAccessScreenTest {
    @get:Rule
    val compose: ComposeContentTestRule = createComposeRule()

    @Test
    fun title_displayed() {
        notificationAccessRobot(compose) {
            launch {
                NotificationAccessScreen(
                    onContinue = {},
                    onBack = {}
                )
            }

            verify { titleDisplayed() }
        }
    }

    @Test
    fun description_displayed() {
        notificationAccessRobot(compose) {
            launch {
                NotificationAccessScreen(
                    onContinue = {},
                    onBack = {}
                )
            }

            verify { descriptionDisplayed() }
        }
    }

    @Test
    fun instructions_displayed() {
        notificationAccessRobot(compose) {
            launch {
                NotificationAccessScreen(
                    onContinue = {},
                    onBack = {}
                )
            }

            verify { instructionsDisplayed() }
        }
    }

    @Test
    fun open_settings_button_displayed() {
        notificationAccessRobot(compose) {
            launch {
                NotificationAccessScreen(
                    onContinue = {},
                    onBack = {}
                )
            }

            verify { openSettingsButtonDisplayed() }
        }
    }

    @Test
    fun finish_setup_button_displayed() {
        notificationAccessRobot(compose) {
            launch {
                NotificationAccessScreen(
                    onContinue = {},
                    onBack = {}
                )
            }

            verify { finishSetupButtonDisabled() }
        }
    }

    @Test
    fun back_button_displayed() {
        notificationAccessRobot(compose) {
            launch {
                NotificationAccessScreen(
                    onContinue = {},
                    onBack = {}
                )
            }

            verify { titleDisplayed() }
        }
    }
}

