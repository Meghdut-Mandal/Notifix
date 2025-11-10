package com.newton.notifix.notifications

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import org.junit.Rule
import org.junit.Test
import com.newton.notifix.presentation.notifications.NotificationsScreen
import com.newton.notifix.presentation.notifications.NotificationsUiState
import com.newton.notifix.presentation.notifications.NotificationsFilter
import com.newton.notifix.robots.notificationsRobot

class NotificationsScreenTest {
    @get:Rule
    val compose: ComposeContentTestRule = createComposeRule()

    @Test
    fun filter_chips_displayed() {
        var state by mutableStateOf(NotificationsUiState(filter = NotificationsFilter.ALL, isLoading = false))

        notificationsRobot(compose) {
            launch {
                NotificationsScreen(
                    uiState = state,
                    onSetFilter = { state = state.copy(filter = it) }
                )
            }

            verify {
                filterAllSelected()
                notificationListDisplayed()
            }
        }
    }

    @Test
    fun filter_all_selected_by_default() {
        var state by mutableStateOf(NotificationsUiState(filter = NotificationsFilter.ALL, isLoading = false))

        notificationsRobot(compose) {
            launch {
                NotificationsScreen(
                    uiState = state,
                    onSetFilter = { state = state.copy(filter = it) }
                )
            }

            verify { filterAllSelected() }
        }
    }

    @Test
    fun filter_blocked_can_be_selected() {
        var state by mutableStateOf(NotificationsUiState(filter = NotificationsFilter.ALL, isLoading = false))

        notificationsRobot(compose) {
            launch {
                NotificationsScreen(
                    uiState = state,
                    onSetFilter = { state = state.copy(filter = it) }
                )
            }

            act { selectFilterBlocked() }
            verify { filterBlockedSelected() }
        }
    }

    @Test
    fun filter_allowed_can_be_selected() {
        var state by mutableStateOf(NotificationsUiState(filter = NotificationsFilter.ALL, isLoading = false))

        notificationsRobot(compose) {
            launch {
                NotificationsScreen(
                    uiState = state,
                    onSetFilter = { state = state.copy(filter = it) }
                )
            }

            act { selectFilterAllowed() }
            verify { filterAllowedSelected() }
        }
    }

    @Test
    fun empty_state_displayed_when_no_notifications() {
        var state by mutableStateOf(NotificationsUiState(filter = NotificationsFilter.ALL, isLoading = false, notifications = emptyList()))

        notificationsRobot(compose) {
            launch {
                NotificationsScreen(
                    uiState = state,
                    onSetFilter = { state = state.copy(filter = it) }
                )
            }

            verify { emptyStateDisplayed() }
        }
    }
}

