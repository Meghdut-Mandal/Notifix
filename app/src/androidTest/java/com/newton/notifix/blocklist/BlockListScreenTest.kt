package com.newton.notifix.blocklist

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import org.junit.Rule
import org.junit.Test
import com.newton.notifix.presentation.blocklist.BlockListScreen
import com.newton.notifix.presentation.blocklist.BlockListUiState
import com.newton.notifix.robots.blockListRobot
import com.newton.notifix.data.local.entity.BlockedAppEntity

class BlockListScreenTest {
    @get:Rule
    val compose: ComposeContentTestRule = createComposeRule()

    @Test
    fun screen_displayed() {
        val state = BlockListUiState(isLoading = false)

        blockListRobot(compose) {
            launch {
                BlockListScreen(
                    uiState = state,
                    onSetQuery = {},
                    onAdd = { _, _ -> },
                    onUnblock = {}
                )
            }

            verify {
                searchBarDisplayed()
            }
        }
    }

    @Test
    fun empty_state_displayed_when_no_apps() {
        val state = BlockListUiState(isLoading = false, apps = emptyList())

        blockListRobot(compose) {
            launch {
                BlockListScreen(
                    uiState = state,
                    onSetQuery = {},
                    onAdd = { _, _ -> },
                    onUnblock = {}
                )
            }

            verify { emptyStateDisplayed() }
        }
    }

    @Test
    fun app_picker_dialog_opens_on_add_click() {
        val state = BlockListUiState(isLoading = false)

        blockListRobot(compose) {
            launch {
                BlockListScreen(
                    uiState = state,
                    onSetQuery = {},
                    onAdd = { _, _ -> },
                    onUnblock = {}
                )
            }

            act { clickAddButton() }
            verify { appPickerDialogDisplayed() }
        }
    }

    @Test
    fun stats_card_displayed_when_apps_present() {
        val apps = listOf(
            BlockedAppEntity(packageName = "com.example.app", appName = "Example App", blockCount = 5, lastBlockedTime = System.currentTimeMillis())
        )
        val state = BlockListUiState(isLoading = false, apps = apps)

        blockListRobot(compose) {
            launch {
                BlockListScreen(
                    uiState = state,
                    onSetQuery = {},
                    onAdd = { _, _ -> },
                    onUnblock = {}
                )
            }

            verify { statsCardDisplayed() }
        }
    }

    @Test
    fun clicking_app_shows_unblock_dialog() {
        val apps = listOf(
            BlockedAppEntity(packageName = "com.example.app", appName = "Example App", blockCount = 1, lastBlockedTime = System.currentTimeMillis())
        )
        val state = BlockListUiState(isLoading = false, apps = apps)

        blockListRobot(compose) {
            launch {
                BlockListScreen(
                    uiState = state,
                    onSetQuery = {},
                    onAdd = { _, _ -> },
                    onUnblock = {}
                )
            }

            act { clickUnblock("Example App") }
            verify { unblockDialogDisplayed() }
        }
    }
}
