package com.newton.notifix.home

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import org.junit.Rule
import org.junit.Test
import com.newton.notifix.presentation.home.HomeScreen
import com.newton.notifix.presentation.home.HomeUiState
import com.newton.notifix.robots.homeRobot

class HomeScreenTest {
    @get:Rule
    val compose: ComposeContentTestRule = createComposeRule()

    @Test
    fun service_status_card_displayed() {
        val state = HomeUiState(isServiceEnabled = false)

        homeRobot(compose) {
            launch {
                HomeScreen(
                    uiState = state,
                    onToggleService = {},
                    onAddFilter = {},
                    onViewBlocks = {}
                )
            }

            verify { serviceStatusCardDisplayed() }
        }
    }

    @Test
    fun stats_cards_displayed() {
        val state = HomeUiState()

        homeRobot(compose) {
            launch {
                HomeScreen(
                    uiState = state,
                    onToggleService = {},
                    onAddFilter = {},
                    onViewBlocks = {}
                )
            }

            verify { statsCardsDisplayed() }
        }
    }

    @Test
    fun quick_actions_displayed() {
        val state = HomeUiState()

        homeRobot(compose) {
            launch {
                HomeScreen(
                    uiState = state,
                    onToggleService = {},
                    onAddFilter = {},
                    onViewBlocks = {}
                )
            }

            verify { quickActionsDisplayed() }
        }
    }

    @Test
    fun top_blocked_apps_section_displayed() {
        val state = HomeUiState()

        homeRobot(compose) {
            launch {
                HomeScreen(
                    uiState = state,
                    onToggleService = {},
                    onAddFilter = {},
                    onViewBlocks = {}
                )
            }

            verify { topBlockedAppsDisplayed() }
        }
    }

    @Test
    fun recent_activity_section_displayed() {
        val state = HomeUiState()

        homeRobot(compose) {
            launch {
                HomeScreen(
                    uiState = state,
                    onToggleService = {},
                    onAddFilter = {},
                    onViewBlocks = {}
                )
            }

            verify { recentActivityDisplayed() }
        }
    }
}

