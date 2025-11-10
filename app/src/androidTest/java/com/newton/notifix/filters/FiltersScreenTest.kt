package com.newton.notifix.filters

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import org.junit.Rule
import org.junit.Test
import com.newton.notifix.presentation.filters.FiltersScreen
import com.newton.notifix.presentation.filters.FiltersUiState
import com.newton.notifix.data.local.entity.FilterEntity
import com.newton.notifix.robots.filtersRobot

class FiltersScreenTest {
    @get:Rule
    val compose: ComposeContentTestRule = createComposeRule()

    @Test
    fun screen_displayed() {
        val state = FiltersUiState(isLoading = false)

        filtersRobot(compose) {
            launch {
                FiltersScreen(
                    uiState = state,
                    onAddFilter = { _, _, _ -> },
                    onUpdateFilter = {},
                    onDeleteFilter = {},
                    onToggleFilter = { _, _ -> }
                )
            }

            verify { emptyStateDisplayed() }
        }
    }

    @Test
    fun add_dialog_opens_on_add_button_click() {
        val state = FiltersUiState(isLoading = false)

        filtersRobot(compose) {
            launch {
                FiltersScreen(
                    uiState = state,
                    onAddFilter = { _, _, _ -> },
                    onUpdateFilter = {},
                    onDeleteFilter = {},
                    onToggleFilter = { _, _ -> }
                )
            }

            act { clickAddButton() }
            verify { addDialogDisplayed() }
        }
    }

    @Test
    fun empty_state_displayed_when_no_filters() {
        val state = FiltersUiState(isLoading = false, filters = emptyList())

        filtersRobot(compose) {
            launch {
                FiltersScreen(
                    uiState = state,
                    onAddFilter = { _, _, _ -> },
                    onUpdateFilter = {},
                    onDeleteFilter = {},
                    onToggleFilter = { _, _ -> }
                )
            }

            verify { emptyStateDisplayed() }
        }
    }

    @Test
    fun can_enter_keyword_in_dialog() {
        val state = FiltersUiState(isLoading = false)

        filtersRobot(compose) {
            launch {
                FiltersScreen(
                    uiState = state,
                    onAddFilter = { _, _, _ -> },
                    onUpdateFilter = {},
                    onDeleteFilter = {},
                    onToggleFilter = { _, _ -> }
                )
            }

            act {
                clickAddButton()
                enterKeyword("test")
            }

            verify { addDialogDisplayed() }
        }
    }

    @Test
    fun filter_type_can_be_selected() {
        val state = FiltersUiState(isLoading = false)

        filtersRobot(compose) {
            launch {
                FiltersScreen(
                    uiState = state,
                    onAddFilter = { _, _, _ -> },
                    onUpdateFilter = {},
                    onDeleteFilter = {},
                    onToggleFilter = { _, _ -> }
                )
            }

            act {
                clickAddButton()
                selectFilterType("Exact")
            }

            verify { addDialogDisplayed() }
        }
    }
    @Test
    fun edit_dialog_opens_when_editing_filter() {
        val filters = listOf(
            FilterEntity(id = 1, keyword = "promo", filterType = "contains", isEnabled = true, createdDate = 0L)
        )
        val state = FiltersUiState(isLoading = false, filters = filters)

        filtersRobot(compose) {
            launch {
                FiltersScreen(
                    uiState = state,
                    onAddFilter = { _, _, _ -> },
                    onUpdateFilter = {},
                    onDeleteFilter = {},
                    onToggleFilter = { _, _ -> }
                )
            }

            act { clickEdit("promo") }
            verify { editDialogDisplayed() }
        }
    }

    @Test
    fun delete_dialog_opens_when_deleting_filter() {
        val filters = listOf(
            FilterEntity(id = 2, keyword = "ads", filterType = "contains", isEnabled = true, createdDate = 0L)
        )
        val state = FiltersUiState(isLoading = false, filters = filters)

        filtersRobot(compose) {
            launch {
                FiltersScreen(
                    uiState = state,
                    onAddFilter = { _, _, _ -> },
                    onUpdateFilter = {},
                    onDeleteFilter = {},
                    onToggleFilter = { _, _ -> }
                )
            }

            act { clickDelete("ads") }
            verify { deleteDialogDisplayed() }
        }
    }

    @Test
    fun save_disabled_when_keyword_blank() {
        val state = FiltersUiState(isLoading = false)

        filtersRobot(compose) {
            launch {
                FiltersScreen(
                    uiState = state,
                    onAddFilter = { _, _, _ -> },
                    onUpdateFilter = {},
                    onDeleteFilter = {},
                    onToggleFilter = { _, _ -> }
                )
            }

            act { clickAddButton() }
            verify { addDialogDisplayed() }
            // Save should be disabled with empty keyword
            verify { saveButtonDisabled() }
            // Enter keyword enables save
            act { enterKeyword("hello") }
            verify { saveButtonEnabled() }
        }
    }
}
