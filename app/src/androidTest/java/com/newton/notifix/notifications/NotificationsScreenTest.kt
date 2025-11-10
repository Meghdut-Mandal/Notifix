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
import com.newton.notifix.data.local.entity.NotificationEntity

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

    @Test
    fun clicking_notification_opens_detail_sheet() {
        val items = listOf(
            NotificationEntity(
                id = 1,
                packageName = "com.example.app",
                title = "Promo",
                text = "Limited time offer",
                timestamp = System.currentTimeMillis(),
                isBlocked = false,
                appName = "Example App",
                icon = null
            )
        )
        var state by mutableStateOf(NotificationsUiState(filter = NotificationsFilter.ALL, isLoading = false, notifications = items))

        notificationsRobot(compose) {
            launch {
                NotificationsScreen(
                    uiState = state,
                    onSetFilter = { state = state.copy(filter = it) }
                )
            }

            act { clickNotification() }
            verify { detailSheetDisplayed() }
        }
    }

    @Test
    fun swipe_left_shows_delete_dialog() {
        val items = listOf(
            NotificationEntity(
                id = 2,
                packageName = "com.example.app",
                title = "Promo",
                text = "Limited time offer",
                timestamp = System.currentTimeMillis(),
                isBlocked = false,
                appName = "Example App",
                icon = null
            )
        )
        var state by mutableStateOf(NotificationsUiState(filter = NotificationsFilter.ALL, isLoading = false, notifications = items))

        notificationsRobot(compose) {
            launch {
                NotificationsScreen(
                    uiState = state,
                    onSetFilter = { state = state.copy(filter = it) }
                )
            }

            act { swipeNotificationLeft() }
            verify { deleteDialogDisplayed() }
        }
    }

    @Test
    fun swipe_right_shows_block_dialog_only_for_allowed() {
        val allowed = NotificationEntity(
            id = 3,
            packageName = "com.allowed",
            title = "Allowed title",
            text = "Text",
            timestamp = System.currentTimeMillis(),
            isBlocked = false,
            appName = "Allowed App",
            icon = null
        )
        val blocked = allowed.copy(id = 4, isBlocked = true, appName = "Blocked App")

        var state by mutableStateOf(NotificationsUiState(filter = NotificationsFilter.ALL, isLoading = false, notifications = listOf(allowed)))

        notificationsRobot(compose) {
            launch {
                NotificationsScreen(
                    uiState = state,
                    onSetFilter = { state = state.copy(filter = it) }
                )
            }

            act { swipeNotificationRight() }
            verify { blockAppDialogDisplayed() }
        }

        // Now show a blocked item and verify block dialog does not show
        state = state.copy(notifications = listOf(blocked))
        notificationsRobot(compose) {
            launch {
                NotificationsScreen(
                    uiState = state,
                    onSetFilter = { state = state.copy(filter = it) }
                )
            }
            act { swipeNotificationRight() }
            verify { blockAppDialogNotDisplayed() }
        }
    }
}
