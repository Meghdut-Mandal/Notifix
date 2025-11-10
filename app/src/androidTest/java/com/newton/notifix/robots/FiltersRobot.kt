package com.newton.notifix.robots

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.newton.notifix.presentation.common.TestTags
import com.newton.notifix.ui.theme.MyApplicationTheme

class FiltersRobot(private val rule: ComposeContentTestRule) {
    fun launch(content: @Composable () -> Unit) {
        rule.setContent { MyApplicationTheme { content() } }
    }
    
    fun act(block: Act.() -> Unit) = Act(rule).apply(block)
    fun verify(block: Verify.() -> Unit) = Verify(rule).apply(block)

    class Act(private val rule: ComposeContentTestRule) {
        fun clickAddButton() {
            rule.onNodeWithTag(TestTags.TAG_FILTERS_ADD_BUTTON).performClick()
        }

        fun enterKeyword(keyword: String) {
            rule.onNodeWithTag(TestTags.TAG_FILTERS_DIALOG_KEYWORD_FIELD).performTextInput(keyword)
        }

        fun selectFilterType(type: String) {
            rule.onNodeWithText(type, substring = true).performClick()
        }

        fun toggleEnabled() {
            rule.onNodeWithText("Enabled", substring = true).performClick()
        }

        fun clickSave() {
            rule.onNodeWithTag(TestTags.TAG_FILTERS_DIALOG_SAVE_BUTTON).performClick()
        }

        fun clickEdit(filterKeyword: String) {
            // Click the explicit edit action for the filter
            rule.onNodeWithContentDescription("Edit filter", substring = true, useUnmergedTree = true)
                .performClick()
        }

        fun clickDelete(filterKeyword: String) {
            rule.onNodeWithContentDescription("Delete filter", substring = true, useUnmergedTree = true)
                .performClick()
        }

        fun toggleFilter(filterKeyword: String) {
            // Find the filter card and toggle its switch
            rule.onNodeWithContentDescription("Filter for $filterKeyword", substring = true, useUnmergedTree = true)
                .performClick()
        }
    }

    class Verify(private val rule: ComposeContentTestRule) {
        fun emptyStateDisplayed() {
            rule.onNodeWithText("No filters added yet", substring = true, useUnmergedTree = true).assertIsDisplayed()
        }

        fun filterCardDisplayed(keyword: String) {
            rule.onNodeWithContentDescription("Filter for $keyword", substring = true, useUnmergedTree = true)
                .assertIsDisplayed()
        }

        fun addDialogDisplayed() {
            // Check for the keyword field which is unique to the dialog
            rule.onNodeWithTag(TestTags.TAG_FILTERS_DIALOG_KEYWORD_FIELD, useUnmergedTree = true)
                .assertIsDisplayed()
        }

        fun editDialogDisplayed() {
            rule.onNodeWithText("Edit Filter", useUnmergedTree = true).assertIsDisplayed()
        }

        fun deleteDialogDisplayed() {
            rule.onNodeWithText("Delete filter?", useUnmergedTree = true).assertIsDisplayed()
        }

        fun filterEnabled(keyword: String) {
            rule.onNodeWithContentDescription("Filter for $keyword, type", substring = true, useUnmergedTree = true)
                .assertIsDisplayed()
        }

        fun filterTypeSelected(type: String) {
            rule.onNodeWithText(type, substring = true).assertIsSelected()
        }

        fun activeFiltersCountDisplayed() {
            rule.onNodeWithText("filters active", substring = true, useUnmergedTree = true).assertIsDisplayed()
        }

        fun saveButtonEnabled() {
            rule.onNodeWithTag(TestTags.TAG_FILTERS_DIALOG_SAVE_BUTTON).assertIsEnabled()
        }

        fun saveButtonDisabled() {
            rule.onNodeWithTag(TestTags.TAG_FILTERS_DIALOG_SAVE_BUTTON).assertIsNotEnabled()
        }
    }
}

fun filtersRobot(rule: ComposeContentTestRule, block: FiltersRobot.() -> Unit) =
    FiltersRobot(rule).apply(block)
