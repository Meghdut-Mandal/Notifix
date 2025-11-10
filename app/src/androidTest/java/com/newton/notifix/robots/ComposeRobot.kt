package com.newton.notifix.robots

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.newton.notifix.ui.theme.MyApplicationTheme

class ComposeRobot(private val rule: ComposeContentTestRule) {
    fun launch(content: @Composable () -> Unit) {
        rule.setContent { MyApplicationTheme { content() } }
    }

    fun res(@StringRes id: Int): String =
        InstrumentationRegistry.getInstrumentation().targetContext.getString(id)
}

fun robot(rule: ComposeContentTestRule, block: ComposeRobot.() -> Unit) =
    ComposeRobot(rule).apply(block)

