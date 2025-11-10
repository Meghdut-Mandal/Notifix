package com.newton.notifix.settings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import org.junit.Rule
import org.junit.Test
import com.newton.notifix.presentation.settings.SettingsScreen
import com.newton.notifix.presentation.settings.SettingsUiState
import com.newton.notifix.robots.settingsRobot
import android.content.Context
import androidx.test.platform.app.InstrumentationRegistry

class SettingsScreenTest {
    @get:Rule
    val compose: ComposeContentTestRule = createComposeRule()

    private fun context(): Context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun filtering_switch_toggles_state() {
        var state by mutableStateOf(SettingsUiState(isServiceEnabled = true, isFilteringEnabled = true))

        settingsRobot(compose) {
            launch {
                SettingsScreen(
                    uiState = state,
                    onSetServiceEnabled = { state = state.copy(isServiceEnabled = it) },
                    onSetFilteringEnabled = { state = state.copy(isFilteringEnabled = it) },
                    onSetMonitoredCategories = { state = state.copy(monitoredCategories = it) },
                    onSetBlockAction = { state = state.copy(blockAction = it) },
                    onExport = {},
                    onImportClick = {},
                    onClearAllClick = {},
                    context = context(),
                    view = android.view.View(context())
                )
            }

            verify { filteringIsOn() }
            act { toggleFiltering() }
            verify { filteringIsOff() }
        }
    }

    @Test
    fun opening_categories_shows_dialog() {
        var state by mutableStateOf(SettingsUiState(isServiceEnabled = true))

        settingsRobot(compose) {
            launch {
                SettingsScreen(
                    uiState = state,
                    onSetServiceEnabled = { state = state.copy(isServiceEnabled = it) },
                    onSetFilteringEnabled = { state = state.copy(isFilteringEnabled = it) },
                    onSetMonitoredCategories = { state = state.copy(monitoredCategories = it) },
                    onSetBlockAction = { state = state.copy(blockAction = it) },
                    onExport = {},
                    onImportClick = {},
                    onClearAllClick = {},
                    context = context(),
                    view = android.view.View(context())
                )
            }

            act { openCategories() }
            verify { categoriesDialogVisible() }
        }
    }

    @Test
    fun opening_block_action_shows_dialog() {
        var state by mutableStateOf(SettingsUiState(isServiceEnabled = true))

        settingsRobot(compose) {
            launch {
                SettingsScreen(
                    uiState = state,
                    onSetServiceEnabled = { state = state.copy(isServiceEnabled = it) },
                    onSetFilteringEnabled = { state = state.copy(isFilteringEnabled = it) },
                    onSetMonitoredCategories = { state = state.copy(monitoredCategories = it) },
                    onSetBlockAction = { state = state.copy(blockAction = it) },
                    onExport = {},
                    onImportClick = {},
                    onClearAllClick = {},
                    context = context(),
                    view = android.view.View(context())
                )
            }

            act { openBlockAction() }
            verify { blockActionDialogVisible() }
        }
    }
}

