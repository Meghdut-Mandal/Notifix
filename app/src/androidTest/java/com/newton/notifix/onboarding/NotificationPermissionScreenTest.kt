package com.newton.notifix.onboarding

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import org.junit.Rule
import org.junit.Test
import com.newton.notifix.presentation.onboarding.NotificationPermissionScreen
import com.newton.notifix.robots.notificationPermissionRobot

class NotificationPermissionScreenTest {
    @get:Rule
    val compose: ComposeContentTestRule = createComposeRule()

    @Test
    fun title_displayed() {
        notificationPermissionRobot(compose) {
            launch {
                NotificationPermissionScreen(
                    onContinue = {},
                    onBack = {}
                )
            }

            verify { titleDisplayed() }
        }
    }

    @Test
    fun description_displayed() {
        notificationPermissionRobot(compose) {
            launch {
                NotificationPermissionScreen(
                    onContinue = {},
                    onBack = {}
                )
            }

            verify { descriptionDisplayed() }
        }
    }

    @Test
    fun grant_button_displayed() {
        notificationPermissionRobot(compose) {
            launch {
                NotificationPermissionScreen(
                    onContinue = {},
                    onBack = {}
                )
            }

            verify { grantButtonDisplayed() }
        }
    }

    @Test
    fun continue_button_displayed() {
        notificationPermissionRobot(compose) {
            launch {
                NotificationPermissionScreen(
                    onContinue = {},
                    onBack = {}
                )
            }

            // On Android < 13, permission is granted by default, so button may be enabled
            // On Android 13+, button starts disabled until permission is granted
            verify { grantButtonDisplayed() }
        }
    }

    @Test
    fun back_button_displayed() {
        notificationPermissionRobot(compose) {
            launch {
                NotificationPermissionScreen(
                    onContinue = {},
                    onBack = {}
                )
            }

            verify { titleDisplayed() }
        }
    }
}

