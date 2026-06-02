package com.example

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [33])
class CrashTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun testAppDoesNotCrash() {
        composeTestRule.setContent {
            com.example.ui.theme.MyApplicationTheme {
                com.example.ui.lobby.HazariLobbyScreen()
            }
        }
    }
}
